package com.shatteredpixel.shatteredpixeldungeon.multiplayer;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

/**
 * 异界同战：在 Boss 层楼梯前等待其他玩家。
 */
public class WndCrossBossWait extends Window {

    private static final int WIDTH = 200;
    private static final int MARGIN = 6;

    private RenderedTextBlock title;
    private RenderedTextBlock body;
    private RedButton btnCancel;
    private String lastText = "";

    public WndCrossBossWait() {
        super();

        title = PixelScene.renderTextBlock(
                Messages.get(Mp.class, "cross_wait_title"), 7);
        title.hardlight(TITLE_COLOR);
        title.setPos(MARGIN, MARGIN);
        add(title);

        body = PixelScene.renderTextBlock(Messages.get(Mp.class, "cross_wait_loading"), 6);
        body.maxWidth(WIDTH - MARGIN * 2);
        body.setPos(MARGIN, title.bottom() + 4);
        add(body);

        btnCancel = new RedButton(Messages.get(Mp.class, "cross_wait_cancel"), 6) {
            @Override
            protected void onClick() {
                Mp.get().cancelBossStairsWait();
                hide();
            }
        };
        add(btnCancel);

        layoutWindow();
        refreshText();
    }

    @Override
    public void onBackPressed() {
        Mp.get().cancelBossStairsWait();
        hide();
    }

    /** 由 Mp 在等待状态变化时调用。 */
    public void refreshText() {
        String text = Mp.get().getBossWaitText();
        if (text == null) text = "";
        if (text.equals(lastText)) return;
        lastText = text;
        body.text(text);
        layoutWindow();
    }

    private void layoutWindow() {
        float y = body.bottom() + 6;
        btnCancel.setRect(MARGIN, y, WIDTH - MARGIN * 2, 16);
        y += 16 + MARGIN;
        int h = Math.max((int) y, (int) (title.bottom() + MARGIN * 2));
        resize(WIDTH, h);
        // 小弹窗固定在屏幕正上方，不遮挡战斗区域。
        MpUi.alignTopCenter(this, 18f);
    }
}
