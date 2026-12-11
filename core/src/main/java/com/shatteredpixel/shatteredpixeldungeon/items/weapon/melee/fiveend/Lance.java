package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.fiveend;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.MoveListener;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;

// 骑枪
// 四阶，4-24（1-4），力量需求16，攻击距离2
// 每格移动获取1层蓄力，使伤害和精准增加1%（最多100层）。
// 非移动状态下每经过1回合后，层数减半。
// 武技：蓄势，消耗1充能立刻获取33层蓄力，
// 并且下一次攻击可以额外跳跃至多（1+0.2*等级）格。
public class Lance extends MeleeWeapon implements MoveListener {

    {
        image = ItemSpriteSheet.LANCE;
        tier = 4;
        RCH = 2;
    }

    @Override
    public int min(int lvl) {
        return 4 + lvl;
    }

    @Override
    public int max(int lvl) {
        return 24 + lvl * 4;
    }

    @Override
    public void onHeroMove(Hero hero, int from, int to) {
        LanceCharge charge = Buff.affect(hero, LanceCharge.class);
        charge.stacks = Math.min(100, charge.stacks + 1);
        charge.moved = true;
    }

    @Override
    public int damageRoll(Char owner) {
        int dmg = super.damageRoll(owner);
        LanceCharge charge = owner == null ? null : owner.buff(LanceCharge.class);
        if (charge != null) {
            dmg = Math.round(dmg * (1f + charge.stacks * 0.01f));
        }
        return dmg;
    }

    @Override
    public float accuracyFactor(Char owner, Char target) {
        float acc = super.accuracyFactor(owner, target);
        LanceCharge charge = owner == null ? null : owner.buff(LanceCharge.class);
        if (charge != null) {
            acc *= (1f + charge.stacks * 0.01f);
        }
        return acc;
    }

    @Override
    public int reachFactor(Char owner) {
        int reach = super.reachFactor(owner);
        if (isBrawlerUnarmed(owner)) {
            return reach;
        }

        LanceCharge charge = owner == null ? null : owner.buff(LanceCharge.class);
        if (charge != null) {
            reach += charge.leapBonus;
        }
        return reach;
    }

    @Override
    public int proc(Char attacker, Char defender, int damage) {
        // 跃击加成只作用于下一次攻击：目标在基础射程外时，先跳落到目标身旁
        LanceCharge charge = attacker == null ? null : attacker.buff(LanceCharge.class);
        if (charge != null) {
            if (charge.leapBonus > 0
                    && attacker instanceof Hero
                    && Dungeon.level.distance(attacker.pos, defender.pos) > super.reachFactor(attacker)) {
                jumpNextTo((Hero) attacker, defender);
            }
            charge.leapBonus = 0;
        }
        return super.proc(attacker, defender, damage);
    }

    // 参考英勇之跃：跳落到目标相邻的空格
    private void jumpNextTo(Hero hero, Char target) {
        int dest = -1;
        for (int i : PathFinder.NEIGHBOURS8) {
            int cell = target.pos + i;
            if (Dungeon.level.passable[cell] && Actor.findChar(cell) == null) {
                dest = cell;
                break;
            }
        }
        if (dest == -1) {
            return;
        }

        final int jumpDest = dest;
        hero.sprite.jump(hero.pos, jumpDest, new Callback() {
            @Override
            public void call() {
                hero.move(jumpDest);
                Dungeon.level.occupyCell(hero);
                Dungeon.observe();
                GameScene.updateFog();
                Invisibility.dispel();
            }
        });
    }

    // ========== 武技：蓄势 ==========
    @Override
    protected int baseChargeUse(Hero hero, Char target) {
        return 1;
    }

    @Override
    protected void duelistAbility(Hero hero, Integer target) {
        beforeAbilityUsed(hero, null);

        LanceCharge charge = Buff.affect(hero, LanceCharge.class);
        charge.stacks = Math.min(100, charge.stacks + 33);
        charge.leapBonus = (int) (1 + 0.2f * buffedLvl());
        // 技能获得的蓄力视同本回合已移动，避免在同回合结算时立刻被减半
        charge.moved = true;

        hero.sprite.operate(hero.pos);
        GLog.p(Messages.get(this, "ability_used"));
        hero.spendAndNext(Actor.TICK);
        afterAbilityUsed(hero);
    }

    @Override
    public String abilityInfo() {
        if (isIdentified() && Dungeon.hero != null) {
            return Messages.get(this, "ability_desc", (int) (1 + 0.2f * buffedLvl()));
        } else {
            return Messages.get(this, "typical_ability_desc", 1);
        }
    }

    // 蓄力层数：移动累积，原地停一回合减半
    public static class LanceCharge extends Buff {

        public int stacks = 0;
        public int leapBonus = 0;
        public boolean moved = true;

        private static final String STACKS = "stacks";
        private static final String LEAP = "leap";
        private static final String MOVED = "moved";

        {
            type = buffType.POSITIVE;
            announced = true;
        }

        @Override
        public int icon() {
            return BuffIndicator.MOMENTUM;
        }

        @Override
        public String iconTextDisplay() {
            return Integer.toString(stacks);
        }

        @Override
        public String desc() {
            return Messages.get(this, "desc", stacks, stacks, leapBonus);
        }

        @Override
        public boolean act() {
            // 蓄力是骑枪的专属状态：主手一旦不再是骑枪（切换/卸下武器），立即清除。
            // 否则 onHeroMove 不会再被触发，moved 恒为 false，残留的层数会在之后每回合被减半。
            if (!isHoldingLance()) {
                if (target != null) {
                    detach();
                } else {
                    Actor.remove(this);
                }
                return true;
            }

            if (!moved) {
                stacks /= 2;
            }
            moved = false;

            if (stacks <= 0 && leapBonus <= 0) {
                detach();
                return true;
            }

            spend(TICK);
            return true;
        }

        private boolean isHoldingLance() {
            return target instanceof Hero && ((Hero) target).belongings.weapon() instanceof Lance;
        }

        @Override
        public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);
            bundle.put(STACKS, stacks);
            bundle.put(LEAP, leapBonus);
            bundle.put(MOVED, moved);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);
            stacks = bundle.getInt(STACKS);
            leapBonus = bundle.getInt(LEAP);
            moved = bundle.getBoolean(MOVED);
        }
    }
}
