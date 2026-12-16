package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword.MagicPower;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.ColorMath;

/**
 * 魔力面板（水平朝向）。
 *
 * <p>整体是把原来的竖直面板顺时针旋转 90° 得到：</p>
 * <ul>
 *   <li>{@code interfaces/mana_pane.png} 左侧外框旋转后成为顶部的横向边框；</li>
 *   <li>{@code interfaces/mana_pane.png} 右侧的魔力条旋转后成为下方的横向魔力条，
 *       按「当前/上限」从左向右缩放；</li>
 *   <li>数值逐位横排在边框和魔力条之间，每个字符都有深色投影。</li>
 * </ul>
 *
 * <p>由 GameScene 放在状态栏的饥饿条（hg）下方。</p>
 */
public class ManaPane extends Component {

    /** 面板尺寸（原竖直 32×48 顺时针旋转 90° 后为 48×32，这里去掉右侧留白） */
    public static final int PANE_W = 48;
    public static final int PANE_H = 20;

    /** 魔力条在面板里的位置：旋转后横条从 x+5 到 x+46、y+16 到 y+20 */
    public static final float BAR_X = 4f;
    public static final float BAR_Y = 1f;

    /** 数字带：位于边框(6px)和魔力条(16px)之间 */
    private static final float TEXT_BAND_TOP = 2f;
    private static final float TEXT_BAND_H = 2f;

    /** 最多显示的字符数 */
    private static final int MAX_CHARS = 10;
    /** 相邻字符的间距 */
    private static final float TEXT_SPACING = 1f;

    /** 正常数字颜色 */
    private static final int NORMAL_TEXT = 0xECFAFF;
    /** 低魔力闪烁时的深蓝色 */
    private static final int LOW_MANA_TEXT = 0x14D4E3;

    /** 固定不动的外框（竖直 6×48，旋转后为顶部 48×6 的横条） */
    private Image frame;
    /** 随魔力缩放的魔力条（竖直 4×41，旋转后为 41×4 的横条） */
    private Image bar;

    private BitmapText[] digits;
    private BitmapText[] shadows;

    private String shown = "";

    /** 低魔力闪烁的计时器 */
    private float blinkTime = 0f;

    @Override
    protected void createChildren() {
        //注意：createChildren() 在 Component 构造器里就被调用，
        //此时子类字段还没初始化，所以数组必须在这里创建

        // 竖向外框 6×48：顺时针转 90° 后变成顶部 48×6 的横条
        frame = new Image(Assets.Interfaces.MANA_PANE, 0, 0, 6, 48);
        frame.angle = 90f;
        add(frame);

        // 魔力条：只切出右条本身的像素范围（x16-19, y2-42），不要把上下空白也算进去
        bar = new Image(Assets.Interfaces.MANA_PANE, 16, 2, 4, 41);
        bar.angle = 90f;
        // 旋转 90° 后，原来条的底边在左侧：缩放锚点取条的底边，从左往右增长
        bar.origin.set(0f, bar.height);
        add(bar);

        digits = new BitmapText[MAX_CHARS];
        shadows = new BitmapText[MAX_CHARS];
        for (int i = 0; i < MAX_CHARS; i++) {
            shadows[i] = new BitmapText(PixelScene.pixelFont);
            shadows[i].hardlight(0x0E1E33);
            shadows[i].alpha(0.9f);
            shadows[i].visible = false;
            add(shadows[i]);

            digits[i] = new BitmapText(PixelScene.pixelFont);
            digits[i].hardlight(0xECFAFF);
            digits[i].alpha(0.98f);
            digits[i].visible = false;
            add(digits[i]);
        }

        setSize(PANE_W, PANE_H);
    }

    @Override
    protected void layout() {
        if (frame != null) {
            // 原竖直外框(6×48)顺时针转 90° 后，占 x..x+48, y..y+6
            frame.angle = 90f;
            frame.x = x + PANE_W;
            frame.y = y;
        }
        if (bar != null) {
            // 旋转后魔力条从 x+BAR_X 到 x+BAR_X+41、y+BAR_Y 到 y+BAR_Y+4
            bar.angle = 90f;
            bar.x = x + BAR_X;
            bar.y = y + BAR_Y - bar.height;
        }
        if (shown != null && !shown.isEmpty()) {
            layoutDigits(shown);
        }
    }

    @Override
    public void update() {
        super.update();

        MagicPower magic = Dungeon.hero == null ? null : Dungeon.hero.buff(MagicPower.class);
        if (magic == null) {
            visible = false;
            return;
        }
        visible = true;

        int current = (int)magic.getMagic();
        int max = magic.maxMagic();

        //只缩放魔力条：满值时 1，没魔力时 0。旋转后锚点在左侧，从左往右增长
        float ratio = max <= 0 ? 0f : Math.max(0f, Math.min(1f, (float)current / max));
        bar.scale.set(1f, ratio);
        bar.x = x + 5f;
        bar.y = y + BAR_Y - bar.height;
        bar.visible = ratio > 0f;

        String text = current + "/" + max;
        if (!text.equals(shown)) {
            shown = text;
            layoutDigits(text);
        }

        //魔力低于 16% 时数字深蓝闪烁，提醒快没魔力了
        if (ratio < 0.16f) {
            blinkTime += Game.elapsed;
            //角速度 4 → 约 1.6 秒一个来回
            float pulse = (float)(0.5 + 0.5 * Math.sin(blinkTime * 4f));
            int color = ColorMath.interpolate(NORMAL_TEXT, LOW_MANA_TEXT, pulse);
            for (int i = 0; i < MAX_CHARS; i++) {
                digits[i].hardlight(color);
            }
        } else if (blinkTime != 0f) {
            blinkTime = 0f;
            for (int i = 0; i < MAX_CHARS; i++) {
                digits[i].hardlight(NORMAL_TEXT);
            }
        }
    }

    /** 把「当前/上限」逐位横排在边框和魔力条之间，每个字符带一层深色投影 */
    private void layoutDigits(String text) {
        int n = Math.min(text.length(), MAX_CHARS);

        float base = PixelScene.align(0.5f);

        float total = 0f;
        float maxH = 0f;
        for (int i = 0; i < n; i++) {
            String ch = String.valueOf(text.charAt(i));
            digits[i].text(ch);
            digits[i].measure();
            shadows[i].text(ch);
            shadows[i].measure();
            digits[i].scale.set(base);
            shadows[i].scale.set(base);
            shadows[i].alpha(0.7f);
            total += digits[i].width;
            if (i < n - 1) total += TEXT_SPACING;
            maxH = Math.max(maxH, digits[i].height);
        }

        //太宽时整体缩小，尽量放进面板
        float fit = base;
        float avail = PANE_W - 4f;
        if (total * base > avail) {
            fit = avail / total;
        }

        float startX = x + 5f;
        float ty = y + TEXT_BAND_TOP + (TEXT_BAND_H - maxH * fit) / 2f;
        float cur = startX;

        for (int i = 0; i < MAX_CHARS; i++) {
            if (i < n) {
                digits[i].visible = true;
                digits[i].scale.set(fit);
                digits[i].x = cur;
                digits[i].y = ty;
                digits[i].alpha(0.7f);
                PixelScene.align(digits[i]);

                shadows[i].visible = true;
                shadows[i].scale.set(fit);
                shadows[i].x = digits[i].x + 1f;
                shadows[i].y = digits[i].y + 1f;
                shadows[i].alpha(0.7f);
                PixelScene.align(shadows[i]);

                cur += (digits[i].width + TEXT_SPACING) * fit;
            } else {
                digits[i].visible = false;
                shadows[i].visible = false;
            }
        }
    }
}
