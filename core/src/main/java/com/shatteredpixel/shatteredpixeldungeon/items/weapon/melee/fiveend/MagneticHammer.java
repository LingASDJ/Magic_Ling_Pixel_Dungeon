package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.fiveend;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.DotBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

// 磁震锤
// 三阶，3-20（1-4），力量需求14
// 在攻击命中时，额外触发（2+等级*1/3）次目标所拥有的伤害类负面效果，
// 如果那些效果带有回合数，则回合数同样削减。
// 武技：共振，消耗3充能，以自身为中心扩散冲击波，造成（1+0.2*等级）倍物理伤害并击退敌人1格。
public class MagneticHammer extends MeleeWeapon {

    {
        image = ItemSpriteSheet.MAGNETI_HAR;
        tier = 3;
    }

    @Override
    public int min(int lvl) {
        return 3 + lvl;
    }

    @Override
    public int max(int lvl) {
        return 20 + lvl * 4;
    }

    @Override
    public String statsInfo() {
        return Messages.get(this, "stats_desc", 2 + buffedLvl() / 3);
    }

    @Override
    public int proc(Char attacker, Char defender, int damage) {
        // 额外触发目标身上的伤害类负面效果
        int extra = 2 + buffedLvl() / 3;

        // 先拷贝一份，避免结算过程中 buff 被 detach 引发并发修改
        ArrayList<Buff> dots = new ArrayList<>();
        for (Buff b : defender.buffs()) {
            if (b instanceof DotBuff) dots.add(b);
        }

        for (Buff b : dots) {
            DotBuff dot = (DotBuff) b;
            for (int i = 0; i < extra; i++) {
                int tick = dot.dotTickDamage();
                if (tick > 0 && defender.isAlive()) {
                    defender.damageWithSource(
                            tick,
                            this,
                            Char.DamageType.Element,
                            attacker instanceof Hero ? (Hero) attacker : null
                    );
                }

                dot.dotAdvanceTickAfterProc();

                if (!defender.isAlive()) {
                    break;
                }
            }
        }

        return super.proc(attacker, defender, damage);
    }

    // ========== 武技：共振 ==========
    @Override
    protected int baseChargeUse(Hero hero, Char target) {
        return 3;
    }

    @Override
    protected void duelistAbility(Hero hero, Integer target) {
        beforeAbilityUsed(hero, null);

        int radius = 2;
        float damageMulti = 1f + 0.2f * buffedLvl();

        for (Char ch : Actor.chars()) {
            if (ch == hero
                    || !ch.isAlive()
                    || ch.alignment == hero.alignment
                    || Dungeon.level.distance(hero.pos, ch.pos) > radius) {
                continue;
            }

            int dmg = Math.round(damageRoll(hero) * damageMulti);
            ch.damageWithSource(dmg, this, Char.DamageType.PHYSICAL, hero);
            ch.sprite.flash();

            // 击退 1 格
            if (ch.isAlive()) {
                Ballistica trajectory = new Ballistica(hero.pos, ch.pos, Ballistica.STOP_TARGET);
                trajectory = new Ballistica(
                        trajectory.collisionPos,
                        trajectory.path.get(trajectory.path.size() - 1),
                        Ballistica.PROJECTILE);
                WandOfBlastWave.throwChar(ch, trajectory, 1, true, false, this);
            }
        }

        CellEmitter.get(hero.pos).burst(Speck.factory(Speck.STAR), 12);
        Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
        hero.sprite.operate(hero.pos);

        GLog.p(Messages.get(this, "ability_used"));
        hero.spendAndNext(hero.attackDelay());
        Invisibility.dispel();
        afterAbilityUsed(hero);
    }

    @Override
    public String abilityInfo() {
        if (isIdentified() && Dungeon.hero != null) {
            float multi = 1f + 0.2f * buffedLvl();
            return Messages.get(this, "ability_desc", Messages.decimalFormat("0.#", multi));
        } else {
            return Messages.get(this, "typical_ability_desc", 1);
        }
    }
}
