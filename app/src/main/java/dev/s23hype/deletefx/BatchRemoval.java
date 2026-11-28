package dev.s23hype.deletefx;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.*;
import android.view.*;
import java.lang.ref.WeakReference;
import java.util.*;
import de.robv.android.xposed.*;

final class BatchRemoval {
 private final Class<?> iconClass;
 private final Handler main=new Handler(Looper.getMainLooper());
 private final ArrayList<Entry> entries=new ArrayList<>();
 private LauncherApps launcher;
 private boolean registered;
 private final Runnable pump=()->drain();
 private final Runnable expire=()->clear();
 private BatchRemoval(ClassLoader cl)throws Exception{
  iconClass=Class.forName("com.honeyspace.ui.common.iconview.IconContainer",false,cl);
 }
 static BatchRemoval install(ClassLoader cl)throws Exception{
  BatchRemoval b=new BatchRemoval(cl);
  Class<?> panel=Class.forName("com.honeyspace.ui.common.MultiSelectPanel",false,cl);
  XposedHelpers.findAndHookMethod(panel,"onUninstallButtonClick",new XC_MethodHook(){
   protected void beforeHookedMethod(MethodHookParam p){try{b.capture(p.thisObject);}catch(Throwable t){log("capture fallback: "+t);}}
  });
  log("multi-select hook installed");return b;
 }
 private static final class Entry {
  final int id;final String pkg;final UserHandle user;final WeakReference<View> root,icon;
  final RectF box;final Bitmap bitmap;boolean removed,played;
  Entry(int id,String pkg,UserHandle user,View root,View icon,RectF box,Bitmap bitmap){
   this.id=id;this.pkg=pkg;this.user=user;this.root=new WeakReference<>(root);this.icon=new WeakReference<>(icon);this.box=box;this.bitmap=bitmap;
  }
 }
 private void capture(Object panel){
  if(Looper.myLooper()!=Looper.getMainLooper())return;
  Object list=XposedHelpers.callMethod(panel,"getSelectedItems");
  if(!(list instanceof List)||((List<?>)list).size()<2)return;
  clear();
  Context context=null;
  for(Object item:new ArrayList<>((List<?>)list)){
   if(entries.size()>=40)break;
   try{
    Object key=XposedHelpers.callMethod(item,"getComponent");
    if(key==null)continue;
    String pkg=(String)XposedHelpers.callMethod(key,"getPackageName");
    UserHandle user=(UserHandle)XposedHelpers.callMethod(key,"getUser");
    if(pkg==null||!android.os.Process.myUserHandle().equals(user))continue;
    int id=(Integer)XposedHelpers.callMethod(item,"getId");
    Object v=XposedHelpers.callMethod(panel,"getItemView",item);
    if(!(v instanceof View))continue;
    View icon=find((View)v,id,0);
    if(icon==null)continue;
    View root=icon.getRootView();if(!root.isAttachedToWindow())continue;
    Object drawable=XposedHelpers.callMethod(icon,"getIcon"),rect=XposedHelpers.callMethod(icon,"getIconPosition");
    if(!(drawable instanceof Drawable)||!(rect instanceof Rect))continue;
    View anchor=icon;
    try{Object child=XposedHelpers.callMethod(XposedHelpers.callMethod(icon,"getIconView"),"getView");if(child instanceof View)anchor=(View)child;}catch(Throwable ignored){}
    RectF box=new RectF((Rect)rect);if(box.isEmpty())continue;
    int[] a=new int[2],r=new int[2];anchor.getLocationOnScreen(a);root.getLocationOnScreen(r);box.offset(a[0]-r[0],a[1]-r[1]);
    if(!RectF.intersects(box,new RectF(0,0,root.getWidth(),root.getHeight())))continue;
    entries.add(new Entry(id,pkg,user,root,icon,box,ParticleEffect.sample((Drawable)drawable)));context=root.getContext().getApplicationContext();
   }catch(Throwable ignored){}
  }
  if(entries.isEmpty()||context==null){clear();return;}
  launcher=context.getSystemService(LauncherApps.class);if(launcher==null){clear();return;}
  try{launcher.registerCallback(callback,main);registered=true;main.postDelayed(expire,90000);log("captured "+entries.size()+" selected icons");}catch(Throwable t){clear();log("callback unavailable: "+t);}
 }
 private View find(View v,int id,int depth){
  if(depth>8)return null;
  if(iconClass.isInstance(v)){
   try{if(((Integer)XposedHelpers.callMethod(v,"getItemId"))==id)return v;}catch(Throwable ignored){}
  }
  if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){View x=find(g.getChildAt(i),id,depth+1);if(x!=null)return x;}}
  if(depth==0){ViewParent p=v.getParent();while(p instanceof View){if(iconClass.isInstance(p)){try{if(((Integer)XposedHelpers.callMethod(p,"getItemId"))==id)return (View)p;}catch(Throwable ignored){}}p=p.getParent();}}
  return null;
 }
 private final LauncherApps.Callback callback=new LauncherApps.Callback(){
  public void onPackageRemoved(String pkg,UserHandle user){
   // Do not change uninstall, disable or confirmation operations; observe confirmed removal only.
   boolean changed=false;for(Entry e:entries)if(e.pkg.equals(pkg)&&e.user.equals(user)&&!e.removed){e.removed=true;changed=true;}
   if(changed){main.removeCallbacks(pump);main.postDelayed(pump,100);}
  }
  public void onPackageAdded(String p,UserHandle u){}
  public void onPackageChanged(String p,UserHandle u){}
  public void onPackagesAvailable(String[] p,UserHandle u,boolean r){}
  public void onPackagesUnavailable(String[] p,UserHandle u,boolean r){}
 };
 private void drain(){
  boolean waiting=false;
  for(Entry e:entries){
   if(!e.removed||e.played)continue;
   View root=e.root.get();if(root==null||!root.isAttachedToWindow())continue;
   if(!root.hasWindowFocus()||!root.isShown()){waiting=true;continue;}
   try{
    if(ParticleEffect.alreadyPlayed(root,e.box)||ParticleEffect.play(root,e.bitmap,e.box,true)){
     e.played=true;log("batch burst: "+e.pkg);
     // Only suppress the captured icon child if it is still bound to this item.
     View v=e.icon.get();
     if(v!=null&&v.isAttachedToWindow()&&id(v)==e.id){
      Object child=XposedHelpers.callMethod(XposedHelpers.callMethod(v,"getIconView"),"getView");
      if(child instanceof View){View c=(View)child;float alpha=c.getAlpha();c.setAlpha(0f);
       main.postDelayed(()->{if(c.getAlpha()==0f)c.setAlpha(alpha);},ParticleMath.DURATION_MS+400);}
     }
    }
   }catch(Throwable t){log("render fallback: "+t);}
  }
  if(waiting)main.postDelayed(pump,32);
 }
 private int id(View v){try{return (Integer)XposedHelpers.callMethod(v,"getItemId");}catch(Throwable t){return -1;}}
 boolean owns(View v){int id=id(v);if(id<0)return false;for(Entry e:entries)if(e.id==id&&e.played)return true;return false;}
 void nativePlayed(View v){int id=id(v);if(id<0)return;for(Entry e:entries)if(e.id==id)e.played=true;}
 private void clear(){main.removeCallbacks(pump);main.removeCallbacks(expire);if(registered&&launcher!=null)try{launcher.unregisterCallback(callback);}catch(Throwable ignored){}registered=false;launcher=null;for(Entry e:entries)if(!e.bitmap.isRecycled())e.bitmap.recycle();entries.clear();}
 private static void log(String m){XposedBridge.log("AppDeleteFX 0.9.4: "+m);}
}
