package com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

/**
 * 魔法飞刃的升级形态之一：猎杀飞刃。
 * 由魔法飞刃改造而来，拥有更高的穿透力和创伤能力。
 * 攻击时无视目标 1~lv 点护甲，并有 (4*lv)% 概率施加 (2*lv) 点流血。
 */
public class HuntingFlyBlade extends MagicFlyBlade {

    {
        tier = 3;
        image = ItemSpriteSheet.MAGIC_FLY_BLADE1;
        unique = true;
    }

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
    public int proc(Char attacker, Char defender, int damage) {
        damage = super.proc(attacker, defender, damage);

        int lv = Math.max(0, buffedLvl());
        // (4*lv)% 概率施加 (2*lv) 点流血
        if (lv > 0 && Random.Int(100) < 4 * lv) {
            Buff.affect(defender, Bleeding.class).set(2f * lv);
        }

        return damage;
    }

    @Override
    public int armorIgnore(Char enemy, Char.DamageType type) {
        // 无视目标 1~lv 点护甲，由 Char.attack 在护甲结算时扣除
        int lv = Math.max(0, buffedLvl());
        if (lv <= 0 || enemy == null || type != Char.DamageType.PHYSICAL) {
            return 0;
        }
        return Random.Int(1, lv + 1);
    }

    @Override
    public String desc() {
        //穿透护甲 1~lv、概率 4*lv%、流血 2*lv
        int lv = Math.max(0, buffedLvl());
        return Messages.get( this, "desc", lv, 4 * lv, 2 * lv );
    }

    public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {

        {
            inputs = new Class[]{MagicFlyBlade.class, Tomahawk.class};
            inQuantity = new int[]{1, 1};

            cost = 6;

            output = HuntingFlyBlade.class;
            outQuantity = 1;
        }
    }

}
