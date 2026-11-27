package meowtail;

import java.util.*;

public class Bot {
    private final Random random = new Random();

    public int choose(Cat enemy, Cat player, int difficulty) {
        ArrayList<Integer> moves = new ArrayList<>();
        for (int i = 0; i < 8; i++) if (enemy.canUse(i)) moves.add(i);
        if (moves.isEmpty()) return Cat.RECOVER;
        int best = -1;
        for (int i : moves) if (!(player.getPassive() == Shop.PHOENIX && !player.passiveUsed()) && enemy.getSkill(i).getDamage() >= player.getHp() && (best < 0 || enemy.getSkill(i).getMana() < enemy.getSkill(best).getMana())) best = i;
        if (best >= 0) return best;
        if (difficulty == 0) return moves.get(random.nextInt(moves.size()));
        if (difficulty == 1) {
            double max = -1;
            for (int i : moves) {
                Ability a = enemy.getSkill(i);
                double score = a.getDamage() / (double)a.getMana() + a.getDamage() * (enemy.getHp() < 900 ? 0.025 : 0.002);
                if (i < 6 && enemy.getCharge() == 1 && (enemy.getCombo() & (1 << i)) == 0 && enemy.getUsedUlts() != 3) score += 4;
                if (score > max) {
                    max = score;
                    best = i;
                }
            }
            return best;
        }
        moves.add(Cat.RECOVER);
        double max = -Double.MAX_VALUE;
        int[] s = new int[24];
        fill(s, enemy, 0);
        fill(s, player, 12);
        for (int i : moves) {
            double v = search(enemy, player, step(s, enemy, player, 0, i), 1, difficulty==3?3:2);
            if (v > max) {
                max = v;
                best = i;
            }
        }
        return best;
    }

    private void fill(int[] s, Cat cat, int k) {
        s[k] = cat.getHp();
        s[k + 1] = cat.getMana();
        s[k + 2] = cat.getUsedUlts();
        s[k + 3] = cat.getCombo();
        s[k + 4] = cat.passiveUsed() ? 0 : 1;
        s[k + 5] = cat.breedPassiveUsed() ? 0 : 1;
        for (int i = 0; i < 6; i++) s[k + 6 + i] = cat.getCooldown(i);
    }

    private int[] step(int[] s, Cat cat, Cat target, int side, int i) {
        int[] n = s.clone();
        int k = side * 12;
        int o = (1 - side) * 12;
        for (int j = 0; j < 6; j++) n[k + 6 + j] = Math.max(0, n[k + 6 + j] - 1);
        if (i == Cat.RECOVER) {
            n[k + 1] = Math.min(cat.getMaxMana(), n[k + 1] + 100);
        } else {
            Ability a = cat.getSkill(i);
            n[k + 1] -= a.getMana();
            n[o] = Math.max(0, n[o] - (int)(a.getDamage()*(target.getType()==1&&n[o+5]==0?.65:1)));
            if (n[o] == 0 && target.getPassive() == Shop.PHOENIX && n[o + 4] == 1) {
                n[o] = Shop.REVIVE_HP;
                n[o + 4] = 0;
            } else if (n[o] > 0 && n[o] <= target.getMaxHp()/2) {
                if (n[o + 5] == 1) {
                    n[o] = Math.min(target.getMaxHp(), n[o] + Game.breedHeal[target.getType()]);
                    n[o + 1] = Math.min(target.getMaxMana(), n[o + 1] + Game.breedMana[target.getType()]);
                    n[o + 5] = 0;
                }
                if (n[o + 4] == 1 && target.getPassive() != Shop.PHOENIX) {
                    n[o] = Math.min(target.getMaxHp(), n[o] + Game.passiveHeal(target.getPassive()));
                    n[o + 1] = Math.min(target.getMaxMana(), n[o + 1] + Game.passiveMana(target.getPassive()));
                    n[o + 4] = 0;
                }
            }
            if (i >= 6) {
                n[k + 2] |= 1 << (i - 6);
                n[k + 3] = 0;
            } else {
                n[k + 6 + i] = a.getCooldown();
                if (Integer.bitCount(n[k + 3]) < 2) n[k + 3] |= 1 << i;
            }
        }
        return n;
    }

    private double search(Cat enemy, Cat player, int[] s, int side, int depth) {
        if (s[0] == 0) return -100000 - depth * 100;
        if (s[12] == 0) return 100000 + depth * 100;
        if (depth == 0) return s[0] - s[12] + 0.6 * (s[1] - s[13]) + 60 * (Integer.bitCount(s[14]) - Integer.bitCount(s[2])) + 35 * (Integer.bitCount(s[3]) - Integer.bitCount(s[15])) + (enemy.getPassive() == Shop.PHOENIX ? 500 * s[4] : 60 * s[4]) - (player.getPassive() == Shop.PHOENIX ? 500 * s[16] : 60 * s[16]) + 60 * (s[5] - s[17]);
        Cat cat = side == 0 ? enemy : player;
        Cat target = side == 0 ? player : enemy;
        int k = side * 12;
        double best = side == 0 ? -Double.MAX_VALUE : Double.MAX_VALUE;
        for (int i = 0; i <= Cat.RECOVER; i++) {
            if (i < 8 && (s[k + 1] < cat.getSkill(i).getMana() || i < 6 && s[k + 6 + i] > 0 || i >= 6 && (Integer.bitCount(s[k + 3]) < 2 || (s[k + 2] & (1 << (i - 6))) != 0))) continue;
            double v = search(enemy, player, step(s, cat, target, side, i), 1 - side, depth - 1);
            best = side == 0 ? Math.max(best, v) : Math.min(best, v);
        }
        return best;
    }
}
