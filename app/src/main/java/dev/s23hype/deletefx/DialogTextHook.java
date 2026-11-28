package dev.s23hype.deletefx;
import android.view.View;
import android.widget.TextView;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;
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
     XSharedPreferences prefs=new XSharedPreferences("dev.s23hype.deletefx","deletefx");prefs.reload();
     String message=DialogMessage.clean(prefs.getString("dialog_message",""));if(message.isEmpty())return;
     View root=(View)p.args[0];View body=root.findViewById(bodyId);if(!(body instanceof TextView))return;
     TextView label=(TextView)body;CharSequence original=label.getText();if(original==null||original.length()==0)return;
     SpannableStringBuilder combined=new SpannableStringBuilder(original);combined.append("\n");int from=combined.length();combined.append(message);
     combined.setSpan(new RelativeSizeSpan(.65f),from,combined.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
     label.setText(combined);
     XposedBridge.log("AppDeleteFX: optional uninstall dialog message applied");
    }catch(Throwable t){XposedBridge.log("AppDeleteFX: dialog text fallback: "+t);}
   }
  });
 }
}
