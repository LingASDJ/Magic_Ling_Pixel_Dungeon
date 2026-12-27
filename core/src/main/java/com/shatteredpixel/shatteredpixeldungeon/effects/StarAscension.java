package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.StarAscensionShader;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

/**
 * 群星契约：被 SpiritBow 击杀时的“灵魂归星”效果。
 *
 * <p>节奏：</p>
 * <ol>
 *   <li>贴身星光先向敌人汇聚；</li>
 *   <li>敌人素材化成粒子向四周炸散（同时本体淡出消失）；</li>
 *   <li>所有星尘转为向上飞升，在星空里渐隐。</li>
 * </ol>
 */
public class StarAscension extends Group {

	/** 总时长 */
	private static final float DURATION = 1.70f;
	/** 阶段切换时间点（占总时长比例） */
	private static final float GATHER_END = 0.34f;
	private static final float BURST_END = 0.60f;

	/** 汇聚的星尘数量 */
	private static final int PARTICLE_COUNT = 34;

	private final CharSprite target;
	private final float centerX;
	private final float centerY;

	private final Flash flash;

	private boolean burst;
	private boolean risen;

	private float time;

	/**
	 * 播放一次“灵魂归星”效果。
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
		parent.add( new StarAscension( null, x, y ) );
	}

	private StarAscension( CharSprite target, float x, float y ) {
		this.target = target;
		centerX = x;
		centerY = y;

		// 贴身星光：先围绕敌人，稍后向它汇聚
		for (int i = 0; i < PARTICLE_COUNT; i++) {
			float ang = Random.Float( 0f, 6.2832f );
			float dist = Random.Float( 20f, 44f );
			float px = centerX + (float)Math.cos( ang ) * dist;
			float py = centerY + (float)Math.sin( ang ) * dist * 0.65f;

			add( new SoulParticle( px, py, centerX, centerY ) );
		}

		flash = new Flash();
		add( flash );

		layout( 0f );
	}

	@Override
	public void update() {
		super.update();

		time += Game.elapsed;
		float t = time / DURATION;

		// 敌人本体在汇聚结束前淡出，随后由星尘代替
		if (target != null) {
			float bodyFade = 1f - clamp01( (t - GATHER_END * 0.7f) / 0.08f );
			target.alpha( bodyFade );
		}

		// 阶段 2：本体碎成粒子散开
		if (!burst && t >= GATHER_END) {
			burst = true;
			for (Gizmo g : members) {
				if (g instanceof SoulParticle) {
					((SoulParticle) g).burst();
				}
			}
		}

		// 阶段 3：星尘向上飞升
		if (!risen && t >= BURST_END) {
			risen = true;
			for (Gizmo g : members) {
				if (g instanceof SoulParticle) {
					((SoulParticle) g).rise();
				}
			}
		}

		if (t >= 1f) {
			killAndErase();
			return;
		}

		layout( t );
	}

	private void layout( float t ) {
		// 爆发闪光：只在炸散的一瞬间亮起
		float flashT = clamp01( (t - GATHER_END) / (BURST_END - GATHER_END) );
		boolean visible = t >= GATHER_END && t <= BURST_END + 0.05f;

		flash.visible = visible;
		if (visible) {
			float s = 0.6f + 1.1f * flashT;
			flash.x = centerX - flash.width * s / 2f;
			flash.y = centerY - flash.height * s / 2f;
			flash.scale.set( s );
			flash.setLife( (1f - flashT) * 0.9f );
			flash.setTime( time );
		}
	}

	private static float clamp01( float v ) {
		return v < 0f ? 0f : (v > 1f ? 1f : v);
	}

	/** 爆发闪光 */
	private static class Flash extends Image {

		private float time;
		private float life = 1f;

		Flash() {
			super( Assets.Interfaces.WHITE_RECT );

			width = 40f;
			height = 40f;
			updateVertices();
			originToCenter();
		}

		void setTime( float value ) { time = value; }
		void setLife( float value ) { life = value; }

		@Override
		public void draw() {
			Blending.setLightMode();
			super.draw();
			Blending.setNormalMode();
		}

		@Override
		protected NoosaScript script() {
			StarAscensionShader shader = StarAscensionShader.get();
			shader.resetCamera();
			shader.setMode( 0 );
			shader.setTime( time );
			shader.setLife( life );
			return shader;
		}
	}

	/** 三个阶段：汇聚 → 炸散 → 飞升 */
	private static class SoulParticle extends Image {

		private static final float LIFE = 1.70f;

		private final float anchorX;
		private final float anchorY;

		private float age;
		private float vx;
		private float vy;
		private int phase;

		SoulParticle( float x, float y, float anchorX, float anchorY ) {
			super( Assets.Interfaces.WHITE_RECT );

			width = Random.Float( 8f, 13f );
			height = width;
			updateVertices();
			originToCenter();

			this.x = x - width / 2f;
			this.y = y - height / 2f;
			this.anchorX = anchorX;
			this.anchorY = anchorY;
		}

		void burst() {
			phase = 1;
			float ang = Random.Float( 0f, 6.2832f );
			float speed = Random.Float( 22f, 70f );
			vx = (float)Math.cos( ang ) * speed;
			vy = (float)Math.sin( ang ) * speed * 0.65f;
		}

		void rise() {
			phase = 2;
			vx *= 0.25f;
			vy = -Random.Float( 72f, 120f );
		}

		@Override
		public void update() {
			super.update();

			age += Game.elapsed;
			if (age >= LIFE) {
				killAndErase();
				return;
			}

			float dt = Game.elapsed;

			if (phase == 0) {
				// 汇聚到敌人身上
				float dx = anchorX - (x + width / 2f);
				float dy = anchorY - (y + height / 2f);
				float d = Math.max( 1f, (float)Math.sqrt( dx * dx + dy * dy ) );
				float speed = 72f;
				x += dx / d * speed * dt;
				y += dy / d * speed * dt;
			} else if (phase == 1) {
				// 炸散
				x += vx * dt;
				y += vy * dt;
				vx *= 0.965f;
				vy *= 0.965f;
			} else {
				// 飞升，越往上越慢地淡出
				x += vx * dt;
				y += vy * dt;
				vy -= 26f * dt;
			}

			float t = age / LIFE;
			alpha( 1f - t );
			scale.set( 1f + 0.4f * t );
		}

		@Override
		public void draw() {
			Blending.setLightMode();
			super.draw();
			Blending.setNormalMode();
		}

		@Override
		protected NoosaScript script() {
			StarAscensionShader shader = StarAscensionShader.get();
			shader.resetCamera();
			shader.setMode( 1 );
			shader.setTime( age );
			shader.setLife( 1f - age / LIFE );
			return shader;
		}
	}
}
