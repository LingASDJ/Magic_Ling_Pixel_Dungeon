package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.RenderedText;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

/**
 * 识破触发时，在攻击者头顶弹出的红色“危”字（类似只狼的危字预警）。
 *
 * <p>文字由 {@link RenderedText} 直接绘制成世界空间特效：先略微放大弹出，
 * 再停留一瞬后淡出。文字测量必须在渲染线程进行，因此 {@link #show(Char)}
 * 会通过 {@link Game#runOnRenderThread(Callback)} 创建。</p>
 */
public class InsightDangerFx extends RenderedText {

	/** 显示总时长 */
	private static final float LIFE = 0.8f;
	/** 字号（游戏像素） */
	private static final int FONT_SIZE = 22;
	/** 醒目的红色 */
	private static final int COLOR = 0xFF2626;

	private final float centerX;
	/** 文字底边所在位置：攻击者头顶上方 */
	private final float bottomY;
	private final float baseScale;

	private float age;

	/** 在 target 头顶弹出红色“危”字 */
	public static void show( final Char target ) {
		if (target == null || target.sprite == null) return;
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				if (GameScene.scene == null || target.sprite == null || !target.sprite.visible) return;
				GameScene.effect( new InsightDangerFx( target ) );
			}
		} );
	}

	private InsightDangerFx( Char target ) {
		super(Messages.get(Char.class,"warning"), 12 * PixelScene.defaultZoom );

		baseScale = 1f / PixelScene.defaultZoom;
		scale.set( baseScale );
		hardlight( COLOR );

		PointF center = target.sprite.destinationCenter();
		centerX = center.x;
		bottomY = center.y - target.sprite.height() / 2f - 3f;
		updatePosition();
	}

	private void updatePosition() {
		x = centerX - width * scale.x / 2f;
		y = bottomY - height * scale.y;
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
		// 弹出：前一小段从大缩回原尺寸
		float pop = p < 0.18f ? 1.6f - 0.6f * (p / 0.18f) : 1f;
		scale.set( baseScale * pop );
		updatePosition();

		// 后半段淡出
		if (p > 0.55f) {
			alpha( 1f - (p - 0.55f) / 0.45f );
		} else {
			alpha( 1f );
		}
	}
}
