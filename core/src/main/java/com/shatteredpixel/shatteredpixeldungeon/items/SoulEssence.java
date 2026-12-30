package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/**
 * 魂质：不知谁人破碎的魂魄，可用于共鸣（炼金材料）。
 * 窃魂者 100% 掉落。图标：{@link ItemSpriteSheet#SOUL_ESSENCE}（items.png 的 FOOD+30 格）。
 */
public class SoulEssence extends Item {

    {
        image = ItemSpriteSheet.SOUL_ESSENCE;
        stackable = true;
    }

    @Override
    public boolean isUpgradable() {
        return false;
    }

    @Override
    public boolean isIdentified() {
        return true;
    }

    @Override
    public int value() {
        return 20 * quantity;
    }
}
