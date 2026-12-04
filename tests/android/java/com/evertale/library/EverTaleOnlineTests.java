package com.evertale.library;

import android.app.*;
import android.content.*;
import android.graphics.Bitmap;
import android.os.*;
import android.webkit.WebView;
import java.io.*;
import java.lang.reflect.*;
import java.nio.file.*;
import org.json.*;

/** Actual default author -> actual images -> Lilt -> published local playback. No mock API. */
public final class EverTaleOnlineTests extends Instrumentation {
  private final JSONObject report=new JSONObject();
  public void onCreate(Bundle arguments){super.onCreate(arguments);start();}
  private static void need(boolean yes,String why)throws Exception{if(!yes)throw new Exception(why);}
  private void progress(String message){Bundle status=new Bundle();status.putString("stream",message+"\n");sendStatus(0,status);}
  public void onStart(){new Thread(()->{long began=System.currentTimeMillis();Context ctx=getTargetContext();File folder=new File(ctx.getFilesDir(),"verification");folder.mkdirs();int code=Activity.RESULT_CANCELED;
    try{LibraryStore store=LibraryStore.get(ctx);store.seed();Providers providers=new Providers(ctx);providers.configure(new JSONObject().put("authorSource","community").put("artistSource","community"));need(providers.config().optString("modelUrl").isEmpty()&&!providers.config().optBoolean("hasModelSecret")&&!providers.config().optBoolean("hasArtSecret"),"Live test accidentally relies on local setup");
      MainActivity activity=(MainActivity)startActivitySync(new Intent(ctx,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));Thread.sleep(2500);Method perform=MainActivity.class.getDeclaredMethod("perform",String.class,JSONObject.class,String.class);perform.setAccessible(true);
      String id=(String)perform.invoke(activity,"create",new JSONObject().put("genre","Mystery").put("style","james-bardwell").put("instruction","A clockmaker in a small seaside town discovers that the lighthouse bell has rung for a missing hour. Her oldest friend remembers an event nobody else can recall. Use grounded actions, warm dry humor and an earned mystery. Introduce consistent physical appearances. No borrowed characters."),"live-create");report.put("book",id).put("authorSource",providers.authorSource()).put("artistSource",providers.artistSource()).put("configuredEndpoints",false).put("configuredPrivateTokens",false);
      perform.invoke(activity,"write",new JSONObject().put("book",id).put("direction",""),"live-write");long until=SystemClock.elapsedRealtime()+20*60*1000L;JSONObject book=null,chapter=null;boolean seen=false;String previous="";
      while(SystemClock.elapsedRealtime()<until){book=store.getBook(id);if(ProductionService.running)seen=true;String message=ProductionService.progress;if(!message.equals(previous)){progress(message);previous=message;}
        JSONArray chapters=book.getJSONArray("chapters");if(chapters.length()>0){chapter=chapters.getJSONObject(0);if(chapter.optString("status").equals("published")&&!ProductionService.running)break;}
        if(seen&&!ProductionService.running)throw new Exception("Default production paused: "+book.optString("error")+" "+(chapter==null?"":chapter.optString("error")));
        Thread.sleep(1500);
      }
      need(chapter!=null&&chapter.optString("status").equals("published"),"Live pipeline did not publish before the test deadline");need(!book.getString("title").equals("An unwritten world"),"Author did not generate a book title");need(chapter.optString("authorProvider").startsWith("AI Horde"),"The live test used a different author");store.verifyMedia(chapter);need(chapter.getJSONObject("writingWorkflow").getString("stage").equals("opening")&&chapter.has("chapterPlan")&&chapter.has("readerAfter"),"Opening workflow and reader knowledge missing");JSONArray scenes=chapter.getJSONArray("scenes");long duration=0;JSONArray pictures=new JSONArray();for(int i=0;i<scenes.length();i++){JSONObject s=scenes.getJSONObject(i);need(s.optString("imageProvider").startsWith("AI Horde"),"Scene is bundled/imported rather than newly generated");need(s.getString("narrator").equals("bruno"),"Default male narrator not used");duration+=s.getLong("durationMs");pictures.put(new JSONObject().put("provider",s.getString("imageProvider")).put("imageBytes",store.file(s.getString("image")).length()).put("seed",s.optString("seed")));if(i==0)Files.copy(store.file(s.getString("image")).toPath(),new File(folder,"online-scene.webp").toPath(),StandardCopyOption.REPLACE_EXISTING);}
      Files.write(new File(folder,"online-book.json").toPath(),book.toString(2).getBytes("UTF-8"));report.put("bookTitle",book.getString("title")).put("scenes",scenes.length()).put("authorProvider",chapter.getString("authorProvider")).put("imageProviders",pictures).put("writingProfile",chapter.getJSONObject("writingStyle").getString("id")).put("narrationDurationMs",duration).put("published",true).put("allMediaVerified",true);
      // Disable connectivity after all generated text/images/audio are committed, then listen locally.
      shell("cmd connectivity airplane-mode enable");shell("svc wifi disable");shell("svc data disable");report.put("networkDisabledBeforePlayback",true);
      ctx.startForegroundService(new Intent(ctx,PlaybackService.class).putExtra("action","play").putExtra("book",id).putExtra("chapter",chapter.getString("id")));long playbackUntil=SystemClock.elapsedRealtime()+30000;while(SystemClock.elapsedRealtime()<playbackUntil&&(PlaybackService.live==null||!PlaybackService.live.state().optBoolean("playing")))Thread.sleep(200);
      need(PlaybackService.live!=null&&PlaybackService.live.state().getBoolean("playing"),"Generated book did not play after connectivity disabled");long boundary=scenes.getJSONObject(0).getLong("durationMs");runOnMainSync(()->PlaybackService.live.seekChapter(boundary+1000));Thread.sleep(2000);need(PlaybackService.live.state().getInt("scene")==1,"Generated scene did not follow narration seek");runOnMainSync(()->PlaybackService.live.pause());report.put("offlinePlayback",true).put("sceneSeek",true).put("savedPositionMs",store.snapshot().getJSONObject("position").getLong("ms"));
      Field webField=MainActivity.class.getDeclaredField("web");webField.setAccessible(true);WebView web=(WebView)webField.get(activity);runOnMainSync(()->web.evaluateJavascript("document.querySelector('[data-action=genre][data-genre=Mystery]').click()",null));Thread.sleep(700);runOnMainSync(()->web.evaluateJavascript("document.querySelector('[data-action=book][data-book=\""+id+"\"]').click()",null));Thread.sleep(700);Bitmap screenshot=getUiAutomation().takeScreenshot();try(OutputStream out=new FileOutputStream(new File(folder,"online-book-screen.png"))){screenshot.compress(Bitmap.CompressFormat.PNG,100,out);}screenshot.recycle();runOnMainSync(()->activity.finish());report.put("passed",true);code=Activity.RESULT_OK;progress("LIVE DEFAULT PIPELINE PASSED: new text, new images, Lilt, publication, offline playback and scene seek");
    }catch(Throwable e){Throwable cause=e instanceof InvocationTargetException&&e.getCause()!=null?e.getCause():e;cause.printStackTrace();try{report.put("passed",false).put("error",cause.toString());}catch(Exception ignored){}progress("LIVE DEFAULT PIPELINE FAILED: "+cause);}
    finally{try{captureAuthorState(ctx,folder);report.put("elapsedMs",System.currentTimeMillis()-began).put("environment","Android API35 emulator, documented anonymous public AI Horde APIs, actual Lilt runtime").put("physicalDeviceTested",false).put("additionalSpendUsd",0);Files.write(new File(folder,"online-verification.json").toPath(),report.toString(2).getBytes("UTF-8"));Bundle result=new Bundle();result.putString("stream",report.toString(2));finish(code,result);}catch(Exception e){finish(Activity.RESULT_CANCELED,new Bundle());}}
  },"evertale-live-default").start();}
  private void captureAuthorState(Context ctx,File folder){
    if(report.optString("book").isEmpty())return;
    try{JSONObject book=LibraryStore.get(ctx).getBook(report.getString("book"));Files.write(new File(folder,"online-book.json").toPath(),book.toString(2).getBytes("UTF-8"));JSONObject task=book.optJSONObject("authorTask"),result=task==null?null:task.optJSONObject("result");
      if(result!=null){report.put("authorModel",result.optString("model"));String text=result.optString("text");if(result.optJSONObject("message")!=null)text=result.getJSONObject("message").optString("content",text);
        try{JSONObject draft=CommunityProvider.decodeDraft(text);LibraryStore.validateDraft(draft);AuthorWorkflow.accept(book,draft,true);report.put("savedAuthorResultValid",true);}catch(Exception e){report.put("savedAuthorValidationError",e.toString());}}
    }catch(Exception e){try{report.put("captureError",e.toString());}catch(Exception ignored){}}
  }
  private void shell(String command)throws Exception{try(ParcelFileDescriptor fd=getUiAutomation().executeShellCommand(command);InputStream in=new ParcelFileDescriptor.AutoCloseInputStream(fd)){while(in.read()!=-1){}}}
}
