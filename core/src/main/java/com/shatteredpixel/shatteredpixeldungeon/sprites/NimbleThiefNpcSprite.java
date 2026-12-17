package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.TextureFilm;

/**
 * 飞贼（NPC形态）的精灵，用于古墓当铺的商人。
 *
 * 帧布局：宽14、高16，共5帧，仅待机动画。
 */
public class NimbleThiefNpcSprite extends MobSprite {

    public NimbleThiefNpcSprite() {
        super();

        texture(Assets.Sprites.NIMBLE_THIEF_NPC);
        TextureFilm film = new TextureFilm(texture, 14, 16);

        idle = new Animation(10, true);
        idle.frames(film, 0,0,0,0,0,0,0,0,0,0,1,2,3,3,3,3,3,3,3,3,3,3,4);

        run = new Animation(10, true);
        run.frames(film, 0,0,0,0,0,0,0,0,0,0,1,2,3,3,3,3,3,3,3,3,3,3,4);

        attack = new Animation(10, false);
        attack.frames(film, 0);

        die = new Animation(10, false);
        die.frames(film, 0);

        idle();
    }
}
