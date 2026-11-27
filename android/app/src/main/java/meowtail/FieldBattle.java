package meowtail;

import java.util.*;
import java.time.LocalDate;

/** Independent real-time arena. Classic mode remains turn based. */
final class FieldBattle {
    static final int WIDTH=200, HEIGHT=240;
    static final double STEP=.04, RANGE=9, ULT_RANGE=13;
    static final String[] TERRAIN={"#536b43","#b7ced3","#ba946f","#43595b","#8279a0","#8a9290","#96624e"};
    static final String[] STONE={"#35553a","#839bab","#79594b","#263b43","#504665","#485454","#603b39"};
    // Six unique regular skills per breed, followed by its two signature ultimates.
    static final int[][] AI_KITS={
        {0,16,17,18,11,9}, {3,7,16,8,12,13}, {1,10,6,18,14,17},
        {4,19,8,6,18,14}, {9,16,18,19,0,15}, {11,0,8,16,12,17},
        {18,10,15,9,16,1}, {7,3,1,14,12,6}, {2,8,17,13,10,16}
    };
    static final int[] AI_PASSIVES={26,25,24,25,26,25,24,26,25};
    static final String[] AI_ROLES={"Striker","Trickster","Guardian","Trickster","Guardian","Striker","Guardian","Trickster","Striker"};
    static Ability aiUltimate(int breed,int slot){
        if(breed<6)return Game.ultimate(breed,false,slot);
        String[][] names={{"Granite Burst","Mountain Crown"},{"Silver Eclipse","Starfall Fury"},{"Storm Surge","Cyclone Roar"}};
        String[][] colors={{"#bdad93","#b5c8c1"},{"#c8a6f1","#c2a5ff"},{"#f5dc75","#a9dfff"}};
        int[][] elements={{8,8},{4,9},{3,7}};
        return new Ability(names[breed-6][slot],slot==0?600:700,slot==0?150:175,0,colors[breed-6][slot],elements[breed-6][slot]);
    }
    static String role(Fighter f){return f.id==0?"YOU":AI_ROLES[f.cat.getType()];}
    final boolean[][] blocked=new boolean[HEIGHT][WIDTH];
    final ArrayList<int[]> minimapRuns=new ArrayList<>();
    final Fighter[] cats=new Fighter[4];
    final ArrayList<Effect> effects=new ArrayList<>();
    final Random random;
    final Shop shop;
    final int map;
    int target=1, winner=-1;
    boolean ended, paused, settingsOpen, confirmLeave;
    boolean highQuality=true; int hudSize=100; final int[] volumes={80,60,80,90};
    String message="Move closer to an opponent. Use two different skills to unlock ultimates.";
    double time;
    final int[] prev=new int[WIDTH*HEIGHT], queue=new int[WIDTH*HEIGHT];
    static final class Fighter {
        final Cat cat; final int id;
        double x,y,wait,think,goalX,goalY,regen,healCooldown,healRemaining,healCarry; boolean flip;
        int ultimateSlot=6;
        final double[] cd=new double[8];
        Fighter(Cat c,int id,double x,double y){cat=c;this.id=id;this.x=x;this.y=y;goalX=x;goalY=y;wait=id==0?0:2.6+id*.6;}
        boolean alive(){return cat.getHp()>0;}
    }
    static final class Effect {
        final int attacker,target,slot,damage; final Ability skill; final boolean miss; boolean played;
        final double x,y; double age;
        Effect(int a,int b,int slot,Ability skill,int damage,boolean miss,double x,double y){attacker=a;target=b;this.slot=slot;this.skill=skill;this.damage=damage;this.miss=miss;this.x=x;this.y=y;}
    }
    FieldBattle(Cat player,Shop shop,int map,Random random){
        this.shop=shop;this.random=random;this.map=map<0?random.nextInt(Game.MAPS.length):map;
        // Open corridors and protected spawn points; clusters are separated by at least four tiles.
        for(int y=0;y<HEIGHT;y++)for(int x=0;x<WIDTH;x++)blocked[y][x]=x==0||y==0||x==WIDTH-1||y==HEIGHT-1;
        for(int by=8;by<HEIGHT-8;by+=12)for(int bx=8;bx<WIDTH-8;bx+=12){
            int ox=bx+random.nextInt(4),oy=by+random.nextInt(4),w=2+random.nextInt(4),h=2+random.nextInt(3);
            if(Math.abs(ox-WIDTH/2)<14&&Math.abs(oy-HEIGHT/2)<14)continue;
            for(int y=oy;y<oy+h;y++)for(int x=ox;x<ox+w;x++)blocked[y][x]=true;
        }
        // Small landmark obstacles on both flanks of the opening arena.
        for(int y=113;y<116;y++)for(int x=89;x<92;x++)blocked[y][x]=true;
        for(int y=120;y<123;y++)for(int x=109;x<112;x++)blocked[y][x]=true;
        for(int y=1;y<HEIGHT-1;y++)for(int x=WIDTH/2+33;x<WIDTH/2+37;x++)blocked[y][x]=!bridge(y);
        // Precompute a small minimap bitmap as horizontal runs (65 × 78).
        for(int y=0;y<78;y++)for(int x=0;x<65;){if(!blocked[y*HEIGHT/78][x*WIDTH/65]){x++;continue;}int start=x;while(x<65&&blocked[y*HEIGHT/78][x*WIDTH/65])x++;minimapRuns.add(new int[]{start,y,x-start});}
        // Spawn close enough to reach each other quickly while allowing exploration.
        double[][] spawn={{96.5,116.5},{103.5,114.5},{93.5,120.5},{101.5,120.5}};
        cats[0]=new Fighter(player,0,spawn[0][0],spawn[0][1]);
        ArrayList<Integer> types=new ArrayList<>();for(int i=0;i<Game.names.length;i++)if(i!=player.getType())types.add(i);Collections.shuffle(types,random);
        for(int i=1;i<4;i++){
            int type=types.get(i-1); Ability[] a=new Ability[8];
            for(int j=0;j<6;j++)a[j]=Shop.items[AI_KITS[type][j]];
            for(int j=6;j<8;j++)a[j]=aiUltimate(type,j-6);
            cats[i]=new Fighter(new Cat(Game.names[type],type,a,AI_PASSIVES[type]),i,spawn[i][0],spawn[i][1]);
            cats[i].ultimateSlot=6+random.nextInt(2);
        }
    }
    boolean open(double x,double y){return x>=1&&x<WIDTH-1&&y>=1&&y<HEIGHT-1&&!blocked[(int)y][(int)x];}
    boolean fits(double x,double y){return open(x-.27,y-.27)&&open(x+.27,y-.27)&&open(x-.27,y+.27)&&open(x+.27,y+.27);}
    boolean sight(Fighter a,Fighter b){double d=dist(a,b);int n=Math.max(1,(int)Math.ceil(d*4));for(int i=1;i<n;i++){double q=i/(double)n;if(!open(a.x+(b.x-a.x)*q,a.y+(b.y-a.y)*q))return false;}return true;}
    double dist(Fighter a,Fighter b){return Math.hypot(a.x-b.x,a.y-b.y);}
    int nearest(Fighter a){int k=-1;double d=Double.MAX_VALUE;for(Fighter b:cats)if(b!=a&&b.alive()&&dist(a,b)<d){d=dist(a,b);k=b.id;}return k;}
    void move(Fighter a,double dx,double dy,double step){if(!a.alive())return;double d=Math.hypot(dx,dy);if(d<.001)return;dx*=step/Math.max(1,d);dy*=step/Math.max(1,d);if(fits(a.x+dx,a.y)&&clearOfCats(a,a.x+dx,a.y))a.x+=dx;if(fits(a.x,a.y+dy)&&clearOfCats(a,a.x,a.y+dy))a.y+=dy;if(Math.abs(dx)>.001)a.flip=dx<0;}
    boolean clearOfCats(Fighter a,double x,double y){for(Fighter b:cats)if(b!=null&&b!=a&&b.alive()&&Math.hypot(x-b.x,y-b.y)<.8)return false;return true;}
    boolean ready(Fighter a,int i){return a.alive()&&i>=0&&i<8&&a.cd[i]<=0&&a.cat.getMana()>=a.cat.getSkill(i).getMana()&&(i<6||a.cat.isActivated()&&i==a.ultimateSlot&&a.cat.getUsedUlts()==0);}
    // All bots make their own target and skill decisions; no player-only targeting.
    int aiTarget(Fighter a){
        int best=-1;double score=Double.POSITIVE_INFINITY;String role=role(a);
        for(Fighter b:cats)if(b!=a&&b.alive()){
            double d=dist(a,b),hp=b.cat.getHp()/(double)b.cat.getMaxHp();
            double value=d+(d>ULT_RANGE+2||sight(a,b)?0:3);
            if(role.equals("Striker"))value+=hp*5;
            else if(role.equals("Trickster"))value+=hp*3+(b.wait<.4?2:0);
            else value-=b.cat.getMaxHp()/1600.0;
            if(value<score){score=value;best=b.id;}
        }
        return best;
    }
    int aiSkill(Fighter a,Fighter b){
        if(a.wait>0||!sight(a,b))return -1;
        int best=-1;double score=-1e9,d=dist(a,b);String role=role(a);
        for(int j=0;j<8;j++)if(ready(a,j)&&d<=(j<6?RANGE:ULT_RANGE)){
            Ability skill=a.cat.getSkill(j);double value=skill.getDamage();
            if(role.equals("Guardian"))value-=skill.getMana()*1.6;
            else if(role.equals("Trickster"))value-=skill.getMana()*1.15+(j<6?skill.getCooldown()*20:0);
            else value-=skill.getMana()*.45;
            if(j>=6)value+=250;
            else if(!a.cat.isActivated()&&(a.cat.getCombo()&(1<<j))==0)value+=110;
            if(skill.getDamage()>=b.cat.getHp())value+=500-skill.getMana();
            if(value>score){score=value;best=j;}
        }
        return best;
    }
    void selectNext(){for(int i=1;i<=3;i++){int k=1+(target-1+i)%3;if(cats[k].alive()){target=k;return;}}}
    void select(int i){if(i>0&&i<4&&cats[i].alive())target=i;}
    void recover(){if(!ended&&!paused&&startRegen(cats[0]))message="Regen active.";}
    boolean startRegen(Fighter f){if(ended||paused||!f.alive()||f.healCooldown>0||f.cat.getHp()>=f.cat.getMaxHp())return false;f.healCooldown=25;f.healRemaining=3;f.healCarry=0;return true;}
    boolean river(int x,int y){return x>=WIDTH/2+33&&x<WIDTH/2+37&&y>0&&y<HEIGHT-1;}
    boolean bridge(int y){return y%60>=25&&y%60<=30;}

    boolean use(int slot){if(ended||paused)return false;Fighter a=cats[0];if(!cats[target].alive())selectNext();if(!ready(a,slot)){message="Skill not ready: check cooldown, mana and combo.";return false;}if(a.wait>0)return false;Fighter b=cats[target];if(!b.alive())return false;if(dist(a,b)>(slot<6?RANGE:ULT_RANGE)){message="Target is out of range.";return false;}if(!sight(a,b)){message="An obstacle blocks the attack.";return false;}return attack(a,b,slot);}
    boolean attack(Fighter a,Fighter b,int slot){
        if(ended||a==b||!b.alive()||!ready(a,slot)||a.wait>0||dist(a,b)>(slot<6?RANGE:ULT_RANGE)||!sight(a,b))return false;
        Ability skill=a.cat.getSkill(slot);a.cat.spend(slot);a.cd[slot]=slot<6?skill.getCooldown()*2.5:999;a.wait=a.id==0?(slot<6?.75:1.2):(slot<6?2.6:3.3);
        boolean miss=b.cat.getType()==1&&b.cat.breedPassiveUsed()&&random.nextInt(100)<35;
        int damage=miss?0:b.cat.hit(skill.getDamage());
        if(slot<6&&b.alive()&&random.nextInt(100)<20&&!(b.cat.getType()==1&&b.cat.breedPassiveUsed()&&random.nextInt(100)<35))damage+=b.cat.hit(skill.getDamage());
        if(!b.alive()&&b.cat.getPassive()==Shop.PHOENIX&&!b.cat.passiveUsed()){b.cat.usePassive();b.cat.heal(Shop.REVIVE_HP);}
        if(b.alive()&&b.cat.getHp()*2<=b.cat.getMaxHp()){
            if(!b.cat.breedPassiveUsed()){b.cat.useBreedPassive();b.cat.heal(Game.breedHeal[b.cat.getType()]);b.cat.recover(Game.breedMana[b.cat.getType()]);}
            if(b.cat.getPassive()!=Shop.PHOENIX&&!b.cat.passiveUsed()){b.cat.usePassive();b.cat.heal(Game.passiveHeal(b.cat.getPassive()));b.cat.recover(Game.passiveMana(b.cat.getPassive()));}
        }
        if(effects.size()>=24)effects.remove(0);effects.add(new Effect(a.id,b.id,slot,skill,damage,miss,b.x,b.y));
        if(a.id==0||b.id==0)message=a.cat.getName()+": "+skill.getName()+(miss&&damage==0?" · MISS":" · "+damage+" DMG");
        finishIfNeeded();return true;
    }
    void finishIfNeeded(){if(ended)return;int alive=0,last=-1;for(Fighter f:cats)if(f.alive()){alive++;last=f.id;}if(alive<=1||!cats[0].alive()){
        ended=true;winner=alive==1?last:-1;message=cats[0].alive()?"Victory! Last cat standing.":"Defeat. Your cat is out.";
        shop.recordDay(LocalDate.now().toEpochDay());shop.recordResult(winner==0);if(winner==0)shop.reward(300);
    }}
    void tick(double dx,double dy){if(paused||ended)return;time+=STEP;effects.removeIf(e->{e.age+=STEP;return e.age>=1.15;});
        for(Fighter f:cats){if(!f.alive())continue;f.wait=Math.max(0,f.wait-STEP);for(int i=0;i<8;i++)f.cd[i]=Math.max(0,f.cd[i]-STEP);f.healCooldown=Math.max(0,f.healCooldown-STEP);if(f.healRemaining>0){double dt=Math.min(STEP,f.healRemaining);f.healRemaining=Math.max(0,f.healRemaining-dt);f.healCarry+=f.cat.getMaxHp()*.18*dt/3;int heal=(int)(f.healCarry+1e-8);f.cat.heal(heal);f.healCarry-=heal;}f.regen+=STEP;if(f.regen>=1){f.regen-=1;f.cat.recover(8);}}
        move(cats[0],dx,dy,6*STEP);
        for(int i=1;i<4&&!ended;i++){
            Fighter f=cats[i];if(!f.alive())continue;if(f.cat.getHp()<f.cat.getMaxHp()*.55)startRegen(f);int t=aiTarget(f);if(t<0)continue;Fighter b=cats[t];
            if(f.wait<=0&&dist(f,b)<=ULT_RANGE&&sight(f,b)){
                int slot=aiSkill(f,b);
                if(slot>=0){attack(f,b,slot);continue;}

            }
            if(dist(f,b)>RANGE*.64||!sight(f,b)){
                if(sight(f,b)){move(f,b.x-f.x,b.y-f.y,4.0*STEP);}
                else{f.think-=STEP;if(f.think<=0||Math.hypot(f.x-f.goalX,f.y-f.goalY)<.25){nextStep(f,b);f.think=.6;}move(f,f.goalX-f.x,f.goalY-f.y,4.0*STEP);}
            }
        }
        if(!cats[target].alive())selectNext();
    }
    void nextStep(Fighter a,Fighter b){
        int start=(int)a.y*WIDTH+(int)a.x,end=(int)b.y*WIDTH+(int)b.x;Arrays.fill(prev,-1);int head=0,tail=0;queue[tail++]=start;prev[start]=start;
        while(head<tail&&prev[end]<0){int p=queue[head++],x=p%WIDTH,y=p/WIDTH;for(int j=0;j<4;j++){int q=p+(j==0?-1:j==1?1:j==2?-WIDTH:WIDTH);if(q<0||q>=prev.length||j==0&&x==0||j==1&&x==WIDTH-1||prev[q]>=0||blocked[q/WIDTH][q%WIDTH])continue;prev[q]=p;queue[tail++]=q;}}
        if(prev[end]<0){a.goalX=a.x;a.goalY=a.y;return;}int p=end;while(prev[p]!=start&&p!=start)p=prev[p];a.goalX=p%WIDTH+.5;a.goalY=p/WIDTH+.5;
    }
    double cameraX(){return Math.max(0,Math.min(WIDTH-32,cats[0].x-16));}
    double cameraY(){return Math.max(0,Math.min(HEIGHT-18,cats[0].y-9));}
}
