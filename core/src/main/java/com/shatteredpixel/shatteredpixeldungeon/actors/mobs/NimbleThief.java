package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.plot.NimbleThiefPlot;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Honeypot;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.KingBag;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.NimbleThiefSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndDialog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

/**
 * 第8/9层出现的特殊怪物“飞贼”。
 *
 * 与普通怪物不同，飞贼血量见底时不会死亡，而是进入投降状态。
 * 玩家与其对话后会开启本局游戏前往古墓（Tomb_Reach）的路线。
 */
public class NimbleThief extends Mob {

    private static final String SURRENDERED = "surrendered";

    private static final String ITEM = "item";

    /** 偷到东西后触发急速的持续时间 */
    private static final float STEAL_HASTE_DURATION = 10f;

    {
        spriteClass = NimbleThiefSprite.class;
        HP = HT = 36;
        defenseSkill = 16;
        EXP = 5;
        maxLvl = 11;
        state = HUNTING;

        WANDERING = new Wandering();
        FLEEING = new Fleeing();
        properties.add(Property.STORY);
    }

    /** 当前偷到的物品（投降时会掉出来） */
    public Item item;

    private boolean surrendered = false;

    private boolean removed = false;

    @Override
    public int attackSkill(Char target) {
        return 16;
    }

    @Override
    public int damageRoll() {
        return Random.NormalIntRange(6, 13);
    }

    @Override
    public int attackProc(Char enemy, int damage) {
        damage = super.attackProc(enemy, damage);

        if (alignment == Alignment.ENEMY && item == null && enemy instanceof Hero
                && steal((Hero) enemy)) {
            state = FLEEING;
            //记住逃跑时的目标位置，确保之后能正常触发脱离
            target = enemy.pos;
            // “肾上腺素”：使用急速 buff 逃之夭夭
            Buff.affect(this, Haste.class, STEAL_HASTE_DURATION);
        }

        return damage;
    }

    /**
     * 偷取目标背包中可偷取物品里价值最高的一件。
     * 价值按当前商店回收价估算（已包含强化等级、数量、附魔等），
     * 只排除唯一物品；已装备物品不在背包中，不会被偷。
     */
    private boolean steal(Hero hero) {
        Item toSteal = highestValueUnequipped(hero);
        if (toSteal == null || toSteal.unique) {
            return false;
        }

        GLog.w(Messages.get(this, "stole", toSteal.name()));

        if (!toSteal.stackable) {
            Dungeon.quickslot.convertToPlaceholder(toSteal);
        }
        Item.updateQuickslot();

        item = toSteal.detach(hero.belongings.backpack);
        if (item instanceof Honeypot) {
            item = ((Honeypot) item).shatter(this, this.pos);
        } else if (item instanceof Honeypot.ShatteredPot) {
            ((Honeypot.ShatteredPot) item).pickupPot(this);
        }
        if (item instanceof KingBag) {
            baseSpeed = 0.6f;
            Buff.affect(hero, MindVision.class, 6f);
        }

        return true;
    }

    private Item highestValueUnequipped(Hero hero) {
        if (hero.buff(LostInventory.class) != null) {
            return null;
        }

        Item best = null;
        int bestPrice = -1;
        for (Item candidate : hero.belongings.backpack.items) {
            if (candidate == null || candidate.unique || candidate.value() <= 0) {
                continue;
            }
            int price = Shopkeeper.sellPrice(candidate, Dungeon.depth);
            if (best == null || price > bestPrice
                    || (price == bestPrice && candidate.level() > best.level())) {
                bestPrice = price;
                best = candidate;
            }
        }
        return best;
    }

    @Override
    public boolean isImmune(Class effect) {
        // 飞贼不能被转移诅咒/传送类效果移走：若最后一击先触发转移诅咒，
        // 飞贼会被传送到远处的随机格再进入投降状态，玩家看不到/找不到她，表现为“失踪”。
        if (effect == ScrollOfTeleportation.class) {
            return true;
        }
        return super.isImmune(effect);
    }

    @Override
    public void damage(int dmg, Object src, DamageType type) {
        //投降后不再受到伤害
        if (surrendered) {
            return;
        }
        super.damage(dmg, src, type);
    }

    @Override
    public void die(Object cause) {
        //血量清空时进入投降状态，不触发正常死亡流程
        if (surrendered) {
            return;
        }
        surrender();
    }

    private void surrender() {
        if (surrendered) {
            return;
        }
        surrendered = true;
        //投降时把偷来的物品掉在脚边
        dropStolenItem();
        //保留1点生命，避免其他系统把飞贼当作已死亡单位
        HP = 1;
        //转为中立单位，玩家点击时触发交互而不是攻击
        alignment = Alignment.NEUTRAL;
        state = PASSIVE;
        enemy = null;

        if (sprite != null) {
            if (sprite instanceof NimbleThiefSprite) {
                ((NimbleThiefSprite) sprite).playSurrender();
            }
            sprite.showStatus(CharSprite.NEUTRAL, Messages.get(this, "surrender"));
        }
    }

    @Override
    protected boolean act() {
        if (surrendered) {
            //剧情已经开启时，若因读档/切场景导致未及时离场，则在这里补做离场
            if (Statistics.Tomb_Reach) {
                vanishAfterDialogue();
                return true;
            }
            //玩家拒绝后应遁入烟雾消失，读档等情况下在这里补做
            if (Statistics.nimbleThiefFloor == -1) {
                vanishInSmoke();
                return true;
            }
            //保证重新读档或精灵重建后仍保持投降动画
            if (sprite instanceof NimbleThiefSprite) {
                NimbleThiefSprite s = (NimbleThiefSprite) sprite;
                if (!s.isSurrendered()) {
                    s.playSurrender();
                }
            }
            if (sprite != null && Dungeon.hero != null) {
                sprite.turnTo(pos, Dungeon.hero.pos);
            }
            spend(TICK);
            return true;
        }
        return super.act();
    }

    @Override
    public boolean interact(Char c) {
        if (!surrendered) {
            return super.interact(c);
        }

        if (sprite != null) {
            sprite.turnTo(pos, c.pos);
        }

        //剧情已经完成，飞贼即将离开（或正在读档恢复中）
        if (Statistics.Tomb_Reach || Statistics.nimbleThiefFloor == -1) {
            if (Statistics.Tomb_Reach && sprite != null) {
                sprite.showStatus(CharSprite.DEFAULT, Messages.get(this, "wait"));
            }
            return true;
        }

        Game.runOnRenderThread(new Callback() {
            private int retries = 0;

            @Override
            public void call() {
                if (GameScene.scene == null) {
                    if (retries++ < 10) {
                        Game.runOnRenderThread(this);
                    }
                    return;
                }
                GameScene.show(new WndDialog(new NimbleThiefPlot(NimbleThief.this), false));
            }
        });
        return true;
    }

    private void dropStolenItem() {
        if (item == null) {
            return;
        }
        Item stolen = item;
        item = null;
        Dungeon.level.drop(stolen, pos).sprite.drop();
        if (stolen instanceof Honeypot.ShatteredPot) {
            ((Honeypot.ShatteredPot) stolen).dropPot(this, pos);
        }
        GLog.w(Messages.get(this, "drops", stolen.name()));
    }

    /**
     * 对话结束后离开当前楼层，不计入击杀、不提供经验与掉落。
     */
    public void vanishAfterDialogue() {
        if (removed) {
            return;
        }
        removed = true;
        if (sprite != null) {
            CellEmitter.get(pos).burst(ElmoParticle.FACTORY, 6);
            sprite.killAndErase();
        }
        destroy();
    }

    /**
     * 在烟雾中消失（玩家拒绝剧情时使用）。
     */
    public void vanishInSmoke() {
        if (removed) {
            return;
        }
        removed = true;
        if (sprite != null) {
            CellEmitter.get(pos).burst(SmokeParticle.FACTORY, 24);
            Sample.INSTANCE.play(Assets.Sounds.PUFF);
            sprite.killAndErase();
        }
        destroy();
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(SURRENDERED, surrendered);
        bundle.put(ITEM, item);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        surrendered = bundle.getBoolean(SURRENDERED);
        item = (Item) bundle.get(ITEM);
        if (surrendered) {
            HP = Math.max(HP, 1);
            alignment = Alignment.NEUTRAL;
            state = PASSIVE;
        }
    }

    /**
     * 偷到东西后若再次进入游荡状态，重新转入逃跑。
     */
    public class Wandering extends Mob.Wandering {
        @Override
        public boolean act(boolean enemyInFOV, boolean justAlerted) {
            super.act(enemyInFOV, justAlerted);

            if (state == HUNTING && item != null) {
                state = FLEEING;
            }

            return true;
        }
    }

    /**
     * 逃跑行为：带着偷来的物品脱离视野后传送到远处，物品随之遗失。
     * 这与普通盗贼的逃跑逻辑一致。
     */
    public class Fleeing extends Mob.Fleeing {
        @Override
        protected void escaped() {
            if (item == null) {
                state = WANDERING;
                return;
            }

            if (!Dungeon.level.heroFOV[pos]
                    && Dungeon.level.distance(Dungeon.hero.pos, pos) >= 6) {

                int count = 32;
                int newPos;
                do {
                    newPos = Dungeon.level.randomRespawnCell(NimbleThief.this);
                    if (count-- <= 0) {
                        break;
                    }
                } while (newPos == -1 || Dungeon.level.heroFOV[newPos]
                        || Dungeon.level.distance(newPos, pos) < (count / 3));

                if (newPos != -1) {
                    pos = newPos;
                    if (sprite != null) {
                        sprite.place(pos);
                        sprite.visible = Dungeon.level.heroFOV[pos];
                    }
                    if (Dungeon.level.heroFOV[pos]) {
                        CellEmitter.get(pos).burst(Speck.factory(Speck.WOOL), 6);
                    }
                }

                if (item != null) {
                    GLog.n(Messages.get(NimbleThief.this, "escapes", item.name()));
                }
                item = null;
                state = WANDERING;
            } else {
                //尚未来得及逃远/仍在视野内时继续逃跑，之后再次尝试脱身
                state = FLEEING;
            }
        }
    }
}
