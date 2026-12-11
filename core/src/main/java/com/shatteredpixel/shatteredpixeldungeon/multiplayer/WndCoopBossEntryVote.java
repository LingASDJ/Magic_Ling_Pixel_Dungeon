package com.shatteredpixel.shatteredpixeldungeon.multiplayer;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

/**
 * 联合对抗：普通 Boss 层进入确认。
 *
 * <p>这不是“谁愿意打 Boss”的意见调查，而是进入同意书：所有玩家同意后，
 * 所有人会立即被一起传送到 Boss 层。窗口会明确写出这一点。</p>
 */
public class WndCoopBossEntryVote extends Window {

    private static final int WIDTH = 240;
    private static final int MARGIN = 6;

    private RenderedTextBlock title;
    private RenderedTextBlock body;
    private RedButton btnAgree;
    private RedButton btnRefuse;

    private String lastText = "";
    private int lastSeconds = -1;
    private boolean lastAnswered;
    private boolean lastActive;

    public WndCoopBossEntryVote() {
        super();

        title = PixelScene.renderTextBlock(
                Messages.get(Mp.class, "coop_boss_vote_title"), 7);
        title.hardlight(TITLE_COLOR);
        title.setPos(MARGIN, MARGIN);
        add(title);

        body = PixelScene.renderTextBlock("", 6);
        body.maxWidth(WIDTH - MARGIN * 2);
        body.setPos(MARGIN, title.bottom() + 4);
        add(body);

        btnAgree = new RedButton(Messages.get(Mp.class, "coop_boss_vote_agree"), 6) {
            @Override
            protected void onClick() {
                Mp.get().answerCoopBossVote(true);
            }
        };
        add(btnAgree);

        btnRefuse = new RedButton(Messages.get(Mp.class, "coop_boss_vote_refuse"), 6) {
            @Override
            protected void onClick() {
                Mp.get().answerCoopBossVote(false);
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

    private void refresh(boolean force) {
        String text = Mp.get().getCoopBossVoteText();
        if (text == null) text = "";
        int seconds = Mp.get().getCoopBossVoteSeconds();
        boolean answered = Mp.get().isCoopBossVoteAnswered();
        boolean active = Mp.get().isCoopBossVoteActive();
        if (!force && text.equals(lastText) && seconds == lastSeconds
                && answered == lastAnswered && active == lastActive) {
            return;
        }
        lastText = text;
        lastSeconds = seconds;
        lastAnswered = answered;
        lastActive = active;

        body.text(text);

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
        MpUi.alignTopCenter(this, 14f);
    }

    @Override
    public void onBackPressed() {
        // 交给 20 秒超时处理
    }
}
