package meowtail;
import java.awt.*;
/** Shared home artwork; native buttons are laid over this responsive canvas. */
final class HomeArt {
    static void draw(Graphics2D g,long t,int breed,int skin,String name,int coins,boolean reward){
        Art.sky(g,t); double bob=Math.sin(t/900.)*3;
        Art.island(g,455,254+bob);tree(g,365,244+bob,1);tree(g,539,246+bob,.78);
        Art.island(g,624,151+Math.sin(t/1400.)*3);tree(g,610,143,.48);
        Art.island(g,286,183+Math.sin(t/1100.)*3);tree(g,290,174,.43);
        Art.cat(g,455,200+bob,skin>0?9+skin:breed,2.9,false,t%15000>12500,false,t);
        FieldArt.txt(g,name,455,301,15,FieldArt.CREAM,true);FieldArt.txt(g,"Selected Cat",455,315,9,FieldArt.CREAM,true);
        g.setPaint(new GradientPaint(0,0,new Color(23,43,32),325,0,new Color(23,43,32,0)));g.fillRect(0,0,326,360);
        FieldArt.p(g,FieldArt.GOLD,27,31,27,18,37,25,47,25,57,18,57,42,27,42);
        FieldArt.r(g,33,31,4,4,FieldArt.DARK);FieldArt.r(g,47,31,4,4,FieldArt.DARK);
        FieldArt.txt(g,"MEOWTAIL",26,77,34,FieldArt.GOLD,false);
        FieldArt.box(g,526,12,102,25,FieldArt.DARK);Art.coin(g,539,24,8);FieldArt.txt(g,""+coins,552,28,12,FieldArt.GOLD,false);
        if(reward)FieldArt.o(g,194,242,3,3,"#e5c15a");
        FieldArt.txt(g,"v1.7.0",14,350,9,"#b7c3a3",false);
    }
    static void tree(Graphics2D g,double x,double y,double s){
        FieldArt.r(g,x-5*s,y-29*s,10*s,31*s,"#786044");FieldArt.p(g,"#355d3e",x-27*s,y-23*s,x-27*s,y-42*s,x-17*s,y-53*s,x-17*s,y-62*s,x+7*s,y-62*s,x+7*s,y-55*s,x+22*s,y-55*s,x+22*s,y-40*s,x+30*s,y-40*s,x+30*s,y-23*s,x+16*s,y-14*s,x-17*s,y-14*s);FieldArt.p(g,"#668d4b",x-20*s,y-32*s,x-13*s,y-52*s,x+8*s,y-55*s,x+20*s,y-40*s,x+10*s,y-28*s,x-13*s,y-28*s);
    }
    static void modeBanner(Graphics2D g,int map){
        FieldArt.r(g,0,0,640,115,FieldBattle.TERRAIN[map]);
        FieldArt.p(g,"#b4a680",0,80,180,25,340,60,640,10,640,37,340,90,180,54,0,112);
        for(int i=0;i<19;i++){double x=240+i*47%395,y=10+i*31%100;FieldArt.o(g,x,y,10,8,FieldBattle.STONE[map]);FieldArt.o(g,x-2,y-3,6,5,"#749568");}
        for(int i=0;i<4;i++){int x=300+i*83,y=42+i*39%48;String c=Art.colors[i][0];FieldArt.p(g,c,x-12,y-8,x-12,y-17,x-4,y-10,x+4,y-10,x+12,y-17,x+12,y+9,x-12,y+9);FieldArt.r(g,x-8,y-3,3,4,FieldArt.INK);FieldArt.r(g,x+5,y-3,3,4,FieldArt.INK);FieldArt.r(g,x-13,y-23,26,3,"#a9d98c");}
        FieldArt.r(g,0,0,220,115,FieldArt.DARK);FieldArt.txt(g,"Battlefield",18,34,21,FieldArt.GOLD,false);FieldArt.txt(g,"4 cats · Real-time",18,52,11,FieldArt.CREAM,false);FieldArt.txt(g,"200 × 240 tiles",18,68,11,FieldArt.CREAM,false);
    }
}
