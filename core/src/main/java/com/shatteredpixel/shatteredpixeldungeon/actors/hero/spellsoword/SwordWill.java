package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

import static com.watabou.utils.Random.NormalIntRange;

/**
 * 剑意：奥法剑圣专属资源。
 * 不攻击时积累，攻击时全部消耗并提高本次近战基础伤害；也可用于施展剑招。
 * 每消耗3魔力或获得1魔力增加1点，此外每9回合额外积累1点。
 */
public class SwordWill extends Buff {

    {
        type = buffType.POSITIVE;
    }

    public static final int BASE_MAX = 10;
    /// 每积累1点剑意所需回合
    public static final int TURN_GAIN = 9;

    private float will = 0;

    public float getWill(){
        return will;
    }

    public int maxWill(){
        int max = BASE_MAX;
        if (Dungeon.hero != null) {
            // 剑势连绵
            int momentum = Dungeon.hero.pointsInTalent(Talent.SWORD_MOMENTUM);
            if (momentum == 1) max += 2;
            else if (momentum == 2) max += 6;
            else if (momentum >= 3) max += 10;
        }
        return max;
    }

    /// 奥义期间剑意锁定为上限
    public boolean isLocked(){
        return Dungeon.hero != null && Dungeon.hero.buff(ArcaneSwordSaintUltimate.class) != null;
    }

    public void addWill(float value){
        if (value <= 0) return;
        will = Math.min(will + value, maxWill());
        BuffIndicator.refreshHero();
    }

    /// 锁定期间不会清零，返回 0 表示本次没有消耗
    public float spendAll(){
        if (isLocked()) {
            will = maxWill();
            BuffIndicator.refreshHero();
            return 0;
        }
        float spent = will;
        will = 0;
        BuffIndicator.refreshHero();
        return spent;
    }

    /// 每1点剑意使下次近战攻击基础伤害提高1~2点
    public int damageBonus(){
        if (will <= 0) return 0;
        int per = 1;
        if (Dungeon.hero != null) {
            // 剑意凌霄，上限额外加1/2/3
            int ascension = Dungeon.hero.pointsInTalent(Talent.SWORD_WILL_ASCENSION);
            per = 2+ascension;
        }
        return NormalIntRange((int)will, (int)(will * per));
    }

    /// 魔法消耗：每3点魔力获得1点剑意，唯一传入参数表示本次消耗掉的魔力值
    public static void gainFromMagicSpent(float spent){
        if (Dungeon.hero == null || Dungeon.hero.subClass != HeroSubClass.ARCANE_SWORD_SAINT) return;
        if (spent <= 0) return;
        Buff.affect(Dungeon.hero, SwordWill.class).addWill(spent/3f);
    }

    /// 获得魔力：每1点魔力获得1点剑意
    public static void gainFromMagicGained(float gained){
        if (Dungeon.hero == null || Dungeon.hero.subClass != HeroSubClass.ARCANE_SWORD_SAINT) return;
        if (gained <= 0) return;
        Buff.affect(Dungeon.hero, SwordWill.class).addWill(gained);
    }

    @Override
    public boolean act() {
        if (!target.isAlive()) {
            detach();
            return true;
        }
        // TODO 尚未理解
        if (isLocked()) {
            will = maxWill();
            BuffIndicator.refreshHero();
            spend(TURN_GAIN);
            return true;
        }
        if (will < maxWill()) {
            addWill(1);
            if (Dungeon.hero != null && Dungeon.hero.sprite != null) {
                Dungeon.hero.sprite.showStatus(0xA0E8FF, "+1 剑意");
            }
        }
        spend(TURN_GAIN);
        return true;
    }

    @Override
    public int icon() {
        return BuffIndicator.ICE_SWORDDOWN;
    }

    @Override
    public String iconTextDisplay() {
        return String.valueOf(will);
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc", will, maxWill());
    }

    private static final String WILL = "will";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(WILL, will);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        will = bundle.getInt(WILL);
    }
}
