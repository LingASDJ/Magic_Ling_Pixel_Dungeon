package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

/**
 * 伤害类负面效果（DOT）的统一接口。
 * 供磁震锤等“额外触发目标身上的伤害类负面效果”的机制统一结算。
 */
public interface DotBuff {

    /** 获取该效果单回合应结算的伤害。 */
    int dotTickDamage();

    /** 获取剩余回合数；没有回合数概念的效果返回 0。 */
    float dotLeftTurns();

    /** 削减剩余回合数；数值不高于 0 时由实现类负责解除状态。 */
    void dotShrinkTurns(float turns);

    /**
     * 外部结算一次伤害后，推进该效果的一回合状态。
     * 具有特殊成长或衰减规则的效果可以覆盖此方法。
     */
    default void dotAdvanceTickAfterProc() {
        dotShrinkTurns(1f);
    }
}
