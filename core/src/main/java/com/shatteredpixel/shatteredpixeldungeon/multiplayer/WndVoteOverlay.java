package com.shatteredpixel.shatteredpixeldungeon.multiplayer;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;

/**
 * 统一投票/等待浮层（模式投票、副本 Boss 投票、普通 Boss 投票、Boss 楼梯等待共用）。
 *
 * <p>行为：</p>
 * <ul>
 *   <li>非阻塞 Component，固定在屏幕正上方小窗显示，不遮罩、不拦截游戏输入；</li>
 *   <li>正文显示等待人数、已准备的玩家、30 秒倒计时（超时默认取消）；</li>
 *   <li>「关闭」只最小化为顶部小条，点「展开」恢复，不会真正关闭弹窗；</li>
 *   <li>「取消投票」按钮只对发起者显示；其他玩家没有该按钮。</li>
 * </ul>
 *
 * <p>数据全部由 {@link Mp} 提供（每帧轮询），本类只负责显示与按钮回调。</p>
 */
public class WndVoteOverlay extends Component {

    /** 浮层种类。 */
    public enum Kind {
        MODE_VOTE,
        SPECIAL_BOSS_VOTE,
        COOP_BOSS_VOTE,
        BOSS_WAIT
    }

    private static final float WIDTH = 200f;
    private static final float BTN_H = 14f;
    private static final float GAP = 3f;
    private static final float PAD = 3f;
    private static final float EXPAND_W = 36f;

    private final Kind kind;

    private NinePatch bg;
    private RenderedTextBlock title;
    private RenderedTextBlock body;
    private RenderedTextBlock miniText;
    private RedButton btnCancel;
    private RedButton btnClose;
    private RedButton btnExpand;

    private String lastText = "";
    private String lastMini = "";
    private boolean lastActive;
    private boolean lastInitiator;
    private boolean minimized = false;

    public WndVoteOverlay(Kind kind) {
        super();
        this.kind = kind;
        camera = PixelScene.uiCamera;

        bg = Chrome.get(Chrome.Type.TOAST);
        bg.alpha(0.78f);
        bg.camera = PixelScene.uiCamera;
        addToBack(bg);

        title = PixelScene.renderTextBlock(
                Mp.get().getVoteOverlayTitle(kind), MpUi.font(7));
        title.hardlight(0xFFFF88);
        title.camera = PixelScene.uiCamera;
        add(title);

        body = PixelScene.renderTextBlock("", MpUi.font(6));
        body.camera = PixelScene.uiCamera;
        add(body);

        miniText = PixelScene.renderTextBlock("", MpUi.font(6));
        miniText.hardlight(0xFFFF88);
        miniText.camera = PixelScene.uiCamera;
        add(miniText);

        btnCancel = new RedButton(
                Mp.get().getVoteOverlayCancelLabel(), MpUi.font(6)) {
            @Override
            protected void onClick() {
                Mp.get().cancelVoteOverlay(kind);
            }
        };
        btnCancel.camera = PixelScene.uiCamera;
        add(btnCancel);

        // 「关闭」只最小化，不结束也不关闭弹窗。
        btnClose = new RedButton(Mp.get().getVoteOverlayCloseLabel(), MpUi.font(6)) {
            @Override
            protected void onClick() {
                minimized = true;
                refresh(true);
            }
        };
        btnClose.camera = PixelScene.uiCamera;
        add(btnClose);

        btnExpand = new RedButton(Mp.get().getVoteOverlayExpandLabel(), MpUi.font(6)) {
            @Override
            protected void onClick() {
                minimized = false;
                refresh(true);
            }
        };
        btnExpand.camera = PixelScene.uiCamera;
        add(btnExpand);

        refresh(true);
    }

    /** 兼容旧窗口：由 Mp 在投票结束/场景切换时移除浮层。 */
    public void hide() {
        if (parent != null) killAndErase();
    }

    /** 兼容旧等待窗：外部请求立刻刷新一次文字。 */
    public void refreshText() {
        refresh(true);
    }

    @Override
    public void update() {
        super.update();
        if (!Mp.get().isVoteOverlayActive(kind)) {
            // 投票已结算/取消时 Mp 会主动移除；这里不再刷新，避免显示过期内容。
            return;
        }
        refresh(false);
    }

    private void refresh(boolean force) {
        boolean active = Mp.get().isVoteOverlayActive(kind);
        String text = active ? Mp.get().getVoteOverlayBody(kind) : "";
        if (text == null) text = "";
        String mini = active ? Mp.get().getVoteOverlayMini(kind) : "";
        if (mini == null) mini = "";
        boolean initiator = active && Mp.get().isVoteOverlayInitiator(kind);
        if (!force && text.equals(lastText) && mini.equals(lastMini)
                && active == lastActive && initiator == lastInitiator) {
            return;
        }
        lastText = text;
        lastMini = mini;
        lastActive = active;
        lastInitiator = initiator;

        if (!active) {
            return;
        }

        title.visible = !minimized;
        body.visible = !minimized;
        btnClose.visible = !minimized;
        // 非发起者没有「取消投票」按钮。
        btnCancel.visible = !minimized && initiator;
        btnExpand.visible = minimized;
        miniText.visible = minimized;

        if (minimized) {
            miniText.text(mini);
        } else {
            body.text(text);
        }
        layoutWindow();
    }

    private void layoutWindow() {
        float w = Math.min(MpUi.px(WIDTH), MpUi.screenWidth() - MpUi.px(8f));
        float pad = MpUi.px(PAD);
        float gap = MpUi.px(GAP);
        float bh = MpUi.px(BTN_H);
        // Component 不会自动平移子元素，所有子控件必须用绝对屏幕坐标。
        float sx = (MpUi.screenWidth() - w) / 2f;
        float sy = MpUi.px(6f);
        setPos(sx, sy);

        if (minimized) {
            float ew = MpUi.px(EXPAND_W);
            miniText.maxWidth((int) Math.max(MpUi.px(30f), w - pad * 3f - ew));
            miniText.setPos(sx + pad, sy + pad);
            float miniH = miniText.height();
            float rowH = Math.max(miniH, bh);
            float h = rowH + pad * 2f;
            miniText.setPos(sx + pad, sy + pad + (rowH - miniH) / 2f);
            btnExpand.setRect(sx + w - pad - ew, sy + pad + (rowH - bh) / 2f, ew, bh);
            bg.x = sx;
            bg.y = sy;
            bg.size(w, h);
            return;
        }

        title.maxWidth((int) (w - pad * 2f));
        title.setPos(sx + pad, sy + pad);
        body.maxWidth((int) (w - pad * 2f));
        body.setPos(sx + pad, title.bottom() + MpUi.px(1.5f));

        float y = body.bottom() + pad;
        if (btnCancel.visible) {
            float bw = (w - pad * 2f - gap) / 2f;
            btnClose.setRect(sx + pad, y, bw, bh);
            btnCancel.setRect(sx + pad + bw + gap, y, bw, bh);
        } else {
            btnClose.setRect(sx + pad, y, w - pad * 2f, bh);
        }
        y += bh;
        float h = y - sy + pad;
        bg.x = sx;
        bg.y = sy;
        bg.size(w, h);
    }
}
