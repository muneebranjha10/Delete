package dev.s23hype.deletefx;

import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import de.robv.android.xposed.*;

final class DialogTextHook {
 private static final Uri TITLE_URI=Uri.parse("content://dev.s23hype.deletefx.title");
 private static int bodyId,questionId;
 private static final String LAUNCHER="com.sec.android.app.launcher";
 static void install(ClassLoader cl)throws Exception{
  Class<?> ids=Class.forName("com.honeyspace.ui.common.R$id",false,cl);
  Class<?> strings=Class.forName("com.honeyspace.ui.common.R$string",false,cl);
  bodyId=XposedHelpers.getStaticIntField(ids,"disable_confirm_dialog_body_text");
  questionId=XposedHelpers.getStaticIntField(strings,"disable_confirm_dialog_uninstall_message");
  if(bodyId==0||questionId==0)throw new IllegalStateException("Missing dialog resources");
  // The attachment fallback also covers an inlined private setBodyText call.
  // Only this exact resource and the original localized uninstall question qualify.
  try{
   XposedHelpers.findAndHookMethod(TextView.class,"onAttachedToWindow",new XC_MethodHook(){
    @Override protected void afterHookedMethod(MethodHookParam p){
     if(p.hasThrowable())return;
     TextView label=(TextView)p.thisObject;
     if(label.getId()!=bodyId)return;
     apply(label,"attach");
    }
   });
   XposedBridge.log("AppDeleteFX 0.9.10: dialog attachment hook installed");
  }catch(Throwable t){XposedBridge.log("AppDeleteFX attachment hook unavailable: "+t);}
  Class<?> dialog=Class.forName("com.honeyspace.ui.common.quickoption.DisableOrUninstallConfirmDialog",false,cl);
  XC_MethodHook setup=new XC_MethodHook(){
   @Override protected void afterHookedMethod(MethodHookParam p){
    if(p.hasThrowable())return;
    try{
     if(!XposedHelpers.getBooleanField(p.thisObject,"isUninstall"))return;
     View root=(View)p.args[0];
     View body=root.findViewById(bodyId);
     if(body instanceof TextView)apply((TextView)body,"setup");
    }catch(Throwable t){XposedBridge.log("AppDeleteFX dialog setup fallback: "+t);}
   }
  };
  for(String method:new String[]{"setBodyText","setUpViews"}){
   try{XposedHelpers.findAndHookMethod(dialog,method,View.class,setup);XposedBridge.log("AppDeleteFX 0.9.10: "+method+" hook installed");}
   catch(Throwable t){XposedBridge.log("AppDeleteFX "+method+" unavailable: "+t);}
  }
 }
 private static void apply(TextView label,String source){
  try{
   if(label.getId()!=bodyId)return;
   Context c=label.getContext();
   if(c==null)return;
   String stock=c.getString(questionId);
   CharSequence current=label.getText();
   if(current==null||!stock.contentEquals(current))return;
   Context app=c.getApplicationContext();
   if(app==null||!LAUNCHER.equals(app.getPackageName()))return;
   Bundle result=app.getContentResolver().call(TITLE_URI,"read_title",null,null);
   if(result==null){XposedBridge.log("AppDeleteFX 0.9.10: title provider returned no data ("+source+")");return;}
   String title=DialogMessage.clean(result.getString("dialog_title",""));
   if(title.isEmpty())return;
   label.setText(title);
   XposedBridge.log("AppDeleteFX 0.9.10: uninstall title applied ("+source+")");
  }catch(Throwable t){XposedBridge.log("AppDeleteFX 0.9.10: title read/apply failed ("+source+"): "+t);}
 }
}
