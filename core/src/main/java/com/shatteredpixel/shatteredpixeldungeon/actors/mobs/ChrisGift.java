package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageContext;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.ChrisGiftItem;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ChrisGiftSprite;
import com.watabou.utils.Bundle;

/** choco 委托中逃跑的礼物，只接受来自英雄的物理伏击伤害。 */
public class ChrisGift extends Mob implements Mob.NoMobSpawn {

    {
        spriteClass = ChrisGiftSprite.class;

        HP = HT = 5;
        defenseSkill = 0;
        baseSpeed = 3.5f;
        flying = true;
        EXP = 0;
        maxLvl = 4;

        FLEEING = new GiftFleeing();
        // 即使被发现或逼入死角，也继续使用逃跑 AI，不会转为近战。
        HUNTING = FLEEING;
        state = FLEEING;
    }

    private int hitCount;
    private float lastDamageTurn = -1f;

    @Override
    protected boolean canAttack(Char enemy) {
        return false;
    }

    @Override
    public void damage(int dmg, Object src, DamageType type) {
        Hero attacker = src instanceof Hero ? (Hero) src : DamageContext.sourceHero();
        if (type != DamageType.PHYSICAL || attacker == null || !surprisedBy(attacker)) {
            showImmune();
            return;
        }

        hitCount++;
        float turn = (float) Math.floor(Actor.now);
        if (turn == lastDamageTurn) {
            showImmune();
        } else {
            lastDamageTurn = turn;
            super.damage(Math.min(dmg, 1), src, type);
        }

        if (isAlive() && hitCount % 2 == 0) {
            int cell = Dungeon.level.randomRespawnCell(this);
            if (cell != -1) {
                ScrollOfTeleportation.appear(this, cell);
                target = -1;
                enemySeen = false;
                state = FLEEING;
            }
        }
    }

    private void showImmune() {
        if (sprite != null) {
            sprite.showStatus(CharSprite.NEUTRAL, Messages.get(Char.class, "invulnerable"));
        }
    }

    private class GiftFleeing extends Mob.Fleeing {
        @Override
        protected void nowhereToRun() {
            // 默认实现会转为追击；礼物怪永远保持逃跑。
            target = Dungeon.level.randomDestination(ChrisGift.this);
        }
    }

    @Override
    public void die(Object cause) {
        super.die(cause);
        // 固定掉落，不经 Generator，也不参与查种器的怪物掉落收集。
        Dungeon.level.drop(new ChrisGiftItem(), pos);
    }

    private static final String HIT_COUNT = "hit_count";
    private static final String LAST_DAMAGE_TURN = "last_damage_turn";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(HIT_COUNT, hitCount);
        bundle.put(LAST_DAMAGE_TURN, lastDamageTurn);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        hitCount = bundle.getInt(HIT_COUNT);
        lastDamageTurn = bundle.getFloat(LAST_DAMAGE_TURN);
    }
}
