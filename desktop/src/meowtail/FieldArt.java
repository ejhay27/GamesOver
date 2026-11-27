package meowtail;

import java.awt.*;

/** Top-down field renderer, using the same Java artwork and palette on each platform. */
final class FieldArt {
    static final String CREAM="#eee8d4", GOLD="#e5d3a7", DARK="#24342a", INK="#19271f", PANEL="#2c4032";
    static final String[] MARK={"#f3d78c","#ed9b9b","#9ed6ed","#d1aceb"};
    static void txt(Graphics2D g,String text,double x,double y,int size,String color,boolean center){g.setFont(new Font("SansSerif",Font.BOLD,size));g.setColor(Art.color(color));g.drawString(text,(float)(x-(center?g.getFontMetrics().stringWidth(text)/2.:0)),(float)y);}
    static void r(Graphics2D g,double x,double y,double w,double h,String c){Art.rect(g,x,y,w,h,c);}
    static void o(Graphics2D g,double x,double y,double rx,double ry,String c){Art.oval(g,x,y,rx,ry,c);}
    static void p(Graphics2D g,String c,double... xy){Art.poly(g,c,xy);}
    static void box(Graphics2D g,double x,double y,double w,double h,String c){r(g,x,y,w,h,"#65775d");r(g,x+1,y+1,w-2,h-2,c);}
    static void button(Graphics2D g,String label,int x,int y,int w,int h,boolean active){box(g,x,y,w,h,active?GOLD:PANEL);txt(g,label,x+w/2.,y+h/2.+4,10,active?DARK:CREAM,true);}
    static String shortName(String s,int n){return s.length()>n?s.substring(0,n-1)+"…":s;}
    static void loading(Graphics2D g,FieldBattle f,double seconds){
        r(g,0,0,640,360,DARK);
        r(g,0,0,640,4,GOLD);
        txt(g,"BATTLEFIELD",320,28,22,GOLD,true);
        txt(g,Game.MAPS[f.map]+"  ·  200 × 240  ·  Free-for-all",320,45,11,CREAM,true);
        for(int i=0;i<4;i++){
            FieldBattle.Fighter a=f.cats[i];int x=8+i*157;
            box(g,x,57,153,248,PANEL);r(g,x+1,58,151,3,MARK[i]);
            txt(g,shortName(a.cat.getName(),19),x+76,78,14,MARK[i],true);
            txt(g,i==0?"YOU":"AI · "+FieldBattle.role(a),x+76,92,10,CREAM,true);
            topCat(g,a,x+76,118,0);
            txt(g,a.cat.getMaxHp()+" HP  /  "+a.cat.getMaxMana()+" MP",x+76,151,10,CREAM,true);
            txt(g,"ABILITIES",x+9,164,9,GOLD,false);
            for(int j=0;j<6;j++){
                Ability k=a.cat.getSkill(j);o(g,x+11,173+j*12,2,2,k.getColor());
                txt(g,shortName(k.getName(),23),x+18,176+j*12,10,CREAM,false);
            }
            txt(g,i==0?"CHOOSE ONE ULTIMATE":"SELECTED ULTIMATE",x+9,247,9,GOLD,false);
            for(int j=6;j<8;j++){Ability k=a.cat.getSkill(j);if(j==a.ultimateSlot)r(g,x+5,250+(j-6)*12,143,12,"#4b6346");o(g,x+11,256+(j-6)*12,2,2,j==a.ultimateSlot?GOLD:k.getColor());txt(g,shortName(k.getName(),23),x+18,259+(j-6)*12,10,j==a.ultimateSlot?GOLD:"#a8b4a3",false);}
            txt(g,"1st: "+shortName(Game.passiveNames[a.cat.getType()],19),x+8,284,9,CREAM,false);
            txt(g,"2nd: "+shortName(Game.passiveName(a.cat.getPassive()),19),x+8,296,9,CREAM,false);
        }
        txt(g,"Match ready · starts in "+Math.max(1,(int)Math.ceil(seconds))+"s",18,327,12,GOLD,false);
        r(g,18,336,487,5,INK);r(g,18,336,487*(1-seconds/FieldInput.INTRO_SECONDS),5,GOLD);
        button(g,"Start now",520,318,104,30,true);
    }
    static int WIDTH_MID(){return FieldBattle.WIDTH/2;} static int HEIGHT_MID(){return FieldBattle.HEIGHT/2;}
    static void draw(Graphics2D g,FieldBattle f,double joyX,double joyY,boolean ultMenu){
        double cx=f.cameraX(),cy=f.cameraY();int map=f.map;
        r(g,0,0,640,360,FieldBattle.TERRAIN[map]);
        for(int y=Math.max(0,(int)cy);y<Math.min(FieldBattle.HEIGHT,(int)cy+19);y++)for(int x=Math.max(0,(int)cx);x<Math.min(FieldBattle.WIDTH,(int)cx+33);x++){
            double px=(x-cx)*20,py=(y-cy)*20;
            int v=(x*31+y*17)%13;
            if(Math.abs(x-WIDTH_MID())<2||Math.abs(y-HEIGHT_MID())<2)r(g,px,py,20.5,20.5,"#b4a680");
            if(f.river(x,y)){r(g,px,py,20.5,20.5,f.bridge(y)?"#ab956d":"#5b8899");r(g,px+2,py+6,16,2,f.bridge(y)?"#806b4b":"#83b0bc");}
            else if(f.blocked[y][x]){
                r(g,px,py,20.5,20.5,FieldBattle.STONE[map]);r(g,px+1,py+1,18,4,"#a3a58e");
                r(g,px+2,py+16,16,3,"#30433b");
                if(map==0||map==3){o(g,px+10,py+9,8,7,map==0?"#557848":"#304c45");o(g,px+7,py+6,4,3,map==0?"#91a56a":"#526b55");}
                else if(map==4){p(g,"#b0a5df",px+5,py+15,px+10,py+2,px+16,py+15,px+10,py+19);}
                else if(map==6){r(g,px+8,py+2,3,15,"#e5a56d");}
            }else{
                if(v==0||v==5){r(g,px+5,py+8,3,2,map==1?"#e4eef1":map==3?"#59736b":"#a9ae83");r(g,px+9,py+5,2,2,map==1?"#e4eef1":"#c4ba8f");}
            }
        }
        boolean midnight=false;for(FieldBattle.Fighter a:f.cats)if(a.alive()&&a.cat.getType()==1&&a.cat.breedPassiveUsed())midnight=true;
        if(midnight){g.setColor(new Color(14,22,50,72));g.fillRect(0,0,640,360);}
        for(FieldBattle.Fighter a:f.cats){
            if(!a.alive())continue;
            double x=(a.x-cx)*20,y=(a.y-cy)*20;
            if(x< -40||x>680||y< -40||y>400)continue;
            if(a.id==0||a.id==f.target){o(g,x,y,19,19,MARK[a.id]);o(g,x,y,16,16,FieldBattle.TERRAIN[map]);}
            topCat(g,a,x,y,f.time);
            txt(g,shortName(a.cat.getName(),16),x,y-44,10,CREAM,true);
            r(g,x-20,y-39,40,5,INK);r(g,x-20,y-39,40.*a.cat.getHp()/a.cat.getMaxHp(),5,a.id==0?"#a9d98c":"#e58a7d");
            r(g,x-20,y-32,40,3,INK);r(g,x-20,y-32,40.*a.cat.getMana()/a.cat.getMaxMana(),3,"#86c9e8");
            if(a.healRemaining>0){for(int j=0;j<4;j++){double angle=f.time*3+j*Math.PI/2;double hx=x+Math.cos(angle)*18,hy=y+Math.sin(angle)*16;r(g,hx-3,hy-1,6,2,"#b6e99c");r(g,hx-1,hy-3,2,6,"#b6e99c");}}
        }
        for(FieldBattle.Effect e:f.effects){
            double x=(e.x-cx)*20,y=(e.y-cy)*20,q=Math.min(.999,e.age/1.15);
            if(x< -100||x>740||y< -100||y>460)continue;
            if(!e.miss||e.damage>0){
                if(e.slot>=6&&e.skill.getName().equals("Meteor Meow")&&q<.45)Art.meteor(g,x,y,q/.45,e.attacker%2);
                else {double phase=e.slot>=6&&e.skill.getName().equals("Meteor Meow")?(q-.45)/.55:q;
                    Art.elementImpact(g,x,y,phase,e.skill.getElement(),e.skill.getColor(),e.slot>=6);
                    if(e.slot>=6&&f.highQuality)Art.ultimateImpact(g,x,y,phase,Art.ultimateType(e.skill.getName()),e.skill.getColor());}

            }
            txt(g,e.miss&&e.damage==0?"MISS":"-"+e.damage,x,y-32-20*q,15,e.miss&&e.damage==0?GOLD:"#ffffff",true);
        }
        // Compact HUD: no duplicate fixed health panels.
        box(g,8,8,73,88,DARK);r(g,12,12,65,78,FieldBattle.TERRAIN[map]);
        double mx=65.0/FieldBattle.WIDTH,my=78.0/FieldBattle.HEIGHT;

        for(int[] run:f.minimapRuns)r(g,12+run[0],12+run[1],run[2],1,FieldBattle.STONE[map]);
        r(g,12+(FieldBattle.WIDTH/2+33)*mx,12,4*mx,78,"#5b8899");for(int y=0;y<FieldBattle.HEIGHT;y++)if(f.bridge(y))r(g,12+(FieldBattle.WIDTH/2+33)*mx,12+y*my,4*mx,Math.max(.5,my),"#ab956d");
        double vx=12+cx*mx,vy=12+cy*my;r(g,vx,vy,32*mx,1,GOLD);r(g,vx,vy+18*my,32*mx,1,GOLD);r(g,vx,vy,1,18*my,GOLD);r(g,vx+32*mx,vy,1,18*my,GOLD);
        for(FieldBattle.Fighter a:f.cats)if(a.alive())o(g,12+a.x*mx,12+a.y*my,2,2,a.id==0?"#baff9c":"#ed9b9b");
        int alive=0;for(FieldBattle.Fighter a:f.cats)if(a.alive())alive++;
        box(g,280,8,80,18,DARK);txt(g,String.format(java.util.Locale.ROOT,"%02d:%02d · %d/4",(int)f.time/60,(int)f.time%60,alive),320,20,10,CREAM,true);
        o(g,619,20,13,13,INK);o(g,619,20,9,9,GOLD);for(int i=0;i<8;i++){double a=i*Math.PI/4;r(g,617+Math.cos(a)*9,18+Math.sin(a)*9,4,4,GOLD);}o(g,619,20,4,4,INK);
        double h=f.hudSize/100.0,jx=FieldInput.JOY_X*h,jy=360-(360-FieldInput.JOY_Y)*h;
        o(g,jx,jy,36*h,36*h,INK);o(g,jx,jy,33*h,33*h,PANEL);o(g,jx+joyX*20*h,jy+joyY*20*h,13*h,13*h,GOLD);
        FieldBattle.Fighter you=f.cats[0];
        for(int i=0;i<6;i++)skill(g,f,you,i,640-(640-FieldInput.SX[i])*h,360-(360-FieldInput.SY[i])*h,17*h);
        double ux=640-(640-602)*h,uy=360-(360-325)*h;skill(g,f,you,you.ultimateSlot,ux,uy,24*h);txt(g,"ULT",ux,uy+31*h,8,GOLD,true);
        double rx=640-(640-539)*h,ry=360-(360-332)*h;round(g,rx,ry,16*h,"#a8d591");r(g,rx-3*h,ry-9*h,6*h,18*h,"#b9e2a2");r(g,rx-9*h,ry-3*h,18*h,6*h,"#b9e2a2");if(you.healCooldown>0){o(g,rx,ry,14*h,14*h,INK);txt(g,""+(int)Math.ceil(you.healCooldown),rx,ry+4,11,CREAM,true);}txt(g,"Regen",rx,ry+24*h,8,CREAM,true);
        double tx=640-(640-475)*h,ty=360-(360-333)*h;round(g,tx,ty,13*h,GOLD);o(g,tx,ty,7*h,7*h,GOLD);o(g,tx,ty,5*h,5*h,INK);r(g,tx-10*h,ty-1,20*h,2,GOLD);r(g,tx-1,ty-10*h,2,20*h,GOLD);
        if(f.time<3)txt(g,"Move · Choose a target · Cast skills",320,39,9,CREAM,true);
        if(f.settingsOpen&&!f.ended)settings(g,f);
        if(f.ended){box(g,210,133,220,93,DARK);txt(g,f.winner==0?"Victory!":"Defeat",320,157,20,GOLD,true);txt(g,"Battlefield complete",320,176,11,CREAM,true);button(g,"Play Again",220,187,105,29,true);button(g,"Exit",330,187,90,29,false);}
    }
    static void round(Graphics2D g,double x,double y,double radius,String color){o(g,x,y,radius,radius,color);o(g,x,y,radius-1.7,radius-1.7,INK);}
    static void skill(Graphics2D g,FieldBattle f,FieldBattle.Fighter a,int i,double x,double y,double rad){
        Ability k=a.cat.getSkill(i);String c=i>=6?GOLD:k.getColor();round(g,x,y,rad,c);double d=rad*.62;
        int element=k.getElement();
        if(element==1)p(g,c,x,y-d,x+d*.8,y+2,x+d*.55,y+d,x-d*.55,y+d,x-d*.8,y,x-d*.15,y-d*.4,x,y+1);
        else if(element==2||element==3){for(int j=0;j<6;j++){double t=j*Math.PI/3;p(g,c,x,y,x+Math.cos(t)*d,y+Math.sin(t)*d,x+Math.cos(t+.18)*d*.8,y+Math.sin(t+.18)*d*.8);}}
        else if(element==4){o(g,x,y,d,d,c);o(g,x+d*.42,y-d*.3,d*.8,d*.8,INK);}
        else if(element==5){for(int j=0;j<5;j++){double t=j*Math.PI*2/5;o(g,x+Math.cos(t)*d*.55,y+Math.sin(t)*d*.55,d*.4,d*.4,c);}o(g,x,y,d*.25,d*.25,GOLD);}
        else if(element==6)p(g,c,x,y-d,x+d*.75,y+d*.15,x+d*.45,y+d,x-d*.45,y+d,x-d*.75,y+d*.15);
        else if(element==7){for(int j=-1;j<=1;j++)r(g,x-d+j*j*2,y+j*d*.55,d*1.7,2,c);}
        else if(element==8||i>=6)p(g,c,x-d,y+d*.6,x-d*.7,y-d*.65,x+d*.2,y-d,x+d,y-d*.1,x+d*.65,y+d);
        else {o(g,x,y+d*.3,d*.65,d*.5,c);for(int j=0;j<4;j++)o(g,x+(j-1.5)*d*.5,y-d*.48+Math.abs(j-1.5),d*.19,d*.25,c);}
        if(!f.ready(a,i)){o(g,x,y,rad-3,rad-3,INK);String status=i>=6&&a.cat.getUsedUlts()!=0?"USED":a.cd[i]>.01?""+(int)Math.ceil(a.cd[i]):i>=6&&!a.cat.isActivated()?Math.min(2,a.cat.getCharge())+"/2":"MP";txt(g,status,x,y+4,status.length()>2?8:13,CREAM,true);}

    }
    static void settings(Graphics2D g,FieldBattle f){box(g,158,50,324,264,DARK);txt(g,"Settings",320,73,17,GOLD,true);button(g,"X",453,53,25,25,false);
        String[] labels={"Master volume","Music","Sound effects","Cat voices"};for(int i=0;i<4;i++){int y=94+i*30;txt(g,labels[i],174,y+14,10,CREAM,false);r(g,278,y+7,150,5,INK);r(g,278,y+7,1.5*f.volumes[i],5,GOLD);o(g,278+1.5*f.volumes[i],y+9,4,4,GOLD);txt(g,f.volumes[i]+"%",453,y+14,9,CREAM,true);}
        txt(g,"HUD size",174,230,10,CREAM,false);r(g,278,223,150,5,INK);r(g,278,223,(f.hudSize-80)*7.5,5,GOLD);txt(g,f.hudSize+"%",453,230,9,CREAM,true);
        txt(g,"Graphics quality",174,260,10,CREAM,false);button(g,f.highQuality?"High":"Low",278,245,150,22,false);button(g,"Leave match",215,278,210,28,false);
        if(f.confirmLeave){box(g,200,151,240,94,INK);txt(g,"Leave this match?",320,178,15,GOLD,true);txt(g,"Your current battle will end.",320,195,10,CREAM,true);button(g,"Cancel",220,210,95,28,false);button(g,"Leave",325,210,95,28,true);}
    }
    static void topCat(Graphics2D g,FieldBattle.Fighter a,double x,double y,double time){
        int skin=a.cat.getSkin(),type=skin==0?a.cat.getType():9+skin;String[] c=Art.colors[type];
        // Top-down body, head, paws and tail. Skin details use the desktop palette.
        o(g,x+1,y+4,12,15,"#34453b");
        p(g,c[1],x-3,y+9,x-5,y+17,x+1,y+22,x+6,y+22,x+7,y+17,x+2,y+17,x+1,y+9);
        o(g,x,y+4,10,12,c[0]);o(g,x-7,y+7,4,5,c[2]);o(g,x+7,y+7,4,5,c[2]);
        if(skin==2)o(g,x,y-6,14,13,c[1]);
        if(skin==4){p(g,c[1],x-7,y,x-20,y-4,x-17,y+12,x-7,y+8);p(g,c[1],x+7,y,x+20,y-4,x+17,y+12,x+7,y+8);}
        o(g,x,y-7,11,10,c[0]);
        if(skin==1){o(g,x-10,y-10,4,7,c[1]);o(g,x+10,y-10,4,7,c[1]);}
        else{p(g,c[1],x-11,y-11,x-10,y-22,x-2,y-14);p(g,c[1],x+11,y-11,x+10,y-22,x+2,y-14);p(g,"#d3a0a8",x-9,y-13,x-9,y-18,x-5,y-14);p(g,"#d3a0a8",x+9,y-13,x+9,y-18,x+5,y-14);}
        o(g,x-4,y-8,2,2,"#24342a");o(g,x+4,y-8,2,2,"#24342a");o(g,x,y-3,2,1,"#b67c87");
        if(skin==3)for(int i=0;i<5;i++)o(g,x+(i%2==0?-4:4),y+i*2,2,2,c[1]);
        if(a.cat.getType()==1&&a.cat.breedPassiveUsed())o(g,x+14,y-14,4,4,"#e5d3a7");
    }
}
