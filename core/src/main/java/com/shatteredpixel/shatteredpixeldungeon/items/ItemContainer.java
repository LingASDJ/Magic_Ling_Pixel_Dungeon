package com.shatteredpixel.shatteredpixeldungeon.items;

/**
 * 物品“外壳”：这类物品自身只是把真正的物品包在里面（例如破碎之环的衍生物）。
 * 对它使用卷轴、石头等需要指定目标物品的道具时，效果应当转接到内含物上。
 */
public interface ItemContainer {

	/** 内含的真正物品，可能为 null */
	Item containedItem();

	/** 递归解开外壳，返回真正要处理的物品。遇到 null、自引用或嵌套过深时停止。 */
	static Item resolve( Item item ) {
		int guard = 0;
		while (item instanceof ItemContainer && guard++ < 16) {
			Item inner = ((ItemContainer) item).containedItem();
			if (inner == null || inner == item) {
				break;
			}
			item = inner;
		}
		return item;
	}
}