package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.tomb;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.plot.NimbleThiefDefensePlot;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.NimbleThiefLaserBeam;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.NimbleThiefNpcSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndDialog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

import java.util.ArrayList;

/**
 * 古墓当铺中的飞贼（NPC形态）。
 *
 * 复用普通商人的交易功能，但使用飞贼的NPC精灵与对白。
 * 商店四角的柱子会组成防御阵地：有敌对怪物进入房间时，
 * 柱子会先向飞贼头顶上方汇聚能量，随后从那里发射激光消灭入侵者。
 */
public class NimbleThiefNPC extends Shopkeeper {

    /** 商店房间以飞贼为中心的半径（15x15 房间，中心到边界为 7 格） */
    private static final int SHOP_RADIUS = 7;

    /** 四柱蓄力持续回合数 */
    private static final int CHARGE_TURNS = 2;

    /** 持续蓄力光束宽度 */
    private static final float CONVERGENCE_WIDTH = 8f;

    /** 最终激光宽度与存在时间（之后淡出） */
    private static final float LASER_WIDTH = 14f;
    private static final float LASER_DURATION = 0.5f;

    private static final String DEFENSE_LINE_SAID = "defense_line_said";

    {
        spriteClass = NimbleThiefNpcSprite.class;
    }

    private int defenseCharge = 0;
    private int defenseTargetId = -1;
    private boolean defenseWitnessed = false;
    private boolean defenseLineSaid = false;
    private boolean defenseLinePending = false;

    private final ArrayList<NimbleThiefLaserBeam> convergenceBeams = new ArrayList<>();

    @Override
    protected boolean act() {
        boolean result = super.act();
        updateShopDefense();
        return result;
    }

    private void updateShopDefense() {
        if (Dungeon.level == null || Dungeon.hero == null || !Dungeon.hero.isAlive()) {
            return;
        }

        if (defenseCharge > 0) {
            Mob target = defenseTarget();
            if (target == null) {
                cancelDefense();
                return;
            }

            if (heroSees(target)) {
                defenseWitnessed = true;
            }

            if (defenseCharge > 1) {
                if (convergenceBeams.isEmpty()) {
                    startConvergence();
                }
                defenseCharge--;
                return;
            }

            stopConvergence();
            fireLaser(target);
            boolean watched = defenseWitnessed || heroSees(target);
            defenseCharge = 0;
            defenseTargetId = -1;
            defenseWitnessed = false;

            if (watched) {
                sayDefenseLine();
            }
            return;
        }

        Mob intruder = findIntruder();
        if (intruder != null) {
            defenseCharge = CHARGE_TURNS;
            defenseTargetId = intruder.id();
            defenseWitnessed = heroSees(intruder);
            startConvergence();
        }
    }

    private void cancelDefense() {
        stopConvergence();
        defenseCharge = 0;
        defenseTargetId = -1;
        defenseWitnessed = false;
    }

    private Mob defenseTarget() {
        if (defenseTargetId < 0) {
            return null;
        }
        Actor actor = Actor.findById(defenseTargetId);
        if (!(actor instanceof Mob)) {
            return null;
        }
        Mob target = (Mob) actor;
        if (target == this || !target.isAlive()) {
            return null;
        }
        return target;
    }

    private Mob findIntruder() {
        Mob nearest = null;
        int nearestDist = Integer.MAX_VALUE;

        for (Mob mob : Dungeon.level.mobs) {
            if (mob == this || !mob.isAlive() || mob.alignment != Alignment.ENEMY) {
                continue;
            }
            if (!insideShop(mob.pos)) {
                continue;
            }
            int dist = Dungeon.level.distance(pos, mob.pos);
            if (dist < nearestDist) {
                nearestDist = dist;
                nearest = mob;
            }
        }
        return nearest;
    }

    private boolean insideShop(int cell) {
        if (cell < 0) {
            return false;
        }
        int w = Dungeon.level.width();
        int cx = pos % w;
        int cy = pos / w;
        int x = cell % w;
        int y = cell / w;
        return Math.abs(x - cx) <= SHOP_RADIUS && Math.abs(y - cy) <= SHOP_RADIUS;
    }

    private boolean heroSees(Mob target) {
        if (Dungeon.level == null || Dungeon.level.heroFOV == null) {
            return false;
        }
        boolean seesThief = pos >= 0 && pos < Dungeon.level.heroFOV.length
                && Dungeon.level.heroFOV[pos];
        boolean seesTarget = target != null && target.pos >= 0
                && target.pos < Dungeon.level.heroFOV.length
                && Dungeon.level.heroFOV[target.pos];
        return seesThief || seesTarget;
    }

    private int[] pillarCells() {
        int w = Dungeon.level.width();
        int cx = pos % w;
        int cy = pos / w;
        return new int[]{
                (cx - 2) + (cy - 2) * w,
                (cx + 2) + (cy - 2) * w,
                (cx - 2) + (cy + 2) * w,
                (cx + 2) + (cy + 2) * w
        };
    }

    /**
     * 开始持续蓄力：四根柱子与飞贼头顶上方的能量点之间保持连续光束，
     * 直到发射激光或被取消。
     */
    private void startConvergence() {
        stopConvergence();
        if (sprite == null || sprite.parent == null) {
            return;
        }

        PointF center = overheadPoint();
        for (int pillar : pillarCells()) {
            if (Dungeon.level.map[pillar] != Terrain.STATUE) {
                continue;
            }
            PointF from = DungeonTilemap.raisedTileCenterToWorld(pillar);
            NimbleThiefLaserBeam beam = new NimbleThiefLaserBeam(from, center, CONVERGENCE_WIDTH, 0f);
            sprite.parent.add(beam);
            convergenceBeams.add(beam);
            CellEmitter.get(pillar).burst(SparkParticle.FACTORY, 4);
        }
        CellEmitter.get(pos).burst(SparkParticle.FACTORY, 8);
    }

    private void stopConvergence() {
        for (NimbleThiefLaserBeam beam : convergenceBeams) {
            beam.killAndErase();
        }
        convergenceBeams.clear();
    }

    /**
     * 能量汇聚完毕后，从飞贼头顶上方的能量点向入侵者发射激光。
     */
    private void fireLaser(Mob target) {
        if (sprite != null && sprite.parent != null) {
            PointF from = overheadPoint();
            PointF to = DungeonTilemap.raisedTileCenterToWorld(target.pos);
            sprite.parent.add(new NimbleThiefLaserBeam(from, to, LASER_WIDTH, LASER_DURATION));
            Sample.INSTANCE.play(Assets.Sounds.RAY);
            CellEmitter.get(target.pos).burst(SparkParticle.FACTORY, 12);
        }

        long amount = (long) target.HT * 100L + target.HP;
        int damage = amount > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) amount;

        //激光击杀不结算怪物掉落与经验，避免玩家通过当铺防御刷战利品或等级
        target.suppressDeathRewards = true;
        try {
            target.damage(Math.max(1, damage), this, DamageType.REAL);
        } finally {
            target.suppressDeathRewards = false;
        }
    }

    /**
     * 飞贼头顶上方的能量汇聚/激光发射点。
     * 激光并非从飞贼身上发出，而是从该高度向下方的入侵者发射。
     */
    private PointF overheadPoint() {
        PointF p = DungeonTilemap.raisedTileCenterToWorld(pos);
        p.y -= DungeonTilemap.SIZE * 0.4f;
        return p;
    }

    /**
     * 玩家目击激光防御时，飞贼会说出一段台词（每个存档仅一次）。
     */
    private void sayDefenseLine() {
        if (defenseLineSaid || defenseLinePending) {
            return;
        }
        defenseLinePending = true;

        Game.runOnRenderThread(new Callback() {
            private int retries = 0;

            @Override
            public void call() {
                if (GameScene.scene == null) {
                    if (retries++ < 10) {
                        Game.runOnRenderThread(this);
                    } else {
                        defenseLinePending = false;
                    }
                    return;
                }

                //玩家正在使用其他弹窗时，不强行打断；下次目击时再尝试
                if (GameScene.showingWindow()) {
                    defenseLinePending = false;
                    return;
                }

                defenseLineSaid = true;
                defenseLinePending = false;
                GameScene.show(new WndDialog(new NimbleThiefDefensePlot(), false));
            }
        });
    }

    @Override
    public String chatText() {
        return Messages.get(this, "chat");
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(DEFENSE_LINE_SAID, defenseLineSaid);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        defenseLineSaid = bundle.getBoolean(DEFENSE_LINE_SAID);
    }
}
