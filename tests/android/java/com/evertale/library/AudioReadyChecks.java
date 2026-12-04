package com.evertale.library;

import android.app.*;
import android.content.*;
import android.media.session.*;
import android.os.*;
import java.io.*;
import org.json.*;

/** Reproduces saved narration with missing/refused artwork using real Android media. */
public final class AudioReadyChecks {
  private static void need(boolean value,String why)throws Exception{if(!value)throw new Exception(why);}
  private static void waitFor(java.util.concurrent.Callable<Boolean> condition)throws Exception{long end=SystemClock.elapsedRealtime()+20000;while(SystemClock.elapsedRealtime()<end){if(condition.call())return;Thread.sleep(150);}throw new IOException("Timed out waiting for draft playback");}
  private static JSONObject template(Context ctx)throws Exception{try(InputStream in=ctx.getAssets().open("welcome.json")){return new JSONObject(LibraryStore.read(in,100000)).getJSONArray("chapters").getJSONObject(0);}}
  private static void copyAudio(LibraryStore store,String b,String c,JSONObject source)throws Exception{store.editChapter(b,c,ch->{ch.put("voice","lilt");for(int i=0;i<ch.getJSONArray("scenes").length();i++){JSONObject from=source.getJSONArray("scenes").getJSONObject(i),to=ch.getJSONArray("scenes").getJSONObject(i);to.put("audio",from.getString("audio")).put("durationMs",from.getLong("durationMs")).put("narrator","lilt");}});}
  private static void rejected(LibraryStore store,JSONObject ch)throws Exception{boolean blocked=false;try{store.verifyAudio(ch);}catch(Exception expected){blocked=true;}need(blocked,"Unusable narration passed native validation");}
  public static void run(Instrumentation inst,MainActivity screen,StoryExchangeChecks.Runner runner)throws Exception {
    Context ctx=inst.getTargetContext();final MainActivity[] active={screen};LibraryStore store=LibraryStore.get(ctx);JSONObject welcome=store.getChapter("welcome-lanterns","welcome-chapter-one");final String[] book={""},chapter={""},next={""};
    java.lang.reflect.Method perform=MainActivity.class.getDeclaredMethod("perform",String.class,JSONObject.class,String.class);perform.setAccessible(true);
    runner.check("Existing narrated draft is listenable without images or a manifest migration",()->{
      book[0]=store.createBook("Mystery","Synthetic audio-ready recovery fixture.",WritingStyles.DEFAULT,"lilt");chapter[0]=store.addChapter(book[0],template(ctx));copyAudio(store,book[0],chapter[0],welcome);
      store.assignImage(book[0],chapter[0],0,welcome.getJSONArray("scenes").getJSONObject(0).getString("image"),"Fixture cover");
      store.editChapter(book[0],chapter[0],ch->{ch.put("error","The online service declined this scene. Adjust its direction or choose another provider.").put("phase","Narration saved · add illustrations");ch.getJSONArray("scenes").getJSONObject(1).put("artTask",new JSONObject().put("failed",true));});
      String before=store.snapshot().toString();JSONObject ui=(JSONObject)perform.invoke(active[0],"state",new JSONObject(),"audio-ready-state");JSONObject shown=LibraryStore.chapter(LibraryStore.book(ui,book[0]),chapter[0]);need(shown.getBoolean("canListen"),"Existing draft has no Listen affordance");store.verifyAudio(shown);need(store.snapshot().toString().equals(before),"Deriving readiness rewrote the library");
      boolean blocked=false;try{store.publish(book[0],chapter[0]);}catch(Exception expected){blocked=true;}need(blocked&&store.getChapter(book[0],chapter[0]).getString("status").equals("draft"),"Listening readiness weakened illustrated publication");
    });
    runner.check("Draft listening rejects absent, damaged, mismatched-voice and incorrect-timing audio",()->{
      JSONObject ch=store.getChapter(book[0],chapter[0]);JSONObject missing=LibraryStore.copy(ch);missing.getJSONArray("scenes").getJSONObject(1).put("audio","");need(!store.hasNarration(missing),"Missing recording looks ready");rejected(store,missing);
      JSONObject voice=LibraryStore.copy(ch);voice.getJSONArray("scenes").getJSONObject(1).put("narrator","bruno");need(!store.hasNarration(voice),"Mixed narrator looks ready");rejected(store,voice);
      JSONObject bad=LibraryStore.copy(ch);String path=store.asset("not a playable recording".getBytes("UTF-8"),"wav");bad.getJSONArray("scenes").getJSONObject(1).put("audio",path);rejected(store,bad);
      JSONObject timing=LibraryStore.copy(ch);JSONObject scene=timing.getJSONArray("scenes").getJSONObject(1);scene.put("durationMs",scene.getLong("durationMs")+1000);rejected(store,timing);
    });
    runner.check("Offline draft playback seeks across missing illustrations and survives Activity close",()->{
      ctx.startForegroundService(new Intent(ctx,PlaybackService.class).putExtra("action","play").putExtra("book",book[0]).putExtra("chapter",chapter[0]));waitFor(()->PlaybackService.live!=null&&PlaybackService.live.state().optString("chapter").equals(chapter[0])&&PlaybackService.live.state().optBoolean("playing"));
      long boundary=welcome.getJSONArray("scenes").getJSONObject(0).getLong("durationMs");inst.runOnMainSync(()->PlaybackService.live.seekChapter(boundary+1000));waitFor(()->PlaybackService.live.state().optInt("scene")==1);need(PlaybackService.live.state().optString("error").isEmpty(),"Missing art stopped playback");
      long at=PlaybackService.live.position();inst.runOnMainSync(()->active[0].finish());Thread.sleep(1000);need(PlaybackService.live.state().optBoolean("playing")&&PlaybackService.live.position()>at,"Draft audio stopped with Activity");
    });
    runner.check("Draft bookmarks, saved position, MediaSession and chapter navigation work",()->{
      active[0]=(MainActivity)inst.startActivitySync(new Intent(ctx,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));Thread.sleep(500);
      perform.invoke(active[0],"bookmark",new JSONObject().put("label","Audio-only draft bookmark"),"draft-bookmark");JSONObject mark=store.snapshot().getJSONArray("bookmarks").getJSONObject(store.snapshot().getJSONArray("bookmarks").length()-1);need(mark.getString("chapter").equals(chapter[0]),"Draft bookmark lost chapter");
      inst.getUiAutomation().adoptShellPermissionIdentity("android.permission.MEDIA_CONTENT_CONTROL");MediaController controller=null;try{for(MediaController item:ctx.getSystemService(MediaSessionManager.class).getActiveSessions(null))if(item.getPackageName().equals(ctx.getPackageName()))controller=item;}finally{inst.getUiAutomation().dropShellPermissionIdentity();}need(controller!=null,"Draft has no media session");
      controller.getTransportControls().pause();waitFor(()->!PlaybackService.live.state().optBoolean("playing"));long saved=store.snapshot().getJSONObject("position").getLong("ms");need(saved>1000,"Draft position not saved");controller.getTransportControls().play();waitFor(()->PlaybackService.live.state().optBoolean("playing"));
      next[0]=store.addChapter(book[0],template(ctx));copyAudio(store,book[0],next[0],welcome);controller.getTransportControls().skipToNext();waitFor(()->PlaybackService.live.state().optString("chapter").equals(next[0]));controller.getTransportControls().skipToPrevious();waitFor(()->PlaybackService.live.state().optString("chapter").equals(chapter[0]));inst.runOnMainSync(()->PlaybackService.live.pause());
      ctx.startForegroundService(new Intent(ctx,PlaybackService.class).putExtra("action","play").putExtra("book",book[0]).putExtra("chapter",chapter[0]).putExtra("position",saved));waitFor(()->PlaybackService.live.state().optBoolean("playing")&&PlaybackService.live.position()>=saved);inst.runOnMainSync(()->PlaybackService.live.pause());inst.runOnMainSync(()->active[0].finish());
    });
    final String[] pipelineBook={""},pipelineChapter={""},savedAudio={""};final long[] modified={0};final int[] attempts={0,0,0};
    runner.check("Audio-first preparation saves real Bruno narration before artist and continues after refusal",()->{
      pipelineBook[0]=store.createBook("Adventure","A clock keeper opens her shop.",WritingStyles.DEFAULT,"bruno");JSONObject draft=template(ctx);String[] prose={"Mira opened the shop and watched the morning light touch the clock.","A neighbor brought a small brass bell wrapped in a woolen cloth.","Together they listened for the sound of the missing hour."};for(int i=0;i<3;i++)draft.getJSONArray("scenes").getJSONObject(i).put("text",prose[i]);pipelineChapter[0]=store.addChapter(pipelineBook[0],draft);
      ProductionService.prepareWithArtist(ctx,store,(b,s,i,p)->{store.verifyAudio(store.getChapter(pipelineBook[0],pipelineChapter[0]));attempts[i]++;if(i==0)throw new CommunityProvider.GenerationDeclined();return new JSONObject().put("image",welcome.getJSONArray("scenes").getJSONObject(i).getString("image")).put("imageProvider","Synthetic failure-recovery fixture");},pipelineBook[0],pipelineChapter[0],"bruno",p->{});
      JSONObject ch=store.getChapter(pipelineBook[0],pipelineChapter[0]);need(store.hasNarration(ch)&&ch.getString("status").equals("draft"),"Incomplete art blocked audio or marked chapter published");for(int i=0;i<3;i++)need(attempts[i]==1,"Later scene was skipped after refusal");need(!ch.getJSONArray("scenes").getJSONObject(2).getString("image").isEmpty(),"Later artwork was not saved");savedAudio[0]=ch.getJSONArray("scenes").getJSONObject(0).getString("audio");modified[0]=store.file(savedAudio[0]).lastModified();
    });
    runner.check("Resume preserves saved audio and does not automatically resubmit a declined scene",()->{
      ProductionService.prepareWithArtist(ctx,store,(b,s,i,p)->{throw new Exception("Declined scene was automatically resubmitted");},pipelineBook[0],pipelineChapter[0],"bruno",p->{});
      JSONObject ch=store.getChapter(pipelineBook[0],pipelineChapter[0]);need(store.file(savedAudio[0]).lastModified()==modified[0]&&ch.getJSONArray("scenes").getJSONObject(0).getString("audio").equals(savedAudio[0]),"Resume regenerated saved audio");need(ch.getJSONArray("scenes").getJSONObject(0).getString("artErrorKind").equals("declined"),"Resume lost the refusal");
    });
    runner.check("Editing a missing scene art description preserves prose, audio and finished art and can complete publication",()->{
      JSONObject before=store.getChapter(pipelineBook[0],pipelineChapter[0]),first=before.getJSONArray("scenes").getJSONObject(0);store.setScenePrompt(pipelineBook[0],pipelineChapter[0],0,"Morning light over a clock keeper's quiet workshop, a brass clock on the table.");JSONObject edited=store.getChapter(pipelineBook[0],pipelineChapter[0]).getJSONArray("scenes").getJSONObject(0);need(!edited.has("artErrorKind")&&!edited.has("artTask")&&edited.getString("audio").equals(first.getString("audio"))&&edited.getString("text").equals(first.getString("text")),"Editing art damaged story or narration");
      ProductionService.prepareWithArtist(ctx,store,(b,s,i,p)->{need(i==0,"Completed artwork regenerated");return new JSONObject().put("image",welcome.getJSONArray("scenes").getJSONObject(0).getString("image")).put("imageProvider","Synthetic edited-description fixture");},pipelineBook[0],pipelineChapter[0],"bruno",p->{});
      JSONObject done=store.getChapter(pipelineBook[0],pipelineChapter[0]);store.verifyMedia(done);need(done.getString("status").equals("published")&&store.file(savedAudio[0]).lastModified()==modified[0],"Recovered chapter was not published or audio changed");boolean blocked=false;try{store.setScenePrompt(pipelineBook[0],pipelineChapter[0],0,"Attempt to change a fully published illustration.");}catch(Exception expected){blocked=true;}need(blocked,"Published illustration changed in place");
    });
    runner.check("Legacy declined-image draft keeps recordings and reviews that scene while trying later artwork",()->{
      final int[] later={0};String before=store.getChapter(book[0],chapter[0]).getJSONArray("scenes").getJSONObject(0).getString("audio");ProductionService.prepareWithArtist(ctx,store,(b,s,i,p)->{need(i==2,"Legacy failed request was silently submitted again");later[0]++;return new JSONObject().put("image",welcome.getJSONArray("scenes").getJSONObject(i).getString("image")).put("imageProvider","Synthetic legacy recovery fixture");},book[0],chapter[0],"lilt",p->{});
      JSONObject ch=store.getChapter(book[0],chapter[0]);need(later[0]==1&&ch.getJSONArray("scenes").getJSONObject(1).getString("artErrorKind").equals("needs-attention"),"Legacy request was not kept for review");need(ch.getJSONArray("scenes").getJSONObject(0).getString("audio").equals(before)&&store.hasNarration(ch),"Legacy narration was lost");
    });
  }
}
