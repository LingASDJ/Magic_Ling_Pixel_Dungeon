package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

/**
 * 伤害类负面效果（DOT）的统一接口。
 * 供磁震锤等“额外触发目标身上的伤害类负面效果”的机制统一结算。
 */
public interface DotBuff {

    /** 立刻结算一次该效果一回合的伤害 */
    int dotTickDamage();

    /** 剩余回合数；没有回合概念的效果返回 0 */
    float dotLeftTurns();

    /** 削减剩余回合数（不高于 0 时由实现方自行 detach） */
    void dotShrinkTurns(float turns);
}
