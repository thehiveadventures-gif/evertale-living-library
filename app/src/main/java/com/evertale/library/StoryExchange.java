package com.evertale.library;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.BitmapFactory;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import org.json.*;

/** Single-book exchanges. Compatible histories append; concurrent histories remain separate. */
public final class StoryExchange {
  public static final String MIME="application/vnd.evertale.story+zip";
  private final LibraryStore store;
  public StoryExchange(LibraryStore library){store=library;}

  public static synchronized JSONObject identity(Context context)throws Exception {
    SharedPreferences p=context.getSharedPreferences("storyteller",0);String id=p.getString("id","");
    if(id.isEmpty()){id=LibraryStore.id();if(!p.edit().putString("id",id).commit())throw new IOException("Could not save storyteller identity");}
    return new JSONObject().put("id",id).put("name",p.getString("name",""));
  }
  public static void setName(Context context,String name)throws Exception {
    name=name.trim();if(name.isEmpty()||name.length()>80||name.indexOf('\n')>=0)throw new IOException("Choose a storyteller name of 1 to 80 characters");
    identity(context);if(!context.getSharedPreferences("storyteller",0).edit().putString("name",name).commit())throw new IOException("Could not save your storyteller name");
  }
  private JSONObject contributor()throws Exception {
    JSONObject who=identity(store.context);if(who.getString("name").isEmpty())throw new IOException("Choose your storyteller name before sharing");return who;
  }
  public String sharedCopy(String bookId)throws Exception {
    JSONObject original=store.getBook(bookId);if(original.optJSONObject("collaboration")!=null)return bookId;
    JSONObject who=contributor();String id=LibraryStore.id();
    store.edit(d->{JSONObject source=LibraryStore.book(d,bookId),shared=LibraryStore.copy(source);
      shared.put("id",id).put("collaboration",new JSONObject().put("projectId",LibraryStore.id()).put("originBookId",bookId).put("label","Our shared story").put("contributors",new JSONArray().put(who)).put("createdAt",System.currentTimeMillis()));
      for(String field:new String[]{"job","error","pendingDirection","authorTask","authorRecovery","revisionRequest"})shared.remove(field);
      JSONArray chapters=shared.getJSONArray("chapters");for(int i=0;i<chapters.length();i++){JSONObject c=chapters.getJSONObject(i);if(c.optJSONObject("contributor")==null)c.put("contributor",new JSONObject(who.toString()).put("role","Original edition shared by"));JSONArray scenes=c.getJSONArray("scenes");for(int j=0;j<scenes.length();j++)scenes.getJSONObject(j).remove("artTask");}
      d.getJSONArray("books").put(shared);
    });return id;
  }
  public void makeNewShared(String bookId)throws Exception {
    JSONObject who=contributor();store.edit(d->{JSONObject b=LibraryStore.book(d,bookId);b.put("collaboration",new JSONObject().put("projectId",LibraryStore.id()).put("label","Our shared story").put("contributors",new JSONArray().put(who)).put("createdAt",System.currentTimeMillis()));});
  }
  public static Set<String> assets(JSONObject b)throws Exception {
    Set<String> all=new LinkedHashSet<>();String cover=b.optString("cover");if(!cover.isEmpty())all.add(cover);
    JSONArray chapters=b.getJSONArray("chapters");for(int i=0;i<chapters.length();i++){JSONArray scenes=chapters.getJSONObject(i).getJSONArray("scenes");for(int j=0;j<scenes.length();j++)for(String field:new String[]{"image","audio"}){String path=scenes.getJSONObject(j).optString(field);if(!path.isEmpty())all.add(path);}}
    return all;
  }
  private static void cleanBook(JSONObject book)throws Exception {
    for(String field:new String[]{"job","error","pendingDirection","authorTask","authorRecovery","revisionRequest","bookmarks","position","config","profile","apiKey","token"})book.remove(field);
    JSONArray chapters=book.getJSONArray("chapters");for(int i=0;i<chapters.length();i++){JSONObject c=chapters.getJSONObject(i);c.remove("error");JSONArray scenes=c.getJSONArray("scenes");for(int j=0;j<scenes.length();j++)scenes.getJSONObject(j).remove("artTask");if(!c.optString("status").equals("published"))c.put("status","draft").put("phase","Shared draft · ready to continue");}
  }
  public void export(String bookId,OutputStream destination)throws Exception {
    JSONObject b=store.getBook(bookId);if(b.optJSONObject("collaboration")==null)throw new IOException("Make a shared copy first");
    cleanBook(b);JSONObject who=contributor();addContributor(b.getJSONObject("collaboration"),who);
    JSONArray chapters=b.getJSONArray("chapters");for(int i=0;i<chapters.length();i++)if(chapters.getJSONObject(i).optString("status").equals("published"))store.verifyMedia(chapters.getJSONObject(i));
    JSONObject envelope=new JSONObject().put("format","evertale-collaboration").put("version",1).put("exchangeId",LibraryStore.id()).put("sharedAt",System.currentTimeMillis()).put("sentBy",who).put("book",b);
    try(ZipOutputStream zip=new ZipOutputStream(new BufferedOutputStream(destination))){zip.putNextEntry(new ZipEntry("story.json"));zip.write(envelope.toString().getBytes(StandardCharsets.UTF_8));zip.closeEntry();for(String path:assets(b)){store.verifyHash(path);zip.putNextEntry(new ZipEntry(path));Files.copy(store.file(path).toPath(),zip);zip.closeEntry();}}
  }
  public File outbox(String bookId)throws Exception {
    File folder=new File(store.context.getCacheDir(),"story-outbox");if(!folder.isDirectory()&&!folder.mkdirs())throw new IOException("Could not prepare the story file");
    File file=new File(folder,LibraryStore.id()+".evertale");try(OutputStream out=new FileOutputStream(file)){export(bookId,out);}catch(Exception e){file.delete();throw e;}return file;
  }
  public JSONObject receive(InputStream source)throws Exception {
    File stage=Files.createTempDirectory(store.context.getCacheDir().toPath(),"shared-story-").toFile();Set<String> names=new HashSet<>();long total=0;
    try{
      try(ZipInputStream zip=new ZipInputStream(new BufferedInputStream(source))){ZipEntry item;byte[] buffer=new byte[16384];int entries=0;
        while((item=zip.getNextEntry())!=null){String name=item.getName();if(++entries>5000||!names.add(name)||!(name.equals("story.json")||name.matches("media/[a-f0-9]{64}\\.(webp|wav|m4a|mp3)")))throw new IOException("This is not a valid EverTale story file");
          File file=new File(stage,name);file.getParentFile().mkdirs();long size=0;try(OutputStream out=new FileOutputStream(file)){int n;while((n=zip.read(buffer))!=-1){size+=n;total+=n;if(size>128L*1024*1024||total>1024L*1024*1024||(name.equals("story.json")&&size>8*1024*1024))throw new IOException("The shared story is too large");out.write(buffer,0,n);}}zip.closeEntry();
        }
      }
      JSONObject envelope;try(InputStream in=new FileInputStream(new File(stage,"story.json"))){envelope=new JSONObject(LibraryStore.read(in,8*1024*1024));}
      if(!envelope.optString("format").equals("evertale-collaboration")||envelope.optInt("version")!=1)throw new IOException("Choose an EverTale shared story, rather than a full library backup");
      JSONObject incoming=LibraryStore.copy(envelope.getJSONObject("book"));validate(incoming);cleanBook(incoming);
      Set<String> referenced=assets(incoming);for(String path:referenced){store.file(path);File file=new File(stage,path);if(!file.isFile()||!LibraryStore.sha(Files.readAllBytes(file.toPath())).equals(file.getName().split("\\.")[0]))throw new IOException("The shared story has a missing or damaged asset");}
      for(String path:referenced)if(path.endsWith(".webp")){BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;BitmapFactory.decodeFile(new File(stage,path).getPath(),bounds);if(bounds.outWidth<320||bounds.outHeight<320||bounds.outWidth>8192||bounds.outHeight>8192)throw new IOException("A shared illustration cannot be read");}
      // Install only verified, content-addressed assets. A manifest failure preserves every book.
      for(String path:referenced){File to=store.file(path);boolean valid=false;try{if(to.isFile()){store.verifyHash(path);valid=true;}}catch(Exception ignored){}
        if(!valid){File temporary=File.createTempFile("received-",".part",store.media);try{Files.copy(new File(stage,path).toPath(),temporary.toPath(),StandardCopyOption.REPLACE_EXISTING);Files.move(temporary.toPath(),to.toPath(),StandardCopyOption.REPLACE_EXISTING);}finally{temporary.delete();}}
      }
      JSONArray chapters=incoming.getJSONArray("chapters");for(int i=0;i<chapters.length();i++)if(chapters.getJSONObject(i).optString("status").equals("published"))store.verifyMedia(chapters.getJSONObject(i));
      return merge(incoming,envelope.optJSONObject("sentBy"));
    }catch(FileNotFoundException e){throw new IOException("This file does not contain an EverTale shared story");}
    finally{delete(stage);}
  }
  private JSONObject merge(JSONObject incoming,JSONObject sender)throws Exception {
    JSONObject result=new JSONObject();final String project=incoming.getJSONObject("collaboration").getString("projectId");
    store.edit(d->{JSONArray books=d.getJSONArray("books"),next=incoming.getJSONArray("chapters");JSONObject target=null;int best=-1;boolean related=false;
      for(int i=0;i<books.length();i++){JSONObject local=books.getJSONObject(i),co=local.optJSONObject("collaboration");if(co==null||!co.optString("projectId").equals(project))continue;related=true;JSONArray prior=local.getJSONArray("chapters");int common=0;while(common<Math.min(prior.length(),next.length())&&fingerprint(prior.getJSONObject(common)).equals(fingerprint(next.getJSONObject(common))))common++;
        if(common==next.length()){result.put("book",local.getString("id")).put("mode","unchanged").put("added",0).put("message","This edition is already in your shared stories");return;}
        boolean published=true;for(int j=0;j<prior.length();j++)published&=prior.getJSONObject(j).optString("status").equals("published");
        if(common==prior.length()&&published&&common>best){target=local;best=common;}
      }
      if(target!=null){JSONArray prior=target.getJSONArray("chapters");int added=next.length()-prior.length();if(prior.length()==0)target.put("title",incoming.getString("title")).put("synopsis",incoming.optString("synopsis"));for(int i=prior.length();i<next.length();i++){JSONObject c=LibraryStore.copy(next.getJSONObject(i));prior.put(c);if(c.optString("status").equals("published"))target.put("bible",publishedBible(c));}
        combineContributors(target.getJSONObject("collaboration"),incoming.getJSONObject("collaboration"));if(sender!=null)addContributor(target.getJSONObject("collaboration"),sender);
        if(target.optString("cover").isEmpty())target.put("cover",incoming.optString("cover"));target.getJSONObject("collaboration").put("receivedAt",System.currentTimeMillis());
        result.put("book",target.getString("id")).put("mode","appended").put("added",added).put("message",added+" new "+(added==1?"chapter":"chapters")+" received. Your earlier chapters are preserved");
      }else{JSONObject fresh=LibraryStore.copy(incoming);String id=LibraryStore.id();fresh.put("id",id);JSONObject co=fresh.getJSONObject("collaboration");co.put("receivedAt",System.currentTimeMillis());if(related)co.put("label","Another path · "+(sender==null?"a fellow storyteller":sender.optString("name","a fellow storyteller")));if(sender!=null)addContributor(co,sender);books.put(fresh);
        JSONArray genres=d.getJSONArray("genres");boolean present=false;for(int i=0;i<genres.length();i++)present|=genres.getString(i).equals(fresh.getString("genre"));if(!present)genres.put(fresh.getString("genre"));
        result.put("book",id).put("mode",related?"branched":"received").put("added",next.length()).put("message",related?"The stories took different paths. Both versions are safely kept":"A new story has arrived on your Shared Stories shelf");}
    });return result;
  }
  private static JSONObject publishedBible(JSONObject c)throws Exception {
    JSONObject bible=LibraryStore.copy(c.getJSONObject("bibleAfter"));JSONArray summaries=bible.optJSONArray("summaries");if(summaries==null)summaries=new JSONArray();String summary=c.optString("summary");boolean exists=false;for(int i=0;i<summaries.length();i++)exists|=String.valueOf(summaries.get(i)).equals(summary);if(!exists)summaries.put(summary);bible.put("summaries",summaries);return bible;
  }
  private static void combineContributors(JSONObject into,JSONObject from)throws Exception {JSONArray list=from.optJSONArray("contributors");if(list!=null)for(int i=0;i<list.length();i++)addContributor(into,list.getJSONObject(i));}
  static void addContributor(JSONObject co,JSONObject who)throws Exception {
    validateContributor(who);JSONArray people=co.optJSONArray("contributors");if(people==null){people=new JSONArray();co.put("contributors",people);}for(int i=0;i<people.length();i++)if(people.getJSONObject(i).optString("id").equals(who.optString("id")))return;if(people.length()>=100)throw new IOException("This shared story has too many contributor records");people.put(LibraryStore.copy(who));
  }
  private static void validateContributor(JSONObject who)throws Exception {if(who==null||!who.optString("id").matches("[A-Za-z0-9_-]{1,96}")||who.optString("name").trim().isEmpty()||who.optString("name").length()>80)throw new IOException("A contributor credit is unreadable");}
  public static void validate(JSONObject b)throws Exception {
    JSONObject co=b.optJSONObject("collaboration");if(co==null||!co.optString("projectId").matches("[a-fA-F0-9-]{36}")||b.optString("title").length()>250||b.optString("title").trim().isEmpty()||b.optString("genre").isEmpty()||b.optString("genre").length()>60||b.optJSONObject("bible")==null)throw new IOException("The shared story record is unreadable");
    if(b.optJSONObject("writingStyle")!=null)WritingStyles.validate(b.getJSONObject("writingStyle"));if(b.optString("styleNotes").length()>2000||(!b.optString("cover").isEmpty()&&!b.optString("cover").matches("media/[a-f0-9]{64}\\.webp")))throw new IOException("The shared book metadata is unreadable");JSONArray people=co.optJSONArray("contributors");if(people!=null){if(people.length()>100)throw new IOException("Too many contributor records");for(int i=0;i<people.length();i++)validateContributor(people.getJSONObject(i));}
    JSONArray chapters=b.optJSONArray("chapters");if(chapters==null||chapters.length()>500)throw new IOException("The shared story has too many chapters");Set<String> ids=new HashSet<>();boolean draftSeen=false;
    for(int i=0;i<chapters.length();i++){JSONObject c=chapters.getJSONObject(i);LibraryStore.validateDraft(c);String id=c.optString("id");if(!id.matches("[A-Za-z0-9_-]{1,96}")||!ids.add(id))throw new IOException("Invalid or repeated chapter identity");if(c.optJSONObject("contributor")!=null)validateContributor(c.getJSONObject("contributor"));if(c.optJSONObject("writingStyle")!=null)WritingStyles.validate(c.getJSONObject("writingStyle"));if(c.optString("status").equals("published")){if(draftSeen)throw new IOException("Shared chapter order is inconsistent");}else draftSeen=true;
      JSONArray scenes=c.getJSONArray("scenes");Set<String> sceneIds=new HashSet<>();for(int j=0;j<scenes.length();j++){JSONObject scene=scenes.getJSONObject(j);String sceneId=scene.optString("id"),image=scene.optString("image"),audio=scene.optString("audio");if(!sceneId.matches("[A-Za-z0-9_-]{1,96}")||!sceneIds.add(sceneId)||(!image.isEmpty()&&!image.matches("media/[a-f0-9]{64}\\.webp"))||(!audio.isEmpty()&&!audio.matches("media/[a-f0-9]{64}\\.(wav|m4a|mp3)")))throw new IOException("Invalid scene identity or media");}
      if(c.optString("status").equals("published")&&b.optString("cover").isEmpty())throw new IOException("A published story needs its cover");
    }
  }
  public static String fingerprint(JSONObject chapter)throws Exception {
    JSONObject copy=LibraryStore.copy(chapter);copy.remove("phase");copy.remove("error");return LibraryStore.sha(canonical(copy).getBytes(StandardCharsets.UTF_8));
  }
  private static String canonical(Object value)throws Exception {
    if(value instanceof JSONObject){JSONObject o=(JSONObject)value;List<String> keys=new ArrayList<>();Iterator<String> iterator=o.keys();while(iterator.hasNext())keys.add(iterator.next());Collections.sort(keys);StringBuilder b=new StringBuilder("{");for(String k:keys){if(b.length()>1)b.append(',');b.append(JSONObject.quote(k)).append(':').append(canonical(o.get(k)));}return b.append('}').toString();}
    if(value instanceof JSONArray){JSONArray a=(JSONArray)value;StringBuilder b=new StringBuilder("[");for(int i=0;i<a.length();i++){if(i>0)b.append(',');b.append(canonical(a.get(i)));}return b.append(']').toString();}
    return value instanceof String?JSONObject.quote((String)value):String.valueOf(value);
  }
  private static void delete(File file){File[] list=file.listFiles();if(list!=null)for(File child:list)delete(child);file.delete();}
}
