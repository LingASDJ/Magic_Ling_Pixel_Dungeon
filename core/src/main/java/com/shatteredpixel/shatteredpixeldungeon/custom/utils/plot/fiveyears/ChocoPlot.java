package com.shatteredpixel.shatteredpixeldungeon.custom.utils.plot.fiveyears;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.zero.normal.Choco;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.plot.Plot;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.ChrisGiftItem;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.PhaseShift;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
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
                gift.detach(hero.belongings.backpack);
                Choco.Quest.complete();
                SPDSettings.unlockItem(SKIN_UNLOCK);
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
        diagulewindow.removeArea();
        addChoiceButton(Messages.get(Choco.class, "accept"), 0, 2, () -> {
            Choco.Quest.start();
            closeDialogue();
        });
        addChoiceButton(Messages.get(Choco.class, "decline"), 1, 2, this::closeDialogue);
        diagulewindow.update();
    }

    private void showRewardChoices() {
        diagulewindow.removeArea();
        addChoiceButton(Messages.get(Choco.class, "reward_energy"), 0, 3, () -> claimReward(true));
        addChoiceButton(Messages.get(Choco.class, "reward_phase"), 1, 3, () -> claimReward(false));
        addChoiceButton(Messages.get(Choco.class, "reward_decline"), 2, 3, this::closeDialogue);
        diagulewindow.update();
    }

    /** 按钮在对话框上方居中竖排，index 从 0 开始。 */
    private void addChoiceButton(String text, int index, int count, Runnable action) {
        float width = Math.min(96, diagulewindow.chrome.width - 24);
        float height = 14;
        float gap = 4;
        float x = diagulewindow.chrome.x + (diagulewindow.chrome.width - width) / 2;
        float y = diagulewindow.chrome.y - (count - index) * (height + gap) - gap;

        RedButton button = new RedButton(text) {
            @Override
            protected void onClick() {
                action.run();
            }
        };
        button.setRect(x, y, width, height);
        diagulewindow.add(button);
        choiceButtons.add(button);
    }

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
        closeDialogue();
    }

    private void closeDialogue() {
        for (RedButton button : choiceButtons) {
            button.destroy();
        }
        choiceButtons.clear();
        // 选项阶段的 end() 为 false，hide() 会拒绝关闭；cancel() 才能直接退出对话框。
        diagulewindow.cancel();
        WndDialog.settedPlot = null;
    }
}
