package dev.s23hype.deletefx;
import android.animation.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.Choreographer;
import android.os.SystemClock;
import java.util.WeakHashMap;
import android.view.animation.LinearInterpolator;
import java.util.Random;
final class ParticleEffect extends Drawable {
 private static final int GRID=44,MAX=GRID*GRID;
 private static final WeakHashMap<View,java.util.ArrayList<Recent>> recent=new WeakHashMap<>();
 private static final class Recent {final RectF box;final long at;Recent(RectF b){box=new RectF(b);at=SystemClock.uptimeMillis();}}
 static boolean matches(RectF a,RectF b){return Math.abs(a.centerX()-b.centerX())<b.width()*.6f&&Math.abs(a.centerY()-b.centerY())<b.height()*.6f;}
 static boolean alreadyPlayed(View root,RectF box){java.util.ArrayList<Recent> list=recent.get(root);if(list==null)return false;long now=SystemClock.uptimeMillis();list.removeIf(r->now-r.at>=2200);for(Recent r:list)if(matches(r.box,box))return true;return false;}
 private final float[] x=new float[MAX],y=new float[MAX],vx=new float[MAX],vy=new float[MAX],radius=new float[MAX],delay=new float[MAX],phase=new float[MAX],life=new float[MAX];
 private final int[] colors=new int[MAX];
 private final boolean[] spark=new boolean[MAX];
 private final int[] highlights=new int[MAX];
 private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
 private static final WeakHashMap<View,java.util.ArrayList<Active>> active=new WeakHashMap<>();
 private static final class Active {final RectF box;final Runnable stop;Active(RectF b,Runnable s){box=new RectF(b);stop=s;}}
 static void cancel(View root,RectF box){
  java.util.ArrayList<Active> list=active.get(root);
  if(list!=null)for(Active a:new java.util.ArrayList<>(list))if(matches(a.box,box))a.stop.run();
  java.util.ArrayList<Recent> r=recent.get(root);if(r!=null)r.removeIf(v->matches(v.box,box));
 }
 private final RectF box;
 private final Bitmap image;
 private final float size,cx,cy;
 private int count;
 private float time;
 private boolean burstOnly;
 private ParticleEffect(Bitmap sampled,RectF bounds){
  box=new RectF(bounds);size=Math.min(box.width(),box.height());cx=box.centerX();cy=box.centerY();
  image=sampled.copy(Bitmap.Config.ARGB_8888,false);
  Random rand=new Random(1907L);
  int[] pixels=new int[GRID*GRID];image.getPixels(pixels,0,GRID,0,0,GRID,GRID);
  for(int gy=0;gy<GRID;gy++)for(int gx=0;gx<GRID;gx++){
   int color=pixels[gy*GRID+gx];if(Color.alpha(color)<55)continue;
   if(rand.nextFloat()>.88f)continue;
   int i=count++;
   float px=(gx+.15f+rand.nextFloat()*.7f)/GRID,py=(gy+.15f+rand.nextFloat()*.7f)/GRID;
   x[i]=(px-.5f)*box.width();y[i]=(py-.5f)*box.height();
   float a=(float)Math.atan2(y[i],x[i])+(rand.nextFloat()-.5f)*1.85f;
   float speed=size*(.16f+1.30f*(float)Math.pow(rand.nextFloat(),1.3));
   vx[i]=(float)Math.cos(a)*speed;vy[i]=(float)Math.sin(a)*speed;
   radius[i]=Math.max(.50f,size*(.0055f+.014f*(float)Math.pow(rand.nextFloat(),2.1)));
   float edge=Math.min(1f,(float)Math.hypot(x[i],y[i])/(size*.71f));
   delay[i]=.025f+(1-edge)*.035f+rand.nextFloat()*.04f;phase[i]=rand.nextFloat()*6.283f;
   life[i]=.80f+.20f*rand.nextFloat();colors[i]=color;highlights[i]=ParticleMath.highlight(color);spark[i]=rand.nextFloat()<.42f;
  }
 }
 static Bitmap sample(Drawable icon){
  Bitmap bmp=Bitmap.createBitmap(GRID,GRID,Bitmap.Config.ARGB_8888);
  Drawable.ConstantState cs=icon.getConstantState();Drawable d=cs==null?icon:cs.newDrawable().mutate();
  Rect old=new Rect(d.getBounds());
  try{d.setBounds(0,0,GRID,GRID);d.draw(new Canvas(bmp));return bmp;}
  catch(RuntimeException|Error e){bmp.recycle();throw e;}finally{d.setBounds(old);}
 }
 static boolean play(View root,Bitmap sampled,RectF box){return play(root,sampled,box,false);}
 static boolean play(View root,Bitmap sampled,RectF box,boolean burstOnly){
  if(!root.isAttachedToWindow()||root.getWidth()<=0||root.getHeight()<=0||!ValueAnimator.areAnimatorsEnabled())return false;
  if(alreadyPlayed(root,box))return false;
  ParticleEffect fx=new ParticleEffect(sampled,box);fx.burstOnly=burstOnly;
  if(fx.count==0){fx.image.recycle();return false;}
  fx.setBounds(0,0,root.getWidth(),root.getHeight());
  // Real elapsed frame time, independent of nonzero system animator-scale settings.
  final class Playback implements Choreographer.FrameCallback,View.OnAttachStateChangeListener {
   long first=-1;boolean done;
   public void doFrame(long nanos){
    if(done)return;
    if(!root.isAttachedToWindow()){finish();return;}
    if(first<0)first=nanos;
    fx.time=ParticleMath.clamp((nanos-first)/(ParticleMath.DURATION_MS*1000000f));fx.invalidateSelf();
    if(fx.time>=1f)finish();else Choreographer.getInstance().postFrameCallback(this);
   }
   public void onViewAttachedToWindow(View v){}
   public void onViewDetachedFromWindow(View v){finish();}
   void finish(){if(done)return;done=true;Choreographer.getInstance().removeFrameCallback(this);root.getOverlay().remove(fx);root.removeOnAttachStateChangeListener(this);java.util.ArrayList<Active> list=active.get(root);if(list!=null){list.remove(registration);if(list.isEmpty())active.remove(root);}}
   Active registration;
  }
  Playback playback=new Playback();
  playback.registration=new Active(box,playback::finish);active.computeIfAbsent(root,k->new java.util.ArrayList<>()).add(playback.registration);
  try{root.getOverlay().add(fx);root.addOnAttachStateChangeListener(playback);recent.computeIfAbsent(root,k->new java.util.ArrayList<>()).add(new Recent(box));Choreographer.getInstance().postFrameCallback(playback);return true;}
  catch(RuntimeException e){cancel(root,box);playback.finish();throw e;}
 }
 @Override public void draw(Canvas c){
  float breakup=ParticleMath.breakup(time),collapse=ParticleMath.collapse(time);
  if(!burstOnly&&breakup<1){
   paint.setColor(Color.WHITE);paint.setAlpha(Math.round(255*(1-breakup)));
   c.save();c.scale(collapse,collapse,cx,cy);c.drawBitmap(image,null,box,paint);c.restore();
  }
  for(int i=0;i<count;i++){
   if(time<delay[i])continue;
   float p=ParticleMath.progress(time,delay[i]);float age=ParticleMath.clamp(p/life[i]);if(age>=1)continue;
   float travel=ParticleMath.spread(p);
   float xx=cx+x[i]*.96f+vx[i]*travel+(float)Math.sin(phase[i]+p*4)*size*.025f*p;
   float yy=cy+y[i]*.96f+vy[i]*travel+size*.035f*p*p;
   float r=radius[i]*ParticleMath.radius(age);
   int alpha=Math.round(Color.alpha(colors[i])*ParticleMath.fade(age)*breakup);
   // Every mote keeps its source pixel hue, including dark and white icon regions.
   // Small round highlights mimic a popping bubble without a white flash.
   paint.setColor(colors[i]);paint.setAlpha(alpha);
   c.drawCircle(xx,yy,r,paint);
   // Larger motes receive a translucent colored rim and an off-center specular bead.
   // Tiny motes stay solid, so the burst remains legible on both light and dark wallpapers.
   if(spark[i]&&r>1.05f){
    paint.setColor(highlights[i]);paint.setAlpha(Math.round(alpha*.70f));
    paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(Math.max(.40f,r*.20f));
    c.drawCircle(xx,yy,r*.84f,paint);paint.setStyle(Paint.Style.FILL);
    float twinkle=.65f+.35f*(float)Math.abs(Math.sin(phase[i]+p*12));
    paint.setAlpha(Math.round(alpha*twinkle*.85f));
    c.drawCircle(xx-r*.28f,yy-r*.32f,Math.max(.32f,r*.28f),paint);
   }
  }
 }
 public void setAlpha(int a){} public void setColorFilter(ColorFilter f){} public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
