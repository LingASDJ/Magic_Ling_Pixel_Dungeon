package com.shatteredpixel.shatteredpixeldungeon.multiplayer;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ui.Component;

import java.util.List;

/**
 * 联机功能通用玩家选择窗口。
 *
 * <p>点击一行只会选中该玩家并回调，不会打开玩家详情。用于踢人/管理员/观战等
 * 需要选择目标的联机功能；后续新增功能直接复用。</p>
 */
public class WndPlayerPicker extends Window {

    /** 选择回调。 */
    public interface Listener {
        void onPick(Mp.PlayerInfo info);
    }

    /** 过滤条件。 */
    public interface Filter {
        boolean accept(Mp.PlayerInfo info);
    }

    private static final int WIDTH = 240;
    private static final float ROW_H = 22f;

    private final float width;
    private ScrollPane pane;

    public WndPlayerPicker(String titleText, Filter filter, Listener listener) {
        width = MpUi.windowWidth(WIDTH, chrome.marginHor());
        RenderedTextBlock title = PixelScene.renderTextBlock(titleText, MpUi.font(9));
        title.hardlight(TITLE_COLOR);
        title.maxWidth((int) width);
        title.setPos(0f, 0f);
        add(title);

        float top = title.bottom() + MpUi.px(4f);
        pane = new ScrollPane(new Component());
        add(pane);

        Component content = pane.content();
        List<Mp.PlayerInfo> list = Mp.get().getPlayerList();
        float y = 0f;
        int shown = 0;
        for (Mp.PlayerInfo info : list) {
            if (info.isSelf) continue;
            if (filter != null && !filter.accept(info)) continue;
            final Mp.PlayerInfo picked = info;
            String role = info.isHost
                    ? Messages.get(WndPlayerPicker.class, "role_host")
                    : (info.isAdmin ? Messages.get(WndPlayerPicker.class, "role_admin")
                    : Messages.get(WndPlayerPicker.class, "role_guest"));
            String floor = info.depth >= 0
                    ? Messages.get(WndPlayerPicker.class, "floor", info.depth)
                    : Messages.get(WndPlayerPicker.class, "floor_unknown");
            StyledButton row = new StyledButton(Chrome.Type.GREY_BUTTON_TR,
                    info.name + "   " + role + "   " + floor, MpUi.font(8)) {
                @Override
                protected void onClick() {
                    hide();
                    if (listener != null) listener.onPick(picked);
                }
            };
            row.setRect(0f, y, width, MpUi.i(ROW_H));
            content.add(row);
            y += MpUi.i(ROW_H) + MpUi.px(2f);
            shown++;
        }
        if (shown == 0) {
            RenderedTextBlock empty = PixelScene.renderTextBlock(
                    Messages.get(WndPlayerPicker.class, "no_targets"), MpUi.font(8));
            empty.maxWidth((int) width);
            empty.setPos(0f, 0f);
            empty.hardlight(0xAAAAAA);
            content.add(empty);
            y = empty.height() + MpUi.px(4f);
        }
        content.setSize(width, Math.max(MpUi.px(1f), y));

        float maxH = MpUi.windowHeightLimit(chrome.marginVer()) - top - MpUi.px(4f);
        float paneH = Math.min(Math.max(MpUi.px(ROW_H), y), Math.max(MpUi.px(ROW_H), maxH));
        int totalH = (int) Math.ceil(top + paneH + MpUi.px(4f));
        resize((int) Math.ceil(width), totalH);
        pane.setRect(0f, top, width, paneH);
        pane.refreshPointerPriority();
    }
}
