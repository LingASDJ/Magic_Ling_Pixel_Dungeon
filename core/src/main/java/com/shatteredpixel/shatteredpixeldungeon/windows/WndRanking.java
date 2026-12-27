/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2024 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.windows;

import static com.shatteredpixel.shatteredpixeldungeon.Challenges.MOREROOM;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Clipboard;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Conducts;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.QuickSlot;
import com.shatteredpixel.shatteredpixeldungeon.Rankings;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.custom.CollectRankings;
import com.shatteredpixel.shatteredpixeldungeon.custom.messages.M;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.NetIcons;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.services.daily.LeaderboardData;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSkins;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.text.HeroStat;
import com.shatteredpixel.shatteredpixeldungeon.ui.BadgesGrid;
import com.shatteredpixel.shatteredpixeldungeon.ui.BadgesList;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemSlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentsPane;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.shatteredpixel.shatteredpixeldungeon.utils.PreviewMode;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Bundle;
import com.watabou.utils.DeviceCompat;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class WndRanking extends WndTabbed {

    private static final int WIDTH = 115;
    private static final int HEIGHT = 144;

    /** 每日榜记录多一行 UUID；窗口按行高动态加高，避免内容压到页签。 */
    private int contentHeight = HEIGHT;

    private static WndRanking INSTANCE;

    private String gameID;
    private Rankings.Record record;
    /** 从每日/周排行榜打开时保留原始条目，用于右上角举报。 */
    private LeaderboardData.Entry reportEntry;
    /** 举报按钮只在第一个选项卡（统计）显示。 */
    private StyledButton reportButton;
    Clipboard clipboard;

    // 查看他人记录时，原版排行榜详情会把 Dungeon/Statistics/Badges.local
    // 临时换成记录里的数据。窗口关闭时必须恢复本机会话状态，否则查看别人
    // 的详情会污染自己的统计、徽章与当前对局状态。
    private Hero savedHero;
    private Bundle savedStats;
    private int savedChallenges;
    private Conducts.ConductStorage savedDlcs;
    private int savedInitialVersion;
    private long savedSeed;
    private String savedCustomSeedText = "";
    private boolean savedDaily;
    private boolean savedDailyReplay;
    private Level savedLevel;
    private boolean previewOpen = false;
    private boolean badgesPreviewOpen = false;

    // 物品页的滚动面板，用来区分“拖动滚动”与“点击查看物品”
    private ScrollPane itemScroll;

    private String seedType() {
        String seed;
        if (Dungeon.isChallenged(MOREROOM)) {
            seed = "B";
        } else {
            seed = "A";
        }
        return seed;
    }

    /**
     * 分数格式化，K/M/G缩写单位，向下取整(截断，不四舍五入)
     *
     * @param score 原始分数
     * @return 格式化字符串，例 3.80K / 135.19M / 2.10G
     */
    private String formatScore(long score) {
        if (score >= 1_000_000_000L) {
            double val = score / 1_000_000_000.0;
            val = Math.floor(val * 100) / 100.0;
            return String.format(Locale.US, "%.2fG", val);
        } else if (score >= 1_000_000L) {
            double val = score / 1_000_000.0;
            val = Math.floor(val * 100) / 100.0;
            return String.format(Locale.US, "%.2fM", val);
        } else if (score >= 1_000L) {
            double val = score / 1_000.0;
            val = Math.floor(val * 100) / 100.0;
            return String.format(Locale.US, "%.2fK", val);
        } else {
            return NumberFormat.getInstance(Locale.US).format(score);
        }
    }

    /** 详情窗口里的 UUID 行文案（含“点击复制”提示）。 */
    private static String uuidLine(String playerId) {
        return Messages.get(WndRanking.StatsTab.class, "uuid") + ": " + playerId
                + " " + Messages.get(WndRanking.StatsTab.class, "uuid_copy_hint");
    }

    /** 每日榜记录需要的额外窗口高度；本地记录返回 0。 */
    private static int uuidRowExtraHeight(String playerId) {
        if (playerId == null || playerId.isEmpty()) return 0;
        RenderedTextBlock measure = PixelScene.renderTextBlock(uuidLine(playerId), 6);
        measure.maxWidth(WIDTH - 4);
        // 行高 + 上边距 + GAP；多留 1px 兼容 GAP=4 的错误记录分支。
        return (int) Math.ceil(measure.height()) + 7;
    }

    public WndRanking(final Rankings.Record rec) {
        this(rec, null);
    }

    public WndRanking(final Rankings.Record rec, LeaderboardData.Entry reportEntry) {

        super();
        this.reportEntry = reportEntry;
        contentHeight = HEIGHT + uuidRowExtraHeight(rec.playerId);
        resize(WIDTH, contentHeight);
        clipboard = Gdx.app.getClipboard();
        if (INSTANCE != null) {
            INSTANCE.hide();
        }
        INSTANCE = this;

        this.gameID = rec.gameID;
        this.record = rec;

        // 记录里的英雄/统计/徽章是“展示数据”，不是本机状态。
        // 快照本机会话，加载期间禁止徽章解锁与技能按钮副作用，
        // 窗口销毁时再完整恢复（分数明细/复制种子在窗口打开期间仍读记录的
        // 全局字段，所以不能提前恢复）。
        saveSessionState();
        PreviewMode.begin();
        Badges.beginPreview();
        previewOpen = true;
        badgesPreviewOpen = true;

        boolean created = false;
        try {
            try {
                Badges.loadGlobal();
                Rankings.INSTANCE.loadGameData(rec);
                // 每日/周榜详情：以服务器榜单记录的成绩为准，避免详情页重算
                // 与列表行出现一分两值（旧记录/版本差异时尤其明显）。
                if (rec.authoritativeScore >= 0) {
                    rec.score = rec.authoritativeScore;
                    Statistics.totalScore = rec.authoritativeScore;
                }
                // Old daily snapshots have no badge bundle; rebuild the run's
                // achievements from the snapshot statistics for the badges tab.
                if (rec.reconstructBadges) {
                    Badges.reconstructLocalFromRecord(rec.depth, rec.win);
                }
                createControls();
            } catch (Exception e) {
                Game.reportException(new RuntimeException("Rankings Display Failed!", e));
                Dungeon.hero = null;
                createControls();
            }
            created = true;
        } finally {
            if (!created) {
                endPreview();
            }
        }
        // The badges tab is built in createControls(); from here on the local
        // badge set is no longer needed, so put the player's own set back
        // immediately (a lifecycle save must never capture the record's badges).
        endBadgesPreview();
    }

    /** 保存加载记录前的本机会话状态。 */
    private void saveSessionState() {
        savedHero = Dungeon.hero;
        savedStats = new Bundle();
        Statistics.storeInBundle(savedStats);
        savedChallenges = Dungeon.challenges;
        savedDlcs = Dungeon.dlcs;
        savedInitialVersion = Dungeon.initialVersion;
        savedSeed = Dungeon.seed;
        savedCustomSeedText = Dungeon.customSeedText;
        savedDaily = Dungeon.daily;
        savedDailyReplay = Dungeon.dailyReplay;
        savedLevel = Dungeon.level;
    }

    /** 恢复查看记录前的本机会话状态。 */
    private void restoreSessionState() {
        Dungeon.hero = savedHero;
        if (savedStats != null) {
            Statistics.restoreFromBundle(savedStats);
        }
        Dungeon.challenges = savedChallenges;
        Dungeon.dlcs = savedDlcs;
        Dungeon.initialVersion = savedInitialVersion;
        Dungeon.seed = savedSeed;
        Dungeon.customSeedText = savedCustomSeedText;
        Dungeon.daily = savedDaily;
        Dungeon.dailyReplay = savedDailyReplay;
        Dungeon.level = savedLevel;
    }

    /** 恢复本机徽章集合；重复调用安全。 */
    private void endBadgesPreview() {
        if (!badgesPreviewOpen) return;
        badgesPreviewOpen = false;
        Badges.endPreview();
    }

    /** 结束只读预览并恢复本机状态；重复调用安全。 */
    private void endPreview() {
        endBadgesPreview();
        if (!previewOpen) return;
        previewOpen = false;
        PreviewMode.end();
        restoreSessionState();
    }

    @Override
    public void destroy() {
        super.destroy();
        if (INSTANCE == this) {
            INSTANCE = null;
        }
        endPreview();
    }

    private void createControls() {

        if (Dungeon.hero != null) {
            Icons[] icons = {
                Icons.RANKINGS, Icons.TALENT, Icons.BACKPACK_LRG, Icons.BADGES, Icons.CHALLENGE_ON
            };
            Group[] pages = {
                new StatsTab(), new TalentsTab(), new ItemsTab(), new BadgesTab(), null
            };

            if (Dungeon.challenges != 0) pages[4] = new ChallengesTab();

            for (int i = 0; i < pages.length; i++) {

                if (pages[i] == null) {
                    break;
                }

                add(pages[i]);

                Tab tab = new RankingTab(icons[i], pages[i]);
                add(tab);
            }

            layoutTabs();

            select(0);
        } else {
            StatsTab tab = new StatsTab();
            add(tab);
        }

        addReportButton();
    }

    /** 每日/周排行榜详情右上角的举报按钮。 */
    private void addReportButton() {
        if (reportEntry == null) return;
        reportButton = new StyledButton(Chrome.Type.WINDOW,Messages.get(WndLeaderboardEntry.class, "report", 5)) {
            @Override
            protected void onClick() {
                super.onClick();
                WndReportPlayer.open(reportEntry);
            }

            @Override
            public String hoverText() {
                return Messages.get(WndLeaderboardEntry.class, "report");
            }
        };
        reportButton.icon(NetIcons.get(NetIcons.ALERT));
        reportButton.setRect(WIDTH - 36, 0, 40, 20);
        add(reportButton);
        updateReportButtonVisibility();
    }

    @Override
    public void select(Tab tab) {
        super.select(tab);
        updateReportButtonVisibility();
    }

    private void updateReportButtonVisibility() {
        if (reportButton == null) return;
        boolean firstTab = tabs.isEmpty() || selected == null || tabs.indexOf(selected) == 0;
        reportButton.visible = reportButton.active = firstTab;
    }

    private class RankingTab extends IconTab {

        private Group page;

        public RankingTab(Icons icon, Group page) {
            super(Icons.get(icon));
            this.page = page;
        }

        @Override
        protected void select(boolean value) {
            super.select(value);
            if (page != null) {
                page.visible = page.active = selected;
            }
        }
    }

    /** 当前记录的英雄头像；每日记录按最终皮肤/护甲解析，并为缺失数据回退到 ClassArmor。 */
    private Image recordAvatar() {
        Image avatar;
        if (record.daily) {
            avatar = HeroSkins.dailyAvatar(record.heroClass, record.armorTier, record.skin);
        } else {
            avatar = HeroSkins.avatarFor(record.heroClass, record.skin);
            if (avatar == null) {
                avatar = HeroSprite.avatar(record.heroClass, record.armorTier);
            }
        }
        HeroSkins.fitAvatar(avatar, HeroSkins.AVATAR_SLOT_SIZE, HeroSkins.AVATAR_SLOT_SIZE);
        return avatar;
    }

    private class StatsTab extends Group {

        private int GAP = 4;

        public StatsTab() {
            super();

            String name = Dungeon.hero == null ? "" : Dungeon.hero.className();
            IconTitle title = new IconTitle();
            title.icon(recordAvatar());
            if (Dungeon.hero == null) {
                // 对局数据无法还原时显示错误占位，避免用 null hero 崩溃
                title.label(Messages.get(WndRanking.class, "error"));
            } else if (Dungeon.hero.name().equals(Dungeon.hero.className())) {
                title.label(
                        Messages.get(this, "title", Dungeon.hero.lvl, name)
                                .toUpperCase(Locale.ENGLISH));
            } else {
                String csname =
                        Dungeon.hero.name()
                                + "\n"
                                + Messages.get(this, "title", Dungeon.hero.lvl, name)
                                        .toUpperCase(Locale.ENGLISH);
                title.label(csname);
            }

            title.color(16777028);
            title.setRect(0.0F, 0.0F, WIDTH - (reportEntry != null ? 18 : 0), 0.0F);
            add(title);
            float pos = title.bottom() + GAP;

            if (Dungeon.hero != null && Dungeon.seed != -1) {
                GAP--;
            }

            // float pos = title.bottom() + 1;

            RenderedTextBlock date = PixelScene.renderTextBlock(record.date, 7);
            date.hardlight(0xCCCCCC);
            date.setPos(0, pos);
            add(date);

            RenderedTextBlock version = PixelScene.renderTextBlock(record.version, 7);
            version.hardlight(0xCCCCCC);
            version.setPos(WIDTH - version.width(), pos);
            add(version);

            pos = date.bottom() + 5;

            // 每日/周榜记录：显示服务器记录的玩家 UUID，整行点击复制，
            // 方便管理员在服务端执行 /ban。
            if (record.playerId != null && !record.playerId.isEmpty()) {
                pos = uuidSlot(this, pos);
            }

            NumberFormat num = NumberFormat.getInstance(Locale.US);
            if (Dungeon.hero == null) {
                pos = statSlot(this, Messages.get(this, "score"), formatScore(record.score), pos);
                pos += GAP;
                Image errorIcon = Icons.WARNING.get();
                errorIcon.y = pos;
                add(errorIcon);
                RenderedTextBlock errorText =
                        PixelScene.renderTextBlock(Messages.get(WndRanking.class, "error"), 6);
                errorText.maxWidth((int) (WIDTH - errorIcon.width() - GAP));
                errorText.setPos(
                        errorIcon.width() + GAP,
                        pos + (errorIcon.height() - errorText.height()) / 2);
                add(errorText);
            } else {
                pos =
                        statSlot(
                                this,
                                Messages.get(this, "score"),
                                formatScore(Statistics.totalScore),
                                pos);
                IconButton scoreInfo =
                        new IconButton(Icons.get(Icons.INFO)) {
                            @Override
                            protected void onClick() {
                                super.onClick();
                                ShatteredPixelDungeon.scene().addToFront(new WndScoreBreakdown());
                            }
                        };
                scoreInfo.setSize(16, 16);
                scoreInfo.setPos(WIDTH - scoreInfo.width(), pos - 10 - GAP);
                add(scoreInfo);

                IconButton collectRecord =
                        new IconButton(Icons.get(Icons.TALENT)) {
                            @Override
                            protected void onClick() {
                                super.onClick();
                                if (CollectRankings.INSTANCE.isRecordCollected(record)) {
                                    CollectRankings.INSTANCE.removeRecord(record);
                                    ShatteredPixelDungeon.scene()
                                            .add(
                                                    new WndTitledMessage(
                                                            Icons.get(Icons.TALENT),
                                                            Messages.get(this, "no_card"),
                                                            Messages.get(this, "no_card_desc")));
                                } else {
                                    CollectRankings.INSTANCE.collectRecord(record);
                                    ShatteredPixelDungeon.scene()
                                            .add(
                                                    new WndTitledMessage(
                                                            Icons.get(Icons.TALENT),
                                                            Messages.get(this, "get_card"),
                                                            Messages.get(this, "get_card_desc")));
                                }
                                icon().alpha(
                                                CollectRankings.INSTANCE.isRecordCollected(record)
                                                        ? 1.0f
                                                        : 0.3f);
                            }
                        };
                collectRecord.setSize(16, 16);
                collectRecord.setPos(WIDTH - collectRecord.width(), scoreInfo.bottom() + GAP);
                collectRecord
                        .icon()
                        .alpha(CollectRankings.INSTANCE.isRecordCollected(record) ? 1.0f : 0.3f);
                add(collectRecord);

                pos += GAP;

                int strBonus = Dungeon.hero.STR() - Dungeon.hero.STR;
                if (strBonus > 0)
                    pos =
                            statSlot(
                                    this,
                                    Messages.get(this, "str"),
                                    Dungeon.hero.STR + " + " + strBonus,
                                    pos);
                else if (strBonus < 0)
                    pos =
                            statSlot(
                                    this,
                                    Messages.get(this, "str"),
                                    Dungeon.hero.STR + " - " + -strBonus,
                                    pos);
                else
                    pos =
                            statSlot(
                                    this,
                                    Messages.get(this, "str"),
                                    Integer.toString(Dungeon.hero.STR),
                                    pos);
                pos =
                        statSlot(
                                this,
                                Messages.get(this, "duration"),
                                num.format((int) Statistics.duration),
                                pos);

                if (Statistics.highestAscent == 0) {
                    pos =
                            statSlot(
                                    this,
                                    Messages.get(this, "depth"),
                                    num.format(Statistics.deepestFloor),
                                    pos);
                } else {
                    pos =
                            statSlot(
                                    this,
                                    Messages.get(this, "ascent"),
                                    num.format(Statistics.highestAscent),
                                    pos);
                }
                if (Dungeon.seed != -1) {
                    if (Dungeon.daily) {
                        if (Dungeon.dailyReplay) {
                            pos =
                                    statSlot(
                                            this,
                                            Messages.get(this, "replay_for"),
                                            "_" + Dungeon.customSeedText + "_",
                                            pos);
                        } else {
                            pos =
                                    statSlot(
                                            this,
                                            Messages.get(this, "daily_for"),
                                            "_" + Dungeon.customSeedText + "_",
                                            pos);
                        }
                    } else if (!Dungeon.customSeedText.isEmpty()) {
                        pos =
                                statSlot(
                                        this,
                                        Messages.get(this, "custom_seed"),
                                        "_" + Dungeon.customSeedText + "_",
                                        pos);
                    } else {
                        pos =
                                statSlot(
                                        this,
                                        Messages.get(this, "seed"),
                                        DungeonSeed.convertToCodeSafe(Dungeon.seed),
                                        pos);
                    }
                } else {
                    pos += GAP + 5;
                }

                pos += GAP;

                pos =
                        statSlot(
                                this,
                                Messages.get(this, "enemies"),
                                num.format(Statistics.enemiesSlain),
                                pos);
                pos =
                        statSlot(
                                this,
                                Messages.get(this, "gold"),
                                num.format(Statistics.goldCollected),
                                pos);
                pos =
                        statSlot(
                                this,
                                Messages.get(HeroStat.class, "challenges_type"),
                                String.valueOf(Dungeon.challenges),
                                pos);
                pos =
                        statSlot(
                                this,
                                Messages.get(this, "food"),
                                num.format(Statistics.foodEaten),
                                pos);
                pos =
                        statSlot(
                                this,
                                Messages.get(this, "alchemy"),
                                num.format(Statistics.itemsCrafted),
                                pos);
                pos = statSlot(this, Messages.get(this, "mode"), Messages.get(this, mode()), pos);
            }

            int buttontop = contentHeight - 16;

            if (Dungeon.hero != null
                    && Dungeon.seed != -1
                    && !Dungeon.daily
                    && (DeviceCompat.isDebug() || Badges.isUnlocked(Badges.Badge.VICTORY))) {
                final Image icon = Icons.get(Icons.SEED);
                RedButton btnSeed =
                        new RedButton(Messages.get(this, "copy_seed")) {
                            @Override
                            protected void onClick() {
                                super.onClick();
                                ShatteredPixelDungeon.scene()
                                        .addToFront(
                                                new WndOptions(
                                                        new Image(
                                                                new ItemSprite(
                                                                        ItemSpriteSheet
                                                                                .SEED_SKYBLUEFIRE)),
                                                        Messages.get(
                                                                WndRanking.StatsTab.this,
                                                                "copy_seed"),
                                                        Messages.get(
                                                                WndRanking.StatsTab.this,
                                                                "copy_seed_desc"),
                                                        Messages.get(
                                                                WndRanking.StatsTab.this,
                                                                "copy_seed_copy"),
                                                        Messages.get(
                                                                WndRanking.StatsTab.this,
                                                                "copy_seed_cancel")) {
                                                    @Override
                                                    protected void onSelect(int index) {
                                                        super.onSelect(index);
                                                        boolean seedType =
                                                                (Dungeon.challenges
                                                                                & Challenges
                                                                                        .MOREROOM)
                                                                        != 0;
                                                        if (index == 0) {
                                                            SPDSettings.customSeed(
                                                                    DungeonSeed.convertToCodeSafe(
                                                                            Dungeon.seed));
                                                            icon.hardlight(1f, 1.5f, 0.67f);
                                                            clipboard.setContents(
                                                                    M.L(
                                                                            WndGameInProgress.class,
                                                                            "seed_copy",
                                                                            record.customSeed
                                                                                            .isEmpty()
                                                                                    ? DungeonSeed
                                                                                            .convertToCodeSafe(
                                                                                                    Dungeon
                                                                                                            .seed)
                                                                                    : record.customSeed,
                                                                            (seedType ? "B" : "A"),
                                                                            record.version));
                                                        }
                                                    }
                                                });
                            }
                        };
                if (DungeonSeed.convertFromText(SPDSettings.customSeed()) == Dungeon.seed) {
                    icon.hardlight(1f, 1.5f, 0.67f);
                }
                btnSeed.icon(new Image(new ItemSprite(ItemSpriteSheet.SEED_SKYBLUEFIRE)));
                btnSeed.setRect(0, buttontop, 115, 16);
                add(btnSeed);
            }
        }

        private float uuidSlot(Group parent, float pos) {
            final String playerId = record.playerId;
            final int maxWidth = WIDTH - 4;
            final RenderedTextBlock uuid = PixelScene.renderTextBlock(uuidLine(playerId), 6);
            uuid.hardlight(0xAAAAAA);
            uuid.maxWidth(maxWidth);

            float h = uuid.height() + 3;
            ColorBlock bg = new ColorBlock(WIDTH, h, 0x223344);
            bg.alpha(0.7f);
            bg.x = 1;
            bg.y = pos;
            parent.add(bg);

            uuid.setPos(3, pos + 1);
            parent.add(uuid);

            Button copy = new Button() {
                @Override
                protected void onClick() {
                    if (clipboard != null) {
                        clipboard.setContents(playerId);
                    }
                    uuid.text(Messages.get(WndRanking.StatsTab.class, "uuid_copied"));
                    uuid.hardlight(0x88FF88);
                    uuid.maxWidth(maxWidth);
                }
            };
            copy.setRect(0, pos, WIDTH, h);
            parent.add(copy);

            return pos + h + GAP;
        }

        private float statSlot(Group parent, String label, String value, float pos) {

            RenderedTextBlock txt = PixelScene.renderTextBlock(label, 7);
            txt.setPos(0, pos);
            parent.add(txt);

            txt = PixelScene.renderTextBlock(value, 7);
            txt.setPos(WIDTH * 0.6f, pos);
            PixelScene.align(txt);
            parent.add(txt);

            return pos + GAP + txt.height();
        }
    }

    private String mode() {
        String mode;
        if (Statistics.bossRushMode) {
            mode = "BossRush";
        } else if (Statistics.RandMode) {
            mode = "RandMode";
        } else {
            mode = "Normal";
        }
        return mode;
    }

    private class TalentsTab extends Group {

        public TalentsTab() {
            super();

            camera = WndRanking.this.camera;

            int tiers = 1;
            if (Dungeon.hero.lvl >= 6) tiers++;
            if (Dungeon.hero.lvl >= 12 && Dungeon.hero.subClass != HeroSubClass.NONE) tiers++;
            if (Dungeon.hero.lvl >= 20 && Dungeon.hero.armorAbility != null) tiers++;
            while (Dungeon.hero.talents.size() > tiers) {
                Dungeon.hero.talents.remove(Dungeon.hero.talents.size() - 1);
            }

            // 使用排行榜记录英雄自身的等级/职业/护甲技能决定天赋层数，
            // 不再依赖观看者本机的徽章进度（否则查看他人记录时只会显示第 1 层）。
            TalentsPane p = new TalentsPane(TalentButton.Mode.INFO, Dungeon.hero);
            add(p);
            p.setPos(0, 0);
            p.setSize(WIDTH, contentHeight);
            p.setPos(0, 0);
        }
    }

    private class ItemsTab extends Group {

        // 快捷栏格子固定尺寸并按列换行：槽位数量增加后不再被压缩成一排，
        // 也不会出现数量/等级文字互相叠在一起的情况。
        private static final int QUICK_COLS = 4;
        private static final int QUICK_W = 27;
        private static final int QUICK_H = 23;
        private static final int QUICK_GAP = 1;

        private float pos;

        public ItemsTab() {
            super();

            // 本页在 createControls() 中是先构造、后加入窗口的，
            // 构造期还没有父级，必须先把窗口相机绑定到本页，
            // 否则 ScrollPane 首次布局时 camera() 为 null 会抛异常。
            camera = WndRanking.this.camera;

            // 物品与快捷栏的总高度可能超过窗口，用滚动面板承载，避免内容被裁掉
            ScrollPane pane = new ScrollPane(new Component());
            itemScroll = pane;
            Component content = pane.content();
            add(pane);
            pane.setRect(0, 0, WIDTH, contentHeight);

            Belongings stuff = Dungeon.hero.belongings;
            if (stuff.weapon != null) {
                addItem(content, stuff.weapon);
            }
            if (stuff.armor != null) {
                addItem(content, stuff.armor);
            }
            if (stuff.artifact != null) {
                addItem(content, stuff.artifact);
            }
            if (stuff.misc != null) {
                addItem(content, stuff.misc);
            }
            if (stuff.ring != null) {
                addItem(content, stuff.ring);
            }

            // 饰品与快捷栏物品放在同一组，沿用旧版顺序（饰品排在最前）
            ArrayList<Item> quickItems = new ArrayList<>();
            Trinket trinket = stuff.getItem(Trinket.class);
            if (trinket != null) {
                quickItems.add(trinket);
            }
            for (int i = 0; i < QuickSlot.SIZE; i++) {
                if (Dungeon.quickslot.isNonePlaceholder(i)) {
                    quickItems.add(Dungeon.quickslot.getItem(i));
                }
            }
            addQuickSlots(content, quickItems);

            content.setSize(WIDTH, pos + 2);
            // 内容尺寸变化后重新布局，刷新滚动条状态
            pane.setRect(0, 0, WIDTH, contentHeight);
            pane.scrollTo(0, 0);
            // 让滚动控制器先于内部按钮接收事件，拖动滚动时不会触发物品点击
            pane.refreshPointerPriority();
        }

        /** 快捷栏以固定尺寸的网格展示，每行最多 QUICK_COLS 个。 */
        private void addQuickSlots(Component parent, ArrayList<Item> items) {
            if (items.isEmpty()) {
                return;
            }

            int cols = Math.min(QUICK_COLS, items.size());

            for (int i = 0; i < items.size(); i++) {
                QuickSlotButton slot = new QuickSlotButton(items.get(i));

                int col = i % cols;
                int row = i / cols;

                slot.setRect(
                        col * (QUICK_W + QUICK_GAP),
                        pos + row * (QUICK_H + QUICK_GAP),
                        QUICK_W,
                        QUICK_H);
                PixelScene.align(slot);

                parent.add(slot);
            }

            int rows = (items.size() + cols - 1) / cols;
            pos += rows * QUICK_H + (rows - 1) * QUICK_GAP;
        }

        private void addItem(Component parent, Item item) {
            ItemButton slot = new ItemButton(item);
            slot.setRect(0, pos, WIDTH, ItemButton.HEIGHT);
            parent.add(slot);

            pos += slot.height() + 1;
        }
    }

    private class BadgesTab extends Group {

        public BadgesTab() {
            super();

            camera = WndRanking.this.camera;

            Component badges;
            if (Badges.filterReplacedBadges(false).size() <= 8) {
                badges = new BadgesList(false);
            } else {
                badges = new BadgesGrid(false);
            }
            add(badges);
            badges.setSize(WIDTH, contentHeight);
        }
    }

    private class ChallengesTab extends Group {

        public ChallengesTab() {
            super();

            camera = WndRanking.this.camera;

            IconTitle title = new IconTitle();
            title.icon(recordAvatar());
            title.label(
                    Messages.get(WndChallenges.class, "titlerank", Challenges.activeChallenges()));
            title.setRect(WIDTH / 6f, 0, WIDTH - (reportEntry != null ? 18 : 0), 0);
            add(title);

            WndRKChallenges wc =
                    new WndRKChallenges(Dungeon.challenges, false) {
                        @Override
                        public void onBackPressed() {
                            WndRanking.this.hide();
                        }
                    };
            add(wc);
        }
    }

    private class ItemButton extends Button {

        public static final int HEIGHT = 23;

        private Item item;

        private ItemSlot slot;
        private ColorBlock bg;
        private RenderedTextBlock name;

        public ItemButton(Item item) {

            super();

            this.item = item;

            slot.item(item);
            if (item.cursed && item.cursedKnown) {
                bg.ra = +0.2f;
                bg.ga = -0.1f;
            } else if (!item.isIdentified()) {
                bg.ra = 0.1f;
                bg.ba = 0.1f;
            }
        }

        @Override
        protected void createChildren() {

            bg = new ColorBlock(28, HEIGHT, 0x9953564D);
            add(bg);

            slot = new ItemSlot();
            add(slot);

            name = PixelScene.renderTextBlock(7);
            add(name);

            super.createChildren();
        }

        @Override
        protected void layout() {
            bg.x = x;
            bg.y = y;

            slot.setRect(x, y, 28, HEIGHT);
            PixelScene.align(slot);

            name.maxWidth((int) (width - slot.width() - 2));
            name.text(Messages.titleCase(item.name()));
            name.setPos(slot.right() + 2, y + (height - name.height()) / 2);
            PixelScene.align(name);

            super.layout();
        }

        @Override
        protected void onPointerDown() {
            bg.brightness(1.5f);
            Sample.INSTANCE.play(Assets.Sounds.CLICK, 0.7f, 0.7f, 1.2f);
        }

        protected void onPointerUp() {
            bg.brightness(1.0f);
        }

        @Override
        protected void onClick() {
            if (itemScroll != null && itemScroll.wasDragging()) {
                return;
            }
            Game.scene().add(new WndInfoItem(item));
        }
    }

    private class QuickSlotButton extends ItemSlot {

        private Item item;
        private ColorBlock bg;

        QuickSlotButton(Item item) {
            super(item);
            this.item = item;

            if (item.cursed && item.cursedKnown) {
                bg.ra = +0.2f;
                bg.ga = -0.1f;
            } else if (!item.isIdentified()) {
                bg.ra = 0.1f;
                bg.ba = 0.1f;
            }
        }

        @Override
        protected void createChildren() {
            bg = new ColorBlock(1, 1, 0x9953564D);
            add(bg);

            super.createChildren();
        }

        @Override
        protected void layout() {
            bg.x = x;
            bg.y = y;

            bg.size(width(), height());

            super.layout();

            // 格子比原来窄，数量文字（如 1005/52）可能超出边界，
            // 按实际宽度继续缩小，避免压到相邻格子
            fitText(status);
        }

        /** 按当前格子宽度收缩 BitmapText，仅在文字仍超宽时生效。 */
        private void fitText(BitmapText txt) {
            if (txt == null || txt.text() == null) {
                return;
            }
            txt.measure();
            float textWidth = txt.width();
            float maxWidth = width() - 2;
            if (textWidth <= 0 || maxWidth <= 0 || textWidth <= maxWidth) {
                return;
            }
            float scale = Math.max(0.5f, Math.min(txt.scale.x, maxWidth / textWidth));
            txt.scale.set(PixelScene.align(scale));
        }

        @Override
        protected void onPointerDown() {
            bg.brightness(1.5f);
            Sample.INSTANCE.play(Assets.Sounds.CLICK, 0.7f, 0.7f, 1.2f);
        }

        protected void onPointerUp() {
            bg.brightness(1.0f);
        }

        @Override
        protected void onClick() {
            if (itemScroll != null && itemScroll.wasDragging()) {
                return;
            }
            Game.scene().add(new WndInfoItem(item));
        }
    }
}
