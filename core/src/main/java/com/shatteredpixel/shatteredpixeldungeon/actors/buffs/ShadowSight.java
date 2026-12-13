package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

/**
 * 暗影灵视：暗影生成后的 5 回合内，每个玩家都能“看到”死亡玩家的暗影，
 * 但只针对暗影本身，不是原版 MindVision（不会透视其他怪物）。
 *
 * <p>显形由 {@code PlayerShadow.updateRevealVisibility()} 直接控制精灵可见性，
 * 不写入 {@code heroFOV} / {@code visited}，因此不会影响自然视野与共享回合判定。</p>
 */
public class ShadowSight extends FlavourBuff {

	public static final float DURATION = 5f;

	{
		type = buffType.POSITIVE;
	}

	@Override
	public int icon() {
		return BuffIndicator.MIND_VISION;
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, (DURATION - visualcooldown()) / DURATION);
	}

	@Override
	public void detach() {
		super.detach();
		Dungeon.observe();
		GameScene.updateFog();
	}
}
