package com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BladeTrailParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.particles.Emitter;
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
        hitSound = Assets.Sounds.HIT_SLASH;
        hitSoundPitch = 1.2f;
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

    /** 飞行拖尾：绯红刀光 */
    @Override
    public Emitter emitter() {
        Emitter e = new Emitter();
        e.pos(5.5f, 5.5f);
        e.fillTarget = false;
        e.pour(HUNTING_TRAIL, 0.02f);
        return e;
    }

    private static final Emitter.Factory HUNTING_TRAIL = new Emitter.Factory() {
        @Override
        public void emit(Emitter emitter, int index, float x, float y) {
            BladeTrailParticle p = (BladeTrailParticle) emitter.recycle(BladeTrailParticle.class);
            int r = Random.Int(6);
            int color;
            if (r == 0) {
                color = 0xFFE8EC;      // 高光白
            } else if (r <= 2) {
                color = 0xE03A4E;      // 亮红
            } else {
                color = 0x9C1026;      // 暗血
            }
            p.reset(x, y, color, Random.Float(1.5f, 2.8f));
        }

        @Override
        public boolean lightMode() {
            return true;
        }
    };

    @Override
    protected int bladeFxColor() {
        return 0xE03A4E;
    }

    // 本次攻击是否触发了破甲（用于命中时闪一下破甲火花）
    private boolean piercedArmor = false;

    @Override
    public int proc(Char attacker, Char defender, int damage) {
        damage = super.proc(attacker, defender, damage);

        int lv = Math.max(0, buffedLvl());
        if (defender != null) {
            // 命中时迸出绯红刀光
            Splash.at(defender.pos, 0xE03A4E, Random.Int(2, 4));
            // 破甲时闪出火花，提示这一击无视了部分护甲
            if (piercedArmor && defender.sprite != null) {
                defender.sprite.centerEmitter().burst(SparkParticle.FACTORY, 2);
            }

            // (4*lv)% 概率施加 (2*lv) 点流血
            if (lv > 0 && Random.Int(100) < 4 * lv) {
                Buff.affect(defender, Bleeding.class).set(2f * lv);
                // 创伤触发时更重的血色飞溅
                Splash.at(defender.pos, 0xA3001B, Random.Int(5, 8));
                if (defender.sprite != null) {
                    defender.sprite.flash();
                }
            }
        }
        piercedArmor = false;

        return damage;
    }

    @Override
    public int armorIgnore(Char enemy, Char.DamageType type) {
        // 无视目标 1~lv 点护甲，由 Char.attack 在护甲结算时扣除
        int lv = Math.max(0, buffedLvl());
        if (lv <= 0 || enemy == null || type != Char.DamageType.PHYSICAL) {
            piercedArmor = false;
            return 0;
        }
        int ignore = Random.Int(1, lv + 1);
        piercedArmor = ignore > 0;
        return ignore;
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
