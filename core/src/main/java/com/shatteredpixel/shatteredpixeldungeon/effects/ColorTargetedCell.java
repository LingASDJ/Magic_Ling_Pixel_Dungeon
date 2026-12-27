package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

public class ColorTargetedCell extends Image {

    private float alpha;
    // 持久预警格：先保持常亮，不自动淡出；调用 fadeOut() 后恢复原始 ColorTargetedCell 淡出渐变
    private boolean persistent;
    private boolean fading;
    // 淡出总时长（秒）：原版为 2s；临终礼物预警延长到 2.5s
    private final float fadeDuration;

    public ColorTargetedCell( int pos, int color ) {
        this( pos, color, false, 2f );
    }

    public ColorTargetedCell( int pos, int color, boolean persistent ) {
        this( pos, color, persistent, 2f );
    }

    public ColorTargetedCell( int pos, int color, boolean persistent, float fadeSeconds ) {
        super(Icons.get(Icons.COLOR_TARGET));
        hardlight(color);

        origin.set( width/2f );

        point( DungeonTilemap.tileToWorld( pos ) );

        alpha = 1f;
        this.persistent = persistent;
        this.fadeDuration = Math.max( 0.1f, fadeSeconds );
    }

    /**
     * 结束持久常亮，开始原始 ColorTargetedCell 的淡出渐变（alpha 与缩放按 fadeDuration 衰减到 0 后移除）。
     * 用于“先亮着、玩家行动后消失”的预警：不是瞬间删除，而是按原版渐变淡出。
     */
    public void fadeOut() {
        if (!fading) {
            fading = true;
            persistent = false;
        }
    }

    @Override
    public void update() {
        if (persistent && !fading) {
            return;
        }
        if ((alpha -= Game.elapsed / fadeDuration) > 0) {
            alpha( alpha );
            scale.set( alpha );
        } else {
            killAndErase();
        }
    }
}

