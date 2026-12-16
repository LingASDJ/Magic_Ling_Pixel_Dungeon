package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.TextureFilm;

public class SteleSprite extends MobSprite {

    public SteleSprite() {
        super();

        texture( Assets.Sprites.STELE );

        TextureFilm frames = new TextureFilm( texture, 16, 23 );

        idle = new Animation( 12, true );
        idle.frames( frames, 0,0,0,0,0,0,0,0,0,0,0,0,1,2,3,4,5,6,7,8,9,10,11,12,13 );

        play( idle );
    }
}
