package com.shatteredpixel.shatteredpixeldungeon.custom.utils.plot.fiveyears;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.zero.normal.Choco;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.Choice;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.plot.Plot;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.ChrisGiftItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.PhaseShift;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndDialog;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class ChocoPlot extends Plot {

    private static final int maxprocess = 2;
    private static final String SKIN_UNLOCK = "avatars_huntress_6";

    private final ArrayList<RedButton> choiceButtons = new ArrayList<>();

    {
        process = 1;
    }

    @Override
    protected String getPlotName() {
        return SEWER_NAME;
    }

    @Override
    public void reachProcess(WndDialog wndDialog) {
        diagulewindow = wndDialog;
        while (process < needed_process) {
            process();
        }
    }

    @Override
    public void process() {
        if (diagulewindow != null) {
            process++;
            diagulewindow.update();
        }
    }

    @Override
    public void initial(WndDialog wndDialog) {
        diagulewindow = wndDialog;
        process = 2;
        showCurrentDialogue();
    }

    @Override
    public boolean end() {
        return process > maxprocess;
    }

    @Override
    public void skip() {
        diagulewindow.cancel();
        WndDialog.settedPlot = null;
    }

    private void showCurrentDialogue() {
        diagulewindow.hideAll();
        hero.interrupt();
        diagulewindow.setMainAvatar(new Image(Assets.Splashes.CHOCO));
        diagulewindow.setLeftName(Messages.get(Choco.class, "name"));

        // 只有女猎 + MEJ 节日才进入委托流程；其余职业直接显示物品选择分支
        boolean active = hero != null && hero.heroClass == HeroClass.HUNTRESS
                && RegularLevel.chinaHoliday == RegularLevel.ChinaHoliday.MEJ;
        if (!active) {
            if (Choco.Quest.isRewardClaimed()) {
                diagulewindow.changeText(Messages.get(Choco.class, "reward_claimed"));
                process = maxprocess + 1;
            } else {
                diagulewindow.changeText(Messages.get(Choco.class, "post_unlock",
                        hero != null ? hero.name() : ""));
                showRewardChoices();
            }
            return;
        }

        ChrisGiftItem gift = hero.belongings.getItem(ChrisGiftItem.class);
        if (SPDSettings.isItemUnlock(SKIN_UNLOCK)) {
            if (Choco.Quest.isRewardClaimed()) {
                diagulewindow.changeText(Messages.get(Choco.class, "reward_claimed"));
                process = maxprocess + 1;
            } else {
                diagulewindow.changeText(Messages.get(Choco.class, "post_unlock", hero.name()));
                showRewardChoices();
            }
        } else if (Choco.Quest.isAccepted()) {
            if (gift != null) {
                boolean firstDeliver = !SPDSettings.isItemUnlock(SKIN_UNLOCK);
                gift.detach(hero.belongings.backpack);
                Choco.Quest.complete();
                SPDSettings.unlockItem(SKIN_UNLOCK);
                if (firstDeliver) {
                    // 首次交付任务：直接换上雪夜猎礼皮肤，不播放切换皮肤的出场效果
                    SPDSettings.setHeroSkin(HeroClass.HUNTRESS.ordinal(), 6);
                    if (Dungeon.hero != null) {
                        GameScene.rebuildHeroSprite();
                        GameScene.updateAvatar();
                        Item.updateQuickslot();
                    }
                }
                diagulewindow.changeText(Messages.get(Choco.class, "quest_complete", hero.name()));
            } else {
                diagulewindow.changeText(Messages.get(Choco.class, "quest_hint"));
            }
            process = maxprocess + 1;
        } else {
            diagulewindow.changeText(Messages.get(Choco.class, "messages1"));
            showQuestChoices();
        }
    }

    private void showQuestChoices() {
        diagulewindow.haveChoice(
                Choice.of(Messages.get(Choco.class, "accept"), () -> {
                    boolean active = hero != null && hero.heroClass == HeroClass.HUNTRESS
                            && RegularLevel.chinaHoliday == RegularLevel.ChinaHoliday.MEJ;
                    process = maxprocess + 1;
                    if (active) {
                        Choco.Quest.start();
                        diagulewindow.changeText(Messages.get(Choco.class, "quest_hint"));
                    } else {
                        diagulewindow.changeText(Messages.get(Choco.class, "not_available"));
                    }
                    diagulewindow.skipWait();
                }),
                Choice.of(Messages.get(Choco.class, "decline"), this::closeDialogue));
        diagulewindow.update();
    }

    private void showRewardChoices() {
        diagulewindow.haveChoice(
                Choice.of(Messages.get(Choco.class, "reward_energy"), () -> claimReward(true)),
                Choice.of(Messages.get(Choco.class, "reward_phase"), () -> claimReward(false)),
                Choice.of(Messages.get(Choco.class, "reward_decline"), this::closeDialogue));
        diagulewindow.update();
    }

    /** 按钮在对话框上方居中竖排，index 从 0 开始。 */
    

    private void claimReward(boolean energy) {
        // 与其他 0 层 NPC 共用单局领取次数，耗尽后按既有规则替换为 1 金币。
        if (Statistics.zeroItemLevel >= 4 && Dungeon.depth == 0) {
            Dungeon.level.drop(new Gold(1), hero.pos);
        } else if (energy) {
            Dungeon.energy += 10;
        } else {
            Dungeon.level.drop(new PhaseShift().quantity(2), hero.pos).sprite.drop();
        }
        Statistics.zeroItemLevel++;
        Choco.Quest.markRewardClaimed();
        // 领取后在当前对话里给出反馈，不要直接关掉
        process = maxprocess + 1;
        diagulewindow.changeText(Messages.get(Choco.class, "reward_claimed"));
        diagulewindow.skipWait();
    }

    private void closeDialogue() {
        diagulewindow.cancel();
        WndDialog.settedPlot = null;
    }
}
