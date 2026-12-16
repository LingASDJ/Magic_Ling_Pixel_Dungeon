package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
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
 * <p>由一个把目标染成冰蓝寒气色的覆盖层，以及浮在目标头顶的蓝色恶魔头标记组成。
 * 恶魔头直接取 demon.png 的头部像素再重新着色，保持游戏原本的像素画风；
 * 目标死亡或侵蚀解除后自动淡出并销毁。</p>
 */
public class DemonicPossessionFx extends Group {

	/** 淡入淡出时长 */
	private static final float FADE_TIME = 0.25f;

	/** 恶魔头围绕目标中心旋转的速度（度/秒） */
	public static float rotationSpeed = 30f;

	/** demon.png 中第一帧恶魔头的像素区域 */
	private static final int HEAD_X = 0;
	private static final int HEAD_Y = 0;
	private static final int HEAD_W = 12;
	private static final int HEAD_H = 8;

	private final CharSprite sprite;

	private final Overlay overlay;
	private final Head head;

	private float time;
	private float fade;

	public DemonicPossessionFx( CharSprite sprite ) {
		this.sprite = sprite;

		this.overlay = new Overlay( sprite );
		this.head = new Head();

		add( overlay );
		add( head );

		sync();
	}

	/** 同步覆盖层与角色的纹理、帧、朝向、位置、透明度，并让恶魔头浮在瞄准的头顶 */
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

		// 恶魔头标记围绕目标中心旋转，同时上下悬浮
		float angle = time * rotationSpeed * (float)Math.PI / 180f;
		float orbit = Math.max( sprite.width, sprite.height ) * 0.75f;
		float cx = sprite.x + sprite.width / 2f;
		float cy = sprite.y + sprite.height / 2f;
		float bob = (float)Math.sin( time * 3f ) * 2f;

		head.x = cx + (float)Math.cos( angle ) * orbit - head.width / 2f;
		head.y = cy + (float)Math.sin( angle ) * orbit - head.height / 2f + bob;
		head.visible = sprite.visible;
		head.alpha( sprite.alpha() );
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

	/** 覆盖层：把被侵蚀目标重映射成冰蓝寒气配色 */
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
			shader.setAlpha( fade );

			return shader;
		}
	}

	/** 蓝色恶魔头标记：取 demon.png 的头部像素，由 shader 重新着色 */
	private class Head extends Image {

		Head() {
			super( Assets.Sprites.IMP, HEAD_X, HEAD_Y, HEAD_W, HEAD_H );
		}

		@Override
		protected NoosaScript script() {
			DemonicWillShader shader = DemonicWillShader.get();
			shader.resetCamera();

			shader.setMode( 1 );
			shader.setTime( time );
			shader.setSize( width, height );
			shader.setAlpha( fade );

			return shader;
		}
	}
}
