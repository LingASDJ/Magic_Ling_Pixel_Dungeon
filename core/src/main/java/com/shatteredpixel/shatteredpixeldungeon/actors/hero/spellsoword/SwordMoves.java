package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.custom.buffs.ZeroDefense;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CircleArc;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.InsightDangerFx;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.MoonBladeFx;
import com.shatteredpixel.shatteredpixeldungeon.effects.RedBurstFx;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.SwordSlashFx;
import com.shatteredpixel.shatteredpixeldungeon.effects.Wound;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FrostFlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.ImperialExorcism;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;

/**
 * 奥法剑圣的6个剑招。数值均按“消耗前的剑意”结算。
 */
public class SwordMoves {

    /// 识破
    public static final int INSIGHT = 0;
    /// 振刀
    public static final int PARRY = 1;
    /// 月牙
    public static final int MOON = 2;
    /// 澪一
    public static final int MIO = 3;
    /// 霜烬
    public static final int FROST_ASH = 4;
    /// 奥义
    public static final int ULTIMATE = 5;

    public static final int INSIGHT_DURATION = 2;
    public static final int INSIGHT_STOP_DURATION = 2;
    public static final int INSIGHT_ULT_STOP_DURATION = 4;
    /// 识破成功时奖励的剑意
    public static final int INSIGHT_SUCCESS_WILL_GAIN = 2;

    public static final int PARRY_DURATION = 1;
    public static final int PARRY_COUNTER_MULT = 2;
    public static final int PARRY_ULT_DAMAGE_MULT = 2;
    public static final int PARRY_PARALYSIS_DURATION = 3;
    public static final int PARRY_ULT_HEX_DURATION = 3;

    public static final int MOON_MIN_DAMAGE = 12;
    public static final int MOON_MAX_DAMAGE = 36;
    public static final int MOON_MIN_WILL_MULT = 1;
    public static final int MOON_MAX_WILL_MULT = 3;
    /// 月牙命中后额外获得的剑意
    public static final int MOON_HIT_WILL_GAIN = 3;

    public static final int MIO_MIN_DAMAGE = 20;
    public static final int MIO_MAX_DAMAGE = 50;
    public static final int MIO_USES = 2;

    public static final int FROST_ASH_BASE_HP_PERCENT = 30;
    public static final int FROST_ASH_WILL_REDUCTION_PERCENT = 1;
    public static final int FROST_ASH_RADIUS = 3;
    public static final int FROST_ASH_SHIELD_DECAY = 1;
    public static final int FROST_ASH_DEBUFF_DURATION = 10;

    public static int manaCost(int index){
        switch (index){
            case INSIGHT: return 6;
            case PARRY: return 6;
            case MOON: return 9;
            case MIO: return 15;
            case FROST_ASH: return 0;
            default: return 0;
        }
    }

    public static int cooldown(int index){
        switch (index){
            case INSIGHT: return 15;
            case PARRY: return 15;
            case MOON: return 10;
            case MIO: return 30;
            case FROST_ASH: return 20;
            default: return 0;
        }
    }

    public static boolean isUltimate(Hero hero){
        return hero != null && hero.buff(ArcaneSwordSaintUltimate.class) != null;
    }
    public static int moonMinDamage(int will){
        return MOON_MIN_DAMAGE + will * MOON_MIN_WILL_MULT;
    }
    public static int moonMaxDamage(int will){
        return MOON_MAX_DAMAGE + will * MOON_MAX_WILL_MULT;
    }
    public static int parryCounterMin(Hero hero){
        if (hero == null) return 0;
        return hero.STR * (isUltimate(hero) ? PARRY_ULT_DAMAGE_MULT : 1);
    }
    public static int parryCounterMax(Hero hero){
        if (hero == null) return 0;
        return hero.STR * PARRY_COUNTER_MULT
                * (isUltimate(hero) ? PARRY_ULT_DAMAGE_MULT : 1);
    }
    public static int frostAshDebuffDuration(boolean ultimate){
        return ultimate ? FROST_ASH_DEBUFF_DURATION * 2 : FROST_ASH_DEBUFF_DURATION;
    }
    public static int ultimateDuration(int maxWill){
        return Math.max(1, maxWill / 2);
    }
    public static int ultimateCooldown(int maxWill){
        return maxWill * 5;
    }
    public static int ultimateManaRefund(int maxWill){
        return maxWill / 3;
    }
    /**
     * 剑心通明：释放剑招后直接补足的剑意。
     * +2/+3 级额外获得的 1 点魔力还会经剑圣被动（每获得1魔力+1剑意）
     * 带来 1 点剑意，所以这里补足后每次剑招额外获得的剑意合计为 1/2/3。
     */
    public static int swordMindDirectWill(int mind){
        if (mind <= 0) return 0;
        return mind >= 3 ? 2 : 1;
    }
    public static String description(Hero hero, SwordWill will, int index){
        int willValue = will == null ? 0 : (int)will.getWill();
        int maxWill = will == null ? SwordWill.BASE_MAX : will.maxWill();
        switch (index){
            case INSIGHT:
                return Messages.get(SwordMoves.class, "desc_0");
            case PARRY:
                return Messages.get(SwordMoves.class, "desc_1",
                        parryCounterMin(hero), parryCounterMax(hero));
            case MOON:
                return Messages.get(SwordMoves.class, "desc_2",
                        moonMinDamage(willValue), moonMaxDamage(willValue));
            case MIO:
                return Messages.get(SwordMoves.class, "desc_3");
            case FROST_ASH:
                return Messages.get(SwordMoves.class, "desc_4");
            case ULTIMATE:
                return Messages.get(SwordMoves.class, "desc_5",
                        ultimateDuration(maxWill), ultimateManaRefund(maxWill),
                        ultimateCooldown(maxWill), maxWill);
            default:
                return "";
        }
    }

    public static String ultimateDescription(SwordWill will, int index){
        switch (index){
            case INSIGHT:
                return Messages.get(SwordMoves.class, "ult_desc_0");
            case PARRY:
                return Messages.get(SwordMoves.class, "ult_desc_1");
            case MOON:
                return Messages.get(SwordMoves.class, "ult_desc_2");
            case MIO:
                return Messages.get(SwordMoves.class, "ult_desc_3");
            case FROST_ASH:
                return Messages.get(SwordMoves.class, "ult_desc_4");
            case ULTIMATE:
                return "";
            default:
                return "";
        }
    }

    /// 御前除魔（或被它转移过的武器）：冰澪附魔期间，消耗剑意的攻击不消耗回合
    public static boolean freeAttackTurn(Hero hero){
        if (hero.subClass != HeroSubClass.ARCANE_SWORD_SAINT) return false;
        if (hero.buff(MagicPower.MagicPowerIceMagic.class) == null) return false;
        return ImperialExorcism.isImperial(hero.belongings.attackingWeapon());
    }

    public static void use(Hero hero, int index){
        if (hero == null || !hero.ready) return;
        MagicPower mp = hero.buff(MagicPower.class);
        if (mp == null) return;

        SwordCooldowns cds = Buff.affect(hero, SwordCooldowns.class);
        if (cds.get(index) > 0) {
            GLog.w(Messages.get(SwordMoves.class, "cooldown", cds.get(index)));
            return;
        }

        if (index == ULTIMATE) {
            SwordWill will = Buff.affect(hero, SwordWill.class);
            if (hero.buff(ArcaneSwordSaintUltimate.class) != null) {
                GLog.w(Messages.get(SwordMoves.class, "ultimate_active"));
                return;
            }
            if (will.getWill() < will.maxWill()) {
                GLog.w(Messages.get(SwordMoves.class, "ultimate_need_will"));
                return;
            }
            activateUltimate(hero, will);
            return;
        }

        if (index == MIO && isUltimate(hero)) {
            ArcaneSwordSaintUltimate ult = hero.buff(ArcaneSwordSaintUltimate.class);
            if (ult == null || ult.mioUses() <= 0) {
                GLog.w(Messages.get(SwordMoves.class, "mio_no_use"));
                return;
            }
            // 奥义强化下的澪一不消耗魔力
            targetAndCast(hero, index, mp, cds);
            return;
        }

        if (mp.getMagic() < manaCost(index)) {
            GLog.w(Messages.get(MagicPower.class, "no_magic"));
            return;
        }

        if (index == MOON || index == MIO) {
            targetAndCast(hero, index, mp, cds);
        } else {
            cast(hero, index, mp, cds, hero.pos);
        }
    }

    private static void targetAndCast(final Hero hero, final int index,
                                      final MagicPower mp,
                                      final SwordCooldowns cds) {
        GameScene.selectCell(new CellSelector.Listener() {
            @Override
            public void onSelect(Integer cell) {
                if (cell == null || !hero.ready) return;

                Char target = firstEnemyOnPath(hero, cell);
                // 澪一的攻击距离等于英雄当前近战攻击距离
                // 澪一必须有一个合法目标；没有目标时不进入 cast，避免白扣剑意和魔力
                if (index == MIO) {
                    if (target == null) {
                        return;
                    }
                    if (!hero.canAttack(target)) {
                        GLog.w(Messages.get(SwordMoves.class, "mio_out_of_range"));
                        return;
                    }
                }
                int attackPos = target == null ? cell : target.pos;

                hero.sprite.attack(attackPos, new Callback() {
                    @Override
                    public void call() {
                        if (!hero.isAlive()) {
                            hero.next();
                            return;
                        }
                        cast(hero, index, mp, cds, cell);
                    }
                });
                hero.busy();
            }

            @Override
            public String prompt() {
                return Messages.get(SwordMoves.class,
                        index == MOON ? "prompt_moon" : "prompt_mio");
            }
        });
    }

    private static void cast(Hero hero, int index, MagicPower mp, SwordCooldowns cds, int cell){
        SwordWill willBuff = Buff.affect(hero, SwordWill.class);
        int will = (int) willBuff.getWill();
        boolean ultimate = isUltimate(hero);

        boolean consumeWill = index != INSIGHT && index != PARRY;
        // 本次施放实际消耗的剑意，月牙命中后需要原样返还
        float spentWill = 0f;
        // 识破、振刀只消耗魔力，不消耗剑意
        if (!ultimate && consumeWill) {
            spentWill = willBuff.spendAll();
        }

        boolean refreshedMio = false;
        switch (index){
            case INSIGHT:
                castInsight(hero, mp, ultimate);
                break;
            case PARRY:
                castParry(hero, mp, ultimate);
                break;
            case MOON:
                // 月牙像投掷武器一样：先发射月牙剑气，抵达目标时再结算伤害与收尾
                castMoonDeferred(hero, mp, cds, ultimate, will, spentWill, cell);
                return;
            case MIO:
                refreshedMio = castMio(hero, mp, ultimate, will, cell);
                break;
            case FROST_ASH:
                castFrostAsh(hero, mp, ultimate, will);
                break;
            default:
                return;
        }

        finishCast(hero, mp, cds, index, ultimate, refreshedMio);
    }

    /** 剑招的收尾：进入冷却、结算剑心通明、消耗回合 */
    private static void finishCast(Hero hero, MagicPower mp, SwordCooldowns cds,
                                   int index, boolean ultimate, boolean refreshedMio) {
        int cd = cooldown(index);
        if (index == MIO && (ultimate || refreshedMio)) {
            cd = 0;
        }
        cds.set(index, cd);

        // 剑心通明：释放剑招时额外获得魔力与剑意
        int swordMind = hero.pointsInTalent(Talent.SWORD_MIND);
        if (swordMind > 0) {
            if (swordMind >= 2) {
                // 额外获得的 1 点魔力，会经剑圣被动（每获得1魔力+1剑意）带来 1 点剑意
                mp.getCountMagic(1, true);
            }
            // 再补足其余剑意，使本次剑招额外获得的剑意合计为 1/2/3
            SwordWill mindWill = hero.buff(SwordWill.class);
            if (mindWill != null) {
                mindWill.addWill(swordMindDirectWill(swordMind));
            }
        }

        // 回合消耗
        boolean noTurn = (index == MIO);
        if ((index == MOON || index == FROST_ASH) && freeAttackTurn(hero)) {
            noTurn = true;
        }
        if (index == MOON && ultimate) {
            noTurn = true;
        }
        if (!noTurn) {
            // 识破奥义：剑招不会使时停提前结束
            Swiftthistle.TimeBubble bubble =
                    hero.buff(Swiftthistle.TimeBubble.class);
            float bubbleLeft = bubble == null ? -1f : bubble.left();
            hero.spendAndNext(Actor.TICK);
            if (ultimate && bubble != null && bubbleLeft >= 0f) {
                bubble.setLeft(bubbleLeft);
            }
        } else {
            // 不消耗回合的剑招必须清除当前 Actor，否则会卡死
            hero.next();
        }
    }

    private static int castInsight(Hero hero, MagicPower mp, boolean ultimate){
        mp.usedMagic(manaCost(INSIGHT),false);
        Buff.affect(hero, SwordInsight.class, INSIGHT_DURATION);
        GLog.p(Messages.get(SwordMoves.class, "insight_ready"));
        fxInsightReady(hero);
        return 0;
    }

    private static int castParry(Hero hero, MagicPower mp, boolean ultimate){
        mp.usedMagic(manaCost(PARRY),false);
        Buff.affect(hero, SwordParry.class, PARRY_DURATION);
        GLog.p(Messages.get(SwordMoves.class, "parry_ready"));
        fxParryReady(hero);
        return 0;
    }

    /**
     * 月牙：像投掷武器一样先发射月牙剑气，剑气抵达目标后才结算伤害、魔力、
     * 剑意返还和回合/冷却，避免出现“伤害已经结算，剑气还在飞”的错位。
     */
    private static void castMoonDeferred(Hero hero, MagicPower mp, SwordCooldowns cds,
                                         boolean ultimate, int will, float spentWill, int cell) {
        final Char target = firstEnemyOnPath(hero, cell);
        final int targetCell = target == null ? cell : target.pos;

        Callback onArrive = new Callback() {
            @Override
            public void call() {
                if (!hero.isAlive()) {
                    hero.next();
                    return;
                }
                resolveMoon(hero, mp, cds, ultimate, will, spentWill, target, targetCell);
            }
        };

        // 极少数无法创建弹体（例如没有场景/精灵）的情况下直接结算，
        // 避免英雄一直处于 busy 状态
        if (!fxMoonCast(hero, target, targetCell, onArrive)) {
            onArrive.call();
        }
    }

    /** 剑气抵达后的结算：伤害、魔力消耗、命中返还剑意/额外剑意、命中特效，最后走通用的剑招收尾 */
    private static void resolveMoon(Hero hero, MagicPower mp, SwordCooldowns cds,
                                    boolean ultimate, int will, float spentWill,
                                    Char target, int targetCell) {
        int dmg = Random.NormalIntRange(moonMinDamage(will), moonMaxDamage(will));
        // 月牙是近战（物理）伤害，奥义时变为真实伤害
        Char.DamageType type = ultimate ? Char.DamageType.REAL : Char.DamageType.PHYSICAL;
        boolean hit = target != null && hero.attack(target, 0f, dmg, 1f, type);

        // 攻击流程会消耗剑意，所以魔力消耗在攻击后结算，
        // 否则本次消耗魔力获得的剑意会被这次剑招攻击再次消耗。
        mp.usedMagic(manaCost(MOON), false);

        if (hit) {
            // 月牙命中：返还本次施放消耗的剑意，并额外获得3点剑意
            SwordWill willBuff = hero.buff(SwordWill.class);
            if (willBuff != null) {
                willBuff.addWill(spentWill + MOON_HIT_WILL_GAIN);
            }
            fxMoonHit(target, ultimate);
            if (ultimate) {
                GLog.i(Messages.get(SwordMoves.class, "moon_true_damage"));
            }
        } else {
            // 剑气落空：只在落点留下一小撮粒子
            Splash.at(targetCell, FX_ICE, 4);
        }

        finishCast(hero, mp, cds, MOON, ultimate, false);
    }

    private static boolean castMio(Hero hero, MagicPower mp, boolean ultimate, int will, int cell) {
        ArcaneSwordSaintUltimate ult = hero.buff(ArcaneSwordSaintUltimate.class);

        if (ultimate) {
            if (ult == null || ult.mioUses() <= 0) {
                GLog.w(Messages.get(SwordMoves.class, "mio_no_use"));
                return false;
            }
            ult.useMio();
        }

        Char target = firstEnemyOnPath(hero, cell);
        if (target != null && !hero.canAttack(target)) {
            target = null;
        }
        int dmg = Random.NormalIntRange(MIO_MIN_DAMAGE, MIO_MAX_DAMAGE);
        Char.DamageType type = Char.DamageType.MAGIC;
        // 迅如雷霆的一击：目标格上炸开雷光
        fxMioCast(hero, target, cell, ultimate);

        boolean hit = target != null && hero.attack(target, 0f, dmg, 1f, type);
        // 非奥义澪一在这里实际扣除魔力；放在攻击后，
        // 避免“消耗魔力获得剑意”的新剑意被本次攻击立刻消耗。
        if (!ultimate) {
            mp.usedMagic(manaCost(MIO), false);
        }

        boolean refreshed = false;
        if (hit) {
            Splash.at(target.pos, FX_MIO_LIGHT, 6);

            if (!target.isAlive()) {
                if (ultimate) {
                    ult.refreshMio();
                } else {
                    SwordWill willBuff = hero.buff(SwordWill.class);
                    if (willBuff != null) {
                        willBuff.addWill(will);
                    }
                }

                refreshed = true;
                GLog.p(Messages.get(SwordMoves.class, "mio_refresh"));
                fxMioRefresh(hero, target);
            }
        }
        return refreshed;
    }

    private static int castFrostAsh(Hero hero, MagicPower mp, boolean ultimate, int will){
        // 伤害只看最大生命值，不受剑意减免或实际扣血上限影响
        int damage = Math.round(hero.HT * (FROST_ASH_BASE_HP_PERCENT / 100f));
        // 实际血量消耗：每1点剑意降低1%，并且至少保留1点生命
        int hpCost = Math.round(hero.HT * (FROST_ASH_BASE_HP_PERCENT / 100f)
                * Math.max(0f, 1f - (FROST_ASH_WILL_REDUCTION_PERCENT / 100f) * will));
        hpCost = Math.min(hpCost, Math.max(0, hero.HP - 1));
        if (hpCost > 0) {
            hero.HP -= hpCost;
            hero.sprite.showStatus(0xFF6666, "-" + hpCost);
        }

        // 恶魔之血撒向四周：全屏范围冲击波与血雾
        fxFrostAsh(hero, ultimate);

        int total = 0;
        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (mob.alignment == Char.Alignment.ENEMY
                    && inSquare(hero.pos, mob.pos, FROST_ASH_RADIUS)) {
                mob.damage(damage, hero, Char.DamageType.REAL);
                total += damage;
                int duration = frostAshDebuffDuration(ultimate);
                Buff.affect(mob, Weakness.class, duration);
                Buff.affect(mob, ZeroDefense.class, duration);
                Buff.affect(mob, Paralysis.class, duration);
                Buff.affect(mob, Chill.class, duration);
                Splash.at(mob.pos, FX_BLOOD, 8);
                fxParticlesAt(mob.pos, FrostFlameParticle.FACTORY, ultimate ? 6 : 4);
            }
        }
        if (total > 0) {
            Buff.affect(hero, FrostAshShield.class).incShield(total);
            Splash.at(hero.pos, FX_BLOOD_LIGHT, 8);
        }
        GLog.p(Messages.get(SwordMoves.class, "frost_ash"));
        return will;
    }

    private static void activateUltimate(Hero hero, SwordWill will){
        int max = will.maxWill();
        int duration = ultimateDuration(max);
        Buff.affect(hero, ArcaneSwordSaintUltimate.class, duration);
        SwordCooldowns cds = Buff.affect(hero, SwordCooldowns.class);
        for (int i = 0; i < SwordCooldowns.COUNT - 1; i++) {cds.set(i, 0);}
        cds.set(ULTIMATE, 0); // 持续期间不冷却
        GLog.p(Messages.get(SwordMoves.class, "ultimate_on", duration));
        fxUltimateOn(hero);
    }

    private static Char firstEnemyOnPath(Hero hero, int cell){
        Ballistica beam =
                new Ballistica(
                        hero.pos, cell,
                        Ballistica.PROJECTILE);
        for (int c : beam.subPath(1, beam.dist)) {
            Char ch = Actor.findChar(c);
            if (ch != null && ch != hero && (ch.alignment == Char.Alignment.ENEMY || (ch instanceof Mimic && ch.alignment == Char.Alignment.NEUTRAL))) {
                return ch;
            }
        }
        return null;
    }

    private static boolean inSquare(int a, int b, int radius){
        int w = Dungeon.level.width();
        int ax = a % w, ay = a / w;
        int bx = b % w, by = b / w;
        return Math.abs(ax - bx) <= radius && Math.abs(ay - by) <= radius;
    }

    /// 供 UI/提示使用的描述片段
    public static String costText(int index){
        int cost = manaCost(index);
        return cost > 0 ? cost + Messages.get(SwordMoves.class, "unit_mana") : Messages.get(SwordMoves.class, "no_cost");
    }

    public static String cooldownText(Hero hero, int index){
        SwordCooldowns cds = hero.buff(SwordCooldowns.class);
        if (index == ULTIMATE) return "";
        int cd = cds == null ? 0 : cds.get(index);
        if (cd > 0) return Messages.get(SwordMoves.class, "cooling", cd);
        return Messages.get(SwordMoves.class, "ready");
    }

    // ===== 剑招视觉/音效 =====

    /** 奥法剑圣的配色：冰蓝是底色，金色用于振刀预备，红色用于振刀触发/识破危字/霜烬，蓝紫用于澪一。 */
    private static final int FX_ICE = 0x9BD9FF;
    private static final int FX_ICE_LIGHT = 0xE0F0FF;
    private static final int FX_PARRY = 0xFFE066;
    private static final int FX_PARRY_RED = 0xFF2A2A;
    private static final int FX_DANGER = 0xFF2626;
    private static final int FX_BLOOD = 0xFF2A2A;
    private static final int FX_BLOOD_LIGHT = 0xFF9A9A;
    private static final int FX_MIO = 0xB58CFF;
    private static final int FX_MIO_LIGHT = 0xE0D0FF;

    /** 在角色身上加一圈发光光环 */
    private static void fxFlare(Char ch, int rays, float radius, int color, float duration) {
        if (ch != null && ch.sprite != null && ch.sprite.parent != null) {
            new Flare(rays, radius).color(color, true).show(ch.sprite, duration);
        }
    }

    /** 在指定格中心加一圈发光光环 */
    private static void fxFlareAt(Char anchor, int cell, int rays, float radius, int color, float duration) {
        if (anchor != null && anchor.sprite != null && anchor.sprite.parent != null) {
            new Flare(rays, radius).color(color, true).show(
                    anchor.sprite.parent, DungeonTilemap.tileCenterToWorld(cell), duration);
        }
    }

    /** 在角色中心爆出一组粒子 */
    private static void fxParticles(Char ch, Emitter.Factory factory, int count) {
        if (ch != null && ch.sprite != null) {
            Emitter emitter = ch.sprite.emitter();
            if (emitter != null) emitter.burst(factory, count);
        }
    }

    /** 在指定格中心爆出一组粒子 */
    private static void fxParticlesAt(int cell, Emitter.Factory factory, int count) {
        if (GameScene.scene == null) return;
        Emitter emitter = CellEmitter.center(cell);
        if (emitter != null) emitter.burst(factory, count);
    }

    /** 识破：凝神戒备 */
    public static void fxInsightReady(Char ch) {
        if (ch == null) return;
        Splash.at(ch.pos, FX_ICE, 8);
        fxParticles(ch, MagicMissile.MagicParticle.FACTORY, 8);
        fxFlare(ch, 6, 24, FX_ICE, 0.5f);
        Sample.INSTANCE.play(Assets.Sounds.SCAN, 0.8f, Random.Float(0.96f, 1.05f));
    }

    /** 识破成功：闪避并触发时间凝滞，攻击者头顶弹出红色“危” */
    public static void fxInsightTrigger(Char ch, boolean ultimate, Char attacker) {
        if (ch == null) return;
        Splash.at(ch.pos, FX_ICE, ultimate ? 16 : 10);
        fxParticles(ch, MagicMissile.MagicParticle.FACTORY, ultimate ? 14 : 8);
        fxFlare(ch, ultimate ? 8 : 6, ultimate ? 40 : 28, FX_ICE_LIGHT, ultimate ? 0.9f : 0.6f);
        Sample.INSTANCE.play(Assets.Sounds.CHARGEUP, 0.8f, Random.Float(0.96f, 1.05f));

        // 只狼式预警：攻击者头顶出现红色“危”字
        if (attacker != null && attacker.sprite != null && attacker.sprite.visible) {
            fxFlare(attacker, 6, 24, FX_DANGER, 0.45f);
            InsightDangerFx.show(attacker);
        }
    }

    /** 振刀：进入格挡姿态 */
    public static void fxParryReady(Char ch) {
        if (ch == null) return;
        Splash.at(ch.pos, FX_PARRY, 8);
        fxParticles(ch, SparkParticle.FACTORY, 6);
        fxFlare(ch, 6, 28, FX_PARRY, 0.5f);
        Sample.INSTANCE.play(Assets.Sounds.CHARGEUP, 0.8f, Random.Float(0.96f, 1.05f));
    }

    /** 振刀成功：英雄身上爆出醒目红光，并反击攻击者 */
    public static void fxParryCounter(Char hero, Char enemy, boolean ultimate) {
        if (hero == null || enemy == null) return;
        int red = ultimate ? 0xFF4040 : FX_PARRY_RED;

        // 英雄身上的红光：红色环形光弧 + 红色光环 + 红色粒子
        if (hero.sprite != null && hero.sprite.parent != null) {
            new CircleArc(16, ultimate ? 28f : 22f).color(red, true).show(hero.sprite, 0.45f);
        }
        Splash.at(hero.pos, red, ultimate ? 20 : 16);
        fxFlare(hero, 10, ultimate ? 56 : 48, red, 0.65f);
        fxFlare(hero, 6, ultimate ? 36 : 30, 0xFF8A7A, 0.4f);
        fxParticles(hero, BloodParticle.BURST, ultimate ? 12 : 8);

        // 反击命中攻击者
        int enemyColor = ultimate ? 0xFFB0A0 : 0xFF6A50;
        Splash.at(enemy.pos, enemyColor, ultimate ? 14 : 10);
        fxFlareAt(hero, enemy.pos, 6, ultimate ? 36 : 28, enemyColor, 0.4f);
        if (enemy.sprite != null && enemy.sprite.parent != null) {
            Wound.hit(enemy);
        }
        Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY, 1f, Random.Float(0.96f, 1.05f));
    }

    /** 月牙：射出一道真正的月牙形剑气，抵达后执行 onArrive 播放命中/落空效果；返回是否成功发射 */
    public static boolean fxMoonCast(Hero hero, Char target, int targetCell, Callback onArrive) {
        if (hero == null || hero.sprite == null) return false;
        if (!MoonBladeFx.launch(hero, target, targetCell, onArrive)) return false;
        Sample.INSTANCE.play(Assets.Sounds.ZAP, 0.8f, Random.Float(0.96f, 1.05f));
        return true;
    }

    /** 月牙命中：剑气斩中目标 */
    public static void fxMoonHit(Char target, boolean ultimate) {
        if (target == null) return;
        int color = ultimate ? 0xFFF2C8 : FX_ICE;
        Splash.at(target.pos, color, ultimate ? 14 : 8);
        fxParticlesAt(target.pos, MagicMissile.MagicParticle.FACTORY, ultimate ? 8 : 5);
        fxFlare(target, 5, ultimate ? 32 : 24, color, 0.4f);
    }

    /** 澪一：斜贯目标的蓝紫色斩击 */
    public static void fxMioCast(Char hero, Char target, int cell, boolean ultimate) {
        int at = target != null ? target.pos : cell;
        int color = ultimate ? 0xF0E8FF : FX_MIO;

        // 蓝紫色斜向光刃
        SwordSlashFx.play(target, cell);

        Splash.at(at, color, ultimate ? 14 : 10);
        fxParticlesAt(at, SparkParticle.FACTORY, ultimate ? 12 : 8);
        fxParticlesAt(at, MagicMissile.MagicParticle.FACTORY, ultimate ? 8 : 5);
        if (hero != null) {
            fxFlareAt(hero, at, 6, ultimate ? 40 : 32, color, 0.4f);
            fxFlare(hero, 5, 24, color, 0.35f);
        }
        Sample.INSTANCE.play(Assets.Sounds.LIGHTNING, 0.7f, Random.Float(0.96f, 1.05f));
    }

    /** 澪一击杀目标：剑意回流、冷却刷新 */
    public static void fxMioRefresh(Char hero, Char target) {
        if (target != null) {
            Splash.at(target.pos, 0xFFFFFF, 12);
            fxParticlesAt(target.pos, MagicMissile.MagicParticle.FACTORY, 10);
        }
        if (hero != null) {
            fxFlare(hero, 8, 40, FX_MIO_LIGHT, 0.6f);
        }
        Sample.INSTANCE.play(Assets.Sounds.EVOKE, 0.7f, Random.Float(0.96f, 1.05f));
    }

    /** 霜烬：恶魔之血撒向四周（红色冲击波） */
    public static void fxFrostAsh(Hero hero, boolean ultimate) {
        if (hero == null) return;
        int color = ultimate ? 0xFF4040 : FX_BLOOD;
        // 红色冲击波，覆盖 7x7 范围
        RedBurstFx.play(hero.pos, 7 * DungeonTilemap.SIZE);
        Splash.at(hero.pos, color, 16);
        fxParticlesAt(hero.pos, BloodParticle.BURST, 14);
        fxFlare(hero, 6, 40, color, 0.8f);
        Sample.INSTANCE.play(Assets.Sounds.BLAST, 0.7f, Random.Float(0.96f, 1.05f));
    }

    /** 奥义开启 */
    public static void fxUltimateOn(Hero hero) {
        if (hero == null) return;
        Splash.at(hero.pos, FX_ICE, 24);
        Splash.at(hero.pos, 0xFFFFFF, 12);
        fxParticles(hero, MagicMissile.MagicParticle.FACTORY, 16);
        fxParticles(hero, SparkParticle.FACTORY, 10);
        fxFlare(hero, 10, 64, FX_ICE, 1.2f);
        fxFlare(hero, 6, 40, 0xFFFFFF, 0.8f);
        Sample.INSTANCE.play(Assets.Sounds.CHARGEUP, 1f, Random.Float(0.96f, 1.05f));
        Sample.INSTANCE.play(Assets.Sounds.MASTERY, 0.8f);
    }

    /** 奥义结束 */
    public static void fxUltimateOff(Char hero) {
        if (hero == null) return;
        Splash.at(hero.pos, FX_ICE, 16);
        fxParticles(hero, MagicMissile.MagicParticle.FACTORY, 10);
        fxFlare(hero, 8, 48, FX_ICE, 0.8f);
        Sample.INSTANCE.play(Assets.Sounds.EVOKE, 0.7f, Random.Float(0.96f, 1.05f));
    }
}
