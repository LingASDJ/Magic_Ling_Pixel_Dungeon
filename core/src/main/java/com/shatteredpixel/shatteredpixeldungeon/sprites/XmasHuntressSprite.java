package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.SnowCrystal;
import com.shatteredpixel.shatteredpixeldungeon.effects.SnowStormTrail;
import com.shatteredpixel.shatteredpixeldungeon.effects.XmasTransform;
import com.watabou.noosa.Game;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;

/**
 * 女猎手 6 号皮肤「雪夜猎礼」双形态精灵。
 *
 * <p>纹理 {@code sprites/xmas.png}，帧尺寸 26x21，每行 49 帧：</p>
 * <ul>
 *   <li>帧 0-48：无弓形态（默认）；</li>
 *   <li>帧 49-97：持弓形态（备用形态）。</li>
 * </ul>
 *
 * <p>动作：待机 6fps、行走 20fps、死亡 10fps、攻击 24fps、使用 10fps、
 * 浮空 5fps 循环、卷轴 10fps。</p>
 *
 * <p>形态模式见 {@link HeroSkins#formFor(Hero, int, boolean)}：
 * 模式 1（弓检测）、模式 2（近战/远程 + 常驻）、模式 3（逐动作自定义）。
 * 每个动作独立选取形态，形态变化只重建动画、不打断当前动作。</p>
 */
public class XmasHuntressSprite extends HeroSprite implements HeroSkins.FormAwareSprite {

    private static final int FRAME_W = 26;
    private static final int FRAME_H = 21;
    /** 持弓形态相对无弓形态的帧偏移 */
    private static final int BOW_OFFSET = 49;

    // ---- 无弓形态（帧 0-48）的帧序列，持弓形态统一 +BOW_OFFSET ----
    private static final int[] IDLE = {
            0, 1, 2, 3, 4, 5, 0, 1, 2, 3, 4, 5, 0, 1, 2, 3, 4, 5, 0, 1, 2, 3, 4, 5,
            6, 7, 8, 9, 10, 11, 8, 9, 10, 11, 12
    };
    private static final int[] RUN = {13, 14, 15, 16, 17, 18, 19, 20};
    private static final int[] DIE = {21, 22, 23, 24, 25, 26, 27};
    private static final int[] ATTACK = {28, 29, 30, 31, 32, 33, 34, 0};
    private static final int[] OPERATE = {35, 36, 37, 38};
    private static final int[] FLY = {39, 40, 41, 42, 43, 44};
    private static final int[] READ = {45, 46, 47, 48, 48};

    /** 持弓形态卷轴帧：用户给的绝对是帧号 94-97，不再加偏移。 */
    private static final int[] BOW_READ = {94, 95, 96, 97};

    /**
     * 每个动作当前已应用的形态。
     *
     * <p>刻意不写字段初始化：{@link HeroSprite} 的构造函数会在子类字段初始化之前
     * 调用 {@link #updateArmor()}，任何初始化值都会覆盖掉那次换帧记录。</p>
     */
    private int[] appliedForms;

    /** 模式 1（弓检测）下已经应用的形态。 */
    private int appliedForm;

    /** 转场特效播放中：英雄本体隐藏、行动暂停。 */
    private boolean transforming;
    private float crystalTimer;
    private boolean wasLevitating;
    private final java.util.ArrayList<SnowCrystal> crystals = new java.util.ArrayList<>();

    @Override
    public void updateArmor() {
        applyActionForms(false);
    }

    @Override
    public void refreshForm() {
        applyActionForms(true);
    }

    @Override
    public void update() {
        super.update();

        Hero hero = owner();
        if (hero == null) return;

        // 漂浮时脚下暴风雪拖尾（着色器雪雾）
        if (hero.buff( Levitation.class ) != null) {
            crystalTimer += Game.elapsed;
            while (crystalTimer >= 0.07f) {
                crystalTimer -= 0.07f;
                if (parent != null) {
                    float cx = x + width / 2f + (float)(Math.random() * 8.0 - 4.0);
                    float cy = y + height;
                    parent.add( new SnowStormTrail( cx, cy, 18f, 8f,
                            0.55f + (float)Math.random() * 0.25f ) );
                }
            }
        }

        if (HeroSkins.formMode() == HeroSkins.FORM_MODE_BOW) {
            // 模式 1（默认）：形态变化播放圣诞转场
            if (transforming) return;

            int form = HeroSkins.formIndex(hero);
            if (form != appliedForm) {
                transforming = true;
                hero.transforming = true;
                hero.busy();

                // 无弓 → 进入圣诞欢乐气氛换装；有弓 → 从圣诞气氛中出来
                boolean enter = form == 0;

                boolean started = parent != null
                        && XmasTransform.play(parent, hero, enter, false, () -> {
                            if (hero.transforming) {
                                hero.transforming = false;
                                hero.next();
                            }
                        }, () -> {
                            appliedForm = form;
                            applyActionForms(true);
                        }, () -> {
                            transforming = false;
                            if (hero.transforming) {
                                hero.transforming = false;
                                hero.next();
                            }
                        });

                if (!started) {
                    transforming = false;
                    hero.transforming = false;
                    appliedForm = form;
                    applyActionForms(true);
                }
            }
            return;
        }

        // 模式 2/3：逐动作形态，直接换帧
        if (!formsMatch(hero)) {
            applyActionForms(true);
        }
    }

    private boolean formsMatch(Hero hero) {
        if (appliedForms == null) return false;
        for (int a = 0; a < HeroSkins.ACTION_COUNT; a++) {
            if (appliedForms[a] != HeroSkins.formFor(hero, a, hero.lastAttackRanged)) return false;
        }
        return true;
    }

    /**
     * 按各动作的形态重建动画。
     *
     * @param keepAnimation true 表示尽量保持当前正在播放的动作
     */
    private void applyActionForms(boolean keepAnimation) {
        Hero hero = owner();

        // HeroSprite 的构造函数会在子类字段初始化之前调用 updateArmor，
        // 所以这里必须惰性初始化，不能依赖字段声明处的初始化值。
        if (appliedForms == null) {
            appliedForms = new int[HeroSkins.ACTION_COUNT];
            for (int a = 0; a < HeroSkins.ACTION_COUNT; a++) appliedForms[a] = -1;
        }

        int[] forms = new int[HeroSkins.ACTION_COUNT];
        for (int a = 0; a < HeroSkins.ACTION_COUNT; a++) {
            forms[a] = hero == null ? 0 : HeroSkins.formFor(hero, a, hero.lastAttackRanged);
        }

        if (keepAnimation && idle != null) {
            boolean same = true;
            for (int a = 0; a < HeroSkins.ACTION_COUNT; a++) {
                if (appliedForms[a] != forms[a]) {
                    same = false;
                    break;
                }
            }
            if (same) return;
        }

        boolean hadAnimation = curAnim != null;
        boolean wasRun = curAnim == run;
        boolean wasDie = curAnim == die;
        boolean wasAttack = curAnim == attack;
        boolean wasOperate = curAnim == operate;
        boolean wasFly = curAnim == fly;
        boolean wasRead = curAnim == read;
        boolean wasZap = curAnim == zap;

        System.arraycopy(forms, 0, appliedForms, 0, forms.length);
        appliedForm = forms[HeroSkins.ACTION_IDLE];

        texture(Assets.Sprites.XMAS);
        TextureFilm film = new TextureFilm(Assets.Sprites.XMAS, FRAME_W, FRAME_H);

        idle = new MovieClip.Animation(6, true);
        idle.frames(film, box(framesFor(HeroSkins.ACTION_IDLE, forms[HeroSkins.ACTION_IDLE])));

        run = new MovieClip.Animation(20, true);
        run.frames(film, box(framesFor(HeroSkins.ACTION_RUN, forms[HeroSkins.ACTION_RUN])));

        die = new MovieClip.Animation(10, false);
        die.frames(film, box(offset(DIE, forms[HeroSkins.ACTION_IDLE] == 1 ? BOW_OFFSET : 0)));

        attack = new MovieClip.Animation(24, false);
        attack.frames(film, box(framesFor(HeroSkins.ACTION_ATTACK, forms[HeroSkins.ACTION_ATTACK])));

        zap = attack.clone();

        operate = new MovieClip.Animation(10, false);
        operate.frames(film, box(framesFor(HeroSkins.ACTION_OPERATE, forms[HeroSkins.ACTION_OPERATE])));

        // 浮空是循环动画
        fly = new MovieClip.Animation(5, true);
        fly.frames(film, box(framesFor(HeroSkins.ACTION_FLY, forms[HeroSkins.ACTION_FLY])));

        read = new MovieClip.Animation(10, false);
        read.frames(film, box(framesFor(HeroSkins.ACTION_READ, forms[HeroSkins.ACTION_READ])));

        Hero h = owner();
        if (!keepAnimation || !hadAnimation) {
            if (h == null || h.isAlive()) idle();
            else die();
            return;
        }

        if (wasDie) {
            play(die);
        } else if (wasAttack) {
            play(attack);
        } else if (wasZap) {
            // 投掷/远程射击保持 zap 动作，不能替换成 attack（近战）
            play(zap);
        } else if (wasOperate) {
            play(operate);
        } else if (wasRead) {
            play(read);
        } else if (wasFly) {
            play(fly);
        } else if (wasRun) {
            play(run);
        } else {
            idle();
        }
    }

    /**
     * 供皮肤预览使用：返回指定动作、指定形态下的帧序列。
     *
     * @param action {@link HeroSkins#ACTION_IDLE} 等
     * @param form   0 = 无弓，1 = 持弓
     */
    public static int[] framesFor(int action, int form) {
        int off = form == 1 ? BOW_OFFSET : 0;
        switch (action) {
            case HeroSkins.ACTION_IDLE:
                return offset(IDLE, off);
            case HeroSkins.ACTION_RUN:
                return offset(RUN, off);
            case HeroSkins.ACTION_ATTACK:
                return offset(ATTACK, off);
            case HeroSkins.ACTION_OPERATE:
                return offset(OPERATE, off);
            case HeroSkins.ACTION_FLY:
                return offset(FLY, off);
            case HeroSkins.ACTION_READ:
                return form == 1 ? BOW_READ.clone() : READ.clone();
            default:
                return offset(IDLE, off);
        }
    }

    /** 供皮肤预览使用：返回指定动作的播放帧率。 */
    public static int fpsFor(int action) {
        switch (action) {
            case HeroSkins.ACTION_IDLE:   return 6;
            case HeroSkins.ACTION_RUN:    return 20;
            case HeroSkins.ACTION_ATTACK: return 24;
            case HeroSkins.ACTION_OPERATE:return 10;
            case HeroSkins.ACTION_FLY:    return 5;
            case HeroSkins.ACTION_READ:   return 10;
            default:                      return 6;
        }
    }

    private static int[] offset(int[] arr, int off) {
        int[] result = new int[arr.length];
        for (int i = 0; i < arr.length; i++) result[i] = arr[i] + off;
        return result;
    }

    private static Object[] box(int[] arr) {
        Object[] result = new Object[arr.length];
        for (int i = 0; i < arr.length; i++) result[i] = arr[i];
        return result;
    }
}
