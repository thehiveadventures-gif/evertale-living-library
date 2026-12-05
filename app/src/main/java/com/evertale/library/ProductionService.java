package com.evertale.library;

import android.app.*;
import android.content.*;
import android.os.*;
import java.io.*;
import java.nio.file.Files;
import java.util.concurrent.*;
import org.json.*;

/** A resumable chapter pipeline; each successful asset is committed before the next starts. */
public final class ProductionService extends Service {
  public static volatile boolean running;public static volatile String progress="",bookId="";private final ExecutorService worker=Executors.newSingleThreadExecutor();
  public void onCreate(){super.onCreate();getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel("production","Story preparation",NotificationManager.IMPORTANCE_LOW));}
  private void notice(String message){progress=message;Notification n=new Notification.Builder(this,"production").setSmallIcon(R.drawable.icon).setContentTitle("EverTale · preparing your book").setContentText(message).setOnlyAlertOnce(true).setOngoing(true).build();startForeground(8,n);}
  public int onStartCommand(Intent in,int flags,int startId){if(in==null){stopSelf();return START_NOT_STICKY;}if(running)return START_NOT_STICKY;running=true;notice("Opening the Author’s Desk");String book=in.getStringExtra("book"),chapter=in.getStringExtra("chapter"),direction=in.getStringExtra("direction"),voice=in.getStringExtra("voice");
    bookId=book;worker.execute(()->{String current=chapter;try{LibraryStore store=LibraryStore.get(this);Providers providers=new Providers(this);
      if(in.getBooleanExtra("allNarration",false)){
        JSONArray chapters=store.getBook(book).getJSONArray("chapters");for(int i=0;i<chapters.length();i++){
          current=chapters.getJSONObject(i).getString("id");prepare(this,store,providers,book,current,voice==null?Narrators.defaultVoice(this):voice,this::notice);
          if(!store.getChapter(book,current).optString("status").equals("published"))break;
        }
      }else{
      if(current==null||current.isEmpty()){
        final String creativeDirection=direction==null||direction.trim().isEmpty()?store.getBook(book).optString("pendingDirection",""):direction;
        store.edit(d->LibraryStore.book(d,book).put("pendingDirection",creativeDirection).put("job","Author is writing").remove("error"));
        notice("Writing the next installment");JSONObject draft=providers.write(store.getBook(book),creativeDirection,this::notice);current=store.addChapter(book,draft);
        store.edit(d->LibraryStore.book(d,book).put("job","").put("pendingDirection",""));
      }
      prepare(this,store,providers,book,current,voice==null?store.getBook(book).optString("narrator",Narrators.defaultVoice(this)):voice,this::notice);
      }
    }catch(Throwable e){String message=readable(e);progress=message;try{LibraryStore s=LibraryStore.get(this);final String c=current;s.edit(d->{JSONObject b=LibraryStore.book(d,book);b.put("job","").put("error",message);if(c!=null&&!c.isEmpty()){JSONObject ch=LibraryStore.chapter(b,c);ch.put("phase","Preparation paused").put("error",message);}});}catch(Exception ignored){}
    }finally{running=false;bookId="";stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();}});return START_NOT_STICKY;
  }
  public interface Progress {void update(String s);}
  interface Artist {JSONObject illustrate(JSONObject book,JSONObject scene,int index,Progress progress)throws Exception;}
  public static void prepare(Context context,LibraryStore store,Providers providers,String b,String c,String voice,Progress progress)throws Exception{
    prepareWithArtist(context,store,providers::illustrate,b,c,voice,progress);
  }
  static void prepareWithArtist(Context context,LibraryStore store,Artist artist,String b,String c,String voice,Progress progress)throws Exception{
    JSONObject ch=store.getChapter(b,c);if(ch.optString("status").equals("published"))return;
    final String legacyError=ch.optString("error");
    store.editChapter(b,c,v->v.put("voice",voice));JSONArray scenes=ch.getJSONArray("scenes");
    // Listening depends on verified local narration, never on an online artist completing its queue.
    LiltNarrator narrator=null;
    try{
      for(int i=0;i<scenes.length();i++){
        final int index=i;JSONObject scene=store.getChapter(b,c).getJSONArray("scenes").getJSONObject(i);
        if(!validNarration(store,scene,voice)){
          progress.update((voice.equals(Narrators.MALE)?"Bruno":"Lilt")+" is narrating scene "+(i+1)+" of "+scenes.length());store.editChapter(b,c,v->v.put("phase","Narrating scene "+(index+1)));
          if(narrator==null)narrator=new LiltNarrator(context);
          File generated=narrator.synthesize(scene.getString("text"),voice);String path;try{path=store.asset(Files.readAllBytes(generated.toPath()),"wav");}finally{generated.delete();}long duration=store.duration(path);store.editChapter(b,c,v->v.getJSONArray("scenes").getJSONObject(index).put("audio",path).put("durationMs",duration).put("narrator",voice).put("speechTextVersion",SpeechText.VERSION));
        }
      }
    }finally{if(narrator!=null)narrator.close();}
    store.verifyAudio(store.getChapter(b,c));
    store.edit(d->{LibraryStore.chapter(LibraryStore.book(d,b),c).put("phase","Ready to listen · preparing illustrations").remove("error");LibraryStore.book(d,b).remove("error");});
    progress.update("Your narration is ready · preparing illustrations");
    for(int i=0;i<scenes.length();i++){
      final int index=i;JSONObject scene=store.getChapter(b,c).getJSONArray("scenes").getJSONObject(i);
      if(validAsset(store,scene.optString("image")))continue;
      JSONObject task=scene.optJSONObject("artTask");String kind=scene.optString("artErrorKind");
      // 0.4 used the same decline message for several failures. Keep its failed request for review.
      boolean legacy=task!=null&&task.optBoolean("failed")&&legacyError.startsWith("The online service declined this scene");
      if(legacy){store.editChapter(b,c,v->v.getJSONArray("scenes").getJSONObject(index).put("artErrorKind","needs-attention").put("artErrorPrompt",scene.getString("prompt")).put("artError","This saved illustration request needs attention. Edit its art description or retry this illustration."));continue;}
      if((kind.equals("declined")||kind.equals("needs-attention"))&&scene.optString("artErrorPrompt").equals(scene.getString("prompt")))continue;
      progress.update("Ready to listen · illustrating scene "+(i+1)+" of "+scenes.length());store.editChapter(b,c,v->v.put("phase","Ready to listen · illustrating scene "+(index+1)));
      try{
        JSONObject bk=store.getBook(b);bk.put("bible",ch.getJSONObject("bibleAfter"));JSONObject result=artist.illustrate(bk,scene,i,progress);
        store.edit(d->{JSONObject book=LibraryStore.book(d,b),item=LibraryStore.chapter(book,c).getJSONArray("scenes").getJSONObject(index);java.util.Iterator<String> keys=result.keys();while(keys.hasNext()){String k=keys.next();item.put(k,result.get(k));}for(String field:new String[]{"artTask","artErrorKind","artErrorPrompt","artError"})item.remove(field);if(result.has("communityModel"))book.put("illustrationModel",result.getString("communityModel"));if(book.optString("cover").isEmpty())book.put("cover",result.getString("image"));});
      }catch(Exception e){final String message=readable(e);store.editChapter(b,c,v->v.getJSONArray("scenes").getJSONObject(index).put("artError",message).put("artErrorKind",e instanceof CommunityProvider.GenerationDeclined?"declined":"retryable").put("artErrorPrompt",scene.getString("prompt")));}
    }
    StringBuilder missing=new StringBuilder();JSONArray latest=store.getChapter(b,c).getJSONArray("scenes");for(int i=0;i<latest.length();i++)if(!validAsset(store,latest.getJSONObject(i).optString("image"))){if(missing.length()>0)missing.append(", ");missing.append(i+1);}
    if(missing.length()>0){final String message="Your saved narration is ready to listen to. Illustrations are pending for scenes "+missing+". See each scene for details.";store.editChapter(b,c,v->v.put("phase","Ready to listen · illustrations pending").put("error",message));progress.update("Ready to listen · illustrations pending");return;}
    progress.update("Verifying every offline asset");store.publish(b,c);store.edit(d->LibraryStore.book(d,b).remove("error"));progress.update("Your illustrated chapter is ready offline");
  }
  private static boolean validNarration(LibraryStore store,JSONObject scene,String voice){try{return (!SpeechText.hasFormatting(scene.optString("text"))||scene.optInt("speechTextVersion")>=SpeechText.VERSION)&&voice.equals(scene.optString("narrator","lilt"))&&validAsset(store,scene.optString("audio"))&&Math.abs(store.duration(scene.getString("audio"))-scene.optLong("durationMs"))<=100;}catch(Exception e){return false;}}
  private static boolean validAsset(LibraryStore store,String path){try{if(path.isEmpty()||!store.file(path).isFile())return false;store.verifyHash(path);return true;}catch(Exception e){return false;}}
  private static String readable(Throwable e){if(e instanceof java.lang.reflect.InvocationTargetException&&e.getCause()!=null)e=e.getCause();String message=e.getMessage();return message==null?"Preparation stopped ("+e.getClass().getSimpleName()+"). Your completed scenes are saved; retry to continue.":message;}
  public void onDestroy(){worker.shutdown();super.onDestroy();}
  public IBinder onBind(Intent in){return null;}
}
