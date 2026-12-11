package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.fiveend;

import static com.shatteredpixel.shatteredpixeldungeon.actors.Char.INFINITE_ACCURACY;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfFuror;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Callback;

public class TwoStick extends MeleeWeapon {
    {
        image = ItemSpriteSheet.TWO_STICK;
        tier = 2;
        DLY = 0.8f;
    }

    @Override
    public int min(int lvl) {
        return 2 + lvl;
    }

    @Override
    public int max(int lvl) {
        return 10 + lvl * 2;
    }

    // 特性：其他改变攻击速度的效果对双棍的影响翻倍。
    // 武器的攻速加成都汇总在 speedMultiplier 里（狂怒之戒、剑舞等），
    // 这里把相对 1.0 的增量翻倍：+50% -> +100%，-20% -> -40%。
    // 自身的 DLY=0.8 与强化/吃力不在此列，不会被翻倍。
    @Override
    protected float speedMultiplier(Char owner) {
        float multi = super.speedMultiplier(owner);
        return 1f + (multi - 1f) * 2f;
    }

    // 怪物、雕像等走 speedFactor 路径时会绕过 speedMultiplier，
    // 父类结果里已经除过一次狂怒倍率，这里再除一次，等于同样翻倍。
    @Override
    public float speedFactor(Char owner) {
        float factor = super.speedFactor(owner);
        return factor / RingOfFuror.attackSpeedMultiplier(owner);
    }

    // ========== 武技：重砸 ==========
    @Override
    protected int baseChargeUse(Hero hero, Char target) {
        return 2;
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

        hero.belongings.abilityWeapon = this;
        if (!hero.canAttack(enemy)) {
            GLog.w(Messages.get(this, "ability_target_range"));
            hero.belongings.abilityWeapon = null;
            return;
        }
        hero.belongings.abilityWeapon = null;

        hero.sprite.attack(enemy.pos, new Callback() {
            @Override
            public void call() {
                beforeAbilityUsed(hero, enemy);
                AttackIndicator.target(enemy);

                if (hero.attack(enemy, 1f, 0f, INFINITE_ACCURACY) && !enemy.isAlive()) {
                    onAbilityKill(hero, enemy);
                }

                // 重砸的麻痹：命中后目标仍存活时施加
                if (enemy.isAlive()) {
                    Buff.affect(enemy, Paralysis.class, 4 + buffedLvl());
                }

                hero.spendAndNext(hero.attackDelay());
                Invisibility.dispel();
                afterAbilityUsed(hero);
            }
        });
    }

    @Override
    public String abilityInfo() {
        if (isIdentified() && Dungeon.hero != null) {
            return Messages.get(this, "ability_desc", 4 + buffedLvl());
        } else {
            return Messages.get(this, "typical_ability_desc", 4);
        }
    }
}
