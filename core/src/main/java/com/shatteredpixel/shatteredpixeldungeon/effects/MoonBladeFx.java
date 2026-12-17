package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.SwordFxShader;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

/**
 * 月牙：飞向目标的月牙形剑气弹体。
 *
 * <p>画面由 {@link SwordFxShader} 的月牙模式程序化绘制（青白色月牙，凸面朝前、
 * 开口朝后），弹体沿直线飞行，抵达时触发回调再播放命中特效，避免命中特效
 * 先于剑气出现。</p>
 */
public class MoonBladeFx extends Image {

	/** 弹体尺寸（游戏像素） */
	private static final float SIZE = 28f;
	/** 飞行速度（像素/秒），与投掷武器的飞行速度一致 */
	private static final float SPEED = 240f;
	/** 太近的目标也至少飞这么久，保证能看清月牙 */
	private static final float MIN_LIFE = 0.10f;

	private final float life;
	private final PointF velocity;
	private final Callback onArrive;

	private float age;
	private boolean arrived;

	/** 从英雄当前位置向目标位置发射一道月牙剑气；返回是否成功创建了弹体 */
	public static boolean launch( Hero hero, Char target, int targetCell, Callback onArrive ) {
		if (hero == null || hero.sprite == null) return false;

		PointF from = hero.sprite.center();
		PointF to;
		if (target != null && target.sprite != null) {
			to = target.sprite.center();
		} else {
			to = DungeonTilemap.tileCenterToWorld( targetCell );
		}
		return launch( from, to, onArrive );
	}

	public static boolean launch( PointF from, PointF to, Callback onArrive ) {
		if (GameScene.scene == null || from == null || to == null) return false;
		GameScene.effect( new MoonBladeFx( from, to, onArrive ) );
		return true;
	}

	private MoonBladeFx( PointF from, PointF to, Callback onArrive ) {
		super( Assets.Interfaces.WHITE_RECT );

		width = SIZE;
		height = SIZE;
		updateVertices();
		originToCenter();

		x = from.x - SIZE / 2f;
		y = from.y - SIZE / 2f;

		PointF d = new PointF( to.x - from.x, to.y - from.y );
		float dist = d.length();
		life = Math.max( MIN_LIFE, dist / SPEED );
		if (dist > 0.001f) {
			// 月牙默认朝 +x 方向飞，旋转到飞行方向
			angle = (float)Math.toDegrees( Math.atan2( d.y, d.x ) );
			velocity = new PointF( d ).normalize().scale( SPEED );
		} else {
			// 起点和终点重合时不做归一化，避免除零得到 NaN
			velocity = new PointF();
		}
		this.onArrive = onArrive;
	}

	@Override
	public void update() {
		super.update();

		age += Game.elapsed;
		if (age >= life) {
			if (!arrived) {
				arrived = true;
				if (onArrive != null) onArrive.call();
			}
			killAndErase();
			return;
		}

		x += velocity.x * Game.elapsed;
		y += velocity.y * Game.elapsed;

		// 飞行途中略微放大，像越飞越近的剑气
		scale.set( 1f + 0.08f * (age / life) );
	}

	@Override
	protected NoosaScript script() {
		SwordFxShader shader = SwordFxShader.get();
		shader.resetCamera();

		shader.setMode( 0 );
		shader.setTime( age );
		shader.setProgress( 1f );
		shader.setSize( width, height );

		return shader;
	}
}
