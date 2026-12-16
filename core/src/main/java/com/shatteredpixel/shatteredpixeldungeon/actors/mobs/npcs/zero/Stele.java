package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.zero;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NTNPC;
import com.shatteredpixel.shatteredpixeldungeon.scenes.YuanTaStoneScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SteleSprite;

public class Stele extends NTNPC {

    {
        spriteClass = SteleSprite.class;
        properties.add(Property.UNKNOWN);
    }

    @Override
    public boolean interact(Char c) {
        sprite.turnTo(pos, Dungeon.hero.pos);
        ShatteredPixelDungeon.switchScene(YuanTaStoneScene.class);
        return super.interact(c);
    }
}
