package com.evertale.library;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadataRetriever;
import android.util.AtomicFile;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.*;

/** Every mutation commits an independent copy. A failed write never changes published state. */
public final class LibraryStore {
  private static LibraryStore instance;
  public final Context context;
  public final File root, media;
  private final AtomicFile manifest;
  private JSONObject db;
  public interface Edit { void apply(JSONObject value) throws Exception; }
  public static synchronized LibraryStore get(Context c) throws Exception {
    if (instance == null) instance = new LibraryStore(c.getApplicationContext());
    return instance;
  }
  private LibraryStore(Context c) throws Exception {
    WritingStyles.load(c);
    context=c; root=new File(c.getFilesDir(),"library"); media=new File(root,"media");
    if (!media.isDirectory() && !media.mkdirs()) throw new IOException("Cannot open your library");
    manifest=new AtomicFile(new File(root,"library.json"));
    if (manifest.getBaseFile().exists()) {
      try (InputStream in=manifest.openRead()) { db=new JSONObject(read(in,8*1024*1024)); }
      validateLibrary(db);
    } else {
      db=new JSONObject().put("schema",1).put("genres",new JSONArray(Arrays.asList("Fantasy","Horror","Science fiction","Mystery","Adventure","Romance","Historical fiction","Western","Supernatural","Dystopian","Thriller"))).put("books",new JSONArray()).put("position",new JSONObject()).put("bookmarks",new JSONArray());
      commit(db);
    }
    JSONObject upgraded=copy(db);
    if(Genres.ensureChildrenShelf(upgraded))commit(upgraded);
  }
  public static String id() { return UUID.randomUUID().toString(); }
  public static String read(InputStream in,int max) throws IOException {
    ByteArrayOutputStream out=new ByteArrayOutputStream(); byte[] buf=new byte[16384]; int n;
    while((n=in.read(buf))!=-1){if(out.size()+n>max)throw new IOException("This file is too large");out.write(buf,0,n);} return out.toString("UTF-8");
  }
  public static JSONObject copy(JSONObject j) throws JSONException { return new JSONObject(j.toString()); }
  public synchronized JSONObject snapshot() throws Exception { return copy(db); }
  public synchronized void edit(Edit e) throws Exception { JSONObject next=copy(db);e.apply(next);commit(next); }
  private void commit(JSONObject next) throws Exception {
    FileOutputStream out=null;
    try {out=manifest.startWrite();out.write(next.toString().getBytes(StandardCharsets.UTF_8));manifest.finishWrite(out);db=next;}
    catch(Exception e){if(out!=null)manifest.failWrite(out);throw e;}
  }
  public static JSONObject book(JSONObject d,String id) throws Exception {
    JSONArray a=d.getJSONArray("books");for(int i=0;i<a.length();i++)if(a.getJSONObject(i).getString("id").equals(id))return a.getJSONObject(i);
    throw new IOException("This book could not be found");
  }
  public static JSONObject chapter(JSONObject b,String id) throws Exception {
    JSONArray a=b.getJSONArray("chapters");for(int i=0;i<a.length();i++)if(a.getJSONObject(i).getString("id").equals(id))return a.getJSONObject(i);
    throw new IOException("This chapter could not be found");
  }
  public JSONObject getBook(String id) throws Exception {return book(snapshot(),id);}
  public JSONObject getChapter(String b,String c) throws Exception {return chapter(getBook(b),c);}
  public void editChapter(String b,String c,Edit e) throws Exception {edit(d->e.apply(chapter(book(d,b),c)));}
  public String createBook(String genre,String instruction) throws Exception {
    return createBook(genre,instruction,WritingStyles.DEFAULT);
  }
  public String createBook(String genre,String instruction,String style) throws Exception {
    return createBook(genre,instruction,style,Narrators.defaultVoice(context));
  }
  public String createBook(String genre,String instruction,String style,String narrator) throws Exception {
    return createBook(new JSONArray().put(genre),instruction,style,narrator);
  }
  public String createBook(JSONArray genres,String instruction,String style,String narrator) throws Exception {
    final JSONArray chosen=Genres.normalize(genres);final String genre=chosen.getString(0);
    if(instruction.trim().isEmpty())throw new IOException("Give the author an idea, summary or direction to begin with");
    if(instruction.length()>16000)throw new IOException("Your story idea exceeds 16,000 characters. Your pasted text is kept at the desk");
    Narrators.speaker(narrator);
    final String key=id();edit(d->{
      JSONObject b=new JSONObject().put("id",key).put("title","An unwritten world").put("genre",genre).put("instruction",instruction).put("synopsis",instruction).put("cover","").put("bible",emptyBible()).put("chapters",new JSONArray()).put("createdAt",System.currentTimeMillis());
      b.put("writingStyle",WritingStyles.find(style));
      b.put("narrator",narrator).put("genres",chosen);
      b.getJSONObject("bible").put("voice",WritingStyles.find(style).getJSONObject("craft").getString("Narrative voice"));
      d.getJSONArray("books").put(b); JSONArray g=d.getJSONArray("genres");boolean exists=false;for(int i=0;i<g.length();i++)exists|=g.getString(i).equals(genre);if(!exists)g.put(genre);
    });return key;
  }
  public void setGenres(String b,JSONArray genres)throws Exception{
    final JSONArray chosen=Genres.normalize(genres);
    edit(d->{JSONObject book=book(d,b);if(book.optJSONObject("authorTask")!=null)throw new IOException("Resume the queued chapter before changing its genre blend");book.put("genres",chosen).put("genre",chosen.getString(0));JSONArray shelves=d.getJSONArray("genres");boolean found=false;for(int i=0;i<shelves.length();i++)found|=shelves.getString(i).equals(chosen.getString(0));if(!found)shelves.put(chosen.getString(0));});
  }
  public static JSONObject emptyBible() throws Exception {
    return new JSONObject().put("characters",new JSONArray()).put("relationships",new JSONArray()).put("locations",new JSONArray()).put("worldRules",new JSONArray()).put("objects",new JSONArray()).put("events",new JSONArray()).put("timeline",new JSONArray()).put("threads",new JSONArray()).put("voice","Lyrical, intimate third person; nuanced dialogue; hope earned through choices").put("artStyle","Detailed painterly deluxe book illustration; indigo, teal and warm amber; natural faces; no text").put("summaries",new JSONArray());
  }
  private static JSONObject emptyBibleFor(JSONObject book)throws Exception {
    JSONObject bible=emptyBible();bible.put("voice",WritingStyles.selected(book).getJSONObject("craft").getString("Narrative voice"));
    if(book.optJSONObject("bible")!=null&&!book.getJSONObject("bible").optString("artStyle").isEmpty())bible.put("artStyle",book.getJSONObject("bible").getString("artStyle"));return bible;
  }
  public String addChapter(String b,JSONObject draft) throws Exception {
    validateDraft(draft);final String[] key={id()};edit(d->{
      JSONObject bk=book(d,b);String generation=draft.optString("generationKey");JSONArray prior=bk.getJSONArray("chapters");if(!generation.isEmpty())for(int i=0;i<prior.length();i++)if(prior.getJSONObject(i).optString("generationKey").equals(generation)){key[0]=prior.getJSONObject(i).getString("id");return;}
      JSONObject c=copy(draft);c.put("id",key[0]).put("status","draft").put("phase","Awaiting illustrations").put("createdAt",System.currentTimeMillis()).put("voice",bk.optString("narrator",Narrators.defaultVoice(context))).put("bibleBefore",copy(bk.getJSONObject("bible")));
      if(bk.optJSONObject("revisionRequest")!=null){c.put("revisionOf",copy(bk.getJSONObject("revisionRequest")));bk.remove("revisionRequest");}
      c.put("writingStyle",draft.optJSONObject("writingStyle")==null?WritingStyles.selected(bk):copy(draft.getJSONObject("writingStyle")));
      JSONArray blend=draft.optJSONArray("genres")==null?Genres.selected(bk):Genres.normalize(draft.getJSONArray("genres"));c.put("genres",blend).put("genre",blend.getString(0));
      if(bk.optJSONObject("collaboration")!=null){JSONObject contributor=StoryExchange.identity(context);if(contributor.optString("name").isEmpty())throw new IOException("Choose your storyteller name before adding a shared chapter");c.put("contributor",contributor);StoryExchange.addContributor(bk.getJSONObject("collaboration"),contributor);}
      JSONArray scenes=c.getJSONArray("scenes");for(int i=0;i<scenes.length();i++){JSONObject s=scenes.getJSONObject(i);s.put("id",id()).put("image","").put("audio","").put("durationMs",0);}
      bk.getJSONArray("chapters").put(c);
      if(!generation.isEmpty()&&bk.optJSONObject("authorTask")!=null&&bk.getJSONObject("authorTask").optString("operation").equals(generation))bk.remove("authorTask");
      if(draft.optString("bookTitle").trim().length()>0&&bk.getJSONArray("chapters").length()==1&&!bk.has("revisionOrigin"))bk.put("title",draft.getString("bookTitle"));
      if(draft.optString("synopsis").trim().length()>0&&bk.getJSONArray("chapters").length()==1)bk.put("synopsis",draft.getString("synopsis"));
    });return key[0];
  }
  public void setWritingStyle(String b,String style,String notes)throws Exception {
    JSONObject profile=WritingStyles.find(style);if(notes.length()>2000)throw new IOException("Keep extra style notes under 2,000 characters");
    edit(d->book(d,b).put("writingStyle",profile).put("styleNotes",notes));
  }
  public void setNarrator(String b,String voice)throws Exception {
    Narrators.speaker(voice);edit(d->{JSONObject book=book(d,b);book.put("narrator",voice);JSONArray chapters=book.getJSONArray("chapters");for(int i=0;i<chapters.length();i++)if(!chapters.getJSONObject(i).optString("status").equals("published"))chapters.getJSONObject(i).put("voice",voice);});
  }
  public void deleteBook(String id)throws Exception {
    edit(d->{
      book(d,id);JSONArray books=d.getJSONArray("books"),kept=new JSONArray();
      for(int i=0;i<books.length();i++)if(!books.getJSONObject(i).getString("id").equals(id))kept.put(books.get(i));d.put("books",kept);
      JSONArray marks=d.getJSONArray("bookmarks"),remaining=new JSONArray();for(int i=0;i<marks.length();i++)if(!marks.getJSONObject(i).optString("book").equals(id))remaining.put(marks.get(i));d.put("bookmarks",remaining);
      if(d.getJSONObject("position").optString("book").equals(id))d.put("position",new JSONObject());
    });
    // Content-addressed files may be shared by other editions; do not unlink them here.
  }
  public String revise(String b,String c,String changes)throws Exception {
    if(changes.trim().length()<5||changes.length()>6000)throw new IOException("Describe the changes in 5 to 6,000 characters");
    String key=id();edit(d->{
      JSONObject original=book(d,b),source=chapter(original,c);JSONArray all=original.getJSONArray("chapters"),prior=new JSONArray();int index=-1;
      for(int i=0;i<all.length();i++){JSONObject item=all.getJSONObject(i);if(item.getString("id").equals(c)){index=i;break;}if(!item.optString("status").equals("published"))throw new IOException("Revise the unfinished earlier chapter first");prior.put(copy(item));}
      if(index<0)throw new IOException("The chapter to revise was not found");StringBuilder text=new StringBuilder();JSONArray scenes=source.getJSONArray("scenes");for(int i=0;i<scenes.length();i++)text.append(scenes.getJSONObject(i).getString("text")).append("\n\n");
      JSONObject fresh=copy(original);for(String field:new String[]{"authorTask","authorRecovery","error","job","pendingDirection","revisionRequest","narrationEdition"})fresh.remove(field);
      JSONObject origin=new JSONObject().put("book",b).put("chapter",c).put("index",index);
      fresh.put("id",key).put("title",original.getString("title")+" · Revised").put("chapters",prior).put("forkedFrom",b).put("revisionOrigin",origin)
        .put("bible",prior.length()>0?copy(prior.getJSONObject(prior.length()-1).getJSONObject("bibleAfter")):emptyBibleFor(original))
        .put("revisionRequest",new JSONObject().put("book",b).put("chapter",c).put("index",index).put("title",source.getString("title")).put("text",text.toString()).put("changes",changes.trim()));
      if(index==0)fresh.put("cover","");d.getJSONArray("books").put(fresh);
    });return key;
  }
  public String narrationEdition(String b,String voice)throws Exception {
    Narrators.speaker(voice);String key=id();edit(d->{
      JSONObject original=book(d,b);if(original.getJSONArray("chapters").length()==0)throw new IOException("Write a chapter before creating a narration edition");
      JSONObject fresh=copy(original);for(String field:new String[]{"authorTask","authorRecovery","error","job","pendingDirection","revisionRequest"})fresh.remove(field);
      fresh.put("id",key).put("title",original.getString("title")+" · "+Narrators.label(voice)).put("forkedFrom",b).put("narrator",voice).put("narrationEdition",true);
      JSONArray chapters=fresh.getJSONArray("chapters");for(int i=0;i<chapters.length();i++){
        JSONObject chapter=chapters.getJSONObject(i);if(!chapter.optString("status").equals("published"))throw new IOException("Finish the story's draft chapters before changing its recorded narration");
        chapter.put("status","draft").put("phase","New narration to prepare").put("voice",voice).remove("publishedAt");JSONArray scenes=chapter.getJSONArray("scenes");
        for(int j=0;j<scenes.length();j++)scenes.getJSONObject(j).put("audio","").put("durationMs",0).put("narrator",voice);
      }
      fresh.put("bible",emptyBibleFor(original));d.getJSONArray("books").put(fresh);
    });return key;
  }
  public static void validateDraft(JSONObject c) throws Exception {
    if(c.optString("title").trim().isEmpty()||c.optString("title").length()>250)throw new IOException("Chapter needs a title");
    JSONArray a=c.optJSONArray("scenes");if(a==null||a.length()<2||a.length()>12)throw new IOException("A chapter needs 2 to 12 illustrated scenes");
    int total=0;for(int i=0;i<a.length();i++){JSONObject s=a.getJSONObject(i);int n=s.optString("text").trim().length();total+=n;if(n<25||n>12000||s.optString("prompt").trim().length()<10)throw new IOException("Each scene needs story text and a meaningful art prompt");}
    if(total>60000)throw new IOException("Chapter is too long; split it into installments");
    if(c.optJSONObject("bibleAfter")==null||c.optString("summary").trim().isEmpty())throw new IOException("The chapter needs its continuity bible and summary");
  }
  public File file(String path) throws IOException {
    if(!path.matches("media/[a-f0-9]{64}\\.(webp|wav|m4a|mp3)"))throw new IOException("Invalid local asset");
    return new File(root,path);
  }
  public static String sha(byte[] b) throws Exception {byte[] hash=MessageDigest.getInstance("SHA-256").digest(b);StringBuilder s=new StringBuilder();for(byte v:hash)s.append(String.format(Locale.ROOT,"%02x",v&255));return s.toString();}
  public String asset(byte[] bytes,String ext) throws Exception {
    String key="media/"+sha(bytes)+"."+ext;File to=file(key);if(to.isFile())return key;
    File stage=File.createTempFile("asset-",".part",media);
    try(FileOutputStream out=new FileOutputStream(stage)){out.write(bytes);out.getFD().sync();}
    if(!stage.renameTo(to)&&!to.isFile()){stage.delete();throw new IOException("Could not save media");}stage.delete();return key;
  }
  public String image(InputStream in) throws Exception {
    byte[] bytes;ByteArrayOutputStream raw=new ByteArrayOutputStream();byte[] buf=new byte[16384];int n;while((n=in.read(buf))!=-1){if(raw.size()+n>24*1024*1024)throw new IOException("Image is too large");raw.write(buf,0,n);}bytes=raw.toByteArray();
    BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(bytes,0,bytes.length,bounds);
    if(bounds.outWidth<320||bounds.outHeight<320||bounds.outWidth>8192||bounds.outHeight>8192)throw new IOException("Choose an illustration at least 320 pixels wide and high (maximum 8192)");
    BitmapFactory.Options opts=new BitmapFactory.Options();while(bounds.outWidth/(opts.inSampleSize==0?1:opts.inSampleSize)>2048||bounds.outHeight/(opts.inSampleSize==0?1:opts.inSampleSize)>2048)opts.inSampleSize=opts.inSampleSize<2?2:opts.inSampleSize*2;
    Bitmap bitmap=BitmapFactory.decodeByteArray(bytes,0,bytes.length,opts);if(bitmap==null)throw new IOException("This image cannot be read");
    ByteArrayOutputStream out=new ByteArrayOutputStream();bitmap.compress(Bitmap.CompressFormat.WEBP_LOSSY,90,out);bitmap.recycle();return asset(out.toByteArray(),"webp");
  }
  public long duration(String path) throws Exception {
    MediaMetadataRetriever r=new MediaMetadataRetriever();try{r.setDataSource(file(path).getAbsolutePath());long n=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));if(n<100)throw new IOException("Audio is empty");return n;}finally{r.release();}
  }
  public void assignImage(String b,String c,int i,String path,String provider) throws Exception {
    edit(d->{JSONObject bk=book(d,b),ch=chapter(bk,c);if(ch.optString("status").equals("published"))throw new IOException("Fork the chapter before changing published illustrations");JSONObject scene=ch.getJSONArray("scenes").getJSONObject(i);scene.put("image",path).put("imageProvider",provider);for(String field:new String[]{"artTask","artErrorKind","artErrorPrompt","artError"})scene.remove(field);if(bk.optString("cover").isEmpty())bk.put("cover",path);});
  }
  /** Cheap UI hint for existing recordings; playback independently verifies every hash and duration. */
  public boolean hasNarration(JSONObject ch) {
    try{JSONArray scenes=ch.getJSONArray("scenes");if(scenes.length()<2)return false;String voice=ch.optString("voice","lilt");for(int i=0;i<scenes.length();i++){JSONObject s=scenes.getJSONObject(i);if(s.optString("audio").isEmpty()||!file(s.getString("audio")).isFile()||s.optLong("durationMs")<100||!voice.equals(s.optString("narrator","lilt")))return false;}return true;}catch(Exception e){return false;}
  }
  public void verifyAudio(JSONObject ch)throws Exception {
    validateDraft(ch);if(!hasNarration(ch))throw new IOException("Narration is still being prepared. Your completed scenes are saved.");
    JSONArray scenes=ch.getJSONArray("scenes");for(int i=0;i<scenes.length();i++){JSONObject s=scenes.getJSONObject(i);String audio=s.getString("audio");verifyHash(audio);if(Math.abs(duration(audio)-s.getLong("durationMs"))>100)throw new IOException("Scene "+(i+1)+" timing does not match its saved narration");}
  }
  public void setScenePrompt(String b,String c,int index,String prompt)throws Exception {
    prompt=prompt.trim();if(prompt.length()<10||prompt.length()>6000)throw new IOException("Use a scene description between 10 and 6,000 characters");final String text=prompt;
    editChapter(b,c,ch->{if(ch.optString("status").equals("published"))throw new IOException("Branch before changing published illustrations");JSONObject scene=ch.getJSONArray("scenes").getJSONObject(index);if(!scene.optString("image").isEmpty())throw new IOException("This completed illustration is kept. Use Change illustration to replace it.");scene.put("prompt",text);for(String field:new String[]{"artTask","artErrorKind","artErrorPrompt","artError"})scene.remove(field);});
  }
  public void publish(String b,String c) throws Exception {
    edit(d->{JSONObject bk=book(d,b),ch=chapter(bk,c);validateDraft(ch);if(ch.optString("status").equals("published"))return;
      JSONArray chapters=bk.getJSONArray("chapters");for(int j=0;j<chapters.length();j++){JSONObject p=chapters.getJSONObject(j);if(p.getString("id").equals(c))break;if(!p.optString("status").equals("published"))throw new IOException("Publish earlier chapters first, or make an alternate branch");}
      verifyMedia(ch);if(bk.optString("cover").isEmpty()||!file(bk.getString("cover")).isFile())throw new IOException("The book cover is missing");
      ch.put("status","published").put("phase","Available offline").put("publishedAt",System.currentTimeMillis()).remove("error");
      JSONObject bible=copy(ch.getJSONObject("bibleAfter"));JSONArray summaries=bible.optJSONArray("summaries");if(summaries==null)summaries=new JSONArray();summaries.put(ch.getString("summary"));bible.put("summaries",summaries);bk.put("bible",bible);
    });
  }
  public void verifyMedia(JSONObject ch) throws Exception {
    verifyAudio(ch);
    JSONArray a=ch.getJSONArray("scenes");Set<String> unique=new HashSet<>();
    for(int i=0;i<a.length();i++){JSONObject s=a.getJSONObject(i);String image=s.optString("image"),audio=s.optString("audio");if(image.isEmpty()||!file(image).isFile()||audio.isEmpty()||!file(audio).isFile())throw new IOException("Scene "+(i+1)+" still needs its illustration and narration");
      verifyHash(image);verifyHash(audio);BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;BitmapFactory.decodeFile(file(image).getPath(),bounds);if(bounds.outWidth<320||bounds.outHeight<320)throw new IOException("A scene image is unreadable");
      if(!unique.add(image))throw new IOException("Each scene needs a distinct illustration");
    }
  }
  public void verifyHash(String path) throws Exception {if(!sha(Files.readAllBytes(file(path).toPath())).equals(new File(path).getName().split("\\.")[0]))throw new IOException("A saved asset is damaged; restore a backup or regenerate this scene");}
  public String fork(String b,int through,String name) throws Exception {
    final String key=id();edit(d->{JSONObject original=book(d,b),fresh=copy(original);JSONArray a=original.getJSONArray("chapters"),chapters=new JSONArray();for(int i=0;i<=through&&i<a.length();i++){JSONObject c=a.getJSONObject(i);if(!c.optString("status").equals("published"))break;chapters.put(copy(c));}
      fresh.put("id",key).put("title",original.getString("title")+" · "+name).put("chapters",chapters).put("forkedFrom",b).put("bible",chapters.length()>0?copy(chapters.getJSONObject(chapters.length()-1).getJSONObject("bibleAfter")):emptyBibleFor(original));d.getJSONArray("books").put(fresh);
      for(String field:new String[]{"authorTask","authorRecovery","job","error","pendingDirection","revisionRequest","narrationEdition"})fresh.remove(field);
    });return key;
  }
  public static void validateLibrary(JSONObject value) throws Exception {if(value.optInt("schema")!=1||value.optJSONArray("books")==null||value.optJSONArray("genres")==null)throw new IOException("Unsupported library backup");}
  public void replace(JSONObject value) throws Exception {validateLibrary(value);edit(d->{for(Iterator<String> it=d.keys();it.hasNext();){it.next();it.remove();}Iterator<String> keys=value.keys();while(keys.hasNext()){String k=keys.next();d.put(k,value.get(k));}});}
  public void seed() throws Exception {
    if(context.getSharedPreferences("app",0).getBoolean("welcomeAdded",false))return;
    JSONObject demo;try(InputStream in=context.getAssets().open("welcome.json")){demo=new JSONObject(read(in,100000));}
    for(String name:new String[]{"harbor","workshop","shore"}){try(InputStream in=context.getAssets().open("art/"+name+".webp")){String p=image(in);JSONArray a=demo.getJSONArray("chapters").getJSONObject(0).getJSONArray("scenes");for(int i=0;i<a.length();i++)if(a.getJSONObject(i).optString("imageName").equals(name))a.getJSONObject(i).put("image",p).put("imageProvider","Bundled original illustration");if(name.equals("harbor"))demo.put("cover",p);}}
    boolean audioReady=true;JSONArray welcomeScenes=demo.getJSONArray("chapters").getJSONObject(0).getJSONArray("scenes");
    for(int i=0;i<welcomeScenes.length();i++){JSONObject scene=welcomeScenes.getJSONObject(i);String name=scene.optString("audioName");if(name.isEmpty()){audioReady=false;continue;}try(InputStream in=context.getAssets().open("audio/"+name)){byte[] bytes;ByteArrayOutputStream output=new ByteArrayOutputStream();byte[] buffer=new byte[16384];int n;while((n=in.read(buffer))!=-1)output.write(buffer,0,n);bytes=output.toByteArray();String p=asset(bytes,"m4a");scene.put("audio",p).put("durationMs",duration(p)).put("narrator","lilt");}catch(IOException e){audioReady=false;}}
    edit(d->{JSONArray a=d.getJSONArray("books");boolean exists=false;for(int i=0;i<a.length();i++)exists|=a.getJSONObject(i).optString("id").equals(demo.getString("id"));if(!exists)a.put(demo);});
    if(audioReady)publish(demo.getString("id"),demo.getJSONArray("chapters").getJSONObject(0).getString("id"));
    context.getSharedPreferences("app",0).edit().putBoolean("welcomeAdded",true).commit();
  }
}
