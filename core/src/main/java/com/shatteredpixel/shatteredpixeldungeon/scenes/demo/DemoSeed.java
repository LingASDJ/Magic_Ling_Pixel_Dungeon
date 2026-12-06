package com.shatteredpixel.shatteredpixeldungeon.scenes.demo;

import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;

/**
 * 标题背景演示使用的“彩蛋种子”。
 *
 * <p>演示里的地牢不是手绘的假地图，而是用这个种子走真实关卡生成器生成的。
 * 玩家在「查种 / 自定义种子」里输入同样的文本码并新开一局，就能在游戏里
 * 看到与背景演示完全一致的地形、怪物分布和地面物品。</p>
 */
public final class DemoSeed {

	/** 玩家可输入的文本种子码。 */
	public static final String CODE = "MLPDLETGO";

	/** 彩蛋种子的原始 long 值。 */
	public static final long SEED = DungeonSeed.convertFromCode(CODE);

	private DemoSeed() {
	}

	/** 判断玩家输入的种子文本是否指向彩蛋种子。 */
	public static boolean matches(String text) {
		if (text == null || text.trim().isEmpty()) return false;
		try {
			return DungeonSeed.convertFromText(text.trim()) == SEED;
		} catch (Exception e) {
			return false;
		}
	}
}
