package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.spellsoword;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

/**
 * 强魔裂空：撕裂空间瞬移，无视地形，落地时短暂进入时间气泡。
 */
public class DimensionalRift extends ArmorAbility {

    {
        baseChargeUse = 35f;
    }

    @Override
    public String targetingPrompt() {
        return Messages.get(this, "prompt");
    }

    @Override
    protected void activate(ClassArmor armor, Hero hero, Integer target) {
        if (target == null) return;

        int swift = hero.pointsInTalent(Talent.SWIFT_RIFT);
        float coef = 2f + 0.5f * swift;
        int maxDist = Math.max(2, Math.round(hero.speed() * coef));

        // 撕裂空间：可以穿过墙体，但不能穿过生物
        Ballistica beam = new Ballistica(hero.pos, target, Ballistica.STOP_CHARS);
        int dest = hero.pos;
        for (int i = 1; i < beam.path.size() && i <= maxDist; i++) {
            int cell = beam.path.get(i);
            if (!Dungeon.level.solid[cell]) dest = cell;
            if (Actor.findChar(cell) != null) break;
        }

        if (dest == hero.pos) {
            GLog.w(Messages.get(this, "no_target"));
            return;
        }

        Char occupant = Actor.findChar(dest);
        if (occupant != null) {
            int knockTo = -1;
            if (canRiftKnockBack(occupant)) {
                knockTo = freeAdjacent(occupant.pos, hero.pos, occupant);
            }
            if (knockTo >= 0) {
                occupant.pos = knockTo;
                occupant.sprite.place(knockTo);
                Dungeon.level.occupyCell(occupant);
            } else {
                // NPC、不可移动或无法被击退的单位不能被推开，
                // 改为英雄自身向后退一格。
                int back = freeAdjacent(dest, hero.pos, hero);
                dest = back >= 0 ? back : hero.pos;
            }
        }

        hero.pos = dest;
        hero.sprite.place(dest);
        Dungeon.level.occupyCell(hero);
        GameScene.updateFog();
        Splash.at(hero.pos, 0x8A6BFF, 10);

        int bubble = 1 + hero.pointsInTalent(Talent.CURVED_RIFT);
        Buff.affect(hero, Swiftthistle.TimeBubble.class).reset(bubble);

        Invisibility.dispel();
        armor.charge -= chargeUse(hero);
        armor.updateQuickslot();
        hero.spendAndNext(Actor.TICK);
    }

    private static boolean canRiftKnockBack(Char ch) {
        // 与冲击波法杖的击退资格一致（不可击退：定身/不可移动/不可击退），且 NPC 不可被推开
        if (ch == null
                || ch.rooted
                || ch.properties().contains(Char.Property.IMMOVABLE)
                || ch.properties().contains(Char.Property.NOKOCK)) {
            return false;
        }

        return !(ch instanceof NPC)
                && !Char.hasProp(ch, Char.Property.NPC);
    }

    private static int freeAdjacent(int cell, int exclude, Char moving) {
        for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) {
            int c = cell + n;
            if (c < 0 || c >= Dungeon.level.length()) continue;
            if (Dungeon.level.solid[c] || c == exclude) continue;
            if (Actor.findChar(c) != null) continue;

            // 大型单位和冲击波法杖一样，只能进入开阔地形
            if (Char.hasProp(moving, Char.Property.LARGE)
                    && !Dungeon.level.openSpace[c]) {
                continue;
            }

            return c;
        }
        return -1;
    }

    /// 找一格不在 walls / 不在 unit 上的相邻格
    private static int freeAdjacent(int cell, int exclude) {
        for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) {
            int c = cell + n;
            if (c < 0 || c >= Dungeon.level.length()) continue;
            if (Dungeon.level.solid[c] || c == exclude) continue;
            if (Actor.findChar(c) != null) continue;
            return c;
        }
        return -1;
    }

    @Override
    public int icon() {
        return HeroIcon.STORNGCHASMAIR;
    }

    @Override
    public Talent[] talents() {
        return new Talent[]{Talent.SWIFT_RIFT, Talent.CURVED_RIFT,
                Talent.KINETIC_CHARGE, Talent.HEROIC_ENERGY};
    }
}
