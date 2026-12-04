package com.evertale.library;

import android.content.*;
import java.io.*;
import java.nio.file.*;
import org.json.*;

/** Synthetic stories exercise the reader workflow, editions, deletion and offline voices. */
public final class AuthoringChecks {
  private static void need(boolean value,String why)throws Exception{if(!value)throw new Exception(why);}
  private static LibraryStore isolated(Context base)throws Exception {
    String tag="authoring-test-"+LibraryStore.id();File folder=new File(base.getFilesDir(),tag);folder.mkdirs();
    Context context=new ContextWrapper(base){public File getFilesDir(){return folder;}public Context getApplicationContext(){return this;}public File getCacheDir(){File cache=new File(folder,"cache");cache.mkdirs();return cache;}public SharedPreferences getSharedPreferences(String name,int mode){return base.getSharedPreferences(tag+"-"+name,mode);}};
    java.lang.reflect.Constructor<LibraryStore> constructor=LibraryStore.class.getDeclaredConstructor(Context.class);constructor.setAccessible(true);return constructor.newInstance(context);
  }
  static JSONObject plan()throws Exception {
    return new JSONObject().put("viewpoint","Mira").put("setting","The harbor workshop").put("immediateGoal","Repair a neighbor's lamp")
      .put("introduceNow",new JSONArray().put("Mira and her work")).put("holdBack",new JSONArray().put("The future conspiracy"))
      .put("sceneBeats",new JSONArray().put("A practical worry").put("A neighbor asks for help").put("A small unexplained change"));
  }
  static JSONObject reader()throws Exception {
    return new JSONObject().put("introducedCharacters",new JSONArray().put("Mira"))
      .put("knownFacts",new JSONArray().put("Mira repairs lamps at the harbor"))
      .put("openQuestions",new JSONArray().put("Why did the lamp light itself?"));
  }
  private static String duplicateChapter(LibraryStore store,String b,String summary)throws Exception {
    JSONObject source=store.getBook(b).getJSONArray("chapters").getJSONObject(0),draft=LibraryStore.copy(source);draft.put("title",summary).put("summary",summary);String c=store.addChapter(b,draft);store.editChapter(b,c,ch->ch.put("voice",source.optString("voice","lilt")));
    JSONArray scenes=source.getJSONArray("scenes");for(int i=0;i<scenes.length();i++){final int at=i;JSONObject s=scenes.getJSONObject(i);store.assignImage(b,c,i,s.getString("image"),"Verified fixture illustration");store.editChapter(b,c,ch->ch.getJSONArray("scenes").getJSONObject(at).put("audio",s.getString("audio")).put("durationMs",s.getLong("durationMs")).put("narrator",s.optString("narrator","lilt")));}store.publish(b,c);return c;
  }
  public static void run(Context ctx,StoryExchangeChecks.Runner runner)throws Exception {
    runner.check("New novels begin with an uninformed reader instead of continuing a future primer",()->{
      LibraryStore s=isolated(ctx);String id=s.createBook("Mystery","Mira repairs lamps. In the future she will discover a secret court and confront its ruler.");
      JSONObject b=s.getBook(id);b.getJSONObject("bible").getJSONArray("characters").put(new JSONObject().put("name","FUTURE_ONLY_RULER"));
      String prompt=Providers.prompt(b,"");need(AuthorWorkflow.stage(b).equals("opening")&&prompt.contains("THIS IS CHAPTER ONE")&&prompt.contains("reader knows nothing")&&prompt.contains("immediate want or concern"),"Opening guidance is missing");
      need(AuthorWorkflow.readerBefore(b).getJSONArray("introducedCharacters").length()==0,"Unpublished author facts were treated as reader knowledge");need(prompt.contains("chapterPlan")&&prompt.contains("readerAfter"),"Scene planning and reader notes are missing");
    });
    runner.check("Continuation knowledge includes published revelations and excludes unfinished chapters",()->{
      LibraryStore s=isolated(ctx);s.seed();s.editChapter("welcome-lanterns","welcome-chapter-one",c->c.put("readerAfter",reader()));
      JSONObject unfinished=LibraryStore.copy(s.getChapter("welcome-lanterns","welcome-chapter-one"));unfinished.put("readerAfter",new JSONObject().put("introducedCharacters",new JSONArray().put("UNPUBLISHED_STRANGER")).put("knownFacts",new JSONArray().put("UNPUBLISHED_SECRET")).put("openQuestions",new JSONArray()));s.addChapter("welcome-lanterns",unfinished);
      JSONObject b=s.getBook("welcome-lanterns"),known=AuthorWorkflow.readerBefore(b);need(AuthorWorkflow.stage(b).equals("continuation")&&known.toString().contains("Mira")&&!known.toString().contains("UNPUBLISHED"),"Continuation leaked knowledge or restarted");
    });
    runner.check("Generated chapter planning metadata is validated and frozen with reader-before context",()->{
      LibraryStore s=isolated(ctx);s.seed();JSONObject book=s.getBook("welcome-lanterns"),draft=LibraryStore.copy(book.getJSONArray("chapters").getJSONObject(0));
      boolean refused=false;try{AuthorWorkflow.accept(book,draft,true);}catch(IOException e){refused=true;}need(refused,"Missing introduction plan accepted as a new workflow chapter");
      draft.put("chapterPlan",plan()).put("readerAfter",reader());AuthorWorkflow.accept(book,draft,true);need(draft.getJSONObject("writingWorkflow").getInt("chapterNumber")==2&&draft.getJSONObject("readerAfter").toString().contains("Mira"),"Reader history was not captured");
      JSONObject punctuation=CommunityProvider.decodeDraft(new JSONObject().put("text","her brother\u00e2\u0080\u0099s lamp").put("name","François and Māori").toString());need(punctuation.getString("text").equals("her brother’s lamp")&&punctuation.getString("name").equals("François and Māori"),"Provider punctuation repair corrupts generated story text");
    });
    runner.check("Guided revisions preserve originals, rewrite selected text and exclude later history",()->{
      LibraryStore s=isolated(ctx);s.seed();String second=duplicateChapter(s,"welcome-lanterns","SECOND_CHAPTER_EVENT");duplicateChapter(s,"welcome-lanterns","LATER_ONLY_SECRET");String before=s.getBook("welcome-lanterns").toString();
      String revised=s.revise("welcome-lanterns",second,"Introduce the visitor and explain their relationship before the argument.");JSONObject b=s.getBook(revised);String prompt=Providers.prompt(b,"");
      need(s.getBook("welcome-lanterns").toString().equals(before)&&b.getJSONArray("chapters").length()==1,"Revision changed original or retained later chapters");
      need(prompt.contains("REVISION TASK")&&prompt.contains("before the argument")&&prompt.contains("Existing chapter to revise")&&!prompt.contains("LATER_ONLY_SECRET"),"Revision lost the source or included future history");
      String c=s.addChapter(revised,s.getChapter("welcome-lanterns",second));need(s.getChapter(revised,c).getJSONObject("revisionOf").getString("chapter").equals(second)&&!s.getBook(revised).has("revisionRequest"),"A completed revision stays queued for every future chapter");
      String opening=s.revise("welcome-lanterns","welcome-chapter-one","Begin with a grounded introduction to the protagonist.");need(AuthorWorkflow.published(s.getBook(opening))==0&&Providers.prompt(s.getBook(opening),"").contains("THIS IS CHAPTER ONE"),"Revising the opening inherits later context");
    });
    runner.check("Deleting one story removes its bookmarks and position while preserving other editions and media",()->{
      LibraryStore s=isolated(ctx);s.seed();String branch=s.fork("welcome-lanterns",0,"Keep this edition");String preserved=s.getBook(branch).toString();s.edit(d->{d.getJSONArray("bookmarks").put(new JSONObject().put("book","welcome-lanterns").put("label","Deleted bookmark"));d.put("position",new JSONObject().put("book","welcome-lanterns").put("chapter","welcome-chapter-one").put("ms",1234));});
      s.deleteBook("welcome-lanterns");need(s.snapshot().getJSONArray("bookmarks").length()==0&&s.snapshot().getJSONObject("position").length()==0,"Deleted reading references remain");need(s.getBook(branch).toString().equals(preserved),"Deleting a story changed another edition");s.verifyMedia(s.getChapter(branch,"welcome-chapter-one"));
      String unchanged=s.snapshot().toString();boolean rejected=false;try{s.deleteBook("no-such-book");}catch(Exception e){rejected=true;}need(rejected&&s.snapshot().toString().equals(unchanged),"Failed deletion changed the library");
    });
    runner.check("Male narration defaults and female preference changes preserve existing chapter recordings",()->{
      LibraryStore s=isolated(ctx);need(Narrators.defaultVoice(s.context).equals("bruno")&&Narrators.speaker("bruno")==2&&Narrators.speaker("lilt")==3,"Bundled genders or default mapping are wrong");String first=s.createBook("Fantasy","A lamp in the dark.");Narrators.setDefault(s.context,"lilt");String second=s.createBook("Fantasy","A new dawn.");need(s.getBook(first).getString("narrator").equals("bruno")&&s.getBook(second).getString("narrator").equals("lilt"),"Default preference rewrote an existing story");
      s.seed();String original=s.getChapter("welcome-lanterns","welcome-chapter-one").toString();s.setNarrator("welcome-lanterns","bruno");need(s.getChapter("welcome-lanterns","welcome-chapter-one").toString().equals(original),"Choosing a future voice changed a published recording");
    });
    runner.check("Male narration editions synthesize real offline audio and preserve original text, art and recordings",()->{
      LibraryStore s=isolated(ctx);s.seed();JSONObject original=s.getBook("welcome-lanterns");String before=original.toString(),edition=s.narrationEdition("welcome-lanterns","bruno");JSONObject copy=s.getBook(edition);String c=copy.getJSONArray("chapters").getJSONObject(0).getString("id");
      ProductionService.prepare(s.context,s,new Providers(s.context),edition,c,"bruno",message->{});JSONObject chapter=s.getChapter(edition,c);need(chapter.getString("status").equals("published"),"Male edition did not publish");s.verifyMedia(chapter);JSONArray a=original.getJSONArray("chapters").getJSONObject(0).getJSONArray("scenes"),b=chapter.getJSONArray("scenes");
      for(int i=0;i<a.length();i++){need(a.getJSONObject(i).getString("text").equals(b.getJSONObject(i).getString("text"))&&a.getJSONObject(i).getString("image").equals(b.getJSONObject(i).getString("image")),"Rerecording rewrote fiction or illustrations");need(b.getJSONObject(i).getString("narrator").equals("bruno")&&!a.getJSONObject(i).getString("audio").equals(b.getJSONObject(i).getString("audio")),"Male audio is a label or old recording");}
      need(s.getBook("welcome-lanterns").toString().equals(before),"Male edition changed original");File evidence=new File(ctx.getFilesDir(),"verification");evidence.mkdirs();Files.copy(s.file(b.getJSONObject(0).getString("audio")).toPath(),new File(evidence,"verified-male.wav").toPath(),StandardCopyOption.REPLACE_EXISTING);
    });
  }
}
