package com.evertale.library;

import android.util.Base64;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.json.*;

/** Documented, anonymous AI Horde APIs. No account, paid key, proxy or scraped endpoint. */
public final class CommunityProvider {
  static final int AUTHOR_OUTPUT_TOKENS=3000;
  static final String AGENT="EverTale:0.4.3:https://github.com/thehiveadventures-gif/evertale-living-library";
  interface Transport {JSONObject call(String method,String path,JSONObject body)throws Exception;}
  interface Sleeper {void waitFor(long milliseconds)throws Exception;}
  private final LibraryStore store;private final ProductionService.Progress progress;private final Transport transport;private final Sleeper sleeper;
  public CommunityProvider(LibraryStore store,ProductionService.Progress progress){this(store,progress,CommunityProvider::http,Thread::sleep);}
  CommunityProvider(LibraryStore store,ProductionService.Progress progress,Transport transport,Sleeper sleeper){this.store=store;this.progress=progress;this.transport=transport;this.sleeper=sleeper;}
  static final class ServiceError extends IOException {final int status;final String code;ServiceError(int status,String code){super("Free online service returned "+status+(code.isEmpty()?"":" ("+code+")")+". Your saved work is safe; try again shortly.");this.status=status;this.code=code;}}
  static class GenerationFault extends IOException {GenerationFault(String message){super(message);}}
  static final class GenerationDeclined extends GenerationFault {GenerationDeclined(){super("The online artist declined this illustration. Your narration is ready to listen to. Edit this scene's art description or add an illustration.");}}
  static JSONObject http(String method,String path,JSONObject body)throws Exception {
    boolean models=path.equals("chat-models");if(!models&&!path.matches("(status/models\\?type=image|generate/(chat/async|chat/status/[a-f0-9-]{36}|async|check/[a-f0-9-]{36}|status/[a-f0-9-]{36}))"))throw new IOException("Invalid community service request");
    URL url=new URL(models?"https://oai.aihorde.net/v1/models":"https://aihorde.net/api/v2/"+path);HttpURLConnection connection=(HttpURLConnection)url.openConnection();
    try{connection.setInstanceFollowRedirects(false);connection.setConnectTimeout(15000);connection.setReadTimeout(45000);connection.setRequestMethod(method);connection.setRequestProperty("User-Agent","EverTale/0.4.3");connection.setRequestProperty("Client-Agent",AGENT);connection.setRequestProperty("apikey","0000000000");connection.setRequestProperty("Accept","application/json");
      if(body!=null){connection.setDoOutput(true);connection.setRequestProperty("Content-Type","application/json");byte[] bytes=body.toString().getBytes(StandardCharsets.UTF_8);connection.setFixedLengthStreamingMode(bytes.length);try(OutputStream out=connection.getOutputStream()){out.write(bytes);}}
      int status=connection.getResponseCode();if(status!=200&&status!=202){String code="";try(InputStream in=connection.getErrorStream()){if(in!=null)code=new JSONObject(LibraryStore.read(in,16000)).optString("rc");}catch(Exception ignored){}throw new ServiceError(status,code);}
      try(InputStream in=connection.getInputStream()){String value=LibraryStore.read(in,32*1024*1024);return models||!path.startsWith("status/")?new JSONObject(value):new JSONObject().put("models",new JSONArray(value));}
    }finally{connection.disconnect();}
  }
  static JSONArray chatModels(JSONArray cards)throws Exception {return chatModels(cards,8192);}
  static JSONArray chatModels(JSONArray cards,int requiredContext)throws Exception {
    List<JSONObject> candidates=new ArrayList<>();for(int i=0;i<cards.length();i++){JSONObject c=cards.getJSONObject(i),top=c.optJSONObject("top_provider");if(top==null||top.optInt("max_completion_tokens")<AUTHOR_OUTPUT_TOKENS||c.optInt("context_length")<requiredContext)continue;String parameters=c.optJSONArray("supported_parameters")==null?"":c.getJSONArray("supported_parameters").toString();if(!parameters.contains("response_format")||!parameters.contains("reasoning_effort"))continue;candidates.add(c);}
    // This advertised model completed the prior native structured-writing checks.
    // Keep broader community fallback when it is unavailable or cannot fit this request.
    for(JSONObject c:candidates){JSONObject live=c.optJSONObject("x_horde");if(c.optString("id").equals("Qwen/Qwen3.8-Flash-Next")&&live!=null&&live.optInt("workers")>0)return new JSONArray().put(c.getString("id"));}
    candidates.sort((a,b)->Double.compare(chatScore(b),chatScore(a)));JSONArray models=new JSONArray();for(int i=0;i<Math.min(4,candidates.size());i++)models.put(candidates.get(i).optString("id"));if(models.length()==0)throw new IOException("The free author is resting while its computers reconnect. Your idea is saved; try Write again shortly.");return models;
  }
  private static double chatScore(JSONObject c){String name=c.optString("id").toLowerCase(Locale.ROOT);double quality=name.contains("31b")||name.contains("35b")||name.contains("26b")||name.contains("flash-next")?30:name.contains("12b")||name.contains("24b")?20:5;JSONObject live=c.optJSONObject("x_horde");return quality+(live==null?0:Math.min(8,live.optInt("workers"))*2-Math.min(30,live.optDouble("queued")/200));}
  static JSONArray imageModels(JSONArray cards,String previous)throws Exception {
    String[] preferred={"AlbedoBase XL 3.1","AlbedoBase XL (SDXL)","Dreamshaper","Lyriel","Rev Animated","Epic Diffusion","Art Of Mtg","Dreamlike Diffusion","Midjourney PaintArt","Deliberate"};Set<String> online=new HashSet<>();for(int i=0;i<cards.length();i++){JSONObject c=cards.getJSONObject(i);if(c.optInt("count")>0)online.add(c.optString("name"));}
    JSONArray models=new JSONArray();if(!previous.isEmpty()&&online.contains(previous))return models.put(previous);for(String name:preferred)if(online.contains(name))models.put(name);if(models.length()==0)throw new IOException("The free artist is resting while its computers reconnect. Completed scenes are saved; try Prepare again shortly.");return models;
  }
  static JSONObject authorRequest(JSONObject book,String direction,JSONArray cards,String operation)throws Exception {
    String instruction=Providers.prompt(book,direction)+"\nFor this installment, write about 550 to 750 words of connected story across exactly 3 illustration/narration segments. These are successive meaningful beats of one installment, not 3 unrelated mini-stories. Let important moments develop through action, dialogue and reaction; do not pad or compress the whole plot. A segment boundary does not require a location change, a new mystery or a cliffhanger. Keep image prompts specific, about 35 words. bibleAfter should contain only new or updated facts, including each new character's physical appearance; the library merges established facts. Use compact JSON without Markdown. Do not repeat old summaries or print the prompt. Finish the JSON object.";
    String system="You write original fiction for EverTale. Follow the EverTale writing contract, chosen craft profile and current continuity handoff; preserve canon and return complete valid JSON. Never use tools.";
    int required=Math.max(8192,(instruction.length()+system.length()+2)/3+AUTHOR_OUTPUT_TOKENS+512);
    JSONArray models=chatModels(cards,required);
    JSONObject horde=new JSONObject().put("context_fit","grow").put("operation_key",operation);
    JSONArray messages=new JSONArray().put(new JSONObject().put("role","system").put("content",system)).put(new JSONObject().put("role","user").put("content",instruction));
    return new JSONObject().put("models",models).put("messages",messages).put("max_tokens",AUTHOR_OUTPUT_TOKENS).put("temperature",.85).put("reasoning_effort","none").put("response_format",new JSONObject().put("type","json_object")).put("horde",horde);
  }
  private static JSONObject task(JSONObject book){return book.optJSONObject("authorTask");}
  public JSONObject write(JSONObject book,String direction)throws Exception {
    String b=book.getString("id");JSONObject work=task(store.getBook(b));
    if(work!=null&&(work.optBoolean("invalidResult")||work.optBoolean("failed"))){final JSONObject previous=work;store.edit(d->{JSONObject saved=LibraryStore.book(d,b);JSONObject result=previous.optJSONObject("result");if(result!=null){String text=result.optString("text");if(result.optJSONObject("message")!=null)text=result.getJSONObject("message").optString("content",text);saved.put("authorRecovery",new JSONObject().put("text",text).put("savedAt",System.currentTimeMillis()).put("profile",previous.optJSONObject("profile")));}saved.remove("authorTask");});work=null;}
    if(work==null){String operation=LibraryStore.id();JSONObject body=authorRequest(book,direction,transport.call("GET","chat-models",null).getJSONArray("data"),operation);
      work=new JSONObject().put("operation",operation).put("request",body).put("profile",WritingStyles.selected(book)).put("direction",direction).put("workflowVersion",AuthorWorkflow.VERSION).put("createdAt",System.currentTimeMillis());final JSONObject saved=work;store.edit(d->LibraryStore.book(d,b).put("authorTask",saved));
    }else if(!work.optString("direction").equals(direction))throw new IOException("A chapter is already saved in the author's queue. Resume it first, or branch the book to take a different direction.");
    JSONObject result=work.optJSONObject("result");if(result==null){String id=work.optString("id");if(id.isEmpty()){progress.update("Asking the free online author to begin");JSONObject submitted;try{submitted=submit("generate/chat/async",work.getJSONObject("request"));}catch(ServiceError e){if(e.status==400||e.status==401||e.status==403)store.edit(d->LibraryStore.book(d,b).remove("authorTask"));throw e;}id=submitted.getString("id");saveAuthorId(b,id);}
      final String current=id;try{result=waitFor("generate/chat/status/"+id,true,"Author");}catch(GenerationFault e){store.edit(d->LibraryStore.book(d,b).getJSONObject("authorTask").put("failed",true));throw e;}catch(ServiceError e){if(e.status==404){store.edit(d->LibraryStore.book(d,b).remove("authorTask"));throw new IOException("The author's previous request expired. Your book is saved. Tap Write again to start a fresh attempt.");}throw e;}
      JSONObject complete=result;store.edit(d->{JSONObject pending=LibraryStore.book(d,b).optJSONObject("authorTask");if(pending!=null&&pending.optString("id").equals(current))pending.put("result",complete);});
    }
    String text=result.optString("text");if(result.optJSONObject("message")!=null)text=result.getJSONObject("message").optString("content",text);JSONObject draft;
    try{draft=decodeDraft(text);LibraryStore.validateDraft(draft);AuthorWorkflow.accept(book,draft,work.optInt("workflowVersion")>=1,work.optInt("workflowVersion"));}catch(Exception e){store.edit(d->{JSONObject pending=LibraryStore.book(d,b).optJSONObject("authorTask");if(pending!=null)pending.put("invalidResult",true);});throw new IOException("The author returned an unfinished chapter. Its text is saved. Tap Retry writing to request a new attempt, or keep the saved text from Other writing options.");}
    draft.put("genres",Genres.selected(book));draft.put("bibleAfter",Providers.mergeBible(book.getJSONObject("bible"),draft.getJSONObject("bibleAfter"))).put("writingStyle",work.getJSONObject("profile")).put("generationKey",work.getString("operation")).put("authorProvider","AI Horde · "+result.optString("model","community author")).put("direction",work.optString("direction"));return draft;
  }
  static JSONObject decodeDraft(String text)throws Exception {text=text.replaceAll("(?s)<think>.*?</think>","").trim();int from=text.indexOf('{'),through=text.lastIndexOf('}');if(from<0||through<from)throw new IOException("Missing chapter JSON");return (JSONObject)cleanGenerated(new JSONObject(text.substring(from,through+1)));}
  private static Object cleanGenerated(Object value)throws Exception {
    if(value instanceof String){
      String text=(String)value;
      String[] broken={"\u00e2\u0080\u0099","\u00e2\u20ac\u2122","\u00e2\u0080\u0098","\u00e2\u20ac\u02dc","\u00e2\u0080\u009c","\u00e2\u20ac\u0153","\u00e2\u0080\u009d","\u00e2\u20ac\u009d","\u00e2\u0080\u0093","\u00e2\u20ac\u201c","\u00e2\u0080\u0094","\u00e2\u20ac\u201d","\u00e2\u0080\u00a6","\u00e2\u20ac\u00a6","\u00c2\u00a0"};
      String[] fixed={"\u2019","\u2019","\u2018","\u2018","\u201c","\u201c","\u201d","\u201d","\u2013","\u2013","\u2014","\u2014","\u2026","\u2026","\u00a0"};
      for(int i=0;i<broken.length;i++)text=text.replace(broken[i],fixed[i]);return text;
    }
    if(value instanceof JSONObject){JSONObject source=(JSONObject)value,out=new JSONObject();Iterator<String> keys=source.keys();while(keys.hasNext()){String key=keys.next();out.put(key,cleanGenerated(source.get(key)));}return out;}
    if(value instanceof JSONArray){JSONArray source=(JSONArray)value,out=new JSONArray();for(int i=0;i<source.length();i++)out.put(cleanGenerated(source.get(i)));return out;}
    return value;
  }
  private void saveAuthorId(String b,String id)throws Exception{store.edit(d->LibraryStore.book(d,b).getJSONObject("authorTask").put("id",id));}
  private JSONObject submit(String path,JSONObject body)throws Exception {
    for(int i=0;;i++){try{return transport.call("POST",path,body);}catch(ServiceError e){if((e.status==429||e.status==503)&&i<12){progress.update("The free online queue is busy · waiting to submit");sleeper.waitFor(10000);continue;}throw e;}}
  }
  private JSONObject waitFor(String path,boolean chat,String label)throws Exception {
    for(int i=0;i<240;i++){JSONObject status=transport.call("GET",path,null);if(status.optBoolean("faulted"))throw new GenerationFault("The free "+label.toLowerCase(Locale.ROOT)+" could not finish this request. Completed work is saved; retry shortly.");
      if(status.optBoolean("done")){JSONObject full=chat?status:transport.call("GET",path.replace("/check/","/status/"),null);JSONArray generations=full.optJSONArray("generations");if(generations==null||generations.length()==0)throw new GenerationFault("The free "+label.toLowerCase(Locale.ROOT)+" returned no result. Your work is saved.");JSONObject g=generations.getJSONObject(0);if(g.optBoolean("censored")||g.optString("state").equals("censored")||g.optString("state").equals("csam")){if(chat)throw new GenerationFault("The online author declined this request. Your idea is saved; review your writing direction.");throw new GenerationDeclined();}if(!g.optString("state","ok").equals("ok"))throw new GenerationFault("The online artist could not finish this illustration. Your saved narration can still play; retry the illustration later.");return g;}
      if(!status.optBoolean("is_possible",true)&&i>5)throw new IOException("The free "+label.toLowerCase(Locale.ROOT)+" is waiting for a compatible computer. Your place is saved; resume shortly.");
      int seconds=status.optInt("wait_time");String estimate=seconds>0?" · about "+Math.max(1,(seconds+59)/60)+" min":"";progress.update(label+(status.optInt("processing")>0?" is creating your "+(chat?"chapter":"illustration"):" is in the free online queue")+estimate);sleeper.waitFor(5000);
    }throw new IOException("The free queue is taking longer today. Your request and completed work are saved; resume preparation to check it.");
  }
  private static JSONObject scene(JSONObject book,String sceneId)throws Exception {JSONArray chapters=book.getJSONArray("chapters");for(int i=0;i<chapters.length();i++){JSONArray scenes=chapters.getJSONObject(i).getJSONArray("scenes");for(int j=0;j<scenes.length();j++)if(scenes.getJSONObject(j).optString("id").equals(sceneId))return scenes.getJSONObject(j);}throw new IOException("Scene unavailable");}
  public JSONObject illustrate(JSONObject book,JSONObject original,int index)throws Exception {
    String b=book.getString("id"),s=original.getString("id");JSONObject work=scene(store.getBook(b),s).optJSONObject("artTask");String prompt=book.getJSONObject("bible").optString("artStyle")+". Character appearance anchors: "+book.getJSONObject("bible").optJSONArray("characters")+". "+original.getString("prompt")+". Detailed deluxe painted book illustration, natural faces, coherent composition, no text or lettering.";
    if(work!=null&&work.optBoolean("declined"))throw new GenerationDeclined();
    if(work!=null&&work.optBoolean("failed")){store.edit(d->scene(LibraryStore.book(d,b),s).remove("artTask"));work=null;}
    if(work==null){JSONArray models=imageModels(transport.call("GET","status/models?type=image",null).getJSONArray("models"),book.optString("illustrationModel"));long seed=original.optLong("seed",Math.abs((long)s.hashCode()));
      JSONObject params=new JSONObject().put("width",512).put("height",768).put("steps",24).put("cfg_scale",6.5).put("sampler_name","k_euler_a").put("n",1).put("seed",String.valueOf(seed));JSONObject body=new JSONObject().put("prompt",prompt+" ### text, letters, watermark, blurry, distorted faces, extra limbs").put("params",params).put("models",models).put("nsfw",false).put("censor_nsfw",true).put("trusted_workers",false).put("slow_workers",true).put("r2",false).put("shared",false).put("allow_downgrade",true);
      work=new JSONObject().put("request",body).put("prompt",prompt).put("createdAt",System.currentTimeMillis());final JSONObject saved=work;store.edit(d->scene(LibraryStore.book(d,b),s).put("artTask",saved));
    }
    String id=work.optString("id");if(id.isEmpty()){if(work.optBoolean("submitting"))throw new IOException("An illustration submission was interrupted before its receipt arrived. Its scene is safe. Use Retry illustration to start a fresh request.");store.edit(d->scene(LibraryStore.book(d,b),s).getJSONObject("artTask").put("submitting",true));JSONObject accepted;
      try{accepted=submit("generate/async",work.getJSONObject("request"));}catch(ServiceError e){store.edit(d->scene(LibraryStore.book(d,b),s).getJSONObject("artTask").remove("submitting"));throw e;}
      id=accepted.getString("id");final String savedId=id;store.edit(d->scene(LibraryStore.book(d,b),s).getJSONObject("artTask").put("id",savedId).remove("submitting"));
    }
    JSONObject result;try{result=waitFor("generate/check/"+id,false,"Artist · scene "+(index+1));}catch(GenerationFault e){store.edit(d->scene(LibraryStore.book(d,b),s).getJSONObject("artTask").put("failed",true).put("declined",e instanceof GenerationDeclined));throw e;}catch(ServiceError e){if(e.status==404){store.edit(d->scene(LibraryStore.book(d,b),s).remove("artTask"));throw new IOException("This illustration request expired. Completed scenes are saved; tap Prepare again to draw it afresh.");}throw e;}
    String encoded=result.getString("img");if(encoded.startsWith("http"))throw new IOException("The artist returned an unsupported download link. The scene is saved; choose another illustration.");if(encoded.startsWith("data:"))encoded=encoded.substring(encoded.indexOf(',')+1);byte[] bytes=Base64.decode(encoded,Base64.DEFAULT);String image=store.image(new ByteArrayInputStream(bytes));
    return new JSONObject().put("image",image).put("imageProvider","AI Horde · "+result.optString("model","community artist")).put("seed",result.optString("seed")).put("renderPrompt",work.optString("prompt",prompt)).put("generationId",result.optString("id")).put("communityModel",result.optString("model"));
  }
  public static void retryArt(LibraryStore store,String b,String c,int index)throws Exception {
    JSONObject chapter=store.getChapter(b,c);if(chapter.optString("status").equals("published"))throw new IOException("Branch before changing a published illustration");JSONObject scene=chapter.getJSONArray("scenes").getJSONObject(index),task=scene.optJSONObject("artTask");if(task!=null&&!task.optString("id").isEmpty())try{http("DELETE","generate/status/"+task.getString("id"),null);}catch(Exception ignored){}
    store.editChapter(b,c,value->{JSONObject item=value.getJSONArray("scenes").getJSONObject(index);for(String field:new String[]{"artTask","artErrorKind","artErrorPrompt","artError"})item.remove(field);});
  }
}
