package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

/**
 * 魂火灵视：魂火生成后给予所有玩家 5 回合的灵视效果。
 *
 * <p>只显示魂火本身（不显示其他怪物/物品），不写 heroFOV，因此不影响
 * 自然视野与共享回合判定。显隐由 {@code Mp.isSoulEmberHeapRevealed} 与
 * {@code GameScene.afterObserve -> Mp.updateSoulEmberRevealVisibility} 控制。</p>
 */
public class SoulEmberSight extends FlavourBuff {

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
