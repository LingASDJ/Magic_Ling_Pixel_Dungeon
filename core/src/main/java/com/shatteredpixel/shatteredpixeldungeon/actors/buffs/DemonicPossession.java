package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.DemonicPossessionFx;
import com.shatteredpixel.shatteredpixeldungeon.effects.DemonicSigil;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * 恶魔旨意：被冰澪恶魔侵蚀，每回合随机承受1种负面效果。
 */
public class DemonicPossession extends FlavourBuff {

    {
        type = buffType.NEGATIVE;
        announced = true;
    }

    /** 侵蚀的持续视觉特效，不参与存档，读档后会在 act() 里重新挂上 */
    private transient DemonicPossessionFx fx;
    /** 特效是挂在哪个场景上的，场景被重建后要重新挂 */
    private transient GameScene fxScene;
    /** 目标脚下的诅咒法阵 */
    private transient DemonicSigil sigil;
    private transient GameScene sigilScene;

    /** 保证侵蚀特效一直挂在目标身上（读档、场景重建后自动补回） */
    public void ensureFx() {
        if (GameScene.scene == null) return;
        if (target == null || target.sprite == null) return;

        if (fx == null || fx.parent == null || fxScene != GameScene.scene) {
            fx = new DemonicPossessionFx(target.sprite);
            fxScene = GameScene.scene;
            GameScene.effectGroup(fx);
        }

        if (sigil == null || sigil.parent == null || sigilScene != GameScene.scene) {
            sigil = new DemonicSigil(target.sprite);
            sigilScene = GameScene.scene;
            GameScene.effectOnFloor(sigil);
        }
    }

    @Override
    public void fx(boolean on) {
        if (on) {
            ensureFx();
        } else {
            if (fx != null) {
                fx.killAndErase();
                fx = null;
            }
            if (sigil != null) {
                sigil.killAndErase();
                sigil = null;
            }
        }
    }

    /// 每种负面效果的持续时间（由天赋决定）
    public int effectTurns = 2;
    /// 生机掠夺天赋等级
    public int drainPoints = 0;
    /// 恶魔旨意总持续时间
    public int turnsLeft = 0;

    /**
     * 可随机施加的通用负面效果（参照 BuffScanner 的负面 buff 列表）。
     *
     * <p>已排除：Boss/怪物专属负面（如 TowerParalysis、Roger.*、MagicGirlDebuff.* 等）、
     * 英雄/武器/道具/任务专属、没有实际效果的 BrokenArmor（无用之盾）和 Butter，
     * 以及无法按回合控制时长的 Doom / Dread / Ignite / SunFire / EternalFrost 等。</p>
     */
    private static final Class<?>[] DEBUFFS = {
            Weakness.class, Vulnerable.class, Cripple.class, Blindness.class,
            Terror.class, Vertigo.class, Slow.class, Daze.class, Hex.class,
            Chill.class, Paralysis.class, Roots.class, Amok.class, Frost.class,
            Charm.class, WorstBlizzard.class,
            Burning.class, Poison.class, Ooze.class, Corrosion.class, Venom.class,
            FrostBurning.class, HalomethaneBurning.class
    };

    public void setup(int durationTurns, int effectTurns, int drainPoints) {
        this.turnsLeft = durationTurns;
        this.effectTurns = effectTurns;
        this.drainPoints = drainPoints;
    }

    /** 每回合随机施加 1 种负面效果（只在目标可承受的负面中抽取） */
    private void applyRandomDebuff() {
        ArrayList<Class<?>> pool = new ArrayList<>();
        for (Class<?> cls : DEBUFFS) {
            if (!target.isImmune(cls)) {
                pool.add(cls);
            }
        }
        if (pool.isEmpty()) return;

        applyDebuff(pool.get(Random.Int(pool.size())));
    }

    @SuppressWarnings("unchecked")
    private void applyDebuff(Class<?> cls) {
        int turns = effectTurns;

        if (cls == Charm.class) {
            Buff.affect(target, Charm.class, turns).object = Dungeon.hero == null ? 0 : Dungeon.hero.id();
        } else if (cls == Burning.class) {
            Burning b = Buff.affect(target, Burning.class);
            b.reignite(target, b.dotLeftTurns() + turns);
        } else if (cls == Poison.class) {
            Buff.affect(target, Poison.class).extend(turns);
        } else if (cls == Ooze.class) {
            Ooze b = Buff.affect(target, Ooze.class);
            b.set(b.dotLeftTurns() + turns);
        } else if (cls == Corrosion.class) {
            Corrosion b = Buff.affect(target, Corrosion.class);
            b.set(b.dotLeftTurns() + turns, 1);
        } else if (cls == Venom.class) {
            Venom b = Buff.affect(target, Venom.class);
            b.set(b.dotLeftTurns() + turns, 1, null);
        } else if (cls == FrostBurning.class) {
            FrostBurning b = Buff.affect(target, FrostBurning.class);
            b.reignite(target, b.dotLeftTurns() + turns);
        } else if (cls == HalomethaneBurning.class) {
            HalomethaneBurning b = Buff.affect(target, HalomethaneBurning.class);
            b.reignite(target, b.dotLeftTurns() + turns);
        } else {
            // 其它 FlavourBuff 直接挂上时长，重复施加时 Buff.affect 会叠加
            Buff.affect(target, (Class<? extends FlavourBuff>) cls, turns);
        }
    }

    @Override
    public boolean act() {
        if (target == null || !target.isAlive() || turnsLeft <= 0) {
            detach();
            return true;
        }

        // 确保侵蚀特效一直挂在目标身上（读档、场景重建后补回）
        ensureFx();

        if (target.buff(DemonicPossession.class) == this) {
            applyRandomDebuff();
        }

        if (drainPoints > 0) {
            target.damage(drainPoints, this, Char.DamageType.REAL);
            // 生机掠夺：目标身上的寒气流失
            Splash.at(target.pos, 0x8FD8FF, 3);
            Hero hero = Dungeon.hero;
            if (hero != null) {
                int heal = drainPoints <= 2 ? 1 : 2;
                hero.HP = Math.min(hero.HT, hero.HP + heal);
            }
        }

        if (!target.isAlive()) {
            detach();
            return true;
        }

        turnsLeft--;
        if (turnsLeft <= 0) {
            detach();
            return true;
        }

        spend(TICK);
        return true;
    }

    @Override
    public int icon() {
        return BuffIndicator.DEMONIC_POSSESSION;
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc", effectTurns, Math.max(0, turnsLeft));
    }

    @Override
    public String iconTextDisplay() {
        return Integer.toString(Math.max(0, turnsLeft));
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("effectturns", effectTurns);
        bundle.put("drain", drainPoints);
        bundle.put("turnsleft", turnsLeft);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        effectTurns = bundle.getInt("effectturns");
        drainPoints = bundle.getInt("drain");
        turnsLeft = bundle.contains("turnsleft") ? bundle.getInt("turnsleft") : 8;
    }
}
