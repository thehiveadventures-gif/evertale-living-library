package com.evertale.library;

import android.app.*;
import android.content.*;
import android.media.*;
import android.media.session.*;
import android.os.*;
import org.json.*;

/** Native playback survives Activity/WebView destruction. Scenes follow real audio positions. */
public final class PlaybackService extends Service {
  public static volatile PlaybackService live;
  private LibraryStore store; private MediaPlayer player; private MediaSession session; private AudioFocusRequest focus;
  private final Handler main=new Handler(Looper.getMainLooper());
  private String bookId="",chapterId="",error="";private volatile int scene;private volatile float speed=1;private volatile boolean playing,ended;private long sleepAt,lastSave;
  private JSONObject chapter;private long duration,totalPosition;private boolean abandonOnPause=true;
  public void onCreate(){super.onCreate();live=this;try{store=LibraryStore.get(this);}catch(Exception e){stopSelf();return;}
    getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel("reading","EverTale narration",NotificationManager.IMPORTANCE_LOW));
    session=new MediaSession(this,"EverTale");session.setCallback(new MediaSession.Callback(){
      public void onPlay(){resume();}public void onPause(){pause();}public void onStop(){pause();stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();}
      public void onSeekTo(long ms){seekChapter(ms);}public void onFastForward(){seekChapter(position()+15000);}public void onRewind(){seekChapter(position()-15000);}
      public void onSkipToNext(){nextChapter(1);}public void onSkipToPrevious(){nextChapter(-1);}public void onSetPlaybackSpeed(float rate){setSpeed(rate);}
    });session.setFlags(MediaSession.FLAG_HANDLES_MEDIA_BUTTONS|MediaSession.FLAG_HANDLES_TRANSPORT_CONTROLS);session.setActive(true);
    AudioAttributes attr=new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build();
    focus=new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN).setAudioAttributes(attr).setOnAudioFocusChangeListener(change->{if(change<0)pause();}).build();
    main.post(tick);
  }
  public int onStartCommand(Intent in,int flags,int startId){
    startForeground(7,notification());if(in==null)return START_NOT_STICKY;
    String action=in.getStringExtra("action");if(action==null)action="play";
    try{switch(action){
      case "play":String b=in.getStringExtra("book"),c=in.getStringExtra("chapter");if(b!=null&&c!=null&&(!b.equals(bookId)||!c.equals(chapterId)||player==null)){load(b,c,in.getLongExtra("position",0));}else if(in.hasExtra("position")){seekChapter(in.getLongExtra("position",position()));}resume();break;
      case "toggle":if(playing)pause();else resume();break;case "pause":pause();break;
      case "seek":seekChapter(in.getLongExtra("position",0));break;
      case "forward":seekChapter(position()+15000);break;case "rewind":seekChapter(position()-15000);break;
      case "next":nextChapter(1);break;case "previous":nextChapter(-1);break;
      case "speed":setSpeed(in.getFloatExtra("speed",1));break;
      case "sleep":sleepAt=in.getIntExtra("minutes",0)>0?SystemClock.elapsedRealtime()+in.getIntExtra("minutes",0)*60000L:0;break;
    }}catch(Exception e){error=e.getMessage();pause();}
    updateSession();return START_NOT_STICKY;
  }
  private void load(String b,String c,long seek)throws Exception{
    JSONObject next=store.getChapter(b,c);if(!next.optString("status").equals("published"))throw new IllegalStateException("Prepare this chapter for offline listening first");
    store.verifyMedia(next);pause();bookId=b;chapterId=c;chapter=next;duration=0;JSONArray scenes=chapter.getJSONArray("scenes");for(int i=0;i<scenes.length();i++)duration+=scenes.getJSONObject(i).getLong("durationMs");scene=0;totalPosition=0;ended=false;error="";seekChapter(seek);
  }
  private long start(int index)throws Exception{long n=0;JSONArray a=chapter.getJSONArray("scenes");for(int i=0;i<index;i++)n+=a.getJSONObject(i).getLong("durationMs");return n;}
  private void openScene(int index,int at)throws Exception{
    if(player!=null){player.release();player=null;}scene=index;JSONObject s=chapter.getJSONArray("scenes").getJSONObject(scene);
    MediaPlayer p=new MediaPlayer();p.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());p.setWakeMode(this,PowerManager.PARTIAL_WAKE_LOCK);p.setDataSource(store.file(s.getString("audio")).getAbsolutePath());p.prepare();p.setPlaybackParams(new PlaybackParams().setSpeed(speed));p.pause();p.seekTo(Math.min(at,Math.max(0,p.getDuration()-1)),MediaPlayer.SEEK_CLOSEST);player=p;
    p.setOnCompletionListener(mp->{try{if(scene+1<chapter.getJSONArray("scenes").length()){openScene(scene+1,0);resume();}else{playing=false;ended=true;totalPosition=duration;persist();updateSession();}}catch(Exception e){error=e.getMessage();pause();}});
    p.setOnErrorListener((mp,what,extra)->{error="Narration could not play. Reopen this chapter or restore its audio.";pause();return true;});
  }
  public long position(){try{return chapter==null?0:ended?duration:player==null?totalPosition:start(scene)+player.getCurrentPosition();}catch(Exception e){return totalPosition;}}
  public void seekChapter(long ms){if(chapter==null)return;boolean was=playing;try{long target=Math.max(0,Math.min(ms,Math.max(0,duration-1)));JSONArray a=chapter.getJSONArray("scenes");long offset=0;int index=0;for(;index<a.length()-1;index++){long length=a.getJSONObject(index).getLong("durationMs");if(target<offset+length)break;offset+=length;}ended=false;openScene(index,(int)(target-offset));totalPosition=target;if(was)resume();else playing=false;persist();updateSession();}catch(Exception e){error=e.getMessage();pause();}}
  public void resume(){if(player==null)return;if(ended){seekChapter(0);ended=false;}if(getSystemService(AudioManager.class).requestAudioFocus(focus)!=AudioManager.AUDIOFOCUS_REQUEST_GRANTED){error="Another app is using audio. Tap play again when it finishes.";return;}try{player.start();playing=true;error="";startForeground(7,notification());updateSession();}catch(Exception e){error="Could not start narration";pause();}}
  public void pause(){try{if(player!=null&&player.isPlaying())player.pause();}catch(Exception ignored){}playing=false;persist();if(focus!=null&&abandonOnPause)getSystemService(AudioManager.class).abandonAudioFocusRequest(focus);updateSession();}
  public void detach(String book){
    if(!bookId.equals(book))return;pause();if(player!=null){player.release();player=null;}bookId="";chapterId="";chapter=null;duration=0;totalPosition=0;ended=false;error="";updateSession();stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();
  }
  public void setSpeed(float v){speed=Math.max(.5f,Math.min(2f,v));if(player!=null)try{player.setPlaybackParams(new PlaybackParams().setSpeed(speed));if(!playing)player.pause();}catch(Exception e){error="This audio route cannot change speed";}updateSession();}
  private void nextChapter(int step){try{JSONArray a=store.getBook(bookId).getJSONArray("chapters");for(int i=0;i<a.length();i++)if(a.getJSONObject(i).getString("id").equals(chapterId)){int j=i+step;if(j>=0&&j<a.length()&&a.getJSONObject(j).optString("status").equals("published")){load(bookId,a.getJSONObject(j).getString("id"),0);resume();}return;}}catch(Exception e){error=e.getMessage();}}
  private void persist(){if(store==null||bookId.isEmpty())return;try{long pos=position();store.edit(d->d.put("position",new JSONObject().put("book",bookId).put("chapter",chapterId).put("ms",pos).put("speed",speed).put("updatedAt",System.currentTimeMillis())));lastSave=SystemClock.elapsedRealtime();}catch(Exception e){error="Reading position could not be saved";}}
  public JSONObject state(){JSONObject o=new JSONObject();try{o.put("book",bookId).put("chapter",chapterId).put("scene",scene).put("position",position()).put("duration",duration).put("playing",playing).put("ended",ended).put("speed",speed).put("sleepMinutes",sleepAt==0?0:Math.max(1,(sleepAt-SystemClock.elapsedRealtime()+59999)/60000)).put("error",error);}catch(Exception ignored){}return o;}
  private final Runnable tick=new Runnable(){public void run(){if(sleepAt>0&&SystemClock.elapsedRealtime()>=sleepAt){sleepAt=0;pause();}if(playing&&SystemClock.elapsedRealtime()-lastSave>3000)persist();if(playing)updateSession();main.postDelayed(this,700);}};
  private PendingIntent action(String name){return PendingIntent.getService(this,name.hashCode(),new Intent(this,PlaybackService.class).putExtra("action",name),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);}
  private Notification notification(){
    PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
    Notification.Builder n=new Notification.Builder(this,"reading").setSmallIcon(R.drawable.icon).setContentTitle(chapter==null?"EverTale":chapter.optString("title")).setContentText(playing?"Reading your story":"Your place is saved").setContentIntent(open).setOnlyAlertOnce(true).setOngoing(playing).setVisibility(Notification.VISIBILITY_PUBLIC)
      .addAction(new Notification.Action.Builder(android.graphics.drawable.Icon.createWithResource(this,android.R.drawable.ic_media_rew),"Back 15s",action("rewind")).build())
      .addAction(new Notification.Action.Builder(android.graphics.drawable.Icon.createWithResource(this,playing?android.R.drawable.ic_media_pause:android.R.drawable.ic_media_play),playing?"Pause":"Play",action("toggle")).build())
      .addAction(new Notification.Action.Builder(android.graphics.drawable.Icon.createWithResource(this,android.R.drawable.ic_media_ff),"Forward 15s",action("forward")).build());
    if(session!=null)n.setStyle(new Notification.MediaStyle().setMediaSession(session.getSessionToken()).setShowActionsInCompactView(0,1,2));return n.build();
  }
  private void updateSession(){if(session==null)return;if(bookId.isEmpty()){session.setActive(false);session.setMetadata(null);getSystemService(NotificationManager.class).cancel(7);return;}session.setActive(true);long actions=PlaybackState.ACTION_PLAY|PlaybackState.ACTION_PAUSE|PlaybackState.ACTION_PLAY_PAUSE|PlaybackState.ACTION_SEEK_TO|PlaybackState.ACTION_FAST_FORWARD|PlaybackState.ACTION_REWIND|PlaybackState.ACTION_SKIP_TO_NEXT|PlaybackState.ACTION_SKIP_TO_PREVIOUS|PlaybackState.ACTION_SET_PLAYBACK_SPEED;
    session.setPlaybackState(new PlaybackState.Builder().setActions(actions).setState(playing?PlaybackState.STATE_PLAYING:PlaybackState.STATE_PAUSED,position(),speed).build());
    session.setMetadata(new MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE,chapter==null?"EverTale":chapter.optString("title")).putString(MediaMetadata.METADATA_KEY_ARTIST,Narrators.label(chapter==null?"lilt":chapter.optString("voice","lilt"))+" · EverTale").putLong(MediaMetadata.METADATA_KEY_DURATION,duration).build());getSystemService(NotificationManager.class).notify(7,notification());
  }
  public void onDestroy(){pause();main.removeCallbacks(tick);if(player!=null)player.release();if(session!=null)session.release();live=null;super.onDestroy();}
  public IBinder onBind(Intent in){return null;}
}
