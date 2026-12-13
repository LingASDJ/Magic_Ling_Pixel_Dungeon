package com.shatteredpixel.shatteredpixeldungeon.multiplayer;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.StartScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Archs;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.OptionSlider;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.audio.Music;

/**
 * 开房前的房间设置：模式、人数、密码、存档；点「开房」才真正创建/连接房间。
 */
public class MpRoomSetupScene extends PixelScene {

    private int margin;
    private int btnHeight;
    private int gap;
    private float contentX;
    private float contentW;
    /** 横向矮屏（桌面/手机横屏）使用更小的纵向间距，避免内容压到「开房」按钮。 */
    private float blockGap;
    private float labelGap;

    private RedButton[] modeButtons;
    private OptionSlider playersSlider;
    private RenderedTextBlock playerStep3;
    private RenderedTextBlock playersLabel;
    private RenderedTextBlock teamModeText;
    private long teamPressStart = 0L;
    private boolean teamPressActive = false;
    private RedButton btnRoomName;
    private RedButton btnPasswordNo;
    private RedButton btnPasswordYes;
    private RedButton btnSetPassword;
    private RedButton btnSave;
    private IconButton btnSaveDetails;
    private RenderedTextBlock saveText;
    private RenderedTextBlock passwordState;
    private RedButton btnOtherSettings;
    private RenderedTextBlock otherState;
    private RenderedTextBlock otherLabel;

    private boolean passwordEnabled;
    private String password = "";

    private static String text(String key, Object... args) {
        return Messages.get(MpRoomSetupScene.class, key, args);
    }

    @Override
    public void create() {
        super.create();
        PixelScene.uiCamera.visible = false;
        Music.INSTANCE.play(Assets.Music.THEME, true);

        int w = Camera.main.width;
        int h = Camera.main.height;
        margin = Math.max(1, Math.round(MpUi.sideMargin()));
        btnHeight = MpUi.i(MpUi.portrait() ? 30f : 28f);
        gap = MpUi.i(5);
        contentW = MpUi.contentWidth(300f);
        contentX = (w - contentW) / 2f;
        // 横屏行数变多（模式说明/滑动条/房间名/密码/存档），压缩间距保证不压住「开房」。
        blockGap = MpUi.portrait() ? MpUi.px(12f) : MpUi.px(4f);
        labelGap = MpUi.portrait() ? MpUi.px(5f) : MpUi.px(2f);

        // 从设置对象恢复（选档/新建档会切场景再回来）
        Mp.RoomSetup setup = Mp.get().getRoomSetup();
        passwordEnabled = setup.passwordEnabled || !setup.password.isEmpty();
        password = setup.password == null ? "" : setup.password;

        Archs archs = new Archs();
        archs.setSize(w, h);
        addToBack(archs);

        ExitButton back = new ExitButton() {
            @Override
            protected void onClick() {
                leaveSetup();
            }
        };
        back.setPos(0, 0);
        add(back);

        float y = Math.max(MpUi.portrait() ? MpUi.px(28f) : MpUi.px(22f),
                back.bottom() + MpUi.px(2f));

        RenderedTextBlock title = PixelScene.renderTextBlock(text("title"), MpUi.font(14));
        title.setPos(0, y);
        title.setPos(contentX + (contentW - title.width()) / 2f, y);
        align(title);
        add(title);
        y = title.bottom() + blockGap;

        // 玩法模式 + 模式说明
        y = sectionLabel(text("mode"), y);
        modeButtons = new RedButton[Mp.RoomMode.values().length];
        float detailW = btnHeight;
        float bw = (contentW - detailW - gap * 3) / modeButtons.length;
        float x = contentX;
        for (int i = 0; i < modeButtons.length; i++) {
            final Mp.RoomMode mode = Mp.RoomMode.values()[i];
            modeButtons[i] = new RedButton(mode.title(), MpUi.font(10)) {
                @Override
                protected void onClick() {
                    Mp.RoomSetup setup = Mp.get().getRoomSetup();
                    setup.mode = mode;
                    // 异界同战只允许新建存档：切换过来时丢弃已选的旧存档。
                    if (mode == Mp.RoomMode.CROSS && setup.saveSelected && !setup.isNew) {
                        setup.saveSelected = false;
                        setup.slot = -1;
                        setup.seed = Long.MIN_VALUE;
                        setup.hostClass = null;
                        setup.depth = 0;
                        setup.level = 1;
                        setup.rulesCaptured = false;
                    }
                    refreshModeButtons();
                    refreshSave();
                }
            };
            add(modeButtons[i]);
            modeButtons[i].setRect(x, y, bw, btnHeight);
            x += bw + gap;
        }
        IconButton btnModeDetails = new IconButton(Icons.get(Icons.INFO)) {
            @Override
            protected void onClick() {
                ShatteredPixelDungeon.scene().addToFront(new WndTitledMessage(
                        Icons.get(Icons.INFO),
                        MpRoomSetupScene.text("mode_details_title"),
                        MpRoomSetupScene.text("mode_details_body")));
            }
        };
        add(btnModeDetails);
        btnModeDetails.setRect(x, y, detailW, detailW);
        y += btnHeight + blockGap;

        // 人数上限（滑动条）。未解锁团建模式时范围 2~4；长按解锁后重建为 2~100。
        playersLabel = sectionLabelBlock(text("players"), y);
        y = playersLabel.bottom() + labelGap;
        Mp.RoomSetup setupForPlayers = Mp.get().getRoomSetup();
        int sliderMax = setupForPlayers.teamBuild
                ? Mp.TEAM_BUILD_MAX_PLAYERS : Mp.DEFAULT_MAX_PLAYERS;
        float sliderHeight = MpUi.i(MpUi.portrait() ? 40f : 32f);
        playersSlider = new OptionSlider("", "2", String.valueOf(sliderMax), 2, sliderMax) {
            @Override
            protected void onChange() {
                Mp.RoomSetup setup = Mp.get().getRoomSetup();
                int value = getSelectedValue();
                setup.maxPlayers = value;
                setup.teamBuild = value > Mp.DEFAULT_MAX_PLAYERS;
                refreshPlayerSelection();
                refreshTeamMode();
            }
        };
        add(playersSlider);
        playersSlider.setRect(contentX, y, contentW, sliderHeight);
        playersSlider.setSelectedValue(Math.max(2,
                Math.min(sliderMax, setupForPlayers.maxPlayers)));
        if (setupForPlayers.teamBuild) {
            // 团建模式：人数锁定为 100，滑动条只显示、不可拖动。
            playersSlider.active = false;
        } else {
            // 普通 2/3/4 滑动条：OptionSlider 只画 2、4 两个端点，
            // 这里补上中间的 3，保证每一档都有数字。
            playerStep3 = PixelScene.renderTextBlock("3", MpUi.font(6));
            playerStep3.maxWidth((int) contentW);
            add(playerStep3);
            playerStep3.setPos(0f, 0f);
            float tickX = contentX + 2f + (contentW - 5f) / 2f;
            float tickY = y + sliderHeight - 7f - 5f - playerStep3.height();
            playerStep3.setPos(tickX - playerStep3.width() / 2f, tickY);
        }

        // 隐藏团建开关：解锁后长按「人数上限」5 秒。
        PointerArea teamModeHold = new PointerArea(
                contentX - MpUi.px(2f), playersLabel.top() - MpUi.px(2f),
                Math.max(playersLabel.width(), MpUi.px(70f)) + MpUi.px(4f),
                playersLabel.height() + MpUi.px(4f)) {
            @Override
            protected void onPointerDown(PointerEvent event) {
                teamPressStart = System.currentTimeMillis();
                teamPressActive = true;
            }

            @Override
            protected void onPointerUp(PointerEvent event) {
                if (!teamPressActive) return;
                teamPressActive = false;
                long held = System.currentTimeMillis() - teamPressStart;
                if (held >= 5000L && Mp.isTeamBuildUnlocked()) {
                    Mp.RoomSetup setup = Mp.get().getRoomSetup();
                    // 再长按 5 秒可以解除团建模式，恢复正常 2~4 滑动条。
                    setup.teamBuild = !setup.teamBuild;
                    setup.maxPlayers = setup.teamBuild
                            ? Mp.TEAM_BUILD_MAX_PLAYERS : Mp.DEFAULT_MAX_PLAYERS;
                    // 重建场景以切换滑动条范围/锁定状态。
                    ShatteredPixelDungeon.switchNoFade(MpRoomSetupScene.class);
                }
            }
        };
        add(teamModeHold);

        teamModeText = PixelScene.renderTextBlock(MpUi.font(9));
        teamModeText.maxWidth((int) contentW);
        teamModeText.hardlight(0xFFFF44);
        add(teamModeText);
        teamModeText.setPos(contentX, y + sliderHeight + MpUi.px(2f));
        y += sliderHeight + (MpUi.portrait() ? MpUi.px(14f) : MpUi.px(10f)) + blockGap;

        // 房间名
        y = sectionLabel(text("room_name"), y);
        btnRoomName = new RedButton(roomNameText(Mp.get().getRoomSetup().roomName),
                MpUi.font(9)) {
            @Override
            protected void onClick() {
                openRoomNameDialog();
            }
        };
        add(btnRoomName);
        btnRoomName.setRect(contentX, y, contentW, btnHeight);
        y += btnHeight + blockGap;

        // 密码开关：只有点「是」才显示「设置密码」
        y = sectionLabel(text("password"), y);
        float yesNoW = Math.min(MpUi.px(70f), (contentW - gap * 2) / 3f);
        btnPasswordNo = new RedButton(text("no"), MpUi.font(10)) {
            @Override
            protected void onClick() {
                passwordEnabled = false;
                password = "";
                Mp.RoomSetup setup = Mp.get().getRoomSetup();
                setup.password = "";
                setup.passwordEnabled = false;
                refreshPassword();
            }
        };
        add(btnPasswordNo);
        btnPasswordNo.setRect(contentX, y, yesNoW, btnHeight);

        btnPasswordYes = new RedButton(text("yes"), MpUi.font(10)) {
            @Override
            protected void onClick() {
                // 只切换为「需要密码」并显示「设置密码」按钮；
                // 真正打开输入框由该按钮负责。
                passwordEnabled = true;
                Mp.get().getRoomSetup().passwordEnabled = true;
                refreshPassword();
            }
        };
        add(btnPasswordYes);
        btnPasswordYes.setRect(contentX + yesNoW + gap, y, yesNoW, btnHeight);

        btnSetPassword = new RedButton(Messages.get(MpRoomScene.class, "set_password"),
                MpUi.font(10)) {
            @Override
            protected void onClick() {
                openPasswordDialog();
            }
        };
        add(btnSetPassword);
        btnSetPassword.setRect(contentX + (yesNoW + gap) * 2f, y,
                contentW - (yesNoW + gap) * 2f, btnHeight);

        passwordState = PixelScene.renderTextBlock(MpUi.font(9));
        passwordState.maxWidth((int) contentW);
        passwordState.alpha(0.8f);
        add(passwordState);
        passwordState.setPos(contentX, y + btnHeight + MpUi.px(3f));
        refreshPassword();
        y = passwordState.bottom() + blockGap;

        // 其他设置（二级菜单：PvP 等）。横屏高度紧张时压缩为单按钮。
        float otherTop = y;
        otherLabel = sectionLabelBlock(text("other"), y);
        otherLabel.visible = MpUi.portrait();
        y = MpUi.portrait() ? otherLabel.bottom() + labelGap : otherTop;
        btnOtherSettings = new RedButton(text("other_btn"), MpUi.font(10)) {
            @Override
            protected void onClick() {
                ShatteredPixelDungeon.scene().addToFront(
                        new WndRoomExtras(MpRoomSetupScene.this::refreshOther));
            }
        };
        add(btnOtherSettings);
        btnOtherSettings.setRect(contentX, y, contentW, btnHeight);
        y += btnHeight + MpUi.px(3f);
        otherState = PixelScene.renderTextBlock(MpUi.font(9));
        otherState.maxWidth((int) contentW);
        otherState.alpha(0.8f);
        otherState.visible = MpUi.portrait();
        add(otherState);
        otherState.setPos(contentX, y);
        refreshOther();
        y = (MpUi.portrait() ? otherState.bottom() : btnOtherSettings.bottom()) + blockGap;

        // 存档
        y = sectionLabel(text("save"), y);
        saveText = PixelScene.renderTextBlock(MpUi.font(9));
        add(saveText);

        btnSaveDetails = new IconButton(Icons.get(Icons.INFO)) {
            @Override
            protected void onClick() {
                ShatteredPixelDungeon.scene().addToFront(new WndWorldDetails(
                        Mp.WorldInfo.fromSetup(Mp.get().getRoomSetup())));
            }
        };
        add(btnSaveDetails);
        saveText.setPos(contentX, y);
        // 先填入真实文本再测量，否则空文本高度为 0，后面的按钮会压住状态文字。
        refreshSave();
        y = saveText.bottom() + MpUi.px(4f);

        btnSave = new RedButton(Messages.get(MpRoomScene.class, "choose_save"), MpUi.font(10)) {
            @Override
            protected void onClick() {
                StartScene.openSetupSelect();
            }
        };
        add(btnSave);
        btnSave.setRect(contentX, y, contentW, btnHeight);
        y += btnHeight + MpUi.px(4f);

        // 横屏高度紧张时不显示提示；竖屏保留。
        if (MpUi.portrait()) {
            RenderedTextBlock hint = PixelScene.renderTextBlock(text("save_hint"), MpUi.font(8));
            hint.maxWidth((int) contentW);
            hint.alpha(0.65f);
            hint.setPos(contentX, y);
            add(hint);
        }

        // 底部：开房
        RedButton btnOpen = new RedButton(text("open"), MpUi.font(12)) {
            @Override
            protected void onClick() {
                openRoom();
            }
        };
        add(btnOpen);
        btnOpen.setRect(contentX, h - btnHeight - MpUi.px(4f), contentW, btnHeight);

        refreshModeButtons();
        refreshPlayerSelection();
        refreshTeamMode();
        refreshPassword();
        refreshSave();
        refreshRoomName();
        fadeIn();
    }

    @Override
    protected void onBackPressed() {
        leaveSetup();
    }

    private void leaveSetup() {
        Mp.get().resetRoomSetup();
        ShatteredPixelDungeon.switchNoFade(MpLobbyScene.class);
    }

    private float sectionLabel(String label, float y) {
        return sectionLabelBlock(label, y).bottom() + labelGap;
    }

    private RenderedTextBlock sectionLabelBlock(String label, float y) {
        RenderedTextBlock t = PixelScene.renderTextBlock(label, MpUi.font(10));
        t.hardlight(0xAAAAAA);
        t.maxWidth((int) contentW);
        t.setPos(contentX, y);
        add(t);
        return t;
    }

    private void refreshModeButtons() {
        if (modeButtons == null) return;
        Mp.RoomMode selected = Mp.get().getRoomSetup().mode;
        for (int i = 0; i < modeButtons.length; i++) {
            Mp.RoomMode mode = Mp.RoomMode.values()[i];
            String label = mode.title();
            if (!label.equals(modeButtons[i].text())) {
                modeButtons[i].text(label);
            }
            // 不用 [ ] 标记：本作 RenderedTextBlock 把 [ ] 当粉色高亮标签，
            // 会把括号吃掉并改成粉色。这里直接改文字颜色表示选中。
            modeButtons[i].textColor(mode == selected ? 0xFFFF44 : 0xFFFFFF);
        }
    }

    /** 人数标签显示当前滑动条值。 */
    private void refreshPlayerSelection() {
        if (playersLabel == null) return;
        Mp.RoomSetup setup = Mp.get().getRoomSetup();
        playersLabel.text(text("players_value", setup.maxPlayers));
    }

    /** 团建模式提示：只有长按解锁后才显示。 */
    private void refreshTeamMode() {
        if (teamModeText == null) return;
        Mp.RoomSetup setup = Mp.get().getRoomSetup();
        teamModeText.visible = setup.teamBuild;
        teamModeText.text(setup.teamBuild
                ? text("team_mode", setup.maxPlayers) : "");
    }

    private void refreshRoomName() {
        if (btnRoomName == null) return;
        Mp.RoomSetup setup = Mp.get().getRoomSetup();
        btnRoomName.text(roomNameText(setup.roomName));
    }

    /** 按钮上只显示较短房间名；完整名称仍在编辑框里。 */
    private static String roomNameText(String name) {
        String clean = name == null ? "" : name.trim();
        if (clean.isEmpty()) clean = Messages.get(Mp.class, "default_room_name");
        if (clean.length() > 18) clean = clean.substring(0, 18) + "…";
        return clean;
    }

    private void openRoomNameDialog() {
        final Mp.RoomSetup setup = Mp.get().getRoomSetup();
        ShatteredPixelDungeon.scene().addToFront(new WndTextInput(
                text("room_name_title"),
                text("room_name_prompt"),
                setup.roomName, 32, false,
                Messages.get(Mp.class, "ok"),
                Messages.get(Mp.class, "cancel")) {
            @Override
            public void onSelect(boolean positive, String input) {
                if (!positive) return;
                setup.roomName = (input == null || input.trim().isEmpty())
                        ? Messages.get(Mp.class, "default_room_name")
                        : input.trim();
                refreshRoomName();
            }
        });
    }

    private void refreshPassword() {
        if (passwordState == null) return;
        passwordState.text(passwordEnabled
                ? (password.isEmpty() ? text("password_none") : text("password_set"))
                : text("password_none"));
        passwordState.setPos(contentX, btnPasswordNo.bottom() + MpUi.px(3f));
        btnSetPassword.visible = passwordEnabled;
        btnPasswordNo.text(text("no"));
        btnPasswordYes.text(text("yes"));
        btnPasswordNo.textColor(passwordEnabled ? 0xFFFFFF : 0xFFFF44);
        btnPasswordYes.textColor(passwordEnabled ? 0xFFFF44 : 0xFFFFFF);
    }

    /** 其他设置状态：目前只有 PvP 开关。 */
    private void refreshOther() {
        if (btnOtherSettings == null || otherState == null) return;
        Mp.RoomSetup setup = Mp.get().getRoomSetup();
        if (MpUi.portrait()) {
            btnOtherSettings.text(text("other_btn"));
        } else {
            btnOtherSettings.text(text("other_btn_pvp",
                    setup.pvpEnabled ? text("pvp_on_short") : text("pvp_off_short")));
        }
        otherState.text(setup.pvpEnabled
                ? text("pvp_on") : text("pvp_off"));
    }

    private void refreshSave() {
        if (saveText == null) return;
        Mp.RoomSetup setup = Mp.get().getRoomSetup();
        String line;
        if (!setup.saveSelected || setup.seed == Long.MIN_VALUE) {
            line = Messages.get(MpRoomScene.class, "save_none")
                    + " · " + text("later");
        } else if (setup.isNew) {
            line = Messages.get(MpRoomScene.class, "save_new", seedText(setup.seed));
        } else {
            line = Messages.get(MpRoomScene.class, "save_existing",
                    setup.slot, setup.depth, classTitle(setup.hostClass));
        }
        int saveDetailsSize = MpUi.i(18f);
        saveText.maxWidth((int) Math.max(MpUi.px(40f), contentW - saveDetailsSize - gap));
        saveText.text(line);
        if (btnSaveDetails != null) {
            btnSaveDetails.setRect(contentX + contentW - saveDetailsSize,
                    saveText.top() + (saveText.height() - saveDetailsSize) / 2f,
                    saveDetailsSize, saveDetailsSize);
            btnSaveDetails.enable(setup.saveSelected && setup.seed != Long.MIN_VALUE);
        }
    }

    private void openPasswordDialog() {
        ShatteredPixelDungeon.scene().addToFront(new WndTextInput(
                Messages.get(MpRoomScene.class, "password_title"),
                Messages.get(MpRoomScene.class, "password_prompt"),
                password, 32, false,
                Messages.get(Mp.class, "ok"),
                Messages.get(Mp.class, "cancel")) {
            @Override
            public void onSelect(boolean positive, String text) {
                if (!positive) return;
                password = text == null ? "" : text.trim();
                passwordEnabled = true;
                Mp.RoomSetup setup = Mp.get().getRoomSetup();
                setup.password = password;
                setup.passwordEnabled = true;
                refreshPassword();
            }
        });
    }

    private void openRoom() {
        Mp.RoomSetup setup = Mp.get().getRoomSetup();
        if (passwordEnabled && (password == null || password.trim().isEmpty())) {
            ShatteredPixelDungeon.scene().addToFront(new WndMessage(text("need_password")));
            openPasswordDialog();
            return;
        }
        setup.password = passwordEnabled ? password : "";
        if (Mp.get().role != Mp.Role.NONE) {
            ShatteredPixelDungeon.scene().addToFront(new WndMessage(text("create_failed")));
            return;
        }
        if (Mp.get().hostViaServerFromSetup(Mp.defaultServerAddress())) {
            ShatteredPixelDungeon.switchNoFade(MpRoomScene.class);
        } else {
            ShatteredPixelDungeon.scene().addToFront(new WndMessage(text("create_failed")));
        }
    }

    private static String classTitle(HeroClass cls) {
        return cls == null
                ? Messages.get(MpRoomScene.class, "no_hero")
                : Messages.titleCase(cls.title());
    }

    private static String seedText(long seed) {
        try {
            return DungeonSeed.convertToCode(seed);
        } catch (IllegalArgumentException e) {
            return String.valueOf(seed);
        }
    }
}
