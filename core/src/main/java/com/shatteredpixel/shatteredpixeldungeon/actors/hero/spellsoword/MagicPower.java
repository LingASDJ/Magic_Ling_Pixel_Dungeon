package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Visual;
import com.watabou.utils.Bundle;

/**
 * <h3>魔力：法尔塔娅专属资源，每11回合回复1点，初始持有上限20点。获得充能或神器充能效果时，每2回合额外回复1点魔力。 </h3>
 * 奥法剑圣与超限魔武的额外上限/回复速度也在这里统一结算。
 * **/

public class MagicPower extends Buff implements ActionIndicator.Action {

    {
        type = buffType.POSITIVE;
    }

    private float magicPower = 0;

    /// 魔力上限，float（基础值，实际上限见 maxMagic()）
    private float maxMagicPower = 20;

    /// 回魔力间隔（回合数），int
    private int interval = 11;

    /// 充能/神器充能带来的额外回复计时
    private int chargeTick = 0;

    /// 自然回复倒计时（单位：回合）。本 buff 每回合调度一次，用倒计时而不是一次性 spend(interval)，
    /// 这样“充能期间每 2 回合 +1”这类亚间隔规则才能按回合精确生效。
    private float regenTimer = -1f;

    /// 冰澪附魔消耗的魔力
    public static final int ICE_COST = 5;
    /// 冰澪附魔基础持续时间
    public static final float ICE_DURATION = 15f;
    /// 冰澪附魔基础冷却
    public static final float ICE_COOLDOWN = 5f;

    public float getMagic(){
        return magicPower;
    }
    /// 冰澪附魔是否还在
    public boolean isIceActive(){
        return target.buff(MagicPowerIceMagic.class) != null;
    }
    /// 实际魔力上限：基础（15） + 魔力精通（5） + 剑势连绵（2/6/10） + 超限魔武（35）
    public int maxMagic(){
        int max = (int)maxMagicPower;
        if (hero == null) return max;
        // 魔力精通
        if (hero.pointsInTalent(Talent.MAGIC_COMPRESSION) >= 1) {
            max += 5;
        }
        // 剑势连绵+2/6/10
        int momentum = hero.pointsInTalent(Talent.SWORD_MOMENTUM);
        if (momentum == 1) max += 2;
        else if (momentum == 2) max += 6;
        else if (momentum >= 3) max += 10;
        // 超限魔武+35
        if (hero.subClass == HeroSubClass.OVERLIMIT_MAGIC_WARRIOR) {
            max += 35;
        }
        return max;
    }
    /// 实际回复间隔：魔力精通2级 -1，超限魔武 -1
    public int regenInterval(){
        int t = 11;
        // 魔力精通
        if (hero != null && hero.pointsInTalent(Talent.MAGIC_COMPRESSION) >= 2) t--;
        // 超限魔武
        if (hero != null && hero.subClass == HeroSubClass.OVERLIMIT_MAGIC_WARRIOR) t--;
        return Math.max(1, t);
    }
    /// 魔力够用
    public boolean hasMagic(int value){
        return magicPower >= value;
    }

    /// 魔力消耗，返回是否扣足了
    public boolean usedMagic(int value,boolean forBeyondLimit) {
        if (value <= 0) return true;
        boolean enough = magicPower >= value;
        magicPower = Math.max(0, magicPower - value);
        // 奥法剑圣：每消耗 3 点魔力获得 1 点剑意
        SwordWill.gainFromMagicSpent(value);
        if (!forBeyondLimit) spendMagic(value);
        refreshAction();
        return enough;
    }

    /// 实际扣除魔力（不会小于 0）及相关联动处理流程
    public void spendMagic(int value) {
        // 天赋‘废能利用’：消耗魔力时获得永久护盾，可累计但有上限（维持超魔武装时不触发）
        if (hero != null && hero.hasTalent(Talent.SHIELD_POWER)
                && hero.buff(OverlimitForm.class) == null
                && hero.buff(MagicPowerShieldDelay.class) == null) {
            int points = hero.pointsInTalent(Talent.SHIELD_POWER);
            float multiplier = points >= 2 ? 1.5f : 1f;
            int cap = points >= 2 ? 15 : 10;
            MagicWasteShield shield = hero.buff(MagicWasteShield.class);
            int current = shield == null ? 0 : shield.shielding();
            int add = Math.min((int) (value * multiplier), cap - current);
            if (add > 0) {Buff.affect(hero, MagicWasteShield.class).incShield(add);}
            Buff.affect(hero, MagicPowerShieldDelay.class, points >= 2 ? 5f : 10f);
        }

    }
    //废能利用的永久护盾类
    public static class MagicWasteShield extends ShieldBuff {

        {
            type = buffType.POSITIVE;
        }

        @Override
        public int icon() {
            return BuffIndicator.ARMOR;
        }
        @Override
        public String iconTextDisplay() {
            return Integer.toString(shielding());
        }
        @Override
        public String desc() {
            return Messages.get(this, "desc", shielding());
        }
        @Override
        public void fx(boolean on) {
            if (target == null || target.sprite == null) {
                return;
            }
            if (on) {
                target.sprite.add(CharSprite.State.SHIELDED);
            } else if (target.shielding() == 0) {
                target.sprite.remove(CharSprite.State.SHIELDED);
            }
        }
    }

    /// 增加魔力方法，value表示增加的魔力值，beyondLimit表示能否超过上限
    public void getCountMagic(float value, boolean beyondLimit) {
        if (value <= 0) return;
        float add = value;
        if (!beyondLimit) {
            add = Math.min(maxMagic()-magicPower, value);
        }
        // 一点都没加上时不做任何结算（否则满魔力时也会不断弹“+1”）
        if (add <= 0f) return;
        magicPower += add;
        // 奥法剑圣：每获得 1 点魔力获得 1 点剑意
        SwordWill.gainFromMagicGained(add);
        refreshAction();
        BuffIndicator.refreshHero();
    }

    public void getCountMagic(int value, boolean beyondLimit) {
        getCountMagic((float)value, beyondLimit);
    }

    @Override
    public boolean act() {
        if (target == null || !target.isAlive()) {
            detach();
            return true;
        }

        boolean overlimit = target.buff(OverlimitForm.class) != null;

        if (hero != null && hero.subClass == HeroSubClass.ARCANE_SWORD_SAINT) {
            // 确保剑意与剑招冷却载体常驻
            Buff.affect(hero, SwordWill.class);
            Buff.affect(hero, SwordCooldowns.class);
        }

        if (regenTimer < 0f) regenTimer = regenInterval();

        // 自然回复：超魔武装期间或魔力达上限时停止，并重新计时回复间隔
        if (overlimit || magicPower >= maxMagic()) {
            regenTimer = regenInterval();
        } else if (--regenTimer <= 0f) {
            getCountMagic(1, false);
            regenTimer = regenInterval();
        }

        // 获得充能/神器充能时，每 2 回合额外回复 1 点魔力
        if (!overlimit
                && magicPower < maxMagic()
                && (target.buff(Recharging.class) != null || target.buff(ArtifactRecharge.class) != null)) {
            if (++chargeTick >= 2) {
                chargeTick = 0;
                getCountMagic(1, false);
            }
        } else {
            chargeTick = 0;
        }

        refreshAction();
        spend(TICK);
        return true;
    }

    /// 决定右下角技能按钮显示什么
    public void refreshAction(){
        if (hero == null) return;
        boolean show = hero.subClass == HeroSubClass.ARCANE_SWORD_SAINT
                || hero.subClass == HeroSubClass.OVERLIMIT_MAGIC_WARRIOR
                || ((hero.subClass == null || hero.subClass == HeroSubClass.NONE) && magicPower > 0);
        if (show) {
            if (ActionIndicator.action != this) {
                ActionIndicator.setAction(this);
            }
        } else {
            ActionIndicator.clearAction(this);
        }
    }

    public float level() {
        return magicPower;
    }

    /**
     *
     * @param value 魔力
     * @param max 魔力初始上限
     */
    public void set( float value,float max) {
        if (magicPower <= value) {
            magicPower = value;
        }
        maxMagicPower = max;
    }

    @Override
    public int icon() {
        return BuffIndicator.MAGICPOWER;
    }

    @Override
    public String iconTextDisplay() {
        return String.valueOf((int)magicPower);
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc", (int)magicPower, maxMagic(), regenInterval());
    }

    private static final String MAGICPOWER	    = "magicpower";
    private static final String INTERVAL    = "interval";
    private static final String MAXPOWER    = "maxpower";
    private static final String CHARGETICK  = "chargetick";
    private static final String REGENTIMER  = "regentimer";

    @Override
    public void storeInBundle( Bundle bundle ) {
        super.storeInBundle( bundle );
        bundle.put( INTERVAL,    interval );
        bundle.put( MAGICPOWER,  magicPower);
        bundle.put( MAXPOWER,    maxMagicPower);
        bundle.put( CHARGETICK,  chargeTick);
        bundle.put( REGENTIMER,  regenTimer);
    }

    @Override
    public void restoreFromBundle( Bundle bundle ) {
        super.restoreFromBundle( bundle );
        interval = bundle.getInt( INTERVAL );
        magicPower = bundle.getFloat( MAGICPOWER );
        maxMagicPower = bundle.getFloat( MAXPOWER);
        chargeTick = bundle.getInt( CHARGETICK );
        regenTimer = bundle.contains( REGENTIMER ) ? bundle.getFloat( REGENTIMER ) : -1f;
    }

    @Override
    public String actionName() {
        if (hero != null && hero.subClass == HeroSubClass.ARCANE_SWORD_SAINT) {
            return Messages.get(this, "swordmoves");
        } else if (hero != null && hero.subClass == HeroSubClass.OVERLIMIT_MAGIC_WARRIOR) {
            return Messages.get(this, "overlimit");
        }
        return Messages.get(this,"icemagic");
    }

    @Override
    public int actionIcon() {
        if (hero != null && hero.subClass == HeroSubClass.OVERLIMIT_MAGIC_WARRIOR) {
            return HeroIcon.SUPERMAGIC;
        } else  if (hero != null && hero.subClass == HeroSubClass.ARCANE_SWORD_SAINT) {
            return HeroIcon.ARCANASWORD;
        }
        return HeroIcon.ICEMAGIC;
    }

    /**
     * 魔力图标右下角同步显示当前剑意，和连击/内力使用同一种图标内数值布局。
     */
    @Override
    public Visual secondaryVisual() {
        if (hero == null || hero.subClass != HeroSubClass.ARCANE_SWORD_SAINT) {
            return null;
        }

        SwordWill currentWill = hero.buff(SwordWill.class);
        String initialWill = currentWill == null
                ? "0"
                : Integer.toString((int) currentWill.getWill());
        BitmapText label = new BitmapText(PixelScene.pixelFont) {
            @Override
            public void update() {
                super.update();

                SwordWill will = hero == null ? null : hero.buff(SwordWill.class);
                String s = will == null ? "0" : Integer.toString((int)will.getWill());

                if (!s.equals(text())) {
                    text(s);
                    measure();
                }
            }
        };
        label.text(initialWill);
        label.measure();
        label.hardlight(0xECFAFF);
        label.alpha(0.95f);
        return label;
    }

    @Override
    public float secondaryHorizontalOffset() {
        return -2f;
    }

    @Override
    public int indicatorColor() {
        if (hero != null && hero.subClass == HeroSubClass.OVERLIMIT_MAGIC_WARRIOR
                && hero.buff(OverlimitForm.class) != null) {
            return 0x8B5CF6;
        }
        return 0x5BA0A4;
    }

    @Override
    public void doAction() {
        if (hero == null || !hero.ready) {
            return;
        }
        if (hero.subClass == HeroSubClass.OVERLIMIT_MAGIC_WARRIOR) {
            OverlimitForm.toggle();
            return;
        }
        if (hero.subClass == HeroSubClass.ARCANE_SWORD_SAINT) {
            GameScene.show(new WndSwordMoves(this));
            return;
        }
        tryActivateIceMagic();
    }

    /// 冰澪附魔：消耗5魔力，持续15回合，攻击有35%概率施加5回合冻伤
    public boolean tryActivateIceMagic(){
        if (magicPower < ICE_COST) {
            GLog.w(Messages.get(this, "no_magic"));
            return false;
        }
        if (hero.buff(MagicPowerIceMagicCooldown.class) != null) {
            GLog.w(Messages.get(this, "in_cooldown"));
            return false;
        }
        usedMagic(ICE_COST, false);
        activateIceMagic();
        return true;
    }

    public float iceDuration() {
        float duration = ICE_DURATION;

        if (hero != null) {
            int liberation = hero.pointsInTalent(Talent.ICE_LIBERATION);
            if (liberation == 1) duration += 3;
            else if (liberation >= 2) duration += 6;
        }

        return duration;
    }

    /// 不检查消耗/冷却，直接激活附魔（超魔武装的免费维护也走这里）
    public void activateIceMagic(){
        Buff.affect(hero, MagicPowerIceMagic.class, iceDuration());
        // 奥法剑圣的冰澪附魔不再拥有冷却时间
        if (hero.subClass != HeroSubClass.ARCANE_SWORD_SAINT) {
            Buff.affect(hero, MagicPowerIceMagicCooldown.class, ICE_COOLDOWN);
        }
        BuffIndicator.refreshHero();
    }

    public static class MagicPowerShieldDelay extends FlavourBuff {
        {
            actPriority = 0;
        }
    }

    public static class MagicPowerIceMagic extends FlavourBuff {

        @Override
        public int icon() {
            return BuffIndicator.MAGIC_POWER_ICE_MAGIC;
        }

        @Override
        public String desc() {
            return Messages.get(this, "desc", dispTurns());
        }
    }
    public static class MagicPowerIceMagicCooldown extends FlavourBuff { }
}
