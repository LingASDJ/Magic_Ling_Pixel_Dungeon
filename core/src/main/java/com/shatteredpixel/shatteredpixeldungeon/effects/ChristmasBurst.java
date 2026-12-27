package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.ChristmasBurstShader;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

/**
 * 雪夜猎礼：被 SpiritBow 击败时播放的圣诞节特效。
 *
 * <p>对应皮肤描述：圣诞夜密林落雪、松枝间暖灯、远处铃音、绯红冬装。
 * 敌人位置先亮起一团暖金色灯光，随后雪花、金色铃光与绯红缎带向四周散开：
 * 雪花缓缓飘落，铃光轻轻上浮闪烁，红白缎带旋转下落。</p>
 */
public class ChristmasBurst extends Group {

	/** 特效总时长 */
	private static final float DURATION = 1.5f;
	/** 每种元素的数量 */
	private static final int PER_TYPE = 12;

	/** 元素类型：1 雪花 / 2 金铃灯火 / 3 绯红缎带 */
	private static final int SNOW = 1;
	private static final int BELL = 2;
	private static final int RIBBON = 3;

	private float time;

	/**
	 * 在目标位置播放一次圣诞节特效。
	 *
	 * @param target 刚死亡的敌人精灵
	 */
	public static void play( CharSprite target ) {
		if (target == null || target.parent == null) return;
		PointF center = target.center();
		play( target.parent, center.x, center.y );
	}

	/** 在没有真实敌人的场景（如皮肤预览的模拟地牢）中按位置播放。 */
	public static void play( Group parent, float x, float y ) {
		if (parent == null) return;
		parent.add( new ChristmasBurst( x, y ) );
	}

	private ChristmasBurst( float x, float y ) {
		Flash flash = new Flash();
		flash.x = x - flash.width / 2f;
		flash.y = y - flash.height / 2f;
		add( flash );

		for (int i = 0; i < PER_TYPE; i++) {
			add( new Ornament( x, y, SNOW ) );
			add( new Ornament( x, y, BELL ) );
			add( new Ornament( x, y, RIBBON ) );
		}
	}

	@Override
	public void update() {
		super.update();

		time += Game.elapsed;
		if (time >= DURATION) {
			killAndErase();
		}
	}

	/** 中心暖金色灯光 */
	private static class Flash extends Image {

		private static final float LIFE = 0.30f;

		private float age;

		Flash() {
			super( Assets.Interfaces.WHITE_RECT );

			width = 40f;
			height = 40f;
			updateVertices();
			originToCenter();
		}

		@Override
		public void update() {
			super.update();

			age += Game.elapsed;
			if (age >= LIFE) {
				killAndErase();
				return;
			}

			float t = age / LIFE;
			scale.set( 0.6f + 1.3f * t );
			alpha( 1f - t );
		}

		@Override
		public void draw() {
			Blending.setLightMode();
			super.draw();
			Blending.setNormalMode();
		}

		@Override
		protected NoosaScript script() {
			ChristmasBurstShader shader = ChristmasBurstShader.get();
			shader.resetCamera();
			shader.setMode( 0 );
			shader.setLife( 1f - age / LIFE );
			return shader;
		}
	}

	/** 雪花 / 铃光 / 缎带 */
	private static class Ornament extends Image {

		private final int type;
		private final float seed = Random.Float( 100f );

		private float age;
		private float life;
		private float vx;
		private float vy;
		private float spin;

		Ornament( float x, float y, int type ) {
			super( Assets.Interfaces.WHITE_RECT );
			this.type = type;

			if (type == RIBBON) {
				width = Random.Float( 13f, 18f );
				height = Random.Float( 6f, 9f );
			} else {
				width = type == SNOW ? Random.Float( 10f, 14f ) : Random.Float( 8f, 12f );
				height = width;
			}
			updateVertices();
			originToCenter();

			this.x = x - width / 2f;
			this.y = y - height / 2f;

			float ang = Random.Float( 0f, 6.2832f );
			float speed;
			if (type == SNOW) {
				speed = Random.Float( 40f, 140f );
				spin = Random.Float( -2f, 2f );
				life = Random.Float( 1.0f, 1.4f );
			} else if (type == BELL) {
				speed = Random.Float( 80f, 220f );
				spin = Random.Float( -3f, 3f );
				life = Random.Float( 0.9f, 1.3f );
			} else {
				speed = Random.Float( 120f, 300f );
				spin = Random.Float( -8f, 8f );
				life = Random.Float( 1.0f, 1.4f );
			}

			vx = (float)Math.cos( ang ) * speed;
			vy = (float)Math.sin( ang ) * speed - Random.Float( 20f, 60f );
			angle = Random.Float( 0f, 360f );
			alpha( 1f );
		}

		@Override
		public void update() {
			super.update();

			age += Game.elapsed;
			if (age >= life) {
				killAndErase();
				return;
			}

			float dt = Game.elapsed;
			vx *= 0.99f;

			if (type == SNOW) {
				// 雪花：缓缓飘落
				vy += 60f * dt;
			} else if (type == BELL) {
				// 铃光：轻轻上浮
				vy -= 15f * dt;
			} else {
				// 缎带：快速下落
				vy += 260f * dt;
			}

			x += vx * dt;
			y += vy * dt;
			angle += spin * dt;

			alpha( 1f - age / life );
		}

		@Override
		protected NoosaScript script() {
			ChristmasBurstShader shader = ChristmasBurstShader.get();
			shader.resetCamera();
			shader.setMode( type );
			shader.setTime( age );
			shader.setSeed( seed );
			shader.setRot( (float)Math.toRadians( angle ) );
			shader.setLife( 1f - age / life );
			return shader;
		}
	}
}
