package com.evertale.library;

import android.content.Context;
import java.io.*;
import java.util.*;
import org.json.*;

/** Researched craft guidance, independent of the narrator's speaking voice and book artwork. */
public final class WritingStyles {
  public static final String DEFAULT="james-bardwell";
  private static JSONArray profiles;
  public static synchronized void load(Context context)throws Exception {
    if(profiles!=null)return;
    try(InputStream in=context.getAssets().open("writing-styles.json")){profiles=new JSONArray(LibraryStore.read(in,150000));}
  }
  public static synchronized JSONArray catalog()throws Exception {
    if(profiles==null)throw new IOException("The writing library is still opening");
    return new JSONArray(profiles.toString());
  }
  public static JSONObject find(String id)throws Exception {
    JSONArray all=catalog();for(int i=0;i<all.length();i++){JSONObject p=all.getJSONObject(i);if(p.getString("id").equals(id))return p;}
    throw new IOException("Choose a writing style from the library");
  }
  public static JSONObject selected(JSONObject book)throws Exception {
    JSONObject profile=book.optJSONObject("writingStyle");return profile==null?find(DEFAULT):LibraryStore.copy(profile);
  }
  public static void validate(JSONObject p)throws Exception {
    if(p==null||p.toString().length()>24000||p.optString("name").trim().isEmpty()||p.optString("name").length()>120||p.optJSONObject("craft")==null)throw new IOException("This story contains an unreadable writing profile");
    JSONObject craft=p.getJSONObject("craft");for(Iterator<String> it=craft.keys();it.hasNext();){String key=it.next();if(key.length()>60||!(craft.get(key) instanceof String)||craft.getString(key).length()>3000)throw new IOException("This writing profile is too large");}
  }
  public static String instruction(JSONObject book)throws Exception {
    JSONObject p=selected(book);validate(p);StringBuilder text=new StringBuilder("Writing influence: ").append(p.getString("name")).append(". Apply these craft principles throughout the installment: narrative voice, sentences, dialogue, characterization, pacing, plot construction and thematic development. These are original stories, not borrowed characters, quotations or plots. Preserve established story facts and earlier published chapters.\n");
    JSONObject craft=p.getJSONObject("craft");for(Iterator<String> it=craft.keys();it.hasNext();){String key=it.next();text.append(key).append(": ").append(craft.getString(key)).append('\n');}
    String notes=book.optString("styleNotes");if(!notes.isEmpty())text.append("Additional craft direction: ").append(notes).append('\n');
    text.append("This selection affects future writing only. It does not change the narrator voice or illustration style. The reader's new chapter direction may vary tone while retaining this craft foundation.");return text.toString();
  }
}
