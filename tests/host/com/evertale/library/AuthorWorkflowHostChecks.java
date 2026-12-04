package com.evertale.library;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import org.json.*;

/** Exercises compiled production prompt/workflow code; synthetic fixtures contain no user manuscript. */
public final class AuthorWorkflowHostChecks {
  private static void need(boolean ok,String why){if(!ok)throw new AssertionError(why);}
  public static void main(String[] args)throws Exception {
    JSONArray profiles=new JSONArray(new String(Files.readAllBytes(Paths.get(args[0])),StandardCharsets.UTF_8));
    JSONObject book=new JSONObject().put("id","synthetic-author-workflow").put("title","An unwritten world").put("genre","Mystery")
      .put("instruction","Mira Vale is a young lamp repairer in a coastal town. She is worried about paying for her workshop and cares for her younger brother. Much later she will discover that the harbor guild is concealing a missing hour. Treat these later plans as future revelations. Begin before she knows anything about the conspiracy.")
      .put("writingStyle",profiles.getJSONObject(0)).put("chapters",new JSONArray()).put("bible",LibraryStore.emptyBible());
    JSONArray checks=new JSONArray();String prompt=Providers.prompt(book,"");
    need(prompt.contains("THIS IS CHAPTER ONE")&&prompt.contains("reader knows nothing")&&prompt.contains("relationship written only in your plan")&&AuthorWorkflow.readerBefore(book).getJSONArray("introducedCharacters").length()==0,"Primer is treated as already-read history");
    checks.put("Fresh opening starts with no reader knowledge and concrete grounding guidance");
    JSONObject chapter=new JSONObject().put("status","published").put("summary","Mira repairs her neighbor's lantern.")
      .put("readerAfter",new JSONObject().put("introducedCharacters",new JSONArray().put("Mira Vale")).put("knownFacts",new JSONArray().put("Mira repairs lamps")).put("openQuestions",new JSONArray().put("Why does the lantern hum?")));
    book.getJSONArray("chapters").put(chapter).put(new JSONObject().put("status","draft").put("readerAfter",new JSONObject().put("introducedCharacters",new JSONArray().put("UNPUBLISHED_RULER")).put("knownFacts",new JSONArray().put("UNPUBLISHED_SECRET"))));
    need(AuthorWorkflow.stage(book).equals("continuation")&&AuthorWorkflow.readerBefore(book).toString().contains("Mira Vale")&&!AuthorWorkflow.readerBefore(book).toString().contains("UNPUBLISHED"),"Draft reveals leaked to reader state");
    checks.put("Continuations use published reader facts and ignore unfinished revelations");
    book.put("revisionRequest",new JSONObject().put("changes","Introduce the brother in a grounded domestic scene.").put("title","The first lamp").put("text","Original scene text to revise."));
    String before=book.toString();prompt=Providers.prompt(book,"");need(prompt.contains("REVISION TASK")&&prompt.contains("Original scene text to revise")&&prompt.contains("Introduce the brother")&&book.toString().equals(before),"Revision prompt is missing source/changes or mutates book");
    checks.put("Revision prompts contain the selected text and requested changes without mutating the source");
    JSONObject draft=new JSONObject();boolean rejected=false;try{AuthorWorkflow.accept(book,draft,true);}catch(IOException e){rejected=true;}need(rejected,"Unplanned new result accepted");
    draft.put("chapterPlan",new JSONObject().put("viewpoint","Mira Vale").put("setting","Her workshop").put("immediateGoal","Repair a lamp").put("sceneBeats",new JSONArray().put("Repair").put("Discovery")))
      .put("readerAfter",new JSONObject().put("introducedCharacters",new JSONArray().put("The neighbor")).put("knownFacts",new JSONArray().put("The lamp is unusual")).put("openQuestions",new JSONArray().put("Who made the lamp?")));
    AuthorWorkflow.accept(book,draft,true);need(draft.getJSONObject("writingWorkflow").getInt("chapterNumber")==2&&draft.getJSONObject("readerAfter").toString().contains("Mira Vale"),"Reader context is not captured");
    checks.put("New outputs require a scene plan and reader notes; accepted context is frozen");
    draft.put("readerAfter",new JSONObject().put("introducedCharacters",new JSONArray()).put("knownFacts",new JSONArray()).put("openQuestions",new JSONArray()).put("resolvedQuestions",new JSONArray().put("Why does the lantern hum?")));AuthorWorkflow.accept(book,draft,true);need(draft.getJSONObject("readerAfter").getJSONArray("openQuestions").length()==0,"Answered story questions remain open");
    need(Narrators.speaker("bruno")==2&&Narrators.speaker("lilt")==3&&Narrators.catalog().length()==2,"Voice labels do not map to distinct bundled speakers");checks.put("Male and female narrator choices map to distinct original model speakers");
    book.remove("revisionRequest");book.put("chapters",new JSONArray());JSONObject card=new JSONObject().put("id","synthetic/Writer-31B").put("context_length",131072).put("top_provider",new JSONObject().put("max_completion_tokens",4096)).put("supported_parameters",new JSONArray().put("response_format").put("reasoning_effort"));
    JSONArray cards=args.length>3?new JSONObject(new String(Files.readAllBytes(Paths.get(args[3])),StandardCharsets.UTF_8)).getJSONArray("data"):new JSONArray().put(card);
    JSONObject request=CommunityProvider.authorRequest(book,"",cards,"11111111-1111-4111-8111-111111111111");
    need(request.getJSONArray("messages").getJSONObject(1).getString("content").contains("THIS IS CHAPTER ONE")&&request.getJSONObject("horde").getString("context_fit").equals("grow"),"Actual default request omits the workflow");
    checks.put("The actual default request uses the opening workflow and preserves its complete context");
    JSONObject punctuation=CommunityProvider.decodeDraft(new JSONObject().put("text","her brother\u00e2\u0080\u0099s lamp").put("nested",new JSONArray().put(new JSONObject().put("name","François, Māori and gâteau").put("quote","\u00e2\u20ac\u0153Hello\u00e2\u20ac\u009d"))).toString());
    need(punctuation.getString("text").equals("her brother’s lamp")&&punctuation.getJSONArray("nested").getJSONObject(0).getString("name").equals("François, Māori and gâteau")&&punctuation.getJSONArray("nested").getJSONObject(0).getString("quote").equals("“Hello”"),"Generated punctuation repair damages prose or legitimate accents");
    checks.put("Known provider punctuation encoding errors are repaired while legitimate Unicode remains intact");
    JSONObject continuityBook=LibraryStore.copy(book);continuityBook.put("chapters",new JSONArray());
    String whole="OPENING_CONTEXT_SENTINEL Mira set the red key on the workshop table. She promised Ivo she would return before the tide. MIDDLE_CAUSAL_SENTINEL The neighbor explained that only Ivo knew the lock's history. END_HANDOFF_SENTINEL Ivo lifted the red key, but waited for Mira's answer.";
    JSONObject prior=new JSONObject().put("id","established-one").put("title","The red key").put("status","published").put("summary","Mira waits with Ivo at the workshop.").put("scenes",new JSONArray().put(new JSONObject().put("text",whole)))
      .put("continuityAfter",new JSONObject().put("location","Workshop").put("time","Before the tide").put("presentCharacters",new JSONArray().put("Mira").put("Ivo")).put("lastConcreteAction","Ivo lifted the red key and waited.").put("characterKnowledge",new JSONArray().put(new JSONObject().put("name","Mira").put("doesNotKnow",new JSONArray().put("The lock's history")))));
    continuityBook.getJSONArray("chapters").put(prior).put(new JSONObject().put("status","draft").put("summary","UNPUBLISHED_RECAP_LEAK").put("scenes",new JSONArray().put(new JSONObject().put("text","UNPUBLISHED_PROSE_LEAK"))).put("continuityAfter",new JSONObject().put("location","UNPUBLISHED_HANDOFF_LEAK")));
    String contextBefore=continuityBook.toString(),continuation=Providers.prompt(continuityBook,"Let the conversation stay quiet and explore what Ivo wants.");
    need(continuation.contains("OPENING_CONTEXT_SENTINEL")&&continuation.contains("MIDDLE_CAUSAL_SENTINEL")&&continuation.contains("END_HANDOFF_SENTINEL")&&continuation.contains("characterKnowledge")&&continuation.contains("Before the tide")&&!continuation.contains("UNPUBLISHED_PROSE_LEAK")&&!continuation.contains("UNPUBLISHED_HANDOFF_LEAK")&&continuityBook.toString().equals(contextBefore),"Continuation omits actual preceding prose or leaks unfinished canon");
    need(continuation.lastIndexOf("END_HANDOFF_SENTINEL")>continuation.indexOf("Schema for the remaining fields"),"Actual handoff is buried before format instructions");
    checks.put("Continuation supplies the whole recent chapter, current location/time/knowledge and actual ending without mutating or leaking drafts");
    for(String task:new String[]{Providers.prompt(book,""),continuation,Providers.prompt(continuityBook.put("revisionRequest",new JSONObject().put("changes","Explain Ivo's relationship naturally.").put("text",whole).put("title","The red key")),"")})need(task.startsWith("EVERTALE WRITING CONTRACT v2")&&task.contains("Keep any singled-out trait proportional")&&task.contains("Do not invent symptoms")&&task.contains("not the basic information needed")&&task.contains("cliffhanger is not required"),"Shared writing contract missing from an author path");
    checks.put("Opening, continuation and revision share grounding, proportional characterization, causal continuity and non-formulaic pacing rules");
    continuityBook.remove("revisionRequest");JSONObject frozenRequest=CommunityProvider.authorRequest(continuityBook,"Quiet conversation",new JSONArray().put(card),"22222222-2222-4222-8222-222222222222");String user=frozenRequest.getJSONArray("messages").getJSONObject(1).getString("content");need(user.contains("550 to 750")&&!user.contains("120 to 160")&&user.contains("not 3 unrelated mini-stories")&&user.contains("OPENING_CONTEXT_SENTINEL"),"Community request overrides the contract with disconnected/tiny scenes");
    checks.put("Actual Horde submission includes shared rules and recent prose with room for connected development");
    JSONObject longBook=LibraryStore.copy(continuityBook);StringBuilder longText=new StringBuilder("BEGIN_BOUNDARY ");for(int n=0;n<7000;n++)longText.append("one concrete consequence follows another. ");longText.append(" FINAL_BOUNDARY");longBook.getJSONArray("chapters").getJSONObject(0).getJSONArray("scenes").getJSONObject(0).put("text",longText.toString());
    JSONObject bounded=AuthorWorkflow.continuityContext(longBook),excerpt=bounded.getJSONArray("recentPublishedProse").getJSONObject(0);need(!excerpt.getBoolean("completeText")&&excerpt.getString("openingExcerpt").startsWith("BEGIN_BOUNDARY")&&excerpt.getString("endingExcerpt").endsWith("FINAL_BOUNDARY")&&bounded.toString().length()<21000,"Long context is silently truncated or unbounded");
    JSONObject legacy=LibraryStore.copy(continuityBook);legacy.getJSONArray("chapters").getJSONObject(0).remove("continuityAfter");need(AuthorWorkflow.continuityContext(legacy).getJSONObject("handoff").has("legacy"),"Existing books cannot use the new writing contract");
    checks.put("Oversized prose has explicit bounded excerpts and existing books derive a handoff without migration");
    JSONObject response=LibraryStore.copy(draft);response.put("continuityAfter",new JSONObject().put("location","Workshop").put("lastConcreteAction","Ivo waited."));AuthorWorkflow.accept(book,response,true,1);need(response.getJSONObject("writingWorkflow").getInt("version")==1&&response.getJSONObject("continuityAfter").getString("location").equals("Workshop"),"A resumed older request is falsely labeled as the new contract or loses its handoff");
    response.put("continuityAfter","invalid handoff");boolean invalid=false;try{AuthorWorkflow.accept(book,response,true);}catch(IOException expected){invalid=true;}need(invalid,"Malformed continuity handoff accepted as trusted state");checks.put("Saved-request provenance remains accurate and malformed new continuity metadata is rejected");
    JSONObject report=new JSONObject().put("passed",true).put("checks",checks).put("environment","Host JVM with compiled production classes; not Android runtime or subjective literary-quality proof");
    Files.write(Paths.get(args[1]),report.toString(2).getBytes(StandardCharsets.UTF_8));Files.write(Paths.get(args[2]),request.toString(2).getBytes(StandardCharsets.UTF_8));System.out.println(report.toString(2));
  }
}
