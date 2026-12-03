package com.evertale.library;

import android.content.*;
import android.database.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.*;

/** Read-only, explicitly granted story files for the Android share sheet. */
public final class StoryShareProvider extends ContentProvider {
  public boolean onCreate(){return true;}
  private File resolve(Uri uri)throws FileNotFoundException {
    if(!uri.getPath().matches("/stories/[a-f0-9-]{36}\\.evertale"))throw new FileNotFoundException("Story file unavailable");
    File file=new File(new File(getContext().getCacheDir(),"story-outbox"),uri.getLastPathSegment());if(!file.isFile())throw new FileNotFoundException("Story file no longer available");return file;
  }
  public String getType(Uri uri){return StoryExchange.MIME;}
  public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException {if(!mode.equals("r"))throw new FileNotFoundException("Shared stories are read only");return ParcelFileDescriptor.open(resolve(uri),ParcelFileDescriptor.MODE_READ_ONLY);}
  public Cursor query(Uri uri,String[] projection,String selection,String[] args,String sort){try{File f=resolve(uri);String[] columns=projection==null?new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE}:projection;MatrixCursor result=new MatrixCursor(columns);Object[] row=new Object[columns.length];for(int i=0;i<columns.length;i++)row[i]=columns[i].equals(OpenableColumns.DISPLAY_NAME)?"EverTale-Shared-Story.evertale":columns[i].equals(OpenableColumns.SIZE)?f.length():null;result.addRow(row);return result;}catch(Exception e){return null;}}
  public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException("Read only");}
  public int update(Uri u,ContentValues v,String s,String[] a){throw new UnsupportedOperationException("Read only");}
  public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException("Read only");}
}
