package com.evertale.library;

import java.io.IOException;
import java.util.*;
import org.json.*;

/** Ordered writing influences; the first entry alone selects the solo bookshelf. */
public final class Genres {
  private Genres(){}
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
    JSONArray values=selected(book);return "Genre blend: "+values+". Blend ALL selected genres organically in the same story's content, atmosphere, stakes and pacing. The first genre, "+values.getString(0)+", chooses the library shelf; it is not permission to ignore the other genres. Honor the owner's direction about balance. Keep the chosen prose craft profile and existing canon; do not restart or abruptly change established events to demonstrate a genre.";
  }
}
