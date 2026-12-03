package com.evertale.library;

import java.io.*;
import java.nio.file.Files;
import java.util.*;
import java.util.zip.*;
import org.json.*;

/** Portable ZIP of verified local media; credentials and voice engine data are excluded. */
public final class LibraryBackup {
  private static Set<String> assets(JSONObject db)throws Exception{Set<String> all=new LinkedHashSet<>();JSONArray books=db.getJSONArray("books");for(int i=0;i<books.length();i++){JSONObject b=books.getJSONObject(i);if(!b.optString("cover").isEmpty())all.add(b.getString("cover"));JSONArray chapters=b.getJSONArray("chapters");for(int j=0;j<chapters.length();j++){JSONArray scenes=chapters.getJSONObject(j).getJSONArray("scenes");for(int k=0;k<scenes.length();k++)for(String field:new String[]{"image","audio"}){String p=scenes.getJSONObject(k).optString(field);if(!p.isEmpty())all.add(p);}}}return all;}
  public static void export(LibraryStore store,OutputStream destination)throws Exception{
    JSONObject db=store.snapshot();try(ZipOutputStream zip=new ZipOutputStream(new BufferedOutputStream(destination))){zip.putNextEntry(new ZipEntry("library.json"));zip.write(db.toString().getBytes("UTF-8"));zip.closeEntry();for(String name:assets(db)){File file=store.file(name);if(!file.isFile())throw new IOException("An asset is missing. Prepare the chapter before making a complete backup.");store.verifyHash(name);zip.putNextEntry(new ZipEntry(name));Files.copy(file.toPath(),zip);zip.closeEntry();}}
  }
  public static int restore(LibraryStore store,InputStream source)throws Exception{
    File stage=Files.createTempDirectory(store.context.getCacheDir().toPath(),"restore-").toFile();Set<String> names=new HashSet<>();JSONObject imported=null;long total=0;
    try{try(ZipInputStream zip=new ZipInputStream(new BufferedInputStream(source))){ZipEntry entry;byte[] buffer=new byte[16384];int count=0;while((entry=zip.getNextEntry())!=null){String name=entry.getName();if(++count>5000||!names.add(name)||!(name.equals("library.json")||name.matches("media/[a-f0-9]{64}\\.(webp|wav|mp3|m4a)")))throw new IOException("Invalid backup entry");File file=new File(stage,name);file.getParentFile().mkdirs();long size=0;try(FileOutputStream out=new FileOutputStream(file)){int n;while((n=zip.read(buffer))!=-1){size+=n;total+=n;if(size>128L*1024*1024||total>1024L*1024*1024||(name.equals("library.json")&&size>8*1024*1024))throw new IOException("Backup exceeds the storage limit");out.write(buffer,0,n);}}zip.closeEntry();}}
      File manifest=new File(stage,"library.json");if(!manifest.isFile())throw new IOException("This is not an EverTale library backup");try(InputStream in=new FileInputStream(manifest)){imported=new JSONObject(LibraryStore.read(in,8*1024*1024));}LibraryStore.validateLibrary(imported);
      Set<String> referenced=assets(imported);for(String name:referenced){store.file(name);File file=new File(stage,name);if(!file.isFile()||!LibraryStore.sha(Files.readAllBytes(file.toPath())).equals(file.getName().split("\\.")[0]))throw new IOException("Backup contains a missing or damaged asset");}
      // Validated bytes are immutable by content hash; installing them cannot replace other content.
      for(String name:referenced){File from=new File(stage,name),to=store.file(name);if(!to.isFile())Files.copy(from.toPath(),to.toPath());}
      JSONArray incoming=imported.getJSONArray("books");for(int i=0;i<incoming.length();i++){JSONObject b=incoming.getJSONObject(i);JSONArray c=b.getJSONArray("chapters");for(int j=0;j<c.length();j++){LibraryStore.validateDraft(c.getJSONObject(j));if(c.getJSONObject(j).optString("status").equals("published"))store.verifyMedia(c.getJSONObject(j));}}
      final JSONObject recovered=imported;final int[] added={0};final Map<String,String> idMap=new HashMap<>();store.edit(d->{JSONArray books=d.getJSONArray("books");for(int i=0;i<incoming.length();i++){JSONObject b=LibraryStore.copy(incoming.getJSONObject(i));JSONObject existing=null;try{existing=LibraryStore.book(d,b.getString("id"));}catch(Exception ignored){}String oldId=b.getString("id");if(existing!=null){if(existing.toString().equals(b.toString())){idMap.put(oldId,oldId);continue;}b.put("id",LibraryStore.id()).put("title",b.optString("title")+" · restored");}idMap.put(oldId,b.getString("id"));books.put(b);added[0]++;}
        JSONArray genres=d.getJSONArray("genres"),old=recovered.getJSONArray("genres");Set<String> set=new HashSet<>();for(int i=0;i<genres.length();i++)set.add(genres.getString(i));for(int i=0;i<old.length();i++)if(set.add(old.getString(i)))genres.put(old.getString(i));
        JSONArray marks=d.getJSONArray("bookmarks"),restore=recovered.optJSONArray("bookmarks");if(restore!=null)for(int i=0;i<restore.length();i++){JSONObject mark=LibraryStore.copy(restore.getJSONObject(i));String oldBook=mark.optString("book"),newBook=idMap.get(oldBook);if(newBook!=null&&!newBook.equals(oldBook))mark.put("book",newBook).put("id",LibraryStore.id());boolean found=false;for(int j=0;j<marks.length();j++)found|=marks.getJSONObject(j).optString("id").equals(mark.optString("id"));if(!found)marks.put(mark);}
        if(d.getJSONObject("position").optString("book").isEmpty()&&recovered.optJSONObject("position")!=null)d.put("position",recovered.getJSONObject("position"));
      });return added[0];
    }finally{delete(stage);}
  }
  private static void delete(File file){File[] list=file.listFiles();if(list!=null)for(File f:list)delete(f);file.delete();}
}
