package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.DemonicPossession;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.DemonicWillShader;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.utils.RectF;

/**
 * 恶魔旨意：被侵蚀目标身上的持续效果。
 *
 * <p>只给目标立绘外围画一圈红色发光描边（立绘本体不重绘，保持原样），
 * 与脚下的诅咒法阵（{@link DemonicSigil}）配合。目标死亡或侵蚀解除后自动淡出并销毁。</p>
 */
public class DemonicPossessionFx extends Group {

	/** 淡入淡出时长 */
	private static final float FADE_TIME = 0.25f;
	/** 覆盖层向四周扩展的像素数，给立绘外围的描边留出位置 */
	private static final float PAD = 3f;

	private final CharSprite sprite;

	private final Overlay overlay;

	private float time;
	private float fade;

	public DemonicPossessionFx( CharSprite sprite ) {
		this.sprite = sprite;

		this.overlay = new Overlay( sprite );
		add( overlay );

		sync();
	}

	/** 同步覆盖层与角色的纹理、帧、朝向、位置、透明度 */
	private void sync() {
		if (sprite.texture != null && sprite.texture != overlay.texture) {
			overlay.texture = sprite.texture;
		}

		boolean flipChanged = overlay.flipHorizontal != sprite.flipHorizontal;
		overlay.flipHorizontal = sprite.flipHorizontal;

		RectF f = sprite.frame();
		if (flipChanged || !f.equals( overlay.frame() )) {
			overlay.frame( f );
		}

		overlay.x = sprite.x;
		overlay.y = sprite.y;
		overlay.visible = sprite.visible;
		overlay.alpha( sprite.alpha() );
	}

	@Override
	public void update() {
		super.update();

		time += Game.elapsed;

		boolean active = sprite != null
				&& sprite.ch != null
				&& sprite.exists
				&& sprite.alive
				&& sprite.ch.buff( DemonicPossession.class ) != null;

		if (active) {
			sync();
			fade = Math.min( 1f, fade + Game.elapsed / FADE_TIME );
		} else {
			fade -= Game.elapsed / FADE_TIME;
			if (fade <= 0f) {
				killAndErase();
			}
		}
	}

	/** 覆盖层：只绘制立绘外围的红色描边 */
	private class Overlay extends Image {

		Overlay( CharSprite sprite ) {
			super( sprite.texture );
		}

		@Override
		protected NoosaScript script() {
			DemonicWillShader shader = DemonicWillShader.get();
			shader.resetCamera();

			shader.setMode( 0 );
			shader.setTime( time );
			shader.setSize( width, height );
			shader.setTextureSize( texture.width, texture.height );
			shader.setFrame( frame.left, frame.top, frame.right, frame.bottom );
			shader.setFlip( flipHorizontal ? 1f : 0f );
			shader.setAlpha( Math.max( 0f, Math.min( 1f, fade ) ) );

			return shader;
		}

		@Override
		protected void updateVertices() {
			// 顶点向四周扩张 PAD 像素，立绘外围的描边才有地方绘制
			vertices[0] = -PAD;
			vertices[1] = -PAD;
			vertices[4] = width + PAD;
			vertices[5] = -PAD;
			vertices[8] = width + PAD;
			vertices[9] = height + PAD;
			vertices[12] = -PAD;
			vertices[13] = height + PAD;
			dirty = true;
		}
	}
}
