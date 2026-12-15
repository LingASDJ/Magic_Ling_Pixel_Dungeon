package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;

/** 16x16、共 4 帧的占位贴图，后续替换图片时保持帧顺序即可。 */
public class ChrisGiftSprite extends MobSprite {

    public ChrisGiftSprite() {
        super();

        texture(Assets.Sprites.CHRIS_GIFT);
        TextureFilm frames = new TextureFilm(texture, 16, 16);

        idle = new MovieClip.Animation(6, true);
        idle.frames(frames, 0, 1, 2, 3);

        run = new MovieClip.Animation(12, true);
        run.frames(frames, 0, 1, 2, 3);

        attack = new MovieClip.Animation(8, false);
        attack.frames(frames, 0, 1, 2, 3);

        die = new MovieClip.Animation(8, false);
        die.frames(frames, 0, 1, 2, 3);

        play(idle);
    }
}
