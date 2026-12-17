package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword.OverlimitForm;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.OverlimitAwakenShader;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.utils.RectF;

/**
 * 超限魔武（OverlimitForm）开启期间，角色变身为“武装形态”的覆盖层。
 *
 * <p>它读取角色当前动画帧，通过 {@link OverlimitAwakenShader} 只绘制
 * 角色轮廓外围的一圈亮青色描边（立绘本体不重绘，保持透明），叠在角色精灵之上。
 * 开启时描边逐渐浮现，关闭时淡出。</p>
 */
public class OverlimitAwaken extends Image {

	/** 变身为武装形态所需的时间 */
	private static final float MORPH_TIME = 0.35f;
	/** 出现/消失的淡入淡出时长 */
	private static final float FADE_TIME = 0.20f;
	/** 覆盖层向四周扩展的像素数，给立绘外围的描边留出位置 */
	private static final float PAD = 3f;

	private final CharSprite sprite;

	private float time;
	private float fade;
	private float morph;

	public OverlimitAwaken( CharSprite sprite ) {
		super( sprite.texture );

		this.sprite = sprite;
		sync();
	}

	/** 每帧同步角色精灵的纹理、当前动画帧、朝向与位置 */
	private void sync() {
		if (sprite.texture != null && sprite.texture != texture) {
			texture = sprite.texture;
		}

		//角色转向时会镜像精灵；覆盖层必须跟着镜像，否则边缘会露出原色
		boolean flipChanged = flipHorizontal != sprite.flipHorizontal;
		flipHorizontal = sprite.flipHorizontal;

		RectF f = sprite.frame();
		if (flipChanged || !f.equals( frame() )) {
			frame( f );
		}

		x = sprite.x;
		y = sprite.y;
		visible = sprite.visible;
		alpha( sprite.alpha() );
	}

	@Override
	public void update() {
		super.update();

		time += Game.elapsed;

		boolean active = sprite != null
				&& sprite.ch != null
				&& sprite.exists
				&& sprite.alive
				&& sprite.ch.buff( OverlimitForm.class ) != null;

		if (active) {
			sync();
			fade = Math.min( 1f, fade + Game.elapsed / FADE_TIME );
			morph = Math.min( 1f, morph + Game.elapsed / MORPH_TIME );
		} else {
			if (sprite != null && sprite.ch != null && sprite.exists && sprite.alive) {
				sync();
			}

			fade -= Game.elapsed / FADE_TIME;
			if (fade <= 0f) {
				killAndErase();
			}
		}
	}

	@Override
	protected NoosaScript script() {
		OverlimitAwakenShader shader = OverlimitAwakenShader.get();
		shader.resetCamera();

		shader.setTime( time );
		shader.setSize( width, height );
		shader.setTextureSize( texture.width, texture.height );
		shader.setFrame( frame.left, frame.top, frame.right, frame.bottom );
		shader.setFlip( flipHorizontal ? 1f : 0f );
		shader.setMorph( morph );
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
