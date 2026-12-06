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

package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.scenes.demo.TitleDemoScene;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Rankings;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogReal;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Nxhy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.hollow.Typhon;
import com.shatteredpixel.shatteredpixeldungeon.custom.CollectRankings;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.plot.BoatPlot;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.plot.hollow.GalaxyHeartDeadEndPlot;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.plot.hollow.MorphsGodEndTheaterPlot;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.UnsignedInvitationLetter;
import com.shatteredpixel.shatteredpixeldungeon.levels.hollow.ZeroHallsBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Archs;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndRanking;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndVictoryCongrats;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Image;
import com.watabou.utils.GameMath;
import java.util.Collections;

public class RankingsScene extends PixelScene {

    private static final float ROW_HEIGHT_MAX = 20;
    private static final float ROW_HEIGHT_MIN = 12;

    private static final float MAX_ROW_WIDTH = 160;

    private static final float GAP = 4;

    private Archs archs;

    @Override
    public void create() {

        super.create();
        PixelScene.uiCamera.visible = false;

        int w = Camera.main.width;
        int h = Camera.main.height;

        archs = new Archs();
        archs.setSize(w, h);
        add(archs);

        Rankings.INSTANCE.load();
        CollectRankings.INSTANCE.load();

        // =========修复开始==========
        // 全部记录加载gameData，重算当前版本真实score
        for (Rankings.Record record : Rankings.INSTANCE.records) {
            Rankings.INSTANCE.loadGameData(record);
        }

        // 排序前保存新记录对象引用，不要存下标
        Rankings.Record newlyAddedRecord = null;
        if (Rankings.INSTANCE.lastRecord >= 0
                && Rankings.INSTANCE.lastRecord < Rankings.INSTANCE.records.size()) {
            newlyAddedRecord = Rankings.INSTANCE.records.get(Rankings.INSTANCE.lastRecord);
        }

        // 使用项目原生scoreComparator进行降序排序【这一行完全保留，分数依旧高到低】
        Collections.sort(Rankings.INSTANCE.records, Rankings.scoreComparator);

        // 排序后重新查找对象的新下标，不再写死‑1
        if (newlyAddedRecord != null) {
            int newIdx = -1;
            for (int i = 0; i < Rankings.INSTANCE.records.size(); i++) {
                if (Rankings.INSTANCE.records.get(i) == newlyAddedRecord) {
                    newIdx = i;
                    break;
                }
            }
            Rankings.INSTANCE.lastRecord = newIdx;
        } else {
            Rankings.INSTANCE.lastRecord = -1;
        }
        // =========修复结束==========

        IconTitle title = new IconTitle(Icons.RANKINGS.get(), Messages.get(this, "title"));
        title.setSize(200, 0);
        title.setPos((w - title.reqWidth()) / 2f, (20 - title.height()) / 2f);
        align(title);
        add(title);

        if (Rankings.INSTANCE.records.size() > 0) {
            float rowHeight =
                    GameMath.gate(
                            ROW_HEIGHT_MIN,
                            (PixelScene.uiCamera.height - 26) / Rankings.INSTANCE.records.size(),
                            ROW_HEIGHT_MAX);
            float left = (w - Math.min(MAX_ROW_WIDTH, w)) / 2 + GAP;
            float top = (h - rowHeight * Rankings.INSTANCE.records.size()) / 2;

            int pos = 0;

            for (Rankings.Record rec : Rankings.INSTANCE.records) {
                Record row = new Record(pos, pos == Rankings.INSTANCE.lastRecord, rec);
                float offset = 0;
                if (rowHeight <= 14) {
                    offset = (pos % 2 == 1) ? 5 : -5;
                }
                row.setRect(left + offset, top + pos * rowHeight, w - left * 2, rowHeight);
                add(row);

                pos++;
            }

            if (Rankings.INSTANCE.totalNumber >= Rankings.TABLE_SIZE) {

                RenderedTextBlock label = PixelScene.renderTextBlock(8);
                label.hardlight(0xCCCCCC);
                label.setHightlighting(true, Window.Pink_COLOR);
                label.text(
                        Messages.get(this, "total")
                                + " _"
                                + Rankings.INSTANCE.wonNumber
                                + "_/"
                                + Rankings.INSTANCE.totalNumber);
                add(label);

                label.setPos((w - label.width()) / 2, h - label.height() - 2 * GAP);
                align(label);
            }

        } else {
            RenderedTextBlock noRec = PixelScene.renderTextBlock(Messages.get(this, "no_games"), 8);
            noRec.hardlight(0xCCCCCC);
            noRec.setPos((w - noRec.width()) / 2, (h - noRec.height()) / 2);
            align(noRec);
            add(noRec);
        }
        ExitButton btnExit = new ExitButton();
        btnExit.setPos(Camera.main.width - btnExit.width(), 0);
        add(btnExit);
        if (!Dungeon.daily
                && Badges.isUnlocked(Badges.Badge.VICTORY)
                && !SPDSettings.victoryNagged()) {
            SPDSettings.victoryNagged(true);
            add(new WndVictoryCongrats());
        }
        fadeIn();
    }

    @Override
    public void destroy() {
        super.destroy();
        // 离开记录界面时清掉每日标记。
        Dungeon.daily = Dungeon.dailyReplay = false;
    }

    @Override
    protected void onBackPressed() {
        ShatteredPixelDungeon.switchNoFade(TitleDemoScene.class);
    }

    public static class Record extends Button {

        private static final float GAP = 4;

        private static final int[] TEXT_WIN = {0xFFFF88, 0xB2B25F};
        private static final int[] TEXT_WIN2 = {0xCF6E28, 0xC66c28};
        private static final int[] TEXT_WIN3 = {0x6ECF28, 0xC6286c};

        private static final int[] TEXT_WIN4 = {Window.Pink_COLOR, Window.DeepPK_COLOR};

        private static final int[] TEXT_WIN5 = {Window.SKYBULE_COLOR, Window.WATA_COLOR};

        private static final int[] TEXT_WIN6 = {Window.RED_COLOR, Window.GDX_COLOR};

        private static final int[] TEXT_WIN7 = {Window.DeepPK_COLOR, Window.Pink_COLOR};

        private static final int[] TEXT_LOSE = {0xDDDDDD, 0x888888};
        private static final int FLARE_WIN = 0x888866;
        private static final int FLARE_LOSE = 0x666666;

        private Rankings.Record rec;

        protected Image shield;
        private Flare flare;
        private BitmapText position;
        private RenderedTextBlock desc;
        private Image steps;
        private BitmapText depth;
        private Image classIcon;
        private BitmapText level;

        public Record(int pos, boolean latest, Rankings.Record rec) {
            super();

            this.rec = rec;

            if (latest) {
                flare = new Flare(6, 24);
                flare.angularSpeed = 90;
                if (rec.cause == Typhon.class) {
                    flare.color(0xCF6E28);
                } else {
                    flare.color(rec.win ? FLARE_WIN : FLARE_LOSE);
                }

                addToBack(flare);
            }

            if (pos != Rankings.TABLE_SIZE - 1) {
                position.text(Integer.toString(pos + 1));
            } else position.text(" ");
            position.measure();

            desc.text(Messages.titleCase(rec.desc()));

            int odd = pos % 2;

            if (rec.win) {
                if (rec.cause == MorphsGodEndTheaterPlot.Shadow.class) {
                    shield.copy(new ItemSprite(ItemSpriteSheet.DARK_X));
                    position.hardlight(TEXT_WIN7[odd]);
                    desc.hardlight(TEXT_WIN7[odd]);
                    depth.hardlight(TEXT_WIN7[odd]);
                    level.hardlight(TEXT_WIN7[odd]);
                } else if (rec.cause == GalaxyHeartDeadEndPlot.RedEnd.class) {
                    shield.copy(new ItemSprite(ItemSpriteSheet.CITY_HOOD + 5));
                    position.hardlight(TEXT_WIN6[odd]);
                    desc.hardlight(TEXT_WIN6[odd]);
                    depth.hardlight(TEXT_WIN6[odd]);
                    level.hardlight(TEXT_WIN6[odd]);
                } else if (rec.cause == ZeroHallsBossLevel.BadDream.class) {
                    shield.copy(new ItemSprite(ItemSpriteSheet.CITY_HOOD));
                    position.hardlight(TEXT_WIN5[odd]);
                    desc.hardlight(TEXT_WIN5[odd]);
                    depth.hardlight(TEXT_WIN5[odd]);
                    level.hardlight(TEXT_WIN5[odd]);
                } else if (rec.cause == UnsignedInvitationLetter.class) {
                    shield.copy(new ItemSprite(ItemSpriteSheet.HLPBOOKS));
                    position.hardlight(TEXT_WIN2[odd]);
                    desc.hardlight(TEXT_WIN2[odd]);
                    depth.hardlight(TEXT_WIN2[odd]);
                    level.hardlight(TEXT_WIN2[odd]);
                } else if (rec.cause == YogReal.class) {
                    shield.copy(new ItemSprite(ItemSpriteSheet.SKELETONGOLD));
                    position.hardlight(TEXT_WIN3[odd]);
                    desc.hardlight(TEXT_WIN3[odd]);
                    depth.hardlight(TEXT_WIN3[odd]);
                    level.hardlight(TEXT_WIN3[odd]);
                } else if (rec.cause == Nxhy.class) {
                    shield.copy(new ItemSprite(ItemSpriteSheet.SCROLL_GOLD));
                    position.hardlight(TEXT_WIN4[odd]);
                    desc.hardlight(TEXT_WIN4[odd]);
                    depth.hardlight(TEXT_WIN4[odd]);
                    level.hardlight(TEXT_WIN4[odd]);
                } else {
                    shield.copy(new ItemSprite(ItemSpriteSheet.AMULET));
                    position.hardlight(TEXT_WIN[odd]);
                    desc.hardlight(TEXT_WIN[odd]);
                    depth.hardlight(TEXT_WIN[odd]);
                    level.hardlight(TEXT_WIN[odd]);
                }
            } else {
                position.hardlight(TEXT_LOSE[odd]);
                desc.hardlight(TEXT_LOSE[odd]);
                depth.hardlight(TEXT_LOSE[odd]);
                level.hardlight(TEXT_LOSE[odd]);

                if (rec.depth != 0) {
                    if (rec.SRushMode) {
                        steps.copy(new ItemSprite(ItemSpriteSheet.BOSSRUSH_GOLD));
                    } else if (rec.SRandMode) {
                        steps.copy(new ItemSprite(ItemSpriteSheet.SCROLL_GOLD));
                    } else {
                        steps.copy(Icons.STAIRS.get());
                    }
                    depth.text(Integer.toString(rec.depth));
                    depth.measure();

                    add(steps);
                    add(depth);
                }
            }

            if (rec.herolevel != 0) {
                level.text(Integer.toString(rec.herolevel));
                level.measure();
                add(level);
            }

            classIcon.copy(Icons.get(rec.heroClass));
            if (rec.heroClass == HeroClass.ROGUE) {
                // cloak of shadows needs to be brightened a bit
                classIcon.brightness(2f);
            }

            if (rec.cause == BoatPlot.DiedBoat.class) {
                shield.copy(new Image(new ItemSprite(ItemSpriteSheet.CITY_HOOD + 1, null)));
                shield.hardlight(Window.CBLACK);
            } else if (rec.daily) {
                shield.copy(Icons.get(Icons.CALENDAR));
                shield.hardlight(0.5f, 1f, 2f);
            } else if (!rec.customSeed.isEmpty() && !rec.win) {
                shield.copy(new Image(new ItemSprite(ItemSpriteSheet.RIP, null)));
            }
            if (rec.cause == MorphsGodEndTheaterPlot.Shadow.class) {
                shield.copy(new ItemSprite(ItemSpriteSheet.DARK_X));
                position.hardlight(TEXT_WIN7[odd]);
                desc.hardlight(TEXT_WIN7[odd]);
                depth.hardlight(TEXT_WIN7[odd]);
                level.hardlight(TEXT_WIN7[odd]);
            } else if (rec.cause == GalaxyHeartDeadEndPlot.RedEnd.class) {
                shield.copy(new ItemSprite(ItemSpriteSheet.CITY_HOOD + 5));
                position.hardlight(TEXT_WIN6[odd]);
                desc.hardlight(TEXT_WIN6[odd]);
                depth.hardlight(TEXT_WIN6[odd]);
                level.hardlight(TEXT_WIN6[odd]);
            } else if (rec.cause == ZeroHallsBossLevel.BadDream.class) {
                shield.copy(new ItemSprite(ItemSpriteSheet.CITY_HOOD));
                position.hardlight(TEXT_WIN5[odd]);
                desc.hardlight(TEXT_WIN5[odd]);
                depth.hardlight(TEXT_WIN5[odd]);
                level.hardlight(TEXT_WIN5[odd]);
            } else if (rec.cause == UnsignedInvitationLetter.class) {
                shield.copy(new ItemSprite(ItemSpriteSheet.HLPBOOKS));
                position.hardlight(TEXT_WIN2[odd]);
                desc.hardlight(TEXT_WIN2[odd]);
                depth.hardlight(TEXT_WIN2[odd]);
                level.hardlight(TEXT_WIN2[odd]);
            } else if (rec.cause == YogReal.class) {
                shield.copy(new ItemSprite(ItemSpriteSheet.SKELETONGOLD));
                position.hardlight(TEXT_WIN3[odd]);
                desc.hardlight(TEXT_WIN3[odd]);
                depth.hardlight(TEXT_WIN3[odd]);
                level.hardlight(TEXT_WIN3[odd]);
            } else if (rec.cause == Nxhy.class) {
                shield.copy(new ItemSprite(ItemSpriteSheet.SCROLL_GOLD));
                position.hardlight(TEXT_WIN4[odd]);
                desc.hardlight(TEXT_WIN4[odd]);
                depth.hardlight(TEXT_WIN4[odd]);
                level.hardlight(TEXT_WIN4[odd]);
            } else if (!rec.customSeed.isEmpty()) {
                shield.copy(new Image(new ItemSprite(ItemSpriteSheet.AMULET, null)));
                shield.hardlight(Window.SHPX_COLOR);
            }
        }

        @Override
        protected void createChildren() {

            super.createChildren();

            shield = new Image(new ItemSprite(ItemSpriteSheet.TOMB, null));
            add(shield);

            position = new BitmapText(PixelScene.pixelFont);
            add(position);

            desc = renderTextBlock(7);
            add(desc);

            depth = new BitmapText(PixelScene.pixelFont);

            steps = new Image();

            classIcon = new Image();
            add(classIcon);

            level = new BitmapText(PixelScene.pixelFont);
        }

        @Override
        protected void layout() {

            super.layout();

            shield.x = x + (16 - shield.width) / 2f;
            shield.y = y + (height - shield.height) / 2f;
            align(shield);

            position.x = shield.x + (shield.width - position.width()) / 2f;
            position.y = shield.y + (shield.height - position.height()) / 2f + 1;
            align(position);

            if (flare != null) {
                flare.point(shield.center());
            }

            classIcon.x = x + width - 16 + (16 - classIcon.width()) / 2f;
            classIcon.y = shield.y + (16 - classIcon.height()) / 2f;
            align(classIcon);

            level.x = classIcon.x + (classIcon.width - level.width()) / 2f;
            level.y = classIcon.y + (classIcon.height - level.height()) / 2f + 1;
            align(level);

            steps.x = x + width - 32 + (16 - steps.width()) / 2f;
            steps.y = shield.y + (16 - steps.height()) / 2f;
            align(steps);

            depth.x = steps.x + (steps.width - depth.width()) / 2f;
            depth.y = steps.y + (steps.height - depth.height()) / 2f + 1;
            align(depth);

            desc.maxWidth((int) (steps.x - (x + 16 + GAP)));
            desc.setPos(x + 16 + GAP, shield.y + (shield.height - desc.height()) / 2f + 1);
            align(desc);
        }

        @Override
        protected void onClick() {
            parent.add(new WndRanking(rec));
        }
    }
}
