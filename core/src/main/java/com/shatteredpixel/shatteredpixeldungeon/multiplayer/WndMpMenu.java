package com.shatteredpixel.shatteredpixeldungeon.multiplayer;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

import java.util.ArrayList;
import java.util.List;

/**
 * 游戏内左侧「联机菜单」。
 *
 * <p>按钮两列排列，缩短单个按钮宽度。房主拥有全部功能；管理员拥有
 * 踢人/观战/标点；普通访客只有观战/标点。后续联机功能继续追加按钮即可。</p>
 */
public class WndMpMenu extends Window {

    private static final int WIDTH = 220;
    private static final float BTN_H = 22f;
    private static final float GAP = 3f;

    private final List<StyledButton> buttons = new ArrayList<>();

    public WndMpMenu() {
        float width = MpUi.windowWidth(WIDTH, chrome.marginHor());
        RenderedTextBlock title = PixelScene.renderTextBlock(
                Messages.get(WndMpMenu.class, "title"), MpUi.font(10));
        title.hardlight(TITLE_COLOR);
        title.maxWidth((int) width);
        title.setPos(0f, 0f);
        add(title);
        float y = title.bottom() + MpUi.px(5f);

        boolean host = Mp.get().isHost();
        boolean admin = Mp.get().isLocalAdmin();
        if (host) {
            addButton(Messages.get(WndMpMenu.class, "kick"), this::openKickPicker);
            addButton(Messages.get(WndMpMenu.class, "admin"), this::openAdminMenu);
        } else if (admin) {
            addButton(Messages.get(WndMpMenu.class, "kick"), this::openKickPicker);
        }
        addButton(Messages.get(WndMpMenu.class, "spectate"), this::openSpectatePicker);
        addButton(Messages.get(WndMpMenu.class, "mark"), () -> {
            hide();
            Mp.get().startPingMode();
        });

        // 两列网格
        float bw = (width - MpUi.px(GAP)) / 2f;
        float bh = MpUi.i(BTN_H);
        for (int i = 0; i < buttons.size(); i++) {
            int col = i % 2;
            int row = i / 2;
            buttons.get(i).setRect(col * (bw + MpUi.px(GAP)),
                    y + row * (bh + MpUi.px(GAP)), bw, bh);
        }
        if (!buttons.isEmpty()) {
            y += ((buttons.size() + 1) / 2) * (bh + MpUi.px(GAP));
        }

        StyledButton close = new StyledButton(Chrome.Type.GREY_BUTTON_TR,
                Messages.get(Mp.class, "cancel"), MpUi.font(9)) {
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

    private void addButton(String text, Runnable action) {
        StyledButton btn = new StyledButton(Chrome.Type.GREY_BUTTON_TR, text,
                MpUi.font(9)) {
            @Override
            protected void onClick() {
                action.run();
            }
        };
        add(btn);
        buttons.add(btn);
    }

    private void openKickPicker() {
        hide();
        showWindow(new WndPlayerPicker(
                Messages.get(WndPlayerPicker.class, "pick_kick"),
                info -> !info.isHost,
                info -> Mp.get().requestKickPlayer(info.id)));
    }

    private void openSpectatePicker() {
        hide();
        showWindow(new WndPlayerPicker(
                Messages.get(WndPlayerPicker.class, "pick_spectate"),
                info -> true,
                info -> Mp.get().startSpectating(info.id)));
    }

    private void openAdminMenu() {
        hide();
        showWindow(new WndAdminMenu());
    }

    private static void showWindow(Window w) {
        if (ShatteredPixelDungeon.scene() == null) return;
        if (ShatteredPixelDungeon.scene() instanceof com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene) {
            com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.show(w);
        } else {
            ShatteredPixelDungeon.scene().addToFront(w);
        }
    }

    /** 设置管理员二级菜单：新增 / 撤销。 */
    public static class WndAdminMenu extends Window {
        private static final float BTN_H = 22f;

        public WndAdminMenu() {
            float width = MpUi.windowWidth(WIDTH, chrome.marginHor());
            RenderedTextBlock title = PixelScene.renderTextBlock(
                    Messages.get(WndMpMenu.class, "admin_title"), MpUi.font(10));
            title.hardlight(TITLE_COLOR);
            title.maxWidth((int) width);
            title.setPos(0f, 0f);
            add(title);
            float y = title.bottom() + MpUi.px(5f);

            StyledButton add = new StyledButton(Chrome.Type.GREY_BUTTON_TR,
                    Messages.get(WndMpMenu.class, "admin_add"), MpUi.font(9)) {
                @Override
                protected void onClick() {
                    hide();
                    showWindow(new WndPlayerPicker(
                            Messages.get(WndPlayerPicker.class, "pick_admin_add"),
                            info -> !info.isHost && !info.isAdmin,
                            info -> Mp.get().setPlayerAdmin(info.id, true)));
                }
            };
            add.setRect(0f, y, width, MpUi.i(BTN_H));
            add(add);
            y = add.bottom() + MpUi.px(GAP);

            StyledButton remove = new StyledButton(Chrome.Type.GREY_BUTTON_TR,
                    Messages.get(WndMpMenu.class, "admin_remove"), MpUi.font(9)) {
                @Override
                protected void onClick() {
                    hide();
                    showWindow(new WndPlayerPicker(
                            Messages.get(WndPlayerPicker.class, "pick_admin_remove"),
                            info -> !info.isHost && info.isAdmin,
                            info -> Mp.get().setPlayerAdmin(info.id, false)));
                }
            };
            remove.setRect(0f, y, width, MpUi.i(BTN_H));
            add(remove);
            y = remove.bottom() + MpUi.px(GAP);

            StyledButton close = new StyledButton(Chrome.Type.GREY_BUTTON_TR,
                    Messages.get(Mp.class, "cancel"), MpUi.font(9)) {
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
    }
}
