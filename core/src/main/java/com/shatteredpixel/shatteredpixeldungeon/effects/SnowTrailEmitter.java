package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.watabou.noosa.particles.Emitter;

/**
 * 雪夜猎礼 SpiritBow 箭矢的“雪夜”拖尾发射器。
 *
 * <p>沿用森之祝福叶粒子拖尾的机制：由 {@code SpiritBow.SpiritArrow.emitter()} 返回，
 * {@code ItemSprite} 负责把它挂到箭矢精灵上并调用 {@code pos(target)}。发射坐标直接
 * 使用父类 {@link Emitter#emit(int)} 的结果，不做任何自定义坐标换算，因此与箭矢、
 * 地图处于同一坐标系，镜头滚动或角色移动都不会错位。</p>
 */
public class SnowTrailEmitter extends Emitter {

	/** 发射间隔（秒）：箭矢大约每 8~10 像素留下一枚碎片 */
	private static final float INTERVAL = 0.032f;

	/** 本次发射的飞行方向（度），由 emit() 计算后交给 factory */
	private float spawnAngle;

	public SnowTrailEmitter() {
		// 与森之祝福完全一致：相对箭矢精灵偏移 (5,5)，fillTarget=false 跟随精灵
		pos( 5, 5 );
		fillTarget = false;

		pour( FACTORY, INTERVAL );
	}

	@Override
	protected void emit( int index ) {
		if (target == null) return;

		// 只补充方向信息，坐标仍然交给父类 Emitter.emit 计算
		spawnAngle = (float)Math.toDegrees( Math.atan2( target.speed.y, target.speed.x ) );

		super.emit( index );
	}

	private static final Factory FACTORY = new Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			SnowTrailEmitter trail = (SnowTrailEmitter)emitter;
			emitter.add( new SnowArrowTrail( x, y, trail.spawnAngle ) );
		}

		@Override
		public boolean lightMode() {
			// 整个发射器用加色混合，碎片叠成柔和的雪夜光迹
			return true;
		}
	};

	@Override
	public void kill() {
		super.kill();
		// 粒子放完后把自己从父组里彻底摘掉，避免死发射器一直占着槽位
		if (parent != null) {
			parent.erase( this );
		}
	}
}
