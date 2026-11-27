package meowtail;

import java.util.*;
import static java.lang.Math.*;

public class Game {
    public static final String[] names = {"Mochi", "Midnight", "Snowball", "Matcha", "Biscuit", "Yuzu", "Ash", "Luna", "Storm"};
    public static final String[] levels = {"Kitten", "Mamma Cat", "Street Cat", "Evil Larry"};
    public static final int[] MAX_HP={2200,2100,2600,2300,2400,2000,2800,2150,2250,4200};
    public static final int[] MAX_MP={550,650,520,620,580,720,500,750,680,900};
    public static final String[] MAPS={"Green Isles","Snow Peaks","Sunset Canyon","Moonlit Forest","Crystal Cavern","Rooftop Alley","Ember Valley"};
    public static final String[] MODES={"Classic","Survival","Boss Rush","Local Versus","Battlefield"};
    public static final String[] MODE_INFO={"Original one-on-one duel","Endless waves with partial recovery","Three champion battles, ending with Evil Larry","Two players, one device","Four cats · 200 × 240 top-down arena"};
    public static final String[] BOSS_NAMES={"Storm King","Moon Guardian","Evil Larry"};
    private int arena, mode, stage=1;
    private Map<String,String> seriesSetup;
    private boolean canAdvance(){return result.equals("win")&&(mode==1||mode==2&&stage<3);}
    private Ability[] championSkills(int wave){
        if(wave>=3)return bossSkills();
        return wave==1?new Ability[]{new Ability("Thunder Crown",380,60,0,"#f5dc75"),new Ability("Storm Claw",410,75,0,"#f5dc75"),new Ability("Wind Burst",310,45,0,"#b9e9ff"),new Ability("Thunder Paw",340,55,0,"#ffdc76"),new Ability("Cloud Roar",420,80,0,"#d5e8e3"),new Ability("Sky Rush",450,90,0,"#81b7db"),new Ability("Thunder Sun",650,150,0,"#ffdc76"),new Ability("Tempest Roar",720,175,0,"#b9e9ff")}:
          new Ability[]{new Ability("Moon Claw",400,65,0,"#df96e9"),new Ability("Shadow Paw",430,75,0,"#9d8ddc"),new Ability("Frost Crown",380,55,0,"#b9e9ff"),new Ability("Lunar Swipe",350,50,0,"#df96e9"),new Ability("Void Pounce",460,90,0,"#9d8ddc"),new Ability("Moon Rush",500,100,0,"#df96e9"),new Ability("Nightmare Stare",680,150,0,"#df96e9"),new Ability("Moonlit Fury",760,175,0,"#df96e9")};
    }
    private void begin(Map<String,String> m){
        mode=num(m,"mode",0,0,3); stage=1; seriesSetup=new HashMap<>(m); start(seriesSetup);
    }
    private void advance(){
        if(!canAdvance())throw new IllegalArgumentException("No next battle available.");
        int hp=player.getHp(),mp=player.getMana(); stage++; start(seriesSetup);
        if(mode==1){player.hit(player.getMaxHp()-Math.min(player.getMaxHp(),hp+player.getMaxHp()*15/100));player.spendManaTo(Math.min(player.getMaxMana(),mp+player.getMaxMana()*25/100));}
        log("Battle", "Wave "+stage+" begins.");
    }
    static Ability[] bossSkills(){return new Ability[]{new Ability("Titan Paw",420,55,0,"#e58196"),new Ability("Void Claw",520,80,0,"#9d8ddc"),new Ability("Thunder Stomp",470,70,0,"#f5dc75"),new Ability("Iron Slam",380,45,0,"#b5c8c1"),new Ability("Dread Roar",560,95,0,"#d5a1ef"),new Ability("Obsidian Rush",610,120,0,"#e58196"),ultimate(0,true,0),ultimate(0,true,1)};}
    public static final String[] passiveNames = {"Second Wind", "Midnight", "Snow Coat", "Fresh Leaves", "Lucky Nap", "Sunny Side", "Ash Guard", "Moon Purr", "Storm Charge", "Titan Heart"};
    public static final String[] passiveInfo = {"At 50% HP or below: recover 80 HP.", "At 50% HP or below: a moon rises and attacks against Midnight have a 35% chance to miss.", "At 50% HP or below: recover 100 HP.", "At 50% HP or below: recover 80 MP.", "At 50% HP or below: recover 50 HP and 40 MP.", "At 50% HP or below: recover 90 MP.", "At 50% HP or below: recover 120 HP.", "At 50% HP or below: recover 60 HP and 60 MP.", "At 50% HP or below: recover 110 MP.", "At half HP: recover 300 HP and 100 MP."};
    static final String FREE_PASSIVE = "Purr Power";
    static final String FREE_PASSIVE_INFO = "At half HP or below: recover 40 HP and 40 MP once.";
    static final int[] breedHeal = {80, 0, 100, 0, 50, 0, 120, 60, 0, 300};
    static final int[] breedMana = {0, 0, 0, 80, 40, 90, 0, 60, 110, 100};

    static int passiveHeal(int id) {
        return id == -1 ? 40 : id == 24 ? 150 : id == 26 ? 100 : 0;
    }

    static int passiveMana(int id) {
        return id == -1 ? 40 : id == 25 ? 150 : id == 26 ? 100 : 0;
    }
    private final Shop shop;
    private final Bot bot = new Bot();
    private final Random random;
    private Cat player;
    private Cat enemy;
    private int round = 1;
    private int difficulty = 0;
    private int turn = 0;
    private int damageDealt;
    private int damageReceived;
    private int reward;
    private String result = "";
    private String speech = "";
    private String lastSpeech = "";
    private final List<Object> chat = new ArrayList<>();
    private Map<String, Object> event;
    private Map<String, String> previous;

    public Game(Shop shop) {
        this(shop, new Random());
    }

    Game(Shop shop, Random random) {
        this.shop = shop;
        this.random = random;
    }

    static String skillKey(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }

    static boolean reservedSkillName(String name) {
        String key = skillKey(name);
        for (int i = 0; i < Shop.items.length; i++) {
            if (!Shop.isSkill(i) && skillKey(Shop.items[i].getName()).equals(key)) return true;
        }
        for (int i = 0; i < names.length; i++) for (int j = 0; j < 2; j++) {
            if (skillKey(ultimate(i, false, j).getName()).equals(key) || skillKey(ultimate(i, true, j).getName()).equals(key)) return true;
        }
        for (String passive : passiveNames) if (skillKey(passive).equals(key)) return true;
        return skillKey(FREE_PASSIVE).equals(key);
    }

    private int num(Map<String, String> m, String key, int def, int low, int high) {
        try {
            return max(low, min(high, Integer.parseInt(m.getOrDefault(key, "" + def))));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid " + key + ".");
        }
    }

    private String name(String s, String fallback) {
        s = s == null ? "" : s.trim();
        if (s.length() > 24) s = s.substring(0, 24);
        return s.isEmpty() ? fallback : s;
    }

    private Ability pick(Map<String, String> m, String key, boolean isPlayer, int def) {
        int id = num(m, key, def, -1, Shop.items.length - 1);
        if (id < 0) {
            String custom = name(m.get(key + "name"), "Custom Paw");
            if (reservedSkillName(custom)) throw new IllegalArgumentException("That name belongs to an ultimate or passive.");
            return new Ability(custom, num(m, key + "damage", 300, 1, 2000), num(m, key + "mana", 60, 1, 500), 0, "#e6d4a3", 0);
        }
        if (!Shop.isSkill(id)) throw new IllegalArgumentException("Equip ultimates in ultimate slots only.");
        if (isPlayer && !shop.owns(id)) throw new IllegalArgumentException("Unlock that ability first.");
        return Shop.items[id];
    }

    static int signature(int type) {
        return switch (type) {
            case 6 -> 0;
            case 7 -> 1;
            case 8 -> 5;
            default -> type;
        };
    }

    static Ability ultimate(int type, boolean boss, int slot) {
        type = signature(type);
        String[][] names = {{"Meteor Meow", "Inferno Paws"}, {"Nightmare Stare", "Moonlit Fury"}, {"Blizzard Paws", "Frozen Crown"}, {"Forest Spirit", "Verdant Roar"}, {"Golden Claw", "Honey Crown"}, {"Solar Scratch", "Thunder Sun"}};
        String[] colors = {"#ffbd70", "#df96e9", "#b9e9ff", "#a4dc83", "#f4d186", "#ffdc76"};
        return new Ability(boss ? (slot == 0 ? "Cataclysm Gaze" : "Larry\'s Last Roar") : names[type][slot], boss ? (slot == 0 ? 750 : 850) : (slot == 0 ? 600 : 700), slot == 0 ? 150 : 175, 0, boss ? "#e58196" : colors[type]);
    }

    private Ability pickUlt(Map<String, String> m, String key, boolean isPlayer, int type, boolean boss, int slot) {
        int id = num(m, key, -1, -1, Shop.items.length - 1);
        if (id < 0) return ultimate(type, boss, slot);
        if (!Shop.isUltimate(id) || isPlayer && !shop.owns(id)) throw new IllegalArgumentException("Unlock a valid ultimate first.");
        return Shop.items[id];
    }

    private int pickPassive(Map<String, String> m, String prefix, boolean isPlayer, int type) {
        int id = num(m, prefix + "passiveId", -1, -1, Shop.items.length - 1);
        if (id < 0) return -1;
        if (id < Shop.ULT_END || isPlayer && !shop.owns(id)) throw new IllegalArgumentException("Unlock a valid passive first.");
        return id;
    }

    private Ability[] loadout(Map<String, String> m, String prefix, boolean isPlayer, int type, boolean boss) {
        Ability[] a = new Ability[8];
        Set<String> used = new HashSet<>();
        for (int i = 0; i < 6; i++) {
            a[i] = pick(m, prefix + (i + 1), isPlayer, Shop.starters[i]);
            if (!used.add(skillKey(a[i].getName()))) throw new IllegalArgumentException("Choose six different skills.");
        }
        for (int i = 0; i < 2; i++) {
            a[i + 6] = pickUlt(m, prefix + "ult" + (i + 1), isPlayer, type, boss, i);
            if (!used.add(skillKey(a[i + 6].getName()))) throw new IllegalArgumentException("Choose two different ultimates.");
        }
        return a;
    }

    Cat battlefieldPlayer(Map<String,String> m) {
        int p=num(m,"pcat",0,0,names.length-1);
        if(!shop.ownsCat(p))throw new IllegalArgumentException("Unlock that cat first.");
        Cat c=new Cat(name(m.get("pname"),names[p]),p,loadout(m,"p",true,p,false),pickPassive(m,"p",true,p));
        c.setSkin(shop.skin());return c;
    }

    private void start(Map<String, String> m) {
        difficulty = num(m, "difficulty", 0, 0, 3);
        int selected=num(m,"arena",-1,-1,MAPS.length-1);
        arena=selected<0?random.nextInt(MAPS.length):selected;
        if(mode==1)difficulty=stage%5==0?3:Math.min(2,(stage-1)/2);
        if(mode==2)difficulty=stage==3?3:2;
        if(mode==3)difficulty=0;
        int p = num(m, "pcat", 0, 0, names.length - 1);
        int e = num(m, "ecat", 1, 0, names.length - 1);
        if (!shop.ownsCat(p)) throw new IllegalArgumentException("Unlock that cat first.");
        boolean auto = mode!=3 && (mode==1||mode==2||"true".equals(m.get("auto")));
        Map<String, String> setup = new HashMap<>(m);
        if (auto) {
            e = random.nextInt(names.length);
            setup.put("ecat", "" + e);
            setup.put("ename", names[e]);
            ArrayList<Integer> pool = new ArrayList<>();
            if (difficulty == 0) {
                for (int id : Shop.starters) pool.add(id);
            } else {
                for (int i = 0; i < Shop.NORMAL_END; i++) if (Shop.isSkill(i)) pool.add(i);
            }
            Collections.shuffle(pool, random);
            for (int i = 0; i < 6; i++) setup.put("e" + (i + 1), "" + pool.get(i));
            setup.put("eult1", "-1");
            setup.put("eult2", "-1");
            setup.put("epassiveId", "-1");
        }
        Ability[] playerSkills = loadout(setup, "p", true, p, false);
        if(mode==2&&stage<3)e=stage==1?8:7;
        Ability[] enemySkills = mode==2?championSkills(stage):difficulty==3 ? bossSkills() : loadout(setup, "e", false, e, false);
        int pp = pickPassive(setup, "p", true, p);
        int ep = pickPassive(setup, "e", false, e);
        player = new Cat(name(setup.get("pname"), names[p]), p, playerSkills, pp);
        player.setSkin(shop.skin());
        enemy = difficulty==3 ? new Cat("Evil Larry",9,enemySkills,-1) : new Cat(mode==2?BOSS_NAMES[stage-1]:name(setup.get("ename"), names[e]), e, enemySkills, ep);
        previous = setup;
        previous.put("auto", "false");
        round = 1;
        turn = 0;
        damageDealt = damageReceived = reward = 0;
        result = "";
        chat.clear();
        lastSpeech = "";
        event = null;
        log("Battle", "The duel begins.");
        say(lines("Ready? Let\'s play!", "Show me your best paw!", "You dare challenge me, little furball?"));
    }

    private String[] lines(String a, String b, String c) {
        return new String[]{difficulty == 0 ? a : difficulty < 3 ? b : c};
    }

    private void log(String who, String text) {
        chat.add(Data.obj("round", round, "who", who, "text", text));
    }

    private void say(String... options) {
        String s = options[random.nextInt(options.length)];
        if (s.equals(lastSpeech) && options.length > 1) s = options[(Arrays.asList(options).indexOf(s) + 1) % options.length];
        speech = lastSpeech = mode==3 ? "Local Versus" : s;
        if(mode!=3)log(enemy.getName(), s);
    }

    static String passiveName(int id) {
        return id < 0 ? FREE_PASSIVE : id < passiveNames.length ? passiveNames[id] : Shop.items[id].getName();
    }

    private boolean nightActive(Cat c) {
        return c.getType() == 1 && c.breedPassiveUsed();
    }

    private boolean nightMiss(Cat c) {
        return nightActive(c) && random.nextInt(100) < 35;
    }

    private void passive(Cat c) {
        if (c.getHp() == 0 || c.getHp() > c.getMaxHp()/2) return;
        if (!c.breedPassiveUsed()) {
            int type = c.getType();
            c.useBreedPassive();
            if (type == 1) {
                log(c.getName(), "Midnight: the moon rises and the battlefield grows dark.");
                log("Battle", c.getName() + " gains a 35% dodge chance in the darkness.");
            } else {
                int h = c.heal(breedHeal[type]);
                int m = c.recover(breedMana[type]);
                log(c.getName(), passiveNames[type] + ": +" + h + " HP, +" + m + " MP.");
            }
        }
        if (c.getPassive() == Shop.PHOENIX || c.passiveUsed()) return;
        int id = c.getPassive();
        c.usePassive();
        int h = c.heal(passiveHeal(id));
        int m = c.recover(passiveMana(id));
        log(c.getName(), passiveName(id) + ": +" + h + " HP, +" + m + " MP.");
    }

    private void finish(String r) {
        if (!result.isEmpty()) return;
        result = r;
        turn = 2;
        reward = mode==3?0:r.equals("win") ? new int[]{50, 150, 300, 500}[difficulty] : r.equals("lose") ? 20 : 0;
        if(mode!=3){
        if(mode==2&&stage==3&&r.equals("win"))reward+=500;
        shop.reward(reward);
        int bonusReward=shop.recordResult(r.equals("win"));
        if(!r.equals("run"))shop.recordDay(java.time.LocalDate.now().toEpochDay());
        if(bonusReward>0)log("Battle", "Win streak bonus earned!");
        }
        if (r.equals("win")) say(lines("Good game! I need a nap.", "Well done, little champion.", "Impossible... I demand a nap!")); else if (r.equals("lose")) say(lines("Yay! Good game!", "Practice makes purrfect.", "Behold. The superior floof.")); else say(lines("See you next time!", "Rest up, little one.", "Leaving already?"));
        log("Battle", r.equals("win") ? player.getName() + " wins!" : r.equals("lose") ? enemy.getName() + " wins!" : player.getName() + " ran away.");
    }

    private void attack(int side, int move) {
        Cat a = side == 0 ? player : enemy;
        Cat b = side == 0 ? enemy : player;
        if (!a.canUse(move)) throw new IllegalArgumentException(move >= 0 && move < Cat.SKILLS && a.getCooldown(move) > 0 ? "Skill is on cooldown for " + a.getCooldown(move) + " round(s)." : "Ability unavailable. Recover mana or use another skill.");
        if (move == Cat.RECOVER) {
            a.advanceCooldowns();
            int n = a.recover(100);
            log(a.getName(), "Recovered " + n + " MP.");
            event = Data.obj("side", side, "name", "Recover", "damage", 0, "cost", 0, "color", "#81b7db", "ultimate", false, "recover", n);
        } else {
            Ability skill = a.getSkill(move);
            String combo = move >= Cat.FIRST_ULT ? a.comboName() : "";
            List<Object> comboSkills = new ArrayList<>();
            if (move >= Cat.FIRST_ULT) for (int i = 0; i < Cat.SKILLS; i++) {
                if ((a.getCombo() & (1 << i)) != 0) comboSkills.add(skill(a.getSkill(i)));
            }
            a.spend(move);
            boolean firstMiss = nightMiss(b);
            boolean doubleSkill = false;
            boolean bonusMiss = false;
            int first = firstMiss ? 0 : b.hit(skill.getDamage());
            doubleSkill = move < Cat.FIRST_ULT && b.getHp() > 0 && random.nextInt(100) < 20;
            int bonus = 0;
            log(a.getName(), "Used " + skill.getName() + " (" + skill.getMana() + " MP).");
            if (!combo.isEmpty()) log(a.getName(), combo + " = " + skill.getName() + "!");
            if (firstMiss) log("Battle", b.getName() + " vanished into the darkness. The attack missed.");
            else log("Battle", first + " damage to " + b.getName() + ".");
            if (doubleSkill) {
                bonusMiss = nightMiss(b);
                if (bonusMiss) log(a.getName(), "Double skill! " + skill.getName() + " repeats, but misses in the darkness.");
                else {
                    bonus = b.hit(skill.getDamage());
                    log(a.getName(), "Double skill! " + skill.getName() + " repeats for " + bonus + " damage.");
                }
            }
            int d = first + bonus;
            if (side == 0) damageDealt += d; else damageReceived += d;
            boolean revived = b.getHp() == 0 && b.getPassive() == Shop.PHOENIX && !b.passiveUsed();
            if (revived) {
                b.usePassive();
                b.heal(Shop.REVIVE_HP);
                log(b.getName(), "Phoenix! Returned with " + Shop.REVIVE_HP + " HP.");
            } else passive(b);
            event = Data.obj("side", side, "name", skill.getName(), "damage", d, "cost", skill.getMana(), "color", skill.getColor(), "ultimate", move >= 6, "element", skill.getElement(), "revived", revived, "firstDamage", first, "bonusDamage", bonus, "combo", combo, "comboSkills", comboSkills, "missed", firstMiss || bonusMiss, "firstMissed", firstMiss, "bonusMissed", bonusMiss, "doubleSkill", doubleSkill);
            if (b.getHp() == 0) {
                finish(side == 0 ? "win" : "lose");
                return;
            }
            if (revived) {
                say(side == 0 ? lines("Phoenix! I get another chance!", "My spirit rises again.", "Larry has returned!") : lines("Wow, another life!", "A second chance, little cat.", "A Phoenix? Fine. Round two."));
            } else if (side == 0) {
                if (enemy.getHp() <= 100) say(lines("Meow... I barely have any HP left!", "My little paws can hardly stand.", "Meow... Larry is down to his last paw!")); else if (enemy.getHp() <= 400) say(lines("My paws are tired!", "I must stay focused.", "My nine lives are not looking good.")); else if (move >= 6 || d >= 500) say(lines("Whoa, big paw!", "That was impressive.", "WHAT was in your cat food?!")); else if (enemy.getHp() <= 1000) say(lines("You\'re pretty good!", "Time to get serious.", "Now you have my attention.")); else if (skill.getName().equals("Frost Paw")) say(lines("Brrr!", "Chilly, isn\'t it?", "My whiskers are freezing.")); else say(lines("Nice move!", "Keep it up.", "Not bad, furball. Not bad."));
            } else if (player.getHp() <= 100) say(lines("Meow! You barely have any HP left!", "Careful, little cat. You are nearly out of HP.", "One little meow left, furball.")); else if (player.getHp() <= 400) say(lines("Almost there!", "One more good move.", "One more paw, perhaps."));
        }
        if (side == 0) turn = 1; else {
            turn = 0;
            round++;
        }
    }

    public synchronized Map<String, Object> handle(Map<String, String> m) {
        String action = m.getOrDefault("action", "state");
        event = null;
        switch (action) {
        case "state":
            break;

        case "cheat":
            shop.reward(5000);
            break;

        case "buy":
            shop.buy(num(m, "id", 0, 0, Shop.items.length - 1));
            break;

        case "start":
            begin(m);
            break;

        case "next":
            advance();
            break;

        case "rematch":
            if (previous == null || result.isEmpty()) throw new IllegalArgumentException("No finished battle.");
            if(mode==1||mode==2)begin(seriesSetup);else start(previous);
            break;

        case "move":
            int actor=mode==3?turn:0;
            if(actor>1)throw new IllegalArgumentException("Battle finished.");
            require(actor);
            if ("9".equals(m.get("move"))) throw new IllegalArgumentException("Ultimate unlocks automatically.");
            attack(actor, num(m, "move", 0, 0, 8));
            break;

        case "enemy":
            if(mode==3)throw new IllegalArgumentException("Player 2 controls this turn.");
            require(1);
            attack(1, bot.choose(enemy, player, difficulty));
            break;

        case "taunt":
            require(1);
            if (enemy.getHp() <= 100) say(lines("Meow... one last paw!", "I can still do this, meow.", "Larry refuses to give up, meow!")); else say(lines("My turn!", "Watch this closely.", "Observe the art of the paw."));
            break;

        case "run":
            require(mode==3?turn:0);
            if(turn>1)throw new IllegalArgumentException("Battle finished.");
            finish(mode==3?(turn==0?"lose":"win"):"run");
            break;

        default:
            throw new IllegalArgumentException("Unknown action.");

        }
        return state();
    }

    private void require(int t) {
        if (player == null || turn != t || !result.isEmpty()) throw new IllegalArgumentException("Not your turn.");
    }

    private Map<String, Object> skill(Ability a) {
        return Data.obj("name", a.getName(), "damage", a.getDamage(), "mana", a.getMana(), "color", a.getColor(), "price", a.getPrice(), "element", a.getElement(), "cooldown", a.getCooldown());
    }

    private Map<String, Object> cat(Cat c) {
        List<Object> skills = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            Map<String, Object> entry = skill(c.getSkill(i));
            entry.put("remainingCooldown", c.getCooldown(i));
            skills.add(entry);
        }
        return Data.obj("name", c.getName(), "type", c.getType(), "hp", c.getHp(), "mana", c.getMana(), "maxHp",c.getMaxHp(),"maxMana",c.getMaxMana(),"skin",c.getSkin(), "skills", skills, "charge", c.getCharge(), "combo", c.comboName(), "activated", c.isActivated(), "usedUlts", c.getUsedUlts(), "passive", passiveName(c.getPassive()), "passiveUsed", c.passiveUsed(), "breedPassive", passiveNames[c.getType()], "breedPassiveUsed", c.breedPassiveUsed(), "nightActive", nightActive(c));
    }

    private Map<String, Object> state() {
        List<Object> list = new ArrayList<>();
        for (int i = 0; i < Shop.items.length; i++) {
            Map<String, Object> s = skill(Shop.items[i]);
            s.put("owned", shop.owns(i));
            s.put("id", i);
            list.add(s);
        }
        Map<String, Object> s = Data.obj("coins", shop.getCoins(),"streak",shop.streak(),"days",shop.days(), "items", list, "battle", player != null);
        if (player != null) s.putAll(Data.obj("player", cat(player), "enemy", cat(enemy), "difficulty", difficulty,"arena",arena,"mode",mode,"stage",stage,"canAdvance",canAdvance(), "round", round, "turn", turn, "result", result, "reward", reward, "damageDealt", damageDealt, "damageReceived", damageReceived, "speech", speech, "chat", new ArrayList<>(chat), "event", event));
        return s;
    }
}
