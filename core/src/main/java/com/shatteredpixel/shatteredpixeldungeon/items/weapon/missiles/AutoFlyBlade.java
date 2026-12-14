package com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

import java.util.HashSet;

/**
 * 魔法飞刃的升级形态之二：自动飞刃。
 * 使用高精尖魔工学改造，拥有在一定范围内自主杀敌的能力。
 * 攻击命中时会弹射至目标附近 7*7 范围内的新目标身上，最多弹射4次，每次弹射 -20% 伤害。
 */
public class AutoFlyBlade extends MagicFlyBlade {

    {
        tier = 3;
        image = ItemSpriteSheet.MAGIC_FLY_BLADE2;
        unique = true;
    }

    // 本次投掷已经弹射的次数
    private int bounces = 0;
    // 本次投掷已经命中过的单位，避免来回弹
    private final HashSet<Integer> hitIds = new HashSet<>();

    @Override
    public int STRReq(int lvl) {
        return 13;
    }

    @Override
    public int min(int lvl) {
        return 4 + lvl;
    }

    @Override
    public int max(int lvl) {
        return 15 + 4 * lvl;
    }

    @Override
    protected void onThrow(int cell) {
        bounces = 0;
        hitIds.clear();
        super.onThrow(cell);
    }

    @Override
    public int proc(Char attacker, Char defender, int damage) {
        damage = super.proc(attacker, defender, damage);

        // 每次弹射衰减 20%
        if (bounces > 0) {
            damage = Math.round(damage * (float) Math.pow(0.8f, bounces));
        }

        hitIds.add(defender.id());

        if (bounces < 4 && attacker instanceof Hero) {
            Char next = findNextTarget(defender);
            if (next != null) {
                bounces++;
                ((Hero) attacker).shoot(next, this);
            }
        }

        return damage;
    }

    // 目标附近 7*7 范围内最近的、还没被本次投掷命中过的敌人
    private Char findNextTarget(Char from) {
        Char best = null;
        int bestDist = Integer.MAX_VALUE;
        for (Char ch : Actor.chars()) {
            if (ch == from || !ch.isAlive()) continue;
            if (ch.alignment != Char.Alignment.ENEMY) continue;
            if (hitIds.contains(ch.id())) continue;
            if (Dungeon.level.distance(from.pos, ch.pos) > 3) continue;
            int d = Dungeon.level.distance(from.pos, ch.pos);
            if (d < bestDist) {
                bestDist = d;
                best = ch;
            }
        }
        return best;
    }

    public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {

        {
            inputs = new Class[]{MagicFlyBlade.class, HeavyBoomerang.class};
            inQuantity = new int[]{1, 1};

            cost = 6;

            output = AutoFlyBlade.class;
            outQuantity = 1;
        }
    }
}
