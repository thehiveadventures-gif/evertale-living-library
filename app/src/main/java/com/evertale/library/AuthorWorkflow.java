package com.evertale.library;

import java.io.IOException;
import java.util.*;
import org.json.*;

/** Reader knowledge is derived from published text, separately from the author's primer. */
public final class AuthorWorkflow {
  public static final int VERSION=2;
  private AuthorWorkflow(){}
  public static int published(JSONObject book)throws Exception {
    int n=0;JSONArray chapters=book.getJSONArray("chapters");
    for(int i=0;i<chapters.length();i++)if(chapters.getJSONObject(i).optString("status").equals("published"))n++;
    return n;
  }
  public static String stage(JSONObject book)throws Exception {
    return book.optJSONObject("revisionRequest")!=null?"revision":published(book)==0?"opening":"continuation";
  }
  private static JSONArray joined(JSONArray before,JSONArray after,int max)throws Exception {
    LinkedHashSet<String> values=new LinkedHashSet<>();
    for(JSONArray a:new JSONArray[]{before,after})if(a!=null)for(int i=0;i<a.length();i++){
      String value=a.optString(i).trim();if(!value.isEmpty()&&value.length()<=1200)values.add(value);
    }
    JSONArray out=new JSONArray();int skip=Math.max(0,values.size()-max),i=0;
    for(String value:values)if(i++>=skip)out.put(value);return out;
  }
  private static JSONObject empty()throws Exception {
    return new JSONObject().put("introducedCharacters",new JSONArray()).put("knownFacts",new JSONArray()).put("openQuestions",new JSONArray());
  }
  public static JSONObject readerBefore(JSONObject book)throws Exception {
    JSONObject reader=empty();JSONArray chapters=book.getJSONArray("chapters");
    for(int i=0;i<chapters.length();i++){
      JSONObject chapter=chapters.getJSONObject(i);if(!chapter.optString("status").equals("published"))continue;
      JSONObject after=chapter.optJSONObject("readerAfter");
      if(after!=null)reader=combine(reader,after);
      else {
        JSONObject legacy=empty();legacy.getJSONArray("knownFacts").put(chapter.optString("summary"));
        JSONObject bible=chapter.optJSONObject("bibleAfter");JSONArray people=bible==null?null:bible.optJSONArray("characters");
        if(people!=null)for(int j=0;j<people.length();j++){JSONObject person=people.optJSONObject(j);if(person!=null)legacy.getJSONArray("introducedCharacters").put(person.optString("name"));}
        reader=combine(reader,legacy);
      }
    }
    return reader;
  }
  private static JSONObject combine(JSONObject before,JSONObject after)throws Exception {
    JSONArray questions=joined(before.optJSONArray("openQuestions"),after.optJSONArray("openQuestions"),24),resolved=joined(null,after.optJSONArray("resolvedQuestions"),12),remaining=new JSONArray();
    for(int i=0;i<questions.length();i++){String question=questions.getString(i);boolean answered=false;for(int j=0;j<resolved.length();j++)answered|=question.equalsIgnoreCase(resolved.getString(j));if(!answered)remaining.put(question);}
    return new JSONObject().put("introducedCharacters",joined(before.optJSONArray("introducedCharacters"),after.optJSONArray("introducedCharacters"),100))
      .put("knownFacts",joined(before.optJSONArray("knownFacts"),after.optJSONArray("knownFacts"),24))
      .put("openQuestions",joined(null,remaining,12)).put("resolvedQuestions",resolved);
  }
  private static String lastPublishedEnding(JSONObject book)throws Exception {
    String text="";JSONArray chapters=book.getJSONArray("chapters");for(int i=0;i<chapters.length();i++){
      JSONObject chapter=chapters.getJSONObject(i);if(!chapter.optString("status").equals("published"))continue;JSONArray scenes=chapter.optJSONArray("scenes");
      if(scenes!=null&&scenes.length()>0)text=scenes.getJSONObject(scenes.length()-1).optString("text");
    }
    int start=Math.max(0,text.length()-3000);if(start>0&&Character.isLowSurrogate(text.charAt(start)))start--;return text.substring(start);
  }
  public static String instruction(JSONObject book)throws Exception {
    int count=published(book);String stage=stage(book);
    String opening=count==0?
      "THIS IS CHAPTER ONE. The reader knows nothing about this world. A long primer is an author's private plan, not a previous chapter the reader has read. Start at an intelligible beginning near the protagonist's first meaningful disturbance. Establish one viewpoint character, where they are, what they are doing, and a concrete immediate want or concern. Give the reader a human reason to care through action, a relationship or a small choice before raising the larger stakes. Introduce supporting characters with their role or relationship when they become relevant. Explain a necessary unfamiliar term in context. Keep later revelations, mythology, villains and planned climaxes for later. A mystery may withhold its answer; it must not withhold the basic context needed to follow this scene. Do not summarize the entire primer, start after its future events, or open with a crowd of unexplained names.":
      "Continue from the last published scene's consequences. Use only the reader knowledge below as already introduced. Reorient briefly after a time, place or viewpoint change. Introduce new people, relationships and lore before relying on them. Let discoveries and choices earn progress toward established story questions; retain unresolved threads without repeating the whole backstory. Do not rush through the future outline to a climax.";
    return WritingContract.text()+"\nDEFAULT NOVEL WORKFLOW v2 · stage="+stage+" · installment="+(count+1)+"\n"+opening+
      "\nBefore drafting, choose a viewpoint, setting, immediate goal and a small sequence of causal scene beats. Separate what must be introduced now from what should be held back. Then write scenes, weaving necessary exposition into action and dialogue. At a person's first meaningful appearance, place them with a natural role or relationship phrase, such as 'her younger brother'. A relationship written only in your plan or continuity notes has NOT been explained to the reader: make it clear in the prose before relying on it. Review the opening as a first-time reader: who, where, what matters now, and why care? Revise confusing entrances before returning the result. Build curiosity with understandable stakes. These are defaults; honor the user's explicit structural requests.\nReader knowledge from published installments only: "+readerBefore(book)+
      "\nActual ending of the latest published scene (already read; use it for the transition): "+lastPublishedEnding(book)+
      "\nReturn a compact chapterPlan with viewpoint, setting, immediateGoal, introduceNow, holdBack and sceneBeats. Return readerAfter with introducedCharacters, knownFacts, openQuestions and resolvedQuestions containing ONLY what these new scenes actually show or explain. Keep unanswered questions alive; copy a prior question into resolvedQuestions only when these scenes answer it. A person's mention in the primer alone does not introduce them to the reader.\n";
  }
  /** Evidence supplied fresh per request. No stored book or prior prose is modified. */
  public static JSONObject continuityContext(JSONObject book)throws Exception {
    JSONArray chapters=book.getJSONArray("chapters"),history=new JSONArray(),recaps=new JSONArray();
    for(int i=0;i<chapters.length();i++)if(chapters.getJSONObject(i).optString("status").equals("published"))history.put(chapters.getJSONObject(i));
    for(int i=0;i<history.length();i++)if(i==0||i>=history.length()-8){JSONObject ch=history.getJSONObject(i);recaps.put(new JSONObject().put("chapter",i+1).put("title",ch.optString("title")).put("summary",head(ch.optString("summary"),900)));}
    JSONArray recent=new JSONArray();for(int i=Math.max(0,history.length()-2);i<history.length();i++){
      JSONObject ch=history.getJSONObject(i);String prose=prose(ch);int limit=i==history.length()-1?14000:3500;
      JSONObject item=new JSONObject().put("chapter",i+1).put("title",ch.optString("title")).put("completeText",prose.length()<=limit);
      if(prose.length()<=limit)item.put("text",prose);else if(i==history.length()-1)item.put("openingExcerpt",head(prose,3000)).put("endingExcerpt",tail(prose,limit-3000)).put("omission","Middle prose omitted to fit the bounded context; use recap, bible and ending for the transition.");else item.put("endingExcerpt",tail(prose,limit)).put("omission","Only this older chapter's ending fits; its recap remains above.");
      recent.put(item);
    }
    JSONObject last=history.length()==0?null:history.getJSONObject(history.length()-1),state=last==null?null:last.optJSONObject("continuityAfter");
    JSONObject packet=new JSONObject().put("source","Published prose only; unpublished drafts and future primer events are not established history").put("publishedChapters",history.length()).put("recaps",recaps).put("recentPublishedProse",recent).put("handoff",state==null?new JSONObject().put("legacy","No structured handoff was saved; infer the current scene from the actual ending, never invent missing past events."):LibraryStore.copy(state));
    if(last!=null)packet.put("lastEstablishedActionSource",tail(prose(last),3000));return packet;
  }
  private static String prose(JSONObject ch)throws Exception {StringBuilder text=new StringBuilder();JSONArray scenes=ch.optJSONArray("scenes");if(scenes!=null)for(int i=0;i<scenes.length();i++){if(text.length()>0)text.append("\n\n");text.append(scenes.getJSONObject(i).optString("text"));}return text.toString();}
  private static String head(String text,int limit){int end=Math.min(text.length(),limit);if(end>0&&Character.isHighSurrogate(text.charAt(end-1)))end--;return text.substring(0,end);}
  private static String tail(String text,int limit){int start=Math.max(0,text.length()-limit);if(start>0&&Character.isLowSurrogate(text.charAt(start)))start--;return text.substring(start);}
  public static String revisionInstruction(JSONObject book)throws Exception {
    JSONObject revision=book.optJSONObject("revisionRequest");if(revision==null)return "";
    return "\nREVISION TASK: Rewrite the selected existing installment according to the user's requested changes, rather than writing a sequel. Earlier installments below remain intact. Later chapters of the original edition are not reader context for this revision. Preserve established facts unless the requested change explicitly alters them. Introduce the story properly when rewriting chapter one.\nRequested changes: "+revision.getString("changes")+
      "\nExisting chapter title: "+revision.optString("title")+"\nExisting chapter to revise (creative source material):\n"+revision.getString("text")+"\nEnd of source chapter. Return a complete replacement installment in the normal JSON schema.\n";
  }
  public static void accept(JSONObject book,JSONObject draft,boolean required)throws Exception {accept(book,draft,required,VERSION);}
  public static void accept(JSONObject book,JSONObject draft,boolean required,int requestVersion)throws Exception {
    JSONObject plan=draft.optJSONObject("chapterPlan"),after=draft.optJSONObject("readerAfter");
    if(required){
      if(plan==null||plan.toString().length()>12000||plan.optString("viewpoint").trim().isEmpty()||plan.optString("setting").trim().isEmpty()||plan.optString("immediateGoal").trim().isEmpty()||plan.optJSONArray("sceneBeats")==null||plan.getJSONArray("sceneBeats").length()<2)
        throw new IOException("The author did not finish its introduction and scene plan");
      if(after==null||after.optJSONArray("introducedCharacters")==null||after.optJSONArray("knownFacts")==null||after.optJSONArray("openQuestions")==null)
        throw new IOException("The author did not finish the reader's continuity notes");
    }
    JSONObject handoff=draft.optJSONObject("continuityAfter");
    if(draft.has("continuityAfter")&&(handoff==null||handoff.toString().length()>8000))throw new IOException("The author returned an invalid continuity handoff");
    if(after!=null)draft.put("readerAfter",combine(readerBefore(book),after));
    draft.put("writingWorkflow",new JSONObject().put("version",requestVersion).put("stage",stage(book)).put("chapterNumber",published(book)+1).put("readerBefore",readerBefore(book)));
  }
}
