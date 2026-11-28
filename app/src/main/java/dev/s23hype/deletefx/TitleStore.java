package dev.s23hype.deletefx;
import android.content.Context;
final class TitleStore {
 static final String AUTHORITY="dev.s23hype.deletefx.title";
 static final String KEY="dialog_title";
 static String read(Context c){
  return DialogMessage.clean(c.getSharedPreferences("deletefx",Context.MODE_PRIVATE).getString(KEY,""));
 }
 static boolean write(Context c,String s){
  return c.getSharedPreferences("deletefx",Context.MODE_PRIVATE).edit().putString(KEY,DialogMessage.clean(s)).commit();
 }
 private TitleStore(){}
}
