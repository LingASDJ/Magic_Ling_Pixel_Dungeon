package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.tumulus;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Boss;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.AlcoholGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CursedDiedBlos;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.DeathBreath;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.DiedBlackGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SmokeScreen;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StenchGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Doom;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ElementalBuff.BaseBuff.DeathBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FrostBite;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HalomethaneBurning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HellBurning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Inebriation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Revealed;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SoulMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Venom;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.custom.buffs.AbsoluteBlindness;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.timing.VirtualActor;
import com.shatteredpixel.shatteredpixeldungeon.effects.BzmdrHuangquanFx;
import com.shatteredpixel.shatteredpixeldungeon.effects.BzmdrLastGiftClockFx;
import com.shatteredpixel.shatteredpixeldungeon.effects.BzmdrPhaseTwoFx;
import com.shatteredpixel.shatteredpixeldungeon.effects.BzmdrSkillFx;
import com.shatteredpixel.shatteredpixeldungeon.effects.ColorTargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.MIME;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.UnlessFlower;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlameX;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.BlizzardBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.CausticBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.InfernalBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.ShockingBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.tomb.AbyssBzmdrBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BZMDRBossSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndResurrect;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;

/**
 * 隐藏 Boss：Bzmdr。
 *
 * <p>基础战斗数值：生命 500000，攻击 72~108，防御 36~72，精准 50，闪避 50，移动速度 2。
 * <p>素材：{@code sprites/tumulus/boss/bzmdr_boss.png}（帧 43x29，共 108 帧），
 * 动画分段与播放接口见 {@link BZMDRBossSprite}。
 *
 * <p>阶段：一阶段 500000~498000，二阶段 498000~495000，495000 触发临终礼物并锁血。
 * 一/二阶段只使用各自阶段的技能；二阶段获得“平衡”并免疫全部非伤害性 debuff。
 *
 * <p>本轮为框架实现：技能逻辑、冷却、预警、伤害类型与阶段切换已接入；
 * 预警提示暂用 {@link ColorTargetedCell} 色块与屏幕闪烁，专属着色器/特效/音效后续替换。
 * 技能动画槽位为占位映射（如环形斩击暂用十方斩动画、范围震荡/末日结算暂用气爆斩动画），
 * 待正式动画对应关系确定后替换。
 * 设计里未给出的数值做了合理缺省，均在对应常量处注释（如末日/祸不单行/劲爆开头杀伤害、
 * 碧落黄泉内外圈半径、安全区判定），后续可按策划调整。
 */
public class BZMDR extends Boss {

    // ====================== 基础数值 ======================
    private static final float ATTACK_MIN = 72f;       // 最小攻击
    private static final float ATTACK_MAX = 108f;      // 最大攻击
    private static final int ACCURACY = 50;            // 精准
    private static final int EVASION = 50;             // 闪避
    private static final int HEALTH = 500000;          // 基础生命值
    private static final int ARMOR_MIN = 36;           // 最小防御
    private static final int ARMOR_MAX = 72;           // 最大防御
    private static final float MOVE_SPEED = 2f;        // 移动速度（行动速度倍率，1 为标准速度）

    // ====================== 阶段阈值 ======================
    // 限伤：单次受到的任何伤害最高 325，超过部分不计入
    private static final int MAX_DAMAGE_PER_HIT = 325;
    private static final int PHASE_TWO_HP = 498000;    // 进入二阶段
    private static final int PHASE_TWO_CELL = 212;     // 旧二阶段闪现格；现在优先地图正中心，仅在极端不可用时兜底
    private static final int HUANGQUAN_HP = 496000;    // 碧落黄泉触发（二阶段且低于该值）
    private static final int LAST_GIFT_HP = 495000;    // 临终礼物触发并锁血
    private static final int FINAL_LOCK_HEAL = 1000;   // 最终审判结束后回复生命

    // ====================== 全局：死亡气息 ======================
    private static final int DEATH_BREATH_PER_LOSS = 200; // 每损失 200 生命生成 1 格死亡气息

    // ====================== 技能数值 ======================
    // 1.2 十方斩
    private static final int TEN_SLASH_MIN = 72;
    private static final int TEN_SLASH_MAX = 144;
    private static final int TEN_SLASH_CD = 8;
    // 1.1 闪现
    private static final int FLASH_CD = 8;
    // 1.4 剑气
    private static final int SWORD_QI_DAMAGE = 72;
    private static final int SWORD_QI_CD = 3;
    private static final int SWORD_QI_LEN = 6;
    // 2.0 劲爆开头杀
    private static final int INTRO_KNOCKBACK = 10;
    private static final int INTRO_WARN_TURNS = 5;
    private static final int INTRO_SLAM_DAMAGE = 108;  // 设计未给“范围震荡”伤害，框架暂定 108 法术
    private static final int INTRO_PARALYSIS = 5;
    // 2.2 气爆斩
    private static final int QI_BURST_DAMAGE = 108;
    private static final int QI_BURST_CD = 6;
    private static final int QI_BURST_WARN = 2;
    // 2.3 流星
    private static final int METEOR_DELAY = 2;
    private static final int METEOR_DEATH_REDUCE = 15;
    // 2.4 投掷
    private static final int THROW_CD = 15;
    private static final int THROW_SELF_DAMAGE = 30;   // 药剂波及 Boss 时的占位自伤（框架数值）
    // 2.5 碧落黄泉
    private static final int HUANGQUAN_INNER_RADIUS = 2;  // 内圈半径（设计未给，暂定）
    private static final int HUANGQUAN_OUTER_MIN = 3;
    private static final int HUANGQUAN_OUTER_MAX = 5;
    private static final int HUANGQUAN_BLIND_TURNS = 6;
    private static final int HUANGQUAN_DEATH_DAMAGE = 75;
    private static final int BACKLASH_PER_ATTACK = 250;
    // 2.6 上行妖星
    private static final int STAR_DAMAGE = 144;
    private static final int STAR_CD = 20;
    private static final int STAR_VOLLEYS = 5;
    private static final int STAR_RAYS = 5;
    private static final int STAR_RANGE_DEG = 150;
    private static final int STAR_LEN = 8;
    // 2.7 祸不单行
    private static final int AFTERSHOCK_DAMAGE = 108;  // 设计未给“高额伤害”，框架暂定 108 法术
    // 2.8 最终审判
    private static final int JUDGMENT_DAMAGE = 180;
    private static final int JUDGMENT_WARN = 2;
    private static final int LOCK_STRIKE_DAMAGE = 108;
    private static final int LOCK_STRIKE_DEATH_DAMAGE = 20;
    private static final int LOCK_STRIKE_COUNT = 3;
    private static final int LOCK_STRIKE_RADIUS = 2;
    // 2.9 末日
    private static final int DOOMSDAY_DAMAGE = 180;
    private static final int DOOMSDAY_CHARGE = 3;
    // 3.0 临终礼物
    private static final int LAST_GIFT_ROUNDS = 5;
    private static final int LAST_GIFT_WARN = 5;
    private static final float LAST_GIFT_DAMAGE_RATIO = 0.75f;
    private static final float NORMAL_COLOR_TARGET_FADE = 2f; // 普通 ColorTargetCell 的淡出时长
    private static final float LAST_GIFT_TUTORIAL_FADE = 2.5f; // 第 1 轮教学预警淡出：比普通 ColorTarget 长 0.5s
    private static final int SAFE_RADIUS = 4;          // 9x9 区域
    private static final int SAFE_MOVE_TURNS = 5;      // 安全点须在 5 回合预警内可达（按英雄 8 方向步数）
    // 灵视
    private static final int MIND_VISION_INTERVAL = 13;
    private static final int MIND_VISION_TURNS = 4;
    // 连斩
    private static final int CHAIN_RANGE = 1;          // 普攻范围（相邻）

    // ====================== 颜色（仅预警色块） ======================
    private static final int COLOR_DANGER = 0xFF4422;
    private static final int COLOR_WARN = 0xFFAA00;
    private static final int COLOR_QI_BURST = 0x9400D3; // 2.2 气爆斩预警色：深紫 #9400D3
    private static final int COLOR_METEOR = 0x5CFFD0; // 2.3 流星预警色：参考青绿色 #5CFFD0
    private static final int COLOR_LAST_GIFT = Window.TITLE_COLOR; // 3.0 临终礼物预警：冷青蓝色，替代红色
    /** 技能/阶段演出的紫色全屏闪（ARGB 半透明淡紫，与开场紫黑→紫色调一致）。 */
    private static final int COLOR_FLASH_PURPLE = 0x669B6BFF;

    // ====================== 免疫/负面色单 ======================
    // 毒气/酸以外的气体：直接免疫
    private static final Class[] IMMUNE_GASES = {
            ParalyticGas.class, ConfusionGas.class, StenchGas.class, AlcoholGas.class,
            DiedBlackGas.class, CursedDiedBlos.class, SmokeScreen.class
    };
    // 伤害性 debuff（二阶段不免疫它们，保证 Boss 仍会吃到火/毒/酸/流血类伤害）
    private static final Class[] DAMAGE_DEBUFFS = {
            Bleeding.class, Poison.class, Burning.class, Corrosion.class,
            HalomethaneBurning.class, HellBurning.class, Ooze.class, FrostBite.class, Venom.class
    };
    // 非伤害性 debuff（二阶段全部免疫；一阶段在其自然结束后获得对应免疫）
    private static final Class[] NON_DAMAGE_DEBUFFS = {
            Paralysis.class, Blindness.class, Weakness.class, Vulnerable.class, Cripple.class,
            Dread.class, Terror.class, Charm.class, Hex.class, Sleep.class, MagicalSleep.class,
            Vertigo.class, Inebriation.class, Doom.class, Revealed.class, SoulMark.class,
            Chill.class, Frost.class
    };

    // ====================== 阶段/战斗状态 ======================
    private enum Action { NONE, TEN_SLASH, SWORD_QI, QI_BURST, INTRO, HUANGQUAN, STAR, DOOMSDAY, LAST_GIFT }

    private Action action = Action.NONE;
    private int actionTurns = 0;
    private boolean throwStartedThisTurn = false;
    private int battleTurn = 0;

    private boolean phaseTwo = false;
    private boolean introDone = false;      // 2.0 劲爆开头杀是否结束
    // 首次攻击前血条只显示 500000/500000 吓玩家（不锁血，实际伤害仍正常结算）；首次攻击结算后显示真实血量
    private boolean firstAttackDone = false;
    private boolean huangquanUsed = false;  // 2.5 全局仅一次
    private boolean huangquanActive = false;
    private boolean lastGiftStarted = false; // 3.0 临终礼物
    private BzmdrLastGiftClockFx lastGiftClockFx = null; // 3.0 全地图倒计时时钟
    private BzmdrHuangquanFx huangquanFx = null; // 2.5 碧落黄泉双层警告环
    private boolean backlash = false;       // 2.5 外圈：死气反噬（每次攻击后 -250 生命）
    private boolean untargetable = false;   // 2.8 不可选中

    private int totalLoss = 0;              // 累计损失生命（死亡气息按累计损失生成）
    private int spawnedBreath = 0;          // 已生成死亡气息格数

    // 冷却
    // 技能冷却改为 Buff 显示（FlashCooldown / TenSlashCooldown / ...，详见类末尾），
    // 与白鹭（Egret）的冷却 Buff 风格一致；冷却期间在 Boss 血条下方显示时钟图标与剩余回合。

    // 灵视
    private int nextMindVisionTurn = MIND_VISION_INTERVAL;
    private int mindVisionUntil = 0;

    // 连斩
    private boolean inChainSlash = false;

    // 玩家死亡结算（直接 damage 击杀英雄时不会自动 Dungeon.fail，需要显式补一次）
    private boolean deathReported = false;

    // 开场演出中：BZMDR 已登场但保持开战前待机，不行动/不受伤/不索敌/不注册血条
    private boolean introPending = false;

    // 剑气/妖星等扇形、射线技能的瞄准方向（弧度；start 时锁定，结算沿用，避免玩家移动导致预警/爆发方向错位）
    private float skillAim = 0f;

    // 二阶段转换演出中（闪现到 212 → 播放场景内转场特效）：Boss 不行动/无敌、玩家被锁定、镜头聚焦 Boss
    private boolean phaseTwoTransitioning = false;

    // 正式开战提示（震屏 + bossReady）是否已触发：开场血条提前显示后，需等 finishIntro 再触发一次
    private boolean bossReadyAnnounced = false;

    // 平衡
    private int weaponLvl = 0;
    private int armorLvl = 0;

    // 技能临时数据
    private int[] skillCells = null;        // 当前技能/预警范围
    // 1.4 剑气：与预警格一致的实际射线角度/长度（供像素风刀光特效对齐使用）
    private float[] swordQiAngles = null;
    private float[] swordQiLens = null;
    private int[] innerCells = null;
    private int[] outerCells = null;
    private int introCenter = -1;
    private int starHits = 0;               // 本次上行妖星命中玩家的段数
    private float[] starAngles = null;      // 2.6 预警时锁定的 5 条星轨方向
    private float[] starLens = null;        // 2.6 预警时锁定的 5 条星轨长度
    private int[] starWarnCells = null;     // 2.6 本轮预警的星轨格
    private float starAim = 0f;             // 2.6 本轮锁定朝向
    private int doomsdayTurns = 0;
    private int[] doomsdayCells = null;
    private int giftRound = 0;
    private int giftTurns = 0;
    private int safeCell = -1;
    private final ArrayList<ColorTargetedCell> lastGiftWarningCells = new ArrayList<>(); // 3.0 临终礼物预警格（第1轮教学常亮；第2轮起普通ColorTarget自动淡出）
    private int patrolQuadrant = -1;

    // 最终审判锁定
    private boolean finalLockActive = false;
    private int finalStrikeCount = 0;
    private int lockedPos = -1;
    private int finalLockStartTurn = 0;

    // 投掷药剂池（不放回，五种一轮）
    private final ArrayList<Class<? extends Potion>> potionPool = new ArrayList<>();

    // 延迟效果（流星、祸不单行、最终审判 5x5 等）
    private final ArrayList<DelayedAction> pending = new ArrayList<>();

    // debuff 跟踪
    private final HashSet<Class<?>> activeDebuffs = new HashSet<>();
    private int paralysisImmuneAt = -1;

    // ====================== 内部类 ======================
    private static class DelayedAction {
        final int[] cells;
        int turns;
        final int color;
        final Runnable trigger;

        DelayedAction(int[] cells, int turns, int color, Runnable trigger) {
            this.cells = cells;
            this.turns = turns;
            this.color = color;
            this.trigger = trigger;
        }
    }

    // ====================== 初始化 ======================
    {
        initProperty();
        initBaseStatus(ATTACK_MIN, ATTACK_MAX, ACCURACY, EVASION, HEALTH, ARMOR_MIN, ARMOR_MAX);
        // 隐藏 Boss，不给经验（与 LichKing 等特殊 Boss 一致）
        initStatus(0);
        spriteClass = BZMDRBossSprite.class;
        baseSpeed = MOVE_SPEED;
        // 免疫魔法睡眠
        immunities.add(Sleep.class);
        immunities.add(MagicalSleep.class);
        // 免疫毒气/酸以外的气体（ParalyticGas/ConfusionGas/StenchGas/AlcoholGas/DiedBlackGas/
        // CursedDiedBlos/SmokeScreen 等）。ToxicGas（毒气）、CorrosiveGas（酸）、RotGas（腐气）、
        // VenomGas（毒雾）故意不免疫，Boss 会吃到毒气与酸伤害（含 2.4 魔药自伤）。
        for (Class c : IMMUNE_GASES) {
            immunities.add(c);
        }
    }

    // ====================== 基础属性覆写 ======================
    @Override
    public int damageRoll() {
        int dmg = super.damageRoll();
        if (phaseTwo) {
            // 平衡：玩家武器每有 1 级，攻击 +1~1（上下限各 +1）
            dmg += weaponLvl();
        }
        return dmg;
    }

    @Override
    public int drRoll() {
        int dr = super.drRoll();
        if (phaseTwo) {
            // 平衡：玩家护甲每有 1 级，防御 +1~1
            dr += armorLvl();
        }
        return dr;
    }

    @Override
    public float speed() {
        if (phaseTwo && Dungeon.hero != null) {
            // 平衡：移动速度与玩家相同且至少为 1（技能释放不受影响）
            return Math.max(1f, Dungeon.hero.speed());
        }
        return super.speed();
    }

    @Override
    public float attackDelay() {
        if (phaseTwo && Dungeon.hero != null) {
            // 平衡：攻速与玩家相同且至少为 1（玩家 attackDelay 越小攻速越快；1 为标准）
            return Math.min(1f, Math.max(0.05f, Dungeon.hero.attackDelay()));
        }
        return super.attackDelay();
    }

    private int weaponLvl() {
        Hero hero = Dungeon.hero;
        if (hero == null || hero.belongings == null) return 0;
        KindOfWeapon w = hero.belongings.weapon();
        return w == null ? 0 : Math.max(0, w.buffedLvl());
    }

    private int armorLvl() {
        Hero hero = Dungeon.hero;
        if (hero == null || hero.belongings == null) return 0;
        Armor a = hero.belongings.armor();
        return a == null ? 0 : Math.max(0, a.buffedLvl());
    }

    // ====================== 免疫/不可选中 ======================
    @Override
    public boolean isInvulnerable(Class effect) {
        // 开场演出/二阶段转场中无敌：防止误伤或触发阶段
        if (introPending) return true;
        if (phaseTwoTransitioning) return true;
        // 2.8 最终审判锁定期间不可选中（放行自身来源，避免自伤逻辑被拦）
        if (untargetable && effect != BZMDR.class) return true;
        return super.isInvulnerable(effect);
    }

    /**
     * 被施加 debuff 时记录：一阶段在 debuff 结束后获得对应免疫（麻痹改为 8 回合后）；
     * 二阶段直接拒绝全部非伤害性 debuff。
     */
    @Override
    public boolean add(Buff buff) {
        if (buff != null && buff.type == Buff.buffType.NEGATIVE) {
            if (phaseTwo && isNonDamageDebuff(buff.getClass())) {
                return false;
            }
        }
        boolean added = super.add(buff);
        if (added && buff != null && buff.type == Buff.buffType.NEGATIVE) {
            activeDebuffs.add(buff.getClass());
            if (buff instanceof Paralysis) {
                // 麻痹：改为被施加后 8 回合获得免疫
                paralysisImmuneAt = battleTurn + 8;
            }
        }
        return added;
    }

    private static boolean isNonDamageDebuff(Class<?> cls) {
        for (Class d : DAMAGE_DEBUFFS) {
            if (d.isAssignableFrom(cls)) return false;
        }
        return true;
    }

    private void tickDebuffImmunity() {
        HashSet<Class<?>> current = new HashSet<>();
        for (Buff b : buffs()) {
            if (b.type == Buff.buffType.NEGATIVE) current.add(b.getClass());
        }
        for (Class<?> c : new ArrayList<>(activeDebuffs)) {
            if (c == Paralysis.class) continue;
            if (!current.contains(c)) {
                // debuff 自然结束：获得对应免疫（持续至二阶段；二阶段全免）
                immunities.add(c);
                activeDebuffs.remove(c);
            }
        }
        for (Class<?> c : current) {
            activeDebuffs.add(c);
        }
        if (paralysisImmuneAt > 0 && battleTurn >= paralysisImmuneAt) {
            immunities.add(Paralysis.class);
            activeDebuffs.remove(Paralysis.class);
            paralysisImmuneAt = -1;
        }
    }

    // ====================== 灵视 ======================
    private void tickMindVision() {
        Hero hero = Dungeon.hero;
        if (hero == null || !hero.isAlive()) return;
        if (battleTurn >= nextMindVisionTurn) {
            // 获得对玩家的灵视：持续 4 回合（含本回合），此后每 13 回合一次
            mindVisionUntil = battleTurn + MIND_VISION_TURNS - 1;
            nextMindVisionTurn = battleTurn + MIND_VISION_INTERVAL;
        }
        // 灵视期间：无视墙/隐身/潜行，始终把玩家格纳入 Boss 视野
        if (battleTurn <= mindVisionUntil || hero.buff(Revealed.class) != null) {
            fieldOfView[hero.pos] = true;
        }
    }

    /**
     * 灵视期间无视玩家隐身/潜行，不会被偷袭（否则玩家隐身攻击会触发 Mob 的背刺增益与必中）。
     * 非灵视期间仍由 super 按视野/隐身正常判定。
     */
    @Override
    public boolean surprisedBy(Char enemy, boolean attacking) {
        Hero hero = Dungeon.hero;
        if (enemy == hero && enemy != null
                && (battleTurn <= mindVisionUntil || enemy.buff(Revealed.class) != null)) {
            return false;
        }
        return super.surprisedBy(enemy, attacking);
    }

    /** 是否能看到玩家（普通视野，或 13 回合一次的灵视）。 */
    private boolean canSeeHero() {
        Hero hero = Dungeon.hero;
        if (hero == null || !hero.isAlive()) return false;
        if (battleTurn <= mindVisionUntil) return true;
        if (hero.buff(Revealed.class) != null) return true;
        return fieldOfView != null && hero.pos >= 0 && hero.pos < fieldOfView.length
                && fieldOfView[hero.pos] && hero.invisible <= 0;
    }

    // ====================== 伤害与连斩 ======================
    @Override
    public boolean attack(Char enemy, float dmgMulti, float dmgBonus, float accMulti, DamageType type) {
        // 玩家已死亡/GameOver：不再对尸体进行任何普攻/连斩结算
        if (heroDead()) return false;
        markFirstAttack();
        // 二阶段：所有伤害有 50% 概率变为真实伤害
        if (phaseTwo && Random.Float() < 0.5f) {
            type = DamageType.REAL;
        }
        boolean hit = super.attack(enemy, dmgMulti, dmgBonus, accMulti, type);
        if (hit && enemy != null && enemy.isAlive()) {
            // 1.3 连斩：一阶段任何伤害命中后追加一次普攻（连斩不触发连斩）
            tryChainSlash(enemy);
            // 2.5 外圈：死气反噬，每次攻击后损失 250 生命值，持续至战斗结束
            if (backlash && !lastGiftStarted) {
                damage(BACKLASH_PER_ATTACK, this, DamageType.REAL);
            }
        }
        return hit;
    }

    @Override
    public void onAttackComplete() {
        if (heroDead()) {
            // 普攻动画播放期间玩家死亡/GameOver：不再结算这记普攻，直接结束本回合
            stopAllSkillsForDeadHero();
            spend(attackDelay());
            next();
            return;
        }
        super.onAttackComplete();
    }

    @Override
    public int attackProc(Char enemy, int damage) {
        int dmg = super.attackProc(enemy, damage);
        // 二阶段普攻命中：积累 5% 死亡损伤
        if (phaseTwo && enemy == Dungeon.hero && enemy != null && enemy.isAlive()) {
            addDeathDamage(5);
        }
        return dmg;
    }

    /** 1.3 连斩：普攻命中后立即追加一次普通攻击（不连锁）；表现：Boss 立即再挥一刀 + 命中处紫色斩击弧光。 */
    private void tryChainSlash(Char target) {
        tryChainSlash(target, false, 0f);
    }

    /** 技能命中后的连斩：伤害立即结算，第二段挥刀表现稍后播放（不打断技能自身攻击动画）。 */
    private void tryChainSlashDelayed(Char target, float visualDelay) {
        tryChainSlash(target, true, visualDelay);
    }

    /**
     * 1.3 连斩：对相邻的目标追加一次普通攻击（连斩不触发连斩）。
     * 第二段打伤害的同时补上“再挥一刀”的普通攻击动画 + 命中处紫色斩击弧光/受击反馈/音效/震屏，
     * 不再只是跳一个双倍伤害数字。
     */
    private void tryChainSlash(Char target, boolean delayedVisual, float visualDelay) {
        if (heroDead() || phaseTwo || inChainSlash || target == null || !target.isAlive()) return;
        if (target != Dungeon.hero) return;
        if (Dungeon.level.distance(pos, target.pos) > CHAIN_RANGE) return;
        final int cell = target.pos;
        inChainSlash = true;
        try {
            // 连斩的第二段普攻（inChainSlash 保护：这段普攻不会再次触发连斩）
            attack(target, 1f, 0f, 1f, DamageType.PHYSICAL);
        } finally {
            inChainSlash = false;
        }
        // 第二段表现：普通攻击动画（带 callback，避免 CharSprite 结束后再触发一次 onAttackComplete）
        Callback visual = () -> {
            // 玩家已死亡/GameOver：延迟的连斩挥刀和斩击特效也一并停止
            if (heroDead()) return;
            try {
                if (sprite != null) {
                    // 关键：若 Boss 此刻正在播放 Actor 驱动的真实攻击动画（或正在移动），绝不能覆盖它，
                    // 否则 animCallback 被替换成 idle，Mob.onAttackComplete() 永远不会被调用 → Actor 线程卡死。
                    boolean safety = sprite.isMoving
                            || (sprite instanceof BZMDRBossSprite
                                && ((BZMDRBossSprite) sprite).isActorAttackAnimating());
                    if (!safety) {
                        sprite.attack(cell, () -> {
                            if (sprite != null) sprite.idle();
                        });
                    }
                }
                // 命中处紫色重斩（Roger SwordSlashFx 强化版）
                BzmdrSkillFx.burstSlash(cell, aimAt(pos, cell) + Random.Float(-0.4f, 0.4f), 0.40f);
                if (target.sprite != null) {
                    target.sprite.flash();
                    if (target.sprite.parent != null) {
                        target.sprite.centerEmitter().burst(PurpleParticle.BURST, Random.IntRange(3, 6));
                    }
                }
                Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH, 1.15f);
                Camera.main.shake(1.4f, 0.28f);
            } catch (Throwable ignored) {
                // 纯视觉回调：任何异常都不能阻断 Actor 的 next()/onAttackComplete 流程
            }
        };
        if (delayedVisual) {
            VirtualActor.delayVisual(visualDelay, visual);
        } else {
            visual.call();
        }
    }

    /** 技能命中：法术伤害；二阶段 50% 概率转为真实伤害；必中（走位/预警规避）。 */
    private void dealSkillDamage(Char target, int dmg) {
        if (target == null || !target.isAlive() || target == this) return;
        markFirstAttack();
        if (target.isInvulnerable(getClass())) return;
        DamageType type = phaseTwo && Random.Float() < 0.5f ? DamageType.REAL : DamageType.MAGIC;
        target.damage(dmg, this, type);
        checkHeroDeath();
    }

    /** 可闪避的真实伤害（2.9 末日）：先命中判定，命中后再造成真实伤害。 */
    private void dealEvadableTrueDamage(Char target, int dmg) {
        if (target == null || !target.isAlive() || target == this) return;
        markFirstAttack();
        if (target.isInvulnerable(getClass())) return;
        if (!Char.hit(this, target, 1f, false, DamageType.REAL)) {
            if (target.sprite != null && target.sprite.visible) {
                target.sprite.showStatus(CharSprite.NEUTRAL, target.defenseVerb());
            }
            return;
        }
        target.damage(dmg, this, DamageType.REAL);
        checkHeroDeath();
    }

    /**
     * 技能/直接 damage 击杀英雄后的失败收尾：除 Dungeon.fail 外，补齐与正常怪物击杀一致的流程：
     * 暂停回合（GameScene 的 Actor 推进受 gameOverShown 阻断）、显示 GameOver、删除存档。
     * 有复活（Ankh / WndResurrect）时保持正常复活流程，不删档。
     */
    private void checkHeroDeath() {
        Hero hero = Dungeon.hero;
        if (hero == null || hero.isAlive() || deathReported) return;
        deathReported = true;
        // 未祝福十字架：BZMDR 只留一句“……”；不判负、不删档，
        // 由普通复活窗口确认后，在 InterlevelScene.resurrect() 中重置回正常的白鹭20层。
        if (Dungeon.level instanceof AbyssBzmdrBossLevel
                && Dungeon.level.locked
                && (WndResurrect.instance != null || heroHasPendingUnblessedAnkh())) {
            // “……” 已在 Hero.die 选中未祝福十字架时由 onHeroUnblessedAnkh 喊出；
            // 这里只负责避免把正常复活误判为失败/删档。
            return;
        }
        Dungeon.fail(this);
        if (WndResurrect.instance != null) return;
        // 正常怪物击杀会走 Hero.reallyDie（掉落/GameOver/删档）；Boss 技能是直接 damage 击杀，
        // 若这条链路没有走到 reallyDie，就补做同样的收尾：显示 GameOver、暂停回合、删除存档。
        if (hero.deathFinalized) return;
        hero.deathFinalized = true;
        Game.runOnRenderThread(GameScene::gameOver);
        if (!(Mp.get().isInRoom() && !Dungeon.daily)) {
            Dungeon.deleteGame(GamesInProgress.curSlot, true);
        }
    }

    /** 英雄是否持有尚未消耗的未祝福十字架（不含祝福十字架/不朽花环/金五）。 */
    private boolean heroHasPendingUnblessedAnkh() {
        Hero h = Dungeon.hero;
        if (h == null || h.belongings == null) return false;
        for (Ankh i : h.belongings.getAllItems(Ankh.class)) {
            if (i != null && !i.isBlessed()
                    && !(i instanceof UnlessFlower)
                    && !(i instanceof MIME.GOLD_FIVE)) {
                return true;
            }
        }
        return false;
    }

    /** 英雄死亡时选中了未祝福十字架：BZMDR 留下一句“……”，随后由复活流程送回白鹭20层。 */
    public static void onHeroUnblessedAnkh( Hero hero ) {
        if (hero == null || Dungeon.level == null
                || !(Dungeon.level instanceof AbyssBzmdrBossLevel)
                || !Dungeon.level.locked) {
            return;
        }
        for (Mob mob : Dungeon.level.mobs) {
            if (mob instanceof BZMDR && mob.isAlive()) {
                ((BZMDR) mob).yell( Messages.get( BZMDR.class, "yell_unblessed_ankh" ) );
                break;
            }
        }
    }

    /**
     * BZMDR 在英雄受到致命伤前调用：不朽花环（借用外来者的力量）在这里无效。
     * 若英雄持有不朽花环或已处于降神状态，BZMDR 喊话并移除物品/无效化 buff。
     */
    public static void nullifyHeroWreath( Hero hero ) {
        if (hero == null || Dungeon.level == null
                || !(Dungeon.level instanceof AbyssBzmdrBossLevel)
                || !Dungeon.level.locked) {
            return;
        }
        BZMDR boss = null;
        for (Mob mob : Dungeon.level.mobs) {
            if (mob instanceof BZMDR && mob.isAlive()) {
                boss = (BZMDR) mob;
                break;
            }
        }
        if (boss == null) return;

        UnlessFlower wreath = hero.belongings == null ? null : hero.belongings.getItem(UnlessFlower.class);
        boolean time = hero.buff(UnlessFlower.UnlessFlowerTime.class) != null;
        if (wreath == null && !time) return;

        boss.yell( Messages.get( BZMDR.class, "yell_unless_flower" ) );
        if (wreath != null) {
            wreath.detach( hero.belongings.backpack );
        }
        if (time) {
            Buff.detach( hero, UnlessFlower.UnlessFlowerTime.class );
        }
    }

    /** 玩家是否已死亡/已出现 GameOver（null、HP 归零或 GameOver 界面已显示）。 */
    private boolean heroDead() {
        // 以英雄实际存活为准：联机死亡后可能通过魂火/观战复活，此时 gameOverShown 仍为 true，
        // 不能因此把已复活的英雄当作死亡处理。
        return Dungeon.hero == null || !Dungeon.hero.isAlive();
    }

    /**
     * 玩家已死亡时：立刻停止全部技能攻击——清空当前动作、预警格、延迟效果（流星/祸不单行/审判等）和
     * 锁定状态，不执行回血/传送/afterSkill，避免 Boss 继续对尸体释放技能。
     */
    private void stopAllSkillsForDeadHero() {
        action = Action.NONE;
        actionTurns = 0;
        skillCells = null;
        swordQiAngles = null;
        swordQiLens = null;
        starAngles = null;
        starLens = null;
        starWarnCells = null;
        starAim = 0f;
        innerCells = null;
        outerCells = null;
        doomsdayCells = null;
        pending.clear();
        finalLockActive = false;
        untargetable = false;
        invisible = 0;
        inChainSlash = false;
        throwStartedThisTurn = false;
        if (lastGiftClockFx != null) {
            lastGiftClockFx.stop();
            lastGiftClockFx = null;
        }
        stopHuangquanFx();
        killLastGiftWarningCells();
        if (sprite != null) sprite.visible = true;
    }

    /** 二阶段：Boss 对魔药带来的伤害型负面 buff 也免疫（伤害照常结算，但不保留 buff）。 */
    @Override
    public boolean isImmune(Class effect) {
        if (phaseTwo && (effect == Burning.class || effect == HellBurning.class
                || effect == HalomethaneBurning.class || effect == Ooze.class)) {
            return true;
        }
        return super.isImmune(effect);
    }

    private boolean isEnemyTarget(Char ch) {
        return ch != null && ch.isAlive() && ch != this
                && (ch == Dungeon.hero || ch.alignment == Char.Alignment.ALLY);
    }

    // ====================== 死亡损伤 / 死亡气息 ======================
    private void addDeathDamage(int amount) {
        Hero hero = Dungeon.hero;
        if (hero == null || !hero.isAlive()) return;
        DeathBuff buff = hero.buff(DeathBuff.class);
        if (buff == null) buff = Buff.affect(hero, DeathBuff.class);
        if (buff != null) buff.getDeath(amount);
    }

    private void reduceDeathDamage(int amount) {
        Hero hero = Dungeon.hero;
        if (hero == null) return;
        DeathBuff buff = hero.buff(DeathBuff.class);
        if (buff != null) {
            int cur = DeathBuff.level;
            if (cur > 0) buff.getDeath(-Math.min(amount, cur));
        }
    }

    private void clearDeathDamage() {
        Hero hero = Dungeon.hero;
        if (hero == null) return;
        DeathBuff buff = hero.buff(DeathBuff.class);
        if (buff != null) {
            buff.level = 0;
            buff.decayTimer = 0;
            Buff.detach(hero, DeathBuff.class);
        }
        DeathBuff.level = 0;
    }

    /** 累计损失每满 200 生命，在场上随机生成 1 格死亡气息。 */
    private void updateDeathBreath() {
        int want = totalLoss / DEATH_BREATH_PER_LOSS;
        while (spawnedBreath < want) {
            if (DeathBreath.spawnRandom()) {
                spawnedBreath++;
            } else {
                break;
            }
        }
    }

    // ====================== 受击/锁血 ======================
    @Override
    public void damage(int dmg, Object src, DamageType type) {
        // 开场演出/二阶段转场中：不受伤、不计损失、不触发阶段/死亡气息
        if (introPending) return;
        if (phaseTwoTransitioning) return;
        // 临终礼物：锁血 495000 且无敌
        if (lastGiftStarted) return;
        // 2.8 不可选中
        if (untargetable) return;
        if (dmg > 0) {
            // 限伤：所有伤害单次最多结算 325，超过部分不计入
            if (dmg > MAX_DAMAGE_PER_HIT) dmg = MAX_DAMAGE_PER_HIT;
            // 锁血：未进入临终礼物前 HP 不会低于 495000
            int maxLoss = Math.max(0, HP - LAST_GIFT_HP);
            if (!phaseTwo) {
                // 阶段门槛：一阶段最多扣到 498000，保证进入二阶段时血量正好是 498000，
                // 不会因为单次大伤害越过 498000 直接掉到 496000 以下而立刻触发碧落黄泉（内圈回满会变成 500000）。
                maxLoss = Math.min(maxLoss, Math.max(0, HP - PHASE_TWO_HP));
            }
            if (dmg > maxLoss) dmg = maxLoss;
            if (dmg <= 0) return;
        }
        Hero hero = Dungeon.hero;
        if (hero != null) {
            LockedFloor lock = hero.buff(LockedFloor.class);
            if (lock != null && dmg > 0) lock.addTime(dmg);
        }
        int before = HP;
        super.damage(dmg, src, type);
        int lost = before - HP;
        // 限伤双保险：Char.damage 内部的易伤/增伤可能在结算时放大实际扣血，超过 325 的部分同样不计入；
        // 同时保持在阶段锁血线之上，避免增伤把一阶段直接打穿到 498000 以下。
        int floor = phaseTwo ? LAST_GIFT_HP : Math.max( LAST_GIFT_HP, PHASE_TWO_HP );
        int maxAllowed = Math.min( MAX_DAMAGE_PER_HIT, Math.max( 0, before - floor ) );
        if (lost > maxAllowed) {
            HP = before - maxAllowed;
            lost = maxAllowed;
        }
        if (lost > 0) {
            totalLoss += lost;
            updateDeathBreath();
        }
    }

    // ====================== 主循环 ======================
    @Override
    protected boolean act() {
        if (heroDead() || !isAlive()) {
            // 玩家已死亡或 GameOver 已出现：立刻停掉所有技能/延迟效果/锁定，避免继续鞭尸
            if (heroDead()) {
                stopAllSkillsForDeadHero();
            }
            spend(TICK);
            return true;
        }
        Hero hero = Dungeon.hero;
        if (state == SLEEPING) state = HUNTING;
        // “平衡”是二阶段常驻被动：若被异常清除/读档缺失则补回，保证血条下方图标显示
        if (phaseTwo && buff(Balance.class) == null) {
            Buff.affect(this, Balance.class);
            BuffIndicator.refreshBoss();
        }
        // 二阶段素材兜底：碧落黄泉回满血等情况下也保持二阶段动画槽位/素材
        if (phaseTwo && bossSprite() != null && !bossSprite().isPhaseTwo()) {
            bossSprite().syncPhaseTwo( true );
        }
        // 开场演出中（BzmdrIntroFx 播放期间）：保持开战前待机，不行动、不索敌、不注册血条/不触发战斗；
        // 同时强制其所在格可见，让镜头聚焦时能看到场上的 Bzmdr 与特效一起出现。
        if (introPending) {
            if (sprite != null) sprite.visible = true;
            if (Dungeon.level != null && pos >= 0 && pos < Dungeon.level.heroFOV.length) {
                Dungeon.level.heroFOV[pos] = true;
            }
            spend(TICK);
            return true;
        }
        // 二阶段转换演出中（双保险；正常情况下 Hero.transforming 已暂停世界）：不行动、不索敌、不推进技能
        if (phaseTwoTransitioning) {
            if (sprite != null) sprite.visible = true;
            if (Dungeon.level != null && pos >= 0 && pos < Dungeon.level.heroFOV.length) {
                Dungeon.level.heroFOV[pos] = true;
            }
            spend(TICK);
            return true;
        }
        if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()) {
            fieldOfView = new boolean[Dungeon.level.length()];
        }
        Dungeon.level.updateFieldOfView(this, fieldOfView);
        if (!BossHealthBar.isAssigned()) {
            // 交由渲染线程执行，避免在 Actor 同步块内添加 UI/Actor（参考 Roger）
            Game.runOnRenderThread(this::notice);
        }
        if (!isAlive()) {
            spend(TICK);
            return true;
        }

        battleTurn++;
        tickMindVision();
        tickDebuffImmunity();
        // 维护 Mob.enemySeen，供 defenseSkill/defenseProc 的偷袭判定使用：
        // 自写 act 不经过 Mob.act 的 enemyInFOV 计算，不维护会导致 Boss 永远被当作“未发现玩家”而必中/被背刺。
        enemySeen = canSeeHero() && hero.invisible <= 0;
        // 自写 act 不经过 Mob.act，补一次 alert/lost 图标收尾，避免 notice() 的“!”整场常驻
        if (sprite != null) {
            sprite.hideAlert();
            sprite.hideLost();
        }

        if (paralysed > 0) {
            // 一阶段可能被控制：暂停技能与预警推进
            spend(TICK);
            return true;
        }

        // 1) 延迟效果与当前技能推进
        //    先结算上一回合排入的延迟效果，再推进当前技能，避免技能内新排入的延迟效果
        //    在同一回合被 tickPending 多减一回合（如妖星命中后的祸不单行 1 回合预警）。
        tickPending();
        if (heroDead()) {
            // 延迟效果可能把玩家打死：立刻停止后续技能推进/攻击
            stopAllSkillsForDeadHero();
            checkHeroDeath();
            spend(TICK);
            return true;
        }
        if (!isAlive()) return true;
        if (throwStartedThisTurn) {
            // 本回合刚投出魔药：不衔接普通移动/攻击，保证投掷动画能播放完整
            throwStartedThisTurn = false;
            spend(TICK);
            return true;
        }
        boolean handledAction = tickAction();
        if (!isAlive()) return true;
        hero = Dungeon.hero;
        if (hero == null || !hero.isAlive()) {
            checkHeroDeath();
            // 玩家已阵亡：立刻终止所有技能/延迟效果/锁定状态（不做回血/传送/afterSkill），避免鞭尸
            stopAllSkillsForDeadHero();
            spend(TICK);
            return true;
        }
        deathReported = false;

        // 2) 阶段与阈值
        if (!phaseTwo && HP <= PHASE_TWO_HP) {
            enterPhaseTwo();
        }
        // 二阶段转换演出中：本回合直接结束（不触发 2.5/2.0/技能；转场结束后下一回合再开始 2.0 劲爆开头杀）
        if (phaseTwoTransitioning) {
            spend(TICK);
            return true;
        }
        // 本回合有正在进行的技能/动作被推进或结算：本回合直接结束。
        // 否则技能结算后同一回合会继续 tryStartSkill()/normalAct()，导致剑气刚放出 Boss 就走路、
        // 剑气挥砍动画被行走/攻击动画打断。这里保证“释放技能时不走路、不接其他动作，动画完整播放”。
        if (handledAction) {
            spend(TICK);
            return true;
        }
        boolean hqReady = phaseTwo && !huangquanUsed && HP < HUANGQUAN_HP;
        // 临终礼物：2.5 尚未使用且血量已低于 496000 时，先打碧落黄泉，再进临终礼物
        if (!lastGiftStarted && !huangquanActive && !hqReady && HP <= LAST_GIFT_HP) {
            startLastGift();
        }
        if (action != Action.NONE) {
            spend(TICK);
            return true;
        }
        // 2.8 锁定期间：优先完成 3 次打击，期间不触发碧落黄泉/劲爆开头杀
        if (finalLockActive) {
            // 进入锁定的当回合只消失、不出手；从下一回合开始对“上回合位置”打击
            if (battleTurn > finalLockStartTurn) {
                tickFinalLock();
            }
            spend(TICK);
            return true;
        }
        // 注意：2.0 劲爆开头杀与 2.5 碧落黄泉都是二阶段内容，必须等进入二阶段后才允许触发；
        // 否则一阶段开战就会播二阶段转换动画（48..61）并切到二阶段外观（红黑贴图）。
        if (phaseTwo && !lastGiftStarted) {
            if (hqReady) {
                startHuangquan();
                spend(TICK);
                return true;
            }
            if (!introDone) {
                startIntro();
                spend(TICK);
                return true;
            }
        }
        // 2.1 巡视：失去所有目标视野时，每回合顺时针在四象限随机地块间闪现
        if (!lastGiftStarted && phaseTwo && !canSeeHero()) {
            patrolStep();
            spend(TICK);
            return true;
        }
        // 技能选择
        if (tryStartSkill()) {
            spend(TICK);
            return true;
        }
        // 普通行动：普攻/靠近
        return normalAct();
    }

    /** 普攻与追击（仅在允许普攻/移动时调用）。 */
    private boolean normalAct() {
        Hero hero = Dungeon.hero;
        if (hero == null || !hero.isAlive()) {
            spend(TICK);
            return true;
        }
        enemy = hero;
        target = hero.pos;
        if (Dungeon.level.adjacent(pos, hero.pos)) {
            return doAttack(hero);
        }
        int oldPos = pos;
        if (getCloser(hero.pos)) {
            spend(1f / speed());
            return moveSprite(oldPos, pos);
        }
        spend(TICK);
        return true;
    }

    // ====================== 阶段切换 ======================
    /** 当前是否处于第二阶段；供精灵重新 link（读档/退出重进）时同步二阶段素材。 */
    public boolean isPhaseTwo() {
        return phaseTwo;
    }

    /** 是否正在播放二阶段转场；转场期间血条仍按一阶段显示，结束后才切二阶段并触发阶段条闪烁。 */
    public boolean isPhaseTwoTransitioning() {
        return phaseTwoTransitioning;
    }

    /** 3.0 临终礼物当前倒计时回合（供血条 END-X-GIFT 显示）。 */
    public int lastGiftTurns() {
        return Math.max( 0, Math.min( LAST_GIFT_WARN, giftTurns ) );
    }

    private void enterPhaseTwo() {
        if (phaseTwo) return;
        phaseTwo = true;
        // 二阶段固定以 498000 血量开始（防止任何来源把血量带成满血/高于阈值）
        if (HP > PHASE_TWO_HP) {
            HP = PHASE_TWO_HP;
        }
        // 打断一阶段正在进行的技能/延迟效果；若开场杀正处于预警中被提前进入二阶段，标记已完成避免重放
        if (action == Action.INTRO) introDone = true;
        action = Action.NONE;
        skillCells = null;
        swordQiAngles = null;
        swordQiLens = null;
        doomsdayCells = null;
        pending.clear();
        finalLockActive = false;
        untargetable = false;
        invisible = 0;
        if (sprite != null) sprite.visible = true;
        // 二阶段：免疫全部非伤害性 debuff；一阶段获得的伤害性 debuff 免疫失效
        for (Class c : NON_DAMAGE_DEBUFFS) immunities.add(c);
        for (Class c : DAMAGE_DEBUFFS) immunities.remove(c);
        // 清掉一阶段残留的非伤害性控制（Buff.prolong 对已存在 buff 会绕过免疫，必须主动清一次）
        ArrayList<Buff> toClear = new ArrayList<>();
        for (Buff b : buffs()) {
            if (b.type == Buff.buffType.NEGATIVE && isNonDamageDebuff(b.getClass())) {
                toClear.add(b);
            }
        }
        for (Buff b : toClear) {
            b.detach();
        }
        weaponLvl = weaponLvl();
        armorLvl = armorLvl();
        // 二阶段获得“平衡”Buff（显示在 Boss 血条下方）
        Buff.affect(this, Balance.class);
        BuffIndicator.refreshBoss();
        patrolQuadrant = -1;
        // 一阶段技能冷却在二阶段不再使用（二阶段只用二阶段技能）：清掉残留冷却 Buff
        Buff.detach(this, FlashCooldown.class);
        Buff.detach(this, TenSlashCooldown.class);
        Buff.detach(this, SwordQiCooldown.class);
        // 二阶段开场：先传送到地图正中心（若不可用则就近），再由 BzmdrPhaseTwoFx 播放完整转场：
        // 汇聚死灵能量 → 全屏扭曲 → 二阶段转换动画 → 重重落地冲击波 → 再次显示 BZMDR 标题 →
        // Boss 飞到标题附近 → 滚动文本 → 将标题斩成碎片 → 收尾。
        // 期间锁定玩家（英雄与世界暂停）、Boss 不行动/无敌；转场结束后由 finishPhaseTwoTransition 恢复。
        phaseTwoTransitioning = true;
        int w = Dungeon.level.width(), h = Dungeon.level.height();
        int mapCenter = (w / 2) + (h / 2) * w;
        int phaseTwoDest = teleportCellFor(mapCenter);
        if (phaseTwoDest < 0) phaseTwoDest = findFreeCellNear(mapCenter, 6);
        if (phaseTwoDest < 0) phaseTwoDest = teleportCellFor(PHASE_TWO_CELL); // 极端兜底
        if (phaseTwoDest >= 0) teleportSelf(phaseTwoDest);
        if (sprite != null) sprite.visible = true;
        Camera.main.shake(0.8f, 0.4f);
        lockHeroForPhaseTwo();
        BzmdrPhaseTwoFx fx = BzmdrPhaseTwoFx.play(pos, this, this::finishPhaseTwoTransition);
        if (fx == null) {
            // 场景未就绪：直接完成转换动画并在渲染线程收尾，避免在 Actor 线程操作英雄/镜头
            if (bossSprite() != null) bossSprite().playPhaseTwoTransition();
            Game.runOnRenderThread(this::finishPhaseTwoTransition);
        }
    }

    /** 二阶段转换结束：结束 Boss 待机、镜头还给玩家、恢复玩家操作（下一回合开始 2.0 劲爆开头杀）。 */
    private void finishPhaseTwoTransition() {
        if (!phaseTwoTransitioning) {
            return;
        }
        phaseTwoTransitioning = false;
        Hero hero = Dungeon.hero;
        if (hero == null) {
            return;
        }
        hero.transforming = false;
        if (GameScene.scene == null) {
            return;
        }
        if (hero.sprite != null) {
            Camera.main.panFollow(hero.sprite, 5f);
        }
        if (hero.isAlive()) {
            hero.ready();
            hero.next();
        }
        VirtualActor.delayVisual(0.2f, this::readyHeroAfterPhaseTwo);
        VirtualActor.delayVisual(0.6f, this::readyHeroAfterPhaseTwo);
        VirtualActor.delayVisual(1.0f, this::readyHeroAfterPhaseTwo);
    }

    private void readyHeroAfterPhaseTwo() {
        Hero h = Dungeon.hero;
        if (h != null && h.isAlive()) {
            h.ready();
        }
    }

    /** 二阶段转场期间锁定玩家（与开场/塔罗牌变身同款：Hero.transforming 暂停世界，busy 拦截输入）。 */
    private void lockHeroForPhaseTwo() {
        Hero h = Dungeon.hero;
        if (h != null && h.isAlive()) {
            h.transforming = true;
            h.busy();
        }
    }

    // ====================== 技能选择 ======================
    private boolean tryStartSkill() {
        Hero hero = Dungeon.hero;
        if (hero == null || !hero.isAlive()) return false;
        int dist = Dungeon.level.distance(pos, hero.pos);
        if (!phaseTwo) {
            // 1.4 剑气：身旁 5x5 没有敌方单位时【优先】使用
            if (buff(SwordQiCooldown.class) == null && !hasEnemyInArea(2)) {
                startSwordQi();
                return true;
            }
            // 1.2 十方斩：距离玩家 1-2 格
            if (buff(TenSlashCooldown.class) == null && dist >= 1 && dist <= 2) {
                startTenSlash();
                return true;
            }
            // 1.1 闪现：身旁 3x3 没有敌方单位
            if (buff(FlashCooldown.class) == null && !hasEnemyInArea(1)) {
                if (startFlashTenSlash()) return true;
            }
            return false;
        }
        // 二阶段只使用二阶段技能（2.0/2.1/2.3/2.5/2.7/2.8/2.9/3.0 由状态流程处理）
        // 2.6 上行妖星：玩家距离 6 格或更远
        if (buff(StarCooldown.class) == null && dist >= 6) {
            startStar();
            return true;
        }
        // 2.2 气爆斩：无视距离
        if (buff(QiBurstCooldown.class) == null) {
            startQiBurst();
            return true;
        }
        // 2.4 投掷：身旁 5×5 无玩家（按行列切比雪夫距离判断，不是曼哈顿距离）
        if (buff(ThrowCooldown.class) == null && !heroInSquare(2)) {
            startThrow();
            return true;
        }
        return false;
    }

    /** 玩家是否在 Boss 身旁 (2*radius+1)×(2*radius+1) 方形区域内。 */
    private boolean heroInSquare(int radius) {
        Hero hero = Dungeon.hero;
        if (hero == null || Dungeon.level == null) return false;
        int w = Dungeon.level.width();
        int dx = Math.abs((pos % w) - (hero.pos % w));
        int dy = Math.abs((pos / w) - (hero.pos / w));
        return dx <= radius && dy <= radius;
    }

    private boolean hasEnemyInArea(int radius) {
        int w = Dungeon.level.width(), h = Dungeon.level.height();
        int bx = pos % w, by = pos / w;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                int x = bx + dx, y = by + dy;
                if (x < 0 || x >= w || y < 0 || y >= h) continue;
                int cell = x + y * w;
                if (isEnemyTarget(Actor.findChar(cell))) return true;
            }
        }
        return false;
    }

    // ====================== 1.1 闪现 + 十方斩 ======================
    private boolean startFlashTenSlash() {
        Hero hero = Dungeon.hero;
        if (hero == null || !hero.isAlive()) return false;
        int dest = findAdjacentFreeCell(hero.pos);
        if (dest < 0) return false;
        Buff.affect(this, FlashCooldown.class, FlashCooldown.DURATION);
        if (bossSprite() != null) bossSprite().playFlash();
        teleportSelf(dest);
        // 立刻使用一次额外的十方斩（不受到十方斩本身 CD 限制；用后仍进入十方斩冷却）。
        // 回合制：给玩家 1 回合准备——本回合闪现并摆出 3×3 十字预警（原始红色色块），
        // 玩家有一整个回合可以走位/反应，下一次 Boss 行动时才结算伤害（不瞬发）。
        startTenSlash();
        return true;
    }

    // ====================== 1.2 十方斩 ======================
    private void markFirstAttack() {
        if (!firstAttackDone) {
            firstAttackDone = true;
            // 血条从 500000 假血量开始向 5000 真实血量轮换渐变时喊话
            yell( Messages.get( this, "yell_first_attack" ) );
        }
    }

    /** 首次攻击动作是否已经开始；BzmdrHealthBar 用它在首次攻击前持续显示 500000/500000。 */
    public boolean isFirstAttackDone() {
        return firstAttackDone;
    }

    private void startTenSlash() {
        Hero hero = Dungeon.hero;
        if (hero == null) return;
        Buff.affect(this, TenSlashCooldown.class, TenSlashCooldown.DURATION);
        skillCells = cross(hero.pos, 1); // 以玩家为中心的 3x3 十字
        action = Action.TEN_SLASH;
        actionTurns = 1;
        // 预警期间只显示色块预警，不播攻击动画；攻击动画留到 tickTenSlash 结算时播放
        showCells(skillCells, COLOR_DANGER);
    }

    private void tickTenSlash() {
        actionTurns--;
        if (actionTurns > 0) {
            showCells(skillCells, COLOR_DANGER);
            return;
        }
        int[] cells = skillCells;
        action = Action.NONE;
        skillCells = null;
        markFirstAttack();
        // 攻击阶段：此时才做十方斩攻击动画
        if (bossSprite() != null) bossSprite().playTenSlash();
        boolean anyHit = false;
        if (cells != null) {
            for (int cell : cells) {
                Char ch = Actor.findChar(cell);
                if (isEnemyTarget(ch)) {
                    dealSkillDamage(ch, Random.NormalIntRange(TEN_SLASH_MIN, TEN_SLASH_MAX));
                    if (ch.sprite != null) {
                        ch.sprite.flash();
                        if (ch.sprite.parent != null) {
                            ch.sprite.centerEmitter().burst(PurpleParticle.BURST, Random.IntRange(4, 7));
                        }
                    }
                    anyHit = true;
                    // 连斩：十方斩命中后追加普通攻击；第二段挥刀等十方斩动画（约 0.45s）后再播
                    if (heroDead()) break;
                if (ch == Dungeon.hero) tryChainSlashDelayed(ch, 0.45f);
                }
            }
        }
        Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH, anyHit ? 1.3f : 1.0f);
        Camera.main.shake(anyHit ? 1.8f : 0.6f, anyHit ? 0.35f : 0.2f);
        if (cells != null) {
            // 十方斩结算：强魔裂空（空间撕裂）风格的紫色十字裂缝
            BzmdrSkillFx.burstRiftCross(cells, 0.55f);
        }
        afterSkill();
    }

    // ====================== 1.4 剑气 ======================
    private void startSwordQi() {
        Hero hero = Dungeon.hero;
        if (hero == null) return;
        Buff.affect(this, SwordQiCooldown.class, SwordQiCooldown.DURATION);
        skillCells = qiCells(hero);
        skillAim = aimAt(pos, hero.pos);
        action = Action.SWORD_QI;
        actionTurns = 1;
        // 预警期间只显示色块预警，不播剑气攻击动画
        showCells(skillCells, COLOR_WARN);
    }

    /** 朝玩家方向 120° 范围内随机甩出 3 道剑气路径；同时记录实际角度/长度供特效对齐。 */
    private int[] qiCells(Hero hero) {
        int w = Dungeon.level.width(), h = Dungeon.level.height();
        int bx = pos % w, by = pos / w;
        int hx = hero.pos % w, hy = hero.pos / w;
        double base = Math.atan2(hy - by, hx - bx);
        LinkedHashSet<Integer> cells = new LinkedHashSet<>();
        float[] angles = new float[3];
        float[] lens = new float[3];
        for (int i = 0; i < 3; i++) {
            double ang = base + Math.toRadians(Random.IntRange(-60, 60));
            angles[i] = (float) ang;
            double dx = Math.cos(ang), dy = Math.sin(ang);
            int lastStep = 0;
            // 剑气一直飞到地图边缘才消失：不再被长度 6 或墙体/不可通行格截断
            for (int step = 1; step <= w + h; step++) {
                int x = bx + (int) Math.round(dx * step);
                int y = by + (int) Math.round(dy * step);
                if (x < 0 || x >= w || y < 0 || y >= h) break;
                int cell = x + y * w;
                cells.add(cell);
                lastStep = step;
            }
            lens[i] = lastStep;
        }
        swordQiAngles = angles;
        swordQiLens = lens;
        return toIntArray(cells);
    }

    private void tickSwordQi() {
        actionTurns--;
        if (actionTurns > 0) {
            showCells(skillCells, COLOR_WARN);
            return;
        }
        int[] cells = skillCells;
        action = Action.NONE;
        skillCells = null;
        markFirstAttack();
        // 攻击阶段：此时才做剑气挥砍动画（预警期只有色块）
        if (bossSprite() != null) bossSprite().playSwordQi();
        LinkedHashSet<Char> hit = new LinkedHashSet<>();
        boolean anyHit = false;
        if (cells != null) {
            for (int cell : cells) {
                Char ch = Actor.findChar(cell);
                if (isEnemyTarget(ch)) hit.add(ch);
            }
            for (Char ch : hit) {
                int hitCell = ch.pos;
                dealSkillDamage(ch, SWORD_QI_DAMAGE);
                // 命中反馈：受击闪白 + 紫色粒子 + 命中处短促紫色斩击弧光（Roger SwordSlashFx 风格）
                if (ch.sprite != null) {
                    ch.sprite.flash();
                    if (ch.sprite.parent != null) {
                        ch.sprite.centerEmitter().burst(PurpleParticle.BURST, Random.IntRange(5, 9));
                    }
                }
                BzmdrSkillFx.burstSlash(hitCell, aimAt(pos, hitCell) + Random.Float(-0.55f, 0.55f), 0.40f);
                anyHit = true;
                // 连斩：剑气命中后追加普通攻击；第二段挥刀等剑气动画（约 0.30s）后再播
                if (heroDead()) break;
                if (ch == Dungeon.hero) tryChainSlashDelayed(ch, 0.30f);
            }
        }
        // 斩击手感：挥砍音效 + 震屏（命中时更重）
        Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH, anyHit ? 1.3f : 1.0f);
        Camera.main.shake(anyHit ? 1.8f : 0.5f, anyHit ? 0.35f : 0.15f);
        // 像素对齐的紫色弧形剑气（参考 Roger 的斩击弧光）：按预警格的实际角度/长度绘制 3 道（与原始色块预警对齐）
        if (swordQiAngles != null && swordQiLens != null) {
            BzmdrSkillFx.burstSwordQi(pos, swordQiAngles, swordQiLens, 0.55f);
        } else {
            BzmdrSkillFx.burstRays(pos, SWORD_QI_LEN, 120f, skillAim, 3, 0.55f);
        }
        swordQiAngles = null;
        swordQiLens = null;
        afterSkill();
    }

    // ====================== 2.0 劲爆开头杀 ======================
    private void startIntro() {
        // 仅二阶段、且只触发一次（一阶段误触发会直接播二阶段转换动画/切二阶段外观）
        if (!phaseTwo || introDone || action != Action.NONE) return;
        Hero hero = Dungeon.hero;
        if (hero == null) return;
        introCenter = knockbackHero(INTRO_KNOCKBACK);
        if (introCenter < 0 || !Dungeon.level.insideMap(introCenter)) introCenter = hero.pos;
        skillCells = square(introCenter, 5); // 玩家附近 5x5
        action = Action.INTRO;
        actionTurns = INTRO_WARN_TURNS;
        // 二阶段转换动画已在 enterPhaseTwo() 播过；这里用二阶段闪现作为击退/位移前摇，避免重播转换动画
        if (bossSprite() != null) bossSprite().playPhaseTwoFlash();
        showCells(skillCells, COLOR_DANGER);
    }

    private void tickIntro() {
        actionTurns--;
        if (actionTurns > 0) {
            // 2.0 预警只在 startIntro() 开始时显示一次，等待期间不重复刷新预警
            return;
        }
        int center = introCenter;
        int[] cells = skillCells;
        action = Action.NONE;
        skillCells = null;
        introDone = true;
        // 位移至 5x5 中心
        int dest = teleportCellFor(center);
        if (dest >= 0) teleportSelf(dest);
        if (bossSprite() != null) bossSprite().playQiBurstSlash();
        Camera.main.shake(2f, 2f);
        // 范围震荡：2.0 专用 5x5 死亡法阵着色器（方形边界 + 双冲击波 + 裂地 + 亡魂）
        BzmdrSkillFx.burstIntroSlam(introCenter, 2.5f, 1.0f);
        if (cells != null) {
            for (int cell : cells) {
                Char ch = Actor.findChar(cell);
                if (isEnemyTarget(ch)) {
                    dealSkillDamage(ch, INTRO_SLAM_DAMAGE);
                    if (heroDead()) break;
                    if (ch.isAlive()) Buff.affect(ch, Paralysis.class, INTRO_PARALYSIS);
                }
            }
        }
        afterSkill();
    }

    // ====================== 2.2 气爆斩 ======================
    private void startQiBurst() {
        Hero hero = Dungeon.hero;
        if (hero == null) return;
        Buff.affect(this, QiBurstCooldown.class, QiBurstCooldown.DURATION);
        // 目标所在位置 3x5 区域，横竖随机
        skillCells = Random.Int(2) == 0 ? rect(hero.pos, 5, 3) : rect(hero.pos, 3, 5);
        action = Action.QI_BURST;
        actionTurns = QI_BURST_WARN;
        // 预警期间只显示色块预警，不播气爆斩动画；预警只在开始时显示一次（颜色 #9400D3）
        showCells(skillCells, COLOR_QI_BURST);
    }

    private void tickQiBurst() {
        actionTurns--;
        if (actionTurns > 0) {
            // 2.2 预警只在 startQiBurst() 显示一次，等待期间不重复刷新
            return;
        }
        int[] cells = skillCells;
        action = Action.NONE;
        skillCells = null;
        // 攻击阶段：此时才做气爆斩攻击动画
        if (bossSprite() != null) bossSprite().playQiBurstSlash();
        if (cells != null) {
            for (int cell : cells) {
                Char ch = Actor.findChar(cell);
                if (isEnemyTarget(ch)) {
                    dealSkillDamage(ch, QI_BURST_DAMAGE);
                if (heroDead()) break;
                }
            }
        }
        if (cells != null) {
            // 2.2 气爆斩：3×5 矩形交叉气刃 + 矩形冲击波专用着色器
            BzmdrSkillFx.burstQiBurst(cells, 0.6f);
        }
        afterSkill();
    }

    // ====================== 2.3 流星 ======================
    /** 释放其他技能结束后：对玩家当前位置释放流星，2 回合后落地；命中则 -15% 死亡损伤。 */
    private void afterSkill() {
        Hero hero = Dungeon.hero;
        if (!phaseTwo || lastGiftStarted || finalLockActive || heroDead() || !isAlive()) return;
        final int cell = hero.pos;
        // 2.3 流星：屏幕空间从左上角斜向飞向玩家当前位置（2 回合后落地）
        // 落地冲击由 BzmdrMeteorFx 在视觉落地时触发，保证无论是否命中都有效果
        final com.shatteredpixel.shatteredpixeldungeon.effects.BzmdrMeteorFx meteorFx =
                com.shatteredpixel.shatteredpixeldungeon.effects.BzmdrMeteorFx.play(cell, 1.15f);
        schedule(new int[]{cell}, METEOR_DELAY, COLOR_METEOR, () -> {
            // 场景未就绪导致流星视觉未创建时的兜底
            if (meteorFx == null) {
                BzmdrSkillFx.burstMeteorImpact(cell, 0.55f);
            }
            Hero h = Dungeon.hero;
            if (heroDead() || h == null || !h.isAlive() || lastGiftStarted) return;
            if (h.pos == cell) {
                h.damage(1, this, DamageType.REAL);
                reduceDeathDamage(METEOR_DEATH_REDUCE);
                checkHeroDeath();
            }
        });
    }

    // ====================== 2.4 投掷 ======================
    private void refillPotionPool() {
        potionPool.clear();
        potionPool.add(BlizzardBrew.class);       // 冰暴
        potionPool.add(InfernalBrew.class);       // 炼狱
        potionPool.add(ShockingBrew.class);       // 雷鸣
        potionPool.add(CausticBrew.class);        // 淤泥
        potionPool.add(PotionOfLiquidFlameX.class); // 磷火
        // 洗牌：五种一轮，不放回
        for (int i = potionPool.size() - 1; i > 0; i--) {
            int j = Random.Int(i + 1);
            Class<? extends Potion> tmp = potionPool.get(i);
            potionPool.set(i, potionPool.get(j));
            potionPool.set(j, tmp);
        }
    }

    private Class<? extends Potion> nextPotion() {
        if (potionPool.isEmpty()) refillPotionPool();
        return potionPool.remove(0);
    }

    private void startThrow() {
        Hero hero = Dungeon.hero;
        if (hero == null) return;
        Buff.affect(this, ThrowCooldown.class, ThrowCooldown.DURATION);
        final Class<? extends Potion> cls = nextPotion();
        final int target = hero.pos;
        // 预警期间只标落点，不播投掷动画；投掷动作在药剂落地结算时播放
        showCells(new int[]{target}, COLOR_WARN);
        schedule(new int[]{target}, 1, COLOR_WARN, () -> throwPotionImpact(cls, target));
    }

    private void throwPotionImpact(Class<? extends Potion> cls, int cell) {
        if (!isAlive() || lastGiftStarted) return;
        // 2.4 投掷：与豺狼诡术师一致的策略——先播 Boss 投掷动作并朝向目标，
        // 再用 MissileSprite 把魔药从 Boss 飞到目标格，到达后才触发魔药效果。
        if (bossSprite() != null) {
            bossSprite().turnTo(pos, cell);
            bossSprite().playThrow();
        }
        final Potion potion;
        try {
            potion = cls.getDeclaredConstructor().newInstance();
            potion.throwSound();
        } catch (Exception ignored) {
            afterSkill();
            return;
        }
        throwStartedThisTurn = true;
        if (sprite != null && sprite.parent != null) {
            ((MissileSprite) sprite.parent.recycle(MissileSprite.class))
                    .reset(sprite, cell, potion, new Callback() {
                        @Override
                        public void call() {
                            applyThrowPotion(potion, cell);
                        }
                    });
        } else {
            // 场景未就绪兜底：直接结算
            applyThrowPotion(potion, cell);
        }
        afterSkill();
    }

    /** 魔药飞抵目标格后结算：对玩家/范围的药效 + Boss 自身的波及伤害；Boss 不保留负面 buff。 */
    private void applyThrowPotion(Potion potion, int cell) {
        if (potion == null) return;
        try {
            potion.shatter(cell);
            checkHeroDeath();
        } catch (Exception ignored) {
        }
        if (!isAlive()) return;
        // Boss 也会受到魔药伤害（若在波及范围内）；但清理/免疫魔药带来的负面 buff
        ArrayList<Buff> negatives = new ArrayList<>();
        for (Buff b : buffs()) {
            if (b.type == Buff.buffType.NEGATIVE) negatives.add(b);
        }
        for (Buff b : negatives) b.detach();
        if (Dungeon.level.distance(pos, cell) <= 3) {
            damage(THROW_SELF_DAMAGE, this, DamageType.MAGIC);
        }
    }

    // ====================== 2.5 碧落黄泉 ======================
    private void startHuangquan() {
        Hero hero = Dungeon.hero;
        if (hero == null) return;
        huangquanUsed = true;
        huangquanActive = true;
        // 玩家丢失所有视野
        Buff.affect(hero, AbsoluteBlindness.class).addLeft(HUANGQUAN_BLIND_TURNS);
        hero.viewDistance = 0;
        Dungeon.observe();
        GameScene.updateFog();
        innerCells = ringCells(pos, 0, HUANGQUAN_INNER_RADIUS);
        outerCells = ringCells(pos, HUANGQUAN_OUTER_MIN, HUANGQUAN_OUTER_MAX);
        action = Action.HUANGQUAN;
        actionTurns = 1;
        // 预警期间用屏幕空间双层警告环（内圈淡紫白/外圈血红紫），玩家失明时也保持可见
        stopHuangquanFx();
        huangquanFx = BzmdrHuangquanFx.play( pos );
        GameScene.flash(COLOR_FLASH_PURPLE);
    }

    private void stopHuangquanFx() {
        if (huangquanFx != null) {
            huangquanFx.stop();
            huangquanFx = null;
        }
    }

    private void ensureHuangquanFx() {
        if (huangquanFx == null) {
            huangquanFx = BzmdrHuangquanFx.play( pos );
        }
    }

    private void tickHuangquan() {
        actionTurns--;
        if (actionTurns > 0) {
            ensureHuangquanFx();
            return;
        }
        Hero hero = Dungeon.hero;
        innerCells = null;
        outerCells = null;
        action = Action.NONE;
        // 结算时关闭预警环，后接斩击/回血/反噬表现
        stopHuangquanFx();
        // 攻击阶段：此时才做环形斩击动画（暂无专属动画，暂用十方斩动画占位）
        if (bossSprite() != null) bossSprite().playTenSlash();
        if (hero != null && hero.isAlive()) {
            int d = Dungeon.level.distance(pos, hero.pos);
            if (d <= HUANGQUAN_INNER_RADIUS) {
                // 内圈命中：Boss 回复所有生命（不回一阶段），清空玩家死亡损伤
                HP = HT;
                // 回血后仍保持二阶段：逻辑阶段不回退，精灵素材也兜底同步为二阶段
                if (bossSprite() != null && !bossSprite().isPhaseTwo()) {
                    bossSprite().syncPhaseTwo( true );
                }
                clearDeathDamage();
                GameScene.flash(0x66E0C8FF);
            } else if (d >= HUANGQUAN_OUTER_MIN && d <= HUANGQUAN_OUTER_MAX) {
                // 外圈命中：玩家立刻 +75% 死亡损伤，Boss 被死气反噬（每次攻击后 -250 生命直至结束）
                addDeathDamage(HUANGQUAN_DEATH_DAMAGE);
                backlash = true;
                GameScene.flash(COLOR_FLASH_PURPLE);
            }
        }
        // 环形斩击结算：整圈紫色光环（紫色主题）
        BzmdrSkillFx.burstRing(pos, 0f, 5.5f, 0.75f);
        huangquanActive = false;
        afterSkill();
    }

    // ====================== 2.6 上行妖星 / 2.7 / 2.8 / 2.9 ======================
    private void startStar() {
        Buff.affect(this, StarCooldown.class, StarCooldown.DURATION);
        starHits = 0;
        starAngles = null;
        starLens = null;
        starWarnCells = null;
        starAim = 0f;
        action = Action.STAR;
        // 5 轮，每轮：预警 1 回合 + 释放 1 回合
        actionTurns = STAR_VOLLEYS * 2;
        // 起始准备阶段只进入状态；上升/攻击动画等到第一段星轨结算时再播
    }

    private void tickStar() {
        actionTurns--;
        if ((actionTurns & 1) == 1) {
            // 2.6 预警回合：只锁定并显示本轮 5 条星轨路径，不造成伤害
            prepareStarVolley();
            return;
        }
        // 2.6 释放回合：按预警时锁定的星轨结算攻击
        releaseStarVolley();
        if (heroDead()) {
            // 玩家已死：不再继续后续星轨/最终审判/末日
            action = Action.NONE;
            return;
        }
        if (actionTurns > 0) return;

        int hits = starHits;
        Hero hero = Dungeon.hero;
        int endPos = hero != null ? hero.pos : pos;
        action = Action.NONE;
        if (hits == 0) {
            // 2.9 末日：全部未命中，原地蓄力 3 回合
            startDoomsday();
            return;
        }
        if (hits >= 2) {
            // 2.8 最终审判：对玩家结束时所在位置 5x5 预警 2 回合，180 法术伤害
            final int[] cells = square(endPos, 5);
            showCells(cells, COLOR_DANGER);
            schedule(cells, JUDGMENT_WARN, COLOR_DANGER, () -> {
                if (bossSprite() != null) bossSprite().playFinalJudgment();
                // 审判落锤：5×5 紫色光爆（与开场同色系）
                BzmdrSkillFx.burstFinalJudgment(cells, 0.85f);
                for (int cell : cells) {
                    Char ch = Actor.findChar(cell);
                    if (isEnemyTarget(ch)) dealSkillDamage(ch, JUDGMENT_DAMAGE);
                }
            });
        }
        if (hits >= STAR_VOLLEYS) {
            // 5 段全部命中：不可选中 + 持续锁定玩家 3 次打击
            startFinalLock();
        } else {
            afterSkill();
        }
    }

    /** 释放一段上行妖星：朝玩家方向 150° 内 5 条直线；命中后触发祸不单行。 */
    /** 2.6 预警回合：锁定并显示本轮 5 条无限距离星轨。 */
    private void prepareStarVolley() {
        Hero hero = Dungeon.hero;
        if (hero == null || !hero.isAlive()) return;
        int w = Dungeon.level.width(), h = Dungeon.level.height();
        int bx = pos % w, by = pos / w;
        int hx = hero.pos % w, hy = hero.pos / w;
        double base = Math.atan2(hy - by, hx - bx);
        float[] angles = new float[STAR_RAYS];
        float[] lens = new float[STAR_RAYS];
        LinkedHashSet<Integer> shown = new LinkedHashSet<>();
        for (int i = 0; i < STAR_RAYS; i++) {
            double ang = base + Math.toRadians(-STAR_RANGE_DEG / 2.0 + i * (STAR_RANGE_DEG / (double) (STAR_RAYS - 1)));
            angles[i] = (float) ang;
            double dx = Math.cos(ang), dy = Math.sin(ang);
            int lastStep = 0;
            // 无限距离：星轨不被 8 格限制、不被墙体截断，延伸到地图边缘
            for (int step = 1; step <= w + h; step++) {
                int x = bx + (int) Math.round(dx * step);
                int y = by + (int) Math.round(dy * step);
                if (x < 0 || x >= w || y < 0 || y >= h) break;
                int cell = x + y * w;
                shown.add(cell);
                lastStep = step;
            }
            lens[i] = lastStep;
        }
        starAim = (float) base;
        starAngles = angles;
        starLens = lens;
        starWarnCells = toIntArray(shown);
        // 预警只显示这一回合
        showCells(starWarnCells, COLOR_WARN);
    }

    /** 2.6 释放回合：使用预警时锁定的星轨进行攻击并触发 2.7 祸不单行。 */
    private void releaseStarVolley() {
        if (starAngles == null || starLens == null || starWarnCells == null) {
            prepareStarVolley();
        }
        if (starAngles == null || starLens == null || starWarnCells == null) return;
        if (bossSprite() != null) bossSprite().playStarAscend();
        BzmdrSkillFx.burstStarVolley(pos, starAngles, starLens, STAR_RANGE_DEG, starAim, STAR_RAYS, 0.50f);
        LinkedHashMap<Char, Integer> hit = new LinkedHashMap<>();
        for (int cell : starWarnCells) {
            Char ch = Actor.findChar(cell);
            if (isEnemyTarget(ch) && !hit.containsKey(ch)) {
                hit.put(ch, cell);
            }
        }
        starAngles = null;
        starLens = null;
        starWarnCells = null;
        starAim = 0f;
        for (Map.Entry<Char, Integer> e : hit.entrySet()) {
            Char ch = e.getKey();
            int at = e.getValue();
            if (heroDead()) break;
            if (!ch.isAlive()) continue;
            if (ch == Dungeon.hero) starHits++;
            dealSkillDamage(ch, STAR_DAMAGE);
            if (heroDead()) break;
            if (!ch.isAlive()) continue;
            // 2.7 祸不单行：对被命中单位所在位置 3x3 锁定并预警 1 回合，随后高额伤害
            final int[] area = square(at, 3);
            showCells(area, COLOR_DANGER);
            schedule(area, 1, COLOR_DANGER, () -> {
                if (heroDead()) return;
                BzmdrSkillFx.burstAftershock(area, 0.55f);
                for (int cell : area) {
                    Char c = Actor.findChar(cell);
                    if (isEnemyTarget(c)) dealSkillDamage(c, AFTERSHOCK_DAMAGE);
                }
            });
        }
    }

    // ====================== 2.8 最终审判锁定 ======================
    private void startFinalLock() {
        finalLockActive = true;
        untargetable = true;
        invisible = 1; // 玩家无法选中/攻击
        if (sprite != null) sprite.visible = false;
        finalStrikeCount = 0;
        finalLockStartTurn = battleTurn;
        Hero hero = Dungeon.hero;
        lockedPos = hero != null ? hero.pos : pos;
        // 锁定开始 Boss 已隐身（不可选中），不在此播攻击动画；每次打击以 burstCross/burstX 表现
    }

    /** 锁定期间每回合：对上回合锁定的位置进行半径 2 的十字或 X 形打击，3 次后重新出现并回复 1000 生命。 */
    private void tickFinalLock() {
        Hero hero = Dungeon.hero;
        if (hero == null || !hero.isAlive()) {
            endFinalLock();
            return;
        }
        if (lockedPos < 0 || !Dungeon.level.insideMap(lockedPos)) lockedPos = hero.pos;
        boolean useX = Random.Int(2) != 0;
        int[] cells = useX ? xShape(lockedPos, LOCK_STRIKE_RADIUS) : cross(lockedPos, LOCK_STRIKE_RADIUS);
        showCells(cells, COLOR_DANGER);
        // 锁定打击：十字/X 紫色光爆（与开场同色系）
        BzmdrSkillFx.burstFinalStrike(cells, useX, 0.55f);
        LinkedHashSet<Char> hit = new LinkedHashSet<>();
        for (int cell : cells) {
            Char ch = Actor.findChar(cell);
            if (isEnemyTarget(ch) && hit.add(ch)) {
                dealSkillDamage(ch, LOCK_STRIKE_DAMAGE);
                if (ch == hero && ch.isAlive()) addDeathDamage(LOCK_STRIKE_DEATH_DAMAGE);
            }
        }
        if (heroDead()) return; // 玩家已死/GameOver：不再继续推进锁定次数或收尾
        finalStrikeCount++;
        lockedPos = hero.pos; // 记录本回合玩家位置，供下回合打击
        if (finalStrikeCount >= LOCK_STRIKE_COUNT) {
            endFinalLock();
        }
    }

    private void endFinalLock() {
        finalLockActive = false;
        untargetable = false;
        invisible = 0;
        if (sprite != null) sprite.visible = true;
        Hero hero = Dungeon.hero;
        int dest = hero != null ? findFreeCellNear(hero.pos, 2) : -1;
        if (dest < 0) dest = findFreeCellNear(pos, 2);
        if (dest >= 0) teleportSelf(dest);
        HP = Math.min(HT, HP + FINAL_LOCK_HEAL);
        if (bossSprite() != null) bossSprite().playFinalJudgment();
        afterSkill();
    }

    // ====================== 2.9 末日 ======================
    private void startDoomsday() {
        action = Action.DOOMSDAY;
        actionTurns = DOOMSDAY_CHARGE;
        doomsdayCells = doomsdayArea();
        if (bossSprite() != null) bossSprite().playDoomsdayCharge();
        BzmdrSkillFx.burstDoomsdayCharge(pos, 2.2f);
        showCells(doomsdayCells, COLOR_DANGER);
    }

    private void tickDoomsday() {
        actionTurns--;
        if (actionTurns > 0) {
            showCells(doomsdayCells, COLOR_DANGER);
            return;
        }
        int[] cells = doomsdayCells;
        doomsdayCells = null;
        action = Action.NONE;
        if (cells != null) {
            LinkedHashSet<Char> hit = new LinkedHashSet<>();
            for (int cell : cells) {
                Char ch = Actor.findChar(cell);
                if (isEnemyTarget(ch)) hit.add(ch);
            }
            for (Char ch : hit) {
                // 可闪避的真实伤害：先命中判定，再造成 180 真实伤害
                dealEvadableTrueDamage(ch, DOOMSDAY_DAMAGE);
            if (heroDead()) break;
            }
        }
        if (bossSprite() != null) bossSprite().playQiBurstSlash();
        // 末日结算：紫色大阵 + 区域光爆（与开场同色系）
        BzmdrSkillFx.burstDoomsday(cells, pos, 1.0f);
        afterSkill();
    }

    /** 每个死亡气息附近 9 格（3x3）的并集。 */
    private int[] doomsdayArea() {
        LinkedHashSet<Integer> cells = new LinkedHashSet<>();
        int len = Dungeon.level.length();
        for (int cell = 0; cell < len; cell++) {
            if (!DeathBreath.isDeathBreathAt(cell)) continue;
            for (int c : square(cell, 3)) {
                if (Dungeon.level.passable[c]) cells.add(c);
            }
        }
        return toIntArray(cells);
    }

    // ====================== 3.0 临终礼物 ======================
    private void startLastGift() {
        if (lastGiftClockFx != null) {
            lastGiftClockFx.stop();
            lastGiftClockFx = null;
        }
        stopHuangquanFx();
        killLastGiftWarningCells();
        lastGiftStarted = true;
        HP = LAST_GIFT_HP;
        action = Action.LAST_GIFT;
        actionTurns = 0;
        skillCells = null;
        innerCells = null;
        outerCells = null;
        doomsdayCells = null;
        pending.clear();
        giftRound = 0;
        Buff.affect(this, Invulnerability.class, 999f);
        if (sprite != null) sprite.visible = true;
        invisible = 0;
        untargetable = false;
        finalLockActive = false;
        startGiftRound();
    }

    private void startGiftRound() {
        Hero hero = Dungeon.hero;
        if (hero == null) return;
        giftRound++;
        giftTurns = LAST_GIFT_WARN;
        actionTurns = LAST_GIFT_WARN;
        safeCell = pickSafeCell(hero.pos);
        // 3.0 预警：只警告场地 EMPTY_SP 地面格；安全点直接不渲染（留空即代表安全区），不再用绿色/红色高亮
        // 全地图倒计时时钟（仅保留 5 个倒计时点）
        if (lastGiftClockFx == null) lastGiftClockFx = BzmdrLastGiftClockFx.play();
        if (lastGiftClockFx != null) lastGiftClockFx.setTurns(LAST_GIFT_WARN);
        // 临终礼物施法动画
        if (bossSprite() != null) bossSprite().playLastGift();
        showLastGiftWarningCells();
        Camera.main.shake(1f, 2f);
    }

    /**
     * 3.0 预警：只警告 AbyssBzmdrBossLevel 场地内的 EMPTY_SP 地面格（安全点除外）。
     * 不铺满全屏，也不警告墙体/其他地形；安全点不渲染任何预警色，留空即代表安全区。
     */
    private int[] giftDangerCells() {
        if (Dungeon.level == null || Dungeon.level.map == null) return new int[0];
        int len = Dungeon.level.length();
        ArrayList<Integer> out = new ArrayList<>(len);
        boolean arena = Dungeon.level instanceof AbyssBzmdrBossLevel;
        for (int cell = 0; cell < len; cell++) {
            if (cell == safeCell) continue;
            if (arena) {
                // 仅场地内的 EMPTY_SP 地面格参与预警
                if (Dungeon.level.map[cell] != Terrain.EMPTY_SP) continue;
            } else {
                // 非该关卡时的兜底：只警告可通行格
                if (Dungeon.level.passable == null || !Dungeon.level.passable[cell]) continue;
            }
            out.add(cell);
        }
        return toIntArray(out);
    }

    private int[] safeArea() {
        if (safeCell < 0) return new int[0];
        return new int[]{safeCell};
    }

    /**
     * 临终礼物预警节奏：每轮只在第 1 回合（倒计时 5）亮一次，第 2~5 回合不再重复。
     * 第 1 轮为教学（常亮到玩家行动后 2.5s 淡出）；第 2 轮起为普通 ColorTargetedCell 自动淡出（2s）。
     */
    private boolean shouldShowLastGiftWarning( int remainingTurns ) {
        return remainingTurns == LAST_GIFT_WARN;
    }

    /**
     * 临终礼物预警区：铺满全场除安全点外的 EMPTY_SP 格，使用 ColorTargetedCell 预警格。
     * 每轮仅第 1 回合亮起：
     * - 第 1 轮教学：常亮到玩家行动结束，再由下一次 Boss 回合触发渐变淡出（2.5s）；
     * - 第 2 轮起：直接使用普通 ColorTargetedCell，生成后自动按 2s 淡出，不再常亮等待玩家行动。
     * 放到特效层并排在局部爆炸之后加入，确保爆炸不会盖住下一轮预警。
     */
    private void showLastGiftWarningCells() {
        // 旧预警若还在，先按原版 ColorTarget 渐变淡出，再铺新预警（新预警在 effects 层后加入，盖在旧渐隐层之上）
        fadeOutLastGiftWarningCells();
        // 场景尚未就绪（读档途中）时不创建，避免留下未挂到 effects 层的“假非空”列表；
        // 之后 tickLastGift 会在场景就绪后补建。
        if (Dungeon.level == null || GameScene.scene == null) return;
        boolean tutorial = giftRound <= 1;
        int[] cells = giftDangerCells();
        for (int cell : cells) {
            if (cell < 0 || cell >= Dungeon.level.length()) continue;
            if (tutorial) {
                // 第 1 轮教学：常亮预警，玩家行动后由 fadeOutLastGiftWarningCells 触发 2.5s 淡出
                ColorTargetedCell c = new ColorTargetedCell(cell, COLOR_LAST_GIFT, true, LAST_GIFT_TUTORIAL_FADE);
                GameScene.effect(c);
                lastGiftWarningCells.add(c);
            } else {
                // 第 2 轮起：普通 ColorTargetedCell，生成即开始自动淡出（2s），不常亮
                GameScene.effect(new ColorTargetedCell(cell, COLOR_LAST_GIFT));
            }
        }
    }

    /** 玩家行动结束/轮次刷新：触发原版 ColorTargetedCell 渐变淡出，而不是瞬间消失。 */
    private void fadeOutLastGiftWarningCells() {
        for (ColorTargetedCell c : lastGiftWarningCells) {
            if (c != null) {
                c.fadeOut();
            }
        }
        lastGiftWarningCells.clear();
    }

    /** 战斗结束/死亡/强行切换时：直接清除仍在常亮的预警格；已在渐隐的格会自行淡出。 */
    private void killLastGiftWarningCells() {
        for (ColorTargetedCell c : lastGiftWarningCells) {
            if (c != null) {
                c.killAndErase();
            }
        }
        lastGiftWarningCells.clear();
    }

    private void tickLastGift() {
        // 跨端共享血量导致上一次 finishBattle 被阻断时的重试：不再重复结算伤害，直接尝试结束战斗
        if (giftRound > LAST_GIFT_ROUNDS) {
            finishBattle();
            return;
        }
        // 第 1 轮教学预警到这里时玩家已经行动过：触发 ColorTarget 渐变淡出（2.5s）；
        // 第 2 轮起是普通 ColorTargetedCell，会自动淡出，不在此处等待清除。
        fadeOutLastGiftWarningCells();
        actionTurns--;
        giftTurns = actionTurns;
        // 地图倒计时时钟同步回合数；读档后缺失时补建
        if (lastGiftClockFx == null) lastGiftClockFx = BzmdrLastGiftClockFx.play();
        if (lastGiftClockFx != null) lastGiftClockFx.setTurns(actionTurns);
        if (actionTurns > 0) {
            // 每轮只在第 1 回合亮起；后续回合不重复
            if (shouldShowLastGiftWarning(actionTurns)) {
                showLastGiftWarningCells();
            }
            return;
        }
        Hero hero = Dungeon.hero;
        // 攻击阶段：本轮结算才播临终礼物动画
        if (bossSprite() != null) bossSprite().playLastGift();
        // 3.0 结算：关闭本轮倒计时时钟，播放死亡波；不处于安全点的单位受 75% 最大生命值真实伤害
        if (lastGiftClockFx != null) {
            lastGiftClockFx.stop();
            lastGiftClockFx = null;
        }
        int burstCenter = hero != null ? hero.pos : pos;
        // 只保留较短的局部 9×9 死亡波：移除全屏爆炸与安全区绿障，避免遮住下一轮安全区范围；
        // 预警格在特效层稍后加入，会盖在局部爆炸之上。
        BzmdrSkillFx.burstLastGiftBlast(burstCenter, 0.65f);
        for (Char ch : Actor.chars().toArray(new Char[0])) {
            if (!isEnemyTarget(ch)) continue;
            if (ch.pos == safeCell) continue;
            ch.damage(Math.max(1, Math.round(ch.HT * LAST_GIFT_DAMAGE_RATIO)), this, DamageType.REAL);
            if (ch == Dungeon.hero) checkHeroDeath();
            if (heroDead()) break;
        }
        if (giftRound < LAST_GIFT_ROUNDS && hero != null && hero.isAlive() && isAlive()) {
            startGiftRound();
        } else {
            finishBattle();
        }
    }

    private void finishBattle() {
        if (lastGiftClockFx != null) {
            lastGiftClockFx.stop();
            lastGiftClockFx = null;
        }
        stopHuangquanFx();
        killLastGiftWarningCells();
        if (!isAlive()) return;
        Buff.detach(this, Invulnerability.class);
        untargetable = false;
        invisible = 0;
        if (sprite != null) sprite.visible = true;
        HP = 0;
        die(this);
        if (isAlive()) {
            // 跨端共享血量暂不允许本地死亡（Boss.die 会把 HP 拉回 1）：恢复临终礼物锁血状态，下回合重试
            lastGiftStarted = true;
            HP = LAST_GIFT_HP;
            Buff.affect(this, Invulnerability.class, 999f);
            action = Action.LAST_GIFT;
            actionTurns = 1;
            giftRound = LAST_GIFT_ROUNDS + 1;
        } else {
            lastGiftStarted = false;
        }
    }

    /**
     * 玩家附近 9x9 区域随机安全点：可走、无单位、无死亡气息、避开入口/出口，
     * 且必须在 5 回合预警内可达（按英雄 8 方向步数 BFS ≤ {@link #SAFE_MOVE_TURNS}）。
     * 若玩家被完全困住/无处可去，则退回玩家当前格（原地不动即安全）。
     */
    private int pickSafeCell(int center) {
        if (center < 0 || center >= Dungeon.level.length()) return center;
        int w = Dungeon.level.width(), h = Dungeon.level.height();
        int entrance = Dungeon.level.entrance();
        int exit = Dungeon.level.exit();
        int[] dist = new int[Dungeon.level.length()];
        Arrays.fill(dist, -1);
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        dist[center] = 0;
        queue.add(center);
        ArrayList<Integer> candidates = new ArrayList<>();
        while (!queue.isEmpty()) {
            int cur = queue.poll();
            int d = dist[cur];
            if (d > 0 && d <= SAFE_MOVE_TURNS) {
                int cx = cur % w, cy = cur / w;
                int hx = center % w, hy = center / w;
                boolean inArea = Math.abs(cx - hx) <= SAFE_RADIUS && Math.abs(cy - hy) <= SAFE_RADIUS;
                if (inArea && cur != pos && cur != entrance && cur != exit
                        && Dungeon.level.passable[cur]
                        && Actor.findChar(cur) == null
                        && !DeathBreath.isDeathBreathAt(cur)) {
                    candidates.add(cur);
                }
            }
            if (d >= SAFE_MOVE_TURNS) continue;
            int cx = cur % w, cy = cur / w;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (dx == 0 && dy == 0) continue;
                    int x = cx + dx, y = cy + dy;
                    if (x < 0 || x >= w || y < 0 || y >= h) continue;
                    int cell = x + y * w;
                    if (dist[cell] != -1) continue;
                    if (!Dungeon.level.passable[cell] || cell == pos) continue;
                    dist[cell] = d + 1;
                    queue.add(cell);
                }
            }
        }
        if (candidates.isEmpty()) {
            // 无路可走/9x9 内全不可用：玩家当前格即为安全点（原地不动可活）
            return center;
        }
        return candidates.get(Random.Int(candidates.size()));
    }

    // ====================== 2.1 巡视 ======================
    private void patrolStep() {
        int w = Dungeon.level.width(), h = Dungeon.level.height();
        int w2 = w / 2, h2 = h / 2;
        for (int attempt = 0; attempt < 4; attempt++) {
            patrolQuadrant = (patrolQuadrant + 1) % 4;
            ArrayList<Integer> candidates = new ArrayList<>();
            for (int cell = 0; cell < Dungeon.level.length(); cell++) {
                if (!Dungeon.level.passable[cell]) continue;
                if (cell == pos || Actor.findChar(cell) != null) continue;
                if (DeathBreath.isDeathBreathAt(cell)) continue;
                int x = cell % w, y = cell / w;
                boolean left = x < w2, top = y < h2;
                boolean match;
                switch (patrolQuadrant) {
                    case 0: match = left && top; break;      // 左上
                    case 1: match = !left && top; break;     // 右上
                    case 2: match = !left && !top; break;    // 右下
                    default: match = left && !top; break;    // 左下
                }
                if (match) candidates.add(cell);
            }
            if (!candidates.isEmpty()) {
                int from = pos;
                int to = candidates.get(Random.Int(candidates.size()));
                teleportSelf(to);
                // 2.1 巡视传送着色器：旧位置消散 + 新位置出现（紫色裂口/收扩环/符文/故障条/鬼火）
                BzmdrSkillFx.burstPatrol(from, 0f, 0.42f);
                BzmdrSkillFx.burstPatrol(to, 1f, 0.42f);
                if (bossSprite() != null) bossSprite().playPhaseTwoFlash();
                return;
            }
        }
    }

    // ====================== 延迟效果与技能推进 ======================
    /** 推进当前技能/动作；返回本回合是否处理了某个进行中的技能/动作。 */
    private boolean tickAction() {
        switch (action) {
            case TEN_SLASH: tickTenSlash(); return true;
            case SWORD_QI: tickSwordQi(); return true;
            case QI_BURST: tickQiBurst(); return true;
            case INTRO: tickIntro(); return true;
            case HUANGQUAN: tickHuangquan(); return true;
            case STAR: tickStar(); return true;
            case DOOMSDAY: tickDoomsday(); return true;
            case LAST_GIFT: tickLastGift(); return true;
            default: return false;
        }
    }

    private void schedule(int[] cells, int turns, int color, Runnable trigger) {
        if (cells == null || cells.length == 0) {
            cells = new int[0];
        }
        showCells(cells, color);
        pending.add(new DelayedAction(cells, Math.max(1, turns), color, trigger));
    }

    private void tickPending() {
        if (pending.isEmpty()) return;
        ArrayList<DelayedAction> due = new ArrayList<>();
        for (DelayedAction d : pending) {
            d.turns--;
            if (d.turns <= 0) {
                due.add(d);
            } else {
                showCells(d.cells, d.color);
            }
        }
        if (due.isEmpty()) return;
        pending.removeAll(due);
        for (DelayedAction d : due) {
            if (heroDead()) break; // 玩家已死：不再继续结算剩余延迟攻击
            if (d.trigger != null) d.trigger.run();
            if (!isAlive() || heroDead()) break;
        }
    }

    // ====================== 显示/几何/位移工具 ======================
    private BZMDRBossSprite bossSprite() {
        return sprite instanceof BZMDRBossSprite ? (BZMDRBossSprite) sprite : null;
    }

    /** 从 from 格指向 to 格的方向角（弧度；x 向右、y 向下，与 atan2/现有剑气方向计算一致）。 */
    private static float aimAt(int from, int to) {
        int w = Dungeon.level.width();
        return (float)Math.atan2((to / w) - (from / w), (to % w) - (from % w));
    }

    /** 用原始色块显示预警范围（每回合刷新；范围提示统一用 ColorTargetedCell）。 */
    private void showCells(int[] cells, int color) {
        if (cells == null || cells.length == 0) return;
        if (Dungeon.hero == null || Dungeon.hero.sprite == null || Dungeon.hero.sprite.parent == null) return;
        int len = Dungeon.level.length();
        for (int cell : cells) {
            if (cell < 0 || cell >= len) continue;
            if (!Dungeon.level.heroFOV[cell]) continue;
            Dungeon.hero.sprite.parent.add(new ColorTargetedCell(cell, color));
        }
    }

    private static int[] toIntArray(Iterable<Integer> cells) {
        ArrayList<Integer> list = new ArrayList<>();
        for (int c : cells) list.add(c);
        int[] out = new int[list.size()];
        for (int i = 0; i < out.length; i++) out[i] = list.get(i);
        return out;
    }

    /** 以 center 为中心的 size x size 方形（size 为奇数）。 */
    private int[] square(int center, int size) {
        int w = Dungeon.level.width(), h = Dungeon.level.height();
        int cx = center % w, cy = center / w;
        int r = size / 2;
        LinkedHashSet<Integer> cells = new LinkedHashSet<>();
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
                int x = cx + dx, y = cy + dy;
                if (x < 0 || x >= w || y < 0 || y >= h) continue;
                cells.add(x + y * w);
            }
        }
        return toIntArray(cells);
    }

    /** 以 center 为中心、半径 r 的十字形（3x3 十字即 r=1）。 */
    private int[] cross(int center, int r) {
        int w = Dungeon.level.width(), h = Dungeon.level.height();
        int cx = center % w, cy = center / w;
        LinkedHashSet<Integer> cells = new LinkedHashSet<>();
        cells.add(center);
        for (int d = 1; d <= r; d++) {
            addIfInside(cells, cx + d, cy, w, h);
            addIfInside(cells, cx - d, cy, w, h);
            addIfInside(cells, cx, cy + d, w, h);
            addIfInside(cells, cx, cy - d, w, h);
        }
        return toIntArray(cells);
    }

    /** 以 center 为中心、半径 r 的 X 形（两条对角线）。 */
    private int[] xShape(int center, int r) {
        int w = Dungeon.level.width(), h = Dungeon.level.height();
        int cx = center % w, cy = center / w;
        LinkedHashSet<Integer> cells = new LinkedHashSet<>();
        cells.add(center);
        for (int d = 1; d <= r; d++) {
            addIfInside(cells, cx + d, cy + d, w, h);
            addIfInside(cells, cx + d, cy - d, w, h);
            addIfInside(cells, cx - d, cy + d, w, h);
            addIfInside(cells, cx - d, cy - d, w, h);
        }
        return toIntArray(cells);
    }

    private static void addIfInside(LinkedHashSet<Integer> cells, int x, int y, int w, int h) {
        if (x < 0 || x >= w || y < 0 || y >= h) return;
        cells.add(x + y * w);
    }

    /** 以 center 为中心、宽 w 高 h 的矩形区域。 */
    private int[] rect(int center, int rw, int rh) {
        int w = Dungeon.level.width(), h = Dungeon.level.height();
        int cx = center % w, cy = center / w;
        LinkedHashSet<Integer> cells = new LinkedHashSet<>();
        for (int dx = -rw / 2; dx <= rw / 2; dx++) {
            for (int dy = -rh / 2; dy <= rh / 2; dy++) {
                addIfInside(cells, cx + dx, cy + dy, w, h);
            }
        }
        return toIntArray(cells);
    }

    /** 以 center 为中心、切比雪夫距离 minD~maxD 的环形区域（用于碧落黄泉预警）。 */
    private int[] ringCells(int center, int minD, int maxD) {
        int w = Dungeon.level.width(), h = Dungeon.level.height();
        int cx = center % w, cy = center / w;
        LinkedHashSet<Integer> cells = new LinkedHashSet<>();
        for (int dx = -maxD; dx <= maxD; dx++) {
            for (int dy = -maxD; dy <= maxD; dy++) {
                int x = cx + dx, y = cy + dy;
                if (x < 0 || x >= w || y < 0 || y >= h) continue;
                int cell = x + y * w;
                int d = Dungeon.level.distance(center, cell);
                if (d >= minD && d <= maxD && Dungeon.level.passable[cell]) {
                    cells.add(cell);
                }
            }
        }
        return toIntArray(cells);
    }

    private int findAdjacentFreeCell(int center) {
        int w = Dungeon.level.width(), h = Dungeon.level.height();
        int cx = center % w, cy = center / w;
        ArrayList<Integer> candidates = new ArrayList<>();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) continue;
                int x = cx + dx, y = cy + dy;
                if (x < 0 || x >= w || y < 0 || y >= h) continue;
                int cell = x + y * w;
                if (!Dungeon.level.passable[cell]) continue;
                if (cell == pos || Actor.findChar(cell) != null) continue;
                candidates.add(cell);
            }
        }
        if (candidates.isEmpty()) return -1;
        return candidates.get(Random.Int(candidates.size()));
    }

    private int findFreeCellNear(int center, int radius) {
        int w = Dungeon.level.width(), h = Dungeon.level.height();
        int cx = center % w, cy = center / w;
        ArrayList<Integer> candidates = new ArrayList<>();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                int x = cx + dx, y = cy + dy;
                if (x < 0 || x >= w || y < 0 || y >= h) continue;
                int cell = x + y * w;
                if (!Dungeon.level.passable[cell]) continue;
                if (cell == pos || Actor.findChar(cell) != null) continue;
                candidates.add(cell);
            }
        }
        if (candidates.isEmpty()) return -1;
        return candidates.get(Random.Int(candidates.size()));
    }

    /** 目标格被占用/不可走时找最近的可走空格（用于位移至某中心）。 */
    private int teleportCellFor(int cell) {
        if (cell < 0 || cell >= Dungeon.level.length()) return -1;
        if (Dungeon.level.passable[cell] && Actor.findChar(cell) == null) return cell;
        int near = findFreeCellNear(cell, 2);
        return near;
    }

    private boolean teleportSelf(int cell) {
        if (cell < 0 || cell >= Dungeon.level.length() || !Dungeon.level.passable[cell]) return false;
        if (cell == pos) return true;
        if (ScrollOfTeleportation.teleportToLocation(this, cell)) return true;
        // 兜底：直接放置
        pos = cell;
        if (sprite != null) sprite.place(cell);
        Dungeon.level.occupyCell(this);
        return true;
    }

    /**
     * 击退玩家至多 power 格（沿 Boss→玩家方向，受地形/单位阻挡）。
     * 返回预期落点（供劲爆开头杀的 5x5 中心使用；实际位移由 WandOfBlastWave 异步完成）。
     */
    private int knockbackHero(int power) {
        Hero hero = Dungeon.hero;
        if (hero == null || !hero.isAlive()) return -1;
        int w = Dungeon.level.width(), h = Dungeon.level.height();
        int bx = pos % w, by = pos / w;
        int hx = hero.pos % w, hy = hero.pos / w;
        int dx = Integer.compare(hx, bx), dy = Integer.compare(hy, by);
        if (dx == 0 && dy == 0) return hero.pos;
        int landing = hero.pos;
        int cx = hx, cy = hy;
        for (int i = 0; i < power; i++) {
            int nx = cx + dx, ny = cy + dy;
            if (nx < 0 || nx >= w || ny < 0 || ny >= h) break;
            int cell = nx + ny * w;
            if (!Dungeon.level.passable[cell] || Actor.findChar(cell) != null) break;
            cx = nx;
            cy = ny;
            landing = cell;
        }
        int farX = Math.max(0, Math.min(w - 1, hx + dx * power));
        int farY = Math.max(0, Math.min(h - 1, hy + dy * power));
        int far = farX + farY * w;
        if (far != hero.pos) {
            try {
                WandOfBlastWave.throwChar(hero, new Ballistica(hero.pos, far, Ballistica.MAGIC_BOLT),
                        power, false, false, this);
            } catch (Exception ignored) {
            }
        }
        return landing;
    }

    // ====================== 死亡收尾 ======================
    @Override
    protected boolean spawnsSmallLeafOnDeath() {
        // BZMDR 不生成 SmallLeafHardDungeon
        return false;
    }

    @Override
    public void die(Object cause) {
        super.die(cause);
        // 跨端共享血量未归零时 Boss.die 会把 HP 拉回 1 并提前返回：此时不做任何收尾
        // （不能 unseal / 标记击败 / 播 bossSlain，否则房主端会提前广播“Boss 已击杀”）
        if (isAlive()) return;
        // 清理自身机制：停止技能、清空死亡气息与无敌/不可选中状态
        pending.clear();
        action = Action.NONE;
        skillCells = null;
        innerCells = null;
        outerCells = null;
        doomsdayCells = null;
        finalLockActive = false;
        untargetable = false;
        invisible = 0;
        lastGiftStarted = false;
        introPending = false;
        Buff.detach(this, Invulnerability.class);
        if (sprite != null) sprite.visible = true;
        if (Dungeon.level != null) {
            DeathBreath.clearAll();
            Dungeon.level.unseal();
            if (Dungeon.level instanceof AbyssBzmdrBossLevel) {
                ((AbyssBzmdrBossLevel) Dungeon.level).onBzmdrDefeated(pos);
            }
        }
        // BZMDR 不显示 BossSlain 结束标题/音效，只执行必要战后清理
        GameScene.bossSlainQuiet();
    }

    // ====================== 开场演出对接（AbyssBzmdrBossLevel + BzmdrIntroFx） ======================

    /**
     * 开场开始：BZMDR 已生成到场地上，进入开战前待机（帧 0..3），不行动/无敌/不注册血条。
     * 由关卡在播放 {@code BzmdrIntroFx} 前调用；随特效一起在镜头中出现。
     */
    public void beginIntro() {
        introPending = true;
        if (sprite instanceof BZMDRBossSprite) {
            ((BZMDRBossSprite) sprite).playPreIdle();
        }
    }

    /** 开场结束：退出待机，恢复正常战斗 AI；随后由关卡调用 {@link #notice()} 完成血条/封门/bossReady。 */
    public void endIntro() {
        introPending = false;
        state = HUNTING;
        enemySeen = false;
    }

    /** 开场落地拔刀（4..14 帧 @10fps = 1.1s）：开战前待机（0..3）→ 拔刀 → 一阶段待机（14..21）。 */
    public void playIntroUnsheathe() {
        if (sprite instanceof BZMDRBossSprite) {
            ((BZMDRBossSprite) sprite).playUnsheathe();
        }
    }

    /**
     * 开场落地时先显示 Boss 血条/封门（不触发 bossReady/震屏）；
     * 血条、拔刀与空间斩完成后还会短暂停驻，finishIntro 调 endIntro()+notice() 才正式开战。
     */
    public void showHealthBarEarly() {
        if (!BossHealthBar.isAssigned()) {
            BossHealthBar.assignBoss(this);
            if (Dungeon.level != null) Dungeon.level.seal();
        }
    }

    @Override
    public void notice() {
        // 场景销毁/精灵尚未就绪（退出游戏、切场景期间）不访问 sprite/UI/镜头，避免 NPE
        if (GameScene.scene == null || sprite == null) return;
        super.notice();
        if (!BossHealthBar.isAssigned()) {
            BossHealthBar.assignBoss(this);
            if (Dungeon.level != null) Dungeon.level.seal();
        }
        // 开场待机中只显示血条/封门；震屏 + bossReady 要等 endIntro 后的 notice（finishIntro）才触发一次，
        // 即：拔刀+血条显示后再停 1 秒，才恢复镜头/解锁并正式开战。
        if (!introPending && !bossReadyAnnounced) {
            bossReadyAnnounced = true;
            Camera.main.shake(1f, 3f);
            GameScene.bossReady();
        }
    }

    // ====================== 存档 ======================
    private static final String PHASE_TWO = "phaseTwo";
    private static final String INTRO_DONE = "introDone";
    private static final String FIRST_ATTACK_DONE = "firstAttackDone";
    private static final String HUANGQUAN_USED = "huangquanUsed";
    private static final String HUANGQUAN_ACTIVE = "huangquanActive";
    private static final String LAST_GIFT = "lastGiftStarted";
    private static final String BACKLASH = "backlash";
    private static final String TOTAL_LOSS = "totalLoss";
    private static final String SPAWNED_BREATH = "spawnedBreath";
    private static final String BATTLE_TURN = "battleTurn";
    private static final String NEXT_MV = "nextMindVision";
    private static final String MV_UNTIL = "mindVisionUntil";
    private static final String GIFT_ROUND = "giftRound";
    private static final String GIFT_TURNS = "giftTurns";
    private static final String SAFE_CELL = "safeCell";
    private static final String PATROL_Q = "patrolQuadrant";
    // 显式持久化技能冷却剩余回合（Buff 自身的 Actor.time 在退出重进/时间基准变化时可能不可靠）
    private static final String CD_FLASH = "persistCdFlash";
    private static final String CD_TEN_SLASH = "persistCdTenSlash";
    private static final String CD_SWORD_QI = "persistCdSwordQi";
    private static final String CD_QI_BURST = "persistCdQiBurst";
    private static final String CD_THROW = "persistCdThrow";
    private static final String CD_STAR = "persistCdStar";

    /** 读取当前技能冷却 Buff 的剩余时间；无 Buff 表示可用（0）。 */
    private float cooldownRemaining(Class<? extends Buff> cls) {
        for (Buff b : buffs()) {
            if (cls.isInstance(b)) {
                return Math.max(0f, b.cooldown());
            }
        }
        return 0f;
    }

    /**
     * 恢复指定技能的冷却。remaining < 0 表示旧存档没有显式字段，保留 Buff 自动恢复的结果。
     * 其余情况以显式剩余时间为准，避免退出重进后冷却被重置。
     */
    private <T extends FlavourBuff> void restoreCooldown(Class<T> cls, float remaining) {
        if (remaining < 0f) return;
        Buff.detach(this, cls);
        if (remaining > 0.01f) {
            Buff.affect(this, cls, remaining);
        }
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(PHASE_TWO, phaseTwo);
        bundle.put(INTRO_DONE, introDone);
        bundle.put(FIRST_ATTACK_DONE, firstAttackDone);
        bundle.put(HUANGQUAN_USED, huangquanUsed);
        bundle.put(HUANGQUAN_ACTIVE, huangquanActive);
        bundle.put(LAST_GIFT, lastGiftStarted);
        bundle.put(BACKLASH, backlash);
        bundle.put(TOTAL_LOSS, totalLoss);
        bundle.put(SPAWNED_BREATH, spawnedBreath);
        bundle.put(BATTLE_TURN, battleTurn);
        bundle.put(NEXT_MV, nextMindVisionTurn);
        bundle.put(MV_UNTIL, mindVisionUntil);
        // 技能冷却由 6 个 Cooling Buff 保存（Boss.storeInBundle/restoreFromBundle 自动处理 buffs），
        // 不再写旧版 cdFlash/cdTenSlash/... 字段。
        bundle.put(GIFT_ROUND, giftRound);
        bundle.put(GIFT_TURNS, giftTurns);
        bundle.put(SAFE_CELL, safeCell);
        bundle.put(PATROL_Q, patrolQuadrant);
        // 显式保存各技能冷却剩余时间
        bundle.put(CD_FLASH, cooldownRemaining(FlashCooldown.class));
        bundle.put(CD_TEN_SLASH, cooldownRemaining(TenSlashCooldown.class));
        bundle.put(CD_SWORD_QI, cooldownRemaining(SwordQiCooldown.class));
        bundle.put(CD_QI_BURST, cooldownRemaining(QiBurstCooldown.class));
        bundle.put(CD_THROW, cooldownRemaining(ThrowCooldown.class));
        bundle.put(CD_STAR, cooldownRemaining(StarCooldown.class));
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        phaseTwo = bundle.getBoolean(PHASE_TWO);
        introDone = bundle.getBoolean(INTRO_DONE);
        if (bundle.contains(FIRST_ATTACK_DONE)) {
            firstAttackDone = bundle.getBoolean(FIRST_ATTACK_DONE);
        } else {
            // 旧存档兼容：血量已低于满血说明已经打过；否则仍视为首次攻击前
            firstAttackDone = HP < HEALTH;
        }
        huangquanUsed = bundle.getBoolean(HUANGQUAN_USED);
        huangquanActive = bundle.getBoolean(HUANGQUAN_ACTIVE);
        lastGiftStarted = bundle.getBoolean(LAST_GIFT);
        backlash = bundle.getBoolean(BACKLASH);
        totalLoss = bundle.getInt(TOTAL_LOSS);
        spawnedBreath = bundle.getInt(SPAWNED_BREATH);
        battleTurn = bundle.getInt(BATTLE_TURN);
        nextMindVisionTurn = bundle.getInt(NEXT_MV);
        mindVisionUntil = bundle.getInt(MV_UNTIL);
        // 冷却由恢复的 Cooling Buff 继续计时；旧档若只含 cdFlash/... 字段则视为冷却结束（可接受）
        giftRound = bundle.getInt(GIFT_ROUND);
        giftTurns = bundle.getInt(GIFT_TURNS);
        safeCell = bundle.getInt(SAFE_CELL);
        patrolQuadrant = bundle.getInt(PATROL_Q);
        // 冷却持久化：新存档以显式剩余时间为准；旧存档没有字段时保留 Buff 自动恢复的结果
        restoreCooldown(FlashCooldown.class, bundle.contains(CD_FLASH) ? bundle.getFloat(CD_FLASH) : -1f);
        restoreCooldown(TenSlashCooldown.class, bundle.contains(CD_TEN_SLASH) ? bundle.getFloat(CD_TEN_SLASH) : -1f);
        restoreCooldown(SwordQiCooldown.class, bundle.contains(CD_SWORD_QI) ? bundle.getFloat(CD_SWORD_QI) : -1f);
        restoreCooldown(QiBurstCooldown.class, bundle.contains(CD_QI_BURST) ? bundle.getFloat(CD_QI_BURST) : -1f);
        restoreCooldown(ThrowCooldown.class, bundle.contains(CD_THROW) ? bundle.getFloat(CD_THROW) : -1f);
        restoreCooldown(StarCooldown.class, bundle.contains(CD_STAR) ? bundle.getFloat(CD_STAR) : -1f);
        // 技能/延迟效果不持久化：读档后从空闲状态继续，避免半截状态卡死
        pending.clear();
        action = Action.NONE;
        skillCells = null;
        innerCells = null;
        outerCells = null;
        doomsdayCells = null;
        finalLockActive = false;
        untargetable = false;
        invisible = 0;
        if (sprite != null) sprite.visible = true;
        if (nextMindVisionTurn <= 0) nextMindVisionTurn = battleTurn + MIND_VISION_INTERVAL;
        if (phaseTwo) {
            for (Class c : NON_DAMAGE_DEBUFFS) immunities.add(c);
            weaponLvl = weaponLvl();
            armorLvl = armorLvl();
            // 读档/旧存档：确保二阶段“平衡”Buff 存在并刷新显示
            Buff.affect(this, Balance.class);
            BuffIndicator.refreshBoss();
            // 若精灵已存在，立即同步二阶段素材帧；若尚未 link，则由 BZMDRBossSprite.link 兜底
            if (sprite instanceof BZMDRBossSprite) {
                ((BZMDRBossSprite) sprite).syncPhaseTwo( true );
            }
        }
        if (lastGiftStarted) {
            HP = LAST_GIFT_HP;
            Buff.affect(this, Invulnerability.class, 999f);
            action = Action.LAST_GIFT;
            actionTurns = Math.max(1, giftTurns > 0 ? giftTurns : LAST_GIFT_WARN);
            if (safeCell < 0 && Dungeon.hero != null) safeCell = pickSafeCell(Dungeon.hero.pos);
            // 读档回到临终礼物时恢复地图倒计时；若正处于第 1/3 回合则补一次预警
            if (lastGiftClockFx == null) lastGiftClockFx = BzmdrLastGiftClockFx.play();
            if (lastGiftClockFx != null) lastGiftClockFx.setTurns(actionTurns);
            // 每轮仅第 1 回合亮起：读档时若正处该回合则恢复（首轮常亮教学；第2轮起普通自动淡出）
            if (shouldShowLastGiftWarning(actionTurns)) {
                showLastGiftWarningCells();
            }
        } else if (huangquanActive && phaseTwo) {
            // 碧落黄泉预警回合读档：恢复环形预警，下一回合照常结算（避免读档逃掉 2.5）
            action = Action.HUANGQUAN;
            actionTurns = 1;
            innerCells = ringCells(pos, 0, HUANGQUAN_INNER_RADIUS);
            outerCells = ringCells(pos, HUANGQUAN_OUTER_MIN, HUANGQUAN_OUTER_MAX);
            // 读档回到碧落黄泉预警时恢复双层警告环
            stopHuangquanFx();
            ensureHuangquanFx();
        }
    }

    // ====================== 技能冷却 Buff（显示在 Boss 血条下方，风格同 Egret） ======================
    // 每个冷却 Buff 只计时：FlavourBuff 自动递减 cooldown / 显示剩余回合 / 在血条下方显示 BuffIndicator.TIME 图标；
    // 颜色区分技能（紫/血红/淡紫/橙红/金橙/星蓝）。Buff 随 Boss 存档自动保存（Boss.storeInBundle 存 buffs）。
    // 开场演出（Hero.transforming 暂停世界）与读档不消耗冷却；进入二阶段时清掉一阶段冷却。

    /** 1.1 闪现（含其触发的十方斩）冷却。 */
    public static class FlashCooldown extends FlavourBuff {
        {
            type = buffType.POSITIVE;
        }

        public static final float DURATION = FLASH_CD;

        @Override
        public int icon() {
            return BuffIndicator.TIME;
        }

        @Override
        public void tintIcon(Image icon) {
            icon.hardlight(0x9B6BFF);
        }

        @Override
        public float iconFadePercent() {
            return Math.max(0, (DURATION - visualcooldown()) / DURATION);
        }
    }

    /** 1.2 十方斩冷却。 */
    public static class TenSlashCooldown extends FlavourBuff {
        {
            type = buffType.POSITIVE;
        }

        public static final float DURATION = TEN_SLASH_CD;

        @Override
        public int icon() {
            return BuffIndicator.TIME;
        }

        @Override
        public void tintIcon(Image icon) {
            icon.hardlight(0xB07AFF);
        }

        @Override
        public float iconFadePercent() {
            return Math.max(0, (DURATION - visualcooldown()) / DURATION);
        }
    }

    /** 1.4 剑气冷却。 */
    public static class SwordQiCooldown extends FlavourBuff {
        {
            type = buffType.POSITIVE;
        }

        public static final float DURATION = SWORD_QI_CD;

        @Override
        public int icon() {
            return BuffIndicator.TIME;
        }

        @Override
        public void tintIcon(Image icon) {
            icon.hardlight(0xC9A6FF);
        }

        @Override
        public float iconFadePercent() {
            return Math.max(0, (DURATION - visualcooldown()) / DURATION);
        }
    }

    /** 2.2 气爆斩冷却。 */
    public static class QiBurstCooldown extends FlavourBuff {
        {
            type = buffType.POSITIVE;
        }

        public static final float DURATION = QI_BURST_CD;

        @Override
        public int icon() {
            return BuffIndicator.TIME;
        }

        @Override
        public void tintIcon(Image icon) {
            icon.hardlight(0x8A6BFF);
        }

        @Override
        public float iconFadePercent() {
            return Math.max(0, (DURATION - visualcooldown()) / DURATION);
        }
    }

    /** 2.4 魔药投掷冷却。 */
    public static class ThrowCooldown extends FlavourBuff {
        {
            type = buffType.POSITIVE;
        }

        public static final float DURATION = THROW_CD;

        @Override
        public int icon() {
            return BuffIndicator.TIME;
        }

        @Override
        public void tintIcon(Image icon) {
            icon.hardlight(0xA06BFF);
        }

        @Override
        public float iconFadePercent() {
            return Math.max(0, (DURATION - visualcooldown()) / DURATION);
        }
    }

    /** 2.6 上行妖星冷却。 */
    public static class StarCooldown extends FlavourBuff {
        {
            type = buffType.POSITIVE;
        }

        public static final float DURATION = STAR_CD;

        @Override
        public int icon() {
            return BuffIndicator.TIME;
        }

        @Override
        public void tintIcon(Image icon) {
            icon.hardlight(0x8B7BFF);
        }

        @Override
        public float iconFadePercent() {
            return Math.max(0, (DURATION - visualcooldown()) / DURATION);
        }
    }

    /**
     * 平衡（二阶段常驻 Buff）：移动速度/攻速同步玩家当前最高值且至少为 1（技能释放不受影响）；
     * 玩家武器每 1 级给 Bzmdr +1~1 攻击，玩家护甲每 1 级给 Bzmdr +1~1 防御。
     * 数值由 damageRoll/drRoll/speed/attackDelay 提供，这里负责显示图标与说明。
     */
    public static class Balance extends Buff {
        {
            type = buffType.POSITIVE;
        }

        @Override
        public int icon() {
            return BuffIndicator.BALACE;
        }

        @Override
        public String desc() {
            BZMDR boss = target instanceof BZMDR ? (BZMDR)target : null;
            if (boss == null) {
                return Messages.get( this, "desc", "?", "?", 0, 0, 0, 0, 0, 0 );
            }
            int wl = boss.weaponLvl();
            int al = boss.armorLvl();
            return Messages.get( this, "desc",
                    String.format( Locale.US, "%.2f", boss.speed() ),
                    String.format( Locale.US, "%.2f", boss.attackDelay() ),
                    wl, wl, wl, al, al, al );
        }
    }
}
