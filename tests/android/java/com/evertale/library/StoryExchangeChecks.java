package com.evertale.library;

import android.content.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.json.*;

/** Two independent app-private libraries exchanging real offline story bundles. */
public final class StoryExchangeChecks {
  public interface Checked {void run()throws Exception;}
  public interface Runner {void check(String name,Checked body);}
  private static void need(boolean yes,String why)throws Exception{if(!yes)throw new Exception(why);}
  private static LibraryStore isolated(Context base,String label)throws Exception {
    String tag="exchange-"+label+"-"+LibraryStore.id();File directory=new File(base.getFilesDir(),tag);directory.mkdirs();
    Context context=new ContextWrapper(base){public File getFilesDir(){return directory;}public File getCacheDir(){File cache=new File(directory,"cache");cache.mkdirs();return cache;}public Context getApplicationContext(){return this;}public SharedPreferences getSharedPreferences(String name,int mode){return base.getSharedPreferences(tag+"-"+name,mode);}};
    java.lang.reflect.Constructor<LibraryStore> constructor=LibraryStore.class.getDeclaredConstructor(Context.class);constructor.setAccessible(true);return constructor.newInstance(context);
  }
  private static byte[] bundle(LibraryStore store,String id)throws Exception{ByteArrayOutputStream out=new ByteArrayOutputStream();new StoryExchange(store).export(id,out);return out.toByteArray();}
  private static JSONObject receive(LibraryStore store,byte[] bytes)throws Exception{return new StoryExchange(store).receive(new ByteArrayInputStream(bytes));}
  private static Map<String,byte[]> unzip(byte[] bytes)throws Exception{Map<String,byte[]> files=new LinkedHashMap<>();try(ZipInputStream zip=new ZipInputStream(new ByteArrayInputStream(bytes))){ZipEntry entry;byte[] b=new byte[16384];while((entry=zip.getNextEntry())!=null){ByteArrayOutputStream out=new ByteArrayOutputStream();int n;while((n=zip.read(b))!=-1)out.write(b,0,n);files.put(entry.getName(),out.toByteArray());}}return files;}
  private static byte[] zip(Map<String,byte[]> files)throws Exception{ByteArrayOutputStream out=new ByteArrayOutputStream();try(ZipOutputStream zip=new ZipOutputStream(out)){for(Map.Entry<String,byte[]> e:files.entrySet()){zip.putNextEntry(new ZipEntry(e.getKey()));zip.write(e.getValue());zip.closeEntry();}}return out.toByteArray();}
  private static void rejects(LibraryStore store,byte[] bytes)throws Exception{String before=store.snapshot().toString();boolean rejected=false;try{receive(store,bytes);}catch(Exception expected){rejected=true;}need(rejected,"Invalid story accepted");need(store.snapshot().toString().equals(before),"Rejected exchange changed the library");}
  private static String addChapter(LibraryStore store,String book,String title,boolean publish)throws Exception {
    JSONObject source=store.getChapter(book,store.getBook(book).getJSONArray("chapters").getJSONObject(0).getString("id"));JSONObject draft=LibraryStore.copy(source);draft.remove("writingStyle");draft.put("title",title).put("summary",title+": a new decision was made");draft.getJSONObject("bibleAfter").getJSONArray("events").put(title);
    String chapter=store.addChapter(book,draft);if(publish){store.editChapter(book,chapter,c->c.put("voice",source.optString("voice","lilt")));JSONArray scenes=source.getJSONArray("scenes");for(int i=0;i<scenes.length();i++){final int n=i;JSONObject saved=scenes.getJSONObject(i);store.assignImage(book,chapter,i,saved.getString("image"),"Exchange test reuses already verified local art");store.editChapter(book,chapter,c->c.getJSONArray("scenes").getJSONObject(n).put("audio",saved.getString("audio")).put("durationMs",saved.getLong("durationMs")).put("narrator",saved.optString("narrator","lilt")));}store.publish(book,chapter);}return chapter;
  }
  public static void run(Context ctx,Runner runner)throws Exception {
    final LibraryStore[] owner={null},friend={null};final String[] shared={null},friendBook={null},original={null};final byte[][] first={null},returned={null};
    runner.check("James default, researched author choice and immutable chapter style snapshots",()->{
      LibraryStore test=isolated(ctx,"styles");String id=test.createBook("Mystery","A watchmaker follows a missing hour.");JSONObject book=test.getBook(id);need(WritingStyles.selected(book).getString("id").equals(WritingStyles.DEFAULT),"James is not the default");need(!book.getJSONObject("bible").getString("voice").contains("Lyrical, intimate third person"),"Old default voice overrides selected craft");
      for(int i=0;i<WritingStyles.catalog().length();i++){JSONObject profile=WritingStyles.catalog().getJSONObject(i);WritingStyles.validate(profile);need(profile.getJSONObject("craft").length()==7,"Incomplete craft research");}
      JSONObject legacy=LibraryStore.copy(book);legacy.remove("writingStyle");need(WritingStyles.selected(legacy).getString("id").equals(WritingStyles.DEFAULT),"Legacy library lost the default");
      test.setWritingStyle(id,"jane-austen","Keep the consequences practical.");String chapter=test.addChapter(id,MainActivity.plainChapter("The missing hour","The bell had stopped before dawn. Mara found its little brass hand under the kitchen table, where nobody could explain its presence. She wrapped it carefully and went to see the only clockmaker who had refused to hear the bell.",test.getBook(id).getJSONObject("bible")));String prior=test.getChapter(id,chapter).toString();
      test.setWritingStyle(id,"franz-kafka","");need(test.getChapter(id,chapter).toString().equals(prior),"Style selection rewrote saved text or metadata");String prompt=Providers.prompt(test.getBook(id),"Let the next exchange reveal a contradiction.");need(prompt.contains("Franz Kafka")&&prompt.contains("Dialogue:")&&prompt.contains("Plot and pacing:")&&prompt.contains("Themes:")&&prompt.contains("Do not rewrite earlier chapters"),"Selected craft is absent from the real author prompt");
      need(test.getChapter(id,chapter).getJSONObject("writingStyle").getString("id").equals("jane-austen"),"Chapter lost its original profile");
    });
    runner.check("Shared copy preserves the solo book and exports exactly one book's assets",()->{
      owner[0]=isolated(ctx,"owner");owner[0].seed();StoryExchange.setName(owner[0].context,"James Bardwell");owner[0].createBook("Horror","UNSHARED_PRIVATE_IDEA_971");owner[0].edit(d->d.getJSONArray("bookmarks").put(new JSONObject().put("label","PRIVATE_BOOKMARK_971")));
      original[0]=owner[0].getBook("welcome-lanterns").toString();shared[0]=new StoryExchange(owner[0]).sharedCopy("welcome-lanterns");need(!shared[0].equals("welcome-lanterns"),"Shared original in place");need(owner[0].getBook("welcome-lanterns").toString().equals(original[0]),"Shared copy changed solo original");
      first[0]=bundle(owner[0],shared[0]);Map<String,byte[]> files=unzip(first[0]);JSONObject record=new JSONObject(new String(files.get("story.json"),"UTF-8"));String manifest=record.toString();need(!manifest.contains("UNSHARED_PRIVATE_IDEA_971")&&!manifest.contains("PRIVATE_BOOKMARK_971")&&!manifest.contains("modelSecret")&&!record.getJSONObject("book").has("position"),"Other library data leaked");need(files.size()==StoryExchange.assets(record.getJSONObject("book")).size()+1,"Unrelated assets exported");
    });
    runner.check("A second library imports a fully offline illustrated and narrated edition",()->{
      friend[0]=isolated(ctx,"friend");StoryExchange.setName(friend[0].context,"A fellow storyteller");JSONObject result=receive(friend[0],first[0]);need(result.getString("mode").equals("received"),"First import not received");friendBook[0]=result.getString("book");JSONObject book=friend[0].getBook(friendBook[0]);need(book.getJSONObject("collaboration").getString("projectId").equals(owner[0].getBook(shared[0]).getJSONObject("collaboration").getString("projectId")),"Shared ancestry lost");friend[0].verifyMedia(book.getJSONArray("chapters").getJSONObject(0));need(book.getJSONArray("chapters").getJSONObject(0).getJSONObject("contributor").getString("name").equals("James Bardwell"),"Original credit lost");
    });
    runner.check("Returned chapters append with contributor and style; solo original stays intact",()->{
      friend[0].setWritingStyle(friendBook[0],"fyodor-dostoevsky","");String chapter=addChapter(friend[0],friendBook[0],"The friend's next chapter",true);returned[0]=bundle(friend[0],friendBook[0]);JSONObject result=receive(owner[0],returned[0]);need(result.getString("mode").equals("appended")&&result.getInt("added")==1&&result.getString("book").equals(shared[0]),"Return did not append to shared edition");JSONObject saved=owner[0].getChapter(shared[0],chapter);need(saved.getJSONObject("contributor").getString("name").equals("A fellow storyteller"),"Chapter credit not preserved");need(saved.getJSONObject("writingStyle").getString("id").equals("fyodor-dostoevsky"),"Chapter craft snapshot not preserved");need(owner[0].getBook("welcome-lanterns").toString().equals(original[0]),"Friend changed solo edition");owner[0].verifyMedia(saved);
    });
    runner.check("Repeated or older exchanges are idempotent and never regress chapters",()->{
      int count=owner[0].snapshot().getJSONArray("books").length();need(receive(owner[0],returned[0]).getString("mode").equals("unchanged"),"Duplicate chapter added");need(receive(owner[0],first[0]).getString("mode").equals("unchanged"),"Old edition regressed story");need(owner[0].snapshot().getJSONArray("books").length()==count&&owner[0].getBook(shared[0]).getJSONArray("chapters").length()==2,"Duplicate or old exchange changed history");
    });
    runner.check("Concurrent contributions and changed history become distinct shared branches",()->{
      LibraryStore other=isolated(ctx,"other");StoryExchange.setName(other.context,"Another storyteller");String book=receive(other,first[0]).getString("book");addChapter(other,book,"A different second chapter",true);JSONObject conflict=receive(owner[0],bundle(other,book));need(conflict.getString("mode").equals("branched")&&!conflict.getString("book").equals(shared[0]),"Concurrent chapter overwrote local history");need(owner[0].getBook(shared[0]).getJSONArray("chapters").getJSONObject(1).getString("title").equals("The friend's next chapter"),"Original shared path changed");
      other.editChapter(book,other.getBook(book).getJSONArray("chapters").getJSONObject(0).getString("id"),c->c.put("title","Changed old chapter"));need(receive(owner[0],bundle(other,book)).getString("mode").equals("branched"),"Changed published history overwrote prior edition");
    });
    runner.check("Sharing saved drafts keeps unfinished local work when another chapter returns",()->{
      String local=addChapter(owner[0],shared[0],"My unfinished third chapter",false);String before=owner[0].getChapter(shared[0],local).toString();addChapter(friend[0],friendBook[0],"A completed third chapter",true);JSONObject result=receive(owner[0],bundle(friend[0],friendBook[0]));need(result.getString("mode").equals("branched"),"Local draft was overwritten");need(owner[0].getChapter(shared[0],local).toString().equals(before),"Saved draft changed");LibraryStore draftPeer=isolated(ctx,"draft");String imported=receive(draftPeer,bundle(owner[0],shared[0])).getString("book");need(draftPeer.getBook(imported).getJSONArray("chapters").getJSONObject(2).getString("status").equals("draft"),"Saved draft did not travel");
    });
    runner.check("Damaged ZIP, missing assets, forged hashes and path traversal preserve library",()->{
      rejects(owner[0],"not a story file".getBytes("UTF-8"));Map<String,byte[]> files=unzip(first[0]);String media=null;for(String path:files.keySet())if(path.startsWith("media/")){media=path;break;}byte[] valid=files.remove(media);rejects(owner[0],zip(files));files.put(media,"damaged asset".getBytes("UTF-8"));rejects(owner[0],zip(files));files.put(media,valid);files.put("../escape",new byte[]{1});rejects(owner[0],zip(files));
      files=unzip(first[0]);JSONObject envelope=new JSONObject(new String(files.get("story.json"),"UTF-8"));byte[] fake="correctly hashed but not an image".getBytes("UTF-8");String image="media/"+LibraryStore.sha(fake)+".webp";envelope.getJSONObject("book").put("cover",image);files.put(image,fake);files.put("story.json",envelope.toString().getBytes("UTF-8"));rejects(owner[0],zip(files));
    });
    runner.check("Android share sheet grants a read-only content URI for the story file",()->{
      File source=new StoryExchange(owner[0]).outbox(shared[0]);File directory=new File(ctx.getCacheDir(),"story-outbox");directory.mkdirs();File file=new File(directory,source.getName());Files.copy(source.toPath(),file.toPath(),StandardCopyOption.REPLACE_EXISTING);Intent intent=MainActivity.shareIntent(ctx,file);Uri uri=intent.getParcelableExtra(Intent.EXTRA_STREAM);
      need(Intent.ACTION_SEND.equals(intent.getAction())&&StoryExchange.MIME.equals(intent.getType())&&"content".equals(uri.getScheme())&&(intent.getFlags()&Intent.FLAG_GRANT_READ_URI_PERMISSION)!=0&&intent.getClipData()!=null,"Missing Android content grant");need(StoryExchange.MIME.equals(ctx.getContentResolver().getType(uri)),"Provider MIME mismatch");try(InputStream in=ctx.getContentResolver().openInputStream(uri)){need(in.read()=='P'&&in.read()=='K',"Provider did not return the ZIP");}
      boolean blocked=false;try(ParcelFileDescriptor ignored=ctx.getContentResolver().openFileDescriptor(uri,"rw")){}catch(Exception e){blocked=true;}need(blocked,"Sharing provider permits writes");blocked=false;try(InputStream ignored=ctx.getContentResolver().openInputStream(Uri.parse("content://"+ctx.getPackageName()+".share/stories/../library.json"))){}catch(Exception e){blocked=true;}need(blocked,"Provider permitted unrelated file access");
    });
  }
}
