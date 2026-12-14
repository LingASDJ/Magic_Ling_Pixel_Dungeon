package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.zero.normal;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ChrisGift;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.zero.FiveYearsNPC;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.plot.fiveyears.ChocoPlot;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ChocoSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndDialog;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Choco extends FiveYearsNPC {

    {
        spriteClass = ChocoSprite.class;
        plot1 = new ChocoPlot();
    }

    @Override
    public boolean interact(Char c) {
        sprite.turnTo(pos, c.pos);
        Game.runOnRenderThread(() -> GameScene.show(new WndDialog(plot1, false)));
        first = false;
        return true;
    }

    /** 雪夜猎礼委托的运行内状态，随存档保存。 */
    public static class Quest {

        private static boolean accepted;
        private static int giftDepth = -1;
        private static boolean spawned;
        private static boolean completed;
        private static boolean rewardClaimed;

        public static boolean isAccepted() {
            return accepted;
        }

        public static void start() {
            if (accepted) return;
            accepted = true;
            completed = false;
            spawned = false;
            giftDepth = Random.IntRange(1, 4);
        }

        public static void complete() {
            completed = true;
        }

        public static boolean isRewardClaimed() {
            return rewardClaimed;
        }

        public static void markRewardClaimed() {
            rewardClaimed = true;
        }

        public static void reset() {
            accepted = false;
            giftDepth = -1;
            spawned = false;
            completed = false;
            rewardClaimed = false;
        }

        /**
         * 在换层时生成，而不是在 Level.create() 中生成：
         * 既能覆盖已生成楼层，也不会给查种器的关卡生成引入额外怪物或随机调用。
         */
        public static void spawnIfNeeded(Level level) {
            if (!accepted || completed || spawned || Dungeon.branch != 0 || Dungeon.depth != giftDepth) {
                return;
            }
            for (Mob mob : level.mobs) {
                if (mob instanceof ChrisGift) {
                    spawned = true;
                    return;
                }
            }

            ArrayList<Integer> candidates = new ArrayList<>();
            for (int cell = 0; cell < level.length(); cell++) {
                if (cell != Dungeon.hero.pos
                        && cell != level.entrance()
                        && cell != level.exit()
                        && level.passable[cell]
                        && !level.solid[cell]
                        && level.findMob(cell) == null
                        && level.traps.get(cell) == null
                        && level.plants.get(cell) == null) {
                    candidates.add(cell);
                }
            }
            if (candidates.isEmpty()) return;

            ChrisGift gift = new ChrisGift();
            gift.pos = Random.element(candidates);
            level.mobs.add(gift);
            spawned = true;
        }

        private static final String NODE = "choco_gift_quest";
        private static final String ACCEPTED = "accepted";
        private static final String GIFT_DEPTH = "gift_depth";
        private static final String SPAWNED = "spawned";
        private static final String COMPLETED = "completed";
        private static final String REWARD_CLAIMED = "reward_claimed";

        public static void storeInBundle(Bundle bundle) {
            Bundle node = new Bundle();
            node.put(ACCEPTED, accepted);
            node.put(GIFT_DEPTH, giftDepth);
            node.put(SPAWNED, spawned);
            node.put(COMPLETED, completed);
            node.put(REWARD_CLAIMED, rewardClaimed);
            bundle.put(NODE, node);
        }

        public static void restoreFromBundle(Bundle bundle) {
            Bundle node = bundle.getBundle(NODE);
            if (node.isNull()) {
                reset();
                return;
            }
            accepted = node.getBoolean(ACCEPTED);
            giftDepth = node.getInt(GIFT_DEPTH);
            spawned = node.getBoolean(SPAWNED);
            completed = node.getBoolean(COMPLETED);
            rewardClaimed = node.getBoolean(REWARD_CLAIMED);
        }
    }
}
