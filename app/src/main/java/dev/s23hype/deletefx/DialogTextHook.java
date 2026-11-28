package dev.s23hype.deletefx;
import android.view.View;
import android.widget.TextView;
import de.robv.android.xposed.*;

final class DialogTextHook {
 static void install(ClassLoader cl)throws Exception{
  Class<?> dialog=Class.forName("com.honeyspace.ui.common.quickoption.DisableOrUninstallConfirmDialog",false,cl);
  Class<?> ids=Class.forName("com.honeyspace.ui.common.R$id",false,cl);
  int bodyId=XposedHelpers.getStaticIntField(ids,"disable_confirm_dialog_body_text");
  XposedHelpers.findAndHookMethod(dialog,"setBodyText",View.class,new XC_MethodHook(){
   @Override protected void afterHookedMethod(MethodHookParam p){
    if(p.hasThrowable())return;
    try{
     if(!XposedHelpers.getBooleanField(p.thisObject,"isUninstall"))return;
     View root=(View)p.args[0];
     android.os.Bundle result=root.getContext().getContentResolver().call(android.net.Uri.parse("content://dev.s23hype.deletefx.title"),"read_title",null,null);
     String message=DialogMessage.clean(result==null?"":result.getString("dialog_title",""));if(message.isEmpty())return;View body=root.findViewById(bodyId);if(!(body instanceof TextView))return;
     TextView label=(TextView)body;CharSequence original=label.getText();if(original==null||original.length()==0)return;
     // The body text holds the uninstall question; setUpTitleView holds the app name.
     label.setText(message);
     XposedBridge.log("AppDeleteFX: live uninstall question applied");
    }catch(Throwable t){XposedBridge.log("AppDeleteFX: dialog text fallback: "+t);}
   }
  });
 }
}
