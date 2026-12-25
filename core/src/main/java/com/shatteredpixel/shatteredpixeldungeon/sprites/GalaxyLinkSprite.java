package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.TarotTransform;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;

/**
 * 群星契约（女猎手 4 号皮肤）双形态精灵。
 *
 * <p>一张 26x17 的精灵表承载两套完整动作，形态由皮肤注册处的
 * {@link HeroSkins.SkinDef#form} 决定。形态变化时只重建动画，不重建精灵本身，
 * 也不会打断正在播放的动作。</p>
 *
 * <ul>
 *   <li>形态 0（帧 0-29）：快捷栏里有 SpiritBow，攻击带发光弓。</li>
 *   <li>形态 1（帧 30-58）：快捷栏里没有 SpiritBow，空手动作，攻击只有 4 帧。</li>
 * </ul>
 *
 * <p>支持三种形态模式（见 {@link HeroSkins#formFor(Hero, int, boolean)}）：
 * 模式 1 沿用弓检测 + 塔罗牌变身；模式 2/3 按动作/攻击类型换帧，不播放塔罗牌。</p>
 */
public class GalaxyLinkSprite extends HeroSprite implements HeroSkins.FormAwareSprite {

    private static final int FRAME_W = 26;
    private static final int FRAME_H = 17;

    /** 单套形态的动作帧表（均以 26x17 为帧单位）。 */
    private static final class FormFrames {
        final int[] idle;
        final int[] run;
        final int[] die;
        final int[] attack;
        final int[] operate;
        final int fly;
        final int[] read;

        FormFrames(int[] idle, int[] run, int[] die, int[] attack,
                   int[] operate, int fly, int[] read) {
            this.idle = idle;
            this.run = run;
            this.die = die;
            this.attack = attack;
            this.operate = operate;
            this.fly = fly;
            this.read = read;
        }
    }

    /** 形态 0（帧 0-29）：快捷栏有 SpiritBow。 */
    private static final FormFrames FORM_BOW = new FormFrames(
            new int[]{0, 1, 2, 3, 4, 0, 1, 2, 3, 4, 0, 1, 2, 3, 4, 0, 1, 2, 3, 4, 5, 5, 6, 7, 7, 7},
            new int[]{8, 9, 10, 11, 12, 13},
            new int[]{14, 15, 16, 17, 18, 19},
            new int[]{20, 21, 22, 23, 24, 0},
            new int[]{25, 26},
            27,
            new int[]{28, 29});

    /** 形态 1（帧 30-58）：快捷栏没有 SpiritBow，攻击只有 4 帧。 */
    private static final FormFrames FORM_NO_BOW = new FormFrames(
            new int[]{30, 31, 32, 33, 34, 30, 31, 32, 33, 34, 30, 31, 32, 33, 34, 30, 31, 32, 33, 34, 35, 35, 36, 37, 37, 37},
            new int[]{38, 39, 40, 41, 42, 43},
            new int[]{44, 45, 46, 47, 48, 49},
            new int[]{50, 51, 52, 53, 30},
            new int[]{54, 55},
            56,
            new int[]{57, 58});

    /**
     * 已经应用到动画上的形态，默认 0。
     *
     * <p>刻意不写字段初始化：{@link HeroSprite} 的构造函数会在子类字段初始化之前
     * 调用 {@link #updateArmor()}，任何初始化值都会覆盖掉那次换帧记录。</p>
     */
    private int appliedForm;

    /** 模式 2/3 下每个动作已应用的形态。 */
    private int[] appliedForms;

    /** 变身特效播放中：期间英雄本体隐藏，由塔罗牌代替 */
    private boolean transforming;

    @Override
    public void updateArmor() {
        Hero hero = owner();
        if (hero != null && HeroSkins.formMode() != HeroSkins.FORM_MODE_BOW) {
            applyActionForms(false);
        } else {
            applyForm(HeroSkins.formIndex(hero), false);
        }
    }

    @Override
    public void refreshForm() {
        Hero hero = owner();
        if (hero != null && HeroSkins.formMode() != HeroSkins.FORM_MODE_BOW) {
            applyActionForms(true);
        } else {
            applyForm(HeroSkins.formIndex(hero), true);
        }
    }

    @Override
    public void update() {
        super.update();

        Hero hero = owner();
        if (hero == null) return;

        // 模式 2/3：逐动作形态，只换帧，不播塔罗牌
        if (HeroSkins.formMode() != HeroSkins.FORM_MODE_BOW) {
            if (!formsMatch(hero)) {
                applyActionForms(true);
            }
            return;
        }

        // 模式 1：快捷栏在拾取、丢弃、武技（duelistAbility）和各类 Action 之后都可能变化，
        // 这里逐帧比对形态是最省心的同步点，也自动覆盖了动作之外的改动。
        int form = HeroSkins.formIndex(hero);
        if (form != appliedForm && !transforming) {
            int from = appliedForm;
            transforming = true;

            // 变身期间英雄本体消失，由塔罗牌在本体位置代替；
            // 同时暂停英雄行动与世界推进（Hero.act 里会直接返回）
            visible = false;
            hero.transforming = true;
            hero.busy();

            boolean started = parent != null
                    && TarotTransform.play( parent, center(), from, form, () -> {
                        // 翻面完成后换到新形态，并把本体显示回来、恢复行动
                        transforming = false;
                        hero.transforming = false;
                        visible = true;

                        if (parent != null) {
                            appliedForm = -1;
                            applyForm( form, true );
                        }

                        // 唤醒在 Hero.act 里等待的 actor 线程
                        hero.next();
                    } );

            if (!started) {
                transforming = false;
                hero.transforming = false;
                visible = true;
                applyForm( form, true );
            }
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
     * 按各动作的形态重建动画（模式 2/3 使用）。
     *
     * @param keepAnimation true 表示尽量保持当前正在播放的动作。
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
        // 模式 1 切回时需要重新应用弓检测形态
        appliedForm = -1;

        texture(Assets.Sprites.GALAXYLINK);
        TextureFilm film = new TextureFilm(Assets.Sprites.GALAXYLINK, FRAME_W, FRAME_H);

        idle = new MovieClip.Animation(4, true);
        idle.frames(film, box(framesFor(HeroSkins.ACTION_IDLE, forms[HeroSkins.ACTION_IDLE])));

        run = new MovieClip.Animation(20, true);
        run.frames(film, box(framesFor(HeroSkins.ACTION_RUN, forms[HeroSkins.ACTION_RUN])));

        die = new MovieClip.Animation(8, false);
        die.frames(film, box(framesFor(HeroSkins.ACTION_IDLE, forms[HeroSkins.ACTION_IDLE])));

        attack = new MovieClip.Animation(15, false);
        attack.frames(film, box(framesFor(HeroSkins.ACTION_ATTACK, forms[HeroSkins.ACTION_ATTACK])));

        zap = attack.clone();

        operate = new MovieClip.Animation(8, false);
        operate.frames(film, box(framesFor(HeroSkins.ACTION_OPERATE, forms[HeroSkins.ACTION_OPERATE])));

        fly = new MovieClip.Animation(1, true);
        fly.frames(film, box(framesFor(HeroSkins.ACTION_FLY, forms[HeroSkins.ACTION_FLY])));

        read = new MovieClip.Animation(20, false);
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
            // 待机或其它未识别的动作都回到待机，保证一定有一个有效动画
            idle();
        }
    }

    /** 供皮肤预览/多种形态模式使用：返回指定动作、指定形态下的帧序列（form 1 = 持弓）。 */
    public static int[] framesFor(int action, int form) {
        FormFrames f = form == 1 ? FORM_BOW : FORM_NO_BOW;
        switch (action) {
            case HeroSkins.ACTION_IDLE:
                return f.idle.clone();
            case HeroSkins.ACTION_RUN:
                return f.run.clone();
            case HeroSkins.ACTION_ATTACK:
                return f.attack.clone();
            case HeroSkins.ACTION_OPERATE:
                return f.operate.clone();
            case HeroSkins.ACTION_FLY:
                return new int[]{f.fly};
            case HeroSkins.ACTION_READ:
                return f.read.clone();
            default:
                return f.idle.clone();
        }
    }

    /** 供皮肤预览使用：返回指定动作的播放帧率。 */
    public static int fpsFor(int action) {
        switch (action) {
            case HeroSkins.ACTION_IDLE:    return 4;
            case HeroSkins.ACTION_RUN:     return 20;
            case HeroSkins.ACTION_ATTACK:  return 15;
            case HeroSkins.ACTION_OPERATE: return 8;
            case HeroSkins.ACTION_FLY:     return 1;
            case HeroSkins.ACTION_READ:    return 20;
            default:                       return 4;
        }
    }

    /**
     * 按单一形态重建动画（模式 1 弓检测使用）。
     *
     * @param form          目标形态，非 1 一律按默认形态处理。
     * @param keepAnimation true 表示尽量保持当前正在播放的动作。
     */
    private void applyForm(int form, boolean keepAnimation) {
        if (form != 1) form = 0;
        if (keepAnimation && form == appliedForm && idle != null) return;

        // 换形态前先记住正在播放的动作，避免打断奔跑、攻击、死亡等动画
        boolean hadAnimation = curAnim != null;
        boolean wasRun = curAnim == run;
        boolean wasDie = curAnim == die;
        boolean wasAttack = curAnim == attack;
        boolean wasOperate = curAnim == operate;
        boolean wasFly = curAnim == fly;
        boolean wasRead = curAnim == read;
        boolean wasZap = curAnim == zap;

        appliedForm = form;
        FormFrames frames = form == 1 ? FORM_NO_BOW : FORM_BOW;

        texture(Assets.Sprites.GALAXYLINK);
        TextureFilm film = new TextureFilm(Assets.Sprites.GALAXYLINK, FRAME_W, FRAME_H);

        idle = new MovieClip.Animation(4, true);
        idle.frames(film, box(frames.idle));

        run = new MovieClip.Animation(20, true);
        run.frames(film, box(frames.run));

        die = new MovieClip.Animation(8, false);
        die.frames(film, box(frames.die));

        attack = new MovieClip.Animation(15, false);
        attack.frames(film, box(frames.attack));

        zap = attack.clone();

        operate = new MovieClip.Animation(8, false);
        operate.frames(film, box(frames.operate));

        fly = new MovieClip.Animation(1, true);
        fly.frames(film, frames.fly);

        read = new MovieClip.Animation(20, false);
        read.frames(film, box(frames.read));

        Hero hero = owner();
        if (!keepAnimation || !hadAnimation) {
            if (hero == null || hero.isAlive()) idle();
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
            // 待机或其它未识别的动作都回到待机，保证一定有一个有效动画
            idle();
        }
    }

    /** 将 int[] 装箱为 Object[]，供 Animation.frames(TextureFilm, Object...) 使用。 */
    private static Object[] box(int[] arr) {
        Object[] result = new Object[arr.length];
        for (int i = 0; i < arr.length; i++) result[i] = arr[i];
        return result;
    }
}
