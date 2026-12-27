package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.Rankings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.custom.CollectRankings;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.services.daily.DailyImpl;
import com.shatteredpixel.shatteredpixeldungeon.services.daily.DailyService;
import com.shatteredpixel.shatteredpixeldungeon.services.daily.DailyUtils;
import com.shatteredpixel.shatteredpixeldungeon.services.daily.LeaderboardData;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSkins;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

/**
 * Player details for a daily leaderboard entry. The UUID is deliberately not
 * shown in the list itself; it appears here as small grey text under the name.
 */
public class WndLeaderboardEntry extends Window {

    private static final int WIDTH = 140;
    private static final int MARGIN = 6;

    /**
     * Opens the full game-log ranking detail (stats, talents, items, badges,
     * challenges) for a daily entry. Returns false when the entry has no
     * complete snapshot, in which case the compact fallback window is used.
     */
    public static boolean open(LeaderboardData.Entry entry) {
        Rankings.Record rec = buildRecord(entry);
        if (rec == null) return false;
        try {
            // WndRanking's StatsTab queries CollectRankings; initialize it like
            // RankingsScene does before opening a record.
            CollectRankings.INSTANCE.load();
            ShatteredPixelDungeon.scene().addToFront(new WndRanking(rec, entry));
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static final java.util.HashSet<String> loadingKeys = new java.util.HashSet<>();

    /**
     * Opens the full detail window. New servers omit game_data from list
     * responses; in that case the snapshot is fetched lazily by row id. Old
     * servers already include game_data, so no extra request is made.
     */
    public static void openOrFetch(final LeaderboardData.Entry entry, final boolean replay) {
        if (entry == null) return;
        if (entry.gameData != null && !entry.gameData.isEmpty()) {
            if (!open(entry)) showCompact(entry);
            return;
        }
        if (entry.id <= 0) {
            // No row id (old server / malformed response): use the compact window.
            showCompact(entry);
            return;
        }

        final String key = entry.id + ":" + replay;
        synchronized (loadingKeys) {
            if (!loadingKeys.add(key)) return;
        }

        final com.watabou.noosa.Scene ownerScene = ShatteredPixelDungeon.scene();
        if (ownerScene == null) {
            synchronized (loadingKeys) { loadingKeys.remove(key); }
            return;
        }
        final Window loading = new WndTitledMessage(Icons.get(Icons.INFO),
                Messages.get(WndLeaderboardEntry.class, "loading"),
                Messages.get(WndLeaderboardEntry.class, "loading"));
        ownerScene.addToFront(loading);

        DailyImpl.getService().fetchLeaderboardEntry(entry.id, replay,
                new DailyService.DailyResultCallback<LeaderboardData.Entry>() {
                    @Override
                    public void onSuccess(final LeaderboardData.Entry data) {
                        Game.runOnRenderThread(new Callback() {
                            @Override
                            public void call() {
                                synchronized (loadingKeys) { loadingKeys.remove(key); }
                                if (loading.parent == null
                                        || ShatteredPixelDungeon.scene() != ownerScene) return;
                                loading.hide();
                                if (data == null || data.gameData == null
                                        || data.gameData.isEmpty()) {
                                    showCompact(entry);
                                    return;
                                }
                                // Cache the snapshot on the list entry so a second
                                // click opens the full window without another request.
                                entry.gameData = data.gameData;
                                if (!open(entry)) showCompact(entry);
                            }
                        });
                    }

                    @Override
                    public void onFailure(final String error) {
                        Game.runOnRenderThread(new Callback() {
                            @Override
                            public void call() {
                                synchronized (loadingKeys) { loadingKeys.remove(key); }
                                if (loading.parent == null
                                        || ShatteredPixelDungeon.scene() != ownerScene) return;
                                loading.hide();
                                if (ShatteredPixelDungeon.scene() != null) {
                                    ShatteredPixelDungeon.scene().addToFront(
                                            new WndTitledMessage(Icons.get(Icons.WARNING),
                                                    Messages.get(WndLeaderboardEntry.class,
                                                            "load_failed"),
                                                    Messages.get(WndLeaderboardEntry.class,
                                                            "no_data")));
                                }
                            }
                        });
                    }
                });
    }

    private static void showCompact(LeaderboardData.Entry entry) {
        if (ShatteredPixelDungeon.scene() != null) {
            ShatteredPixelDungeon.scene().addToFront(new WndLeaderboardEntry(entry));
        }
    }

    private static Rankings.Record buildRecord(LeaderboardData.Entry entry) {
        if (entry == null || entry.gameData == null || entry.gameData.isEmpty()) return null;

        Bundle data;
        Bundle stats;
        boolean reconstructBadges;
        int resolvedSkin = entry.skin;
        int resolvedArmorTier = entry.armorTier;
        try {
            data = Bundle.fromString(entry.gameData);
            if (data == null || data.isNull()) return null;
            Bundle hero = data.getBundle("hero");
            if (hero == null || hero.isNull() || !hero.contains("class")) return null;

            // 旧服务端没有返回皮肤/护甲字段时，从结算快照中还原最终外观
            resolvedSkin = resolveSkin(entry, hero);
            resolvedArmorTier = resolveArmorTier(entry, hero);

            // The detail window title uses hero.name(); use the same multiplayer
            // name shown in the leaderboard row.
            if (entry.playerName != null && !entry.playerName.trim().isEmpty()) {
                hero.put("name", entry.playerName.trim());
                data.put("hero", hero);
            }

            // WndRanking expects the same game-data shape as local rankings:
            // nested stats/badges/handlers plus daily flags. The server snapshot
            // is flat, so clone it as the stats bundle and add empty extras.
            stats = Bundle.fromString(data.toString());
            data.put("stats", stats);

            // New daily snapshots carry the run's badges. Old snapshots do not,
            // so the detail window reconstructs them from the statistics.
            reconstructBadges = !(data.contains("badges")
                    && data.getBundle("badges").contains("badges"));
            if (reconstructBadges) {
                data.put("badges", new Bundle());
            }

            data.put("handlers", new Bundle());
            data.put("daily", true);
            data.put("daily_replay", entry.replay);
        } catch (Throwable t) {
            return null;
        }

        String date = entry.date == null || entry.date.isEmpty()
                ? DailyUtils.todayUtc() : entry.date;
        if (!data.contains("custom_seed")) data.put("custom_seed", date);

        Rankings.Record rec = new Rankings.Record();
        rec.gameData = data;
        rec.win = entry.won;
        rec.score = entry.score;
        // Keep the leaderboard row's score authoritative: the detail window
        // must show exactly the same number as the list.
        rec.authoritativeScore = entry.score;
        rec.heroClass = entry.heroClass == null ? HeroClass.WARRIOR : entry.heroClass;
        rec.armorTier = resolvedArmorTier;
        rec.skin = resolvedSkin;
        rec.herolevel = entry.heroLevel;
        rec.depth = entry.depth;
        rec.daily = true;
        rec.customSeed = date;
        rec.date = date;
        rec.version = entry.version == null ? "" : entry.version;
        rec.gameID = (entry.playerId == null ? "" : entry.playerId) + "-" + date;
        rec.playerId = entry.playerId == null ? "" : entry.playerId;
        rec.reconstructBadges = reconstructBadges;
        return rec;
    }

    public WndLeaderboardEntry(LeaderboardData.Entry entry) {
        super();

        float pos = MARGIN;

        // Selected hero avatar at the top-left, player name to its right.
        Bundle hero = heroBundle(entry);
        Image avatar = HeroSkins.dailyAvatar(entry.heroClass,
                resolveArmorTier(entry, hero), resolveSkin(entry, hero));
        HeroSkins.fitAvatar(avatar, HeroSkins.AVATAR_SLOT_SIZE, HeroSkins.AVATAR_SLOT_SIZE);
        avatar.x = MARGIN;
        avatar.y = pos;
        add(avatar);

        // 右上角举报按钮
        IconButton reportBtn = new IconButton(Icons.get(Icons.WARNING)) {
            @Override
            protected void onClick() {
                super.onClick();
                WndReportPlayer.open(entry);
            }

            @Override
            public String hoverText() {
                return Messages.get(WndLeaderboardEntry.class, "report");
            }
        };
        reportBtn.setRect(WIDTH - MARGIN - 16, MARGIN, 16, 16);
        add(reportBtn);

        float textX = MARGIN + avatar.width() + 4;
        float contentRight = WIDTH - MARGIN - 18;
        RenderedTextBlock name = PixelScene.renderTextBlock(
                entry.playerName == null ? "" : entry.playerName, 9);
        name.hardlight(TITLE_COLOR);
        name.maxWidth((int) Math.max(1, contentRight - textX));
        name.setPos(textX, pos);
        add(name);

        float headerBottom = Math.max(avatar.y + avatar.height(), name.bottom());
        if (entry.playerId != null && !entry.playerId.isEmpty()) {
            final String playerId = entry.playerId;
            final int uuidWidth = (int) Math.max(1, contentRight - textX);
            final RenderedTextBlock uuid = PixelScene.renderTextBlock(
                    Messages.get(this, "uuid") + ": " + playerId + " "
                            + Messages.get(this, "uuid_copy_hint"), 6);
            uuid.hardlight(0x888888);
            uuid.maxWidth(uuidWidth);
            uuid.setPos(textX, name.bottom() + 1);
            add(uuid);

            // 整行 UUID 可点击复制，方便管理员在服务器端执行 /ban。
            Button copy = new Button() {
                @Override
                protected void onClick() {
                    if (Gdx.app != null && Gdx.app.getClipboard() != null) {
                        Gdx.app.getClipboard().setContents(playerId);
                    }
                    uuid.text(Messages.get(WndLeaderboardEntry.class, "uuid_copied"));
                    uuid.hardlight(0x88FF88);
                    uuid.maxWidth(uuidWidth);
                }
            };
            copy.setRect(textX, name.bottom() + 1, uuidWidth, uuid.height());
            add(copy);

            headerBottom = Math.max(headerBottom, uuid.bottom());
        }
        pos = headerBottom + 4;

        // Challenge count/content is intentionally not shown: every player
        // receives the same daily configuration.
        pos = addRow("rank", Integer.toString(entry.rank), pos);
        pos = addRow("score", Integer.toString(entry.score), pos);
        pos = addRow("depth", Integer.toString(entry.depth), pos);
        pos = addRow("won", Messages.get(this, entry.won ? "yes" : "no"), pos);

        resize(WIDTH, (int) Math.ceil(pos) + MARGIN);
    }

    /** 解析结算快照中的英雄 Bundle；没有快照时返回 null。 */
    private static Bundle heroBundle(LeaderboardData.Entry entry) {
        if (entry == null || entry.gameData == null || entry.gameData.isEmpty()) return null;
        try {
            Bundle data = Bundle.fromString(entry.gameData);
            if (data == null || data.isNull()) return null;
            return data.getBundle("hero");
        } catch (Throwable t) {
            return null;
        }
    }

    /** 结算皮肤：优先接口字段，其次从结算快照的 hero.skin 读取。 */
    private static int resolveSkin(LeaderboardData.Entry entry, Bundle hero) {
        if (entry != null && entry.skin > 0) return entry.skin;
        if (hero != null && !hero.isNull() && hero.contains("skin")) {
            return Math.max(0, hero.getInt("skin"));
        }
        return 0;
    }

    /** 结算护甲外观：优先接口字段，其次从结算快照读取；无数据返回 0。 */
    private static int resolveArmorTier(LeaderboardData.Entry entry, Bundle hero) {
        if (entry != null && entry.armorTier > 0) return entry.armorTier;
        return armorTierFromHero(hero);
    }

    /** 从英雄快照的装备中解析护甲外观 tier；ClassArmor 固定为 7。 */
    private static int armorTierFromHero(Bundle hero) {
        if (hero == null || hero.isNull()) return 0;

        if (hero.contains("tier")) {
            int tier = hero.getInt("tier");
            if (tier > 0) return tier;
        }

        Bundle belongings = hero.getBundle("belongings");
        Bundle armor = (belongings != null && !belongings.isNull())
                ? belongings.getBundle("armor") : null;
        if (armor == null || armor.isNull()) {
            armor = hero.getBundle("armor"); // 兼容旧格式
        }
        if (armor == null || armor.isNull()) return 0;

        // ClassArmor 存档时会写入 armortier，英雄外观统一使用 ClassArmor tier
        if (armor.contains("armortier")) return HeroSkins.CLASS_ARMOR_TIER;

        String className = armor.getString("__className");
        if (className == null) return 0;
        int dot = className.lastIndexOf('.');
        String simple = dot >= 0 ? className.substring(dot + 1) : className;
        switch (simple) {
            case "ClothArmor": return 1;
            case "LeatherArmor": return 2;
            case "MailArmor": return 3;
            case "ScaleArmor": return 4;
            case "PlateArmor": return 5;
            case "LamellarArmor": return 6;
            case "AncityArmor": return 8;
            default: return 0;
        }
    }

    private float addRow(String key, String value, float y) {
        RenderedTextBlock label = PixelScene.renderTextBlock(Messages.get(this, key), 7);
        label.hardlight(TITLE_COLOR);
        label.setPos(MARGIN, y);
        add(label);

        RenderedTextBlock text = PixelScene.renderTextBlock(value, 7);
        text.hardlight(0xDDDDDD);
        text.maxWidth(WIDTH / 2 - MARGIN);
        text.setPos(WIDTH / 2f, y);
        add(text);

        return Math.max(label.bottom(), text.bottom()) + 2;
    }
}
