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
  TextView subtitle=text("Bubble Pop",14,MUTED,false);add(page,subtitle,-2,3);
  // Leave the character's portrait visible; no orb, preview button or looping scene.
  View artSpace=new View(this);artSpace.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);LinearLayout.LayoutParams artParams=new LinearLayout.LayoutParams(-1,dp(210),1f);page.addView(artSpace,artParams);
  LinearLayout credit=card();add(page,credit,-2,12);
  TextView created=text("Created by",13,MUTED,false);created.setGravity(Gravity.CENTER);add(credit,created,-2,0);
  TextView creator=text("S23_Hype",27,INK,true);creator.setGravity(Gravity.CENTER);add(credit,creator,-2,4);
  TextView link=action("t.me/s23_hype",false);add(credit,link,52,16);
  TextView channel=action("Open Telegram  ↗",true);add(credit,channel,54,10);
  View.OnClickListener open=v->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://t.me/s23_hype")));}catch(android.content.ActivityNotFoundException e){Toast.makeText(this,"https://t.me/s23_hype",Toast.LENGTH_LONG).show();}};
  channel.setOnClickListener(open);link.setOnClickListener(open);
  TextView info=text("Updates & releases",12,MUTED,false);info.setGravity(Gravity.CENTER);add(credit,info,-2,13);
  TextView guide=text("Enable in LSPosed • One UI Home • Restart once",12,MUTED,false);guide.setGravity(Gravity.CENTER);add(page,guide,-2,16);
  TextView version=text("App Delete FX  ·  1.0 RC",11,MUTED,false);version.setGravity(Gravity.CENTER);add(page,version,-2,9);
  setContentView(backdrop);page.requestFocus();scroll.requestApplyInsets();
  if(ValueAnimator.areAnimatorsEnabled()){credit.setAlpha(0f);credit.setTranslationY(dp(10));credit.animate().alpha(1f).translationY(0f).setDuration(350).start();}
  scroll.setOnScrollChangeListener((v,x,y,ox,oy)->{credit.invalidate();});
 }
}
