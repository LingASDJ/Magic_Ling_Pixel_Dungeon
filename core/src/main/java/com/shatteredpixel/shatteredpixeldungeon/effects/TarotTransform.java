package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.TarotTransformShader;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSkins;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.utils.PointF;

/**
 * 群星契约“星空塔罗牌翻面变身”特效。
 *
 * <p>形态切换时在英雄身上播放：卡牌弹出、绕竖轴翻面，正反面分别绘制
 * 当前形态与目标形态的符号；翻面瞬间牌面扭曲，同时释放一圈蓝紫色的
 * 空间扭曲光场。牌面和光场全部由 {@link TarotTransformShader} 程序化生成，
 * 不依赖任何美术素材，也不含任何文字。</p>
 */
public class TarotTransform extends Group {

	/** 整个特效的时长 */
	private static final float DURATION = 1.15f;
	/** 卡牌尺寸（世界像素） */
	private static final float CARD_W = 28f;
	private static final float CARD_H = 44f;
	/** 空间扭曲光场尺寸 */
	private static final float WARP_SIZE = 72f;

	private final float baseX;
	private final float baseY;

	/** 特效结束时回调（用于让英雄恢复显示并换到新形态） */
	private final Runnable onFinish;
	private boolean finished;

	private float time;

	private final TarotCard card;
	private final TarotWarp warp;

	/**
	 * 播放一次变身特效。
	 *
	 * @param parent   英雄精灵所在的组（保留参数，实际挂到场景顶层以便覆盖 UI）
	 * @param center   英雄中心的世界坐标，卡牌就出现在这里（本体变身）
	 * @param fromForm 切换前的形态序号
	 * @param toForm   切换后的形态序号
	 * @param onFinish 特效结束后的回调；会被调用且只调用一次
	 * @return 是否成功开始播放
	 */
	public static boolean play( Group parent, PointF center, int fromForm, int toForm, Runnable onFinish ) {
		if (center == null || GameScene.scene == null) return false;
		new TarotTransform( center.x, center.y, fromForm, toForm, onFinish );
		return true;
	}

	/**
	 * 切换皮肤时在英雄本体位置播放一次塔罗牌翻面。
	 *
	 * <p>期间英雄隐藏、行动暂停，翻面结束后恢复显示并唤醒 actor。
	 * 与形态切换共用同一套塔罗牌效果。</p>
	 *
	 * @param hero 目标英雄
	 * @return 是否成功开始播放
	 */
	public static boolean playSkinSwitch( Hero hero ) {
		if (hero == null || hero.sprite == null || hero.sprite.parent == null) return false;
		if (GameScene.scene == null) return false;

		final CharSprite sprite = hero.sprite;
		int form = HeroSkins.formIndex( hero );

		hero.transforming = true;
		hero.busy();
		sprite.visible = false;

		boolean started = play( sprite.parent, sprite.center(), 1 - form, form, () -> {
			hero.transforming = false;
			if (sprite.parent != null) {
				sprite.visible = true;
			}
			hero.next();
		} );

		if (!started) {
			hero.transforming = false;
			sprite.visible = true;
		}

		return started;
	}

	private TarotTransform( float x, float y, int fromForm, int toForm, Runnable onFinish ) {
		baseX = x;
		baseY = y;
		this.onFinish = onFinish;

		// 牌与光场使用世界坐标，挂在场景顶层，用主相机绘制
		camera = Camera.main;

		// 光场先画、卡牌后画，保证卡牌始终在最上层
		warp = new TarotWarp();
		add( warp );

		card = new TarotCard( fromForm, toForm );
		add( card );

		GameScene scene = GameScene.scene;
		if (scene != null) {
			scene.add( this );
			scene.bringToFront( this );
		}

		layout( 0f );
	}

	@Override
	public void update() {
		super.update();

		time += Game.elapsed;
		float t = time / DURATION;
		if (t >= 1f) {
			finish();
			killAndErase();
			return;
		}

		layout( t );
	}

	@Override
	public void kill() {
		// 中途被销毁（切场景等）也要恢复英雄，避免英雄一直不可见
		finish();
		super.kill();
	}

	@Override
	public void destroy() {
		// 场景销毁走 destroy 而不是 kill，这里也要保证回调执行
		finish();
		super.destroy();
	}

	private void finish() {
		if (finished) return;
		finished = true;

		if (onFinish != null) {
			onFinish.run();
		}
	}

	private void layout( float t ) {
		// 出现 → 翻面 → 扩大淡出
		float appear = clamp01( t / 0.14f );
		float flip = clamp01( (t - 0.16f) / 0.55f );

		float fadeT = clamp01( (t - 0.72f) / 0.28f );
		float fade = 1f - fadeT;
		float expand = 1f + 0.9f * fadeT;
		float life = appear * fade;

		float pop = 0.55f + 0.45f * easeOut( appear );
		// 从略低处浮到本体位置，最终卡牌中心就是英雄中心
		float rise = (1f - easeOut( appear )) * 12f;

		// 卡牌：以自身中心为原点，x 轴压扁模拟绕竖轴翻转；结束后整体扩大再淡出
		float cardScale = pop * expand;
		card.x = baseX - card.width / 2f;
		card.y = baseY + rise - card.height / 2f;
		card.scale.set( cardScale, cardScale );
		card.scale.x = cardScale * Math.max( 0.03f, Math.abs( (float)Math.cos( flip * Math.PI ) ) );

		card.setTime( time );
		card.setFlip( flip );
		card.setLife( life );

		// 空间扭曲光场：翻面时最强，向外扩散，最后一起淡出
		float warpT = clamp01( (t - 0.04f) / 0.9f );
		float warpLife = (float)Math.sin( Math.PI * warpT ) * fade;

		warp.x = baseX - warp.width / 2f;
		warp.y = baseY - warp.height / 2f;
		float ws = (0.55f + 1.2f * warpT) * (1f + 0.7f * fadeT);
		warp.scale.set( ws, ws );

		warp.setTime( time );
		warp.setFlip( flip );
		warp.setLife( warpLife * 0.95f );
	}

	private static float clamp01( float v ) {
		return v < 0f ? 0f : (v > 1f ? 1f : v);
	}

	private static float easeOut( float v ) {
		return 1f - (1f - v) * (1f - v);
	}

	/** 塔罗牌本体：底色、星环、符号、金色描边全部由 shader 绘制。 */
	private static class TarotCard extends Image {

		private final float formA;
		private final float formB;

		private float time;
		private float flip;
		private float life;

		TarotCard( int fromForm, int toForm ) {
			super( Assets.Interfaces.WHITE_RECT );

			formA = fromForm;
			formB = toForm;

			width = CARD_W;
			height = CARD_H;
			updateVertices();
			originToCenter();
		}

		void setTime( float value ) { time = value; }
		void setFlip( float value ) { flip = value; }
		void setLife( float value ) { life = value; }

		@Override
		protected NoosaScript script() {
			TarotTransformShader shader = TarotTransformShader.get();

			// ShaderScript 的相机缓存不会被 Game 每帧重置，必须手动刷新
			shader.resetCamera();

			shader.setMode( 0 );
			shader.setTime( time );
			shader.setFlip( flip );
			shader.setLife( life );
			shader.setFormA( formA );
			shader.setFormB( formB );
			shader.setSize( width, height );
			return shader;
		}
	}

	/** 卡牌周围的空间扭曲光场（加色混合）。 */
	private static class TarotWarp extends Image {

		private float time;
		private float flip;
		private float life;

		TarotWarp() {
			super( Assets.Interfaces.WHITE_RECT );

			width = WARP_SIZE;
			height = WARP_SIZE;
			updateVertices();
			originToCenter();
		}

		void setTime( float value ) { time = value; }
		void setFlip( float value ) { flip = value; }
		void setLife( float value ) { life = value; }

		@Override
		public void draw() {
			Blending.setLightMode();
			super.draw();
			Blending.setNormalMode();
		}

		@Override
		protected NoosaScript script() {
			TarotTransformShader shader = TarotTransformShader.get();
			shader.resetCamera();

			shader.setMode( 1 );
			shader.setTime( time );
			shader.setFlip( flip );
			shader.setLife( life );
			shader.setSize( width, height );
			return shader;
		}
	}
}
