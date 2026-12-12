package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

/**
 * 英雄实际移动一格后触发，用于骑枪蓄力一类“随移动累积”的武器。
 */
public interface MoveListener {

    void onHeroMove(Hero hero, int from, int to);
}
