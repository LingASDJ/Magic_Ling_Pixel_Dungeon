package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.TextureFilm;

/**
 * 飞贼（怪物形态）的精灵。
 *
 * 帧布局：宽18、高16，共21帧。
 * 待机：0~4；行走：5~13；攻击：14~18；投降：19~20。
 */
public class NimbleThiefSprite extends MobSprite {

    private Animation surrender;

    private boolean surrendered = false;

    public NimbleThiefSprite() {
        super();

        texture(Assets.Sprites.NIMBLE_THIEF);
        TextureFilm film = new TextureFilm(texture, 18, 16);

        idle = new Animation(10, true);
        idle.frames(film, 0,0,0,0,0,0,0,0,0,0,1,2,3,3,3,3,3,3,3,3,3,3,4);

        run = new Animation(24, true);
        run.frames(film, 5,6,7,8,9,10,11,12,13);

        attack = new Animation(20, false);
        attack.frames(film, 14,15,16,17,18);

        //正常流程不会播放死亡动画，这里用投降帧兜底，避免空动画导致异常
        die = new Animation(10, false);
        die.frames(film, 19, 20);

        surrender = new Animation(10, true);
        surrender.frames(film, 19,19,19,19,19,19,19,19,19,19,20,19,19,19,19,19,19,19,19,19,19,20,19,20);

        idle();
    }

    public void playSurrender() {
        surrendered = true;
        play(surrender);
    }

    public boolean isSurrendered() {
        return surrendered;
    }
}
