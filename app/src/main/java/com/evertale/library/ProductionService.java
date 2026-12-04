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
  public static void prepare(Context context,LibraryStore store,Providers providers,String b,String c,String voice,Progress progress)throws Exception{
    JSONObject ch=store.getChapter(b,c);if(ch.optString("status").equals("published"))return;
    String savedVoice=ch.optString("voice","lilt");boolean change=!savedVoice.equals(voice);store.editChapter(b,c,v->v.put("voice",voice));JSONArray scenes=ch.getJSONArray("scenes");
    // Images are independent jobs. Missing artist configuration does not discard speech work.
    String artError="";
    for(int i=0;i<scenes.length();i++){
      final int index=i;JSONObject s=store.getChapter(b,c).getJSONArray("scenes").getJSONObject(i);
      if(!validAsset(store,s.optString("image"))){
        progress.update("Illustrating scene "+(i+1)+" of "+scenes.length());store.editChapter(b,c,v->v.put("phase","Illustrating scene "+(index+1)));
        try{JSONObject bk=store.getBook(b);bk.put("bible",ch.getJSONObject("bibleAfter"));JSONObject result=providers.illustrate(bk,s,i,progress);store.edit(d->{JSONObject book=LibraryStore.book(d,b),scene=LibraryStore.chapter(book,c).getJSONArray("scenes").getJSONObject(index);java.util.Iterator<String> keys=result.keys();while(keys.hasNext()){String k=keys.next();scene.put(k,result.get(k));}scene.remove("artTask");if(result.has("communityModel"))book.put("illustrationModel",result.getString("communityModel"));if(book.optString("cover").isEmpty())book.put("cover",result.getString("image"));});}
        catch(Exception e){artError=e.getMessage();break;}
      }
    }
    try(LiltNarrator narrator=new LiltNarrator(context)){
      for(int i=0;i<scenes.length();i++){
        final int index=i;JSONObject s=store.getChapter(b,c).getJSONArray("scenes").getJSONObject(i);
        if(!voice.equals(s.optString("narrator","lilt"))||!validAsset(store,s.optString("audio"))){
          progress.update((voice.equals(Narrators.MALE)?"Bruno":"Lilt")+" is narrating scene "+(i+1)+" of "+scenes.length());store.editChapter(b,c,v->v.put("phase","Narrating scene "+(index+1)));
          File generated=narrator.synthesize(s.getString("text"),voice);String path;try{path=store.asset(Files.readAllBytes(generated.toPath()),"wav");}finally{generated.delete();}long duration=store.duration(path);store.editChapter(b,c,v->v.getJSONArray("scenes").getJSONObject(index).put("audio",path).put("durationMs",duration).put("narrator",voice));
        }
      }
    }
    if(!artError.isEmpty()){final String error=artError;store.editChapter(b,c,v->v.put("phase","Narration saved · add illustrations").put("error",error));return;}
    progress.update("Verifying every offline asset");store.publish(b,c);store.edit(d->LibraryStore.book(d,b).remove("error"));progress.update("Your chapter is ready offline");
  }
  private static boolean validAsset(LibraryStore store,String path){try{if(path.isEmpty()||!store.file(path).isFile())return false;store.verifyHash(path);return true;}catch(Exception e){return false;}}
  private static String readable(Throwable e){if(e instanceof java.lang.reflect.InvocationTargetException&&e.getCause()!=null)e=e.getCause();String message=e.getMessage();return message==null?"Preparation stopped ("+e.getClass().getSimpleName()+"). Your completed scenes are saved; retry to continue.":message;}
  public void onDestroy(){worker.shutdown();super.onDestroy();}
  public IBinder onBind(Intent in){return null;}
}
