package com.shatteredpixel.shatteredpixeldungeon.multiplayer;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

/**
 * 联合对抗：副本 Boss 进入确认（20 秒倒计时，同意/拒绝）。
 *
 * <p>投票状态都保存在 {@link Mp}，窗口只负责显示与按钮；倒计时由窗口
 * update 每帧刷新。投票结果到达后由 Mp 关闭窗口。</p>
 */
public class WndCrossBossVote extends Window {

    private static final int WIDTH = 220;
    private static final int MARGIN = 6;

    private RenderedTextBlock title;
    private RenderedTextBlock body;
    private RedButton btnAgree;
    private RedButton btnRefuse;

    private String lastText = "";
    private int lastSeconds = -1;
    private boolean lastAnswered;
    private boolean lastActive;

    public WndCrossBossVote() {
        super();

        title = PixelScene.renderTextBlock(
                Messages.get(Mp.class, "boss_vote_title"), 7);
        title.hardlight(TITLE_COLOR);
        title.setPos(MARGIN, MARGIN);
        add(title);

        body = PixelScene.renderTextBlock("", 6);
        body.maxWidth(WIDTH - MARGIN * 2);
        body.setPos(MARGIN, title.bottom() + 4);
        add(body);

        btnAgree = new RedButton(Messages.get(Mp.class, "boss_vote_agree"), 6) {
            @Override
            protected void onClick() {
                Mp.get().answerSpecialBossVote(true);
            }
        };
        add(btnAgree);

        btnRefuse = new RedButton(Messages.get(Mp.class, "boss_vote_refuse"), 6) {
            @Override
            protected void onClick() {
                Mp.get().answerSpecialBossVote(false);
            }
        };
        add(btnRefuse);

        refresh(true);
    }

    @Override
    public void update() {
        super.update();
        refresh(false);
    }

    /** 刷新文本/倒计时/按钮状态；force=true 时无条件重建布局。 */
    private void refresh(boolean force) {
        String text = Mp.get().getSpecialVoteText();
        if (text == null) text = "";
        int seconds = Mp.get().getSpecialVoteSeconds();
        boolean answered = Mp.get().isSpecialVoteAnswered();
        boolean active = Mp.get().isSpecialVoteActive();
        if (!force && text.equals(lastText) && seconds == lastSeconds
                && answered == lastAnswered && active == lastActive) {
            return;
        }
        lastText = text;
        lastSeconds = seconds;
        lastAnswered = answered;
        lastActive = active;

        body.text(text);

        // 投票人（发起者）不显示按钮；已选择后按钮禁用并只显示等待文案
        boolean showButtons = active && !answered;
        btnAgree.visible = btnRefuse.visible = showButtons;
        btnAgree.active = btnRefuse.active = showButtons;
        layoutWindow();
    }

    private void layoutWindow() {
        body.maxWidth(WIDTH - MARGIN * 2);
        body.setPos(MARGIN, title.bottom() + 4);

        float y = body.bottom() + 6;
        if (btnAgree.visible) {
            btnAgree.setRect(MARGIN, y, WIDTH - MARGIN * 2, 16);
            y += 20;
            btnRefuse.setRect(MARGIN, y, WIDTH - MARGIN * 2, 16);
            y += 20;
        }
        int h = Math.max((int) y, (int) (title.bottom() + MARGIN * 2));
        resize(WIDTH, h + MARGIN);
        // 副本 Boss 投票也改为屏幕正上方小弹窗。
        MpUi.alignTopCenter(this, 14f);
    }

    /** 投票进行中不允许返回键关闭；结果到达时由 Mp 关闭。 */
    @Override
    public void onBackPressed() {
        // 交给 20 秒超时处理
    }
}
