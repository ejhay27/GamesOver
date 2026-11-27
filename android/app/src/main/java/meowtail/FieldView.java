package meowtail;

import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

/** Native multitouch: one finger can move while another activates a skill. */
final class FieldView extends View {
    final MainActivity activity; final FieldInput input; long last;
    FieldView(MainActivity activity,FieldBattle battle,Sound sound,Runnable exit,Runnable restart){super(activity);this.activity=activity;input=new FieldInput(battle,sound,exit,restart);setFocusable(true);setClickable(true);}
    @Override protected void onDraw(Canvas c){
        long now=SystemClock.uptimeMillis();if(last==0||now-last>200)last=now-40;
        if(activity.resumed&&activity.screen.equals("field")){
            int steps=0;while(now-last>=40&&steps++<4){input.tick(input.joyX,input.joyY);last+=40;}
        }else last=now;
        Painter p=new Painter(c);p.scale(getWidth()/640.0,getHeight()/360.0);if(input.loading())FieldArt.loading(p,input.field,input.intro);else FieldArt.draw(p,input.field,input.joyX,input.joyY,false);p.dispose();
        if(activity.resumed&&activity.screen.equals("field"))postInvalidateDelayed(40);
    }
    @Override public boolean onTouchEvent(MotionEvent e){
        int action=e.getActionMasked(),i=e.getActionIndex();double sx=640.0/Math.max(1,getWidth()),sy=360.0/Math.max(1,getHeight());
        if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_POINTER_DOWN)input.press(e.getPointerId(i),e.getX(i)*sx,e.getY(i)*sy);
        else if(action==MotionEvent.ACTION_MOVE)for(int j=0;j<e.getPointerCount();j++)input.drag(e.getPointerId(j),e.getX(j)*sx,e.getY(j)*sy);
        else if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_POINTER_UP)input.release(e.getPointerId(i));
        else if(action==MotionEvent.ACTION_CANCEL)input.release(input.stickId);
        invalidate();return true;
    }
}
