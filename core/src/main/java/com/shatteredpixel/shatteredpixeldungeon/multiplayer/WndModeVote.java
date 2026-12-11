package com.shatteredpixel.shatteredpixeldungeon.multiplayer;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;

/**
 * 非阻塞的模式投票浮层：只显示信息，不遮挡/不暂停游戏。
 * 两个按钮：「关闭」只关闭本机浮层；「取消投票」取消整场投票（20 秒内
 * 无人取消则自动通过）。
 */
public class WndModeVote extends Component {

    private static final float WIDTH = 190f;
    private static final float BTN_H = 14f;
    private static final float GAP = 3f;

    private NinePatch bg;
    private RenderedTextBlock title;
    private RenderedTextBlock body;
    private RedButton btnCancelVote;
    private RedButton btnClose;

    private String lastText = "";
    private boolean lastActive;

    public WndModeVote() {
        super();
        camera = PixelScene.uiCamera;

        bg = Chrome.get(Chrome.Type.TOAST);
        bg.alpha(0.78f);
        bg.camera = PixelScene.uiCamera;
        addToBack(bg);

        title = PixelScene.renderTextBlock(
                Messages.get(WndModeVote.class, "title"), MpUi.font(7));
        title.hardlight(0xFFFF88);
        title.camera = PixelScene.uiCamera;
        add(title);

        body = PixelScene.renderTextBlock("", MpUi.font(6));
        body.camera = PixelScene.uiCamera;
        add(body);

        btnCancelVote = new RedButton(
                Messages.get(WndModeVote.class, "cancel_vote"), MpUi.font(6)) {
            @Override
            protected void onClick() {
                Mp.get().cancelModeVote();
            }
        };
        btnCancelVote.camera = PixelScene.uiCamera;
        add(btnCancelVote);

        btnClose = new RedButton(Messages.get(WndModeVote.class, "close"),
                MpUi.font(6)) {
            @Override
            protected void onClick() {
                dismiss();
            }
        };
        btnClose.camera = PixelScene.uiCamera;
        add(btnClose);

        refresh(true);
    }

    /** 关闭本机浮层（不取消后台投票）。 */
    public void dismiss() {
        Mp.get().onModeVoteWindowClosed(this);
        killAndErase();
    }

    @Override
    public void update() {
        super.update();
        refresh(false);
    }

    private void refresh(boolean force) {
        String text = Mp.get().getModeVoteText();
        if (text == null) text = "";
        boolean active = Mp.get().isModeVoteActive();
        if (!force && text.equals(lastText) && active == lastActive) {
            return;
        }
        lastText = text;
        lastActive = active;
        body.text(text);
        btnCancelVote.visible = active;
        // 取消整场投票只有发起者能按；其他人按钮可见但不可点。
        btnCancelVote.active = active && Mp.get().isModeVoteInitiator();
        btnClose.visible = true;
        btnClose.active = true;
        layoutWindow();
    }

    private void layoutWindow() {
        float w = Math.min(MpUi.px(WIDTH), MpUi.screenWidth() - MpUi.px(8f));
        float pad = MpUi.px(3f);
        // Component 不会自动平移子元素，所有子控件必须用绝对屏幕坐标。
        float sx = (MpUi.screenWidth() - w) / 2f;
        float sy = MpUi.px(6f);
        setPos(sx, sy);

        title.maxWidth((int) (w - pad * 2f));
        title.setPos(sx + pad, sy + pad);
        body.maxWidth((int) (w - pad * 2f));
        body.setPos(sx + pad, title.bottom() + MpUi.px(1.5f));

        float y = body.bottom() + MpUi.px(3f);
        float bh = MpUi.px(BTN_H);
        float bw = (w - pad * 2f - MpUi.px(GAP)) / 2f;
        btnClose.setRect(sx + pad, y, bw, bh);
        btnCancelVote.setRect(sx + pad + bw + MpUi.px(GAP), y, bw, bh);
        y += bh;
        float h = y - sy + pad;
        bg.x = sx;
        bg.y = sy;
        bg.size(w, h);
    }
}
