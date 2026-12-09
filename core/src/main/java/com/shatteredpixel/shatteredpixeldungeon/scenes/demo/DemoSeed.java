package com.shatteredpixel.shatteredpixeldungeon.scenes.demo;

import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.watabou.utils.Random;

/**
 * 标题背景演示使用的“彩蛋种子”。
 *
 * <p>演示里的地牢不是手绘的假地图，而是用这些种子走真实关卡生成器生成的。
 * 玩家在「查种 / 自定义种子」里输入同样的文本码并新开一局，就能在游戏里
 * 看到与背景演示完全一致的地形、怪物分布和地面物品。</p>
 *
 * <p>彩蛋种子有多个；每次启动游戏（首次进入标题界面）随机抽一个，
 * 本次游戏内保持不变，直到下次启动游戏再重新抽取。</p>
 */
public final class DemoSeed {

	/** 所有彩蛋种子的文本码。 */
	private static final String[] CODES = {
			"MLPDLETGO",
			"BZMDRBALE",
			"SPILDREAM",
			"KUZUMIDOT",
			"ARCHETTOC"
	};

	/** 本次启动游戏随机抽中的彩蛋种子文本码。 */
	public static final String CODE = CODES[Random.Int(CODES.length)];

	/** 本次彩蛋种子的原始 long 值。 */
	public static final long SEED = DungeonSeed.convertFromCode(CODE);

	private DemoSeed() {
	}

	/** 判断玩家输入的种子文本是否指向任意一个彩蛋种子。 */
	public static boolean matches(String text) {
		if (text == null || text.trim().isEmpty()) return false;
		try {
			long seed = DungeonSeed.convertFromText(text.trim());
			for (String code : CODES) {
				if (DungeonSeed.convertFromCode(code) == seed) {
					return true;
				}
			}
		} catch (Exception ignored) {
		}
		return false;
	}
}
