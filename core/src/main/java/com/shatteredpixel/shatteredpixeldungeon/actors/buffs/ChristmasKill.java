package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

/**
 * 雪夜猎礼：被 SpiritBow 的这一箭击杀时留下的临时标记。
 *
 * <p>只在死亡结算的同一回合有效；{@code Char.die()} 检测到这个标记且英雄
 * 正在使用雪夜猎礼皮肤时，会播放圣诞节彩纸爆炸特效。</p>
 */
public class ChristmasKill extends Buff {

	{
		announced = false;
		type = buffType.POSITIVE;
	}

	@Override
	public boolean act() {
		// 没死成就自动消失，避免误标后续的其它死亡
		detach();
		return true;
	}
}
