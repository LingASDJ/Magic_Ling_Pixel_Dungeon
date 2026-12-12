package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Boss;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.HellFire;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GreenStingCV;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.DwarfMaster;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.notsync.CrivusStarFruits;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.ChargrilledMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.FrozenCarpaccio;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class HellBurning extends Buff implements Hero.Doom, DotBuff {

    private static final float DURATION = 8f;
    // 地狱火核心配置
    private static final float BOSS_DAMAGE = 20f; // Boss每回合固定伤害
    private static final float NORMAL_MOB_DAMAGE_PERCENT = 0.15f; // 普通怪物20%最大生命值伤害

    private float left;
    private int burnIncrement = 0;

    private static final String LEFT = "left";

    {
        type = buffType.NEGATIVE;
        announced = true;
    }


    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(LEFT, left);
    }

    @Override
    public String iconTextDisplay() {
        return Integer.toString((int) left);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        left = bundle.getFloat(LEFT);
    }

    @Override
    public boolean act() {
        if (target.isAlive() && !target.isImmune(getClass())) {
            int damage;
            if (Char.hasProp(target, Char.Property.BOSS) || Char.hasProp(target, Char.Property.MINIBOSS)) {
                damage = (int) BOSS_DAMAGE;
                for (Buff buff : target.buffs()) {
                    boolean isRage = buff instanceof CrivusStarFruits.Rage;
                    boolean isNormalBarrier = buff instanceof Barrier
                            && !(buff instanceof DwarfMaster.DKBarrior
                            || buff instanceof DwarfKing.DKBarrior
                            || buff instanceof GreenStingCV.DKBarrior);
                    if (isRage || isNormalBarrier) {
                        buff.detach();
                    }
                }
                target.damage(damage, this, Char.DamageType.MAGIC);
            } else if (target instanceof Mob) {
                Mob mob = (Mob) target;
                boolean hasEliteOrMutant = mob.buffs(ChampionEnemy.class) != null;
                damage = (int) (mob.HT * NORMAL_MOB_DAMAGE_PERCENT);
                if (hasEliteOrMutant) {
                    target.damage(damage, this, Char.DamageType.MAGIC);
                } else {
                    target.damage(damage, this, Char.DamageType.REAL);
                }
            } else if (target instanceof Hero) {
                Hero hero = (Hero) target;
                damage = Random.NormalIntRange(2, 4 + Dungeon.depth / 5 + hero.lvl / 5);
                hero.damage(damage, this, Char.DamageType.Element);
                burnIncrement++;

                if (Random.Int(3) < (burnIncrement - 3)) {
                    burnIncrement = 0;
                    ArrayList<Item> burnable = new ArrayList<>();
                    for (Item i : hero.belongings.backpack.items) {
                        if (!i.unique && (i instanceof Scroll || i instanceof MysteryMeat || i instanceof FrozenCarpaccio)) {
                            burnable.add(i);
                        }
                    }
                    if (!burnable.isEmpty()) {
                        Item toBurn = Random.element(burnable).detach(hero.belongings.backpack);
                        GLog.w(Messages.get(this, "burnsup", Messages.capitalize(toBurn.toString())));
                        if (toBurn instanceof MysteryMeat || toBurn instanceof FrozenCarpaccio) {
                            ChargrilledMeat steak = new ChargrilledMeat();
                            if (!steak.collect(hero.belongings.backpack)) {
                                Dungeon.level.drop(steak, hero.pos).sprite.drop();
                            }
                        }
                        Heap.burnFX(hero.pos);
                    }
                }
            }

            if (target instanceof Thief && ((Thief) target).item != null) {
                Item item = ((Thief) target).item;
                if (!item.unique && item instanceof Scroll) {
                    target.sprite.emitter().burst(ElmoParticle.FACTORY, 6);
                    ((Thief) target).item = null;
                } else if (item instanceof MysteryMeat) {
                    target.sprite.emitter().burst(ElmoParticle.FACTORY, 6);
                    ((Thief) target).item = new ChargrilledMeat();
                }
            }
        } else {
            detach();
        }

        if (Dungeon.level.flamable[target.pos] && Blob.volumeAt(target.pos, HellFire.class) == 0) {
            GameScene.add(Blob.seed(target.pos, 7, HellFire.class));
        }

        spend(TICK);
        //引燃会冻住地狱火的倒计时：既不延长也不缩短，等引燃掉光才继续走
        //苦难：巫妖在场且携带失魂时，地狱火的持续时间同样不再减少
        if (target.buff(Ignite.class) == null && !agonyFrozen()) left -= TICK;

        if (left <= 0 || (Dungeon.level.water[target.pos] && !target.flying)) {
            detach();
        }

        return true;
    }

    public float getTime(){
        return left;
    }

    public void reignite( Char ch ) {
        reignite( ch, DURATION );
    }

    public void reignite( Char ch, float duration ) {
        left = duration;
    }

    @Override
    public int icon() {
        return BuffIndicator.HELLBURING;
    }

    @Override
    public void fx(boolean on) {
        if (on) target.sprite.add(CharSprite.State.HELLBURING);
        else target.sprite.remove(CharSprite.State.HELLBURING);
    }

    @Override
    public String heroMessage() {
        return Messages.get(this, "heromsg");
    }

    @Override
    public String toString() {
        return Messages.get(this, "name");
    }

    @Override
    public int dotTickDamage() {
        if (Char.hasProp(target, Char.Property.BOSS) || Char.hasProp(target, Char.Property.MINIBOSS)) {
            return (int) BOSS_DAMAGE;
        }
        if (target instanceof Mob) {
            return (int) (((Mob) target).HT * NORMAL_MOB_DAMAGE_PERCENT);
        }
        if (target instanceof Hero) {
            return Random.NormalIntRange(2, 4 + Dungeon.depth / 5 + ((Hero) target).lvl / 5);
        }
        return 0;
    }

    @Override
    public float dotLeftTurns() {
        return left;
    }

    @Override
    public void dotShrinkTurns(float turns) {
        left -= turns;
        if (left <= 0) detach();
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc", dispTurns(left)) + "\n\n" +
                Messages.get(this, "effect_desc",
                        NORMAL_MOB_DAMAGE_PERCENT * 100,
                        BOSS_DAMAGE);
    }

    @Override
    public float iconFadePercent() {
        return Math.max(0, (DURATION - left) / DURATION);
    }

    @Override
    public void onDeath() {
        Dungeon.fail(getClass());
        GLog.n(Messages.get(this, "ondeath"));
    }
}
