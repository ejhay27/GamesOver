package meowtail;

import java.nio.file.*;
import java.io.*;
import java.util.*;

public class Shop {
    public static final Ability[] items = {new Ability("Flame Paw", 250, 40, 0, "#ffb965"), new Ability("Frost Paw", 280, 45, 0, "#b9e9ff"), new Ability("Thunder Meow", 350, 65, 150, "#f5dc75"), new Ability("Shadow Pounce", 400, 80, 250, "#d5a1ef"), new Ability("Leaf Storm", 450, 100, 350, "#a4dc83"), new Ability("Meteor Meow", 600, 150, 500, "#f6ae81"), new Ability("Bubble Paw", 200, 25, 100, "#82d8e0"), new Ability("Moon Claw", 320, 50, 180, "#b6b8ed"), new Ability("Wind Whisker", 300, 40, 220, "#c0ead0"), new Ability("Honey Swipe", 380, 70, 280, "#e8b45e"), new Ability("Crystal Scratch", 420, 85, 320, "#aed4ff"), new Ability("Solar Flare", 500, 110, 420, "#ffcc64"), new Ability("Star Pounce", 550, 125, 450, "#c2a5ff"), new Ability("Comet Claw", 650, 165, 650, "#ef9eae"), new Ability("Aurora Paw", 580, 130, 550, "#8ee5cf"), new Ability("Royal Scratch", 700, 190, 750, "#e4d09a"), new Ability("Quick Paw", 140, 15, 0, "#e5d3a7"), new Ability("Cloud Swipe", 180, 25, 0, "#d5e8e3"), new Ability("Pebble Claw", 210, 30, 0, "#bdad93"), new Ability("Petal Pounce", 230, 35, 0, "#edb3cc"), new Ability("Nova Scratch", 800, 180, 900, "#f5a97f"), new Ability("Lunar Eclipse", 850, 200, 1100, "#c8a6f1"), new Ability("Tempest Roar", 780, 160, 850, "#a9dfff"), new Ability("Royal Eclipse", 900, 220, 1300, "#e9d198"), new Ability("Iron Whiskers", 0, 0, 350, "#b5c8c1"), new Ability("Deep Breath", 0, 0, 300, "#a8c8e5"), new Ability("Nine Lives", 0, 0, 600, "#e9c18a"), new Ability("Phoenix", 0, 0, 1200, "#ffae67")};
    public static final int NORMAL_END = 20;
    public static final int ULT_END = 24;
    public static final int PHOENIX = 27;
    public static final int REVIVE_HP = 500;
    public static final int[] starters = {0, 1, 16, 17, 18, 19};

    public static boolean isSkill(int id) {
        return id >= 0 && id < NORMAL_END && id != 5;
    }

    public static boolean isUltimate(int id) {
        return id == 5 || id >= NORMAL_END && id < ULT_END;
    }

    public static String category(int id) {
        return isSkill(id) ? "Skills" : isUltimate(id) ? "Ultimates" : "Passives";
    }

    public static String passiveInfo(int id) {
        return switch (id) {
        case 24 -> "Below 50% HP: recover 150 HP.";
        case 25 -> "Below 50% HP: recover 150 MP.";
        case 26 -> "Below 50% HP: recover 100 HP and 100 MP.";
        case PHOENIX -> "Once per match: revive with 500 HP when defeated.";
        default -> "";
        };
    }
    public static final int[] catPrices = {0, 0, 0, 0, 0, 0, 350, 650, 900};
    private final boolean[] ownedCats = new boolean[catPrices.length];
    private final Path file;
    public static final String[] SKINS = {"Original", "Dog", "Lion", "Leopard", "Dragon"};
    public static final int[] SKIN_PRICES = {0, 400, 800, 1100, 0};
    private final boolean[] skins = {true,false,false,false,false};
    private int skin, streak, days;
    private long lastDay = Long.MIN_VALUE;
    private int coins = 500;
    public int skin() { return skin; }
    public int streak() { return streak; }
    public int days() { return days; }
    public boolean ownsSkin(int i) { return i >= 0 && i < skins.length && skins[i]; }
    public void equipSkin(int i) { if (!ownsSkin(i)) throw new IllegalArgumentException("Unlock skin first."); skin=i; save(); }
    public void buySkin(int i) { if(i<=0 || i>=4) throw new IllegalArgumentException("Dragon is earned by playing on seven days."); if(ownsSkin(i))return; if(coins<SKIN_PRICES[i])throw new IllegalArgumentException("Not enough Meowcoins."); coins-=SKIN_PRICES[i]; skins[i]=true; save(); }
    public void recordDay(long day) { if(day<=lastDay)return; lastDay=day; days=Math.min(7, days+1); if(days==7)skins[4]=true; save(); }
    public int recordResult(boolean win) { if(!win){streak=0;save();return 0;} streak++; int bonus=streak%5==0?300:streak%3==0?150:0; reward(bonus);return bonus; }

    private final boolean[] owned = new boolean[items.length];

    public Shop(Path file) {
        this.file = file;
        for (int i = 0; i < catPrices.length; i++) ownedCats[i] = catPrices[i] == 0;
        for (int id : starters) owned[id] = true;
        try (InputStream in = Files.newInputStream(file);) {
            Properties p = new Properties();
            p.load(in);
            for(int i=1;i<skins.length;i++)skins[i]=Boolean.parseBoolean(p.getProperty("skin"+i,"false"));
            skin=Integer.parseInt(p.getProperty("equippedSkin","0")); if(!ownsSkin(skin))skin=0;
            streak=Math.max(0,Integer.parseInt(p.getProperty("streak","0")));
            days=Math.max(0,Math.min(7,Integer.parseInt(p.getProperty("days","0"))));
            lastDay=Long.parseLong(p.getProperty("lastDay",String.valueOf(Long.MIN_VALUE))); if(days==7)skins[4]=true;
            for (int i = 6; i < ownedCats.length; i++) ownedCats[i] = Boolean.parseBoolean(p.getProperty("cat" + i, "false"));
            coins = Math.max(0, Integer.parseInt(p.getProperty("coins", "500")));
            for (int i = 2; i < owned.length; i++) owned[i] = items[i].getPrice() == 0 || Boolean.parseBoolean(p.getProperty("skill" + i, "false"));
        } catch (Exception ignored) {
        }
    }

    public int getCoins() {
        return coins;
    }

    public boolean owns(int i) {
        return i >= 0 && i < owned.length && owned[i];
    }

    public void buy(int i) {
        if (i < 0 || i >= items.length) throw new IllegalArgumentException("Unknown ability.");
        if (owned[i]) return;
        if (coins < items[i].getPrice()) throw new IllegalArgumentException("Not enough Meowcoins.");
        coins -= items[i].getPrice();
        owned[i] = true;
        save();
    }

    public boolean ownsCat(int id) {
        return id >= 0 && id < ownedCats.length && ownedCats[id];
    }

    public void buyCat(int id) {
        if (id < 0 || id >= ownedCats.length) throw new IllegalArgumentException("Unknown cat.");
        if (ownedCats[id]) return;
        if (coins < catPrices[id]) throw new IllegalArgumentException("Not enough Meowcoins.");
        coins -= catPrices[id];
        ownedCats[id] = true;
        save();
    }

    public void reward(int amount) {
        coins = (int)Math.min(Integer.MAX_VALUE, (long)coins + amount);
        save();
    }

    private void save() {
        Properties p = new Properties();
        p.setProperty("coins", String.valueOf(coins));
        for(int i=1;i<skins.length;i++)p.setProperty("skin"+i,String.valueOf(skins[i]));
        p.setProperty("equippedSkin",String.valueOf(skin));p.setProperty("streak",String.valueOf(streak));p.setProperty("days",String.valueOf(days));p.setProperty("lastDay",String.valueOf(lastDay));
        for (int i = 6; i < ownedCats.length; i++) p.setProperty("cat" + i, String.valueOf(ownedCats[i]));
        for (int i = 2; i < owned.length; i++) p.setProperty("skill" + i, String.valueOf(owned[i]));
        try {
            Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
            try (OutputStream out = Files.newOutputStream(tmp);) {
                p.store(out, null);
            }
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("Could not save Meowtore: " + e.getMessage());
        }
    }
}
