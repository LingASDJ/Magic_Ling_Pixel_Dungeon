package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HalomethaneBurning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.OverlimitAwaken;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;

/**
 * 超魔武装：超限魔武的转职形态。
 * 持续期间物理近战/投掷伤害转为魔法伤害，免疫燃烧、流血、中毒、虚弱；
 * 每回合扣除魔力（0.5，魔力迸发+1后 0.4），魔力自然回复停止；
 * 持续激活冰澪附魔（免费）；每持续10回合获得精神集中。
 */
public class OverlimitForm extends Buff {

    {
        type = buffType.POSITIVE;
        immunities.add(Burning.class);
        immunities.add(Bleeding.class);
        immunities.add(Poison.class);
        immunities.add(Weakness.class);
    }

    /// 每持续多少回合获得1层精神集中
    public static final int FOCUS_INTERVAL = 10;

    private float consumed = 0f;       // 尚未扣除的累计小数
    private float totalConsumed = 0f;  // 实际累计消耗，用于描述显示
    private int turnsActive = 0;
    private int focusTurns = 0;

    /** 武装形态变身特效，不参与存档，读档后会在 act() 里重新挂上 */
    private transient OverlimitAwaken awaken;
    /** 特效是挂在哪个场景上的，场景被重建后要重新挂 */
    private transient GameScene awakenScene;

    /** 保证武装形态一直跟着角色（读档、场景重建后自动补回） */
    public void ensureAwaken() {
        if (GameScene.scene == null) return;
        if (target == null || target.sprite == null) return;

        if (awaken == null || awaken.parent == null || awakenScene != GameScene.scene) {
            awaken = new OverlimitAwaken(target.sprite);
            awakenScene = GameScene.scene;
            //覆盖在角色精灵之上，让角色看起来变成武装形态
            GameScene.effect(awaken);
        }
    }

    public static void toggle(){
        Hero hero = Dungeon.hero;
        if (hero == null) return;
        OverlimitForm form = hero.buff(OverlimitForm.class);
        if (form != null) {
            form.detach();
            GLog.i(Messages.get(MagicPower.class, "overlimit_off"));
            return;
        }
        MagicPower mp = hero.buff(MagicPower.class);
        if (mp == null || mp.getMagic() < 1) {
            GLog.w(Messages.get(MagicPower.class, "no_magic"));
            return;
        }
        Buff.affect(hero, OverlimitForm.class);
        GLog.p(Messages.get(MagicPower.class, "overlimit_on"));
        // 开启需要1回合
        hero.spendAndNext(Actor.TICK);
    }

    public int turnsActive(){
        return turnsActive;
    }

    /// 魔力迸发+2：超魔武装期间魔法伤害 +10%
    public static float magicDamageMultiplier(Hero hero){
        if (hero == null) return 1f;
        if (hero.buff(OverlimitForm.class) == null) return 1f;
        return hero.pointsInTalent(Talent.MAGIC_POWER_BURST) >= 2 ? 1.10f : 1f;
    }

    /// 魔力迸发+3：超魔武装期间无视魔法抗性（按真实伤害结算）
    public static boolean ignoresMagicResist(Hero hero){
        return hero != null && hero.buff(OverlimitForm.class) != null
                && hero.pointsInTalent(Talent.MAGIC_POWER_BURST) >= 3;
    }

    @Override
    public boolean act() {
        if (!target.isAlive()) {
            detach();
            return true;
        }
        Hero hero = (Hero) target;
        MagicPower mp = hero.buff(MagicPower.class);
        if (mp == null) {
            detach();
            return true;
        }

        int points = hero.pointsInTalent(Talent.MAGIC_POWER_BURST);
        float costPerTurn = points >= 1 ? 0.4f : 0.5f;
        consumed += costPerTurn;
        totalConsumed += costPerTurn;
        int whole = (int) consumed;
        if (whole > 0) {
            consumed -= whole;
            mp.usedMagic(whole,false);
        }
        if (mp.getMagic() <= 0) {
            GLog.w(Messages.get(MagicPower.class, "overlimit_empty"));
            detach();
            return true;
        }

        // 持续免费维持冰澪附魔
        Buff.affect(hero, MagicPower.MagicPowerIceMagic.class, 5f);
        updateTalentImmunities(hero);
        // 确保武装形态特效一直存在（读档、场景重建后补回）
        ensureAwaken();

        turnsActive++;
        focusTurns++;
        if (focusTurns >= FOCUS_INTERVAL) {
            focusTurns = 0;
            // 同时只存在一层精神集中
            if (hero.buff(OverlimitFocus.class) == null) {
                Buff.affect(hero, OverlimitFocus.class);
            }
        }

        spend(TICK);
        return true;
    }
    //记录免疫方法
    private void updateTalentImmunities(Hero hero) {
        if (hero.pointsInTalent(Talent.SPIRIT_TOUCH) >= 1) {
            immunities.add(Blindness.class);
        }

        if (hero.pointsInTalent(Talent.ENCHANTED_BODY) >= 2) {
            immunities.add(Cripple.class);
            immunities.add(HalomethaneBurning.class);
            immunities.add(Hex.class);
            immunities.add(Vulnerable.class);
        }
    }
    // 附魔身躯+2：额外免疫残废/幻惑/弱化
    // 灵触延伸+1：免疫失明
    @Override
    public boolean attachTo(Char target) {
        if (!super.attachTo(target)) {
            return false;
        }

        if (target instanceof Hero) {
            Hero hero = (Hero) target;
            updateTalentImmunities(hero);

            if (hero.pointsInTalent(Talent.SPIRIT_TOUCH) >= 1) {
                Buff.detach(hero, Blindness.class);
            }
            if (hero.pointsInTalent(Talent.ENCHANTED_BODY) >= 2) {
                Buff.detach(hero, Cripple.class);
                Buff.detach(hero, HalomethaneBurning.class);
                Buff.detach(hero, Hex.class);
                Buff.detach(hero, Vulnerable.class);
            }
        }

        return true;
    }

    /** 精神集中被消耗后重新开始计时 */
    public void resetFocusTimer() {
        focusTurns = 0;
    }

    @Override
    public void detach() {
        if (target != null) {
            Buff.detach(target, MagicPower.MagicPowerIceMagic.class);
            // 武装解除时，尚未用掉的精神集中一并消失
            Buff.detach(target, OverlimitFocus.class);
        }
        super.detach();
    }

    @Override
    public void fx(boolean on) {
        if (on) {
            ensureAwaken();
        } else if (awaken != null) {
            awaken.killAndErase();
            awaken = null;
        }
    }

    @Override
    public int icon() {
        return BuffIndicator.OVERLIMIT_FORM;
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc", turnsActive, (int) Math.floor(totalConsumed * 10) / 10.0);
    }

    private static final String CONSUMED = "consumed";
    private static final String TOTAL_CONSUMED = "totalconsumed";
    private static final String TURNS = "turns";
    private static final String FOCUS = "focus";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(CONSUMED, consumed);
        bundle.put(TOTAL_CONSUMED, totalConsumed);
        bundle.put(TURNS, turnsActive);
        bundle.put(FOCUS, focusTurns);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        consumed = bundle.getFloat(CONSUMED);
        totalConsumed = bundle.contains(TOTAL_CONSUMED) ? bundle.getFloat(TOTAL_CONSUMED) : 0f;
        turnsActive = bundle.getInt(TURNS);
        focusTurns = bundle.getInt(FOCUS);
    }
}
