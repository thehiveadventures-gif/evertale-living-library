package com.evertale.library;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.speech.RecognizerIntent;
import android.speech.tts.*;
import android.webkit.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;

public final class MainActivity extends Activity {
  private WebView web;private LibraryStore store;private final ExecutorService io=Executors.newSingleThreadExecutor();private final Handler main=new Handler(Looper.getMainLooper());
  private String pendingId,pendingBook,pendingChapter;private int pendingScene;private final String origin="https://app.evertale.local/";
  private JSONObject incomingStory;
  public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(0xff10232b);getWindow().setNavigationBarColor(0xff0b171e);
    web=new WebView(this);web.setBackgroundColor(0xff0b171e);android.widget.FrameLayout frame=new android.widget.FrameLayout(this);frame.setBackgroundColor(0xff10232b);frame.addView(web,new android.widget.FrameLayout.LayoutParams(-1,-1));frame.setOnApplyWindowInsetsListener((view,insets)->{android.graphics.Insets bars=insets.getInsets(android.view.WindowInsets.Type.systemBars()|android.view.WindowInsets.Type.displayCutout());view.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;});getWindow().setDecorFitsSystemWindows(false);setContentView(frame);WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setMediaPlaybackRequiresUserGesture(true);
    web.setWebViewClient(new WebViewClient(){
      public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request){return !request.getUrl().toString().startsWith(origin);}
      public WebResourceResponse shouldInterceptRequest(WebView view,WebResourceRequest request){Uri u=request.getUrl();try{if(!"https".equals(u.getScheme())||!"app.evertale.local".equals(u.getHost()))return denied();String p=u.getPath();InputStream in;String mime;
        if(p.startsWith("/media/")){in=new FileInputStream(LibraryStore.get(MainActivity.this).file(p.substring(1)));mime=p.endsWith(".webp")?"image/webp":"audio/wav";}
        else{String file=p.equals("/")?"index.html":p.substring(1);if(file.contains(".."))return denied();in=getAssets().open(file);mime=file.endsWith(".js")?"application/javascript":file.endsWith(".css")?"text/css":file.endsWith(".webp")?"image/webp":"text/html";}
        Map<String,String> headers=new HashMap<>();headers.put("Content-Security-Policy","default-src 'self'; script-src 'self'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; connect-src 'none'; object-src 'none'; base-uri 'none'");return new WebResourceResponse(mime,"UTF-8",200,"OK",headers,in);
      }catch(Exception e){return denied();}}
    });web.addJavascriptInterface(new Bridge(),"EverTaleNative");web.loadUrl(origin);
    io.execute(()->{try{store=LibraryStore.get(this);store.seed();receiveIntent(getIntent());}catch(Exception e){event("notice",e.getMessage());}});
  }
  private WebResourceResponse denied(){return new WebResourceResponse("text/plain","UTF-8",404,"Not found",new HashMap<>(),new ByteArrayInputStream(new byte[0]));}
  private void reply(String id,Object value,Throwable error){main.post(()->{try{JSONObject r=new JSONObject().put("id",id).put("ok",error==null);if(error!=null)r.put("error",error.getMessage()==null?"The action could not finish":error.getMessage());else r.put("value",value==null?JSONObject.NULL:value);if(web!=null)web.evaluateJavascript("window.__receive("+r.toString()+")",null);}catch(Exception ignored){}});}
  private void event(String name,String value){main.post(()->{try{if(web!=null)web.evaluateJavascript("window.__event&&window.__event("+JSONObject.quote(name)+","+JSONObject.quote(value==null?"":value)+")",null);}catch(Exception ignored){}});}
  final class Bridge {
    @JavascriptInterface public void postMessage(String raw){if(raw.length()>1000000)return;io.execute(()->{String id="";try{JSONObject m=new JSONObject(raw);id=m.getString("id");String op=m.getString("op");JSONObject a=m.optJSONObject("args");if(a==null)a=new JSONObject();if(store==null){store=LibraryStore.get(MainActivity.this);store.seed();}Object value=perform(op,a,id);if(value!=PENDING)reply(id,value,null);}catch(Throwable e){reply(id,null,e);}});}
  }
  private static final Object PENDING=new Object();
  private Object perform(String op,JSONObject a,String request)throws Exception{
    switch(op){
      case "state":JSONObject d=store.snapshot();JSONArray stateBooks=d.getJSONArray("books");for(int bi=0;bi<stateBooks.length();bi++){JSONArray chapters=stateBooks.getJSONObject(bi).getJSONArray("chapters");for(int ci=0;ci<chapters.length();ci++){JSONObject chapter=chapters.getJSONObject(ci);chapter.put("canListen",store.hasNarration(chapter));}}d.put("config",new Providers(this).config()).put("defaultNarrator",Narrators.defaultVoice(this)).put("productionRunning",ProductionService.running).put("productionProgress",ProductionService.progress).put("productionBook",ProductionService.bookId).put("writingStyles",WritingStyles.catalog()).put("profile",StoryExchange.identity(this));if(incomingStory!=null){d.put("incomingStory",incomingStory);incomingStory=null;}return d;
      case "playback":return PlaybackService.live==null?new JSONObject().put("playing",false).put("saved",store.snapshot().getJSONObject("position")):PlaybackService.live.state();
      case "create":if(a.optBoolean("shared")&&StoryExchange.identity(this).optString("name").isEmpty())throw new IOException("Choose your storyteller name before beginning a shared story");String created=store.createBook(a.optJSONArray("genres")==null?new JSONArray().put(a.optString("genre","Fantasy")):a.getJSONArray("genres"),a.getString("instruction"),a.optString("style",WritingStyles.DEFAULT),a.optString("voice",Narrators.defaultVoice(this)));if(a.optBoolean("shared"))new StoryExchange(store).makeNewShared(created);return created;
      case "genres":if(ProductionService.running)throw new IOException("Wait until preparation pauses before changing the genre blend");store.setGenres(a.getString("book"),a.getJSONArray("genres"));return true;
      case "defaultNarrator":Narrators.setDefault(this,a.getString("voice"));return true;
      case "narrator":if(ProductionService.running)throw new IOException("Wait until preparation pauses before changing its narrator");store.setNarrator(a.getString("book"),a.getString("voice"));return true;
      case "deleteBook":if(ProductionService.running)throw new IOException("Wait until story preparation pauses before deleting a story");stopReading(a.getString("book"));store.deleteBook(a.getString("book"));return true;
      case "revise":if(ProductionService.running)throw new IOException("Wait until preparation pauses before revising a chapter");String revised=store.revise(a.getString("book"),a.getString("chapter"),a.getString("changes"));startProduction(new JSONObject().put("book",revised),true);return revised;
      case "narrationEdition":if(ProductionService.running)throw new IOException("Wait until preparation pauses before changing recorded narration");String edition=store.narrationEdition(a.getString("book"),a.getString("voice"));startProduction(new JSONObject().put("book",edition).put("voice",a.getString("voice")).put("allNarration",true),false);return edition;
      case "writingStyle":store.setWritingStyle(a.getString("book"),a.getString("style"),a.optString("notes"));return true;
      case "penName":StoryExchange.setName(this,a.getString("name"));return StoryExchange.identity(this);
      case "styleSource":JSONObject style=WritingStyles.find(a.getString("style"));JSONObject source=style.getJSONArray("sources").getJSONObject(a.getInt("index"));String address=source.optString("url");if(!address.startsWith("https://"))throw new IOException("This profile is based on your saved writing guidance");main.post(()->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(address))));return true;
      case "shareStory":if(ProductionService.running)throw new IOException("Wait until story preparation pauses before sharing");String shared=new StoryExchange(store).sharedCopy(a.getString("book"));File storyFile=new StoryExchange(store).outbox(shared);Intent share=shareIntent(this,storyFile);main.post(()->{try{startActivity(Intent.createChooser(share,"Share your EverTale story"));}catch(Exception e){event("notice","No sharing app is available. Choose Save story file instead.");}});return new JSONObject().put("book",shared).put("message","Your collaborative copy is on the Shared Stories shelf");
      case "write":startProduction(a,true);return true;
      case "prepare":startProduction(a,false);return true;
      case "publish":store.publish(a.getString("book"),a.getString("chapter"));return true;
      case "importChapter":JSONObject draft;
        String content=a.getString("text").trim();if(content.startsWith("{"))draft=new JSONObject(content);else draft=plainChapter(a.optString("title","A new chapter"),content,store.getBook(a.getString("book")).getJSONObject("bible"));
        draft.put("writingStyle",WritingStyles.selected(store.getBook(a.getString("book"))));return store.addChapter(a.getString("book"),draft);
      case "fork":return store.fork(a.getString("book"),a.optInt("through",-1),a.optString("name","Alternate path"));
      case "bible":JSONObject bible=new JSONObject(a.getString("text"));store.edit(d2->LibraryStore.book(d2,a.getString("book")).put("bible",bible));return true;
      case "addGenre":String name=a.getString("name").trim();if(name.isEmpty()||name.length()>60)throw new IOException("Use a genre name of 1 to 60 characters");store.edit(x->{JSONArray genres=x.getJSONArray("genres");for(int i=0;i<genres.length();i++)if(genres.getString(i).equals(name))return;genres.put(name);});return true;
      case "configure":new Providers(this).configure(a);return true;
      case "prompt":return Providers.prompt(store.getBook(a.getString("book")),a.optString("direction"));
      case "copy":String text=a.getString("text");main.post(()->getSystemService(android.content.ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("EverTale",text)));return true;
      case "scenePrompt":if(ProductionService.running)throw new IOException("Wait until preparation pauses before changing an illustration request");store.setScenePrompt(a.getString("book"),a.getString("chapter"),a.getInt("scene"),a.getString("text"));return true;
      case "retryArt":if(ProductionService.running)throw new IOException("Wait until preparation pauses before retrying a scene");CommunityProvider.retryArt(store,a.getString("book"),a.getString("chapter"),a.getInt("scene"));return true;
      case "perchanceAuthor":String brief=Providers.prompt(store.getBook(a.getString("book")),a.optString("direction"));main.post(()->{getSystemService(android.content.ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("EverTale author brief",brief));try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://perchance.org/ai-story-generator")));}catch(Exception e){event("notice","No browser is available");}});return true;
      case "perchance":main.post(()->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://perchance.org/ai-text-to-image-generator")));}catch(Exception e){event("notice","No browser is available");}});return true;
      case "play":case "control":startPlayback(a);return true;
      case "bookmark":JSONObject position=PlaybackService.live!=null?PlaybackService.live.state():store.snapshot().getJSONObject("position");if(position.optString("book").isEmpty())throw new IOException("Open a chapter with saved narration first");long ms=position.has("position")?position.optLong("position"):position.optLong("ms");store.edit(x->x.getJSONArray("bookmarks").put(new JSONObject().put("id",LibraryStore.id()).put("book",position.getString("book")).put("chapter",position.getString("chapter")).put("ms",ms).put("label",a.optString("label","A place to return to")).put("createdAt",System.currentTimeMillis())));return true;
      case "pickImage":case "export":case "restore":case "speech":case "importStory":case "saveStory":
        if(pendingId!=null)throw new IOException("Finish the open file or voice dialog first");if(op.equals("saveStory")||op.equals("importStory")){if(ProductionService.running)throw new IOException("Wait until story preparation pauses before exchanging a story");}
        String chosenBook=op.equals("saveStory")?new StoryExchange(store).sharedCopy(a.getString("book")):a.optString("book");pendingId=request;pendingBook=chosenBook;pendingChapter=a.optString("chapter");pendingScene=a.optInt("scene",-1);main.post(()->picker(op));return PENDING;
      case "voices":return voices();
      default:throw new IOException("Unknown library action");
    }
  }
  private void startProduction(JSONObject a,boolean write)throws Exception{
    if(ProductionService.running)throw new IOException("A chapter is already being prepared");JSONObject book=store.getBook(a.getString("book"));boolean all=a.optBoolean("allNarration");
    String voice=a.optString("voice",book.optString("narrator",Narrators.defaultVoice(this)));
    if(!write&&!all&&!a.has("voice"))voice=store.getChapter(a.getString("book"),a.getString("chapter")).optString("voice",voice);
    Intent in=new Intent(this,ProductionService.class).putExtra("book",a.getString("book")).putExtra("direction",a.optString("direction")).putExtra("voice",voice).putExtra("allNarration",all);
    if(!write&&!all)in.putExtra("chapter",a.getString("chapter"));main.post(()->startForegroundService(in));
  }
  private void stopReading(String book)throws Exception{
    CountDownLatch stopped=new CountDownLatch(1);main.post(()->{try{if(PlaybackService.live!=null)PlaybackService.live.detach(book);}finally{stopped.countDown();}});
    if(!stopped.await(5,TimeUnit.SECONDS))throw new IOException("Playback is still closing; try deleting the story again");
  }
  private void startPlayback(JSONObject a)throws Exception{Intent in=new Intent(this,PlaybackService.class).putExtra("action",a.optString("action","play")).putExtra("book",a.optString("book",null)).putExtra("chapter",a.optString("chapter",null)).putExtra("position",a.optLong("position",0)).putExtra("speed",(float)a.optDouble("speed",1)).putExtra("minutes",a.optInt("minutes",0));main.post(()->{if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},91);startForegroundService(in);});}
  public static JSONObject plainChapter(String title,String text,JSONObject bible)throws Exception{
    if(text.length()<100||text.length()>60000)throw new IOException("Paste between 100 and 60,000 characters of story, or a structured chapter JSON");List<String> chunks=new ArrayList<>();String[] paragraphs=text.trim().split("\\n\\s*\\n");StringBuilder current=new StringBuilder();int target=Math.max(350,text.length()/4);for(String p:paragraphs){if(current.length()>target&&chunks.size()<10){chunks.add(current.toString().trim());current.setLength(0);}current.append(p).append("\n\n");}if(current.length()>0)chunks.add(current.toString().trim());if(chunks.size()==1){String t=chunks.get(0);int mid=t.lastIndexOf(' ',t.length()/2);if(mid<25)mid=t.length()/2;chunks.clear();chunks.add(t.substring(0,mid).trim());chunks.add(t.substring(mid).trim());}
    JSONArray scenes=new JSONArray();for(String p:chunks)scenes.put(new JSONObject().put("text",p).put("prompt","Paint a significant moment from this exact story scene. Preserve the story bible's character appearances and visual style. "+p.substring(0,Math.min(p.length(),1200))));
    JSONObject after=LibraryStore.copy(bible);after.getJSONArray("events").put("Imported chapter: "+title);return new JSONObject().put("title",title).put("summary",text.substring(0,Math.min(1200,text.length()))).put("bibleAfter",after).put("scenes",scenes).put("authorProvider","Imported story · review continuity bible");
  }
  private void picker(String op){try{
    Intent in;int code;
    if(op.equals("speech")){in=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM).putExtra(RecognizerIntent.EXTRA_PROMPT,"Tell the author your idea");startActivityForResult(in,24);return;}
    if(op.equals("export")||op.equals("saveStory")){in=new Intent(Intent.ACTION_CREATE_DOCUMENT).setType(op.equals("saveStory")?StoryExchange.MIME:"application/zip").putExtra(Intent.EXTRA_TITLE,op.equals("saveStory")?"EverTale-Shared-Story.evertale":"EverTale-Library.zip");code=op.equals("saveStory")?26:22;}
    else{in=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType(op.equals("pickImage")?"image/*":op.equals("importStory")?"*/*":"application/zip");code=op.equals("pickImage")?21:op.equals("importStory")?25:23;}
    in.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(in,code);
  }catch(Exception e){String id=pendingId;pendingId=null;reply(id,null,new IOException(op.equals("speech")?"Voice input is unavailable; you can type your idea":"No file picker is available"));}}
  protected void onActivityResult(int code,int result,Intent data){super.onActivityResult(code,result,data);if(code<21||code>26)return;String id=pendingId,b=pendingBook,c=pendingChapter;int index=pendingScene;pendingId=null;if(id==null)return;if(result!=RESULT_OK||data==null){reply(id,false,null);return;}
    io.execute(()->{try{Object value=true;
      if(code==21){String p;try(InputStream in=getContentResolver().openInputStream(data.getData())){p=store.image(in);}if(index<0)store.edit(d->LibraryStore.book(d,b).put("cover",p));else store.assignImage(b,c,index,p,"Imported illustration");}
      else if(code==22){try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"w")){LibraryBackup.export(store,out);}}
      else if(code==23){if(ProductionService.running)throw new IOException("Wait until chapter preparation pauses before restoring");if(PlaybackService.live!=null)PlaybackService.live.pause();try(InputStream in=getContentResolver().openInputStream(data.getData())){value=LibraryBackup.restore(store,in);}}
      else if(code==25){try(InputStream in=getContentResolver().openInputStream(data.getData())){value=new StoryExchange(store).receive(in);}}
      else if(code==26){try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"w")){new StoryExchange(store).export(b,out);}value=new JSONObject().put("book",b).put("message","Your story file is ready to share");}
      else{ArrayList<String> words=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);value=words==null||words.isEmpty()?"":words.get(0);}reply(id,value,null);
    }catch(Exception e){reply(id,null,e);}});
  }
  public static Intent shareIntent(Context context,File file){
    Uri uri=new Uri.Builder().scheme("content").authority(context.getPackageName()+".share").appendPath("stories").appendPath(file.getName()).build();
    Intent intent=new Intent(Intent.ACTION_SEND).setType(StoryExchange.MIME).putExtra(Intent.EXTRA_STREAM,uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);intent.setClipData(ClipData.newUri(context.getContentResolver(),"EverTale shared story",uri));return intent;
  }
  private void receiveIntent(Intent intent)throws Exception {
    if(intent==null||!(Intent.ACTION_VIEW.equals(intent.getAction())||Intent.ACTION_SEND.equals(intent.getAction())))return;
    if(ProductionService.running)throw new IOException("Open the shared story again after chapter preparation pauses");
    Uri uri=Intent.ACTION_SEND.equals(intent.getAction())?(Uri)intent.getParcelableExtra(Intent.EXTRA_STREAM):intent.getData();
    if(uri==null||!"content".equals(uri.getScheme()))throw new IOException("Choose the story file using Shared Stories → Import story");
    try(InputStream in=getContentResolver().openInputStream(uri)){incomingStory=new StoryExchange(store).receive(in);}event("story-arrived","");
  }
  protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);io.execute(()->{try{if(store==null)store=LibraryStore.get(this);receiveIntent(intent);}catch(Exception e){event("notice",e.getMessage());}});}
  private JSONArray voices()throws Exception{JSONArray list=Narrators.catalog();CountDownLatch ready=new CountDownLatch(1);final TextToSpeech[] t={null};final int[] status={-1};main.post(()->t[0]=new TextToSpeech(this,s->{status[0]=s;ready.countDown();}));if(!ready.await(15,TimeUnit.SECONDS)||status[0]!=0){if(t[0]!=null)t[0].shutdown();return list;}try{Set<Voice> all=t[0].getVoices();if(all!=null)for(Voice v:all)if(!v.isNetworkConnectionRequired())list.put(new JSONObject().put("id",v.getName()).put("name",v.getName()+" · "+v.getLocale()));}finally{t[0].shutdown();}return list;}
  public void onBackPressed(){if(web!=null)web.evaluateJavascript("window.__back()",null);else super.onBackPressed();}
  protected void onDestroy(){if(web!=null){web.removeJavascriptInterface("EverTaleNative");web.destroy();web=null;}io.shutdown();super.onDestroy();}
}
