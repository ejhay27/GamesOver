package meowtail;

public class Cat {
    public static final int SKILLS = 6;
    public static final int FIRST_ULT = 6;
    public static final int RECOVER = 8;
    private final String name;
    private final int type;
    private final int passive;
    private final Ability[] skills;
    private int hp;
    private final int maxHp, maxMana;
    private int skin;
    private int mana;
    private int combo = 0;
    private int usedUlts = 0;
    private boolean usedPassive = false;
    private boolean usedBreedPassive = false;
    private final int[] cooldowns = new int[SKILLS];

    public Cat(String name, int type, Ability[] skills, int passive) {
        this.name = name;
        this.type = type;
        maxHp = Game.MAX_HP[type]; maxMana = Game.MAX_MP[type];
        hp = maxHp; mana = maxMana;
        this.skills = skills.clone();
        this.passive = passive;
    }

    public String getName() {
        return name;
    }

    public int getType() {
        return type;
    }

    public int getMaxHp() { return maxHp; }
    public int getMaxMana() { return maxMana; }
    public int getSkin() { return skin; }
    public void setSkin(int skin) { this.skin = skin; }
    public int getHp() {
        return hp;
    }

    public int getMana() {
        return mana;
    }

    public int getPassive() {
        return passive;
    }

    public boolean hasPassive() {
        return true;
    }

    public boolean passiveUsed() {
        return usedPassive;
    }

    public boolean breedPassiveUsed() {
        return usedBreedPassive;
    }

    public void useBreedPassive() {
        usedBreedPassive = true;
    }

    public int getCooldown(int slot) {
        return slot < SKILLS ? cooldowns[slot] : 0;
    }

    public void advanceCooldowns() {
        for (int i = 0; i < SKILLS; i++) cooldowns[i] = Math.max(0, cooldowns[i] - 1);
    }

    public int getCharge() {
        return Integer.bitCount(combo);
    }

    public boolean isActivated() {
        return getCharge() >= 2;
    }

    public int getUsedUlts() {
        return usedUlts;
    }

    public Ability getSkill(int i) {
        return skills[i];
    }

    public boolean canUse(int i) {
        if (i == RECOVER) return true;
        return i >= 0 && i < 8 && mana >= skills[i].getMana() && (i < 6 ? cooldowns[i] == 0 : (isActivated() && (usedUlts & (1 << (i - 6))) == 0));
    }

    public int getCombo() {
        return combo;
    }

    public String comboName() {
        StringBuilder name = new StringBuilder();
        for (int i = 0; i < SKILLS; i++) {
            if ((combo & (1 << i)) == 0) continue;
            if (name.length() > 0) name.append(" + ");
            name.append(skills[i].getName());
        }
        return name.toString();
    }

    public void spend(int i) {
        advanceCooldowns();
        if (i < SKILLS) cooldowns[i] = skills[i].getCooldown();
        if (i >= 6) {
            usedUlts |= 1 << (i - 6);
            combo = 0;
        } else if (!isActivated()) combo |= 1 << i;
        mana -= skills[i].getMana();
    }

    public int hit(int damage) {
        int old = hp;
        hp = Math.max(0, hp - damage);
        return old - hp;
    }

    void spendManaTo(int value){mana=Math.max(0,Math.min(maxMana,value));}

    public int recover(int n) {
        int old = mana;
        mana = Math.min(maxMana, mana + n);
        return mana - old;
    }

    public int heal(int n) {
        int old = hp;
        hp = Math.min(maxHp, hp + n);
        return hp - old;
    }

    public void usePassive() {
        usedPassive = true;
    }
}
