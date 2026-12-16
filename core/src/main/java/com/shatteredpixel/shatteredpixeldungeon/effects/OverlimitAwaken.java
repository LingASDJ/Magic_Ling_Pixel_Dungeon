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
 * <p>它是角色当前动画帧的一份拷贝，通过 {@link OverlimitAwakenShader}
 * 把像素重新着色成蓝白武装形态并叠加流动能量，叠在角色精灵之上。
 * 开启时从原色逐步变为武装形态，关闭时淡出露出原本的角色。</p>
 */
public class OverlimitAwaken extends Image {

	/** 变身为武装形态所需的时间 */
	private static final float MORPH_TIME = 0.35f;
	/** 出现/消失的淡入淡出时长 */
	private static final float FADE_TIME = 0.20f;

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
		shader.setMorph( morph );
		shader.setAlpha( Math.max( 0f, Math.min( 1f, fade ) ) );

		return shader;
	}
}
