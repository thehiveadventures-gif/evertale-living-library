package com.evertale.library;

import android.content.Context;
import java.io.IOException;
import org.json.*;

/** Both voices use the already bundled, original offline model. */
public final class Narrators {
  public static final String MALE="bruno", FEMALE="lilt";
  private Narrators(){}
  public static boolean bundled(String id){return MALE.equals(id)||FEMALE.equals(id);}
  public static int speaker(String id)throws IOException {
    if(MALE.equals(id))return 2;
    if(FEMALE.equals(id))return 3;
    throw new IOException("Choose the bundled male or female narrator");
  }
  public static String label(String id){return MALE.equals(id)?"Male · Bruno":FEMALE.equals(id)?"Female · Lilt":"Installed voice";}
  public static JSONArray catalog()throws Exception {
    return new JSONArray().put(new JSONObject().put("id",MALE).put("name","Male · Bruno · bundled offline"))
      .put(new JSONObject().put("id",FEMALE).put("name","Female · Lilt · bundled offline"));
  }
  public static String defaultVoice(Context context){return context.getSharedPreferences("app",0).getString("defaultNarrator",MALE);}
  public static void setDefault(Context context,String voice)throws Exception {
    speaker(voice);
    if(!context.getSharedPreferences("app",0).edit().putString("defaultNarrator",voice).commit())
      throw new IOException("The narrator preference could not be saved");
  }
}
