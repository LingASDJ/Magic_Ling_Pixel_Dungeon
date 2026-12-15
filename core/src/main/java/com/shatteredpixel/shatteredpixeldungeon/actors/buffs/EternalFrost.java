package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.FrostShell;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * 永冻：没有外界干扰时会一直冻结目标。受到伤害时仅50%概率解除，
 * boss 受到伤害后立刻解除并在9回合内免疫。
 */
public class EternalFrost extends Buff {

    {
        type = buffType.NEGATIVE;
        announced = true;
    }

    public static final float BOSS_IMMUNE = 9f;

    private int lastHP = -1;

    /** 包在目标身上的冰晶外壳，不参与存档，读档后会在 act() 里重新挂上 */
    private transient FrostShell shell;
    /** 外壳是挂在哪个场景上的，场景被重建后要重新挂 */
    private transient GameScene shellScene;

    /** 保证冰晶外壳一直存在（读档、场景重建后会自动补回） */
    public void ensureShell() {
        if (GameScene.scene == null) return;
        if (target == null || target.sprite == null) return;
        if (shell == null || shell.parent == null || shellScene != GameScene.scene) {
            shell = new FrostShell(target.sprite);
            shellScene = GameScene.scene;
            GameScene.effect(shell);
        }
    }

    @Override
    public boolean attachTo(Char target) {
        if (target.buff(Frost.class) != null) {
            Buff.detach(target, Frost.class);
        }
        if (!super.attachTo(target)) {
            return false;
        }
        target.paralysed++;
        Buff.detach(target, Chill.class);
        lastHP = target.HP;
        return true;
    }

    @Override
    public void detach() {
        super.detach();
        if (target.paralysed > 0) target.paralysed--;
    }

    @Override
    public boolean act() {
        if (target == null || !target.isAlive()) {
            detach();
            return true;
        }

        ensureShell();
        spend(TICK);
        return true;
    }

    public static void onDamage(Char target) {
        if (target == null) return;

        EternalFrost frost = target.buff(EternalFrost.class);
        if (frost == null) return;

        if (Char.hasProp(target, Char.Property.BOSS)) {
            Buff.prolong(target, FrostImmunity.class, BOSS_IMMUNE);
            frost.detach();
        } else if (Random.Float() < 0.5f) {
            frost.detach();
        }
    }

    @Override
    public int icon() {
        return BuffIndicator.FROST;
    }

    @Override
    public void tintIcon(Image icon) {
        icon.hardlight(0.35f, 0.55f, 1f);
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc");
    }

    @Override
    public void fx(boolean on) {
        if (on) {
            target.sprite.add(CharSprite.State.FROZEN);
            target.sprite.add(CharSprite.State.PARALYSED);
            ensureShell();
        } else {
            target.sprite.remove(CharSprite.State.FROZEN);
            if (target.paralysed <= 1) target.sprite.remove(CharSprite.State.PARALYSED);
            if (shell != null) {
                shell.killAndErase();
                shell = null;
            }
        }
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("lasthp", lastHP);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        lastHP = bundle.getInt("lasthp");
    }

    /// 永冻免疫标记
    public static class FrostImmunity extends FlavourBuff {
        {
            type = buffType.POSITIVE;
        }

        @Override
        public int icon() {
            return BuffIndicator.IMMUNITY;
        }
    }
}
