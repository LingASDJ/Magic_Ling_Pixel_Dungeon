package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.fiveend;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfArcana;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

// 锯齿符文剑
// 四阶，4-25（1-5），力量需求16
// 这把武器的攻击会附带伤害值20%的流血，附魔强度会增幅流血值。
// 武技：锯齿切割，消耗1充能，使已经流血的目标失明、麻痹、残废、迟缓（5+等级）回合。
public class SerratedRuneSword extends MeleeWeapon {

    {
        image = ItemSpriteSheet.SERRATEDRUNE_SWORD;
        tier = 4;
    }

    @Override
    public int min(int lvl) {
        return 4 + lvl;
    }

    @Override
    public int max(int lvl) {
        return 25 + lvl * 5;
    }

    @Override
    public int proc(Char attacker, Char defender, int damage) {
        if (damage > 0) {
            float bleed = damage * 0.2f;
            // 奥术之戒等附魔强度效果直接增幅流血值。
            bleed *= Math.max(1f, RingOfArcana.enchantPowerMultiplier(attacker));
            Bleeding b = Buff.affect(defender, Bleeding.class);
            b.setWithHero(bleed, getClass(), attacker instanceof Hero ? (Hero) attacker : null);
        }
        return super.proc(attacker, defender, damage);
    }

    // ========== 武技：锯齿切割 ==========
    @Override
    protected int baseChargeUse(Hero hero, Char target) {
        return 1;
    }

    @Override
    public String targetingPrompt() {
        return Messages.get(this, "prompt");
    }

    @Override
    protected void duelistAbility(Hero hero, Integer target) {
        if (target == null) {
            return;
        }

        Char enemy = Actor.findChar(target);
        if (enemy == null
                || enemy == hero
                || hero.isCharmedBy(enemy)
                || !Dungeon.level.heroFOV[target]
                || enemy.alignment == hero.alignment
                || enemy.isInvulnerable(getClass())) {
            GLog.w(Messages.get(this, "ability_no_target"));
            return;
        }

        if (enemy.buff(Bleeding.class) == null) {
            GLog.w(Messages.get(this, "ability_no_bleed"));
            return;
        }

        beforeAbilityUsed(hero, enemy);

        float duration = 5 + buffedLvl();
        Buff.affect(enemy, Blindness.class, duration);
        Buff.affect(enemy, Paralysis.class, duration);
        Buff.affect(enemy, Cripple.class, duration);
        Buff.affect(enemy, Slow.class, duration);

        enemy.sprite.flash();
        hero.sprite.operate(hero.pos);
        GLog.p(Messages.get(this, "ability_used"));

        hero.spendAndNext(Actor.TICK);
        afterAbilityUsed(hero);
    }

    @Override
    public String abilityInfo() {
        if (isIdentified() && Dungeon.hero != null) {
            return Messages.get(this, "ability_desc", 5 + buffedLvl());
        } else {
            return Messages.get(this, "typical_ability_desc", 5);
        }
    }
}
