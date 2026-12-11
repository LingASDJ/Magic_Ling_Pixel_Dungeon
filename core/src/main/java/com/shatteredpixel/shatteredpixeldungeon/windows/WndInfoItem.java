/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2024 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ui.Component;

public class WndInfoItem extends Window {
	private static WndInfoItem INSTANCE;

	protected Item infoItem;
	protected RenderedTextBlock desc;
	protected ScrollPane descPane;
	protected float contentBottom;
	protected float descLeft, descTop, descWidth, descHeight;

	/** 滚动区域与标题之间的间距，调试时可直接改这个值 */
	public static float SCROLL_PADDING_TOP = 2f;
	/** 滚动区域与底部按钮之间的间距，调试时可直接改这个值 */
	public static float SCROLL_PADDING_BOTTOM = 2f;
	/** 滚动区域左右两侧的间距，调试时可直接改这个值（默认 0，避免裁到文字） */
	public static float SCROLL_PADDING_SIDE = 0f;

	/** 滚动视口高度覆盖：> 0 时强制使用该高度作为滚动区域高度（调试用），0/负数表示按屏幕自动计算 */
	public static float SCROLL_VIEW_HEIGHT = 150f;

	/** 滚动内容顶部内边距：保证第一行文字完整显示（调试用） */
	public static float SCROLL_CONTENT_PADDING_TOP = 2f;
	/** 滚动内容底部内边距：保证最后一行文字完整显示（调试用） */
	public static float SCROLL_CONTENT_PADDING_BOTTOM = 2f;

	public WndInfoItem(Heap heap) {
		WndInfoItem wndInfoItem = INSTANCE;
		if (wndInfoItem != null) {
			wndInfoItem.hide();
		}
		INSTANCE = this;
		if (heap.type == Heap.Type.HEAP) {
			fillFields(heap.peek());
		} else {
			fillFields(heap);
		}
	}

	public WndInfoItem(Item item) {
		WndInfoItem wndInfoItem = INSTANCE;
		if (wndInfoItem != null) {
			wndInfoItem.hide();
		}
		INSTANCE = this;
		fillFields(item);
	}

	private void fillFields(Heap heap) {
		IconTitle iconTitle = new IconTitle(heap);
		if (heap.type == Heap.Type.FOR_SALE && heap.stealFails > 0){
			//偷窃失败导致价格翻倍的物品标题显示红色；达到上限被商人禁锢的物品显示灰色
			iconTitle.color(heap.stealRefused() ? 0x999999 : Window.R_COLOR);
		} else {
			iconTitle.color(16777028);
		}
		layoutFields(null, iconTitle, PixelScene.renderTextBlock(heap.info(), 6));
	}

	private void fillFields(Item item) {
		int color;
		if ((!(item instanceof EquipableItem) || ((EquipableItem) item).customName.equals("")) && (!(item instanceof Wand) || ((Wand) item).customName.equals(""))) {
			color = Window.SKYBULE_COLOR;
		} else {
			color = Window.CYELLOW;
		}
		IconTitle iconTitle = new IconTitle(item);
		iconTitle.color(color);
		layoutFields(item, iconTitle, PixelScene.renderTextBlock(item.info(), 6));
	}

	/**
	 * 布局字段
	 * @param item 物品
	 * @param iconTitle 物品图标
	 * @param renderedTextBlock 物品信息
	 */
	private void layoutFields(Item item, IconTitle iconTitle, RenderedTextBlock renderedTextBlock) {
		int i = 120;
		renderedTextBlock.maxWidth(120);
		while (PixelScene.landscape() && renderedTextBlock.height() > 100.0f && i < 220) {
			i += 20;
			renderedTextBlock.maxWidth(i);
//			q:为什么这里要用while循环？
//			a：因为在横屏的时候，如果文字太多，会导致窗口的高度超过屏幕的高度，所以要不断的增加窗口的宽度，直到文字的高度小于窗口的高度
		}
		this.infoItem = item;
		this.desc = renderedTextBlock;
		if (!Badges.isUnlocked(Badges.Badge.BOSS_SLAIN_1) || !(this instanceof WndUseItem) || (!(item instanceof EquipableItem) && !(item instanceof Wand))) {
			iconTitle.setRect(0.0f, 0.0f, (float) i, 0.0f);
		} else {
			iconTitle.setRect(0.0f, 0.0f, (float) (i - 16), 0.0f);
		}
		add(iconTitle);

		float textTop = iconTitle.bottom() + 2.0f;
		float reserved = Math.max(0f, reservedBottom(i));
		float areaTop = textTop + SCROLL_PADDING_TOP;
		float autoH = Math.max(40f, PixelScene.uiCamera.height - 12f - reserved - SCROLL_PADDING_BOTTOM - areaTop);
		float areaH = SCROLL_VIEW_HEIGHT > 0f ? Math.min(autoH, SCROLL_VIEW_HEIGHT) : autoH;
		if (renderedTextBlock.height() > areaH) {
			// 文本过长：放进滚动区域，避免窗口高度超出屏幕、文字压住底部按钮
			renderedTextBlock.setSize(i, renderedTextBlock.height());
			descLeft = iconTitle.left() + SCROLL_PADDING_SIDE;
			descTop = areaTop;
			descWidth = i - SCROLL_PADDING_SIDE * 2f;
			descHeight = areaH;
			// 用带上下内边距的容器包裹文本：滚动到顶部/底部时首尾行不会被视口裁掉
			Component descContent = new Component();
			descContent.add(renderedTextBlock);
			renderedTextBlock.setPos(0, SCROLL_CONTENT_PADDING_TOP);
			descContent.setSize(descWidth,
					renderedTextBlock.height() + SCROLL_CONTENT_PADDING_TOP + SCROLL_CONTENT_PADDING_BOTTOM);
			descPane = new ScrollPane(descContent);
			add(descPane);
			descPane.setRect(descLeft, descTop, descWidth, descHeight);
			contentBottom = descTop + areaH;
			resize(i, (int) (contentBottom + reserved + 2.0f));
		} else {
			renderedTextBlock.setPos(iconTitle.left(), textTop);
			add(renderedTextBlock);
			contentBottom = renderedTextBlock.bottom();
			resize(i, (int) (renderedTextBlock.bottom() + 2.0f));
		}
	}

	/** 子类可覆盖：窗口底部还需要为按钮等预留多少高度。 */
	protected float reservedBottom(float width) {
		return 0f;
	}

	/** 文本（或滚动区域）底部在窗口内的位置，供子类继续排布按钮。 */
	protected float contentBottom() {
		return contentBottom;
	}

	@Override
	public void resize(int w, int h) {
		super.resize(w, h);
		// 窗口尺寸/位置变化后，滚动区域的独立相机需要重新对齐到新位置
		if (descPane != null) {
			descPane.setRect(descLeft, descTop, descWidth, descHeight);
		}
	}

	@Override
	public void hide() {
		super.hide();
		if (INSTANCE == this) {
			INSTANCE = null;
		}
	}
}