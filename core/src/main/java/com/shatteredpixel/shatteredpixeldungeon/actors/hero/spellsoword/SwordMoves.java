package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BrokenArmor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.ImperialExorcism;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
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
        return hero.buff(ArcaneSwordSaintUltimate.class) != null;
    }

    /// 御前除魔（或被它转移过的武器）：冰澪附魔期间，消耗剑意的攻击不消耗回合
    public static boolean freeAttackTurn(Hero hero){
        if (hero.subClass != HeroSubClass.ARCANE_SWORD_SAINT) return false;
        if (hero.buff(MagicPower.MagicPowerIceMagic.class) == null) return false;
        return hero.belongings.attackingWeapon() instanceof ImperialExorcism
                || (hero.belongings.attackingWeapon() instanceof Weapon
                    && ((Weapon) hero.belongings.attackingWeapon()).imperialLegacy);
    }

    public static void use(Hero hero, int index){
        if (hero == null || !hero.ready) return;
        MagicPower mp = hero.buff(MagicPower.class);
        if (mp == null) return;

        SwordCooldowns cds = Buff.affect(hero, SwordCooldowns.class);
        if (index != ULTIMATE && cds.get(index) > 0) {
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

    private static void targetAndCast(final Hero hero, final int index, final MagicPower mp,
                                      final SwordCooldowns cds){
        GameScene.selectCell(new CellSelector.Listener() {
            @Override
            public void onSelect(Integer cell) {
                if (cell == null || !hero.ready) return;
                cast(hero, index, mp, cds, cell);
            }

            @Override
            public String prompt() {
                return Messages.get(SwordMoves.class, index == MOON ? "prompt_moon" : "prompt_mio");
            }
        });
    }

    private static void cast(Hero hero, int index, MagicPower mp, SwordCooldowns cds, int cell){
        SwordWill willBuff = Buff.affect(hero, SwordWill.class);
        int will = (int) willBuff.getWill();
        boolean ultimate = isUltimate(hero);

        // 剑招在结算前消耗全部剑意（奥义期间锁定为最大值，不消耗）
        if (!ultimate) {
            willBuff.spendAll();
        }

        switch (index){
            case INSIGHT:
                castInsight(hero, mp, ultimate);
                break;
            case PARRY:
                castParry(hero, mp, ultimate);
                break;
            case MOON:
                castMoon(hero, mp, ultimate, will, cell);
                break;
            case MIO:
                castMio(hero, mp, ultimate, will, cell);
                break;
            case FROST_ASH:
                castFrostAsh(hero, mp, ultimate, will);
                break;
            default:
                return;
        }

        int cd = cooldown(index);
        if (index == MIO && ultimate) {
            cd = 0;
        }
        cds.set(index, cd);

        // 剑心通明：释放剑招后额外获得魔力
        if (hero.pointsInTalent(Talent.SWORD_MIND) >= 2) {
            mp.getCountMagic(1, true);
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
        }
    }

    private static int castInsight(Hero hero, MagicPower mp, boolean ultimate){
        mp.usedMagic(manaCost(INSIGHT),false);
        Buff.affect(hero, SwordInsight.class, 2f);
        GLog.p(Messages.get(SwordMoves.class, "insight_ready"));
        return 0;
    }

    private static int castParry(Hero hero, MagicPower mp, boolean ultimate){
        mp.usedMagic(manaCost(PARRY),false);
        Buff.affect(hero, SwordParry.class, 1f);
        GLog.p(Messages.get(SwordMoves.class, "parry_ready"));
        return 0;
    }

    private static int castMoon(Hero hero, MagicPower mp, boolean ultimate, int will, int cell){
        mp.usedMagic(manaCost(MOON),false);
        int dmg = Random.NormalIntRange(12 + will, 36 + will * 3);
        Char target = firstEnemyOnPath(hero, cell);
        if (target != null) {
            target.damage(dmg, hero, ultimate
                    ? Char.DamageType.REAL
                    : Char.DamageType.PHYSICAL);
            Splash.at(target.pos, 0x9BD9FF, 6);
            if (ultimate) GLog.i(Messages.get(SwordMoves.class, "moon_true_damage"));
        }
        return 0;
    }

    private static int castMio(Hero hero, MagicPower mp, boolean ultimate, int will, int cell){
        ArcaneSwordSaintUltimate ult = hero.buff(ArcaneSwordSaintUltimate.class);
        if (ultimate) {
            if (ult == null || ult.mioUses() <= 0) {
                GLog.w(Messages.get(SwordMoves.class, "mio_no_use"));
                return 0;
            }
            ult.useMio();
        } else {
            mp.spendMagic(manaCost(MIO));
        }

        Char target = firstEnemyOnPath(hero, cell);
        if (target == null) return 0;

        int dmg = Math.round(Random.NormalIntRange(20, 50) * OverlimitForm.magicDamageMultiplier(hero));
        target.damage(dmg, hero, OverlimitForm.ignoresMagicResist(hero)
                ? Char.DamageType.REAL : Char.DamageType.MAGIC);
        Splash.at(target.pos, 0xE0F0FF, 6);

        if (!target.isAlive()) {
            if (ultimate) {
                if (ult != null) ult.refreshMio();
                GLog.p(Messages.get(SwordMoves.class, "mio_refresh"));
            } else {
                // 击杀返还本次消耗的全部剑意并刷新冷却
                SwordWill willBuff = hero.buff(SwordWill.class);
                if (willBuff != null) willBuff.addWill(will);
                Buff.affect(hero, SwordCooldowns.class).set(MIO, 0);
                GLog.p(Messages.get(SwordMoves.class, "mio_refresh"));
            }
        }
        return will;
    }

    private static int castFrostAsh(Hero hero, MagicPower mp, boolean ultimate, int will){
        int hpCost = Math.round(hero.HT * 0.30f * Math.max(0f, 1f - 0.01f * will));
        hpCost = Math.min(hpCost, Math.max(0, hero.HP - 1));
        if (hpCost > 0) {
            hero.HP -= hpCost;
            hero.sprite.showStatus(0xFF6666, "-" + hpCost);
        }

        int total = 0;
        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (mob.alignment == Char.Alignment.ENEMY && inSquare(hero.pos, mob.pos, 3)) {
                mob.damage(hpCost, hero, Char.DamageType.REAL);
                total += hpCost;
                int duration = ultimate ? 20 : 10;
                Buff.affect(mob, Weakness.class, duration);
                Buff.affect(mob, BrokenArmor.class, duration);
                Buff.affect(mob, Paralysis.class, duration);
                Buff.affect(mob, Chill.class, duration);
                Splash.at(mob.pos, 0x6B0F1A, 8);
            }
        }
        if (total > 0) {
            Buff.affect(hero, FrostAshShield.class).incShield(total);
        }
        GLog.p(Messages.get(SwordMoves.class, "frost_ash"));
        return will;
    }

    private static void activateUltimate(Hero hero, SwordWill will){
        int max = will.maxWill();
        int duration = Math.max(1, max / 2);
        Buff.affect(hero, ArcaneSwordSaintUltimate.class, duration);
        SwordCooldowns cds = Buff.affect(hero, SwordCooldowns.class);
        for (int i = 0; i < SwordCooldowns.COUNT - 1; i++) cds.set(i, 0);
        cds.set(ULTIMATE, max * 5);
        GLog.p(Messages.get(SwordMoves.class, "ultimate_on", duration));
    }

    private static Char firstEnemyOnPath(Hero hero, int cell){
        Ballistica beam =
                new Ballistica(
                        hero.pos, cell,
                        Ballistica.PROJECTILE);
        for (int c : beam.subPath(1, beam.dist)) {
            Char ch = Actor.findChar(c);
            if (ch != null && ch != hero && ch.alignment == Char.Alignment.ENEMY) {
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
}
