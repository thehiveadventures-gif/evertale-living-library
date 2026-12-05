package com.evertale.library;

import java.io.IOException;
import java.util.*;
import org.json.*;

/** Ordered writing influences; the first entry alone selects the solo bookshelf. */
public final class Genres {
  public static final String CHILDREN = "Children's Books";
  private Genres(){}
  /** Add the new built-in shelf without reordering custom shelves or touching books. */
  public static boolean ensureChildrenShelf(JSONObject library)throws Exception{
    JSONArray shelves=library.getJSONArray("genres");
    for(int i=0;i<shelves.length();i++)if(CHILDREN.equalsIgnoreCase(shelves.getString(i).trim()))return false;
    shelves.put(CHILDREN);return true;
  }
  public static JSONArray normalize(JSONArray values)throws Exception{
    if(values==null||values.length()==0||values.length()>64)throw new IOException("Choose a first genre, then any genres you want to blend");
    JSONArray out=new JSONArray();Set<String> seen=new HashSet<>();
    for(int i=0;i<values.length();i++){
      Object value=values.get(i);if(!(value instanceof String))throw new IOException("Choose genre names from your shelves");String name=((String)value).trim();
      if(name.isEmpty()||name.length()>60)throw new IOException("Use genre names of 1 to 60 characters");
      if(seen.add(name.toLowerCase(Locale.ROOT)))out.put(name);
    }return out;
  }
  public static JSONArray selected(JSONObject book)throws Exception{
    JSONArray values=book.optJSONArray("genres");if(values!=null)try{return normalize(values);}catch(Exception ignored){}
    String legacy=book.optString("genre","Fantasy").trim();return new JSONArray().put(legacy.isEmpty()?"Fantasy":legacy);
  }
  public static String instruction(JSONObject book)throws Exception{
    JSONArray values=selected(book);String audience="";
    for(int i=0;i<values.length();i++)if(CHILDREN.equalsIgnoreCase(values.getString(i)))audience=" Children's Books audience: write for children, honoring any specified reading age. Use age-appropriate language, understandable stakes and a reassuring resolution. Keep every blended genre child-appropriate; exclude graphic violence and sexual content.";
    return "Genre blend: "+values+". Blend ALL selected genres organically in the same story's content, atmosphere, stakes and pacing. The first genre, "+values.getString(0)+", chooses the library shelf; it is not permission to ignore the other genres. Honor the owner's direction about balance. Keep the chosen prose craft profile and existing canon; do not restart or abruptly change established events to demonstrate a genre."+audience;
  }
}
