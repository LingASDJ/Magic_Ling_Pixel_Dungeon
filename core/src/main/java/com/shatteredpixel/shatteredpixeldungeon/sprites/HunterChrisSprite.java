package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.watabou.noosa.TextureFilm;

/**
 * 女猎手 5 号皮肤「雪夜猎礼」的游戏内精灵。
 * <p>纹理为 {@code sprites/hunter_chris.png}，帧尺寸 18x18。帧布局沿用默认英雄：
 * idle/run/die/attack/operate/fly/read 的帧索引与帧率都和默认 HeroSprite 一致，
 * 后续美术替换 hunter_chris.png 时，保持相同的 18x18 网格与帧顺序即可直接生效。</p>
 */
public class HunterChrisSprite extends HeroSprite {

    private static final int FRAME_W = 18;
    private static final int FRAME_H = 18;

    @Override
    public void updateArmor() {

        texture( Assets.Sprites.HUNTER_CHRIS );
        TextureFilm film = new TextureFilm( Assets.Sprites.HUNTER_CHRIS, FRAME_W, FRAME_H );

        idle = new Animation( 1, true );
        idle.frames( film, 0, 0, 0, 1, 0, 0, 1, 1 );

        run = new Animation( 20, true );
        run.frames( film, 2, 3, 4, 5, 6, 7 );

        die = new Animation( 8, false );
        die.frames( film, 8, 9, 10, 11, 12, 12 );

        attack = new Animation( 15, false );
        attack.frames( film, 13, 14, 15, 0 );

        zap = attack.clone();

        operate = new Animation( 8, false );
        operate.frames( film, 16, 17, 16, 17 );

        fly = new Animation( 1, true );
        fly.frames( film, 18 );

        read = new Animation( 20, false );
        read.frames( film, 19, 20, 20, 20, 20, 20, 20, 20, 20, 19 );

        if (Dungeon.hero.isAlive())
            idle();
        else
            die();
    }

}
