package dev.s23hype.deletefx;

import android.app.Activity;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.Bundle;
import android.os.Build;
import android.view.*;
import android.widget.*;

public final class PreviewActivity extends Activity {
 private static final int BG=0xff160d20,INK=0xfffff5fb,MUTED=0xffe1b9ce,BLUE=0xffffb8df;
 private FrameLayout backdrop;
 private Bitmap artwork;
 private TextView status,question;
 private EditText editor;
 private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private TextView text(String s,int size,int color,boolean bold){
  TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);
  if(bold)v.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));return v;
 }
 private GradientDrawable panel(int a,int b,int radius,int border){
  GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{a,b});
  d.setCornerRadius(dp(radius));if(border!=0)d.setStroke(dp(1),border);return d;
 }
 private LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
 private void add(LinearLayout parent,View v,int height,int margin){
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,height<0?height:dp(height));lp.topMargin=dp(margin);parent.addView(v,lp);
 }
 private TextView action(String label,boolean primary){
  TextView b=text(label,15,primary?0xff39192f:INK,true);b.setGravity(Gravity.CENTER);b.setMinHeight(dp(48));
  GradientDrawable base=primary?panel(0xffffe2f2,0xffe99ecf,23,0xffffd9ee):panel(0x595e365c,0x382a183a,23,0x80ffb9df);
  b.setBackground(new RippleDrawable(ColorStateList.valueOf(0x28ffffff),base,null));b.setClickable(true);b.setFocusable(true);return b;
 }
 private LinearLayout card(){
  LinearLayout l=col();l.setPadding(dp(18),dp(18),dp(18),dp(18));l.setBackground(new GlassSurface(this,backdrop,artwork,l,dp(26)));return l;
 }
 @Override public void onCreate(Bundle state){
  super.onCreate(state);
  // Native layout, no theme-dependent drawable casts or LSPosed APIs in the activity.
  getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
  getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
  getWindow().getDecorView().setSystemUiVisibility(0);
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setClipToPadding(false);scroll.setBackgroundColor(Color.TRANSPARENT);
  scroll.setVerticalScrollBarEnabled(false);
  backdrop=new FrameLayout(this);backdrop.setBackgroundColor(BG);
  try{Drawable art=getDrawable(R.drawable.anime_rose);artwork=Bitmap.createBitmap(720,1280,Bitmap.Config.ARGB_8888);art.setBounds(0,0,720,1280);art.draw(new Canvas(artwork));ImageView wall=new ImageView(this);wall.setImageBitmap(artwork);wall.setScaleType(ImageView.ScaleType.CENTER_CROP);wall.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);backdrop.addView(wall,new FrameLayout.LayoutParams(-1,-1));}catch(RuntimeException e){android.util.Log.w("AppDeleteFX","Artwork unavailable",e);}
  backdrop.addView(scroll,new FrameLayout.LayoutParams(-1,-1));
  LinearLayout page=col();page.setPadding(dp(19),dp(20),dp(19),dp(24));page.setFocusableInTouchMode(true);
  scroll.addView(page,new ScrollView.LayoutParams(-1,-2));
  if(Build.VERSION.SDK_INT>=30){
   scroll.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets b=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());android.graphics.Insets k=i.getInsets(WindowInsets.Type.ime());v.setPadding(b.left,b.top,b.right,Math.max(b.bottom,k.bottom));return i;});
   getWindow().setDecorFitsSystemWindows(false);
  }
  TextView brand=text("S23 HYPE  /  ROSE EDITION",11,BLUE,true);brand.setLetterSpacing(.16f);add(page,brand,-2,0);
  add(page,text("App Delete FX",32,INK,true),-2,8);
  TextView subtitle=text("Liquid glass",14,MUTED,false);add(page,subtitle,-2,3);
  // Leave the character's portrait visible; no orb, preview button or looping scene.
  View artSpace=new View(this);artSpace.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);add(page,artSpace,202,0);
  LinearLayout editorCard=card();add(page,editorCard,-2,16);
  add(editorCard,text("Custom uninstall title",19,INK,true),-2,0);
  add(editorCard,text("Change the question on your next uninstall dialog.",13,MUTED,false),-2,5);
  editor=new EditText(this);editor.setTextSize(16);editor.setTextColor(INK);editor.setHintTextColor(MUTED);
  editor.setSingleLine(true);editor.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
  editor.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(120)});
  editor.setPadding(dp(13),dp(13),dp(13),dp(13));editor.setBackground(panel(0x66301737,0x6633173d,19,0x88ffc7e7));
  editor.setHint("Uninstall this app?");add(editorCard,editor,-2,14);
  LinearLayout mini=col();mini.setPadding(dp(14),dp(14),dp(14),dp(14));mini.setBackground(panel(0x705d3d61,0x7041244b,20,0xaaffd4ec));add(editorCard,mini,-2,12);
  question=text("Uninstall this app?",17,INK,true);add(mini,question,-2,0);
  add(mini,text("◉   Example app",14,INK,true),-2,13);
  TextView buttons=text("Cancel                          Uninstall",13,INK,true);buttons.setGravity(Gravity.CENTER);add(mini,buttons,-2,17);
  TextView apply=action("Apply title",true);add(editorCard,apply,48,13);
  TextView reset=action("Restore default",false);add(editorCard,reset,46,8);
  status=text("Changes apply to the next supported dialog.",12,MUTED,false);add(editorCard,status,-2,10);
  editor.addTextChangedListener(new android.text.TextWatcher(){
   public void beforeTextChanged(CharSequence s,int start,int count,int after){}
   public void onTextChanged(CharSequence s,int start,int before,int count){String t=DialogMessage.clean(s.toString());question.setText(t.isEmpty()?"Uninstall this app?":t);}
   public void afterTextChanged(android.text.Editable e){}
  });
  try{editor.setText(TitleStore.read(this));}catch(RuntimeException e){android.util.Log.w("AppDeleteFX","title read",e);}
  apply.setOnClickListener(v->save(false));reset.setOnClickListener(v->save(true));
  LinearLayout credit=card();add(page,credit,-2,16);
  add(credit,text("CREATED BY",10,BLUE,true),-2,0);
  add(credit,text("S23_Hype",24,INK,true),-2,6);
  add(credit,text("t.me/s23_hype",14,MUTED,false),-2,4);
  TextView channel=action("Join Telegram  ↗",false);add(credit,channel,48,12);
  channel.setOnClickListener(v->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://t.me/s23_hype")));}catch(android.content.ActivityNotFoundException e){Toast.makeText(this,"https://t.me/s23_hype",Toast.LENGTH_LONG).show();}});
  TextView guide=text("LSPosed  ·  One UI Home\nEnable and restart once after updating.",12,MUTED,false);guide.setGravity(Gravity.CENTER);add(page,guide,-2,20);
  TextView version=text("App Delete FX  ·  0.9.10",11,MUTED,false);version.setGravity(Gravity.CENTER);add(page,version,-2,10);
  setContentView(backdrop);page.requestFocus();scroll.requestApplyInsets();
  if(ValueAnimator.areAnimatorsEnabled()){editorCard.setAlpha(0f);editorCard.setTranslationY(dp(10));editorCard.animate().alpha(1f).translationY(0f).setDuration(350).start();}
  scroll.setOnScrollChangeListener((v,x,y,ox,oy)->{editorCard.invalidate();credit.invalidate();});
 }
 private void save(boolean reset){
  try{
   String value=reset?"":DialogMessage.clean(editor.getText().toString());
   if(!TitleStore.write(this,value)){status.setText("Could not save title.");return;}
   editor.setText(value);status.setText(value.isEmpty()?"Default title saved.":"Title saved. Open an uninstall dialog to check.");
   android.view.inputmethod.InputMethodManager imm=getSystemService(android.view.inputmethod.InputMethodManager.class);
   if(imm!=null)imm.hideSoftInputFromWindow(editor.getWindowToken(),0);editor.clearFocus();
  }catch(RuntimeException e){android.util.Log.e("AppDeleteFX","title save",e);status.setText("Could not save title.");}
 }
}
