package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.EternalFrost;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FrostMistParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.FrostShellShader;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.particles.Emitter;

/**
 * 永冻状态的薄冰外壳。
 *
 * <p>一层很薄的冰覆在目标身上：中心几乎透明，被冻住的敌人依旧清晰可见，
 * 只有边缘稍厚、带一点淡蓝和霜花。画面由 {@link FrostShellShader} 程序化生成，
 * 不需要额外贴图，能套在任何大小的角色精灵上。</p>
 *
 * <p>同时会在精灵周围持续逸出淡蓝的冰雾（{@link FrostMistParticle}），
 * 柔化冰壳与地牢背景之间的边界。</p>
 */
public class FrostShell extends Image {

	/** 冰壳比精灵向外多包住的像素 */
	private static final float PADDING = 3f;
	/** 冰雾的补充间隔 */
	private static final float MIST_INTERVAL = 0.24f;

	private final CharSprite sprite;

	private float time;

	private Emitter mist;

	public FrostShell( CharSprite sprite ) {
		super( Assets.Interfaces.WHITE_RECT );

		this.sprite = sprite;

		syncBounds();
		spawnMist();
	}

	/** 每帧贴合到目标精灵的位置与大小上 */
	private void syncBounds() {
		float w = Math.max( 1f, sprite.width + PADDING * 2f );
		float h = Math.max( 1f, sprite.height + PADDING * 2f );

		if (w != width || h != height) {
			width = w;
			height = h;
			updateVertices();
		}

		x = sprite.x - PADDING;
		y = sprite.y - PADDING;

		visible = sprite.visible;
	}

	/** 在精灵周围持续补充冰雾 */
	private void spawnMist() {
		mist = GameScene.emitter();
		if (mist != null) {
			mist.pos( sprite );
			mist.pour( FrostMistParticle.FACTORY, MIST_INTERVAL );
		}
	}

	@Override
	public void update() {
		super.update();

		time += Game.elapsed;

		//精灵被移除、或者永冻已经解除时跟着消失
		if (sprite == null
				|| sprite.ch == null
				|| !sprite.exists
				|| !sprite.alive
				|| sprite.ch.buff( EternalFrost.class ) == null) {
			killAndErase();
			return;
		}

		syncBounds();
	}

	@Override
	public void kill() {
		//停止补充冰雾，已经飘着的让它自己散完
		if (mist != null) {
			mist.on = false;
			mist = null;
		}
		super.kill();
	}

	@Override
	protected NoosaScript script() {
		FrostShellShader shader = FrostShellShader.get();

		//ShaderScript 的相机缓存不会被 Game 每帧重置，必须手动刷新
		shader.resetCamera();

		shader.setTime( time );
		shader.setSize( width, height );

		return shader;
	}
}
