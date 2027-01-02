package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.tumulus;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Boss;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DeathListener;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WhiteFlower;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WhiteFlowerWarning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tumulus.Wisp;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.plot.EgretEndingPlot;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.KingsCrown;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SoulBanner;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.tomb.PalePalaceBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EgretSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndDialog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

public class Egret extends Boss implements DeathListener {

    public static final int MAX_HP = 800;

    /** 主动2「纯白擢升之赐」设计暂缓：方法保留，但不自动释放。 */
    private static final boolean ASCEND_ENABLED = false;

    /** 白魔女绝命头目内容暂时关闭：保留逻辑，恢复时改回 true。 */
    private static final boolean STRONGER_BOSSES_ENABLED = false;

    /** 技能动作锁：释放后短暂停手，避免移动动画立刻覆盖技能动画 */
    private int actionLock = 0;

    /** 施法状态：为 true 时白魔女不进行任何其他行为（由后续施法类技能使用） */
    protected boolean casting = false;

    /** 开场诞生阶段：在花中生成后暂时静止，等待回到王座 */
    private boolean introPending = false;
    private boolean introYellDone = false;

    /** 到王座后等待玩家靠近对话，对话结束前不施法 */
    private boolean awaitingDialogue = false;

    /** 炽烈亡魂出场累计的永久防御加成 */
    private int drBonus = 0;

    private float grudgeChance = 0.5f;
    private boolean deathMarriageLock = false;
    private boolean resolvingDeaths = false;

    // ===== 白魔女结局选择（血条清空后由 WndDialog 选择） =====
    private static final int ENDING_NONE = 0;
    private static final int ENDING_KILL = 1;
    private static final int ENDING_WAIT = 2;
    private volatile boolean endingPending = false;   // 已清空血条，等待玩家选择
    private volatile int endingDecision = ENDING_NONE; // 选择结果：杀死 / 等她醒来
    private volatile boolean endingReady = false;     // 选择/剧情完成，下一次 Actor 行动时收尾
    private volatile boolean endingResolved = false;  // 结局已收尾
    private volatile boolean endingDialogShown = false;
    private Object endingCause;

    /** 三圣祝福之礼全破后的内部麻痹回合数（不挂游戏 Paralysis） */
    private int paralysisTurns = 0;
    /** 当前内部麻痹是否由三圣全破造成：该来源的麻痹不会触发麻痹反击 */
    private boolean tripleParalysis = false;
    /** 第一次三圣祝福之礼不参与和玩家的换位；成功召出圣光球后置 true */
    private boolean firstTripleDone = false;

    /** 额外麻痹韧性层数：每层使麻痹持续时间缩短 10%，不影响基础韧性（50% 受伤减半） */
    private int paralysisTenacity = 0;
    /** 连续未处于麻痹状态的回合数：每满 3 回合降低 1 层额外麻痹韧性 */
    private int paralysisFreeTurns = 0;

    /** 三圣全破触发的内部麻痹回合数 */
    private static final int TRIPLE_PARALYSIS_TURNS = 3;
    /** 三圣全破后的禁疗回合数 */
    private static final int TRIPLE_HEAL_BLOCK_TURNS = 6;
    /** 每击破一个圣光球，所延长的施法 / 圣光球存续回合数 */
    private static final int HOLY_BALL_BREAK_EXTEND = 2;
    /** 额外麻痹韧性最大层数（10 层 = 100%，之后的麻痹会被完全抵抗） */
    private static final int PARALYSIS_TENACITY_MAX = 10;
    /** 每层额外麻痹韧性提供的麻痹时长减免 */
    private static final float PARALYSIS_TENACITY_STEP = 0.1f;
    /** 不处于麻痹状态时，额外麻痹韧性的衰减间隔（回合） */
    private static final int PARALYSIS_TENACITY_DECAY_INTERVAL = 3;

    /** 黎明颠倒之辉的施法状态 */
    private enum Cast {
        NONE, DAWN, MARRIAGE_ASCEND
    }

    private Cast castType = Cast.NONE;
    private int castTurns = 0;
    private int castTargetId = -1;
    private boolean castLinkedTriple = false;

    /** 三圣祝福之礼的球 */
    private final HashSet<Integer> holyBalls = new HashSet<>();
    private final boolean[] ballBroken = new boolean[3];
    private int ballsRemaining = 0;
    /** 三圣球初始保留 2 个白鹭回合；只用于没有施法收尾的召出路径，每击破一个球再延长 2 回合。 */
    private int holyBallTurns = 0;

    {
        initProperty();
        properties.add(Property.UNDEAD);
        properties.add(Property.NECRO);
        properties.add(Property.INORGANIC);
        properties.add(Property.ORGANIC);
        // 每个未拆除的死亡晶塔提供 200 最大生命值
        int towerCount = Math.max(0, Statistics.spawnersTombTownAlive);
        initBaseStatus(0, 0, 20, 15, 800 + 200 * towerCount, 0, 8);
        initStatus(30);
        spriteClass = EgretSprite.class;
        immunities.add(Bleeding.class);
        properties.add(Property.ICY);
    }

    @Override
    protected boolean act() {
        if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()) {
            fieldOfView = new boolean[Dungeon.level.length()];
        }
        Dungeon.level.updateFieldOfView(this, fieldOfView);

        // 白魔女结局：血条清空后先弹 WndDialog 选择；选择完成后在 Actor 线程收尾
        if (endingResolved) {
            spend(TICK);
            return true;
        }
        if (endingPending) {
            if (!endingDialogShown || !GameScene.showingWindow()) {
                endingDialogShown = false;
                showEndingChoice();
            }
            spend(TICK);
            return true;
        }
        if (endingDecision != ENDING_NONE) {
            if (endingReady) {
                finishEnding();
            } else {
                // 结局2的剧情页尚未关闭；若被异常关闭则重新弹出
                if (!endingDialogShown || !GameScene.showingWindow()) {
                    endingDialogShown = false;
                    showEndingLore();
                }
                spend(TICK);
            }
            return true;
        }

        if (!isAlive()) {
            spend(TICK);
            return true;
        }

        if (introPending) {
            spend(TICK);
            return true;
        }

        if (awaitingDialogue) {
            spend(TICK);
            return true;
        }

        // 三圣麻痹彻底结束后解除来源标记
        if (tripleParalysis && paralysisTurns <= 0) {
            tripleParalysis = false;
        }

        // 额外麻痹韧性：不处于麻痹状态时每 3 回合衰减 1 层（不影响基础韧性）
        if (paralysed > 0 || paralysisTurns > 0) {
            paralysisFreeTurns = 0;
        } else if (paralysisTenacity > 0) {
            if (++paralysisFreeTurns >= PARALYSIS_TENACITY_DECAY_INTERVAL) {
                paralysisFreeTurns = 0;
                paralysisTenacity--;
            }
        } else {
            paralysisFreeTurns = 0;
        }
        syncParalysisTenacityBuff();
        syncTripleParalysisBuff();

        if (holyBallTurns > 0) {
            if (--holyBallTurns <= 0) {
                clearHolyBalls();
            }
        }

        // 读档/开场兜底：确保 Boss 血条与封门最终完成
        if (!awaitingDialogue && !BossHealthBar.isAssigned() && state != SLEEPING
                && Dungeon.hero != null && Dungeon.hero.sprite != null) {
            notice();
        }

        // 被麻痹时不会触发任何技能；麻痹动画持续循环到状态结束
        if (paralysed > 0 || paralysisTurns > 0) {
            if (sprite instanceof EgretSprite) {
                EgretSprite es = (EgretSprite) sprite;
                if (!es.isCastingParalysis()) {
                    es.castParalysis();
                }
            }
            if (paralysisTurns > 0) {
                paralysisTurns--;
                syncTripleParalysisBuff();
            }
            spend(TICK);
            return true;
        }

        // 麻痹结束后恢复正常待机
        if (sprite instanceof EgretSprite && ((EgretSprite) sprite).isCastingParalysis()) {
            ((EgretSprite) sprite).idle();
        }

        // 施法成功/失败/圣光形态循环到下一次状态切换
        if (sprite instanceof EgretSprite && ((EgretSprite) sprite).isCastingResultAnim()) {
            ((EgretSprite) sprite).idle();
        }

        // 睡眠：等待敌人进入视野
        if (state == SLEEPING) {
            Char enemy = chooseEnemy();
            if (enemy != null && enemy.isAlive() && canSee(enemy)) {
                state = HUNTING;
                notice();
            }
            spend(TICK);
            return true;
        }

        // 施法时不进行其他行为
        if (casting) {
            advanceCasting();
            spend(TICK);
            return true;
        }

        // 技能释放后的短暂动作锁：先让技能动画播完
        if (actionLock > 0) {
            actionLock--;
            spend(TICK);
            return true;
        }

        // 实验功能：每回合 Shuffle 主动技能顺序，再依次尝试
        if (tryActiveSkills()) {
            spend(TICK);
            return true;
        }

        return movement();
    }

    /**
     * 主动技能：1 抵抗敌厄之拒、2 纯白擢升之赐（暂缓）、3 黎明颠倒之辉。
     *
     * <p>实验功能：每回合都会先打乱这三个技能的尝试顺序，
     * 避免白鹭的行动总是按固定优先级循环而显得公式化。</p>
     *
     * @return 本回合是否已触发某个主动技能
     */
    private boolean tryActiveSkills() {
        int[] order = SKILL_ORDER.clone();
        // Fisher-Yates Shuffle
        for (int i = order.length - 1; i > 0; i--) {
            int j = Random.Int(i + 1);
            int tmp = order[i];
            order[i] = order[j];
            order[j] = tmp;
        }

        for (int skill : order) {
            switch (skill) {
                case SKILL_REPULSE:
                    // 主动1：身边 5x5 有敌人时发动
                    if (buff(RepulseCooldown.class) == null && hasEnemyIn5x5()) {
                        EnemyNoReach();
                        return true;
                    }
                    break;
                case SKILL_ASCEND:
                    // 主动2：纯白擢升之赐（设计暂缓，保留方法但不自动释放）
                    if (ASCEND_ENABLED && buff(AscendCooldown.class) == null) {
                        Ascend();
                        return true;
                    }
                    break;
                case SKILL_DAWN:
                    // 主动3：黎明颠倒之辉
                    if (buff(DawnCooldown.class) == null) {
                        startDawn(false, false);
                        return true;
                    }
                    break;
            }
        }
        return false;
    }

    private static final int SKILL_REPULSE = 0;
    private static final int SKILL_ASCEND = 1;
    private static final int SKILL_DAWN = 2;
    private static final int[] SKILL_ORDER = {SKILL_REPULSE, SKILL_ASCEND, SKILL_DAWN};

    @Override
    public int drRoll() {
        int dr = super.drRoll() + drBonus;
        int towerCount = Math.max(0, Statistics.spawnersTombTownAlive);
        // 每个未拆除的死亡晶塔提供 0~2 防御
        for (int i = 0; i < towerCount; i++) {
            dr += Random.NormalIntRange(0, 2);
        }
        return dr;
    }

    /**
     * 额外麻痹韧性：每层使麻痹的持续时间 / 延长量缩短 10%。
     *
     * <p>累计到 {@link #PARALYSIS_TENACITY_MAX} 层后麻痹被完全抵抗（见 {@link #add(Buff)}）。
     * 这里只影响 Paralysis，基础韧性（伤害减半）保持不变。</p>
     *
     * <p>每次成功施加或延长麻痹，都会在原效果结算后叠加 1 层额外麻痹韧性，
     * 因此“连续受到麻痹”时，后续麻痹会越来越短。</p>
     */
    @Override
    public float resist(Class effect) {
        float result = super.resist(effect);
        if (effect == Paralysis.class) {
            result *= Math.max(0f, 1f - PARALYSIS_TENACITY_STEP * paralysisTenacity);
            if (paralysisTenacity < PARALYSIS_TENACITY_MAX && buff(Paralysis.class) != null) {
                paralysisTenacity++;
                paralysisFreeTurns = 0;
                syncParalysisTenacityBuff();
            }
        }
        return result;
    }

    /** 是否正处于（外部或三圣自身的）麻痹状态。 */
    private boolean isParalyzed() {
        return paralysed > 0 || paralysisTurns > 0 || tripleParalysis;
    }

    /** 当前麻痹是否由三圣祝福之礼全破造成。 */
    private boolean isTripleParalysis() {
        return tripleParalysis || paralysisTurns > 0;
    }

    /** 让“额外麻痹韧性”的显示 Buff 与实际层数保持一致。 */
    private void syncParalysisTenacityBuff() {
        if (paralysisTenacity > 0) {
            if (buff(ParalysisTenacity.class) == null) {
                Buff.affect(this, ParalysisTenacity.class);
            }
        } else {
            Buff.detach(this, ParalysisTenacity.class);
        }
    }

    /** 让“三圣麻痹”的显示 Buff 与实际剩余回合保持一致。 */
    private void syncTripleParalysisBuff() {
        if (paralysisTurns > 0) {
            if (buff(TripleParalysis.class) == null) {
                Buff.affect(this, TripleParalysis.class);
            }
        } else {
            Buff.detach(this, TripleParalysis.class);
        }
    }

    /** 三圣全破后的禁疗期间，白鹭无法回复任何生命。 */
    private boolean isHealBlocked() {
        return buff(HealBlock.class) != null;
    }

    /** 统一的生命回复入口：禁疗期间不生效。 */
    private void restoreLife(int amount) {
        if (amount <= 0 || isHealBlocked()) {
            return;
        }
        HP = Math.min(HT, HP + amount);
    }

    /** 开场阶段：诞生于花中时静止，传送到王座后解除。 */
    public void setIntroPending(boolean pending) {
        introPending = pending;
    }

    /** 对话阶段：到王座后等待玩家，对话结束前不施法。 */
    public void setAwaitingDialogue(boolean awaiting) {
        awaitingDialogue = awaiting;
    }

    public boolean isAwaitingDialogue() {
        return awaitingDialogue;
    }

    /** 对话结束、白鹭被激怒后才正式进入 Boss 战。 */
    public void startBossFight() {
        if (!BossHealthBar.isAssigned()) {
            notice();
        }
    }

    /** 对话结束，被激怒并从王座下来。 */
    public void enrage() {
        awaitingDialogue = false;
        state = HUNTING;
        yell(Messages.get(this, "yell_enrage"));
        Camera.main.shake(0.6f, 2f);
    }

    /** 不会进行普通攻击。 */
    @Override
    protected boolean canAttack(Char enemy) {
        return false;
    }

    @Override
    public void notice() {
        // 结局已定/血条已空/开场等待/结局对话期间：不再触发 Boss 封门、血条注册与开场吼叫。
        // 读档时 GameScene.create 会因 amuletObtained 对全部 mob 调用 beckon，若此时白鹭已进入
        // 结局/已消失流程，绝不能再走 seal()->updateMap()（场景尚未建好会空指针）。
        if (endingResolved || endingPending || endingDecision != ENDING_NONE
                || !isAlive() || awaitingDialogue || introPending) {
            return;
        }
        super.notice();
        if (!BossHealthBar.isAssigned()) {
            BossHealthBar.assignBoss(this);
            Dungeon.level.seal();
            Camera.main.shake(1f, 3f);
            GameScene.bossReady();
        }

        if (!introYellDone) {
            introYellDone = true;
            yell(Messages.get(this, "yell_intro"));
        }
    }

    @Override
    public void die(Object cause) {
        // 血条清空后先不真正死亡：弹出 WndDialog 让玩家选择结局
        if (endingResolved || endingPending || endingDecision != ENDING_NONE) {
            return;
        }
        endingPending = true;
        endingCause = cause != null ? cause : this;

        // 提前标记关卡已击败，避免血条清空到结局选择期间被保底逻辑重新生成白鹭
        if (Dungeon.level instanceof PalePalaceBossLevel) {
            ((PalePalaceBossLevel) Dungeon.level).onEgretDefeated();
        }
        resetCasting();
        clearHolyBalls();
        clearFlowers();
        // 白鹭血条清空即作战结束：场上其余敌方怪物（怨灵/亡灵战士/亡灵猎手/幽灵等）自动死亡
        killRemainingEnemies();
        showEndingChoice();
    }

    private void showEndingChoice() {
        if (endingDialogShown || endingResolved || !endingPending || endingDecision != ENDING_NONE) {
            return;
        }
        endingDialogShown = true;
        Game.runOnRenderThread(() -> {
            if (endingResolved || !endingPending || endingDecision != ENDING_NONE
                    || GameScene.scene == null || PixelScene.uiCamera == null) {
                endingDialogShown = false;
                return;
            }
            // 已有窗口（读档恢复与 Actor 重试可能各排队一次）时不重复弹出
            if (GameScene.showingWindow()) {
                return;
            }
            GameScene.show(new WndDialog(new EgretEndingPlot(
                    this::chooseEndingKill, this::chooseEndingWait, this::chooseEndingLoreDone), false));
        });
    }

    private void showEndingLore() {
        if (endingDialogShown || endingResolved || endingPending
                || endingDecision != ENDING_WAIT || endingReady) {
            return;
        }
        endingDialogShown = true;
        Game.runOnRenderThread(() -> {
            if (endingResolved || endingPending || endingDecision != ENDING_WAIT || endingReady
                    || GameScene.scene == null || PixelScene.uiCamera == null) {
                endingDialogShown = false;
                return;
            }
            if (GameScene.showingWindow()) {
                return;
            }
            GameScene.show(new WndDialog(EgretEndingPlot.forLore(this::chooseEndingLoreDone), false));
        });
    }

    private void chooseEndingLoreDone() {
        if (endingResolved || endingPending || endingDecision != ENDING_WAIT) {
            return;
        }
        endingReady = true;
    }

    private void chooseEndingKill() {
        if (endingResolved || endingDecision != ENDING_NONE) return;
        endingPending = false;
        endingDecision = ENDING_KILL;
        endingReady = true;
    }

    private void chooseEndingWait() {
        if (endingResolved || endingDecision != ENDING_NONE) return;
        endingPending = false;
        endingDecision = ENDING_WAIT;
        endingReady = false; // 等剧情页关闭后再收尾，让白鹭在对话结束后才消失
        // 结局 2：等她醒来，获悉秘辛；返程将挑战 BZMDR
        Statistics.amuletObtained = true;
        Statistics.Tomb_Reach = true;
    }

    private void finishEnding() {
        if (endingResolved || endingDecision == ENDING_NONE) return;
        if (endingDecision == ENDING_KILL) {
            finishEndingKill();
        } else {
            finishEndingWait();
        }
        // 收尾时再清理一次，确保结局流程/读档后场上不残留敌方怪物
        killRemainingEnemies();
    }

    /**
     * 白鹭作战结束后，场上其他敌方怪物自动死亡（白鹭召唤的怨灵、亡灵战士、亡灵猎手、幽灵等）。
     * 只处理 ENEMY 阵营，避免误杀玩家友军、召唤物或 NPC。
     */
    private void killRemainingEnemies() {
        if (Dungeon.level == null) {
            return;
        }
        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (mob == null || mob == this || !mob.isAlive()) {
                continue;
            }
            if (mob.alignment != Alignment.ENEMY) {
                continue;
            }
            mob.HP = 0;
            mob.die(this);
        }
    }

    /** 结局 1：彻底杀死白魔女；秘辛随她逝去掩埋，无后续。 */
    private void finishEndingKill() {
        endingResolved = true;
        endingReady = false;
        yell(Messages.get(this, "yell_death"));
        Statistics.egretDefeated = true;
        unlockSoulBanner();

        resetCasting();
        clearHolyBalls();
        clearFlowers();

        super.die(endingCause != null ? endingCause : this);
        if (Dungeon.level instanceof PalePalaceBossLevel) {
            ((PalePalaceBossLevel) Dungeon.level).onEgretDefeated();
        }
        if (Dungeon.level != null) {
            Dungeon.level.unseal();
            GameScene.bossSlain();
            //TODO 临时掉落
            Dungeon.level.drop(new KingsCrown(), pos).sprite.drop();
        }
    }

    /** 结局 2：等她醒来；不杀死白鹭，剧情对话结束后白鹭消失，开启返程并记录 amuletObtained。 */
    private void finishEndingWait() {
        endingResolved = true;
        endingReady = false;
        Statistics.egretDefeated = true;
        unlockSoulBanner();
        Statistics.amuletObtained = true;
        Statistics.Tomb_Reach = true;

        resetCasting();
        clearHolyBalls();
        clearFlowers();

        if (Dungeon.level instanceof PalePalaceBossLevel) {
            ((PalePalaceBossLevel) Dungeon.level).onEgretDefeated();
        }
        if (Dungeon.level != null) {
            Dungeon.level.unseal();
            GameScene.bossSlain();
            //TODO 临时掉落
            Dungeon.level.drop(new KingsCrown(), pos).sprite.drop();
        }
        // 返程时让 20 层重新生成，按 amuletObtained 进入 BZMDR 关卡，而不是读档回 PalePalace
        if (Dungeon.depth == 20 && Dungeon.branch == 0) {
            Dungeon.generatedLevels.remove(Integer.valueOf(20));
        }
        // 剧情对话结束后白鹭消失（非死亡），不再留在场上或读档后复原
        state = PASSIVE;
        if (sprite != null) {
            sprite.killAndErase();
        }
        if (Dungeon.level != null) {
            Dungeon.level.mobs.remove(this);
        }
        Actor.remove(this);
    }

    @Override
    public boolean add(Buff buff) {
        // 额外麻痹韧性达到上限：完全抵抗这次麻痹施加
        if (buff instanceof Paralysis && paralysisTenacity >= PARALYSIS_TENACITY_MAX) {
            if (sprite != null) {
                sprite.showStatus(CharSprite.NEUTRAL, Messages.get(Paralysis.class, "out"));
            }
            return false;
        }
        boolean added = super.add(buff);
        if (added && buff instanceof Paralysis) {
            // 被麻痹时不会触发任何技能：立即打断当前所有施法
            interruptCast();
            paralysisFreeTurns = 0;
            if (sprite instanceof EgretSprite) {
                ((EgretSprite) sprite).castParalysis();
            }
            yell(Messages.get(this, "yell_paralysis"));
        }
        return added;
    }

    /** 双保险：即使有外部逻辑调用攻击，也不会造成普攻。 */
    @Override
    public boolean attack(Char enemy) {
        return false;
    }

    @Override
    public void damage(int dmg, Object src, DamageType type) {
        if (dmg <= 0 || !isAlive()) {
            super.damage(dmg, src, type);
            return;
        }
        if (src == null) {
            src = this;
        }
        if (isInvulnerable(src.getClass())) {
            super.damage(dmg, src, type);
            return;
        }

        // 50% 韧性
        dmg = Math.max(1, Math.round(dmg * 0.5f));

        boolean willMarry = !awaitingDialogue && !deathMarriageLock && dmg >= 80;
        if (willMarry) {
            dmg = 80;
        }

        int before = HP;
        super.damage(dmg, src, type);
        int taken = Math.max(0, before - HP);

        // 参考 FireDragon：Boss 战持续锁楼层
        if (taken > 0 && Dungeon.hero != null) {
            LockedFloor lock = Dungeon.hero.buff(LockedFloor.class);
            if (lock != null) {
                if (STRONGER_BOSSES_ENABLED
                        && Dungeon.isChallenged(Challenges.STRONGER_BOSSES)) {
                    lock.addTime(taken);
                } else {
                    lock.addTime(taken * 1.5f);
                }
            }
        }

        if (willMarry && isAlive()) {
            triggerDeathMarriage();
        }

        if (taken > 0 && isAlive()) {
            // 被动4：百相质询之因
            grudgeChance += 0.50f;
            if (Random.Float() < grudgeChance) {
                spawnGrudgeWisp();
                grudgeChance = 0f;
            }

            // 麻痹状态下受到攻击：额外触发一次抵抗敌厄之拒（独立冷却）
            // 额外判定：三圣全破导致的麻痹不会触发该反击
            if (paralysed > 0 && !isTripleParalysis()
                    && buff(ParalysisRepulseCooldown.class) == null) {
                EnemyNoReachFromParalysis();
            }
        }

        if (isAlive()) {
            BossHealthBar.bleed(HP * 2 <= HT);
        }
    }

    private static void unlockSoulBanner() {
        String unlockKey = SoulBanner.class.getSimpleName();
        if (!SPDSettings.isItemUnlock(unlockKey)) {
            SPDSettings.unlockItem(unlockKey);
        }
        Generator.unlockArtifact(SoulBanner.class);
    }

    /* ===== 被动1 / 被动5 / 被动6：死亡监听 ===== */

    @Override
    public void onCharDeath(Char dead) {
        if (dead == null || dead == this || dead instanceof HolyBall
                || !isAlive() || resolvingDeaths) {
            return;
        }

        resolvingDeaths = true;
        try {
            int total = 0;

            Hero hero = Dungeon.hero;
            if (hero != null && hero.isAlive() && dead.pos >= 0
                    && Dungeon.level.distance(dead.pos, hero.pos) <= 2) {
                int before = hero.HP;
                hero.damage(Random.NormalIntRange(4, 16), this, DamageType.MAGIC);
                total += Math.max(0, before - hero.HP);
            }

            for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
                if (mob == this || !mob.isAlive() || dead.pos < 0) {
                    continue;
                }
                if (mob.alignment == Alignment.NEUTRAL) {
                    continue;
                }
                if (Dungeon.level.distance(dead.pos, mob.pos) > 2) {
                    continue;
                }
                int before = mob.HP;
                mob.damage(Random.NormalIntRange(4, 16), this, DamageType.MAGIC);
                total += Math.max(0, before - mob.HP);
            }

            // 被动1：灵肉桎梏之界
            if (total > 0) {
                restoreLife(total * 2);
            }

            // 被动5：千面殁亡之果
            if (HP >= HT) {
                gainShield(Math.max(1, Math.round(HT * 0.02f)));
            } else {
                restoreLife(Math.max(1, Math.round(HT * 0.01f)));
            }

            // 被动6：希声奔赴之花
            spawnFlowers(2 + Random.Int(4));

            if (sprite instanceof EgretSprite) {
                ((EgretSprite) sprite).bane();
            }
        } finally {
            resolvingDeaths = false;
        }
    }

    /* ===== 被动2：决绝告死之嫁 ===== */

    private void triggerDeathMarriage() {
        // 被麻痹时不会触发任何技能（包括告死之嫁的施法）
        if (deathMarriageLock || isParalyzed()) {
            return;
        }
        deathMarriageLock = true;
        yell(Messages.get(this, "yell_marriage"));

        try {
            // 施法期间触发：瞬间提前完成当前施法
            if (casting) {
                if (castType == Cast.DAWN) {
                    finishDawnInstantly();
                } else {
                    resetCasting();
                    clearHolyBalls();
                }
            }

            // 直接使用游戏的 Invulnerability 状态，2 回合无敌
            Buff.affect(this, Invulnerability.class, 2f);
            if (sprite instanceof EgretSprite) {
                EgretSprite es = (EgretSprite) sprite;
                es.setOnNuptialComplete(() -> {
                    if (casting && castType == Cast.MARRIAGE_ASCEND) {
                        es.castStart();
                    } else {
                        es.idle();
                    }
                });
                es.nuptialLocked();
            }
            Camera.main.shake(1f, 3f);
            Sample.INSTANCE.play(Assets.Sounds.CHARMS);

            // 击退周围单位至 2 格外并造成 5~15 魔法伤害
            Hero hero = Dungeon.hero;
            if (hero != null && hero.isAlive()
                    && Dungeon.level.distance(pos, hero.pos) <= 2
                    && !hero.isInvulnerable(getClass())) {
                pushAway(hero, 2);
                if (hero.isAlive()) {
                    hero.damage(Random.NormalIntRange(5, 15), this, DamageType.MAGIC);
                }
            }

            for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
                if (mob == this || !mob.isAlive()) {
                    continue;
                }
                if (mob.alignment == Alignment.NEUTRAL || mob.alignment == alignment) {
                    continue;
                }
                if (Dungeon.level.distance(pos, mob.pos) > 2) {
                    continue;
                }
                if (mob.isInvulnerable(getClass())) {
                    continue;
                }
                pushAway(mob, 2);
                if (mob.isAlive()) {
                    mob.damage(Random.NormalIntRange(5, 15), this, DamageType.MAGIC);
                }
            }

            // 开始一次额外的纯白擢升之赐，需要 2 回合施法
            casting = true;
            castType = Cast.MARRIAGE_ASCEND;
            castTurns = 2;
            castTargetId = -1;
            castLinkedTriple = countAlive(NecroWarrior.class) >= 2;

            // 施法开始生成一轮纯白之花
            spawnFlowers(2 + Random.Int(4));
        } finally {
            deathMarriageLock = false;
        }
    }

    private void finishDawnInstantly() {
        int targetId = castTargetId;
        resetCasting();
        clearHolyBalls();

        Actor a = Actor.findById(targetId);
        if (a instanceof Char && ((Char) a).isAlive()) {
            drainLife((Char) a, 50);
        }
    }

    private int countAlive(Class<? extends Mob> type) {
        int count = 0;
        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (type.isInstance(mob) && mob.isAlive()) {
                count++;
            }
        }
        return count;
    }

    private boolean canSee(Char ch) {
        return ch != null
                && ch.pos >= 0
                && fieldOfView != null
                && ch.pos < fieldOfView.length
                && fieldOfView[ch.pos];
    }

    /**
     * 主动1冷却中总是尝试远离敌人；
     * 冷却就绪时靠近敌人，直到进入 5x5 触发抵抗敌厄之拒。
     */
    private boolean movement() {
        Char enemy = chooseEnemy();
        if (enemy == null || !enemy.isAlive() || enemy.pos < 0) {
            spend(TICK);
            return true;
        }

        int step = -1;
        // 只有敌人贴近时才移动：冷却中后退，其余情况原地等待。
        // 不会隔着老远主动靠近或传送。
        if (buff(RepulseCooldown.class) != null
                && Dungeon.level.distance(pos, enemy.pos) <= 2) {
            step = Dungeon.flee(this, enemy.pos, Dungeon.level.passable, fieldOfView, true);
        }

        // 用传送来更新位置和贴图，避免普通移动时白魔女贴图不刷新的问题
        if (step >= 0 && ScrollOfTeleportation.teleportToLocation(this, step)) {
            return true;
        }

        spend(TICK);
        return true;
    }

    /** 身边 5x5（切比雪夫距离 <= 2）内是否有敌人。 */
    private boolean hasEnemyIn5x5() {
        Hero hero = Dungeon.hero;
        if (isEnemyIn5x5(hero)) {
            return true;
        }

        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (isEnemyIn5x5(mob)) {
                return true;
            }
        }
        return false;
    }

    private boolean isEnemyIn5x5(Char ch) {
        return ch != null
                && ch != this
                && ch.isAlive()
                && ch.pos >= 0
                && ch.alignment != Alignment.NEUTRAL
                && ch.alignment != alignment
                && Dungeon.level.distance(pos, ch.pos) <= 2;
    }

    /* 抵抗敌厄之拒 */
    private void EnemyNoReach() {
        // 冷却做成 buff，且不显示图标（FlavourBuff 默认 icon 就是 NONE）
        Buff.affect(this, RepulseCooldown.class, RepulseCooldown.DURATION);
        actionLock = 1;
        yell(Messages.get(this, "yell_repulse"));

        if (sprite instanceof EgretSprite) {
            ((EgretSprite) sprite).playBaneDeadEnemy();
        }

        pushEnemiesAway(6);

        // 每次释放后立刻额外施展一次黎明颠倒之辉（无视冷却，且不改变其冷却）
        startDawn(true, true);
    }

    /** 麻痹状态下受击触发的额外抵抗敌厄之拒，使用独立冷却。 */
    private void EnemyNoReachFromParalysis() {
        Buff.affect(this, ParalysisRepulseCooldown.class, ParalysisRepulseCooldown.DURATION);
        yell(Messages.get(this, "yell_repulse"));

        if (sprite instanceof EgretSprite) {
            ((EgretSprite) sprite).playBaneDeadEnemy();
        }

        pushEnemiesAway(6);
        startDawn(true, true);
    }

    private void pushEnemiesAway(int power) {
        Hero hero = Dungeon.hero;
        if (isEnemyIn5x5(hero) && !hero.isInvulnerable(getClass())) {
            pushAway(hero, power);
        }

        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (!isEnemyIn5x5(mob)) {
                continue;
            }
            if (mob.isInvulnerable(getClass())) {
                continue;
            }
            pushAway(mob, power);
        }
    }

    private void pushAway(Char ch, int power) {
        int width = Dungeon.level.width();
        int dx = (ch.pos % width) - (pos % width);
        int dy = (ch.pos / width) - (pos / width);
        if (dx == 0 && dy == 0) {
            return;
        }

        // 先朝远离白魔女的方向走一格，再以该方向把目标推出去
        int cell = ch.pos + dx + dy * width;
        if (cell < 0 || cell >= Dungeon.level.length()) {
            cell = ch.pos;
        }

        Ballistica trajectory = new Ballistica(ch.pos, cell, Ballistica.MAGIC_BOLT);
        WandOfBlastWave.throwChar(ch, trajectory, power, false, false, this);
    }

    /* 主动2：纯白擢升之赐 */
    private void Ascend() {
        Buff.affect(this, AscendCooldown.class, AscendCooldown.DURATION);
        yell(Messages.get(this, "yell_ascend"));
        if (sprite instanceof EgretSprite) {
            ((EgretSprite) sprite).castSuccess();
        }

        NecroHunter hunter = findBest(NecroHunter.class);
        if (hunter == null) {
            NecroWarrior warrior = findBest(NecroWarrior.class);
            if (warrior != null) {
                evolveToHunter(warrior);
            }

            Wisp wisp = findAny(Wisp.class);
            if (wisp != null) {
                evolveWispToWarrior(wisp);
            } else {
                summonWarrior();
            }
        } else {
            evolveToWraith(hunter);
            summonWarrior();
        }
    }

    /** 词条接口：仅 STRONGER_BOSSES/精英挑战会填充，普通流程通常为 0。 */
    private int championCount(Mob mob) {
        return mob.buffs(ChampionEnemy.class).size();
    }

    /**
     * 优先选词条最多的单位；词条相同或都没有词条时，
     * 选当前生命比例最高的（状态最好）。
     */
    private <T extends Mob> T findBest(Class<T> type) {
        T best = null;
        int bestAffix = -1;
        float bestHealth = -1f;

        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (!type.isInstance(mob) || !mob.isAlive()) {
                continue;
            }

            int affix = championCount(mob);
            float health = mob.HP / (float) mob.HT;

            if (affix > bestAffix
                    || (affix == bestAffix && health > bestHealth)) {
                bestAffix = affix;
                bestHealth = health;
                best = type.cast(mob);
            }
        }
        return best;
    }

    private <T extends Mob> T findAny(Class<T> type) {
        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (type.isInstance(mob) && mob.isAlive()) {
                return type.cast(mob);
            }
        }
        return null;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void copyChampions(Mob from, Mob to) {
        for (ChampionEnemy ce : from.buffs(ChampionEnemy.class)) {
            Buff.affect(to, (Class) ce.getClass());
        }
    }

    private void removeMob(Mob mob) {
        if (mob.sprite != null) {
            mob.sprite.killAndErase();
        }
        Dungeon.level.mobs.remove(mob);
        Actor.remove(mob);
    }

    private void evolveToHunter(NecroWarrior old) {
        int cell = old.pos;
        NecroHunter hunter = new NecroHunter();
        hunter.pos = cell;
        hunter.state = hunter.HUNTING;
        copyChampions(old, hunter);
        removeMob(old);
        GameScene.add(hunter);
        Dungeon.level.occupyCell(hunter);
        evolutionEffect(cell, 0xBFF7F2, 10);
    }

    private void evolveWispToWarrior(Wisp old) {
        int cell = old.pos;
        NecroWarrior warrior = new NecroWarrior();
        warrior.pos = cell;
        warrior.state = warrior.HUNTING;
        copyChampions(old, warrior);
        removeMob(old);
        GameScene.add(warrior);
        Dungeon.level.occupyCell(warrior);
        evolutionEffect(cell, 0xBFF7F2, 10);
    }

    private void evolveToWraith(NecroHunter old) {
        int cell = old.pos;
        BlazingWraith wraith = new BlazingWraith();
        wraith.pos = cell;
        wraith.state = wraith.HUNTING;
        copyChampions(old, wraith);
        removeMob(old);
        GameScene.add(wraith);
        Dungeon.level.occupyCell(wraith);

        // 炽烈亡魂的转化更醒目
        evolutionEffect(cell, 0x37E3D0, 20);
        Camera.main.shake(0.6f, 2f);

        // 每当炽烈亡魂成功出现在场上，白鹭防御永久 +5
        drBonus += 5;
    }

    private void summonWarrior() {
        int cell = findSummonCell();
        if (cell < 0) {
            return;
        }

        NecroWarrior warrior = new NecroWarrior();
        warrior.pos = cell;
        warrior.state = warrior.HUNTING;
        GameScene.add(warrior);
        Dungeon.level.occupyCell(warrior);
        evolutionEffect(cell, 0x37E3D0, 8);
    }

    /** 进化/召唤共用的爆发效果。 */
    private void evolutionEffect(int cell, int color, int count) {
        CellEmitter.get(cell).burst(Speck.factory(Speck.LIGHT), count);
        CellEmitter.get(cell).burst(Speck.factory(Speck.STAR), Math.max(4, count / 2));
        Splash.at(cell, color, Math.max(4, count / 3));
        Camera.main.shake(0.35f, 1.2f);
        Sample.INSTANCE.play(Assets.Sounds.CHARMS);
    }

    private int findSummonCell() {
        for (int r = 1; r <= 6; r++) {
            ArrayList<Integer> cells = new ArrayList<>();
            for (int cell = 0; cell < Dungeon.level.length(); cell++) {
                if (cell == pos || Dungeon.level.distance(pos, cell) != r) {
                    continue;
                }
                if (Dungeon.level.solid[cell] || !Dungeon.level.passable[cell]) {
                    continue;
                }
                if (Actor.findChar(cell) != null) {
                    continue;
                }
                cells.add(cell);
            }
            if (!cells.isEmpty()) {
                return Random.element(cells);
            }
        }
        return -1;
    }

    /* ===== 主动3：黎明颠倒之辉 ===== */

    private boolean startDawn(boolean fromRepulse, boolean forceTriple) {
        boolean hadFriendly = hasFriendlyDawnTarget();
        Char target = chooseDawnTarget();

        // 没有可被选中的友方单位时，额外召唤一个死灵勇士；
        // 这个召唤与对玩家的吸取施法可以同时发生。
        if (!hadFriendly) {
            summonWarrior();
        }

        if (target == null) {
            if (!fromRepulse) {
                Buff.affect(this, DawnCooldown.class, DawnCooldown.DURATION);
            }
            return false;
        }

        if (!fromRepulse) {
            yell(Messages.get(this, "yell_dawn"));
        }

        if (target == Dungeon.hero) {
            // 第一次三圣祝福之礼只施法，不与玩家换位；之后恢复换位
            if (firstTripleDone) {
                if (!swapWithHero((Hero) target)) {
                    if (!fromRepulse) {
                        Buff.affect(this, DawnCooldown.class, DawnCooldown.DURATION);
                    }
                    return false;
                }
            }
            spawnTripleBlessing();

            casting = true;
            castType = Cast.DAWN;
            castTurns = 2;
            castTargetId = target.id();
            castLinkedTriple = true;

            // 施法开始也生成一轮纯白之花
            spawnFlowers(2 + Random.Int(4));

            if (sprite instanceof EgretSprite) {
                ((EgretSprite) sprite).castStart();
            }
        } else {
            // 非玩家目标：不施法，直接吸取 50 点生命
            drainLife(target, 50);
            if (forceTriple) {
                spawnTripleBlessing();
                holyBallTurns = 2;
            }
        }

        if (!fromRepulse) {
            Buff.affect(this, DawnCooldown.class, DawnCooldown.DURATION);
        }
        return true;
    }

    /** 是否存在可被黎明选中的友方单位（排除玩家）。 */
    private boolean hasFriendlyDawnTarget() {
        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (mob == this || !mob.isAlive() || mob.pos < 0) {
                continue;
            }
            if (mob.alignment != alignment) {
                continue;
            }
            if (mob.HP < 50 || mob.isInvulnerable(getClass())) {
                continue;
            }
            return true;
        }
        return false;
    }

    /**
     * 与玩家瞬间交换位置。
     *
     * <p>采用和 {@link Char#interact(Char)} 相同的原子换位：先同时写入双方的 pos，
     * 再刷新精灵与格子效果，避免原先“白鹭→临时格→玩家→白鹭”的分步传送在
     * occupyCell、陷阱或推送等中间阶段失败，导致换位未完成、白鹭和玩家叠在同一格。</p>
     */
    private boolean swapWithHero(Hero hero) {
        if (hero == null || !hero.isAlive() || !isAlive()) {
            return false;
        }

        int heroPos = hero.pos;
        int egretPos = pos;

        // 已经重叠（异常状态/旧存档）：先把白鹭挪开，本次换位按失败处理
        if (heroPos == egretPos) {
            separateFromHero();
            return false;
        }

        // 双方当前位置必须都是可落脚格；直接交换不再需要额外的临时中转格
        if (!isWalkableSwapCell(heroPos) || !isWalkableSwapCell(egretPos)) {
            return false;
        }

        // 目标格上应当只站着交换的双方
        Char onHeroPos = Actor.findChar(heroPos);
        if (onHeroPos != null && onHeroPos != hero) {
            return false;
        }
        Char onEgretPos = Actor.findChar(egretPos);
        if (onEgretPos != null && onEgretPos != this) {
            return false;
        }

        // 取消双方尚未播放的击退：抵抗敌厄之拒会先把玩家推走，但紧接着就要换位；
        // 不清掉会留下按旧位置播放的 Pushing，精灵会从白鹭的新格子“飞出去”再弹回。
        Pushing.cancelPendingForChar(hero);
        Pushing.cancelPendingForChar(this);

        // 原子换位：先同时写入双方位置，保证 occupyCell 等逻辑不会看到两人处于同一格
        pos = heroPos;
        hero.pos = egretPos;

        ScrollOfTeleportation.appear(this, heroPos);
        ScrollOfTeleportation.appear(hero, egretPos);

        Buff.detach(this, Roots.class);
        Buff.detach(hero, Roots.class);
        Dungeon.observe();
        GameScene.updateFog();

        // 换位落点触发的陷阱/坠落等极端情况可能把某一方再次送回另一方的格子：
        // 检测到重叠就立刻分开并放弃本次施法
        if (pos == hero.pos) {
            separateFromHero();
            return false;
        }
        return true;
    }

    private boolean isWalkableSwapCell(int cell) {
        return cell >= 0 && cell < Dungeon.level.length()
                && (Dungeon.level.passable[cell] || Dungeon.level.avoid[cell]);
    }

    /** 把与玩家重叠的白鹭挪到附近的可通行空格，避免双方继续叠在同一格。 */
    private void separateFromHero() {
        int cell = nearestFreeCell(pos);
        if (cell < 0 || cell == pos) {
            return;
        }
        ScrollOfTeleportation.appear(this, cell);
        Buff.detach(this, Roots.class);
        Dungeon.observe();
        GameScene.updateFog();
    }

    private Char chooseDawnTarget() {
        Char best = null;
        float bestPercent = -1f;

        Hero hero = Dungeon.hero;
        if (hero != null && hero.isAlive() && hero.HP >= 50
                && !hero.isInvulnerable(getClass())) {
            best = hero;
            bestPercent = hero.HP / (float) hero.HT;
        }

        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (mob == this || !mob.isAlive() || mob.pos < 0) {
                continue;
            }
            if (mob.alignment == Alignment.NEUTRAL || mob.HP < 50) {
                continue;
            }
            if (mob.isInvulnerable(getClass())) {
                continue;
            }
            float percent = mob.HP / (float) mob.HT;
            if (percent > bestPercent) {
                bestPercent = percent;
                best = mob;
            }
        }
        return best;
    }

    private void advanceCasting() {
        if (!casting) {
            return;
        }
        castTurns--;
        spawnFlowers(2 + Random.Int(4));
        if (castTurns <= 0) {
            completeCast();
        }
    }

    private void completeCast() {
        Cast finished = castType;
        int targetId = castTargetId;
        boolean linkedTriple = castLinkedTriple;

        resetCasting();
        clearHolyBalls();

        if (finished == Cast.DAWN) {
            Actor a = Actor.findById(targetId);
            if (a instanceof Char && ((Char) a).isAlive()) {
                drainLife((Char) a, 50);
            }
        } else if (finished == Cast.MARRIAGE_ASCEND) {
            Ascend();
            if (linkedTriple) {
                spawnTripleBlessing();
                holyBallTurns = 2;
            }
        }

        // 施法结束也生成一轮纯白之花
        spawnFlowers(2 + Random.Int(4));

        if (sprite instanceof EgretSprite) {
            ((EgretSprite) sprite).castSuccess();
        }
    }

    private void resetCasting() {
        casting = false;
        castType = Cast.NONE;
        castTurns = 0;
        castTargetId = -1;
        castLinkedTriple = false;
    }

    private void interruptCast() {
        if (!casting) {
            return;
        }
        resetCasting();
        clearHolyBalls();
        spawnFlowers(2 + Random.Int(4));
        if (sprite instanceof EgretSprite) {
            ((EgretSprite) sprite).castFail();
        }
        damage(Math.max(1, Math.round(HT * 0.03f)), this, DamageType.REAL);
    }

    private void drainLife(Char target, int amount) {
        int before = target.HP;
        target.damage(amount, this, DamageType.REAL);
        int dealt = Math.max(0, before - target.HP);
        if (dealt > 0) {
            restoreLife(dealt);
        }
    }

    public void gainShield(int amount) {
        if (amount <= 0) {
            return;
        }
        Barrier barrier = Buff.affect(this, Barrier.class);
        barrier.incShield(amount);
    }

    private void spawnFlowers(int count) {
        // 每次触发固定生成 2~5 朵，不限制场上总数
        for (int i = 0; i < count; i++) {
            int cell = randomFlowerCell();
            if (cell >= 0) {
                WhiteFlower.plant(cell);
            }
        }
    }

    private int randomFlowerCell() {
        int length = Dungeon.level.length();
        for (int i = 0; i < 24; i++) {
            int cell = Random.Int(length);
            if (!Dungeon.level.solid[cell] && Dungeon.level.passable[cell]) {
                return cell;
            }
        }
        return -1;
    }

    private void clearFlowers() {
        WhiteFlower flowers = (WhiteFlower) Dungeon.level.blobs.get(WhiteFlower.class);
        if (flowers != null) {
            flowers.fullyClear();
            Dungeon.level.blobs.remove(WhiteFlower.class);
            Actor.remove(flowers);
        }
        WhiteFlowerWarning.clearAll();
    }

    private void spawnGrudgeWisp() {
        int cell = findSummonCell();
        if (cell < 0) {
            return;
        }
        Wraith wraith = Wraith.spawnAt(cell);
        if (wraith != null) {
            wraith.state = wraith.HUNTING;
        }
    }

    /* ===== 被动3：三圣祝福之礼 ===== */

    private void spawnTripleBlessing() {
        clearHolyBalls();
        ballsRemaining = 0;
        for (int i = 0; i < ballBroken.length; i++) {
            ballBroken[i] = false;
        }

        int[] cells = {HOLY_BALL_TOP, HOLY_BALL_LEFT, HOLY_BALL_RIGHT};
        int[] colors = {HolyBall.RED, HolyBall.BLUE, HolyBall.GREEN};

        // 绝命头目：坐标固定，颜色随机抽取
        if (STRONGER_BOSSES_ENABLED
                && Dungeon.isChallenged(Challenges.STRONGER_BOSSES)) {
            for (int i = colors.length - 1; i > 0; i--) {
                int j = Random.Int(i + 1);
                int tmp = colors[i];
                colors[i] = colors[j];
                colors[j] = tmp;
            }
        }

        int redBallCell = -1;
        for (int i = 0; i < cells.length; i++) {
            int cell = nearestFreeCell(cells[i]);
            if (cell < 0) {
                continue;
            }

            HolyBall ball = new HolyBall().init(colors[i], this);
            ball.pos = cell;
            GameScene.add(ball);
            Dungeon.level.occupyCell(ball);
            holyBalls.add(ball.id());
            ballsRemaining++;

            if (colors[i] == HolyBall.RED) {
                redBallCell = cell;
            }
        }

        if (ballsRemaining > 0) {
            firstTripleDone = true;
        }

        // 三圣登场时，始终保证玩家位于红球（近战击破球）半径 2 以内
        if (redBallCell >= 0) {
            teleportHeroNearRedBall(redBallCell);
        }

        if (sprite instanceof EgretSprite) {
            ((EgretSprite) sprite).nuptial();
        }
    }

    /**
     * 三圣祝福之礼出现时，把玩家传送到红球（需要近战击破的球）为中心、
     * 半径 2 以内的安全空格。玩家已经在范围内时只取消待处理的击退，不再挪动。
     */
    private void teleportHeroNearRedBall(int redBallCell) {
        Hero hero = Dungeon.hero;
        if (redBallCell < 0 || hero == null || !hero.isAlive()) {
            return;
        }

        // 抵御敌厄之拒可能会先给玩家挂上待处理击退，避免三圣落地后把玩家又推离红球
        Pushing.cancelPendingForChar(hero);

        if (Dungeon.level.distance(hero.pos, redBallCell) <= 2) {
            return;
        }

        // 优先选择与红球相邻的安全空格，其次才选半径 2 的格子
        for (int r = 1; r <= 2; r++) {
            ArrayList<Integer> candidates = new ArrayList<>();
            for (int cell = 0; cell < Dungeon.level.length(); cell++) {
                if (Dungeon.level.distance(redBallCell, cell) != r) {
                    continue;
                }
                if (isValidHeroDestination(cell)) {
                    candidates.add(cell);
                }
            }
            while (!candidates.isEmpty()) {
                int cell = Random.element(candidates);
                candidates.remove(Integer.valueOf(cell));
                if (teleportHeroToCell(hero, cell)) {
                    return;
                }
            }
        }

        // 极小概率下半径 2 内全被堵死：退到红球附近最近的可用格，至少不把玩家留在远处
        int fallback = nearestFreeCell(redBallCell);
        if (fallback >= 0) {
            teleportHeroToCell(hero, fallback);
        }
    }

    private boolean isValidHeroDestination(int cell) {
        return cell >= 0 && cell < Dungeon.level.length()
                && !Dungeon.level.solid[cell]
                && Dungeon.level.passable[cell]
                && !Dungeon.level.avoid[cell]
                && Actor.findChar(cell) == null;
    }

    private boolean teleportHeroToCell(Hero hero, int cell) {
        if (hero == null || !hero.isAlive() || !isValidHeroDestination(cell)) {
            return false;
        }
        if (ScrollOfTeleportation.teleportToLocation(hero, cell)) {
            return true;
        }
        // 极端情况下可达性检查失败也强制传送，保证三圣位置规则生效
        ScrollOfTeleportation.appear(hero, cell);
        Buff.detach(hero, Roots.class);
        Dungeon.observe();
        GameScene.updateFog();
        return true;
    }

    /** 三圣球的固定坐标：上、左、右。 */
    private static final int HOLY_BALL_TOP = 387;
    private static final int HOLY_BALL_LEFT = 607;
    private static final int HOLY_BALL_RIGHT = 617;

    /** 供圣光球显示当前施法剩余回合。 */
    public int castTurns() {
        return castTurns;
    }

    public void onHolyBallBroken(int colorType) {
        if (colorType < 0 || colorType >= ballBroken.length || ballBroken[colorType]) {
            return;
        }
        ballBroken[colorType] = true;
        ballsRemaining--;

        // 每打破一个球都会延长当前施法 2 回合；
        // 非施法的三圣球召出路径则延长圣光球存续回合（holyBallTurns）。
        if (casting) {
            castTurns += HOLY_BALL_BREAK_EXTEND;
        } else if (holyBallTurns > 0) {
            holyBallTurns += HOLY_BALL_BREAK_EXTEND;
        }

        if (ballsRemaining <= 0) {
            // 三个球均被对应方式打破：5% 真实伤害 + 6 回合禁疗 + 打断所有技能 + 内部麻痹 3 回合
            holyBallTurns = 0;
            // 先标记三圣麻痹，避免本次自伤 / interruptCast 触发麻痹反击
            paralysisTurns = Math.max(paralysisTurns, TRIPLE_PARALYSIS_TURNS);
            tripleParalysis = true;
            paralysisFreeTurns = 0;
            actionLock = 0;
            syncTripleParalysisBuff();
            Buff.affect(this, HealBlock.class, TRIPLE_HEAL_BLOCK_TURNS);
            damage(Math.max(1, Math.round(HT * 0.05f)), this, DamageType.REAL);
            interruptCast();
            yell(Messages.get(this, "yell_triple_break"));
            if (sprite instanceof EgretSprite) {
                ((EgretSprite) sprite).castParalysis();
            }
        }
    }

    private void clearHolyBalls() {
        for (int id : holyBalls) {
            Actor a = Actor.findById(id);
            if (a instanceof HolyBall) {
                ((HolyBall) a).dissolve();
            }
        }
        holyBalls.clear();
        ballsRemaining = 0;
        holyBallTurns = 0;
    }

    private int cellAt(int x, int y) {
        if (x < 0 || y < 0 || x >= Dungeon.level.width() || y >= Dungeon.level.height()) {
            return -1;
        }
        return x + y * Dungeon.level.width();
    }

    private int nearestFreeCell(int cell) {
        if (isFreeCell(cell)) {
            return cell;
        }
        for (int r = 1; r <= 6; r++) {
            ArrayList<Integer> ring = new ArrayList<>();
            for (int c = 0; c < Dungeon.level.length(); c++) {
                if (Dungeon.level.distance(cell, c) != r) {
                    continue;
                }
                if (isFreeCell(c)) {
                    ring.add(c);
                }
            }
            if (!ring.isEmpty()) {
                return Random.element(ring);
            }
        }
        return -1;
    }

    private boolean isFreeCell(int cell) {
        if (cell < 0 || cell >= Dungeon.level.length()) {
            return false;
        }
        if (Dungeon.level.solid[cell] || !Dungeon.level.passable[cell]) {
            return false;
        }
        return Actor.findChar(cell) == null;
    }

    private static final String DR_BONUS = "dr_bonus";
    private static final String HOLY_BALL_TURNS = "holy_ball_turns";
    private static final String ENDING_PENDING = "egret_ending_pending";
    private static final String ENDING_DECISION = "egret_ending_decision";
    private static final String ENDING_READY = "egret_ending_ready";
    private static final String ENDING_RESOLVED = "egret_ending_resolved";
    private static final String CASTING = "egret_casting";
    private static final String CAST_TYPE = "egret_cast_type";
    private static final String CAST_TURNS = "egret_cast_turns";
    private static final String CAST_TARGET_ID = "egret_cast_target_id";
    private static final String CAST_LINKED_TRIPLE = "egret_cast_linked_triple";
    private static final String PARALYSIS_TURNS = "egret_paralysis_turns";
    private static final String TRIPLE_PARALYSIS = "egret_triple_paralysis";
    private static final String PARALYSIS_TENACITY = "egret_paralysis_tenacity";
    private static final String PARALYSIS_FREE_TURNS = "egret_paralysis_free_turns";
    private static final String FIRST_TRIPLE_DONE = "egret_first_triple_done";
    private static final String BALL_BROKEN_MASK = "egret_ball_broken_mask";
    private static final String BALLS_REMAINING = "egret_balls_remaining";
    private static final String HOLY_BALL_IDS = "egret_holy_ball_ids";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(DR_BONUS, drBonus);
        bundle.put(HOLY_BALL_TURNS, holyBallTurns);
        bundle.put(ENDING_PENDING, endingPending);
        bundle.put(ENDING_DECISION, endingDecision);
        bundle.put(ENDING_READY, endingReady);
        bundle.put(ENDING_RESOLVED, endingResolved);
        // 施法/三圣球状态：中途退出菜单读档后仍需保留当前施法回合与球击破进度
        bundle.put(CASTING, casting);
        bundle.put(CAST_TYPE, castType.name());
        bundle.put(CAST_TURNS, castTurns);
        bundle.put(CAST_TARGET_ID, castTargetId);
        bundle.put(CAST_LINKED_TRIPLE, castLinkedTriple);
        bundle.put(PARALYSIS_TURNS, paralysisTurns);
        bundle.put(TRIPLE_PARALYSIS, tripleParalysis);
        bundle.put(PARALYSIS_TENACITY, paralysisTenacity);
        bundle.put(PARALYSIS_FREE_TURNS, paralysisFreeTurns);
        bundle.put(FIRST_TRIPLE_DONE, firstTripleDone);
        int brokenMask = 0;
        for (int i = 0; i < ballBroken.length; i++) {
            if (ballBroken[i]) {
                brokenMask |= (1 << i);
            }
        }
        bundle.put(BALL_BROKEN_MASK, brokenMask);
        bundle.put(BALLS_REMAINING, ballsRemaining);
        int[] holyIds = new int[holyBalls.size()];
        int hi = 0;
        for (Integer id : holyBalls) {
            holyIds[hi++] = id;
        }
        bundle.put(HOLY_BALL_IDS, holyIds);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        drBonus = bundle.getInt(DR_BONUS);
        if (bundle.contains(HOLY_BALL_TURNS)) {
            holyBallTurns = bundle.getInt(HOLY_BALL_TURNS);
        }
        endingPending = bundle.contains(ENDING_PENDING) && bundle.getBoolean(ENDING_PENDING);
        endingDecision = bundle.contains(ENDING_DECISION) ? bundle.getInt(ENDING_DECISION) : ENDING_NONE;
        endingReady = bundle.contains(ENDING_READY) && bundle.getBoolean(ENDING_READY);
        endingResolved = bundle.contains(ENDING_RESOLVED) && bundle.getBoolean(ENDING_RESOLVED);
        endingDialogShown = false;
        endingCause = null;
        casting = bundle.contains(CASTING) && bundle.getBoolean(CASTING);
        castType = Cast.NONE;
        if (bundle.contains(CAST_TYPE)) {
            try {
                castType = Cast.valueOf(bundle.getString(CAST_TYPE));
            } catch (Exception ignored) {
                castType = Cast.NONE;
            }
        }
        castTurns = bundle.contains(CAST_TURNS) ? bundle.getInt(CAST_TURNS) : 0;
        castTargetId = bundle.contains(CAST_TARGET_ID) ? bundle.getInt(CAST_TARGET_ID) : -1;
        castLinkedTriple = bundle.contains(CAST_LINKED_TRIPLE) && bundle.getBoolean(CAST_LINKED_TRIPLE);
        paralysisTurns = bundle.contains(PARALYSIS_TURNS) ? bundle.getInt(PARALYSIS_TURNS) : 0;
        tripleParalysis = bundle.contains(TRIPLE_PARALYSIS)
                ? bundle.getBoolean(TRIPLE_PARALYSIS) : paralysisTurns > 0;
        paralysisTenacity = bundle.contains(PARALYSIS_TENACITY)
                ? bundle.getInt(PARALYSIS_TENACITY) : 0;
        paralysisFreeTurns = bundle.contains(PARALYSIS_FREE_TURNS)
                ? bundle.getInt(PARALYSIS_FREE_TURNS) : 0;
        firstTripleDone = bundle.contains(FIRST_TRIPLE_DONE)
                && bundle.getBoolean(FIRST_TRIPLE_DONE);
        int brokenMask = bundle.contains(BALL_BROKEN_MASK) ? bundle.getInt(BALL_BROKEN_MASK) : 0;
        for (int i = 0; i < ballBroken.length; i++) {
            ballBroken[i] = (brokenMask & (1 << i)) != 0;
        }
        // 圣光球是独立 Mob。读档时 Dungeon.level 仍为 null，不能再依赖它来扫描重建，
        // 因此优先使用存档中的球 id 与剩余数；旧档才退回扫描关卡。
        holyBalls.clear();
        if (bundle.contains(HOLY_BALL_IDS)) {
            for (int id : bundle.getIntArray(HOLY_BALL_IDS)) {
                holyBalls.add(id);
            }
            ballsRemaining = bundle.contains(BALLS_REMAINING)
                    ? bundle.getInt(BALLS_REMAINING) : holyBalls.size();
        } else if (Dungeon.level != null) {
            for (Mob mob : Dungeon.level.mobs) {
                if (mob instanceof HolyBall && mob.isAlive()) {
                    holyBalls.add(mob.id());
                    ballsRemaining++;
                }
            }
        }
        if (endingPending) {
            // 读档回到“血条已空、尚未选择结局”的状态：重新弹出选择框
            Game.runOnRenderThread(this::showEndingChoice);
        } else if (endingDecision == ENDING_WAIT && !endingReady && !endingResolved) {
            // 读档回到“剧情页尚未关闭”的状态：恢复剧情页，关闭后白鹭再消失
            Game.runOnRenderThread(this::showEndingLore);
        }

    }

    /** 三圣全破后的禁疗：显示剩余回合，期间白鹭无法回复生命。 */
    public static class HealBlock extends FlavourBuff {

        {
            type = buffType.NEGATIVE;
        }

        @Override
        public int icon() {
            return BuffIndicator.HEALING;
        }

        @Override
        public void tintIcon(Image icon) {
            icon.hardlight(0xFF5555);
        }

        @Override
        public float iconFadePercent() {
            return Math.max(0f, (TRIPLE_HEAL_BLOCK_TURNS - cooldown()) / (float) TRIPLE_HEAL_BLOCK_TURNS);
        }

        @Override
        public String iconTextDisplay() {
            return Integer.toString(Math.max(0, (int) Math.ceil(cooldown())));
        }

        @Override
        public String desc() {
            return Messages.get(this, "desc", Math.max(0, (int) Math.ceil(cooldown())));
        }
    }

    /** 额外麻痹韧性：仅负责显示，层数仍由 Egret.paralysisTenacity 管理。 */
    public static class ParalysisTenacity extends Buff {

        {
            type = buffType.POSITIVE;
        }

        private int stacks() {
            return target instanceof Egret ? ((Egret) target).paralysisTenacity : 0;
        }

        @Override
        public int icon() {
            return BuffIndicator.BARKSKIN;
        }

        @Override
        public void tintIcon(Image icon) {
            icon.hardlight(0x37E3D0);
        }

        @Override
        public String iconTextDisplay() {
            int stacks = stacks();
            return stacks > 0 ? (stacks * 10) + "%" : "";
        }

        @Override
        public String desc() {
            return Messages.get(this, "desc", stacks() * 10);
        }
    }

    /** 三圣麻痹：仅负责显示，剩余回合仍由 Egret.paralysisTurns 管理。 */
    public static class TripleParalysis extends Buff {

        {
            type = buffType.NEGATIVE;
        }

        private int turns() {
            return target instanceof Egret ? ((Egret) target).paralysisTurns : 0;
        }

        @Override
        public int icon() {
            return BuffIndicator.PARALYSIS;
        }

        @Override
        public void tintIcon(Image icon) {
            icon.hardlight(0xC8A8FF);
        }

        @Override
        public String iconTextDisplay() {
            return Integer.toString(Math.max(0, turns()));
        }

        @Override
        public String desc() {
            return Messages.get(this, "desc", turns());
        }
    }

    /** 抵抗敌厄之拒的冷却：只计时，不显示 icon。 */
    public static class RepulseCooldown extends FlavourBuff {

        {
            type = buffType.POSITIVE;
        }

        public static final float DURATION = 8f;

        @Override
        public int icon() {
            return BuffIndicator.TIME;
        }

        @Override
        public void tintIcon(Image icon) {
            icon.hardlight(0xFF5555);
        }

        @Override
        public float iconFadePercent() {
            return Math.max(0, (DURATION - visualcooldown()) / DURATION);
        }
    }

    /** 纯白擢升之赐的冷却：只计时，不显示 icon。 */
    public static class AscendCooldown extends FlavourBuff {

        {
            type = buffType.POSITIVE;
        }

        public static final float DURATION = 5f;

        @Override
        public int icon() {
            return BuffIndicator.TIME;
        }

        @Override
        public void tintIcon(Image icon) {
            icon.hardlight(0xFFFFFF);
        }

        @Override
        public float iconFadePercent() {
            return Math.max(0, (DURATION - visualcooldown()) / DURATION);
        }
    }

    /** 黎明颠倒之辉的冷却：只计时，不显示 icon。 */
    public static class DawnCooldown extends FlavourBuff {

        {
            type = buffType.POSITIVE;
        }

        public static final float DURATION = 8f;

        @Override
        public int icon() {
            return BuffIndicator.TIME;
        }

        @Override
        public void tintIcon(Image icon) {
            icon.hardlight(0x37E3D0);
        }

        @Override
        public float iconFadePercent() {
            return Math.max(0, (DURATION - visualcooldown()) / DURATION);
        }
    }

    /** 麻痹反击独立冷却：只计时，不显示 icon。 */
    public static class ParalysisRepulseCooldown extends FlavourBuff {

        {
            type = buffType.POSITIVE;
        }

        public static final float DURATION = 8f;

        @Override
        public int icon() {
            return BuffIndicator.TIME;
        }

        @Override
        public void tintIcon(Image icon) {
            icon.hardlight(0xAA66FF);
        }

        @Override
        public float iconFadePercent() {
            return Math.max(0, (DURATION - visualcooldown()) / DURATION);
        }
    }
}
