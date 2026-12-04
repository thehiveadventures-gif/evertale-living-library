package com.evertale.library;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.json.*;

/** Text-only synthetic trial through production builders/validators. No device publication claim. */
public final class WritingLiveFixtures {
  private static JSONObject read(String path)throws Exception{return new JSONObject(new String(Files.readAllBytes(Paths.get(path)),StandardCharsets.UTF_8));}
  private static void save(String path,JSONObject value)throws Exception{Files.write(Paths.get(path),value.toString(2).getBytes(StandardCharsets.UTF_8));}
  public static void main(String[] args)throws Exception{
    if(args[0].equals("request")){
      JSONObject book;
      if(args[2].equals("opening")){
        JSONArray styles=new JSONArray(new String(Files.readAllBytes(Paths.get(args[3])),StandardCharsets.UTF_8));
        book=new JSONObject().put("id","invented-writing-trial").put("title","An unwritten world").put("genre","Quiet contemporary mystery")
          .put("writingStyle",styles.getJSONObject(0)).put("bible",LibraryStore.emptyBible()).put("chapters",new JSONArray())
          .put("instruction","Invented fiction for a writing trial. Nora Bell, 35, works in a small county records office in an ordinary present-day town. On Thursday afternoon she needs to recover a legible marriage entry from a water-damaged register so widow Mara Ellis can submit a pension claim by Friday. Mara is present for this appointment; her late husband was Peter Ellis. Nora's older brother Eli is a carpenter and is due to collect her after work. Nora is competent, quietly funny, and reluctant to admit when she needs help. She has a well-managed diagnosis of schizophrenia, a background fact only. No symptom episode occurs in these installments; do not add voices, hallucinations, supernatural perception, or a medical crisis. This is a practical problem and a relationship story, not a diagnostic mystery. Much later, a sealed box in the archive may pose an unrelated historical puzzle, but do not introduce or reveal it in these installments. Use close third-person past tense throughout. Open with Nora's concrete work and Mara's immediate need, not an unexplained conspiracy or an atmospheric monologue.");
      }else book=read(args[3]);
      String direction=args[2].equals("opening")?"Write an intelligible opening. Let Mara and Nora begin solving the damaged-entry problem together; establish their roles and why tomorrow matters. Allow ordinary dialogue and one modest, earned step forward. Do not solve the entire book or invent a fresh threat.":"Continue directly from the actual last action. Keep the same afternoon unless you show the transition. Develop the practical repair/search and the women's changing trust through a choice and its consequence. Let Eli enter only if his arrival is established. Retain what they have already learned and where relevant objects were left. No medical episode, new conspiracy, dramatic cliffhanger, or repeated first introduction. A quiet earned ending is welcome.";
      save(args[4]+"-book-before.json",book);
      save(args[4]+"-request.json",CommunityProvider.authorRequest(book,direction,read(args[1]).getJSONArray("data"),UUID.randomUUID().toString()));
    }else if(args[0].equals("accept")){
      JSONObject book=read(args[1]),generation=read(args[2]);String text=generation.optString("text");if(generation.optJSONObject("message")!=null)text=generation.getJSONObject("message").optString("content",text);
      JSONObject draft=CommunityProvider.decodeDraft(text);LibraryStore.validateDraft(draft);AuthorWorkflow.accept(book,draft,true);
      draft.put("bibleAfter",Providers.mergeBible(book.getJSONObject("bible"),draft.getJSONObject("bibleAfter"))).put("authorProvider","AI Horde · "+generation.optString("model"));
      save(args[3]+"-accepted.json",draft);
      // Host-only context fixture: assets are deliberately absent. This does not publish in the app.
      draft.put("status","published").put("id","synthetic-text-"+(book.getJSONArray("chapters").length()+1));book.getJSONArray("chapters").put(draft);book.put("bible",draft.getJSONObject("bibleAfter"));if(book.getJSONArray("chapters").length()==1)book.put("title",draft.optString("bookTitle",book.getString("title")));
      save(args[3]+"-context-fixture.json",book);
    }else throw new IllegalArgumentException("Unknown fixture action");
  }
}
