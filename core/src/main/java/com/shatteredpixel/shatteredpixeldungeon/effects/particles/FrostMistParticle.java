package com.shatteredpixel.shatteredpixeldungeon.effects.particles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Random;

/**
 * 永冻冰壳周围逸出的淡蓝冰雾。
 *
 * 复用游戏里蒸汽（{@link com.shatteredpixel.shatteredpixeldungeon.effects.Speck} 的 STEAM 帧）的柔和云团，
 * 但换成淡蓝色、尺寸更小、缓慢向外扩散并上飘，用来柔化冰壳与场景之间的边界。
 */
public class FrostMistParticle extends Image {

	/** Speck 贴图里 STEAM 帧的下标 */
	private static final int STEAM_FRAME = 13;
	private static final int FRAME_SIZE = 7;

	private static TextureFilm film;

	public static final Emitter.Factory FACTORY = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((FrostMistParticle)emitter.recycle( FrostMistParticle.class )).reset( x, y );
		}
	};

	private float lifespan;
	private float left;
	private float baseScale;

	public FrostMistParticle() {
		super( Assets.Effects.SPECKS );

		if (film == null) {
			film = new TextureFilm( texture, FRAME_SIZE, FRAME_SIZE );
		}
		frame( film.get( STEAM_FRAME ) );

		origin.set( width / 2f, height / 2f );
	}

	public void reset( float x, float y ) {
		revive();

		lifespan = Random.Float( 1.0f, 1.8f );
		left = lifespan;

		this.x = x - width / 2f;
		this.y = y - height / 2f;

		baseScale = Random.Float( 0.45f, 0.85f );
		scale.set( baseScale );

		//缓慢向外、向上飘散
		speed.set( Random.Float( -10f, 10f ), Random.Float( -16f, -6f ) );
		acc.set( 0, -3f );

		angle = Random.Float( 360 );
		angularSpeed = Random.Float( -25f, 25f );

		//淡淡的冰蓝
		hardlight( 0.58f, 0.86f, 1.0f );
		am = 0;
	}

	@Override
	public void update() {
		super.update();

		left -= Game.elapsed;
		if (left <= 0) {
			kill();
			return;
		}

		float p = 1f - left / lifespan;

		//两端淡入淡出，整体很淡，只起柔和边界的作用
		am = (p < 0.25f ? p / 0.25f : 1f - (p - 0.25f) / 0.75f) * 0.55f;

		//飘的过程中慢慢扩散
		scale.set( baseScale * (1f + p * 0.6f) );
	}
}
