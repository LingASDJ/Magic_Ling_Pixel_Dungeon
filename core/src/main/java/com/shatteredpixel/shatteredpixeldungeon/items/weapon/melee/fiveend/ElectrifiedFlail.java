package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.fiveend;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.WandCastListener;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

// 电刑链枷
// 三阶，4-25（1-5），力量需求14
// 这把武器较为不精准，且无法用来偷袭。
// 可以切换到通电模式：攻击造成可在一格内传导的电击伤害，
// 但不再接受影响物理伤害的效果。
// 武技：召雷，在这个模式下，每次魔杖射击都会附带一道电流，
// 伤害如同武器伤害，并消耗1点充能。
public class ElectrifiedFlail extends MeleeWeapon implements WandCastListener {

    private static final String AC_TOGGLE = "TOGGLE_ENERGY";
    private static final String ENERGIZED = "energized";

    /** 是否处于通电模式 */
    public boolean energized = false;

    {
        image = ItemSpriteSheet.ELECT_FLAIL;
        tier = 3;
        ACC = 0.8f;
    }

    private void updateImage() {
        image = energized ? ItemSpriteSheet.ELECT_FLAIL_ST : ItemSpriteSheet.ELECT_FLAIL;
    }

    @Override
    public int min(int lvl) {
        return 4 + lvl;
    }

    @Override
    public int max(int lvl) {
        return 25 + lvl * 5;
    }

    // 通电模式下用武器基础区间，不再吃力量等物理增伤
    @Override
    public int damageRoll(Char owner) {
        if (energized) {
            return Random.NormalIntRange(min(), max());
        }
        return super.damageRoll(owner);
    }

    @Override
    public int proc(Char attacker, Char defender, int damage) {
        if (energized) {
            // 通电模式：本次攻击改为电击伤害，数值与武器伤害区间一致，
            // 来源使用 DM100 的电击来源；不再走原本的物理伤害。
            int shock = Random.NormalIntRange(min(), max());
            defender.damage(shock, new DM100.LightningBolt());
            if (defender.sprite != null) {
                defender.sprite.flash();
                defender.sprite.centerEmitter().burst(SparkParticle.FACTORY, 3);
            }
            arcDamage(attacker, defender, shock, false);
            return 0;
        }
        return super.proc(attacker, defender, damage);
    }

    private void arcDamage(Char attacker, Char center, int damage, boolean lightningArc) {
        ArrayList<Char> targets = arcTargets(attacker, center);

        for (Char ch : targets) {
            ch.damage(damage, new DM100.LightningBolt());
            if (ch.sprite != null) {
                ch.sprite.centerEmitter().burst(SparkParticle.FACTORY, 3);
                ch.sprite.flash();
            }
        }

        if (lightningArc) {
            lightningFx(attacker, center, targets);
        }
    }

    // 雷霆法杖式电弧：水中的传导距离为 2，其余为 1
    private ArrayList<Char> arcTargets(Char attacker, Char center) {
        ArrayList<Char> targets = new ArrayList<>();
        int dist = Dungeon.level.water[center.pos] ? 2 : 1;

        for (Char ch : Actor.chars()) {
            if (ch == attacker
                    || ch == center
                    || !ch.isAlive()
                    || ch.alignment == attacker.alignment
                    || Dungeon.level.distance(center.pos, ch.pos) > dist) {
                continue;
            }
            targets.add(ch);
        }
        return targets;
    }

    private void lightningFx(Char attacker, Char center, ArrayList<Char> targets) {
        if (attacker.sprite == null || attacker.sprite.parent == null
                || center == null || center.sprite == null) {
            return;
        }

        ArrayList<Lightning.Arc> arcs = new ArrayList<>();
        arcs.add(new Lightning.Arc(attacker.sprite.center(), center.sprite.center()));
        for (Char ch : targets) {
            if (ch.sprite != null) {
                arcs.add(new Lightning.Arc(center.sprite.center(), ch.sprite.center()));
            }
        }

        attacker.sprite.parent.addToFront(new Lightning(arcs, null));
        Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
    }

    // ========== 通电模式切换 ==========
    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        if (isEquipped(hero)) {
            actions.add(AC_TOGGLE);
        }
        return actions;
    }

    @Override
    public String actionName(String action, Hero hero) {
        if (action.equals(AC_TOGGLE)) {
            return Messages.get(this, energized ? "action_off" : "action_on");
        }
        return super.actionName(action, hero);
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);
        if (action.equals(AC_TOGGLE) && isEquipped(hero)) {
            energized = !energized;
            updateImage();
            updateQuickslot();
            GLog.i(Messages.get(this, energized ? "toggled_on" : "toggled_off"));
        }
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(ENERGIZED, energized);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        energized = bundle.getBoolean(ENERGIZED);
        updateImage();
    }

    @Override
    protected void duelistAbility(Hero hero, Integer target) {
        beforeAbilityUsed(hero, null);

        // 召雷本身只开启状态，落雷发生在之后的攻击命中时
        Buff.prolong(hero, ThunderCall.class, 5 + buffedLvl());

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

    // 召雷状态下，每次法杖射击附带一次免费闪电伤害，与通电模式无关。
    @Override
    public void onWandCast(Hero hero, Char target) {
        if (hero.buff(ThunderCall.class) == null
                || target == null
                || target.alignment == hero.alignment) {
            return;
        }

        int damage = Random.NormalIntRange(min(), max());
        target.damage(damage, new DM100.LightningBolt());
        if (target.sprite != null) {
            target.sprite.flash();
            target.sprite.centerEmitter().burst(SparkParticle.FACTORY, 3);
        }
        arcDamage(hero, target, damage, true);
    }

    // 召雷状态：通电模式下，魔杖射击附带电击
    public static class ThunderCall extends FlavourBuff {

        {
            type = buffType.POSITIVE;
            announced = true;
        }

        @Override
        public int icon() {
            return BuffIndicator.IMBUE;
        }
    }
}
