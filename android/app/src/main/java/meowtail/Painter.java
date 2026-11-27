package meowtail;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;

/** Maps the original vector artwork to Android Canvas without desktop dependencies. */
final class Painter {
    final Canvas canvas;
    final Paint paint = new Paint();
    private final int saved;
    private int color = 0xffffffff;
    private float opacity = 1;
    Painter(Canvas c) { canvas=c; saved=c.save(); paint.setTypeface(Typeface.DEFAULT_BOLD); paint.setStrokeWidth(1); }
    Painter create() { Painter p=new Painter(canvas); p.paint.set(paint); p.color=color; p.opacity=opacity; return p; }
    void dispose() { canvas.restoreToCount(saved); }
    void translate(double x,double y) { canvas.translate((float)x,(float)y); }
    void scale(double x,double y) { canvas.scale((float)x,(float)y); }
    void rotate(double r) { canvas.rotate((float)Math.toDegrees(r)); }
    void alpha(double a) { opacity=(float)Math.max(0,Math.min(1,a)); }
    void setColor(int c) { color=c; }
    void stroke(double w) { paint.setStrokeWidth((float)w); }
    void font(float s) { paint.setTextSize(s); }
    int textWidth(String s) { return (int)Math.ceil(paint.measureText(s)); }
    void setup(boolean stroke) { paint.setColor(color); paint.setAlpha(Math.round(((color>>>24)&255)*opacity)); paint.setStyle(stroke?Paint.Style.STROKE:Paint.Style.FILL); }
    void rect(double x,double y,double w,double h) { setup(false); canvas.drawRect((float)x,(float)y,(float)(x+w),(float)(y+h),paint); }
    void oval(double x,double y,double w,double h,boolean stroke) { setup(stroke); canvas.drawOval((float)x,(float)y,(float)(x+w),(float)(y+h),paint); }
    void fill(Path p) { setup(false); canvas.drawPath(p,paint); }
    void drawLine(int x,int y,int x2,int y2) { setup(true); canvas.drawLine(x,y,x2,y2,paint); }
    void drawPolyline(int[] x,int[] y,int n) { if(n<2)return; Path p=new Path(); p.moveTo(x[0],y[0]); for(int i=1;i<n;i++)p.lineTo(x[i],y[i]); setup(true); canvas.drawPath(p,paint); }
    void drawOval(int x,int y,int w,int h) { oval(x,y,w,h,true); }
    void drawArc(int x,int y,int w,int h,int start,int sweep) { setup(true); canvas.drawArc(new RectF(x,y,x+w,y+h),-start,-sweep,false,paint); }
    void drawString(String s,int x,int y) { setup(false); canvas.drawText(s,x,y,paint); }
}
