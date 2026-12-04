package com.evertale.library;

import android.content.*;
import java.io.*;
import org.json.*;

/** Real persistence and interruption checks for the shared writing contract, using invented fixtures. */
public final class WritingContractChecks {
  private static void need(boolean yes,String why)throws Exception{if(!yes)throw new Exception(why);}
  private static LibraryStore isolated(Context base)throws Exception{
    String tag="writing-v2-"+LibraryStore.id();File dir=new File(base.getFilesDir(),tag);dir.mkdirs();Context c=new ContextWrapper(base){public File getFilesDir(){return dir;}public Context getApplicationContext(){return this;}public SharedPreferences getSharedPreferences(String name,int mode){return base.getSharedPreferences(tag+"-"+name,mode);}};
    java.lang.reflect.Constructor<LibraryStore> ctor=LibraryStore.class.getDeclaredConstructor(Context.class);ctor.setAccessible(true);return ctor.newInstance(c);
  }
  public static void run(Context ctx,StoryExchangeChecks.Runner runner)throws Exception {
    runner.check("Writing handoff and actual prose survive publication, backup restoration and branching",()->{
      LibraryStore s=isolated(ctx);s.seed();s.setNarrator("welcome-lanterns","lilt");JSONObject original=s.getChapter("welcome-lanterns","welcome-chapter-one"),draft=LibraryStore.copy(original);
      JSONObject handoff=new JSONObject().put("viewpoint","Mira").put("location","The pier").put("time","That evening").put("lastConcreteAction","Mira and Elias look toward the harbor").put("presentCharacters",new JSONArray().put("Mira").put("Elias")).put("pendingConsequences",new JSONArray().put("The next walk home")).put("characterKnowledge",new JSONArray().put(new JSONObject().put("name","Mira").put("knows",new JSONArray().put("Elias kept the lamp"))));
      draft.put("title","A continuity fixture").put("continuityAfter",handoff);AuthorWorkflow.accept(s.getBook("welcome-lanterns"),draft,false);String id=s.addChapter("welcome-lanterns",draft);
      for(int i=0;i<original.getJSONArray("scenes").length();i++){final int index=i;JSONObject from=original.getJSONArray("scenes").getJSONObject(i);s.assignImage("welcome-lanterns",id,i,from.getString("image"),"Verified fixture illustration");s.editChapter("welcome-lanterns",id,ch->ch.getJSONArray("scenes").getJSONObject(index).put("audio",from.getString("audio")).put("durationMs",from.getLong("durationMs")).put("narrator","lilt"));}s.publish("welcome-lanterns",id);
      ByteArrayOutputStream out=new ByteArrayOutputStream();LibraryBackup.export(s,out);LibraryStore restored=isolated(ctx);LibraryBackup.restore(restored,new ByteArrayInputStream(out.toByteArray()));JSONObject bk=restored.getBook("welcome-lanterns"),saved=restored.getChapter("welcome-lanterns",id);need(saved.getJSONObject("continuityAfter").getString("location").equals("The pier")&&saved.getJSONObject("writingWorkflow").getInt("version")==2,"New handoff or contract provenance was lost");
      String before=bk.toString();String branch=restored.fork("welcome-lanterns",1,"Writer continuity fixture");need(restored.getBook("welcome-lanterns").toString().equals(before),"Branch altered established prose");JSONObject packet=AuthorWorkflow.continuityContext(restored.getBook(branch));need(packet.getJSONObject("handoff").getString("time").equals("That evening")&&packet.getJSONArray("recentPublishedProse").getJSONObject(1).getString("text").contains(original.getJSONArray("scenes").getJSONObject(1).getString("text")),"A restored/branched continuation lacks actual preceding prose");
    });
    runner.check("Malformed generated handoff keeps the complete author result for recovery",()->{
      LibraryStore s=isolated(ctx);String b=s.createBook("Mystery","A clock keeper repairs a neighbor's bell.");CommunityChecks.API api=new CommunityChecks.API(ctx);api.draft.put("continuityAfter","UNTRUSTED_HANDOFF_FIXTURE");CommunityProvider p=new CommunityProvider(s,message->{},api,ms->{});boolean rejected=false;try{p.write(s.getBook(b),"");}catch(IOException expected){rejected=true;}JSONObject book=s.getBook(b),task=book.getJSONObject("authorTask");need(rejected&&book.getJSONArray("chapters").length()==0&&task.optBoolean("invalidResult")&&task.getJSONObject("result").getJSONObject("message").getString("content").contains("UNTRUSTED_HANDOFF_FIXTURE"),"Untrusted continuity was published or the generated prose was lost");need(task.getJSONObject("request").getJSONArray("messages").getJSONObject(1).getString("content").startsWith("EVERTALE WRITING CONTRACT v2"),"Actual saved native author submission lacks the master pre-prompt");
    });
  }
}
