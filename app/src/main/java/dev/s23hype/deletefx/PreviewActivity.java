package dev.s23hype.deletefx;

import android.app.Activity;
import android.animation.ValueAnimator;
import android.content.res.Configuration;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.Bundle;
import android.os.Build;
import android.view.*;
import android.widget.*;

public final class PreviewActivity extends Activity {
 private boolean dark,running;
 private int bg,surface,ink,muted,line,accent,accentInk;
 private FrameLayout stage;
 private ImageView icon;
 private TextView play;
 private int dp(float x){return Math.round(x*getResources().getDisplayMetrics().density);}
 private GradientDrawable shape(int color,float radius,int stroke){
  GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;
 }
 private Drawable ripple(int color,float radius,int stroke){
  return new RippleDrawable(ColorStateList.valueOf(dark?0x24ffffff:0x15000000),shape(color,radius,stroke),shape(0xffffffff,radius,0));
 }
 private TextView text(String s,float size,int color,boolean bold){
  TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setFontFeatureSettings("kern");
  if(bold)t.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));return t;
 }
 private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
 private LinearLayout.LayoutParams params(int height,int top){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,height<0?height:dp(height));lp.topMargin=dp(top);return lp;}
 private void add(LinearLayout parent,View v,int top){parent.addView(v,params(-2,top));}
 @Override public void onCreate(Bundle state){
  super.onCreate(state);
  try{buildScreen();}catch(RuntimeException|LinkageError e){
   android.util.Log.e("AppDeleteFX","Settings screen startup failed",e);
   buildFallback();
  }
 }
 private void buildScreen(){
  dark=(getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
  bg=dark?0xff0e1016:0xfff4f4fa;surface=dark?0xff191c26:0xffffffff;ink=dark?0xfff5f4fa:0xff191824;muted=dark?0xffa9a9bd:0xff656476;line=dark?0xff2c3040:0xffe7e6ee;accent=dark?0xffb9a0ff:0xff7351ce;accentInk=dark?0xff21143e:0xffffffff;
  Window window=getWindow();window.setStatusBarColor(Color.TRANSPARENT);window.setNavigationBarColor(Color.TRANSPARENT);
  if(Build.VERSION.SDK_INT>=29){window.setStatusBarContrastEnforced(false);window.setNavigationBarContrastEnforced(false);}
  if(Build.VERSION.SDK_INT>=30){window.setDecorFitsSystemWindows(false);WindowInsetsController c=window.getInsetsController();if(c!=null)c.setSystemBarsAppearance(dark?0:WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);}
  else window.getDecorView().setSystemUiVisibility(dark?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setClipToPadding(false);scroll.setVerticalScrollBarEnabled(false);scroll.setBackgroundColor(bg);
  LinearLayout page=column();page.setPadding(dp(20),dp(24),dp(20),dp(24));scroll.addView(page,new ScrollView.LayoutParams(-1,-2));
  if(Build.VERSION.SDK_INT>=30)scroll.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets bars=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return i;});
  LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);
  ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.ic_module);header.addView(logo,new LinearLayout.LayoutParams(dp(49),dp(49)));
  LinearLayout titles=column();LinearLayout.LayoutParams tlp=new LinearLayout.LayoutParams(0,-2,1);tlp.leftMargin=dp(13);header.addView(titles,tlp);
  titles.addView(text("App Delete FX",26,ink,true));add(titles,text("Bubble pop",13,muted,false),2);add(page,header,0);
  LinearLayout card=column();card.setPadding(dp(14),dp(14),dp(14),dp(14));card.setBackground(shape(surface,26,line));add(page,card,24);
  LinearLayout section=new LinearLayout(this);section.setGravity(Gravity.CENTER_VERTICAL);section.setPadding(dp(4),0,dp(4),0);
  section.addView(text("Live preview",17,ink,true),new LinearLayout.LayoutParams(0,-2,1));TextView duration=text("1.2 s",12,accent,true);duration.setPadding(dp(10),dp(5),dp(10),dp(5));duration.setBackground(shape(dark?0xff2c2540:0xfff0eafe,20,0));section.addView(duration);add(card,section,0);
  stage=new FrameLayout(this);stage.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{dark?0xff22203a:0xffede5ff,dark?0xff171a29:0xffe8eefb,dark?0xff192b36:0xffe1f3ee}));stage.getBackground().setAlpha(255);
  ((GradientDrawable)stage.getBackground()).setCornerRadius(dp(20));stage.setClipToOutline(true);card.addView(stage,params(252,12));
  View dots=new View(this){final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);@Override protected void onDraw(Canvas c){super.onDraw(c);p.setColor(dark?0x16ffffff:0x160d2340);for(int y=dp(12);y<getHeight();y+=dp(16))for(int x=dp(12);x<getWidth();x+=dp(16))c.drawCircle(x,y,dp(1)*.65f,p);}};stage.addView(dots,new FrameLayout.LayoutParams(-1,-1));
  icon=new ImageView(this);icon.setContentDescription("Preview icon");FrameLayout.LayoutParams ip=new FrameLayout.LayoutParams(dp(64),dp(64),Gravity.CENTER);stage.addView(icon,ip);icon.setElevation(0);
  TextView hint=text("Tap to pop",12,muted,false);hint.setGravity(Gravity.CENTER);FrameLayout.LayoutParams hp=new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM);hp.bottomMargin=dp(15);stage.addView(hint,hp);
  icon.setImageDrawable(new SampleIcon(0xff8955e9,0));
  play=text("Preview animation",15,accentInk,true);play.setGravity(Gravity.CENTER);play.setBackground(ripple(accent,17,0));card.addView(play,params(50,12));
  View.OnClickListener click=v->preview();play.setOnClickListener(click);icon.setOnClickListener(click);
  LinearLayout custom=column();custom.setPadding(dp(17),dp(15),dp(17),dp(15));custom.setBackground(shape(surface,22,line));add(page,custom,14);
  custom.addView(text("Custom uninstall title",16,ink,true));
  add(custom,text("Replaces the uninstall question. Applies to the next dialog without restarting.",13,muted,false),5);
  EditText message=new EditText(this);message.setTextColor(ink);message.setHintTextColor(muted);message.setTextSize(15);message.setSingleLine(true);message.setHint("Uninstall this app?");message.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(120)});message.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);add(custom,message,8);
  TextView save=text("Apply",14,accentInk,true);save.setGravity(Gravity.CENTER);save.setBackground(ripple(accent,14,0));custom.addView(save,params(44,7));
  TextView titlePreview=text("Uninstall this app?",18,ink,true);titlePreview.setPadding(dp(12),dp(13),dp(12),dp(13));titlePreview.setBackground(shape(bg,14,line));add(custom,titlePreview,8);
  message.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){} public void onTextChanged(CharSequence s,int start,int before,int count){String value=DialogMessage.clean(s.toString());titlePreview.setText(value.isEmpty()?"Uninstall this app?":value);}public void afterTextChanged(android.text.Editable e){}});
  connectEditor(message,save,custom);
  LinearLayout guide=column();guide.setPadding(dp(17),dp(15),dp(17),dp(15));guide.setBackground(shape(surface,22,line));add(page,guide,10);
  guide.addView(text("Launcher setup",15,ink,true));add(guide,text("Enable in LSPosed  •  One UI Home only  •  Restart",13,muted,false),6);
  TextView footer=text("Made by S23_Hype  ·  v0.9.7 RC",12,muted,false);footer.setGravity(Gravity.CENTER);add(page,footer,24);
  setContentView(scroll);scroll.requestApplyInsets();
 }
 // Keep optional LSPosed preference access out of the initial layout creation.
 private void connectEditor(EditText message,TextView save,LinearLayout container){
  save.setEnabled(false);
  container.post(()->{
   if(isFinishing()||isDestroyed())return;
   try{
    android.content.SharedPreferences prefs=getSharedPreferences("deletefx",MODE_WORLD_READABLE);
    try{message.setText(DialogMessage.clean(prefs.getString("dialog_title","")));}
    catch(ClassCastException e){android.util.Log.w("AppDeleteFX","Invalid saved title type",e);message.setText("");}
    save.setOnClickListener(v->{
     try{
      String cleaned=DialogMessage.clean(message.getText().toString());
      message.setText(cleaned);
      if(prefs.edit().putString("dialog_title",cleaned).commit()){
       Toast.makeText(this,cleaned.isEmpty()?"Default dialog restored":"Title applied",Toast.LENGTH_SHORT).show();
       android.view.inputmethod.InputMethodManager imm=getSystemService(android.view.inputmethod.InputMethodManager.class);
       if(imm!=null)imm.hideSoftInputFromWindow(message.getWindowToken(),0);
       message.clearFocus();
      }else Toast.makeText(this,"Could not save title",Toast.LENGTH_SHORT).show();
     }catch(RuntimeException|LinkageError e){android.util.Log.e("AppDeleteFX","Title save failed",e);Toast.makeText(this,"Could not save title. Check LSPosed activation.",Toast.LENGTH_LONG).show();}
    });
    save.setEnabled(true);save.setAlpha(1f);
   }catch(RuntimeException|LinkageError e){
    android.util.Log.e("AppDeleteFX","Shared preferences unavailable",e);
    save.setEnabled(false);save.setAlpha(.5f);message.setEnabled(false);
    add(container,text("Custom title unavailable. Check LSPosed activation and restart once.",12,muted,false),8);
   }
  });
 }
 private void buildFallback(){
  // Standard native widgets, no custom preview drawing or edge-to-edge setup.
  ScrollView scroll=new ScrollView(this);
  LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(24),dp(48),dp(24),dp(32));
  scroll.addView(root);
  TextView heading=new TextView(this);heading.setText("App Delete FX");heading.setTextSize(26);root.addView(heading);
  TextView info=new TextView(this);info.setText("Custom uninstall title");info.setTextSize(16);root.addView(info,params(-2,24));
  EditText message=new EditText(this);message.setHint("Uninstall this app?");message.setSingleLine(true);message.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(120)});root.addView(message,params(-2,8));
  Button save=new Button(this);save.setText("Apply");root.addView(save,params(-2,8));
  TextView guide=new TextView(this);guide.setText("Enable in LSPosed • One UI Home only • Restart once");root.addView(guide,params(-2,20));
  setContentView(scroll);connectEditor(message,save,root);
 }
 private void preview(){
  if(running||!ValueAnimator.areAnimatorsEnabled())return;
  running=true;play.setEnabled(false);play.setAlpha(.7f);play.setText("Playing…");
  Bitmap bmp=null;
  try{
   bmp=ParticleEffect.sample(icon.getDrawable());
   if(ParticleEffect.play(stage,bmp,new RectF(icon.getLeft(),icon.getTop(),icon.getRight(),icon.getBottom()))){
    icon.setAlpha(0);stage.postDelayed(()->{if(!isDestroyed()){icon.setAlpha(1);resetButton();}},ParticleMath.DURATION_MS+80);
    // Renderer deduplication window is unchanged; allow replay once it expires.
    stage.postDelayed(()->{if(!isDestroyed()){running=false;play.setEnabled(true);play.setAlpha(1);play.setText("Preview animation");}},2250);
   }else{running=false;resetButton();}
  }catch(RuntimeException e){running=false;icon.setAlpha(1);resetButton();}finally{if(bmp!=null)bmp.recycle();}
 }
 private void resetButton(){play.setAlpha(running?.7f:1f);play.setEnabled(!running);play.setText(running?"Ready shortly":"Preview animation");}
 private static final class SampleIcon extends Drawable {
  final int color,type;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  SampleIcon(int c,int t){color=c;type=t;}
  @Override public void draw(Canvas c){
   Rect b=getBounds();if(b.isEmpty())return;c.save();c.translate(b.left,b.top);c.scale(b.width()/100f,b.height()/100f);
   p.setShader(new LinearGradient(0,0,100,100,new int[]{ParticleMath.highlight(color),color,Color.rgb(Color.red(color)*3/4,Color.green(color)*3/4,Color.blue(color)*3/4)},null,Shader.TileMode.CLAMP));
   c.drawRoundRect(2,2,98,98,25,25,p);p.setShader(null);p.setColor(0xfff9f8ff);
   if(type==0){c.drawCircle(50,50,22,p);p.setColor(color);c.drawCircle(50,50,13,p);p.setColor(0xfff9f8ff);c.drawCircle(75,27,6,p);}
   else if(type==1){Path path=new Path();path.moveTo(40,29);path.lineTo(72,50);path.lineTo(40,71);path.close();c.drawPath(path,p);}
   else {c.drawRoundRect(27,30,73,62,13,13,p);Path path=new Path();path.moveTo(37,58);path.lineTo(34,72);path.lineTo(54,60);path.close();c.drawPath(path,p);p.setColor(color);for(int x=40;x<=60;x+=10)c.drawCircle(x,46,2.6f,p);}
   c.restore();
  }
  public void setAlpha(int a){} public void setColorFilter(ColorFilter f){} public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 }
}
