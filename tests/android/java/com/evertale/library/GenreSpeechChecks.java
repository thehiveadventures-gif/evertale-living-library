package com.evertale.library;

import android.content.*;
import java.io.*;
import java.nio.file.Files;
import org.json.*;

/** Invented fixtures cover ordered genres and actual offline speech input cleanup. */
public final class GenreSpeechChecks {
  private static void need(boolean value,String why)throws Exception{if(!value)throw new Exception(why);}
  private static LibraryStore isolated(Context base)throws Exception{
    String tag="genre-speech-"+LibraryStore.id();File dir=new File(base.getFilesDir(),tag);dir.mkdirs();Context c=new ContextWrapper(base){public File getFilesDir(){return dir;}public Context getApplicationContext(){return this;}public SharedPreferences getSharedPreferences(String name,int mode){return base.getSharedPreferences(tag+"-"+name,mode);}};
    java.lang.reflect.Constructor<LibraryStore> ctor=LibraryStore.class.getDeclaredConstructor(Context.class);ctor.setAccessible(true);return ctor.newInstance(c);
  }
  public static void run(Context ctx,StoryExchangeChecks.Runner runner)throws Exception{
    runner.check("First writing genre alone chooses the shelf; full blend survives storage, backup and story exchange",()->{
      LibraryStore s=isolated(ctx);s.seed();JSONArray genres=new JSONArray().put("Horror").put("Supernatural").put("Thriller");String b=s.createBook(genres,"A night clerk discovers an impossible guest.",WritingStyles.DEFAULT,"lilt");
      JSONObject book=s.getBook(b);need(book.getString("genre").equals("Horror")&&book.getJSONArray("genres").toString().equals(genres.toString()),"Primary shelf or blend was lost at creation");
      JSONObject source=s.getChapter("welcome-lanterns","welcome-chapter-one");String c=s.addChapter(b,source);need(s.getChapter(b,c).getJSONArray("genres").toString().equals(genres.toString()),"Chapter did not freeze its writing genres");
      s.setGenres(b,new JSONArray().put("Thriller").put("Horror").put("Supernatural"));need(s.getBook(b).getString("genre").equals("Thriller")&&s.getChapter(b,c).getJSONArray("genres").getString(0).equals("Horror"),"Changing a future blend rewrote prior chapter metadata");
      ByteArrayOutputStream zip=new ByteArrayOutputStream();LibraryBackup.export(s,zip);LibraryStore restored=isolated(ctx);LibraryBackup.restore(restored,new ByteArrayInputStream(zip.toByteArray()));need(restored.getBook(b).getJSONArray("genres").toString().equals(s.getBook(b).getJSONArray("genres").toString()),"Backup lost ordered genres");
      StoryExchange.setName(s.context,"Synthetic storyteller");String shared=new StoryExchange(s).sharedCopy(b);ByteArrayOutputStream story=new ByteArrayOutputStream();new StoryExchange(s).export(shared,story);LibraryStore peer=isolated(ctx);JSONObject receipt=new StoryExchange(peer).receive(new ByteArrayInputStream(story.toByteArray()));JSONObject imported=peer.getBook(receipt.getString("book"));need(imported.getString("genre").equals("Thriller")&&imported.getJSONArray("genres").length()==3,"Cooperative story lost its shelf or secondary writing genres");
    });
    runner.check("Queued author context and originals are preserved when genre edits are invalid",()->{
      LibraryStore s=isolated(ctx);String b=s.createBook("Horror","A patient investigator searches an ordinary house.");s.edit(d->LibraryStore.book(d,b).put("authorTask",new JSONObject().put("request",new JSONObject().put("frozen","Horror"))));String before=s.getBook(b).toString();boolean blocked=false;try{s.setGenres(b,new JSONArray().put("Romance"));}catch(IOException expected){blocked=true;}need(blocked&&s.getBook(b).toString().equals(before),"Queued request metadata was silently changed");
      need(Genres.selected(new JSONObject().put("genre","A custom, quiet mystery")).length()==1,"An existing genre was split");
    });
    runner.check("Actual Lilt and Bruno engines receive identical star-free text and produce audible recordings",()->{
      final java.util.List<String> inputs=new java.util.ArrayList<>();JSONArray evidence=new JSONArray();
      try(LiltNarrator narrator=new LiltNarrator(ctx,(text,voice)->inputs.add(voice+":"+text))){
        for(String voice:new String[]{"lilt","bruno"}){
          inputs.clear();File formatted=narrator.synthesize("**A quiet** lamp.\n* * *\n*Elias waited.*",voice);java.util.List<String> formattedInputs=new java.util.ArrayList<>(inputs);inputs.clear();File plain=narrator.synthesize("A quiet lamp.\n\nElias waited.",voice);java.util.List<String> plainInputs=new java.util.ArrayList<>(inputs);inputs.clear();File repeated=narrator.synthesize("A quiet lamp.\n\nElias waited.",voice);
          try{
            need(!formattedInputs.isEmpty()&&formattedInputs.equals(plainInputs)&&plainInputs.equals(inputs),"Formatting changes the exact text passed to the real engine");for(String text:formattedInputs)need(!SpeechText.hasFormatting(text),"Asterisk reached real speech inference");
            byte[] a=Files.readAllBytes(formatted.toPath()),b=Files.readAllBytes(plain.toPath()),c=Files.readAllBytes(repeated.toPath());for(byte[] audio:new byte[][]{a,b,c}){need(audio.length>10000&&new String(audio,0,4,"US-ASCII").equals("RIFF"),"Real speech recording is empty or invalid");int audible=0;for(int i=44;i<audio.length;i++)if(audio[i]!=0)audible++;need(audible>1000,"Real speech recording is silent");}
            evidence.put(new JSONObject().put("voice",voice).put("actualInferenceInputs",new JSONArray(formattedInputs)).put("identicalInferenceInputs",true).put("formattedBytes",a.length).put("plainBytes",b.length).put("repeatedPlainBytes",c.length).put("formattedSha256",LibraryStore.sha(a)).put("plainSha256",LibraryStore.sha(b)).put("repeatedPlainSha256",LibraryStore.sha(c)).put("plainRepeatedPcmIdentical",java.util.Arrays.equals(b,c)).put("allThreeRecordingsAudible",true));
          }finally{formatted.delete();plain.delete();repeated.delete();}
        }
      }
      File directory=new File(ctx.getFilesDir(),"verification");directory.mkdirs();Files.write(new File(directory,"genre-speech.json").toPath(),new JSONObject().put("realOfflineSynthesis",true).put("voices",evidence).toString(2).getBytes("UTF-8"));
    });
    runner.check("Resumed drafts refresh old starred audio once; same-voice editions preserve original story",()->{
      LibraryStore s=isolated(ctx);s.seed();String b=s.createBook("Fantasy","A lamp keeper waits for her friend.");s.setNarrator(b,"lilt");JSONObject source=s.getChapter("welcome-lanterns","welcome-chapter-one"),draft=LibraryStore.copy(source);draft.getJSONArray("scenes").remove(2);draft.getJSONArray("scenes").getJSONObject(0).put("text","**Mira** kept the *lamp* beside the door.");String c=s.addChapter(b,draft);
      for(int i=0;i<2;i++){final int index=i;JSONObject old=source.getJSONArray("scenes").getJSONObject(i);s.assignImage(b,c,i,old.getString("image"),"Native fixture image");s.editChapter(b,c,ch->ch.getJSONArray("scenes").getJSONObject(index).put("audio",old.getString("audio")).put("durationMs",old.getLong("durationMs")).put("narrator","lilt"));}s.edit(d->LibraryStore.book(d,b).put("cover",source.getJSONArray("scenes").getJSONObject(0).getString("image")));
      String oldAudio=s.getChapter(b,c).getJSONArray("scenes").getJSONObject(0).getString("audio"),kept=s.getChapter(b,c).getJSONArray("scenes").getJSONObject(1).getString("audio");
      ProductionService.prepareWithArtist(ctx,s,(bk,scene,index,progress)->{throw new Exception("Existing scene images should be reused");},b,c,"lilt",message->{});JSONObject ch=s.getChapter(b,c),scene=ch.getJSONArray("scenes").getJSONObject(0);need(ch.getString("status").equals("published")&&!scene.getString("audio").equals(oldAudio)&&scene.getInt("speechTextVersion")==SpeechText.VERSION&&scene.getString("text").contains("**Mira**")&&ch.getJSONArray("scenes").getJSONObject(1).getString("audio").equals(kept),"Old draft audio not repaired safely or an unrelated recording changed");
      String original=s.getBook(b).toString(),edition=s.narrationEdition(b,"lilt");need(s.getBook(b).toString().equals(original)&&s.getBook(edition).getJSONArray("chapters").getJSONObject(0).getJSONArray("scenes").getJSONObject(0).getString("audio").isEmpty(),"Same-voice refresh overwrote original or retained old audio");
    });
  }
}
