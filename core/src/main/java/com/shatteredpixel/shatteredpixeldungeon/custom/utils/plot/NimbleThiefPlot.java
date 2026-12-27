package com.shatteredpixel.shatteredpixeldungeon.custom.utils.plot;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.NimbleThief;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.Choice;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndDialog;
import com.watabou.noosa.Image;
import com.watabou.noosa.tweeners.Delayer;

/**
 * 飞贼投降后的剧情对话。
 *
 * 对话最后会给出“是/否”选择：只有选择“是”才会正式激活古墓路线
 * （本局游戏10层向下的楼梯通往古墓，Statistics.Tomb_Reach）。
 * 点击右上角的跳过按钮会直接进入选择界面。
 */
public class NimbleThiefPlot extends Plot {

    private static final int maxprocess = 5;

    private final NimbleThief thief;

    /** 选择按钮显示期间为 true，避免对话框被误关闭 */
    private boolean choicePending = false;

    {
        process = 1;
    }

    public NimbleThiefPlot(NimbleThief thief) {
        this.thief = thief;
    }

    @Override
    protected String getPlotName() {
        return SEWER_NAME;
    }

    @Override
    public void reachProcess(WndDialog wndDialog) {
        diagulewindow = wndDialog;
        while (this.process < needed_process) {
            this.process();
        }
    }

    @Override
    public void process() {
        if (diagulewindow != null) {
            switch (process) {
                case 1:
                    process_to_1();
                    break;
                case 2:
                    process_to_2();
                    break;
                case 3:
                    process_to_3();
                    break;
                case 4:
                    process_to_4();
                    break;
                case 5:
                    process_to_5();
                    break;
                default:
                    break;
            }
            diagulewindow.update();
            process++;
        }
    }

    @Override
    public void initial(WndDialog wndDialog) {
        diagulewindow = wndDialog;
        process = 2;
        process_to_1();
    }

    @Override
    public boolean end() {
        //选择未被处理前，不允许对话框因点击外部/返回键而消失
        return !choicePending && process > maxprocess;
    }

    @Override
    public void skip() {
        if (diagulewindow == null) {
            return;
        }
        //跳过剧情文本，直接进入最后的“是/否”选择
        if (process <= maxprocess) {
            process = maxprocess + 1;
            showFinalChoice();
        }
        diagulewindow.skipWait();
    }

    private void process_to_1() {
        diagulewindow.hideAll();
        Dungeon.hero.interrupt();
        diagulewindow.setMainAvatar(new Image(Assets.Splashes.NIMBLE_THIEF));
        diagulewindow.setLeftName(Messages.get(NimbleThief.class, "name"));
        diagulewindow.changeText(Messages.get(NimbleThiefPlot.class, "message1"));
    }

    private void process_to_2() {
        diagulewindow.changeText(Messages.get(NimbleThiefPlot.class, "message2"));
    }

    private void process_to_3() {
        diagulewindow.changeText(Messages.get(NimbleThiefPlot.class, "message3"));
    }

    private void process_to_4() {
        diagulewindow.changeText(Messages.get(NimbleThiefPlot.class, "message4"));
    }

    private void process_to_5() {
        showFinalChoice();
    }

    /**
     * 显示最后的询问文本，并挂载“是/否”选择按钮。
     */
    private void showFinalChoice() {
        choicePending = true;
        diagulewindow.changeText(Messages.get(NimbleThiefPlot.class, "message5"));

        Choice yes = new Choice() {
            {
                text = Messages.get(NimbleThiefPlot.class, "choice_yes");
            }

            @Override
            public void react() {
                acceptTomb();
            }
        };

        Choice no = new Choice() {
            {
                text = Messages.get(NimbleThiefPlot.class, "choice_no");
            }

            @Override
            public void react() {
                declineTomb();
            }
        };

        diagulewindow.haveChoice(yes, no);
    }

    /**
     * 选择“是”：正式激活本局古墓路线，并让飞贼离开当前楼层。
     */
    private void acceptTomb() {
        choicePending = false;
        Statistics.Tomb_Reach = true;
        Statistics.nimbleThiefFloor = -1;
        process = maxprocess + 1;

        if (diagulewindow != null) {
            diagulewindow.changeText(Messages.get(NimbleThiefPlot.class, "accept_line"));
            diagulewindow.skipWait();
        }

        if (thief != null) {
            if (GameScene.scene != null) {
                GameScene.scene.add(new Delayer(0.6f) {
                    @Override
                    protected void onComplete() {
                        thief.vanishAfterDialogue();
                    }
                });
            } else {
                thief.vanishAfterDialogue();
            }
        }
    }

    /**
     * 选择“否”：不激活古墓路线。飞贼会嘲笑玩家，随后在烟雾中消失。
     */
    private void declineTomb() {
        choicePending = false;
        //拒绝后本局不再出现该飞贼
        Statistics.nimbleThiefFloor = -1;
        process = maxprocess + 1;

        if (diagulewindow != null) {
            diagulewindow.changeText(Messages.get(NimbleThiefPlot.class, "mock"));
            diagulewindow.skipWait();
        }

        if (thief != null) {
            if (GameScene.scene != null) {
                GameScene.scene.add(new Delayer(1.8f) {
                    @Override
                    protected void onComplete() {
                        thief.vanishInSmoke();
                    }
                });
            } else {
                thief.vanishInSmoke();
            }
        }
    }
}
