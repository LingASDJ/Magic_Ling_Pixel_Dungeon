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

import static com.shatteredpixel.shatteredpixeldungeon.ui.Icons.RENAME_OFF;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.DailyTracker;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.legend.LegendWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.InventoryPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class WndUseItem extends WndInfoItem {

	private static final float BUTTON_HEIGHT	= 16;

	private static final float GAP	= 2;

	/**普通物品使用窗口的兼容构造器
	 * 原来的调用方式保持不变：
	 * - actions = null：稍后使用 item.actions(hero)，显示物品的全部动作；
	 * - afterUse = null：执行后继续使用原来的目标选择逻辑。
	 */
	public WndUseItem( final Window owner, final Item item ) {
		this(owner, item, null, null);
	}
	/**
	 * 通用物品使用窗口构造器。
	 * @param owner
	 *        打开这个窗口的父窗口。执行动作后如果父窗口仍然存在，会一并关闭。
	 * @param item
	 *        当前操作的物品。窗口中的动作都只会在这个物品上执行。
	 * @param actions
	 *        要显示的动作列表。
	 *        null 表示显示 item.actions(hero) 的完整动作；
	 *        快捷栏传入过滤后的 quickslotActions()，因此只显示主动技能。
	 * @param afterUse
	 *        动作执行后的额外回调。
	 *        快捷栏用它来指定目标选择应该回到对应的快捷栏槽位；
	 *        为 null 时继续采用原来的 InventoryPane.useTargeting() 逻辑。
	 */
		public WndUseItem(
		final Window owner,
		final Item item,
		ArrayList<String> actions,
		final Runnable afterUse) {

		super(item);
		float y = contentBottom() + 2f;

		if (Dungeon.hero.isAlive() && Dungeon.hero.belongings.contains(item)) {
			y += GAP;
			ArrayList<RedButton> buttons = new ArrayList<>();

			// 没有指定动作列表时，使用物品自身的完整 action 列表
			// 指定列表时，则只显示调用方允许的动作
			if (actions == null) {
				actions = item.actions(Dungeon.hero);
			}

			for (final String action : actions) {

				RedButton btn = new RedButton( item.actionName(action, Dungeon.hero), 8 ) {
					@Override
					protected void onClick() {
						hide();
						if (owner != null && owner.parent != null) owner.hide();
						if (Dungeon.hero.isAlive() && Dungeon.hero.belongings.contains(item)){
							DailyTracker.onItemUse(Dungeon.hero, item, action);
							item.execute( Dungeon.hero, action );
						}
						// 物品状态发生变化后，通知快捷栏和物品显示刷新
						Item.updateQuickslot();
						// 如果调用方提供了额外回调，优先执行回调
						// 快捷栏使用这个回调，让目标选择回到对应的快捷栏槽位
						if (afterUse != null) {
							afterUse.run();
						}
						else if (action.equals(item.defaultAction) && item.usesTargeting && owner == null){
							InventoryPane.useTargeting();
						}
					}
				};
				btn.setSize( btn.reqWidth(), BUTTON_HEIGHT );
				buttons.add(btn);
				add( btn );

				if (action.equals(item.defaultAction)) {
					btn.textColor( TITLE_COLOR );
				}

				Image Thanksbutton = Icons.get(Icons.SHPX);

				Image Lengdsbutton = Icons.get(Icons.BADGES);

				if(item instanceof Item.ThanksItem){
					IconButton Thanks = getThanks(Thanksbutton,item);
					this.add(Thanks);
				}

				if(item instanceof Item.LengedsItem){
					IconButton Lengds = getLengds(Lengdsbutton,item);
					this.add(Lengds);
				}

				if (Badges.isUnlocked(Badges.Badge.BOSS_SLAIN_1)) {
					ling: {
						boolean itemname = item instanceof EquipableItem;
						if (!itemname) {
							if (!(item instanceof Wand)) {
								break ling;
							}
						}
						Image renamebutton = Icons.get(Icons.RENAME_OFF);
						if (itemname) {
							if (!((EquipableItem)item).customName.equals("")) {
								renamebutton = Icons.get(Icons.RENAME_ON);
							}
						}

						if (item instanceof Wand) {
							if (!((Wand)item).customName.equals("")) {
								Icons.get(Icons.RENAME_ON);
							}
						}

						IconButton Rename = new IconButton(renamebutton) {
							public String hoverText() {
								return Messages.titleCase(Messages.get(WndGame.class, "rename"));
							}

							public void onClick() {
								GameScene.show(new WndTextInput(Messages.get(WndGame.class, "dialog"), Messages.get(WndGame.class, "dialog_title"), item.name(), 30, false, Messages.get(WndGame.class, "dialog_rename"), Messages.get(WndGame.class, "dialog_revert")) {
									public void onSelect(boolean name, String str) {
										if (name) {
											if (item instanceof EquipableItem) {
												((EquipableItem) item).customName = str;
											} else {
												((Wand) item).customName = str;
											}
										} else {
											if (item instanceof EquipableItem) {
												((EquipableItem) item).customName = "";
											} else  {
												((Wand) item).customName = "";
											}
										}

										WndUseItem.this.hide();
										GameScene.show(new WndUseItem(owner, item));
									}
								});
								icon(Icons.get(!item.name().equals("") ? RENAME_OFF : Icons.RENAME_ON));
							}
						};
						Rename.setRect((float)(super.width - 16), 0.0F, 16.0F, 16.0F);
						this.add(Rename);
					}
				}

			}
			y = layoutButtons(buttons, width, y);
		}

		resize( width, (int)(y) );
	}

	@Override
	protected float reservedBottom(float width) {
		if (infoItem == null || Dungeon.hero == null || !Dungeon.hero.isAlive()
				|| !Dungeon.hero.belongings.contains(infoItem)) {
			return 0f;
		}
		ArrayList<String> acts;
		try {
			acts = infoItem.actions(Dungeon.hero);
		} catch (Throwable t) {
			return 0f;
		}
		int rows = 0;
		float used = 0f;
		int inRow = 0;
		for (String action : acts) {
			RedButton probe = new RedButton(infoItem.actionName(action, Dungeon.hero), 8);
			float w = probe.reqWidth();
			if (inRow >= 3 || (inRow > 0 && used + 1f + w > width)) {
				rows++;
				used = w;
				inRow = 1;
			} else {
				if (inRow > 0) {
					used += 1f;
				}
				used += w;
				inRow++;
			}
		}
		if (inRow > 0) {
			rows++;
		}
		return rows * (BUTTON_HEIGHT + 1) + GAP;
	}

	private IconButton getThanks(Image Thanksbutton,Item item) {
		IconButton Thanks = new IconButton(Thanksbutton) {
			public String hoverText() {
				return Messages.titleCase(Messages.get(WndGame.class, "thanks"));
			}

			public void onClick() {
				ShatteredPixelDungeon.scene().addToFront(
						new WndTitledMessage(new ItemSprite(item.image()),
								Messages.titleCase(Messages.get(item,"name")),
								Messages.get(item,"thanks"))
				);
			}
		};
		Thanks.setRect((float)(super.width - 32), 0.0F, 16.0F, 16.0F);
		return Thanks;
	}

	private IconButton getLengds(Image Lengdsbutton,Item item) {
		IconButton Lengds = new IconButton(Lengdsbutton) {
			public String hoverText() {
				return Messages.titleCase(Messages.get(WndGame.class, "lengds"));
			}

			public void onClick() {
				ShatteredPixelDungeon.scene().addToFront(
						new WndTitledMessage(new ItemSprite(item.image()),
								Messages.titleCase(Messages.get(item,"name")),
								Messages.get(LegendWeapon.class, "kill_count",
										SPDSettings.legendaryWeaponKills(item.getClass())) + "\n\n" + ((Item.LengedsItem) item).lengedsDesc())
				);
			}
		};
		Lengds.setRect((float)(super.width - 32), 0.0F, 16.0F, 16.0F);
		return Lengds;
	}

	private static float layoutButtons(ArrayList<RedButton> buttons, float width, float y){
		ArrayList<RedButton> curRow = new ArrayList<>();
		float widthLeftThisRow = width;

		while( !buttons.isEmpty() ){
			RedButton btn = buttons.get(0);

			widthLeftThisRow -= btn.width();
			if (curRow.isEmpty()) {
				curRow.add(btn);
				buttons.remove(btn);
			} else {
				widthLeftThisRow -= 1;
				if (widthLeftThisRow >= 0) {
					curRow.add(btn);
					buttons.remove(btn);
				}
			}

			//layout current row. Currently forces a max of 3 buttons but can work with more
			if (buttons.isEmpty() || widthLeftThisRow <= 0 || curRow.size() >= 3){

				//re-use this variable for laying out the buttons
				widthLeftThisRow = width - (curRow.size()-1);
				for (RedButton b : curRow){
					widthLeftThisRow -= b.width();
				}

				//while we still have space in this row, find the shortest button(s) and extend them
				while (widthLeftThisRow > 0){

					ArrayList<RedButton> shortest = new ArrayList<>();
					RedButton secondShortest = null;

					for (RedButton b : curRow) {
						if (shortest.isEmpty()) {
							shortest.add(b);
						} else {
							if (b.width() < shortest.get(0).width()) {
								secondShortest = shortest.get(0);
								shortest.clear();
								shortest.add(b);
							} else if (b.width() == shortest.get(0).width()) {
								shortest.add(b);
							} else if (secondShortest == null || secondShortest.width() > b.width()){
								secondShortest = b;
							}
						}
					}

					float widthToGrow;

					if (secondShortest == null){
						widthToGrow = widthLeftThisRow / shortest.size();
						widthLeftThisRow = 0;
					} else {
						widthToGrow = secondShortest.width() - shortest.get(0).width();
						if ((widthToGrow * shortest.size()) >= widthLeftThisRow){
							widthToGrow = widthLeftThisRow / shortest.size();
							widthLeftThisRow = 0;
						} else {
							widthLeftThisRow -= widthToGrow * shortest.size();
						}
					}

					for (RedButton toGrow : shortest){
						toGrow.setRect(0, 0, toGrow.width()+widthToGrow, toGrow.height());
					}
				}

				//finally set positions
				float x = 0;
				for (RedButton b : curRow){
					b.setRect(x, y, b.width(), b.height());
					x += b.width() + 1;
				}

				//move to next line and reset variables
				y += BUTTON_HEIGHT+1;
				widthLeftThisRow = width;
				curRow.clear();

			}

		}

		return y - 1;
	}

}
