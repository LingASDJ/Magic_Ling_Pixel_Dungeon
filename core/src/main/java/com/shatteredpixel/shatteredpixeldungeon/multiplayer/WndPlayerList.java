package com.shatteredpixel.shatteredpixeldungeon.multiplayer;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSkins;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * /list 的玩家列表窗口（房主/访客都可打开）。
 * 每行：职业图标、玩家名+身份（房主/管理员/访客）、血量条+数值、楼层、网络状态；每 3 秒刷新一次。
 * 团建线：列表改为可滚动，支持 100 人。
 */
public class WndPlayerList extends Window {

    private static final int WIDTH = 260;
    private static final int ROW_HEIGHT = 27;
    private static final int GAP = 2;
    private static final float HP_BAR_WIDTH = 90f;
    private static final float HP_BAR_HEIGHT = 4f;

    /** 实际窗口宽度：竖屏铺满屏幕，横屏保持设计宽度。 */
    private final float width;
    private final float top;
    private ScrollPane pane;
    private final List<Mp.PlayerInfo> currentList = new ArrayList<>();
    private long lastRefresh = 0L;

    /** 玩家列表窗口（/list）。 */
    public WndPlayerList() {
        width = MpUi.windowWidth(WIDTH, chrome.marginHor());
        RenderedTextBlock title = PixelScene.renderTextBlock(
                Messages.get(WndPlayerList.class, "title"), MpUi.font(9));
        title.hardlight(TITLE_COLOR);
        title.setPos(0f, 0f);
        title.maxWidth((int) width);
        add(title);

        top = title.bottom() + MpUi.px(4f);
        pane = new ScrollPane(new Component()) {
            @Override
            public void onClick(float x, float y) {
                if (wasDragging()) return;
                float step = MpUi.i(ROW_HEIGHT) + MpUi.px(GAP);
                int index = (int) (y / step);
                if (index < 0 || index >= currentList.size()) return;
                if (y - index * step > MpUi.i(ROW_HEIGHT)) return;
                // 先关闭列表：否则详情窗口关闭后列表仍留在底层，会再次拦截点击/重复打开旧详情
                hide();
                Mp.get().showRemoteHero(currentList.get(index).id);
            }
        };
        add(pane);
        rebuild();
        lastRefresh = System.currentTimeMillis();
    }

    private void rebuild() { // skipcq: JAVA-R1000 每行玩家信息元素多：复杂度高但已实测稳定
        List<Mp.PlayerInfo> list = Mp.get().getPlayerList();
        currentList.clear();
        currentList.addAll(list);

        Component content = pane.content();
        float scroll = content.camera.scroll.y;
        content.clear();

        float y = 0f;
        for (Mp.PlayerInfo info : list) {
            if (info.heroClass != null) {
                Image icon = HeroSkins.listAvatar(info.heroClass, info.skin, info.tier);
                if (icon == null) {
                    icon = new Image(info.heroClass.spritesheet(), 0, 0, 12, 15);
                    icon.scale.set(MpUi.scale());
                } else {
                    // 皮肤头像尺寸不一（普通 12×15、特殊 20×22 / 28×19）：统一缩放到行高内
                    float fit = Math.min(12f / icon.width(), 15f / icon.height());
                    icon.scale.set(MpUi.scale() * fit);
                }
                icon.setPos(0f, y + MpUi.px(1f));
                content.add(icon);
            } else {
                RenderedTextBlock unknown = PixelScene.renderTextBlock("?", MpUi.font(8));
                unknown.setPos(MpUi.px(3f), y + MpUi.px(3f));
                content.add(unknown);
            }

            String baseName = (info.name == null || info.name.isEmpty())
                    ? Messages.get(WndPlayerList.class, "default_name") : info.name;
            if (info.isSelf) baseName += Messages.get(WndPlayerList.class, "self_suffix");
            RenderedTextBlock name = PixelScene.renderTextBlock(baseName, MpUi.font(7));
            name.maxWidth((int) Math.max(MpUi.px(40f), width - MpUi.px(120f)));
            name.hardlight(0xFFFFFFFF);
            name.setPos(MpUi.px(16f), y + MpUi.px(1f));
            content.add(name);

            // 身份标签单独着色：房主红、管理员黄、访客白
            String roleKey = info.isHost ? "host_suffix"
                    : (info.isAdmin ? "admin_suffix" : "guest_suffix");
            int roleColor = info.isHost ? 0xFFFF4444
                    : (info.isAdmin ? 0xFFFFD700 : 0xFFFFFFFF);
            RenderedTextBlock role = PixelScene.renderTextBlock(
                    Messages.get(WndPlayerList.class, roleKey), MpUi.font(7));
            role.hardlight(roleColor);
            role.setPos(MpUi.px(16f) + name.width() + MpUi.px(3f), y + MpUi.px(1f));
            content.add(role);

            RenderedTextBlock state = PixelScene.renderTextBlock(statusText(info), MpUi.font(6));
            state.setPos(width - state.width() - MpUi.px(2f), y + MpUi.px(2f));
            content.add(state);

            // 血量条（第二行）：背景 + 按比例填充 + 数值
            float barX = MpUi.px(16f);
            float barY = y + MpUi.px(16f);
            float hpBarWidth = MpUi.px(HP_BAR_WIDTH);
            float hpBarHeight = MpUi.px(HP_BAR_HEIGHT);
            ColorBlock hpBg = new ColorBlock(hpBarWidth, hpBarHeight, 0xCC330000);
            hpBg.setPos(barX, barY);
            content.add(hpBg);
            boolean hasHp = info.hp >= 0 && info.ht > 0;
            if (hasHp) {
                float ratio = Math.max(0f, Math.min(1f, info.hp / (float) info.ht));
                ColorBlock hpFill = new ColorBlock(
                        hpBarWidth * ratio, hpBarHeight, 0xFF44CC44);
                hpFill.setPos(barX, barY);
                content.add(hpFill);
            }
            RenderedTextBlock hpText = PixelScene.renderTextBlock(
                    hasHp ? Messages.get(WndPlayerList.class, "hp_value", info.hp, info.ht)
                            : Messages.get(WndPlayerList.class, "floor_unknown"), MpUi.font(6));
            hpText.setPos(barX + hpBarWidth + MpUi.px(4f), y + MpUi.px(14f));
            content.add(hpText);

            // 楼层（第二行右侧）
            String floorText = info.depth > 0
                    ? Messages.get(WndPlayerList.class, "floor", info.depth)
                    : Messages.get(WndPlayerList.class, "floor_unknown");
            RenderedTextBlock floor = PixelScene.renderTextBlock(floorText, MpUi.font(6));
            floor.setPos(width - floor.width() - MpUi.px(2f), y + MpUi.px(14f));
            content.add(floor);

            y += MpUi.i(ROW_HEIGHT) + MpUi.px(GAP);
        }

        // 底部提示：点击玩家行查看英雄详情
        RenderedTextBlock hint = PixelScene.renderTextBlock(
                Messages.get(WndPlayerList.class, "click_hint"), MpUi.font(6));
        hint.hardlight(0x808080);
        hint.setPos(0f, y + MpUi.px(2f));
        content.add(hint);
        y += hint.height() + MpUi.px(4f);

        content.setSize(width, Math.max(MpUi.px(1f), y));

        float maxHeight = MpUi.windowHeightLimit(chrome.marginVer()) - top - MpUi.px(6f);
        float paneHeight = Math.min(y, Math.max(MpUi.i(ROW_HEIGHT), maxHeight));
        if (paneHeight < MpUi.px(20f)) paneHeight = MpUi.px(20f);
        int newHeight = (int) Math.ceil(top + paneHeight + MpUi.px(6f));
        if (newHeight != height) {
            resize((int) Math.ceil(width), newHeight);
        }
        // resize 会移动窗口 camera，pane 必须在最终窗口位置重新布局
        pane.setRect(0f, top, width, paneHeight);
        if (scroll > 0f) {
            pane.scrollTo(0, Math.min(scroll,
                    Math.max(0f, y - paneHeight)));
        }
        pane.refreshPointerPriority();
    }

    private String statusText(Mp.PlayerInfo info) {
        if (info.isSelf) return Messages.get(WndPlayerList.class, "local");
        if (info.rttMs >= 0) return info.rttMs + " ms";
        if (info.timeout) return Messages.get(WndPlayerList.class, "timeout");
        return Messages.get(WndPlayerList.class, "measuring");
    }

    @Override
    public void onBackPressed() {
        // 滚动列表时手指移出窗口，blocker 可能误判为点击外部
        if (pane != null && (pane.isDragging() || pane.wasDragging())) return;
        super.onBackPressed();
    }

    @Override
    /** 每帧刷新界面状态。 */
    public void update() {
        super.update();
        long now = System.currentTimeMillis();
        if (now - lastRefresh >= 3000L) {
            lastRefresh = now;
            rebuild();
        }
    }
}
