package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;

/**
 * 装备该武器时，英雄每次用魔杖施法后触发。
 * 用于电刑链枷的“召雷”：通电模式下法杖射击附带一道武器伤害的电流。
 */
public interface WandCastListener {

    void onWandCast(Hero hero, Char target);
}
