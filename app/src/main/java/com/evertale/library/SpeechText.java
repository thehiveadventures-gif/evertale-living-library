package com.evertale.library;

/** Narration input only: canonical story text is kept intact. */
public final class SpeechText {
  public static final int VERSION=1;
  private static final String STARS="*\u204e\u2217\ufe61\uff0a";
  private SpeechText(){}
  public static boolean hasFormatting(String text){for(int i=0;i<text.length();i++)if(STARS.indexOf(text.charAt(i))>=0)return true;return false;}
  public static String clean(String text){
    String value=text.replaceAll("\\\\(?=["+STARS+"])","");
    // Keep a scene break as a pause, and keep numerical multiplication meaningful.
    value=value.replaceAll("(?m)^[\\t ]*(?:["+STARS+"][\\t ]*)+$","\n");
    value=value.replaceAll("(?<=\\d)[\\t ]*[*\u2217][\\t ]*(?=\\d)"," times ");
    value=value.replaceAll("["+STARS+"]","");
    return value.replaceAll("[\\t ]{2,}"," ").trim();
  }
}
