package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.gold;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;

public class MayFlySprite extends MobSprite {
    public MayFlySprite(){
        super();

        texture(Assets.Sprites.MAYFLY);

        TextureFilm frames = new TextureFilm( texture, 20, 16 );
        idle = new Animation( 9, true );
        idle.frames( frames, 0,1,2,3);

        run = new Animation( 11, true );
        run.frames( frames, 4, 5, 6,7 );

        attack = new Animation( 11, false );
        attack.frames( frames, 8, 9,10);

        zap = attack.clone();

        die = new Animation( 11, false );
        die.frames( frames, 11, 12, 13, 14, 15 );

        play(idle);
    }

    /**
     * 只负责表现：播放攻击动画并发射魔法弹。
     * 回合推进不能再挂在这个魔法弹的回调上：Mayfly 的攻击是"同步结算、立即结束回合"，
     * 回调一旦丢失（sprite 被移除、魔法弹被对象池回收等），Actor 线程会永久停在 wait()，
     * 表现为整个游戏卡死。
     */
    @Override
    public void zap( int cell ) {
        super.zap( cell );
        if (parent != null) {
            //不用 boltFromChar：它内部会读取目标格上角色的 sprite，
            //目标角色没有 sprite 时会直接在 Actor 线程抛空指针，游戏随之卡死。
            MagicMissile missile = (MagicMissile) parent.recycle( MagicMissile.class );
            if (missile != null) {
                missile.reset( MagicMissile.BLOOD_CONE, this, cell, null );
            }
        }
    }

    /**
     * 蜉蝣的攻击/远程动画只负责表现：结算和回合推进已经在 Mayfly.doAttack 里同步完成。
     * 不能让基类在 attack 动画结束时调用 ch.onAttackComplete()，否则一次攻击会被结算两次，
     * 并且多推进一次回合。zap 是 attack 的克隆，基类同样不会把它当作 attack 处理，
     * 这里一起接管，顺便让两者都能回到 idle，避免定格在攻击帧。
     */
    @Override
    public synchronized void onComplete( Animation anim ) {
        if (anim == attack || anim == zap) {
            //保留外部显式挂上的回调，避免回调被吞掉
            if (animCallback != null) {
                Callback executing = animCallback;
                animCallback = null;
                executing.call();
            }
            idle();
            return;
        }
        super.onComplete( anim );
    }
}
