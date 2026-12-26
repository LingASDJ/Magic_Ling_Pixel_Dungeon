package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.QuickSlot;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.services.daily.DailyIdentity;
import com.shatteredpixel.shatteredpixeldungeon.services.daily.DailyImpl;
import com.shatteredpixel.shatteredpixeldungeon.services.daily.DailyService;
import com.shatteredpixel.shatteredpixeldungeon.services.daily.DailyUtils;
import com.shatteredpixel.shatteredpixeldungeon.services.daily.SubmitResultData;
import com.shatteredpixel.shatteredpixeldungeon.utils.PreviewMode;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.UUID;

/**
 * 每日挑战实时追踪 buff。
 *
 * <p>每日挑战期间挂在英雄身上，按回合记录完整状态，并记录英雄动作、物品使用、
 * 拾取/丢弃、受伤等事件；事件以批次形式实时上传到服务端，供管理员核实举报。</p>
 *
 * <p>该 buff 不显示图标、不公告、不影响任何玩法计算，也不会改变角色属性。</p>
 */
public class DailyTracker extends Buff {

    /** 每次上传的常规事件数量。 */
    private static final int BATCH_SIZE = 24;
    /** 强制上传时单批最大值（服务端也限制单批 200 条）。 */
    private static final int MAX_BATCH_SIZE = 100;
    /** 常规上传间隔，避免每个动作都立刻发一次请求。 */
    private static final long FLUSH_INTERVAL_MS = 1500L;
    /** 请求超时恢复时间；服务端按 seq 去重，重复上传是安全的。 */
    private static final long SEND_TIMEOUT_MS = 20000L;
    /** 离线时最多保留的待上传事件数，超过后丢弃最早的事件。 */
    private static final int MAX_PENDING = 8000;

    private String sessionId = "";
    private int seq = 0;
    private int turns = 0;
    private int lastDepth = -1;

    private final transient ArrayList<JSONObject> pending = new ArrayList<>();
    private transient boolean sending = false;
    private transient long lastFlushAt = 0L;
    private transient long lastSendStartedAt = 0L;

    {
        actPriority = VFX_PRIO - 2;
        type = buffType.NEUTRAL;
        revivePersists = true;
    }

    /** 确保当前每日挑战英雄拥有追踪 buff。 */
    public static DailyTracker ensure(Hero hero) {
        if (hero == null || hero != Dungeon.hero || !Dungeon.daily || PreviewMode.active()) {
            return null;
        }
        DailyTracker tracker = hero.buff(DailyTracker.class);
        if (tracker == null) {
            tracker = Buff.affect(hero, DailyTracker.class);
        }
        if (tracker != null && tracker.seq == 0) {
            tracker.startRun();
        }
        return tracker;
    }

    private boolean canTrack() {
        return target instanceof Hero && target == Dungeon.hero
                && Dungeon.daily && !PreviewMode.active();
    }

    @Override
    public boolean attachTo(Char target) {
        if (!(target instanceof Hero)) return false;
        if (!super.attachTo(target)) return false;
        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = UUID.randomUUID().toString();
        }
        if (canTrack()) {
            if (seq == 0) {
                startRun();
            } else {
                recordNow("session_resume", captureState(false));
            }
        }
        return true;
    }

    private synchronized void startRun() {
        if (seq > 0 || !canTrack()) return;
        JSONObject data = captureState(true);
        Hero hero = (Hero) target;
        try {
            data.put("heroClass", hero.heroClass == null ? "" : hero.heroClass.name());
            data.put("skin", hero.skinIndex());
            data.put("seed", Dungeon.seed);
            data.put("date", Dungeon.customSeedText == null ? "" : Dungeon.customSeedText);
            data.put("replay", Dungeon.dailyReplay);
            data.put("version", Game.version == null ? "" : Game.version);
            data.put("playerId", DailyIdentity.getPlayerId());
        } catch (Throwable ignored) {
        }
        lastDepth = Dungeon.depth;
        recordNow("run_start", data);
    }

    @Override
    public boolean act() {
        if (!Dungeon.daily) {
            detach();
            return true;
        }
        if (canTrack()) {
            if (lastDepth != Dungeon.depth) {
                JSONObject data = captureState(true);
                try {
                    data.put("from", lastDepth);
                    data.put("to", Dungeon.depth);
                } catch (Throwable ignored) {
                }
                lastDepth = Dungeon.depth;
                recordNow("depth_change", data);
            }
            turns++;
            recordNow("turn", captureState(turns % 20 == 0));
        }
        spend(TICK);
        return true;
    }

    @Override
    public void detach() {
        if (canTrack() && seq > 0) {
            recordNow("session_end", captureState(true));
            scheduleFlush(true);
        }
        super.detach();
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("daily_session", sessionId);
        bundle.put("daily_seq", seq);
        bundle.put("daily_turns", turns);
        bundle.put("daily_last_depth", lastDepth);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        sessionId = bundle.getString("daily_session");
        seq = bundle.getInt("daily_seq");
        turns = bundle.getInt("daily_turns");
        lastDepth = bundle.contains("daily_last_depth")
                ? bundle.getInt("daily_last_depth") : -1;
    }

    private synchronized void recordNow(String type, JSONObject data) {
        if (!canTrack()) return;
        try {
            JSONObject event = new JSONObject();
            event.put("seq", ++seq);
            event.put("type", type == null ? "" : type);
            event.put("time", System.currentTimeMillis());
            event.put("turn", (double) Statistics.duration);
            event.put("depth", Dungeon.depth);
            event.put("data", data == null ? new JSONObject() : data);
            pending.add(event);
            while (pending.size() > MAX_PENDING) {
                pending.remove(0);
            }
        } catch (Throwable ignored) {
            return;
        }
        scheduleFlush(false);
    }

    private void scheduleFlush(boolean force) {
        final ArrayList<JSONObject> batch;
        final String playerId;
        final String date;
        final boolean replay;
        final String sid;

        synchronized (this) {
            if (pending.isEmpty()) return;
            if (!canTrack() && !force) return;

            long now = System.currentTimeMillis();
            if (sending) {
                if (now - lastSendStartedAt < SEND_TIMEOUT_MS) return;
                // 上一次请求长时间无响应：允许重新发送，服务端按 seq 去重。
                sending = false;
            }
            if (!force && pending.size() < BATCH_SIZE
                    && now - lastFlushAt < FLUSH_INTERVAL_MS) {
                return;
            }

            int count = Math.min(pending.size(), force ? MAX_BATCH_SIZE : BATCH_SIZE);
            batch = new ArrayList<>(pending.subList(0, count));
            sending = true;
            lastSendStartedAt = now;
            lastFlushAt = now;

            playerId = DailyIdentity.getPlayerId();
            date = (Dungeon.customSeedText != null && !Dungeon.customSeedText.isEmpty())
                    ? Dungeon.customSeedText : DailyUtils.todayUtc();
            replay = Dungeon.dailyReplay;
            sid = sessionId;
        }

        JSONArray arr = new JSONArray();
        for (JSONObject event : batch) {
            arr.put(event);
        }

        try {
            DailyImpl.getService().trackEvents(playerId, date, replay, sid, arr.toString(),
                    new DailyService.DailyResultCallback<SubmitResultData>() {
                        @Override
                        public void onSuccess(final SubmitResultData result) {
                            final boolean ok = result != null && result.isSuccess();
                            Game.runOnRenderThread(() -> finishSend(ok, batch));
                        }

                        @Override
                        public void onFailure(String error) {
                            Game.runOnRenderThread(() -> finishSend(false, batch));
                        }
                    });
        } catch (Throwable ignored) {
            synchronized (this) {
                sending = false;
            }
        }
    }

    private void finishSend(boolean ok, ArrayList<JSONObject> batch) {
        synchronized (this) {
            if (ok) {
                HashSet<Integer> done = new HashSet<>();
                for (JSONObject event : batch) {
                    done.add(event.optInt("seq", -1));
                }
                pending.removeIf(event -> done.contains(event.optInt("seq", -1)));
            }
            sending = false;
        }
        if (ok) scheduleFlush(false);
    }

    private static DailyTracker trackerFor(Hero hero) {
        if (hero == null || hero != Dungeon.hero || !Dungeon.daily || PreviewMode.active()) {
            return null;
        }
        return hero.buff(DailyTracker.class);
    }

    // ===================== 事件记录入口 =====================

    /** Hero.act() 完成一次主动动作后记录。 */
    public static void onHeroAction(Hero hero, HeroAction action, boolean result) {
        DailyTracker tracker = trackerFor(hero);
        if (tracker == null) return;
        JSONObject data = tracker.captureState(false);
        try {
            data.put("action", action == null ? "none" : action.getClass().getSimpleName());
            data.put("result", result);
            if (action != null) data.put("dst", action.dst);
            if (action instanceof HeroAction.Attack) {
                data.put("target", charInfo(((HeroAction.Attack) action).target));
            } else if (action instanceof HeroAction.Interact) {
                data.put("target", charInfo(((HeroAction.Interact) action).ch));
            }
        } catch (Throwable ignored) {
        }
        tracker.recordNow("action", data);
    }

    /** 玩家使用/装备/丢弃/投掷物品时记录。 */
    public static void onItemUse(Hero hero, Item item, String action) {
        DailyTracker tracker = trackerFor(hero);
        if (tracker == null) return;
        JSONObject data = tracker.captureState(false);
        try {
            data.put("item", itemInfo(item));
            data.put("action", action == null ? "" : action);
        } catch (Throwable ignored) {
        }
        tracker.recordNow("item_use", data);
    }

    /** 拾取物品。 */
    public static void onPickup(Hero hero, Item item, int pos) {
        DailyTracker tracker = trackerFor(hero);
        if (tracker == null) return;
        JSONObject data = new JSONObject();
        try {
            data.put("item", itemInfo(item));
            data.put("pos", pos);
        } catch (Throwable ignored) {
        }
        tracker.recordNow("pickup", data);
    }

    /** 丢弃/投掷物品。 */
    public static void onDrop(Hero hero, Item item, boolean thrown) {
        DailyTracker tracker = trackerFor(hero);
        if (tracker == null) return;
        JSONObject data = new JSONObject();
        try {
            data.put("item", itemInfo(item));
            data.put("thrown", thrown);
            data.put("pos", hero == null ? -1 : hero.pos);
        } catch (Throwable ignored) {
        }
        tracker.recordNow(thrown ? "throw" : "drop", data);
    }

    /** 任意角色受伤（包括英雄受伤、英雄对怪物造成伤害）。 */
    public static void onDamage(Char victim, Object src, int dmg, int hpBefore, int hpAfter,
                                Char.DamageType type) {
        Hero hero = Dungeon.hero;
        DailyTracker tracker = trackerFor(hero);
        if (tracker == null || victim == null) return;
        JSONObject data = new JSONObject();
        try {
            data.put("victim", charInfo(victim));
            data.put("source", srcInfo(src));
            data.put("damage", dmg);
            data.put("hpBefore", hpBefore);
            data.put("hpAfter", hpAfter);
            data.put("type", type == null ? "" : type.name());
            data.put("heroPos", hero.pos);
        } catch (Throwable ignored) {
        }
        tracker.recordNow("damage", data);
    }

    /** 结算/死亡时记录最终状态并尽量上传剩余事件。 */
    public static void onRunEnd(boolean won) {
        Hero hero = Dungeon.hero;
        DailyTracker tracker = trackerFor(hero);
        if (tracker == null) return;
        JSONObject data = tracker.captureState(true);
        try {
            data.put("won", won);
        } catch (Throwable ignored) {
        }
        tracker.recordNow("run_end", data);
        tracker.scheduleFlush(true);
    }

    // ===================== 状态快照 =====================

    private JSONObject captureState(boolean full) {
        JSONObject state = new JSONObject();
        if (!(target instanceof Hero)) return state;
        Hero hero = (Hero) target;
        try {
            state.put("depth", Dungeon.depth);
            state.put("branch", Dungeon.branch);
            state.put("pos", hero.pos);
            state.put("hp", hero.HP);
            state.put("ht", hero.HT);
            state.put("shield", hero.shielding());
            state.put("level", hero.lvl);
            state.put("exp", hero.exp);
            state.put("str", hero.STR());
            state.put("gold", Dungeon.gold);
            state.put("turns", (double) Statistics.duration);

            state.put("weapon", itemInfo(hero.belongings.weapon));
            state.put("armor", itemInfo(hero.belongings.armor));
            state.put("artifact", itemInfo(hero.belongings.artifact));
            state.put("misc", itemInfo(hero.belongings.misc));
            state.put("ring", itemInfo(hero.belongings.ring));
            state.put("secondWep", itemInfo(hero.belongings.secondWep));

            JSONArray quickSlots = new JSONArray();
            for (int i = 0; i < QuickSlot.SIZE; i++) {
                JSONObject slot = new JSONObject();
                slot.put("slot", i);
                slot.put("item", itemInfo(Dungeon.quickslot.getItem(i)));
                String action = Dungeon.quickslot.getSlotAction(i);
                slot.put("action", action == null ? "" : action);
                quickSlots.put(slot);
            }
            state.put("quickslots", quickSlots);

            JSONArray buffs = new JSONArray();
            for (Buff buff : hero.buffs()) {
                if (buff == this || buff == null) continue;
                buffs.put(buff.getClass().getSimpleName());
            }
            state.put("buffs", buffs);

            if (full && Dungeon.level != null) {
                JSONArray mobs = new JSONArray();
                int mobLimit = 150;
                for (Mob mob : Dungeon.level.mobs) {
                    if (mob == null || mobs.length() >= mobLimit) continue;
                    JSONObject m = new JSONObject();
                    m.put("class", mob.getClass().getSimpleName());
                    m.put("pos", mob.pos);
                    m.put("hp", mob.HP);
                    m.put("ht", mob.HT);
                    mobs.put(m);
                }
                state.put("mobs", mobs);

                JSONArray inventory = new JSONArray();
                if (hero.belongings.backpack != null) {
                    for (Item item : hero.belongings.backpack.items) {
                        if (item == null) continue;
                        inventory.put(itemInfo(item));
                        if (inventory.length() >= 200) break;
                    }
                }
                state.put("inventory", inventory);
            }
        } catch (Throwable ignored) {
        }
        return state;
    }

    private static JSONObject itemInfo(Item item) {
        if (item == null) return null;
        JSONObject o = new JSONObject();
        try {
            o.put("class", item.getClass().getSimpleName());
            String name = item.name();
            if (name != null) o.put("name", name);
            o.put("level", item.level());
            o.put("quantity", item.quantity());
            o.put("cursed", item.cursed);
        } catch (Throwable ignored) {
        }
        return o;
    }

    private static JSONObject charInfo(Char ch) {
        if (ch == null) return null;
        JSONObject o = new JSONObject();
        try {
            o.put("class", ch.getClass().getSimpleName());
            o.put("pos", ch.pos);
            o.put("hp", ch.HP);
            o.put("ht", ch.HT);
        } catch (Throwable ignored) {
        }
        return o;
    }

    private static JSONObject srcInfo(Object src) {
        if (src == null) return null;
        JSONObject o = new JSONObject();
        try {
            o.put("class", src.getClass().getSimpleName());
            if (src instanceof Char) {
                o.put("char", charInfo((Char) src));
            } else if (src instanceof Item) {
                o.put("item", itemInfo((Item) src));
            }
        } catch (Throwable ignored) {
        }
        return o;
    }
}
