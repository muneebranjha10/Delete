package dev.s23hype.deletefx;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.Binder;
import android.os.Bundle;
import android.os.Process;

/** Exposes only the cosmetic title. No remote writes or uninstall operations. */
public final class TitleProvider extends ContentProvider {
 public boolean onCreate(){return true;}
 @Override public Bundle call(String method,String arg,Bundle extras){
  Context c=getContext();if(c==null)throw new IllegalStateException("No context");
  int uid=Binder.getCallingUid();
  if(uid!=Process.myUid()){
   // Binder UID remains authoritative even when a wrapped context omits calling package.
   try{
    int launcherUid=c.getPackageManager().getPackageUid("com.sec.android.app.launcher",0);
    if(uid!=launcherUid)throw new SecurityException("Launcher only");
    String caller=getCallingPackage();
    if(caller!=null&&!"com.sec.android.app.launcher".equals(caller))throw new SecurityException("Launcher only");
   }catch(android.content.pm.PackageManager.NameNotFoundException e){throw new SecurityException("Launcher unavailable",e);}
  }
  if(!"read_title".equals(method))throw new IllegalArgumentException("Unknown method");
  Bundle out=new Bundle();out.putString(TitleStore.KEY,TitleStore.read(c));return out;
 }
 public Cursor query(Uri u,String[] p,String s,String[] a,String o){throw new UnsupportedOperationException();}
 public String getType(Uri u){return null;}
 public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
 public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException();}
 public int update(Uri u,ContentValues v,String s,String[] a){throw new UnsupportedOperationException();}
}
