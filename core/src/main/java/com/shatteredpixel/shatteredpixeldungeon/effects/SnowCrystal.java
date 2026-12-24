package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.SnowCrystalShader;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;

/**
 * 雪夜猎礼专属雪花粒子：纯代码绘制的六角冰晶。
 *
 * <p>正常情况：在英雄身体周围缓慢沿椭圆环绕，寿命结束后原地渐变消失；</p>
 * <p>当漂浮（Levitation）效果结束或转场效果结束时，调用 {@link #scatter()}，
 * 剩余雪花向四周散开后消失。</p>
 */
public class SnowCrystal extends Image {

	private float cx;
	private float cy;
	private final float radX;
	private final float radY;
	private final float speed;
	private final float life;
	private final float scatterLife = 0.32f + (float)Math.random() * 0.15f;
	private final float fadeLife = 0.28f;
	private float ang;
	private float age = 0f;

	// 散开阶段（漂浮结束 / 转场结束）
	private boolean scattering = false;
	private float scatterAge = 0f;
	private float scatterVx;
	private float scatterVy;

	// 自然寿命结束的渐变淡出
	private boolean fading = false;
	private float fadeAge = 0f;

	private boolean dead = false;

	/**
	 * @param cx 环绕中心 X（英雄身体中心）
	 * @param cy 环绕中心 Y（英雄身体中心）
	 * @param angle 起始角度
	 * @param rad 环绕半径（椭圆，纵向压扁）
	 * @param life 环绕阶段存活时间
	 * @param size 雪花显示尺寸
	 */
	public SnowCrystal( float cx, float cy, float angle, float rad, float life, float size ) {
		super( Assets.Interfaces.WHITE_RECT );
		// 保持整图 UV（shader 按 uv 0..1 绘制），只改顶点尺寸
		width = size;
		height = size;
		updateVertices();
		originToCenter();

		this.cx = cx;
		this.cy = cy;
		this.ang = angle;
		this.radX = rad;
		this.radY = rad * 0.42f;
		// 环绕速度放慢
		this.speed = 1.0f + (float)Math.random() * 0.8f;
		this.life = life;
		alpha( 0f );
		x = cx + (float)Math.cos( ang ) * radX - size / 2f;
		y = cy + (float)Math.sin( ang ) * radY - size / 2f;
	}

	/** 更新环绕中心（跟随英雄移动）。 */
	public void setCenter( float cx, float cy ) {
		this.cx = cx;
		this.cy = cy;
	}

	/**
	 * 让雪花向四周散开后消失（漂浮效果结束 / 转场效果结束时调用）。
	 */
	public void scatter() {
		if (dead || scattering) return;
		// 从渐变淡出阶段切入散开（当前 alpha 保持不变）
		fading = false;
		scattering = true;
		scatterAge = 0f;
		scatterVx = (float)Math.cos( ang ) * (18f + (float)Math.random() * 12f);
		scatterVy = (float)Math.sin( ang ) * (14f + (float)Math.random() * 10f) - 6f;
	}

	@Override
	protected NoosaScript script() {
		SnowCrystalShader shader = SnowCrystalShader.get();
		shader.resetCamera();
		// 动态蓝白渐变的相位：用粒子自身年龄
		shader.setTime( age );
		return shader;
	}

	@Override
	public void update() {
		super.update();

		if (dead) return;

		float dt = Game.elapsed;

		if (scattering) {
			// 散开阶段：沿当前方向向外飞散并淡出
			scatterAge += dt;
			x += scatterVx * dt;
			y += scatterVy * dt;

			float remaining = scatterLife - scatterAge;
			if (remaining <= 0f) {
				killAndErase();
				return;
			}
			alpha( Math.min( 1f, remaining / scatterLife ) );
			return;
		}

		if (fading) {
			// 自然寿命结束：原地渐变消失
			fadeAge += dt;
			float remaining = fadeLife - fadeAge;
			if (remaining <= 0f) {
				killAndErase();
				return;
			}
			alpha( Math.max( 0f, remaining / fadeLife ) );
			return;
		}

		// 环绕阶段
		age += dt;
		ang += speed * dt;
		x = cx + (float)Math.cos( ang ) * radX - width / 2f;
		y = cy + (float)Math.sin( ang ) * radY - height / 2f;
		alpha( Math.min( 1f, age / 0.12f ) );

		if (age >= life) {
			fading = true;
			fadeAge = 0f;
		}
	}

	@Override
	public void kill() {
		dead = true;
		super.kill();
	}
}
