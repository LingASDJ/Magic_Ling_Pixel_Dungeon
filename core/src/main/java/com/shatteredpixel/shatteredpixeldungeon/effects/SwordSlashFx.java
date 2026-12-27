package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.SwordFxShader;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

/**
 * 澪一：斜贯目标的蓝紫色斩击特效。
 *
 * <p>由 {@link SwordFxShader} 的斩击模式程序化绘制：一条两端收尖的弧形光刃，
 * 蓝紫渐变配白色刃口高光；整个画布旋转成斜向，快速挥出后淡出。</p>
 */
public class SwordSlashFx extends Image {

	private static final float LIFE = 0.34f;
	/** 斩击光刃的长度与宽度（游戏像素） */
	private static final float LENGTH = 58f;
	private static final float THICKNESS = 26f;

	private float age;

	/** 在目标处放一道斜斩；有目标精灵时以精灵中心为斩击中心 */
	public static void play( Char target, int cell ) {
		PointF center;
		if (target != null && target.sprite != null) {
			center = target.sprite.center();
		} else {
			center = DungeonTilemap.tileCenterToWorld( cell );
		}
		play( center );
	}

	public static void play( PointF center ) {
		if (GameScene.scene == null || center == null) return;
		GameScene.effect( new SwordSlashFx( center ) );
	}

	private SwordSlashFx( PointF center ) {
		super( Assets.Interfaces.WHITE_RECT );

		width = LENGTH;
		height = THICKNESS;
		updateVertices();
		originToCenter();

		x = center.x - width / 2f;
		y = center.y - height / 2f;
		// 斜向：左上到右下 / 左下到右上二选一
		angle = (Random.Int( 2 ) == 0 ? -38f : 38f) + Random.Float( -6f, 6f );
	}

	@Override
	public void update() {
		super.update();

		age += Game.elapsed;
		if (age >= LIFE) {
			killAndErase();
			return;
		}

		float p = age / LIFE;
		// 快速挥出后保持一瞬，再淡出
		if (p > 0.55f) {
			alpha( 1f - (p - 0.55f) / 0.45f );
		} else {
			alpha( 1f );
		}
	}

	@Override
	protected NoosaScript script() {
		SwordFxShader shader = SwordFxShader.get();
		shader.resetCamera();

		shader.setMode( 1 );
		shader.setTime( age );
		// 挥砍动画在前半段完成，后半段只做淡出
		shader.setProgress( Math.min( 1f, age / (LIFE * 0.5f) ) );
		shader.setSize( width, height );

		return shader;
	}
}
