package meowtail;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;

public class Art {
    static final String[][] colors = {{"#e5a65b", "#bc743b", "#f5e5cb"}, {"#514b65", "#302d40", "#82768c"}, {"#e9e7df", "#bbbfc9", "#ffffff"}, {"#83918a", "#54645d", "#c7d1bf"}, {"#d8b28a", "#8d6346", "#f5e5cb"}, {"#e5ca77", "#bc984e", "#f7e9ba"}, {"#91837d", "#665957", "#e0c8b9"}, {"#b7a3d1", "#74618e", "#e9d9ef"}, {"#83a5b5", "#486d83", "#d5ebee"}, {"#20242b","#11151c","#444a53"},{"#b58b65","#785035","#eee0c8"},{"#e3ad50","#a86a29","#ffe3a6"},{"#d2a759","#69482f","#f2d69c"},{"#79a989","#345d55","#c7e0a8"}};
    static final HashMap<String, Color> palette = new HashMap<>();

    static Color color(String s) {
        return palette.computeIfAbsent(s, Color::decode);
    }

    static void rect(Graphics2D g, double x, double y, double w, double h, String s) {
        g.setColor(color(s));
        g.fill(new Rectangle2D.Double(x, y, w, h));
    }

    static void oval(Graphics2D g, double x, double y, double w, double h, String s) {
        g.setColor(color(s));
        g.fill(new Ellipse2D.Double(x - w, y - h, w * 2, h * 2));
    }

    static void poly(Graphics2D g, String s, double... xy) {
        Path2D p = new Path2D.Double();
        p.moveTo(xy[0], xy[1]);
        for (int i = 2; i < xy.length; i += 2) p.lineTo(xy[i], xy[i + 1]);
        p.closePath();
        g.setColor(color(s));
        g.fill(p);
    }

    static void arena(Graphics2D g,long t,int map) {
        if(map==0){sky(g,t);return;}
        String[][] palette={{"#b5cebe","#93b29c","#809f88"},{"#d6eaf1","#a5bccf","#7392ad"},{"#e9bb91","#b37565","#84515a"},{"#4a6075","#354b62","#263b48"},{"#565078","#8178b2","#403b62"},{"#acb8bf","#78818f","#4c5964"},{"#673f45","#8e554b","#49343b"}};
        String[] a=palette[Math.max(0,Math.min(map,6))]; rect(g,0,0,640,360,a[0]); oval(g,510,70,31,31,"#f4e6c4");
        poly(g,a[1],0,240,80,120,170,210,290,95,400,205,520,112,640,225,640,360,0,360);
        poly(g,a[2],0,270,110,185,235,257,340,174,460,262,570,185,640,246,640,360,0,360);
        for(int i=0;i<22;i++){double x=(i*71+17)%640,y=(i*41+12)%160;rect(g,x,y,2,2,map==1?"#ffffff":"#d5c9b9");}
        if(map==1){poly(g,"#eff8fc",80,120,53,161,81,150,100,161,117,158);poly(g,"#eff8fc",290,95,245,138,276,127,295,145,319,133);poly(g,"#eff8fc",520,112,491,151,515,137,540,154,551,141);}
        if(map==2){for(int i=0;i<7;i++){int x=i*103-22,y=190+i%3*22;poly(g,"#985c4f",x,y+60,x+13,y+5,x+53,y+5,x+73,y+60,x+73,360,x,360);rect(g,x+14,y+21,43,4,"#c58870");rect(g,x+6,y+40,61,4,"#c58870");}}
        if(map==3){for(int i=0;i<12;i++){int x=i*60-12,y=153+i%3*20;rect(g,x+16,y+50,7,145,"#21343c");poly(g,"#243e46",x+20,y,x-10,y+58,x+6,y+58,x-18,y+92,x+58,y+92,x+34,y+58,x+49,y+58);}}
        if(map==4){for(int i=0;i<10;i++){int x=i*72-18,y=110+i%3*26;poly(g,"#4c456a",x,0,x+32,y,x+61,0);poly(g,"#8e82c8",x+12,0,x+32,y,x+38,0);}for(int i=0;i<6;i++){int x=i*123,y=265-i%3*17;poly(g,"#9b91d7",x,y,x+12,y-38,x+23,y,x+12,y+18);poly(g,"#c6bff1",x+12,y-38,x+12,y+18,x+23,y);}}

        if(map==5){for(int i=0;i<11;i++){int x=i*63-10,y=155+(i*47)%95;rect(g,x,y,52,360-y,"#4b5965");rect(g,x-3,y-5,58,6,"#39464e");for(int r=0;r<3;r++)for(int c=0;c<3;c++)rect(g,x+6+c*15,y+13+r*21,7,10,(r+c+i)%3==0?"#ead5a5":"#657784");}}
        if(map==6){for(int i=0;i<7;i++){int x=i*112-15,y=220+(i*19)%40;poly(g,"#332b35",x,y+50,x+25,y-40,x+60,y-20,x+94,y+50,x+94,360,x,360);poly(g,"#be664d",x+25,y-40,x+35,y-5,x+50,y+2,x+40,y+35,x+49,y+55,x+32,y+50,x+28,y+20,x+36,y+2); }for(int i=0;i<28;i++)rect(g,(i*71+17)%640,85+(i*31+(int)(t/60))%155,2,2,"#ffab74");}

    }
    static void coin(Graphics2D g,double x,double y,double r) {oval(g,x,y,r,r,"#685126");oval(g,x,y,r-1,r-1,"#e5c15a");oval(g,x,y,r*.73,r*.73,"#f4dea0");oval(g,x,y+r*.24,r*.31,r*.24,"#a67d36");for(int j=0;j<4;j++)oval(g,x+(j-1.5)*r*.33,y-r*(.27+.12*(j==1||j==2?1:0)),r*.13,r*.16,"#a67d36");}
    static void sky(Graphics2D g, long t) {
        rect(g, 0, 0, 640, 360, "#b5cebe");
        oval(g, 510, 70, 36, 36, "#f3e8bf");
        for (int i = 0; i < 6; i++) {
            double x = (i * 133 + t * 0.009) % 760 - 80;
            double y = 68 + i % 3 * 48;
            poly(g, "#e1e8d5", x, y, x + 20, y, x + 20, y - 8, x + 49, y - 8, x + 49, y, x + 73, y, x + 73, y + 8, x, y + 8);
        }
        poly(g, "#93b29c", 0, 230, 85, 125, 175, 205, 280, 108, 390, 208, 510, 130, 640, 225, 640, 360, 0, 360);
        poly(g, "#809f88", 0, 272, 110, 185, 235, 257, 340, 174, 460, 262, 570, 185, 640, 246, 640, 360, 0, 360);
    }
    static BufferedImage islandImage;

    static void island(Graphics2D g, double x, double y) {
        if (islandImage == null) {
            islandImage = new BufferedImage(228, 94, BufferedImage.TYPE_INT_ARGB);
            Graphics2D a = islandImage.createGraphics();
            drawIsland(a, 114, 24);
            a.dispose();
        }
        g.drawImage(islandImage, (int)Math.round(x) - 114, (int)Math.round(y) - 24, null);
    }

    static void drawIsland(Graphics2D source, double x, double y) {
        Graphics2D g = (Graphics2D)source.create();
        g.translate(x, y);
        poly(g, "#756c53", -112, 0, 112, 0, 112, 18, 95, 37, 74, 52, 45, 68, -27, 68, -66, 43, -91, 26, -112, 18);
        poly(g, "#938263", -101, 19, -70, 39, -44, 52, -14, 35, 15, 60, 43, 44, 72, 20, 102, 13);
        poly(g, "#638b51", -110, -8, -84, -17, 83, -17, 110, -8, 110, 8, 94, 20, -94, 20, -110, 12);
        oval(g, 0, -8, 108, 22, "#a5bd77");
        oval(g, 0, -8, 89, 15, "#b9ca8c");
        for (int j = 0; j < 30; j++) rect(g, -93 + j * 29 % 186, -17 + j * 11 % 23, 4, 2, "#779956");
        for (int j = 0; j < 6; j++) rect(g, -95 + j * 35, 6, 3, 13 + j % 3 * 6, "#527a48");
        g.dispose();
    }
    static final HashMap<Integer, BufferedImage> cats = new HashMap<>();

    static void cat(Graphics2D g, double x, double y, int i, double scale, boolean flip, boolean rest, boolean boss, long t) {
        if (scale != 2.45) {
            drawCat(g, x, y, i, scale, flip, rest, boss, t);
            return;
        }
        int tail = rest ? 0 : (int)Math.round(Math.sin(t / 350.0) * 3);
        boolean blink = rest || t % 4300 > 4140;
        int key = i * 1000 + (flip ? 400 : 0) + (rest ? 200 : 0) + (boss ? 100 : 0) + (blink ? 20 : 0) + tail + 3;
        BufferedImage img = cats.get(key);
        if (img == null) {
            img = new BufferedImage(200, 150, BufferedImage.TYPE_INT_ARGB);
            Graphics2D a = img.createGraphics();
            drawCat(a, 100, 75, i, scale, flip, rest, boss, t);
            a.dispose();
            cats.put(key, img);
        }
        g.drawImage(img, (int)Math.round(x) - 100, (int)Math.round(y) - 75, null);
    }

    static void drawCat(Graphics2D source, double x, double y, int i, double scale, boolean flip, boolean rest, boolean boss, long t) {
        Graphics2D g = (Graphics2D)source.create();
        g.translate(x, y);
        g.scale(flip ? -scale : scale, rest ? scale * 0.68 : scale);
        if (rest) g.translate(0, 11);
        String[] a = colors[i];
        if(i==9){oval(g,0,11,27,19,"#20242b");oval(g,-23,9,11,14,"#11151c");oval(g,23,9,11,14,"#11151c");oval(g,-26,3,9,10,"#353c47");oval(g,26,3,9,10,"#353c47");oval(g,-29,14,7,9,"#161a20");oval(g,29,14,7,9,"#161a20");}
        if(i==11)oval(g,0,-4,28,27,"#a86a29");
        if(i==13){poly(g,"#345d55",-14,10,-39,-12,-40,20,-15,18);poly(g,"#345d55",14,10,39,-12,40,20,15,18);}
        double tail = rest ? 0 : Math.round(Math.sin(t / 350.0) * 3);
        poly(g, a[1], 13, 15, 25, 15, 25, 9, 29 + tail, 9, 29 + tail, -5, 35 + tail, -5, 35, 14, 30, 21, 15, 21);
        poly(g, a[0], -16, 4, 17, 4, 17, 19, 12, 23, -13, 23, -13, 19, -18, 19);
        poly(g, a[0], -20, -24, -14, -24, -14, -18, -9, -18, -9, -12, 10, -12, 10, -18, 15, -18, 15, -24, 20, -24, 20, 8, 14, 8, 14, 15, -14, 15, -14, 8, -20, 8);
        poly(g, "#d3a0a8", -17, -20, -10, -12, -17, -12);
        poly(g, "#d3a0a8", 17, -20, 10, -12, 17, -12);
        if (i == 0 || i == 3 || i == 5 || i == 6 || i == 8) {
            rect(g, -3, -12, 6, 8, a[1]);
            rect(g, -20, -3, 7, 4, a[1]);
            rect(g, 13, -3, 7, 4, a[1]);
        }
        if (i == 4) {
            poly(g, "#a2754b", -20, -11, -9, -11, -9, -4, -5, -4, -5, 4, -20, 4);
            poly(g, "#4a4140", 10, -18, 20, -18, 20, -3, 12, -3, 12, -9, 7, -9);
        }
        if(i==10){oval(g,-21,-9,7,16,"#785035");oval(g,21,-9,7,16,"#785035");}
        if(i==12)for(int j=0;j<9;j++)oval(g,-13+(j%3)*12,-10+(j/3)*9,2,2,"#69482f");
        if(i==13){poly(g,"#c7e0a8",-18,-19,-14,-34,-8,-18);poly(g,"#c7e0a8",18,-19,14,-34,8,-18);}
        String eye = i == 1 ? "#e3cc79" : "#344439";
        boolean blink = rest || t % 4300 > 4140;
        if ((boss || i==9) && !blink) {
            poly(g, "#e3cc79", -14, -6, -4, -2, -4, 4, -14, 4);
            poly(g, "#e3cc79", 4, -2, 14, -6, 14, 4, 4, 4);
            rect(g, -9, -3, 2, 7, "#302d40");
            rect(g, 8, -3, 2, 7, "#302d40");
        } else {
            rect(g, -13, -3, 8, blink ? 1 : 7, eye);
            rect(g, 5, -3, 8, blink ? 1 : 7, eye);
            if (!blink) {
                rect(g, -12, -3, 2, 2, "#ffffff");
                rect(g, 6, -3, 2, 2, "#ffffff");
            }
        }
        rect(g, -2, 6, 4, 3, "#b67c87");
        rect(g, -6, 10, 6, 1, "#64534b");
        rect(g, 0, 11, 6, 1, "#64534b");
        rect(g, -14, 19, 9, 5, a[2]);
        rect(g, 6, 19, 9, 5, a[2]);
        g.dispose();
    }

    static void eyes(Graphics2D src, float alpha, String col, int type, boolean boss) {
        Graphics2D g = (Graphics2D)src.create();
        g.setComposite(AlphaComposite.SrcOver.derive(Math.max(0, Math.min(1, alpha))));
        String[] fur = colors[type];
        g.translate(320, 130);
        poly(g, fur[0], -220, 62, -220, -104, -138, -49, -80, -28, 80, -28, 138, -49, 220, -104, 220, 62, 175, 100, -175, 100);
        poly(g, "#d3a0a8", -208, -82, -155, -39, -207, -33);
        poly(g, "#d3a0a8", 208, -82, 155, -39, 207, -33);
        if (type == 0 || type == 3 || type == 5 || type == 6 || type == 8) {
            poly(g, fur[1], -25, -28, 25, -28, 12, 13, -12, 13);
            poly(g, fur[1], -220, 12, -165, 23, -220, 34);
            poly(g, fur[1], 220, 12, 165, 23, 220, 34);
        }
        if (type == 4) {
            poly(g, "#a2754b", -220, -32, -135, -24, -100, 30, -220, 46);
            poly(g, "#4a4140", 145, -42, 220, -83, 220, 42, 150, 30);
        }
        for (int i = 0; i < 2; i++) {
            Graphics2D a = (Graphics2D)g.create();
            a.translate(i == 0 ? -111 : 111, 15);
            a.scale(i == 0 ? 1 : -1, 1);
            poly(a, "#27242c", -83, -33, 88, 5, 73, 49, -52, 48, -83, 24);
            poly(a, col, -72, -22, 74, 9, 60, 37, -48, 37, -72, 19);
            poly(a, "#261b30", -7, -12, 8, 0, 11, 18, 0, 37, -12, 18, -10, 0);
            rect(a, -26, 0, 8, 8, "#fff1da");
            a.dispose();
        }
        poly(g, "#d3a0a8", -13, 68, 13, 68, 0, 80);
        g.dispose();
    }

    static void scratch(Graphics2D src, double x, double y, double q, String col, boolean ult, int side, int damage) {
        Graphics2D g = (Graphics2D)src.create();
        g.translate(x, y);
        g.setComposite(AlphaComposite.SrcOver.derive((float)Math.min(1, (1 - q) * 1.8)));
        for (int j = 0; j < 3; j++) {
            double d = j * 21 - 21;
            double z = Math.max(0, Math.min(1, q * 5 - j * 0.18));
            double s = ult ? 1.3 : 1;
            Graphics2D a = (Graphics2D)g.create();
            a.scale(side == 0 ? s : -s, s);
            if (z > 0) {
                poly(a, col, d - 30, -48, d - 20, -42, d - 30 + 63 * z, -48 + 100 * z, d - 35 + 60 * z, -48 + 100 * z);
                poly(a, "#fff1da", d - 24, -44, d - 20, -39, d - 29 + 61 * z, -48 + 100 * z);
            }
            a.dispose();
        }
        for (int j = 0; j < 12; j++) {
            double a = j * 2.4;
            double d = 12 + q * 38;
            rect(g, Math.cos(a) * d, Math.sin(a) * d, 3, 3, col);
        }
        g.setFont(new Font("SansSerif", Font.BOLD, 23));
        g.setColor(color("#423340"));
        String str = "-" + damage;
        int w = g.getFontMetrics().stringWidth(str);
        g.drawString(str, -w / 2 + 1, (int)(-62 - q * 22) + 1);
        g.setColor(color("#fff1d5"));
        g.drawString(str, -w / 2, (int)(-62 - q * 22));
        g.dispose();
    }

    // Deterministic, bounded particles: no emitters, threads or retained objects.
    static void burst(Graphics2D src, double x, double y, double q, int element, String col, boolean ult) {
        if (q < 0 || q >= 1) return;
        Graphics2D g = (Graphics2D)src.create();
        g.translate(x,y);
        double radius = (ult ? 115 : 78) * (1 - Math.pow(1-q, 2)) + 8;
        double fade = Math.pow(1-q,.8);
        g.setComposite(AlphaComposite.SrcOver.derive((float)(.13*fade)));
        oval(g,0,0, radius*.66,radius*.42, col);
        g.setComposite(AlphaComposite.SrcOver.derive((float)(.82*fade)));
        g.setColor(color(col));
        g.setStroke(new BasicStroke((float)(ult?3:2)));
        int r=(int)radius;
        g.drawOval(-r,-r/2,r*2,r);
        if(ult) g.drawOval(-r-12,-r/2-6,r*2+24,r+12);
        int count=ult?30:20;
        for(int i=0;i<count;i++) {
            double a=i*2.39996323 + (element==4||element==7?q*3:0);
            double dist=radius*(.48+(i%7)*.09);
            double px=Math.cos(a)*dist, py=Math.sin(a)*dist*.72;
            double w=(i%3+2)*(1-q*.55)*(ult?1.3:1);
            switch(element) {
                case 1 -> { // rising embers and flame tongues
                    py-=q*(25+i%5*10);
                    poly(g,"#e36c35",px-w,py+w,px+w,py+w,px+Math.sin(a+q*5)*8,py-w*3);
                    rect(g,px-1,py,2,3,"#ffdf8c");
                }
                case 2 -> { // shattered ice and snow crystals
                    poly(g,"#b5e9ff",px-w,py+w*2,px,py-w*3,px+w,py+w,px,py+w*2);
                    g.setColor(color("#f1fbff"));g.drawLine((int)px,(int)(py-w*2),(int)px,(int)(py+w));
                }
                case 3 -> { // branching electricity
                    g.setColor(color(i%2==0?"#ffce61":"#fff4c0"));
                    g.drawLine((int)(px*.65),(int)(py*.65),(int)(px-w),(int)(py+w));
                    g.drawLine((int)(px-w),(int)(py+w),(int)(px+w*2),(int)(py-w*2));
                }
                case 4 -> { // dark orbiting wisps
                    oval(g,px,py,w*2.1,w*1.1,"#493052");
                    oval(g,px+w,py-w*.5,w*.75,w*.65,col);
                }
                case 5 -> { // leaves and petals
                    poly(g,col,px-w*2,py,px-w,py-w,px+w*2,py-w,px+w,py+w);
                    g.setColor(color("#e4edbb"));g.drawLine((int)(px-w),(int)py,(int)(px+w),(int)(py-w/2));
                }
                case 6 -> { // droplets and bubbles
                    py-=q*22;oval(g,px,py,w*1.4,w*1.4,"#5cb8cb");
                    oval(g,px-w*.4,py-w*.5,w*.35,w*.35,"#e9ffff");
                }
                case 7 -> { // curling gusts
                    g.setColor(color(col));int ww=(int)(10+w*4);
                    g.drawArc((int)px-ww/2,(int)py-6,ww,12,(int)(a*57+q*200),210);
                }
                case 8 -> { // stone fragments
                    py+=q*q*25;
                    poly(g,"#766652",px-w,py,px,py-w*1.5,px+w*1.5,py-w/2,px+w,py+w,px-w,py+w);
                    poly(g,col,px-w,py,px,py-w*1.5,px+w,py-w/2);
                }
                case 9 -> { // radiant stars
                    poly(g,col,px,py-w*2,px+w*.4,py-w*.4,px+w*2,py,px+w*.4,py+w*.4,px,py+w*2,px-w*.4,py+w*.4,px-w*2,py,px-w*.4,py-w*.4);
                }
                default -> { // neutral impact sparks
                    poly(g,col,px-w,py,px+w,py-w,px+w*2,py+w);
                }
            }
        }
        g.dispose();
    }

    static void roarWave(Graphics2D src, double x, double y, double q, int side, boolean ult) {
        if(q<0 || q>=1)return;
        Graphics2D g=(Graphics2D)src.create();
        g.translate(x,y);
        double fade=1-q;
        g.setComposite(AlphaComposite.SrcOver.derive((float)(.75*fade)));
        g.setStroke(new BasicStroke((float)(ult?5:3)));
        for(int i=0;i<(ult?5:3);i++) {
            double z=q-i*.075;
            if(z<0)continue;
            int r=(int)(16+z*(ult?160:115));
            g.setColor(color(i%2==0?"#d5a1ef":"#e58196"));
            g.drawArc(-r,-r*2/3,r*2,r*4/3,side==1?90:-90,180);
        }
        g.dispose();
    }

    static void elementImpact(Graphics2D src, double x, double y, double q, int element, String col, boolean ult) {
        burst(src,x,y,q,element,col,ult);
        if (element == 0) return;
        Graphics2D g = (Graphics2D) src.create();
        g.translate(x, y);
        g.scale(ult ? 1.48 : 1.12, ult ? 1.48 : 1.12);
        g.setComposite(AlphaComposite.SrcOver.derive((float) Math.max(0, 1 - q)));
        g.setColor(color(col));
        g.setStroke(new BasicStroke(2));
        double d = 18 + q * 62;
        switch (element) {
            case 1 -> {
                for (int i = 0; i < 8; i++) {
                    double a = (i - 3.5) * 13;
                    double h = 20 + (i * 17 % 30) + q * 25;
                    double sway = Math.sin(i * 2 + q * 8) * 8;
                    poly(g, "#d86d39", a - 8, 36, a - 11, 12, a + sway, 36 - h, a + 10, 15, a + 8, 36);
                    poly(g, "#ffdb83", a - 4, 36, a + sway / 2, 36 - h * .65, a + 5, 36);
                }
            }
            case 2 -> {
                for (int i = 0; i < 7; i++) {
                    double a = i * 2.4, px = Math.cos(a) * d, py = Math.sin(a) * d;
                    poly(g, "#78aaca", px - 8, py + 12, px - 6, py - 5, px, py - 22, px + 8, py - 4, px + 6, py + 12);
                    poly(g, "#e9faff", px, py - 22, px + 8, py - 4, px, py + 12);
                    g.setColor(color("#d8f2ff"));
                    g.drawLine((int) px - 13, (int) py, (int) px + 13, (int) py);
                }
            }
            case 3 -> {
                int shift = (int) (q * 15);
                for (int i = 0; i < 3; i++) {
                    int a = (i - 1) * 25;
                    int[] xx = {a - 12, a + 10, a - 8 + shift, a + 15, a + 2};
                    int[] yy = {-94, -58, -34, -12, 34};
                    g.setColor(color("#e9b947"));
                    g.setStroke(new BasicStroke(7));
                    g.drawPolyline(xx, yy, 5);
                    g.setColor(color("#fff8c9"));
                    g.setStroke(new BasicStroke(3));
                    g.drawPolyline(xx, yy, 5);
                    g.drawLine(a - 8 + shift, -34, a - 29, -8);
                }
            }
            case 4 -> {
                for (int i = 0; i < 7; i++) {
                    double a = i * 2.4 + q * 4;
                    double px = Math.cos(a) * d, py = Math.sin(a) * d;
                    oval(g, px, py, 18, 12, "#51405e");
                    oval(g, px + 3, py - 3, 8, 8, col);
                }
                g.setColor(color(col));
                g.setStroke(new BasicStroke(4));
                g.drawArc((int) -d, (int) -d, (int) d * 2, (int) d * 2, (int) (q * 240), 225);
            }
            case 5 -> {
                for (int i = 0; i < 12; i++) {
                    double a = i * 2.4 + q * 5;
                    double px = Math.cos(a) * d, py = Math.sin(a) * d;
                    Graphics2D leaf = (Graphics2D) g.create();
                    leaf.translate(px, py);
                    leaf.rotate(a);
                    poly(leaf, col, -10, 0, -2, -6, 10, 0, 2, 6);
                    leaf.setColor(color("#e7edbf"));
                    leaf.drawLine(-7, 0, 7, 0);
                    leaf.dispose();
                }
            }
            case 6 -> {
                for (int i = 0; i < 10; i++) {
                    double a = i * 2.4, px = Math.cos(a) * d, py = Math.sin(a) * d - q * 24;
                    oval(g, px, py, 12, 12, "#5cb8cb");
                    g.setColor(color("#d5f8ff"));
                    g.drawOval((int) px - 6, (int) py - 6, 12, 12);
                    rect(g, px - 3, py - 4, 3, 2, "#ffffff");
                }
            }
            case 7 -> {
                g.setColor(color(col));
                for (int i = 0; i < 4; i++) {
                    int w = (int) (40 + i * 25 + q * 30);
                    g.drawArc(-w / 2, -32 + i * 16, w, 24, (int) (q * 300) + i * 40, 245);
                }
            }
            case 8 -> {
                for (int i = 0; i < 9; i++) {
                    double a = i * 2.4, px = Math.cos(a) * d, py = Math.sin(a) * d + q * q * 32;
                    poly(g, "#766652", px - 8, py - 5, px + 5, py - 9, px + 9, py + 3, px + 3, py + 9, px - 9, py + 5);
                    poly(g, col, px - 8, py - 5, px + 5, py - 9, px + 2, py + 2);
                }
            }
            case 9 -> {
                for (int i = 0; i < 9; i++) {
                    double a = i * 2.4 + q * 3, px = Math.cos(a) * d, py = Math.sin(a) * d;
                    poly(g, col, px, py - 12, px + 3, py - 3, px + 12, py, px + 3, py + 3, px, py + 12, px - 3, py + 3, px - 12, py, px - 3, py - 3);
                }
            }
        }
        g.dispose();
    }

    static void ultimateAura(Graphics2D src, int type, long dt, String col) {
        Graphics2D g = (Graphics2D)src.create();
        float alpha = (float)(Math.min(1, dt / 300.0) * Math.max(0, Math.min(1, (1200 - dt) / 400.0)));
        g.setComposite(AlphaComposite.SrcOver.derive(alpha * 0.6F));
        for (int i = 0; i < 16; i++) {
            double x = (i * 83 + dt * (0.03 + type * 0.005)) % 640;
            double y = 94 + (i * 37 + dt * 0.05) % 155;
            if (type == 2) {
                rect(g, x - 5, y, 10, 2, col);
                rect(g, x, y - 5, 2, 10, col);
            } else if (type == 3) {
                poly(g, col, x, y, x + 8, y - 6, x + 12, y, x + 4, y + 6);
            } else if (type == 1 || type == 6) {
                rect(g, x, y, 3, 10, col);
            } else if (type == 4) {
                oval(g, x, y, 3, 3, col);
            } else if (type == 5) {
                poly(g, col, x, y, x + 8, y - 3, x + 4, y + 3);
            } else {
                poly(g, col, x, y, x - 4, y - 9, x + 5, y - 5);
            }
        }
        g.dispose();
    }

    static void meteor(Graphics2D src, double x, double y, double q, int side) {
        if (q < 0 || q > 1) return;
        Graphics2D g = (Graphics2D) src.create();
        double direction = side == 0 ? -1 : 1;
        double progress = q * (.55 + .45 * q);
        double px = x + direction * 260 * (1 - progress);
        double py = y - 165 * (1 - progress);
        g.translate(px, py);
        g.rotate(direction * 1.0);
        g.scale(1.38,1.38);
        poly(g, "#b94f37", -18, 8, -26, -26, -14, -48, -8, -77, 0, -112, 8, -76, 21, -49, 25, -21, 17, 8);
        poly(g, "#ed813e", -16, 4, -17, -28, -6, -46, 0, -88, 12, -44, 17, -25, 15, 5);
        poly(g, "#ffd079", -11, -5, -8, -29, 2, -61, 9, -29, 13, -5);
        for (int i = 0; i < 10; i++) {
            double offset = (i * 17 + q * 80) % 65;
            rect(g, i % 2 == 0 ? -24 - i % 3 * 4 : 22 + i % 3 * 4, -offset - 14, 3, 4, "#ffbd70");
        }
        poly(g, "#4a3838", -20, -7, -13, -19, 7, -23, 22, -12, 26, 5, 15, 20, -4, 23, -22, 12);
        poly(g, "#956047", -15, -6, -9, -14, 8, -18, 17, -8, 12, 1, -7, 6);
        poly(g, "#64463e", -21, 5, -8, 9, 0, 20, -11, 17);
        poly(g, "#ed813e", 8, -18, 6, -4, 16, 3, 10, 11, 13, 20, 7, 11, 11, 3, 2, -4);
        g.dispose();
    }

    static void meteorBlast(Graphics2D src, double x, double y, double q) {
        Graphics2D g = (Graphics2D) src.create();
        g.translate(x, y + 22);
        float fade = (float) Math.max(0, 1 - q);
        g.setComposite(AlphaComposite.SrcOver.derive(fade * .85f));
        g.setStroke(new BasicStroke(3));
        double radius = 15 + q * 125;
        g.setColor(color("#ffbf67"));
        g.draw(new Ellipse2D.Double(-radius, -radius * .42, radius * 2, radius * .84));
        for (int i = 0; i < 13; i++) {
            double angle = i * Math.PI * 2 / 13;
            double px = Math.cos(angle) * radius;
            double py = Math.sin(angle) * radius * .55 - Math.sin(q * Math.PI) * (20 + i % 4 * 9);
            poly(g, i % 3 == 0 ? "#705044" : "#e98647", px - 4, py - 3, px + 3, py - 5, px + 6, py + 2, px, py + 5);
        }
        if (q < .45) {
            g.setComposite(AlphaComposite.SrcOver.derive((float) ((.45 - q) * 1.5)));
            oval(g, 0, -16, 35 + q * 60, 22 + q * 45, "#ffdb91");
        }
        g.dispose();
    }

    static void ultimateImpact(Graphics2D src, double x, double y, double q, int type, String col) {
        Graphics2D g = (Graphics2D)src.create();
        g.translate(x, y);
        g.setComposite(AlphaComposite.SrcOver.derive((float)(1 - q) * 0.7F));
        g.setColor(color(col));
        g.setStroke(new BasicStroke(2));
        double radius = 10 + q * 65;
        if (type == 0) {
            g.dispose();
            meteorBlast(src, x, y, q);
            return;
        }
        if (type == 14) {
            for (int j = 0; j < 5; j++) {
                double px = (j - 2) * 25;
                double py = -115 + q * 130 + j * 4;
                poly(g, col, px - 12, py - 25, px + 4, py - 10, px + 7, py + 8, px - 4, py + 4);
                oval(g, px, py, 5, 5, "#fff1da");
            }
        }
        if (type == 7) {
            g.dispose();
            lava(src, x, y + 54, .25 + q * .75);
            return;
        }
        if (type == 8 || type == 15 || type == 17) {
            double d = 22 + q * 65;
            g.setStroke(new BasicStroke(type == 17 ? 5 : 3));
            g.drawArc((int)-d, (int)-d, (int)d * 2, (int)d * 2, 20 + (int)(q * 180), type == 8 ? 220 : 310);
            if (type == 15 || type == 17) g.drawOval((int)-d - 10, (int)-d - 10, (int)d * 2 + 20, (int)d * 2 + 20);
        }
        if (type == 9) {
            for (int j = 0; j < 7; j++) {
                double px = (j - 3) * 16;
                poly(g, col, px - 7, 30, px, -50 - q * 15, px + 7, 30);
            }
        }
        if (type == 10 || type == 16) {
            for (int j = 0; j < 4; j++) {
                double d = 12 + j * 13 + q * 30;
                g.drawArc((int)-d, (int)(-d * 0.45 - j * 8), (int)d * 2, (int)d, 40 + (int)(q * 220), 250);
            }
        }
        if (type == 11) {
            for (int j = 0; j < 6; j++) {
                double px = (j - 2.5) * 19;
                double py = -60 + q * 55;
                poly(g, col, px - 7, py, px, py - 10, px + 7, py, px + 5, py + 9, px - 5, py + 9);
            }
        }
        if (type == 12) {
            g.setStroke(new BasicStroke(3));
            for (int j = 0; j < 4; j++) {
                int px = (j - 2) * 24;
                g.drawPolyline(new int[]{px - 15, px + 3, px - 6, px + 12}, new int[]{-90, -45, -22, 25}, 4);
            }
        }
        if (type == 13) {
            for (int j = 0; j < 3; j++) {
                double d = 20 + j * 15 + q * 55;
                g.drawOval((int)-d, (int)-d, (int)d * 2, (int)d * 2);
            }
        }
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4 + q * (type + 1) * 0.2;
            double px = Math.cos(a) * radius;
            double py = Math.sin(a) * radius;
            if (type == 2) poly(g, col, px, py - 8, px + 4, py, px, py + 8, px - 4, py); else if (type == 3) poly(g, col, px - 7, py, px, py - 5, px + 6, py, px, py + 5); else if (type == 4) oval(g, px, py, 4, 4, col); else if (type == 5) g.drawLine((int)px, (int)py, (int)(px * 1.4), (int)(py * 1.4)); else if (type == 1 || type == 6) g.drawArc((int)px - 12, (int)py - 12, 24, 24, 40, 150); else poly(g, col, px - 5, py + 5, px, py - 9, px + 5, py + 5);
        }
        g.dispose();
    }

    static void lava(Graphics2D src, double x, double y, double q) {
        Graphics2D g = (Graphics2D)src.create();
        g.translate(x, y);
        g.scale(1.28,1.18);
        float fade = (float)Math.min(1, (1 - q) * 2.5);
        g.setComposite(AlphaComposite.SrcOver.derive(Math.max(0, fade)));
        double grow = Math.min(1, q * 5);
        oval(g, 0, 0, 16 + 48 * grow, 7 + 8 * grow, "#622e2c");
        oval(g, 0, 0, 12 + 40 * grow, 5 + 5 * grow, "#dc6635");
        oval(g, 0, -1, 9 + 25 * grow, 3 + 3 * grow, "#ffcd65");
        for (int i = 0; i < 9; i++) {
            double px = (i - 4) * 12 * grow;
            double height = (52 + (4 - Math.abs(i - 4)) * 18) * grow * (1 - q * .38);
            double bend = Math.sin(i * 2 + q * 8) * 12;
            poly(g, "#b64731", px - 12, 3, px - 8, -height * .45, px + bend, -height, px + 11, -height * .37, px + 12, 3);
            poly(g, "#f68a39", px - 7, 0, px - 3, -height * .55, px + bend * .65, -height * .81, px + 7, -height * .3, px + 8, 0);
            poly(g, "#ffe08a", px - 4, 0, px + bend * .35, -height * .53, px + 4, 0);
        }
        for (int i = 0; i < 14; i++) {
            double a = i * 2.4;
            double px = Math.cos(a) * (20 + q * 58);
            double py = -Math.sin(q * Math.PI) * (25 + i % 5 * 20) - 4;
            rect(g, px, py, 4, 5, i % 3 == 0 ? "#ffd16c" : "#e66d39");
        }
        g.dispose();
    }

    static int ultimateType(String name) {
        return switch (name) {
        case "Meteor Meow" -> 0;
        case "Nightmare Stare" -> 1;
        case "Blizzard Paws" -> 2;
        case "Forest Spirit" -> 3;
        case "Golden Claw" -> 4;
        case "Solar Scratch" -> 5;
        case "Cataclysm Gaze" -> 6;
        case "Inferno Paws" -> 7;
        case "Moonlit Fury" -> 8;
        case "Frozen Crown", "Mountain Crown" -> 9;
        case "Verdant Roar" -> 10;
        case "Honey Crown" -> 11;
        case "Thunder Sun", "Storm Surge" -> 12;
        case "Larry\'s Last Roar" -> 13;
        case "Nova Scratch", "Granite Burst", "Starfall Fury" -> 14;
        case "Lunar Eclipse", "Silver Eclipse" -> 15;
        case "Tempest Roar", "Cyclone Roar" -> 16;
        case "Royal Eclipse" -> 17;
        default -> 0;
        };
    }

    static void phoenix(Graphics2D src, double x, double ms) {
        Graphics2D g = (Graphics2D)src.create();
        double t = ms / 2400.0;
        double y = 210 - 300 * t;
        g.translate(x + (320 - x) * Math.min(1, t * 3.3), y);
        double flap = Math.sin(ms * 0.013) * 35;
        float alpha = (float)Math.min(1, Math.min(t * 8, (1 - t) * 8));
        g.setComposite(AlphaComposite.SrcOver.derive(Math.max(0, alpha)));
        for (int i = 0; i < 2; i++) {
            Graphics2D w = (Graphics2D)g.create();
            w.scale(i == 0 ? 1 : -1, 1);
            poly(w, "#b65b38", 0, 0, 35, -42 - flap, 94, -65 - flap, 78, -24 - flap, 57, -5, 43, 17, 13, 22);
            poly(w, "#e88948", 3, 0, 36, -35 - flap, 84, -55 - flap, 59, -13, 36, 9);
            poly(w, "#ffce78", 9, 3, 37, -18 - flap, 61, -28 - flap, 35, 10, 15, 14);
            w.dispose();
        }
        poly(g, "#d86b3b", -10, 5, 10, 5, 14, 31, 5, 68, 0, 35, -8, 63, -15, 28);
        poly(g, "#ffbe68", -12, -20, 0, -39, 12, -20, 13, 9, 0, 25, -13, 9);
        poly(g, "#ffebae", -7, -22, 0, -33, 7, -22, 0, -5);
        poly(g, "#ffdc87", -5, -34, 0, -48, 5, -34);
        rect(g, -3, -24, 6, 3, "#543c35");
        for (int j = 0; j < 15; j++) {
            double d = (j * 13 + ms * 0.11) % 115;
            rect(g, Math.sin(j * 2.4) * d * 0.65, 15 + d, 3, 4, j % 2 == 0 ? "#ffe3a0" : "#ee914e");
        }
        g.dispose();
    }

    static void feather(Graphics2D src, double x, double y, double ms) {
        Graphics2D g = (Graphics2D)src.create();
        double t = Math.max(0, Math.min(1, ms / 2100.0));
        g.translate(x + Math.sin(t * 8) * 19, y - 15 + t * 103);
        g.rotate(Math.sin(t * 7) * 0.65);
        g.setComposite(AlphaComposite.SrcOver.derive((float)Math.min(1, (1 - t) * 5)));
        poly(g, "#e88c4c", 0, -15, 8, -9, 7, 2, -2, 12, -6, 16, -4, 2, -6, -5);
        poly(g, "#ffe7a7", 0, -13, 4, -7, 3, 2, -4, 12, -2, 0, -3, -5);
        g.setColor(color("#fff0bc"));
        g.drawLine(-5, 16, 2, -10);
        g.dispose();
    }
}
