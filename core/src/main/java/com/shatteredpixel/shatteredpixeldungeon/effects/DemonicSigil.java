package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.DemonicPossession;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.DemonicWillShader;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;

/**
 * 恶魔旨意：被侵蚀目标脚下的诅咒法阵（三角形 + 双环 + 符文），放在地面层，自动旋转。
 */
public class DemonicSigil extends Image {

	/** 法阵的旋转速度（度/秒），可自行调整 */
	public static float rotationSpeed = 20f;

	/** 法阵直径 */
	private static final float SIZE = 30f;
	/** 淡入淡出时长 */
	private static final float FADE_TIME = 0.25f;

	private final CharSprite sprite;

	private float time;
	private float fade;
	private float rotation;

	public DemonicSigil( CharSprite sprite ) {
		super( Assets.Interfaces.WHITE_RECT );

		this.sprite = sprite;

		width = SIZE;
		height = SIZE;
		updateVertices();
		originToCenter();

		sync();
	}

	private void sync() {
		// 以目标脚底中心为法阵中心
		x = sprite.x + sprite.width / 2f - width / 2f;
		y = sprite.y + sprite.height - height / 2f - 2f;
		visible = sprite.visible;
		alpha( sprite.alpha() );
	}

	@Override
	public void update() {
		super.update();

		time += Game.elapsed;
		rotation += rotationSpeed * Game.elapsed * (float)Math.PI / 180f;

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

	@Override
	protected NoosaScript script() {
		DemonicWillShader shader = DemonicWillShader.get();
		shader.resetCamera();

		shader.setMode( 3 );
		shader.setTime( time );
		shader.setSize( width, height );
		shader.setRotation( rotation );
		shader.setAlpha( Math.max( 0f, Math.min( 1f, fade ) ) );

		return shader;
	}
}
