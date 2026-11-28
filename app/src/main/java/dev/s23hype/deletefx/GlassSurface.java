package dev.s23hype.deletefx;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;

/** Refracts the same fixed artwork as the activity background, not a screenshot. */
final class GlassSurface extends Drawable {
 private final View root,owner;
 private final Bitmap art;
 private final float radius;
 private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
 private final int[] a=new int[2],b=new int[2];
 private BitmapShader sample;
 private Object lens;
 private boolean failed;
 GlassSurface(Context c,View root,Bitmap art,View owner,float radius){
  this.root=root;this.art=art;this.owner=owner;this.radius=radius;
  if(art!=null)sample=new BitmapShader(art,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP);
 }
 @Override public void draw(Canvas c){
  Rect bounds=getBounds();if(bounds.isEmpty())return;
  RectF r=new RectF(bounds);float w=r.width(),h=r.height();
  if(sample!=null&&root.getWidth()>0&&root.getHeight()>0){
   float scale=Math.max(root.getWidth()/(float)art.getWidth(),root.getHeight()/(float)art.getHeight());
   Matrix m=new Matrix();m.setScale(scale,scale);m.postTranslate((root.getWidth()-art.getWidth()*scale)/2f,(root.getHeight()-art.getHeight()*scale)/2f);
   root.getLocationOnScreen(a);owner.getLocationOnScreen(b);
   float dx=b[0]-a[0],dy=b[1]-a[1];
   if(Build.VERSION.SDK_INT>=33&&!failed){
    try{
     sample.setLocalMatrix(m);
     if(lens==null)lens=Lens.create();
     Lens.bind(lens,sample,w,h,dx,dy,radius);
     paint.setShader((Shader)lens);paint.setAlpha(255);c.drawRoundRect(r,radius,radius,paint);paint.setShader(null);
    }catch(RuntimeException|LinkageError ex){failed=true;paint.setShader(null);}
   }
   if(Build.VERSION.SDK_INT<33||failed){
    m.postTranslate(-dx,-dy);sample.setLocalMatrix(m);paint.setShader(sample);paint.setAlpha(255);c.drawRoundRect(r,radius,radius,paint);paint.setShader(null);
   }
  }else{paint.setColor(0xff31203d);c.drawRoundRect(r,radius,radius,paint);}
  paint.setShader(new LinearGradient(0,0,w,h,new int[]{0x9a32152f,0xa527142d,0xc21b1029},null,Shader.TileMode.CLAMP));paint.setAlpha(255);c.drawRoundRect(r,radius,radius,paint);paint.setShader(null);
  paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.6f);
  paint.setShader(new LinearGradient(0,0,w,h,new int[]{0xd9ffe4f5,0x32ffc3e5,0x99df98ed},null,Shader.TileMode.CLAMP));
  r.inset(1f,1f);c.drawRoundRect(r,radius,radius,paint);paint.setShader(null);paint.setStyle(Paint.Style.FILL);
 }
 // Isolate API 33 types so older systems do not verify them when loading GlassSurface.
 private static final class Lens {
  static RuntimeShader create(){return new RuntimeShader(
   "uniform shader image; uniform float2 size; uniform float2 origin; uniform float radius;"+
   "half4 main(float2 p){ float2 center=size*0.5; float2 q=abs(p-center)-(center-float2(radius));"+
   "float d=length(max(q,0.0))+min(max(q.x,q.y),0.0)-radius;"+
   "float edge=1.0-smoothstep(0.0,22.0,max(-d,0.0));"+
   "float2 direction=normalize(p-center+float2(0.001));"+
   "float2 warped=p+origin-direction*edge*18.0;"+
   "half4 a=image.eval(warped+direction*edge*1.6); half4 b=image.eval(warped); half4 c=image.eval(warped-direction*edge*1.6);"+
   "return half4(a.r,b.g,c.b,1.0); }");}
  static void bind(Object shader,BitmapShader input,float w,float h,float x,float y,float r){
   RuntimeShader s=(RuntimeShader)shader;s.setInputShader("image",input);s.setFloatUniform("size",w,h);s.setFloatUniform("origin",x,y);s.setFloatUniform("radius",r);
  }
 }
 public void setAlpha(int a){}public void setColorFilter(ColorFilter f){}public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
