package meowtail;

/** Logical 640×360 controls shared by native Swing and Android views. */
final class FieldInput {
    final FieldBattle field; final Sound sound; final Runnable exit,restart;
    double joyX,joyY; boolean finishedSound;
    static final int[] SX={509,551,594,494,536,580}, SY={247,234,230,288,275,272};
    static final int JOY_X=54,JOY_Y=306;
    static boolean circle(double x,double y,double a,double b,double r){return Math.hypot(x-a,y-b)<=r;}
    double hud(){return field.hudSize/100.0;}
    double rightX(double x){return 640-(640-x)*hud();} double bottomY(double y){return 360-(360-y)*hud();}
    void settings(){field.settingsOpen=!field.settingsOpen;field.confirmLeave=false;release(stickId);}
    void volume(int i,int v){field.volumes[i]=Math.max(0,Math.min(100,v));if(sound!=null){sound.master=field.volumes[0];sound.music=field.volumes[1];sound.effects=field.volumes[2];sound.voice=field.volumes[3];}}
    int stickId=-1;
    static final double INTRO_SECONDS=5;
    double intro=INTRO_SECONDS;
    boolean loading(){return intro>0;}
    void skipIntro(){intro=0;release(stickId);}
    FieldInput(FieldBattle field,Sound sound,Runnable exit,Runnable restart){this.field=field;this.sound=sound;this.exit=exit;this.restart=restart;if(sound!=null){field.volumes[0]=sound.master;field.volumes[1]=sound.music;field.volumes[2]=sound.effects;field.volumes[3]=sound.voice;}}
    static boolean inside(double x,double y,int a,int b,int w,int h){return x>=a&&y>=b&&x<a+w&&y<b+h;}
    void press(int id,double x,double y){
        if(loading()){if(inside(x,y,520,318,104,30))skipIntro();else if(inside(x,y,12,250,145,28)){field.cats[0].ultimateSlot=y<262?6:7;intro=Math.max(intro,2);}return;}
        if(field.ended){if(inside(x,y,220,187,105,29))restart.run();else if(inside(x,y,330,187,90,29))exit.run();return;}
        if(field.settingsOpen){
            if(field.confirmLeave){if(inside(x,y,220,210,95,28)){field.confirmLeave=false;}else if(inside(x,y,325,210,95,28))exit.run();return;}
            if(inside(x,y,453,53,25,25)){settings();return;}
            for(int i=0;i<4;i++)if(inside(x,y,278,94+i*30,153,22)){volume(i,(int)Math.round((x-278)/150*100));return;}
            if(inside(x,y,278,216,153,22)){field.hudSize=(int)Math.round(80+(x-278)/150*20);return;}
            if(inside(x,y,278,245,153,22)){field.highQuality=!field.highQuality;return;}
            if(inside(x,y,215,278,210,28))field.confirmLeave=true;return;
        }
        if(circle(x,y,619,20,18)){settings();return;}
        if(stickId==-1&&circle(x,y,JOY_X*hud(),bottomY(JOY_Y),39*hud())){stickId=id;drag(id,x,y);return;}
        for(int j=0;j<6;j++)if(circle(x,y,rightX(SX[j]),bottomY(SY[j]),19*hud())){field.use(j);return;}
        if(circle(x,y,rightX(602),bottomY(325),26*hud())){field.use(field.cats[0].ultimateSlot);return;}
        if(circle(x,y,rightX(539),bottomY(332),18*hud())){field.recover();if(sound!=null&&field.cats[0].healRemaining==3)sound.phoenix();return;}
        if(circle(x,y,rightX(475),bottomY(333),15*hud())){field.selectNext();return;}
        double tx=x/20+field.cameraX(),ty=y/20+field.cameraY();for(FieldBattle.Fighter a:field.cats)if(a.id!=0&&a.alive()&&Math.hypot(tx-a.x,ty-a.y)<1.4){field.select(a.id);return;}
    }
    void drag(int id,double x,double y){if(id!=stickId||id==-1)return;joyX=(x-JOY_X*hud())/(25*hud());joyY=(y-bottomY(JOY_Y))/(25*hud());double l=Math.max(1,Math.hypot(joyX,joyY));joyX/=l;joyY/=l;}
    void release(int id){if(stickId==id){stickId=-1;joyX=joyY=0;}}
    void tick(double dx,double dy){if(loading()){intro=Math.max(0,intro-FieldBattle.STEP);if(intro<.000001)intro=0;return;}field.tick(field.settingsOpen?0:dx,field.settingsOpen?0:dy);for(FieldBattle.Effect e:field.effects)if(!e.played){e.played=true;if(sound!=null&&(e.attacker==0||e.target==0||Math.hypot(e.x-field.cats[0].x,e.y-field.cats[0].y)<16)){sound.impact(e.skill.getElement(),e.slot>=6);sound.meow(field.cats[e.attacker].cat.getType(),e.slot>=6?2:1);}}
        if(sound!=null&&field.ended&&!finishedSound){finishedSound=true;if(field.winner==0)sound.win();else sound.lose();}
    }
}
