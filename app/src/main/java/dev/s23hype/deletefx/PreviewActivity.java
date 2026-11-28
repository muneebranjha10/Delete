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
 private static final int BG=0xff090b15,INK=0xfff1f4ff,MUTED=0xff9da9c5,BLUE=0xffa8c4ff;
 private FrameLayout stage;
 private ImageView orb;
 private HeroScene scene;
 private TextView play,status,question;
 private EditText editor;
 private boolean running;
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
  TextView b=text(label,15,primary?0xff081328:INK,true);b.setGravity(Gravity.CENTER);b.setMinHeight(dp(48));
  GradientDrawable base=primary?panel(0xffd2e3ff,0xff879bf7,17,0xffc7d6ff):panel(0xff253047,0xff192238,17,0xff424d6a);
  b.setBackground(new RippleDrawable(ColorStateList.valueOf(0x28ffffff),base,null));b.setClickable(true);b.setFocusable(true);return b;
 }
 private LinearLayout card(){
  LinearLayout l=col();l.setPadding(dp(16),dp(16),dp(16),dp(16));l.setBackground(panel(0xff202b45,0xff111827,25,0xff3c4968));l.setElevation(dp(3));return l;
 }
 @Override public void onCreate(Bundle state){
  super.onCreate(state);
  // Native layout, no theme-dependent drawable casts or LSPosed APIs in the activity.
  getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
  getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
  getWindow().getDecorView().setSystemUiVisibility(0);
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setClipToPadding(false);scroll.setBackgroundColor(BG);
  scroll.setVerticalScrollBarEnabled(false);
  LinearLayout page=col();page.setPadding(dp(19),dp(20),dp(19),dp(24));page.setFocusableInTouchMode(true);
  scroll.addView(page,new ScrollView.LayoutParams(-1,-2));
  if(Build.VERSION.SDK_INT>=30){
   scroll.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets b=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());android.graphics.Insets k=i.getInsets(WindowInsets.Type.ime());v.setPadding(b.left,b.top,b.right,Math.max(b.bottom,k.bottom));return i;});
   getWindow().setDecorFitsSystemWindows(false);
  }
  TextView brand=text("S23 HYPE  /  STUDIO",11,BLUE,true);brand.setLetterSpacing(.16f);add(page,brand,-2,0);
  add(page,text("App Delete FX",32,INK,true),-2,9);
  add(page,text("Bubble Pop",15,MUTED,false),-2,3);
  LinearLayout hero=card();add(page,hero,-2,22);
  stage=new FrameLayout(this);stage.setBackground(panel(0xff192745,0xff0a0e20,22,0xff35446a));stage.setClipToOutline(true);add(hero,stage,238,0);
  scene=new HeroScene(this);stage.addView(scene,new FrameLayout.LayoutParams(-1,-1));
  orb=new ImageView(this);orb.setImageDrawable(new OrbDrawable());orb.setContentDescription("Play bubble animation");
  FrameLayout.LayoutParams o=new FrameLayout.LayoutParams(dp(84),dp(84),Gravity.CENTER);stage.addView(orb,o);
  TextView hint=text("TAP TO POP",10,BLUE,true);hint.setLetterSpacing(.15f);hint.setGravity(Gravity.CENTER);
  FrameLayout.LayoutParams hp=new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM);hp.bottomMargin=dp(16);stage.addView(hint,hp);
  play=action("Preview animation",true);add(hero,play,48,13);play.setOnClickListener(v->preview());orb.setOnClickListener(v->preview());
  LinearLayout editorCard=card();add(page,editorCard,-2,16);
  add(editorCard,text("Custom uninstall title",19,INK,true),-2,0);
  add(editorCard,text("Change the question on your next uninstall dialog.",13,MUTED,false),-2,5);
  editor=new EditText(this);editor.setTextSize(16);editor.setTextColor(INK);editor.setHintTextColor(MUTED);
  editor.setSingleLine(true);editor.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
  editor.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(120)});
  editor.setPadding(dp(13),dp(13),dp(13),dp(13));editor.setBackground(panel(0xff10192c,0xff151d31,15,0xff455575));
  editor.setHint("Uninstall this app?");add(editorCard,editor,-2,14);
  LinearLayout mini=col();mini.setPadding(dp(14),dp(14),dp(14),dp(14));mini.setBackground(panel(0xff49536b,0xff30384e,18,0xff7885a3));add(editorCard,mini,-2,12);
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
  TextView version=text("App Delete FX  ·  0.9.8",11,MUTED,false);version.setGravity(Gravity.CENTER);add(page,version,-2,10);
  setContentView(scroll);page.requestFocus();scroll.requestApplyInsets();
  if(ValueAnimator.areAnimatorsEnabled()){hero.setAlpha(0f);hero.setTranslationY(dp(12));hero.animate().alpha(1f).translationY(0f).setDuration(420).start();}
 }
 private void save(boolean reset){
  try{
   String value=reset?"":DialogMessage.clean(editor.getText().toString());
   if(!TitleStore.write(this,value)){status.setText("Could not save title.");return;}
   editor.setText(value);status.setText(value.isEmpty()?"Default title saved.":"Title saved. Try an uninstall dialog.");
   android.view.inputmethod.InputMethodManager imm=getSystemService(android.view.inputmethod.InputMethodManager.class);
   if(imm!=null)imm.hideSoftInputFromWindow(editor.getWindowToken(),0);editor.clearFocus();
  }catch(RuntimeException e){android.util.Log.e("AppDeleteFX","title save",e);status.setText("Could not save title.");}
 }
 private void preview(){
  if(running||!ValueAnimator.areAnimatorsEnabled())return;
  Bitmap b=null;
  try{
   b=ParticleEffect.sample(orb.getDrawable());
   if(!ParticleEffect.play(stage,b,new RectF(orb.getLeft(),orb.getTop(),orb.getRight(),orb.getBottom())))return;
   running=true;orb.setAlpha(0f);play.setEnabled(false);play.setText("Playing…");
   stage.postDelayed(()->{if(!isDestroyed())orb.setAlpha(1f);},ParticleMath.DURATION_MS+80);
   stage.postDelayed(()->{if(!isDestroyed()){running=false;play.setEnabled(true);play.setText("Preview animation");}},2250);
  }catch(RuntimeException e){running=false;orb.setAlpha(1f);play.setEnabled(true);play.setText("Preview animation");android.util.Log.e("AppDeleteFX","preview",e);}
  finally{if(b!=null)b.recycle();}
 }
 @Override protected void onResume(){super.onResume();if(scene!=null)scene.start();}
 @Override protected void onPause(){if(scene!=null)scene.stop();super.onPause();}
 private static final class OrbDrawable extends Drawable {
  final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  public void draw(Canvas c){
   Rect b=getBounds();if(b.isEmpty())return;c.save();c.translate(b.left,b.top);c.scale(b.width()/100f,b.height()/100f);
   p.setShader(new RadialGradient(32,24,76,new int[]{0xfff4faff,0xff9ce5ff,0xff7793f2,0xff6744bb,0xff15264d},new float[]{0,.18f,.42f,.74f,1},Shader.TileMode.CLAMP));
   c.drawCircle(50,50,47,p);p.setShader(null);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.4f);p.setColor(0xbbe1f6ff);c.drawCircle(50,50,46,p);
   p.setStrokeWidth(2.3f);p.setColor(0xffe1f8ff);c.drawArc(9,9,91,91,207,75,false,p);
   p.setStrokeWidth(3.3f);p.setColor(0xffa6a5ff);c.drawArc(10,10,90,90,23,69,false,p);p.setStyle(Paint.Style.FILL);
   p.setColor(0x9affffff);c.drawOval(24,16,43,25,p);p.setColor(0x55e5f3ff);c.drawOval(64,73,78,79,p);c.restore();
  }
  public void setAlpha(int a){}public void setColorFilter(ColorFilter f){}public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 }
 private static final class HeroScene extends View {
  final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);boolean moving;long start;
  HeroScene(android.content.Context c){super(c);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
  void start(){moving=ValueAnimator.areAnimatorsEnabled();start=android.os.SystemClock.uptimeMillis();invalidate();}
  void stop(){moving=false;}
  protected void onDraw(Canvas c){
   super.onDraw(c);float w=getWidth(),h=getHeight();if(w<=0||h<=0)return;float cx=w/2,cy=h/2;
   float t=moving?(android.os.SystemClock.uptimeMillis()-start)/1000f:0;
   float unit=Math.min(w,h);p.setShader(new RadialGradient(cx,cy,unit*.48f,new int[]{0x71496cc7,0x352f4899,0x00304d91},null,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);p.setShader(null);
   p.setColor(0x33030613);c.drawOval(cx-unit*.24f,cy+unit*.28f,cx+unit*.24f,cy+unit*.34f,p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.5f);p.setColor(0x527c99ff);
   c.save();c.rotate(-19,cx,cy);c.drawOval(cx-unit*.43f,cy-unit*.14f,cx+unit*.43f,cy+unit*.14f,p);c.restore();
   p.setColor(0x346dafff);c.save();c.rotate(31,cx,cy);c.drawOval(cx-unit*.38f,cy-unit*.21f,cx+unit*.38f,cy+unit*.21f,p);c.restore();p.setStyle(Paint.Style.FILL);
   for(int i=0;i<32;i++){float a=i*2.39996f+t*(.16f+(i%3)*.04f);float r=unit*(.29f+(i%7)*.024f);float x=cx+(float)Math.cos(a)*r,y=cy+(float)Math.sin(a)*r*.77f;float rr=unit*(.004f+(i%4)*.0025f);p.setColor(i%3==0?0xffbcd9ff:i%3==1?0xff8d9cff:0xff8b7cdb);p.setAlpha(95+(i%5)*27);c.drawCircle(x,y,rr,p);if(i%5==0){p.setColor(0xccffffff);c.drawCircle(x-rr*.25f,y-rr*.27f,rr*.32f,p);}}
   p.setAlpha(255);if(moving&&isShown())postInvalidateDelayed(33);
  }
 }
}
