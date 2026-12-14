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

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.PreviewMode;
import com.watabou.input.GameAction;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Visual;

public class ActionIndicator extends Tag {

	Visual primaryVis;
	Visual secondVis;
	/** 副视觉是否为文本、且要显示在图标正下方 */
	private boolean secondAtBottom = false;
	/** 上一次的副文本宽度，用于检测数值位数变化 */
	private float lastSecondWidth = -1f;

	public static Action action;
	public static ActionIndicator instance;

	public ActionIndicator() {
		super( 0 );

		instance = this;

		setSize( SIZE, SIZE );
		visible = false;
	}
	
	@Override
	public GameAction keyAction() {
		return SPDAction.TAG_ACTION;
	}
	
	@Override
	public void destroy() {
		super.destroy();
		instance = null;
	}
	
	@Override
	protected synchronized void layout() {
		super.layout();
		
		if (primaryVis != null){
			if (!flipped)   primaryVis.x = x + (SIZE - primaryVis.width()) / 2f + 1;
			else            primaryVis.x = x + width - (SIZE + primaryVis.width()) / 2f - 1;

			if (secondVis != null && secondAtBottom && secondVis instanceof BitmapText) {
				//图标上移、文本放到图标正下方的按钮底边
				primaryVis.y = y;
				PixelScene.align(primaryVis);

				BitmapText text = (BitmapText) secondVis;
				//先重新测量，避免文本还没刷新时 width/height 为 0 导致错位
				text.measure();
				secondVis.x = primaryVis.center().x - secondVis.width() / 2f;
				secondVis.y = y + height - text.baseLine() - 1;
				PixelScene.align(secondVis);
			} else {
				primaryVis.y = y + (height - primaryVis.height()) / 2f;
				PixelScene.align(primaryVis);
				if (secondVis != null){
					float secondaryOffset = action == null ? 0 : action.secondaryHorizontalOffset();
					if (secondVis.width() > 16) secondVis.x = primaryVis.center().x - secondVis.width()/2f + secondaryOffset;
					else                        secondVis.x = primaryVis.center().x + 8 - secondVis.width() + secondaryOffset;
					if (secondVis instanceof BitmapText){
						//need a special case here for text unfortunately
						secondVis.y = primaryVis.center().y + 8 - ((BitmapText) secondVis).baseLine();
					} else {
						secondVis.y = primaryVis.center().y + 8 - secondVis.height();
					}
					PixelScene.align(secondVis);
				}
			}
		}
	}
	
	private boolean needsRefresh = false;
	
	@Override
	public void update() {
		super.update();

		synchronized (ActionIndicator.class) {
			if (!visible && action != null) {
				visible = true;
				needsRefresh = true;
				flash();
			} else {
				visible = action != null;
			}

			if (needsRefresh) {
				if (primaryVis != null) {
					primaryVis.destroy();
					primaryVis.killAndErase();
					primaryVis = null;
				}
				if (secondVis != null) {
					secondVis.destroy();
					secondVis.killAndErase();
					secondVis = null;
				}
				if (action != null) {
					primaryVis = action.primaryVisual();
					add(primaryVis);

					secondVis = action.secondaryVisual();
					secondAtBottom = secondVis != null && action.secondaryAtBottom();
					if (secondVis != null) {
						add(secondVis);
					}

					setColor(action.indicatorColor());
				}

				layout();
				needsRefresh = false;
			}

			if (!Dungeon.hero.ready) {
				if (primaryVis != null) primaryVis.alpha(0.5f);
				if (secondVis != null) secondVis.alpha(0.5f);
			} else {
				if (primaryVis != null) primaryVis.alpha(1f);
				if (secondVis != null) secondVis.alpha(1f);
			}

			//底部文本的宽度会随数值变化（9/10 -> 10/10），变了就重新居中
			if (secondVis instanceof BitmapText && secondAtBottom) {
				((BitmapText) secondVis).measure();
				if (secondVis.width() != lastSecondWidth) {
					lastSecondWidth = secondVis.width();
					layout();
				}
			}
		}

	}

	@Override
	protected void onClick() {
		super.onClick();
		if (action != null && Dungeon.hero.ready) {
			action.doAction();
		}
	}

	@Override
	protected String hoverText() {
		String text = (action == null ? null : action.actionName());
		if (text != null){
			return Messages.titleCase(text);
		} else {
			return null;
		}
	}

	public static void setAction(Action action){
		synchronized (ActionIndicator.class) {
			// Restoring another player's hero re-runs buff restore code; its
			// action buttons belong to that copy, never to the local HUD.
			if (PreviewMode.active()) return;
			ActionIndicator.action = action;
			refresh();
		}
	}

	public static void clearAction(){
		clearAction(null);
	}

	public static void clearAction(Action action){
		synchronized (ActionIndicator.class) {
			if (PreviewMode.active()) return;
			if (action == null || ActionIndicator.action == action) {
				ActionIndicator.action = null;
			}
		}
	}

	public static void refresh(){
		synchronized (ActionIndicator.class) {
			if (PreviewMode.active()) return;
			if (instance != null) {
				instance.needsRefresh = true;
			}
		}
	}

	public interface Action {

		String actionName();

		default int actionIcon(){
			return HeroIcon.NONE;
		}

		//usually just a static icon, unless overridden
		default Visual primaryVisual(){
			return new HeroIcon(this);
		}

		//a smaller visual on the bottom-right, usually a tiny icon or bitmap text
		default Visual secondaryVisual(){
			return null; //no second visual by default
		}

		/** 副视觉是否显示在图标正下方（而不是默认的右下角） */
		default boolean secondaryAtBottom(){
			return false;
		}

		default float secondaryHorizontalOffset(){
			return 0f;
		}

		int indicatorColor();

		void doAction();

	}

}
