package com.shatteredpixel.shatteredpixeldungeon.custom.utils.plot;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.tumulus.Egret;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.Choice;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndDialog;
import com.watabou.noosa.Image;

/**
 * 白魔女（白鹭）战败后的结局选择对话。
 *
 * <p>结构参考飞贼剧情 {@link NimbleThiefPlot}：</p>
 * <ul>
 *   <li>结局 1「杀死白鹭」：彻底杀死白魔女，秘辛随她逝去掩埋，无后续；</li>
 *   <li>结局 2「等她醒来」：进入下一段剧情页，获悉古墓由来、人造魔女计划、
 *       白魔女由来与 BZMDR 踪迹（当前剧情占位为“请输入文本”，末尾提示
 *       “BZMDR将在返程等着你（测试文本）”），对话结束后白鹭消失。</li>
 * </ul>
 */
public class EgretEndingPlot extends Plot {

    private static final int STAGE_CHOICE = 0;
    private static final int STAGE_LORE = 1;
    private static final int STAGE_DONE = 2;

    private final Runnable onKill;
    private final Runnable onWait;
    private final Runnable onLoreEnd;
    private boolean loreOnly = false;

    private int stage = STAGE_CHOICE;

    {
        process = 1;
    }

    public EgretEndingPlot( Runnable onKill, Runnable onWait, Runnable onLoreEnd ) {
        this.onKill = onKill;
        this.onWait = onWait;
        this.onLoreEnd = onLoreEnd;
    }

    /** 读档时只恢复“等她醒来”的剧情页（选择已经做过，尚未关闭剧情页）。 */
    public static EgretEndingPlot forLore( Runnable onLoreEnd ) {
        EgretEndingPlot plot = new EgretEndingPlot( null, null, onLoreEnd );
        plot.loreOnly = true;
        return plot;
    }

    @Override
    protected String getPlotName() {
        return SEWER_NAME;
    }

    @Override
    public void reachProcess( WndDialog wndDialog ) {
        diagulewindow = wndDialog;
        if (loreOnly || stage == STAGE_LORE) {
            stage = STAGE_LORE;
            showLorePage();
        } else if (stage == STAGE_CHOICE) {
            showChoicePage();
        }
    }

    @Override
    public void process() {
        if (diagulewindow != null) {
            diagulewindow.update();
        }
    }

    @Override
    public void initial( WndDialog wndDialog ) {
        diagulewindow = wndDialog;
        process = 2;
        if (loreOnly) {
            stage = STAGE_LORE;
            showAvatarAndName();
            showLorePage();
        } else {
            showChoicePage();
        }
    }

    @Override
    public boolean end() {
        // 选择尚未处理时不允许对话框关闭；剧情页关闭后触发收尾
        if (stage == STAGE_CHOICE) {
            return false;
        }
        if (stage == STAGE_LORE) {
            stage = STAGE_DONE;
            if (onLoreEnd != null) {
                onLoreEnd.run();
            }
            return true;
        }
        return true;
    }

    @Override
    public void skip() {
        if (diagulewindow == null) {
            return;
        }
        if (stage == STAGE_CHOICE || stage == STAGE_LORE) {
            diagulewindow.skipWait();
        }
    }

    private void showAvatarAndName() {
        if (diagulewindow == null) {
            return;
        }
        diagulewindow.hideAll();
        if (Dungeon.hero != null) {
            Dungeon.hero.interrupt();
        }
        diagulewindow.setMainAvatar( new Image( Assets.Splashes.EGRET_0 ) );
        diagulewindow.setLeftName( Messages.get( Egret.class, "name" ) );
    }

    private void showChoicePage() {
        if (diagulewindow == null) {
            return;
        }
        showAvatarAndName();
        diagulewindow.changeText( Messages.get( EgretEndingPlot.class, "message_choice" ) );

        Choice kill = new Choice() {
            {
                text = Messages.get( EgretEndingPlot.class, "choice_kill" );
            }

            @Override
            public void react() {
                if (stage != STAGE_CHOICE) return;
                stage = STAGE_DONE;
                if (onKill != null) {
                    onKill.run();
                }
                if (diagulewindow != null) {
                    diagulewindow.hide();
                }
            }
        };

        Choice wait = new Choice() {
            {
                text = Messages.get( EgretEndingPlot.class, "choice_wait" );
            }

            @Override
            public void react() {
                if (stage != STAGE_CHOICE) return;
                stage = STAGE_LORE;
                if (onWait != null) {
                    onWait.run();
                }
                showLorePage();
            }
        };

        diagulewindow.haveChoice( kill, wait );
    }

    /**
     * 结局 2 的剧情页：古墓由来、人造魔女计划、白魔女由来、BZMDR 踪迹。
     * 当前剧情尚未填写，先用占位文本；末尾提示 BZMDR 将在返程等待。
     * 关闭本页后由 Egret 在 Actor 线程完成收尾，白鹭随之消失。
     */
    private void showLorePage() {
        if (diagulewindow == null) {
            return;
        }
        diagulewindow.changeText( Messages.get( EgretEndingPlot.class, "message_lore" ) );
        diagulewindow.skipWait();
    }
}
