package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.DemonicPossession;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.DemonicBurstFx;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import java.util.ArrayList;

/**
 * 挂在英雄身上的恶魔旨意追踪器：记录被侵蚀的单位，
 * 任意一个被侵蚀单位死亡时，把侵蚀扩散给周围 7*7 的同阵营单位。
 */
public class DemonicWillTracker extends Buff {

    {
        type = buffType.POSITIVE;
    }

    /// 被侵蚀单位：id 与最后一格位置
    public ArrayList<Integer> ids = new ArrayList<>();
    public ArrayList<Integer> positions = new ArrayList<>();

    public int durationTurns = 8;
    public int effectTurns = 2;
    public int drainPoints = 0;
    public int spreadRange = 3;
    public int depth = Dungeon.depth;

    public void setup(int durationTurns, int effectTurns, int drainPoints, int spreadRange) {
        this.durationTurns = durationTurns;
        this.effectTurns = effectTurns;
        this.drainPoints = drainPoints;
        this.spreadRange = spreadRange;
    }

    public void mark(Char ch) {
        if (ch == null) return;
        int idx = ids.indexOf(ch.id());
        if (idx >= 0) {
            positions.set(idx, ch.pos);
        } else {
            ids.add(ch.id());
            positions.add(ch.pos);
        }
    }

    public boolean unmark(int id) {
        int idx = ids.indexOf(id);
        if (idx < 0) return false;
        ids.remove(idx);
        positions.remove(idx);
        return true;
    }

    @Override
    public boolean act() {
        if (Dungeon.depth != depth) {
            ids.clear();
            positions.clear();
            depth = Dungeon.depth;
        }
        for (int i = ids.size() - 1; i >= 0; i--) {
            Actor found = Actor.findById(ids.get(i));
            Char ch = found instanceof Char ? (Char) found : null;
            if (ch != null) {
                positions.set(i, ch.pos);
                if (ch.isAlive()) {
                    // 侵蚀已经结束：不再追踪，之后死亡也不会触发扩散和死亡效果
                    if (ch.buff(DemonicPossession.class) == null) {
                        ids.remove(i);
                        positions.remove(i);
                    }
                    continue;
                }
                // 死亡时仍然带着侵蚀，才扩散
                if (ch.buff(DemonicPossession.class) == null) {
                    ids.remove(i);
                    positions.remove(i);
                    continue;
                }
            }
            ids.remove(i);
            int pos = positions.remove(i);
            spreadFrom(pos);
        }
        spend(TICK);
        return true;
    }

    /// 从死亡位置向周围 7*7 扩散侵蚀
    public static void trySpreadFrom(Char dead) {
        if (dead == null || dead.buff(DemonicPossession.class) == null) return;
        DemonicWillTracker tracker = Dungeon.hero == null ? null
                : Dungeon.hero.buff(DemonicWillTracker.class);
        if (tracker != null && tracker.unmark(dead.id())) {
            tracker.spreadFrom(dead.pos);
        }
    }

    private void spreadFrom(int pos) {
        if (Dungeon.level == null) return;

        // 侵蚀扩散：从死亡位置向外爆发覆盖 7×7 的暗红波纹
        DemonicBurstFx.play(pos, (2 * spreadRange + 1) * DungeonTilemap.SIZE);

        int total = 0;
        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (mob.isAlive() && mob.alignment == Char.Alignment.ENEMY
                    && inSquare(pos, mob.pos, spreadRange)) {
                Buff.affect(mob, DemonicPossession.class)
                        .setup(durationTurns, effectTurns, drainPoints);
                mark(mob);
                total++;
            }
        }
        if (total > 0) {
            GLog.i(
                    Messages.get(DemonicWillTracker.class, "spread", total));
        }
    }

    private boolean inSquare(int a, int b, int radius) {
        int w = Dungeon.level.width();
        int ax = a % w, ay = a / w;
        int bx = b % w, by = b / w;
        return Math.abs(ax - bx) <= radius && Math.abs(ay - by) <= radius;
    }

    @Override
    public int icon() {
        return BuffIndicator.NONE;
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc", ids.size());
    }

    private static final String IDS = "ids";
    private static final String POSITIONS = "positions";
    private static final String DURATION_TURNS = "durationturns";
    private static final String EFFECT_TURNS = "effectturns";
    private static final String DRAIN = "drain";
    private static final String RANGE = "range";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(IDS, ints(ids));
        bundle.put(POSITIONS, ints(positions));
        bundle.put(DURATION_TURNS, durationTurns);
        bundle.put(EFFECT_TURNS, effectTurns);
        bundle.put(DRAIN, drainPoints);
        bundle.put(RANGE, spreadRange);
        bundle.put("depth", depth);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        ids = list(bundle.getIntArray(IDS));
        positions = list(bundle.getIntArray(POSITIONS));
        durationTurns = bundle.contains(DURATION_TURNS) ? bundle.getInt(DURATION_TURNS) : 8;
        effectTurns = bundle.getInt(EFFECT_TURNS);
        drainPoints = bundle.getInt(DRAIN);
        spreadRange = bundle.getInt(RANGE);
        depth = bundle.getInt("depth");
    }

    private static int[] ints(ArrayList<Integer> list) {
        int[] arr = new int[list.size()];
        for (int i = 0; i < arr.length; i++) arr[i] = list.get(i);
        return arr;
    }

    private static ArrayList<Integer> list(int[] arr) {
        ArrayList<Integer> out = new ArrayList<>();
        if (arr != null) for (int v : arr) out.add(v);
        return out;
    }
}
