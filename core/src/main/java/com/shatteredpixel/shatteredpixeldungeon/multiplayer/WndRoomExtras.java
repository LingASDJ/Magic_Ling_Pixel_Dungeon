package com.shatteredpixel.shatteredpixeldungeon.multiplayer;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

/**
 * 开房设置 → 其他设置（二级菜单）。
 *
 * <p>目前只有 PvP 开关；后续设置项直接在这里追加。PvP 默认关闭，
 * 关闭时队友之间的伤害会被屏蔽（范围型药水/陷阱除外）。</p>
 */
public class WndRoomExtras extends Window {

    private static final int WIDTH = 240;
    private static final float BTN_H = 22f;

    private final Runnable onChanged;

    public WndRoomExtras(Runnable onChanged) {
        this.onChanged = onChanged;
        float width = MpUi.windowWidth(WIDTH, chrome.marginHor());
        RenderedTextBlock title = PixelScene.renderTextBlock(
                Messages.get(WndRoomExtras.class, "title"), MpUi.font(10));
        title.hardlight(TITLE_COLOR);
        title.maxWidth((int) width);
        title.setPos(0f, 0f);
        add(title);
        float y = title.bottom() + MpUi.px(5f);

        RenderedTextBlock note = PixelScene.renderTextBlock(
                Messages.get(WndRoomExtras.class, "pvp_note"), MpUi.font(8));
        note.maxWidth((int) width);
        note.setPos(0f, y);
        add(note);
        y = note.bottom() + MpUi.px(4f);

        Mp.RoomSetup setup = Mp.get().getRoomSetup();
        StyledButton toggle = new StyledButton(Chrome.Type.GREY_BUTTON_TR,
                pvpText(setup.pvpEnabled), MpUi.font(9)) {
            @Override
            protected void onClick() {
                Mp.RoomSetup s = Mp.get().getRoomSetup();
                s.pvpEnabled = !s.pvpEnabled;
                text(pvpText(s.pvpEnabled));
                if (onChanged != null) onChanged.run();
            }
        };
        toggle.setRect(0f, y, width, MpUi.i(BTN_H));
        add(toggle);
        y = toggle.bottom() + MpUi.px(4f);

        StyledButton close = new StyledButton(Chrome.Type.GREY_BUTTON_TR,
                Messages.get(Mp.class, "ok"), MpUi.font(9)) {
            @Override
            protected void onClick() {
                hide();
            }
        };
        close.setRect(0f, y, width, MpUi.i(BTN_H));
        add(close);
        y = close.bottom();

        resize((int) Math.ceil(width), (int) Math.ceil(y));
    }

    private static String pvpText(boolean on) {
        return Messages.get(WndRoomExtras.class,
                on ? "pvp_switch_on" : "pvp_switch_off");
    }
}
