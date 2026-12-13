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
 * 左侧的竖直魔力面板。
 *
 * <p>由两张图组成：</p>
 * <ul>
 *   <li>{@code interfaces/mana_pane.png}：左边固定的外框，不随魔力变化；</li>
 *   <li>{@code interfaces/mana_bar.png}：右边那根魔力条，按「当前/上限」从上往下缩放，底部固定。</li>
 * </ul>
 *
 * <p>数值与 {@link MagicPower} 绑定，逐位竖排叠在两根条之间，
 * 每个字符都有深色投影，立体又清晰。</p>
 */
public class ManaPane extends Component {

    /** 面板尺寸 */
    public static final int PANE_W = 32;
    public static final int PANE_H = 48;

    /** 最多显示的字符数，够放 999/999 */
    private static final int MAX_CHARS = 8;
    /** 竖排时每个字符占的高度 */
    private static final int LINE_STEP = 8;

    /** 外框在面板里的位置 */
    private static final int FRAME_X = 0;
    private static final int FRAME_Y = 0;

    /** 魔力条在面板里的位置：和底图里右条的实际位置对齐 */
    private static final float BAR_X = 1f;
    private static final float BAR_Y = 2f;

    /** 数字所在的横向位置（外框和魔力条之间的空隙） */
    private static final float TEXT_X = 8f;

    /** 正常数字颜色 */
    private static final int NORMAL_TEXT = 0xECFAFF;
    /** 低魔力闪烁时的深蓝色 */
    private static final int LOW_MANA_TEXT = 0x14D4E3;

    /** 固定不动的外框 */
    private Image frame;
    /** 随魔力缩放的条 */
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
        frame = new Image(Assets.Interfaces.MANA_PANE,0,0,6,48);
        add(frame);

        //只切出右条本身的像素范围（x16-19, y2-42），不要把上下空白也算进去，
        //否则缩放锚点会落在空白底边上，低魔力时条会整体偏移
        bar = new Image(Assets.Interfaces.MANA_PANE,16,2,4,41);
        //缩放锚点放在条的真实底边：顶部往下缩、底部固定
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
            frame.x = x + FRAME_X;
            frame.y = y + FRAME_Y;
        }
        if (bar != null) {
            //位置固定，缩放由 origin（底边）负责，避免低魔力时错位
            bar.x = x + BAR_X;
            bar.y = y + BAR_Y;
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

        //只缩放右边的条：满值时 1，没魔力时 0。origin 在底边，所以底部固定、只缩顶部
        float ratio = max <= 0 ? 0f : Math.max(0f, Math.min(1f, (float)current / max));
        bar.scale.set(1f, ratio);
        bar.x = x + BAR_X;
        bar.y = y + BAR_Y;
        bar.visible = ratio > 0f;

        String text = current + "/" + max;
        if (!text.equals(shown)) {
            shown = text;
            layoutDigits(text);
        }

        //魔力低于 16% 时数字深蓝闪烁，提醒快没魔力了
        if (ratio < 0.16f) {
            blinkTime += Game.elapsed;
            //角速度 4 → 约 1.6 秒一个来回，比之前慢一半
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

    /** 把「当前/上限」逐位竖排到面板上，每个字符带一层深色投影 */
    private void layoutDigits(String text) {
        int n = Math.min(text.length(), MAX_CHARS);
        //字符多的时候压缩行距，避免超出面板高度
        float step = Math.min(LINE_STEP, (PANE_H - 4f) / Math.max(1, n));
        float total = n * step - 2;
        float y0 = (PANE_H - total) / 2f;

        for (int i = 0; i < MAX_CHARS; i++) {
            if (i < n) {
                String ch = String.valueOf(text.charAt(i));

                digits[i].visible = true;
                digits[i].text(ch);
                digits[i].measure();
                digits[i].x = x + TEXT_X;
                digits[i].y = y + y0 + i * step;
                PixelScene.align(digits[i]);

                shadows[i].visible = true;
                shadows[i].text(ch);
                shadows[i].measure();
                shadows[i].x = digits[i].x + 1;
                shadows[i].y = digits[i].y + 1;
                PixelScene.align(shadows[i]);
            } else {
                digits[i].visible = false;
                shadows[i].visible = false;
            }
        }
    }
}
