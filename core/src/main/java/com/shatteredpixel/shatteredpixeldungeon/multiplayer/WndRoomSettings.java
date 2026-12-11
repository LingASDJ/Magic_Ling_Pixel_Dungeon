package com.shatteredpixel.shatteredpixeldungeon.multiplayer;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;

/**
 * 房间内的房间设置：修改房间名、密码；人数上限只读（房间内不可修改）。
 */
public class WndRoomSettings extends Window {

    private static final int WIDTH = 260;

    private RenderedTextBlock roomNameValue;
    private RenderedTextBlock passwordState;
    private RenderedTextBlock playersLocked;
    private RedButton btnSetPassword;

    private boolean passwordEnabled;
    private String password = "";
    private final float width;

    public WndRoomSettings() {
        super();
        width = MpUi.windowWidth(WIDTH, chrome.marginHor());

        float y = 0f;
        RenderedTextBlock title = PixelScene.renderTextBlock(
                Messages.get(WndRoomSettings.class, "title"), MpUi.font(10));
        title.hardlight(TITLE_COLOR);
        title.maxWidth((int) width);
        title.setPos(0f, y);
        add(title);
        y = title.bottom() + MpUi.px(6f);

        roomNameValue = PixelScene.renderTextBlock(
                roomNameText(Mp.get().getRoomName()), MpUi.font(9));
        roomNameValue.maxWidth((int) width);
        roomNameValue.setPos(0f, y);
        add(roomNameValue);
        y = roomNameValue.bottom() + MpUi.px(2f);

        RedButton btnRoomName = new RedButton(
                Messages.get(WndRoomSettings.class, "change_name"), MpUi.font(9)) {
            @Override
            protected void onClick() {
                openRoomNameDialog();
            }
        };
        add(btnRoomName);
        btnRoomName.setRect(0f, y, width, MpUi.i(24f));
        y = btnRoomName.bottom() + MpUi.px(8f);

        RenderedTextBlock passwordLabel = PixelScene.renderTextBlock(
                Messages.get(WndRoomSettings.class, "password"), MpUi.font(9));
        passwordLabel.hardlight(0xAAAAAA);
        passwordLabel.maxWidth((int) width);
        passwordLabel.setPos(0f, y);
        add(passwordLabel);
        y = passwordLabel.bottom() + MpUi.px(3f);

        passwordEnabled = !Mp.get().getRoomPassword().isEmpty();
        password = Mp.get().getRoomPassword();

        float yesNoW = Math.min(MpUi.px(64f), (width - MpUi.px(8f)) / 3f);
        RedButton btnNo = new RedButton(Messages.get(MpRoomSetupScene.class, "no"),
                MpUi.font(9)) {
            @Override
            protected void onClick() {
                passwordEnabled = false;
                password = "";
                Mp.get().setRoomPassword("");
                refreshPassword();
            }
        };
        add(btnNo);
        btnNo.setRect(0f, y, yesNoW, MpUi.i(24f));

        RedButton btnYes = new RedButton(Messages.get(MpRoomSetupScene.class, "yes"),
                MpUi.font(9)) {
            @Override
            protected void onClick() {
                passwordEnabled = true;
                refreshPassword();
                if (password.isEmpty()) openPasswordDialog();
            }
        };
        add(btnYes);
        btnYes.setRect(yesNoW + MpUi.px(4f), y, yesNoW, MpUi.i(24f));

        btnSetPassword = new RedButton(Messages.get(WndRoomSettings.class, "set_password"),
                MpUi.font(9)) {
            @Override
            protected void onClick() {
                openPasswordDialog();
            }
        };
        add(btnSetPassword);
        btnSetPassword.setRect((yesNoW + MpUi.px(4f)) * 2f, y,
                width - (yesNoW + MpUi.px(4f)) * 2f, MpUi.i(24f));
        y += MpUi.i(24f) + MpUi.px(4f);

        passwordState = PixelScene.renderTextBlock(MpUi.font(8));
        passwordState.maxWidth((int) width);
        passwordState.alpha(0.8f);
        add(passwordState);
        passwordState.setPos(0f, y);
        y = passwordState.bottom() + MpUi.px(8f);

        playersLocked = PixelScene.renderTextBlock(
                Messages.get(WndRoomSettings.class, "players_locked",
                        Mp.get().getRoomMaxPlayers()), MpUi.font(8));
        playersLocked.hardlight(0x888888);
        playersLocked.maxWidth((int) width);
        playersLocked.setPos(0f, y);
        add(playersLocked);
        y = playersLocked.bottom() + MpUi.px(10f);

        RedButton btnClose = new RedButton(Messages.get(WndRoomSettings.class, "close"),
                MpUi.font(9)) {
            @Override
            protected void onClick() {
                hide();
            }
        };
        add(btnClose);
        btnClose.setRect(0f, y, width, MpUi.i(26f));
        y = btnClose.bottom() + MpUi.px(6f);

        refreshPassword();
        resize((int) Math.ceil(width), (int) Math.ceil(y));
    }

    private void openRoomNameDialog() {
        ShatteredPixelDungeon.scene().addToFront(new WndTextInput(
                Messages.get(WndRoomSettings.class, "name_title"),
                Messages.get(WndRoomSettings.class, "name_prompt"),
                Mp.get().getRoomName(), 32, false,
                Messages.get(Mp.class, "ok"),
                Messages.get(Mp.class, "cancel")) {
            @Override
            public void onSelect(boolean positive, String text) {
                if (!positive) return;
                Mp.get().setRoomName(text);
                roomNameValue.text(roomNameText(Mp.get().getRoomName()));
            }
        });
    }

    private void openPasswordDialog() {
        ShatteredPixelDungeon.scene().addToFront(new WndTextInput(
                Messages.get(WndRoomSettings.class, "password_title"),
                Messages.get(WndRoomSettings.class, "password_prompt"),
                password, 32, false,
                Messages.get(Mp.class, "ok"),
                Messages.get(Mp.class, "cancel")) {
            @Override
            public void onSelect(boolean positive, String text) {
                if (!positive) return;
                password = text == null ? "" : text.trim();
                passwordEnabled = true;
                Mp.get().setRoomPassword(password);
                refreshPassword();
            }
        });
    }

    private void refreshPassword() {
        passwordState.text(passwordEnabled
                ? (password.isEmpty()
                ? Messages.get(WndRoomSettings.class, "password_none")
                : Messages.get(WndRoomSettings.class, "password_set"))
                : Messages.get(WndRoomSettings.class, "password_none"));

        btnSetPassword.visible = passwordEnabled;
    }

    private static String roomNameText(String name) {
        String clean = name == null ? "" : name.trim();
        if (clean.isEmpty()) clean = Messages.get(Mp.class, "default_room_name");
        if (clean.length() > 22) clean = clean.substring(0, 22) + "…";
        return Messages.get(WndRoomSettings.class, "room_name", clean);
    }
}
