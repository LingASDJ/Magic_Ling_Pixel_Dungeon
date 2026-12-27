package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.tumulus.BZMDR;
import com.watabou.noosa.TextureFilm;

/**
 * 隐藏 Boss「Bzmdr」的精灵动画。
 *
 * <p>素材：{@code sprites/tumulus/boss/bzmdr_boss.png}，尺寸 774x174，
 * 帧尺寸 43x29，共 18 列 x 6 行 = 108 帧（索引 0..107）。</p>
 *
 * <p>动画表（帧索引 @ 速度 fps）：
 * <ul>
 *   <li>开战前待机：0..3 @5（循环）</li>
 *   <li>拔刀：4..14 @10（一次性，末帧 14 与待机首帧 14 衔接）</li>
 *   <li>待机：14..21 @100（循环）</li>
 *   <li>行走：22..27 @16（循环）</li>
 *   <li>攻击：28..31 @14（一次性）</li>
 *   <li>闪现：32..34 @14（一次性）</li>
 *   <li>十方斩：35..41 @14（一次性）</li>
 *   <li>剑气：42..47 @20（一次性）</li>
 *   <li>二阶段转换：48..61 @14（一次性，播完自动进入二阶段）</li>
 *   <li>二阶段待机：62..69 @10（循环）</li>
 *   <li>二阶段行走：70..75 @16（循环）</li>
 *   <li>二阶段攻击：76..79 @14（一次性）</li>
 *   <li>二阶段闪现：80..82 @14（一次性）</li>
 *   <li>气爆斩：83..88 @14（一次性）</li>
 *   <li>投掷：89..92 @14（一次性）</li>
 *   <li>上行妖星：93..98 @14（一次性）</li>
 *   <li>最终审判：55..61 @20（一次性）</li>
 *   <li>蓄力（末日）：99（单帧，一次性定格）</li>
 *   <li>临终礼物：100..105 @14（一次性）</li>
 *   <li>死亡：素材没有独立死亡帧，暂用 100..105 @14（一次性，见构造器注释）</li>
 * </ul>
 * </p>
 *
 * <p>注意：待机速度 100 明显快于素材表里其它动画（每帧约 0.01 秒），
 * 此处严格按素材表保留，请勿擅自改成常规的 5~10。</p>
 *
 * <p>二阶段由 {@link #setPhaseTwo(boolean)} 切换 {@code idle}/{@code run}/{@code attack}
 * 指向的动画，一阶段动画字段始终保留；{@link #playPhaseTwoTransition()} 播完会自动
 * 切到二阶段并播放二阶段待机。一次性动作播完后由 {@link #onComplete(Animation)}
 * 回到“当前阶段”的待机；死亡淡出仍由 {@code MobSprite.onComplete} 处理，二者互不干扰。</p>
 *
 * <p><b>攻击期间的注意事项：</b>普通攻击走 {@code sprite.attack(cell)}，攻击动画播完后
 * 才由 {@code ch.onAttackComplete()} 结算伤害并让 Actor 线程继续。因此攻击动画播放中
 * （{@code curAnim} 为 {@code phaseOneAttack} 或 {@code phaseTwoAttack}）不要用技能
 * （{@code play*}）抢占攻击动画，否则 {@code onAttackComplete()} 不会被调用、Actor 线程会卡住。
 * 技能实现请参考 {@code EgretSprite} 的 actionLock 思路，等攻击收尾后再播技能动画。
 * 若攻击播放期间调用了 {@link #setPhaseTwo(boolean)}，本类会在攻击动画结束时兜底收尾，
 * 避免攻击槽位切换导致 {@code onAttackComplete()} 丢失。</p>
 */
public class BZMDRBossSprite extends MobSprite {

    // ==================== 一阶段动画（保留字段，二阶段切换后可随时切回） ====================
    private Animation phaseOneIdle;
    private Animation phaseOneRun;
    private Animation phaseOneAttack;

    // ==================== 二阶段动画 ====================
    private Animation phaseTwoIdle;
    private Animation phaseTwoRun;
    private Animation phaseTwoAttack;

    // ==================== 开场与技能动画 ====================
    private Animation preIdle;             // 开战前待机（0..3 @5，循环）
    private Animation unsheathe;           // 拔刀（4..14 @10，一次性，约 1.1s；读档/普通生成用）
    private Animation unsheatheSlow;       // 开场落地拔刀（4..14 @5.5，一次性，2.0s）
    private Animation flashAnim;           // 闪现（32..34 @14，一次性）
    private Animation tenSlash;            // 十方斩（35..41 @14，一次性）
    private Animation swordQi;             // 剑气（42..47 @20，一次性）
    private Animation phaseTwoTransition;  // 二阶段转换（48..61 @14，一次性）
    private Animation phaseTwoFlash;       // 二阶段闪现（80..82 @14，一次性）
    private Animation qiBurstSlash;        // 气爆斩（83..88 @14，一次性）
    private Animation starAscend;          // 上行妖星（93..98 @14，一次性）
    private Animation finalJudgment;       // 最终审判（55..61 @20，一次性）
    private Animation doomsdayCharge;      // 蓄力（末日）（单帧 99，一次性定格）
    private Animation lastGift;            // 临终礼物（100..105 @14，一次性）

    // 说明：
    // 1. idle / run / attack / die 以及 toss / zap 是父类声明的动画槽位，这里直接赋值，
    //    以便父类状态机（idle()/run()/move()/attack()/die()/toss()/zap()）正常驱动。
    // 2. “投掷”直接使用父类 protected 的 toss 槽位（89..92 @14），因此 sprite.toss(cell)
    //    也会播放投掷动画；“剑气”同时映射到 zap 槽位，兼容 sprite.zap(cell) 的远程施法调用。
    // 3. die 与 lastGift 必须使用各自独立的 Animation 实例（即使帧区间相同），
    //    原因见构造器中的死亡动画注释。

    /** 当前是否处于二阶段（决定 idle/run/attack 使用哪套动画）。 */
    private boolean phaseTwo = false;

    public BZMDRBossSprite() {
        super();

        texture( Assets.Sprites.BZMDR_BOSS );

        TextureFilm frames = new TextureFilm( texture, 43, 29 );

        // ==================== 一阶段 ====================

        // 开战前待机：0..3 @5，循环。初始不自动播放，由关卡演出按需调用 playPreIdle()。
        preIdle = new Animation( 5, true );
        preIdle.frames( frames, 0,1,2,3 );

        // 拔刀：4..14 @10，一次性。末帧 14 与待机首帧 14 衔接，播完回当前阶段待机。
        unsheathe = new Animation( 10, false );
        unsheathe.frames( frames, 4,5,6,7,8,9,10,11,12,13,14 );

        // 开场落地拔刀：同一段帧放慢到 2 秒（12 帧 / 6fps = 2.0s；13 帧重复一次以补足帧数），
        // 不影响读档/普通生成路径的 1.1s 拔刀
        unsheatheSlow = new Animation( 6, false );
        unsheatheSlow.frames( frames, 4,5,6,7,8,9,10,11,12,13,13,14 );

        // 待机：14..21 @100，循环。
        // 注意：100fps 明显快于其它动画（每帧约 0.01 秒），此处按用户提供的素材表原样保留，勿擅自改值。
        phaseOneIdle = new Animation( 10, true );
        phaseOneIdle.frames( frames, 14,15,16,17,18,19,20,21 );
        idle = phaseOneIdle;

        // 行走：22..27 @16，循环。
        phaseOneRun = new Animation( 16, true );
        phaseOneRun.frames( frames, 22,23,24,25,26,27 );
        run = phaseOneRun;

        // 攻击：28..31 @14，一次性。播完由 CharSprite.onComplete 自动回待机并通知 ch.onAttackComplete()。
        phaseOneAttack = new Animation( 14, false );
        phaseOneAttack.frames( frames, 28,29,30,31 );
        attack = phaseOneAttack;

        // 闪现：32..34 @14，一次性。
        flashAnim = new Animation( 14, false );
        flashAnim.frames( frames, 32,33,34 );

        // 十方斩：35..41 @14，一次性。
        tenSlash = new Animation( 14, false );
        tenSlash.frames( frames, 35,36,37,38,39,40,41 );

        // 剑气：42..47 @20，一次性。
        swordQi = new Animation( 20, false );
        swordQi.frames( frames, 42,43,44,45,46,47 );
        // 父类 zap 槽位映射到剑气，兼容 sprite.zap(cell) 调用。
        zap = swordQi;

        // ==================== 二阶段 ====================

        // 二阶段转换：48..61 @14，一次性。播完后由 onComplete 自动切到二阶段并播放二阶段待机。
        phaseTwoTransition = new Animation( 14, false );
        phaseTwoTransition.frames( frames, 48,49,50,51,52,53,54,55,56,57,58,59,60,61 );

        // 二阶段待机：62..69 @10，循环。
        phaseTwoIdle = new Animation( 10, true );
        phaseTwoIdle.frames( frames, 62,63,64,65,66,67,68,69 );

        // 二阶段行走：70..75 @16，循环。
        phaseTwoRun = new Animation( 16, true );
        phaseTwoRun.frames( frames, 70,71,72,73,74,75 );

        // 二阶段攻击：76..79 @14，一次性。
        phaseTwoAttack = new Animation( 14, false );
        phaseTwoAttack.frames( frames, 76,77,78,79 );

        // 二阶段闪现：80..82 @14，一次性。
        phaseTwoFlash = new Animation( 14, false );
        phaseTwoFlash.frames( frames, 80,81,82 );

        // ==================== 其余技能 ====================

        // 气爆斩：83..88 @14，一次性。
        qiBurstSlash = new Animation( 14, false );
        qiBurstSlash.frames( frames, 83,84,85,86,87,88 );

        // 投掷：89..92 @14，一次性。直接使用父类 protected 的 toss 槽位，兼容 sprite.toss(cell)。
        toss = new Animation( 14, false );
        toss.frames( frames, 89,90,91,92 );

        // 上行妖星：93..98 @14，一次性。
        starAscend = new Animation( 14, false );
        starAscend.frames( frames, 93,94,95,96,97,98 );

        // 最终审判：55..61 @20，一次性。
        // 帧区间与“二阶段转换”的后半段重叠，但速度不同，按用户动画表分别建独立动画。
        finalJudgment = new Animation( 20, false );
        finalJudgment.frames( frames, 55,56,57,58,59,60,61 );

        // 蓄力（末日）：素材只有单帧 99，且未给速度，暂用 14fps；单帧、不循环。
        // 播完由 onComplete 刻意保持定格在 99 帧（不回待机），等待后续技能动画或 idle() 覆盖。
        doomsdayCharge = new Animation( 14, false );
        doomsdayCharge.frames( frames, 99 );

        // 临终礼物：100..105 @14，一次性。
        lastGift = new Animation( 14, false );
        lastGift.frames( frames, 100,101,102,103,104,105 );

        // 死亡：素材没有单独的死亡帧，暂用临终礼物的 100..105 @14 作为死亡淡出动画。
        // 必须与 lastGift 使用不同的 Animation 实例：MobSprite.onComplete 以 anim == die
        // 判断是否启动死亡淡出；若共用实例，播临终礼物也会被误判为死亡而淡出。
        // 以后有独立死亡帧时，替换此处帧区间即可。
        die = new Animation( 14, false );
        die.frames( frames, 100,101,102,103,104,105 );

        // 初始为一阶段待机；开战前待机动画 preIdle 不自动播放。
        play( idle );
    }

    @Override
    public void onComplete(Animation anim) {
        // 必须先交给父类：保留 CharSprite 对 attack/operate 的收尾（含 ch.onAttackComplete()），
        // 以及 MobSprite 对 die 的死亡淡出（AlphaTweener -> killAndErase）。
        super.onComplete(anim);

        // 死亡淡出中：不再回待机，避免破坏 MobSprite 的淡出流程。
        if (anim == die) {
            return;
        }

        // 蓄力末日只有单帧 99：播完后保持 99 帧定格，不能被“一次性动画回待机”的逻辑闪回待机；
        // 后续由技能动画（如 playLastGift()）或 idle() 覆盖。
        if (anim == doomsdayCharge) {
            return;
        }

        // 二阶段转换：播完自动进入二阶段，并立即播放二阶段待机（62..69 @10）。
        if (anim == phaseTwoTransition) {
            setPhaseTwo(true);
            play(phaseTwoIdle);
            return;
        }

        // 攻击收尾兜底：攻击动画播放期间若调用了 setPhaseTwo()，attack 槽位已指向另一阶段的
        // 攻击动画，CharSprite.onComplete 的 `anim == attack` 判断会落空，导致
        // ch.onAttackComplete() 不被调用（Mob.doAttack 尚未 spend，Actor 线程会卡住）。
        // 此时补一次收尾与待机；若 anim 仍是当前 attack 槽位，则 super.onComplete 已处理，
        // 用 anim != attack 避免重复调用 onAttackComplete()。
        if (anim != attack && (anim == phaseOneAttack || anim == phaseTwoAttack)) {
            idle();
            if (ch != null) {
                ch.onAttackComplete();
            }
            return;
        }

        // 其余一次性动画（拔刀、闪现、十方斩、剑气、二阶段闪现、气爆斩、投掷、
        // 上行妖星、最终审判、临终礼物等）播完后回“当前阶段”的待机。
        // 若播放期间已被其他动画抢占（curAnim != anim），则尊重新动画，不强行切回。
        // attack/operate 已由 CharSprite.onComplete 处理；待机/行走/开战前待机为循环动画，不在此处理。
        if (anim != null && !anim.looped && anim != attack && anim != operate && curAnim == anim) {
            idle();
        }
    }

    /**
     * 参考 DM720Sprite.link 的充能素材同步思路：
     * 读档/退出重进/重新 link 精灵时，如果 Boss 已经是二阶段，立即把动画槽位和当前素材帧切到二阶段，
     * 避免恢复成一阶段待机/行走/攻击素材。
     */
    @Override
    public void link( Char ch ) {
        super.link( ch );
        if (ch instanceof BZMDR && ((BZMDR) ch).isPhaseTwo()) {
            syncPhaseTwo( true );
        }
    }

    /** 立即套用指定阶段的动画槽位并播放对应待机；供读档恢复与重新 link 时同步素材。 */
    public void syncPhaseTwo( boolean phaseTwo ) {
        setPhaseTwo( phaseTwo );
        play( phaseTwo ? phaseTwoIdle : phaseOneIdle );
    }

    /**
     * 切换一/二阶段动画。
     *
     * <p>把 {@code idle}/{@code run}/{@code attack} 指向二阶段（62..69 / 70..75 / 76..79）
     * 或一阶段（14..21 / 22..27 / 28..31）版本；一阶段动画字段始终保留，可随时切回。
     * 若当前正在播放待机，切换后立即改播目标阶段的待机；正在播放的一次性动画、
     * 蓄力定格与死亡淡出（die）不会被阶段切换打断，其中一次性动画播完后会按
     * 新阶段回到待机。</p>
     */
    public void setPhaseTwo(boolean phaseTwo) {
        this.phaseTwo = phaseTwo;

        Animation newIdle = phaseTwo ? phaseTwoIdle : phaseOneIdle;
        Animation newRun = phaseTwo ? phaseTwoRun : phaseOneRun;
        Animation newAttack = phaseTwo ? phaseTwoAttack : phaseOneAttack;

        // 切换前记录是否正停在待机（一阶段或二阶段），用于立即切到目标阶段待机；
        // 开战前待机、一次性动画与 die 都不算待机，不会被此处打断。
        boolean wasIdle = curAnim == phaseOneIdle || curAnim == phaseTwoIdle;

        idle = newIdle;
        run = newRun;
        attack = newAttack;

        // die 使用独立的 die 动画实例，不受 idle/run/attack 指向变化影响；
        // 这里额外排除 die，避免任何情况下打断死亡淡出。
        if (wasIdle && curAnim != die) {
            play(idle);
        }
    }

    /** 当前是否处于二阶段（决定 idle/run/attack 使用哪套动画）。 */
    public boolean isPhaseTwo() {
        return phaseTwo;
    }

    // ==================== 公开播放接口（供 BZMDR / 关卡演出调用） ====================

    /** 开战前待机（0..3 @5，循环）。初始不会自动播放，由关卡演出按需调用。 */
    public void playPreIdle() {
        play( preIdle );
    }

    /** 拔刀（4..14 @10，一次性）；末帧 14 与待机首帧 14 衔接，播完回当前阶段待机。 */
    public void playUnsheathe() {
        play( unsheathe );
    }

    /** 开场落地拔刀（2.0 秒慢速版）：4..14 帧按 5.5fps 播放。 */
    public void playUnsheatheSlow() {
        play( unsheatheSlow );
    }

    /**
     * 当前是否正在播放“由 Actor 驱动的真实普通攻击动画”：
     * 即 CharSprite.onComplete 之后需要回调 Mob.onAttackComplete() 来造成伤害并 next() 的那种攻击动画。
     * 连斩的第二段视觉效果只能在这种动画/移动之外播放，否则会覆盖 animCallback 导致 Actor 线程永远等不到 next()。
     */
    public boolean isActorAttackAnimating() {
        return curAnim == attack && animCallback == null;
    }

    /** 闪现（32..34 @14，一次性）；播完回当前阶段待机。 */
    public void playFlash() {
        play( flashAnim );
    }

    /** 十方斩（35..41 @14，一次性）；播完回当前阶段待机。 */
    public void playTenSlash() {
        play( tenSlash );
    }

    /** 剑气（42..47 @20，一次性）；播完回当前阶段待机。 */
    public void playSwordQi() {
        play( swordQi );
    }

    /**
     * 二阶段转换（48..61 @14，一次性）。
     * 播完由 onComplete 自动切到二阶段（setPhaseTwo(true)）并播放二阶段待机（62..69 @10）。
     */
    public void playPhaseTwoTransition() {
        play( phaseTwoTransition );
    }

    /** 二阶段闪现（80..82 @14，一次性）；播完回当前阶段待机。 */
    public void playPhaseTwoFlash() {
        play( phaseTwoFlash );
    }

    /** 气爆斩（83..88 @14，一次性）；播完回当前阶段待机。 */
    public void playQiBurstSlash() {
        play( qiBurstSlash );
    }

    /** 投掷（89..92 @14，一次性）；播完回当前阶段待机。 */
    public void playThrow() {
        play( toss );
    }

    /** 上行妖星（93..98 @14，一次性）；播完回当前阶段待机。 */
    public void playStarAscend() {
        play( starAscend );
    }

    /** 最终审判（55..61 @20，一次性）；播完回当前阶段待机。 */
    public void playFinalJudgment() {
        play( finalJudgment );
    }

    /**
     * 蓄力（末日）（单帧 99，一次性定格）。
     * 该动画只有一帧、素材表未给速度，暂用 14fps；播完后刻意不回待机，保持 99 帧定格，
     * 直到后续技能动画或 idle() 覆盖。
     */
    public void playDoomsdayCharge() {
        play( doomsdayCharge );
    }

    /**
     * 临终礼物（100..105 @14，一次性）；播完回当前阶段待机。
     * 与死亡动画 die 使用各自独立的 Animation 实例（帧区间相同），
     * 因此播放临终礼物不会触发 MobSprite 的死亡淡出；真正死亡时由 die() 播放 die 并淡出。
     */
    public void playLastGift() {
        play( lastGift );
    }
}
