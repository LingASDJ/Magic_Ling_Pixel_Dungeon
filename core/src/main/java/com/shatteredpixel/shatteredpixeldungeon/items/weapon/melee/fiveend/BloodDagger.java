package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.fiveend;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

// 汲血短刀
// 二阶，2-15（1-3），力量需求12
// 在造成伤害后，这把武器的攻击距离增加1，持续（5+等级）回合。
// 在时长内再次造成伤害会刷新持续时间并且叠加1层，最多叠加3层。
public class BloodDagger extends MeleeWeapon {

    // 最多叠加的层数（每层 +1 攻击距离）
    public static final int MAX_STACKS = 3;

    {
        image = ItemSpriteSheet.BLOOD_DAGGER;
        tier = 2;
    }

    @Override
    public int min(int lvl) {
        return 2 + lvl;
    }

    @Override
    public int max(int lvl) {
        return 15 + lvl * 3;
    }

    // 攻击距离不写死在 RCH 上，而是按当前层数动态计算：
    // buff 消失、换武器或读档后都不会残留错误射程。
    @Override
    public int reachFactor(Char owner) {
        int reach = super.reachFactor(owner);
        if (isBrawlerUnarmed(owner)) {
            return reach;
        }

        RchGet buff = owner == null ? null : owner.buff(RchGet.class);
        if (buff != null) {
            reach += buff.stacks();
        }
        return reach;
    }

    @Override
    public int proc(Char attacker, Char defender, int damage) {
        if (damage > 0) {
            RchGet buff = Buff.affect(attacker, RchGet.class);
            buff.refresh(5 + buffedLvl());
            buff.gainStack();
        }
        return super.proc(attacker, defender, damage);
    }

    @Override
    public String statsInfo() {

        if (isIdentified()) {
            return Messages.get(this, "stats_desc",
                    5 + buffedLvl());
        } else {
            return Messages.get(this, "stats_desc",
                    5);
        }
    }


    @Override
    protected void duelistAbility(Hero hero, Integer target) {
        if (hero.HP <= 5) {
            GLog.w(Messages.get(this, "ability_low_hp"));
            return;
        }

        beforeAbilityUsed(hero, null);

        // 失去5点生命（真实伤害，避免被护甲/护盾影响“献血”的代价）
        hero.damage(5, this, Char.DamageType.REAL);

        RchGet buff = Buff.affect(hero, RchGet.class);
        buff.count = MAX_STACKS;
        buff.refresh(5 + buffedLvl());

        hero.sprite.operate(hero.pos);
        GLog.p(Messages.get(this, "ability_used"));
        hero.spendAndNext(Actor.TICK);

        afterAbilityUsed(hero);
    }

    // 汲血：记录层数与剩余时间。
    // 不保存武器引用（武器本身由背包/装备栏负责存档），避免读档后引用失效或物品复制。
    public static class RchGet extends FlavourBuff {

        public int count = 0;

        private static final String COUNT = "count";

        public int stacks() {
            return Math.min(MAX_STACKS, count);
        }

        @Override
        public int icon() {
            return BuffIndicator.BLOOD;
        }

        public void gainStack() {
            count = Math.min(MAX_STACKS, count + 1);
        }

        public void refresh(float duration) {
            if (target == null) return;
            timeToNow();
            spend(duration * target.resist(RchGet.class));
        }

        @Override
        public String desc() {
            return Messages.get(this, "desc", dispTurns(), stacks());
        }

        @Override
        public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);
            bundle.put(COUNT, count);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);
            count = bundle.getInt(COUNT);
        }
    }

}
