package com.evertale.library;

import android.content.Context;
import android.content.res.AssetManager;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.speech.tts.Voice;
import android.os.Bundle;
import java.io.*;
import java.lang.reflect.*;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.*;

/** Original Lilt model/configuration, adapted from Lilt Reader OfflineVoice.java. */
public final class LiltNarrator implements AutoCloseable {
  private final Context context;
  interface InputObserver {void spoken(String text,String voice);}
  private final InputObserver observer;
  private Object engine;
  public LiltNarrator(Context c){this(c,null);}
  LiltNarrator(Context c,InputObserver observer){context=c.getApplicationContext();this.observer=observer;}
  private static Class<?> cls(String name) throws Exception {return Class.forName("com.k2fsa.sherpa.onnx."+name);}
  private static Object call(Object obj,String method,Class<?> type,Object value) throws Exception {return obj.getClass().getMethod(method,type).invoke(obj,value);}
  private void initialize() throws Exception {
    if(engine!=null)return;
    File phonemes=new File(context.getNoBackupFilesDir(),"evertale-lilt-phonemes-v1");
    if(!new File(phonemes,"phondata").isFile()){
      File staging=Files.createTempDirectory(context.getNoBackupFilesDir().toPath(),"lilt-").toFile();
      copyAssets("lilt/espeak-ng-data",staging);
      if(!staging.renameTo(phonemes)&&!new File(phonemes,"phondata").isFile())throw new IOException("Could not prepare Lilt voice data");
    }
    Object kitten=cls("OfflineTtsKittenModelConfig").getConstructor().newInstance();
    call(kitten,"setModel",String.class,"lilt/model.int8.onnx");call(kitten,"setVoices",String.class,"lilt/voices.bin");call(kitten,"setTokens",String.class,"lilt/tokens.txt");call(kitten,"setDataDir",String.class,phonemes.getAbsolutePath());
    Object config=cls("OfflineTtsConfig").getConstructor().newInstance();Object model=config.getClass().getMethod("getModel").invoke(config);
    call(model,"setKitten",kitten.getClass(),kitten);call(model,"setNumThreads",int.class,2);call(config,"setMaxNumSentences",int.class,1);
    engine=cls("OfflineTts").getConstructor(AssetManager.class,cls("OfflineTtsConfig")).newInstance(context.getAssets(),config);
  }
  private void copyAssets(String path,File destination) throws Exception {
    String[] names=context.getAssets().list(path);
    if(names==null||names.length==0){try(InputStream in=context.getAssets().open(path)){Files.copy(in,destination.toPath());}return;}
    if(!destination.isDirectory()&&!destination.mkdirs())throw new IOException("Voice data folder unavailable");
    for(String n:names)copyAssets(path+"/"+n,new File(destination,n));
  }
  public File synthesize(String text,String voice) throws Exception {
    text=SpeechText.clean(text);if(text.isEmpty())throw new IOException("This scene has no spoken words to narrate");
    if(!Narrators.bundled(voice))return androidVoice(text,voice);
    initialize();File out=File.createTempFile("narration-",".wav",context.getCacheDir());
    try(RandomAccessFile wav=new RandomAccessFile(out,"rw")){
      wav.setLength(0);wav.write(new byte[44]);int sampleRate=24000;long samples=0;
      for(String part:segments(text)){
        if(Thread.currentThread().isInterrupted())throw new InterruptedIOException("Narration paused");
        if(observer!=null)observer.spoken(part,voice);
        Object audio=engine.getClass().getMethod("generate",String.class,int.class,float.class).invoke(engine,part,Narrators.speaker(voice),1.0f);
        float[] data=(float[])audio.getClass().getMethod("getSamples").invoke(audio);int rate=(Integer)audio.getClass().getMethod("getSampleRate").invoke(audio);
        if(data.length==0)throw new IOException("Lilt returned no speech");if(samples>0&&rate!=sampleRate)throw new IOException("Voice sample rate changed");sampleRate=rate;
        byte[] pcm=new byte[data.length*2];for(int i=0;i<data.length;i++){int value=Math.max(-32768,Math.min(32767,Math.round(data[i]*32767)));pcm[i*2]=(byte)value;pcm[i*2+1]=(byte)(value>>8);}wav.write(pcm);samples+=data.length;
        int gap=sampleRate/8;wav.write(new byte[gap*2]);samples+=gap;
      }
      if(samples==0)throw new IOException("No narration was produced");wav.seek(0);wav.writeBytes("RIFF");le(wav,(int)(36+samples*2),4);wav.writeBytes("WAVEfmt ");le(wav,16,4);le(wav,1,2);le(wav,1,2);le(wav,sampleRate,4);le(wav,sampleRate*2,4);le(wav,2,2);le(wav,16,2);wav.writeBytes("data");le(wav,(int)(samples*2),4);wav.getFD().sync();return out;
    }catch(Exception e){out.delete();throw e;}
  }
  public static List<String> segments(String text){
    text=SpeechText.clean(text);
    List<String> parts=new ArrayList<>();StringBuilder current=new StringBuilder();
    for(String sentence:text.trim().split("(?<=[.!?])\\s+|\\n+")){
      for(int at=0;at<sentence.length();){int end=Math.min(at+280,sentence.length());if(end<sentence.length()){int space=sentence.lastIndexOf(' ',end);if(space>at+80)end=space;if(Character.isHighSurrogate(sentence.charAt(end-1)))end--;}
        String piece=sentence.substring(at,end).trim();at=end;if(piece.isEmpty())continue;if(current.length()+piece.length()>300&&current.length()>0){parts.add(current.toString());current.setLength(0);}if(current.length()>0)current.append(' ');current.append(piece);
      }
    }if(current.length()>0)parts.add(current.toString());return parts;
  }
  private static void le(RandomAccessFile f,int value,int bytes)throws IOException{for(int i=0;i<bytes;i++)f.write(value>>>(8*i));}
  private File androidVoice(String text,String selected)throws Exception{
    if(text.length()>TextToSpeech.getMaxSpeechInputLength())throw new IOException("This Android voice needs shorter scenes. Choose Lilt for long scenes.");
    CountDownLatch ready=new CountDownLatch(1),done=new CountDownLatch(1);final int[] result={-1,-1};final TextToSpeech[] holder=new TextToSpeech[1];
    new android.os.Handler(android.os.Looper.getMainLooper()).post(()->holder[0]=new TextToSpeech(context,status->{result[0]=status;ready.countDown();}));
    if(!ready.await(30,TimeUnit.SECONDS)||result[0]!=TextToSpeech.SUCCESS)throw new IOException("Android voice is not ready");TextToSpeech tts=holder[0];File file=File.createTempFile("voice-",".wav",context.getCacheDir());
    try{Voice voice=null;for(Voice v:tts.getVoices())if(v.getName().equals(selected)&&!v.isNetworkConnectionRequired())voice=v;if(voice==null)throw new IOException("Choose an installed offline voice");tts.setVoice(voice);
      tts.setOnUtteranceProgressListener(new UtteranceProgressListener(){public void onStart(String id){}public void onDone(String id){result[1]=0;done.countDown();}public void onError(String id){done.countDown();}});
      if(observer!=null)observer.spoken(text,selected);
      if(tts.synthesizeToFile(text,new Bundle(),file,"evertale")!=TextToSpeech.SUCCESS||!done.await(180,TimeUnit.SECONDS)||result[1]!=0)throw new IOException("Android could not save narration");return file;
    }catch(Exception e){file.delete();throw e;}finally{tts.shutdown();}
  }
  public void close(){if(engine!=null)try{engine.getClass().getMethod("release").invoke(engine);}catch(Exception ignored){}engine=null;}
}
