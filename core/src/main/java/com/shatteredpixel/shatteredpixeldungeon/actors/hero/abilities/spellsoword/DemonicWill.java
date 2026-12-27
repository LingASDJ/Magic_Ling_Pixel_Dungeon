package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.spellsoword;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.DemonicPossession;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword.DemonicWillTracker;
import com.shatteredpixel.shatteredpixeldungeon.effects.DemonicBurstFx;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

/**
 * 恶魔旨意：引导冰澪恶魔之力侵蚀敌人，死者的怨念会继续扩散。
 */
public class DemonicWill extends ArmorAbility {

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

        Char ch = target == null ? null : Actor.findChar(target);
        if (ch == null || ch == hero || ch.alignment == Char.Alignment.ALLY) {
            GLog.w(Messages.get(this, "no_target"));
            return;
        }

        int durationTurns = 8 + hero.pointsInTalent(Talent.DEMONIC_ENDLESS);
        int effectTurns = 2 + hero.pointsInTalent(Talent.DEMONIC_WRATH);
        int drain = 2 * hero.pointsInTalent(Talent.DEMONIC_VITALITY);

        DemonicWillTracker tracker = Buff.affect(hero, DemonicWillTracker.class);
        tracker.setup(durationTurns, effectTurns, drain, 3);

        Buff.affect(ch, DemonicPossession.class).setup(durationTurns, effectTurns, drain);
        tracker.mark(ch);

        Splash.at(ch.pos, 0x8FD8FF, 10);
        DemonicBurstFx.play(ch.pos, 72f);
        Invisibility.dispel();
        armor.charge -= chargeUse(hero);
        armor.updateQuickslot();
        hero.spendAndNext(Actor.TICK);
    }

    @Override
    public int icon() {
        return HeroIcon.ICELINGDEMON;
    }

    @Override
    public Talent[] talents() {
        return new Talent[]{Talent.DEMONIC_ENDLESS, Talent.DEMONIC_VITALITY,
                Talent.DEMONIC_WRATH, Talent.HEROIC_ENERGY};
    }
}
