package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.spellsoword;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blizzard;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlizzardSnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

/**
 * 十地霜华：在目标地点降下持续暴风雪，把冻伤叠到极限的目标直接永冻。
 */
public class TenThousandFrosts extends ArmorAbility {

    {
        baseChargeUse = 50f;
    }

    @Override
    public String targetingPrompt() {
        return Messages.get(this, "prompt");
    }

    @Override
    protected void activate(ClassArmor armor, Hero hero, Integer target) {
        if (target == null) return;
        if (Dungeon.level.distance(hero.pos, target) > 9) {
            GLog.w(Messages.get(this, "too_far"));
            return;
        }

        int wide = hero.pointsInTalent(Talent.WIDE_STORM);
        int w, h;
        switch (wide) {
            case 1: w = 3; h = 5; break;
            case 2: w = 5; h = 5; break;
            case 3: w = 7; h = 5; break;
            case 4: w = 7; h = 7; break;
            default: w = 3; h = 3; break;
        }

        int duration = 8 + 4 * hero.pointsInTalent(Talent.MILLENNIUM_FROST);

        Blizzard blizzard = Buff.affect(hero, Blizzard.class);
        blizzard.setup(target, w, h, duration);
        //立刻开始飘雪，不等这个回合结算
        blizzard.spawnFx();

        //开场先爆一圈雪花，让暴风雪瞬间成型（数量控制得保守一些，照顾移动端）
        int lw = Dungeon.level.width();
        int lh = Dungeon.level.height();
        int cx = target % lw;
        int cy = target / lw;
        for (int y = Math.max(0, cy - h / 2); y <= Math.min(lh - 1, cy + h / 2); y++) {
            for (int x = Math.max(0, cx - w / 2); x <= Math.min(lw - 1, cx + w / 2); x++) {
                CellEmitter.get(x + y * lw).burst(BlizzardSnowParticle.FACTORY, 3);
            }
        }

        Splash.at(target, BlizzardSnowParticle.COLOR, 14);
        Invisibility.dispel();
        armor.charge -= chargeUse(hero);
        armor.updateQuickslot();
        hero.spendAndNext(Actor.TICK);
    }

    @Override
    public int icon() {
        return HeroIcon.CROSSFROST;
    }

    @Override
    public Talent[] talents() {
        return new Talent[]{Talent.WIDE_STORM, Talent.BONE_CHILL,
                Talent.MILLENNIUM_FROST, Talent.HEROIC_ENERGY};
    }
}
