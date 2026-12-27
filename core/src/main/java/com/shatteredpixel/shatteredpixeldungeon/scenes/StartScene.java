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

package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.scenes.demo.TitleDemoScene;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.journal.Journal;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp;
import com.shatteredpixel.shatteredpixeldungeon.multiplayer.MpRoomScene;
import com.shatteredpixel.shatteredpixeldungeon.multiplayer.MpRoomSetupScene;
import com.shatteredpixel.shatteredpixeldungeon.services.multiplayer.MultiplayerImpl;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSkins;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Archs;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndGameInProgress;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;

import java.util.ArrayList;

public class StartScene extends PixelScene {

	private static final int SLOT_WIDTH = 120;
	private static final int SLOT_HEIGHT = 30;

	/** 联机房间「选择存档」模式：点击存档只回房间，不启动游戏。 */
	public static boolean roomSelectMode = false;
	/** 开房前的「房间设置 → 选择存档」模式：选完返回房间设置界面。 */
	public static boolean setupSelectMode = false;

	/** 从联机房间进入存档选择。 */
	public static void openRoomSelect() {
		roomSelectMode = true;
		setupSelectMode = false;
		ShatteredPixelDungeon.switchNoFade(StartScene.class);
	}

	/** 从开房设置界面进入存档选择。 */
	public static void openSetupSelect() {
		setupSelectMode = true;
		roomSelectMode = false;
		ShatteredPixelDungeon.switchNoFade(StartScene.class);
	}

	/** 关闭房间选档模式并返回房间。 */
	private static void closeRoomSelect() {
		roomSelectMode = false;
		Mp.get().cancelRoomSaveSelect();
		ShatteredPixelDungeon.switchNoFade(MpRoomScene.class);
	}

	/** 关闭开房设置的选档，返回房间设置界面（保留模式/人数/密码设置）。 */
	private static void closeSetupSelect() {
		setupSelectMode = false;
		Mp.get().cancelSetupSaveSelect();
		ShatteredPixelDungeon.switchNoFade(MpRoomSetupScene.class);
	}

	@Override
	public void create() {
		super.create();

		// 联机房间已断开时，清掉可能残留的选档模式，避免影响单机开始游戏
		if (roomSelectMode && !Mp.get().isInRoom()) {
			roomSelectMode = false;
		}
		// 开房设置已被放弃时同样清掉，避免影响单机开始游戏
		if (setupSelectMode && !Mp.get().isRoomSetupActive()) {
			setupSelectMode = false;
		}

		Badges.loadGlobal();
		Journal.loadGlobal();
		
		PixelScene.uiCamera.visible = false;
		
		int w = Camera.main.width;
		int h = Camera.main.height;
		
		Archs archs = new Archs();
		archs.setSize( w, h );
		add( archs );
		
		ExitButton btnExit = new ExitButton() {
			@Override
			protected void onClick() {
				if (setupSelectMode) {
					closeSetupSelect();
				} else if (roomSelectMode) {
					closeRoomSelect();
				} else {
					super.onClick();
				}
			}
		};
		btnExit.setPos( w - btnExit.width(), 0 );
		add( btnExit );

		IconTitle title = new IconTitle( Icons.ENTER.get(), Messages.get(this,
				roomSelectMode || setupSelectMode ? "title_room" : "title"));
		title.setSize(200, 0);
		title.setPos(
				(w - title.reqWidth()) / 2f,
				(20 - title.height()) / 2f
		);
		align(title);
		add(title);
		
		ArrayList<GamesInProgress.Info> games = GamesInProgress.checkAll();
		
		int slotCount = Math.min(GamesInProgress.MAX_SLOTS, games.size()+1);
		int slotGap = 10 - slotCount;
		int slotsHeight = slotCount*SLOT_HEIGHT + (slotCount-1)* slotGap;

		while (slotsHeight > (h-title.bottom()-2)){
			slotGap--;
			slotsHeight -= slotCount-1;
		}
		
		float yPos = (h - slotsHeight + title.bottom() + 2)/2f;
		
		for (GamesInProgress.Info game : games) {
			SaveSlotButton existingGame = new SaveSlotButton();
			existingGame.set(game.slot);
			existingGame.setRect((w - SLOT_WIDTH) / 2f, yPos, SLOT_WIDTH, SLOT_HEIGHT);
			yPos += SLOT_HEIGHT + slotGap;
			align(existingGame);
			add(existingGame);
			
		}
		
		if (games.size() < GamesInProgress.MAX_SLOTS){
			SaveSlotButton newGame = new SaveSlotButton();
			newGame.set(GamesInProgress.firstEmpty());
			newGame.setRect((w - SLOT_WIDTH) / 2f, yPos, SLOT_WIDTH, SLOT_HEIGHT);
			yPos += SLOT_HEIGHT + slotGap;
			align(newGame);
			add(newGame);
		}
		
		if (!roomSelectMode && !setupSelectMode) {
			GamesInProgress.curSlot = 0;
		}

		fadeIn();

	}

	@Override
	protected void onBackPressed() {
		if (setupSelectMode) {
			closeSetupSelect();
		} else if (roomSelectMode) {
			closeRoomSelect();
		} else {
			ShatteredPixelDungeon.switchNoFade(TitleDemoScene.class );
		}
	}
	
	private static class SaveSlotButton extends Button {
		
		private NinePatch bg;
		
		private Image hero;
		private RenderedTextBlock name;
		
		private Image steps;
		private BitmapText depth;
		private Image classIcon;
		private BitmapText level;
		
		private int slot;
		private boolean newGame;

		@Override
		protected void createChildren() {
			super.createChildren();
			
			bg = Chrome.get(Chrome.Type.GEM);
			add( bg);
			
			name = PixelScene.renderTextBlock(9);
			add(name);
		}
		
		public void set( int slot ){
			this.slot = slot;

			GamesInProgress.Info info = GamesInProgress.check(slot);
			newGame = info == null;
			if (newGame){
				name.text( Messages.get(StartScene.class, "new"));
				
				if (hero != null){
					remove(hero);
					hero = null;
					remove(steps);
					steps = null;
					remove(depth);
					depth = null;
					remove(classIcon);
					classIcon = null;
					remove(level);
					level = null;
				}
			} else {
				HeroSubClass var4 = info.subClass;
				if (var4 != HeroSubClass.NONE) {
					this.name.text(Messages.titleCase(var4.title()));
				} else {
					this.name.text(Messages.titleCase(info.heroClass.title()));
				}

				if (info.subClass != HeroSubClass.NONE){
					name.text(Messages.titleCase(info.subClass.title()));
				} else {
					name.text(Messages.titleCase(info.heroClass.title()));
				}
				
				if (hero == null){
					Image custom = HeroSkins.avatarFor(info.heroClass, info.skin);
					if (custom != null) {
						// 自定义皮肤头像统一缩放到头像槽内，避免撑乱存档条排版
						HeroSkins.fitAvatar(custom, HeroSkins.AVATAR_SLOT_SIZE, HeroSkins.AVATAR_SLOT_SIZE);
					}
					hero = custom != null ? custom : new Image(info.heroClass.spritesheet(), 0, 15*info.armorTier, 12, 15);
					add(hero);
					
					steps = new Image(Icons.get(Icons.STAIRS));
					add(steps);

					depth = new BitmapText(PixelScene.pixelFont);
					add(depth);
					
					classIcon = new Image(Icons.get(info.heroClass));
					add(classIcon);
					level = new BitmapText(PixelScene.pixelFont);
					add(level);
				} else {
					Image custom = HeroSkins.avatarFor(info.heroClass, info.skin);
					if (custom != null) {
						HeroSkins.fitAvatar(custom, HeroSkins.AVATAR_SLOT_SIZE, HeroSkins.AVATAR_SLOT_SIZE);
					}
					hero.copy(custom != null ? custom : new Image(info.heroClass.spritesheet(), 0, 15*info.armorTier, 12, 15));
					
					classIcon.copy(Icons.get(info.heroClass));
				}


				depth.text(Integer.toString(info.depth));
				depth.measure();

				level.text(Integer.toString(info.level));
				level.measure();
				
				if (info.challenges > 0){
					name.hardlight(Window.TITLE_COLOR);
					depth.hardlight(Window.TITLE_COLOR);
					level.hardlight(Window.TITLE_COLOR);
				} else {
					name.resetColor();
					depth.resetColor();
					level.resetColor();
				}

				if (info.daily){
					if (info.dailyReplay){
						steps.hardlight(1f, 0.5f, 2f);
					} else {
						steps.hardlight(0.5f, 1f, 2f);
					}
				} else if (!info.customSeed.isEmpty()){
					steps.hardlight(1f, 1.5f, 0.67f);
				}
				
			}
			
			layout();
		}
		
		@Override
		protected void layout() {
			super.layout();
			
			bg.x = x;
			bg.y = y;
			bg.size( width, height );
			
			if (hero != null){
				// 固定头像槽中心，所有头像在槽内居中；名字位置不再随头像实际宽度变化
				float avatarCenterX = 8 + HeroSprite.FRAME_WIDTH / 2f;
				hero.x = x + avatarCenterX - hero.width() / 2f;
				hero.y = y + (height - hero.height())/2f;
				align(hero);
				
				name.setPos(
						x + avatarCenterX + HeroSkins.AVATAR_SLOT_SIZE / 2f + 4,
						y + (height - name.height())/2f
				);
				align(name);
				
				classIcon.x = x + width - 24 + (16 - classIcon.width())/2f;
				classIcon.y = y + (height - classIcon.height())/2f;
				align(classIcon);
				
				level.x = classIcon.x + (classIcon.width() - level.width()) / 2f;
				level.y = classIcon.y + (classIcon.height() - level.height()) / 2f + 1;
				align(level);
				
				steps.x = x + width - 40 + (16 - steps.width())/2f;
				steps.y = y + (height - steps.height())/2f;
				align(steps);
				
				depth.x = steps.x + (steps.width() - depth.width()) / 2f;
				depth.y = steps.y + (steps.height() - depth.height()) / 2f + 1;
				align(depth);
				
			} else {
				name.setPos(
						x + (width - name.width())/2f,
						y + (height - name.height())/2f
				);
				align(name);
			}
			
			
		}
		
		@Override
		//old select scene like good,I don't like new select scene.
//		protected void onClick() {
//			if (newGame) {
//				ShatteredPixelDungeon.scene().add( new WndStartGame(slot));
//			} else {
//				ShatteredPixelDungeon.scene().add( new WndGameInProgress(slot));
//			}
//		}
		protected void onClick() {
			// 联机补丁：访客连接中禁止单独进入游戏（新档/旧档都拦）
			if (MultiplayerImpl.getService().isClientConnected()) {
				ShatteredPixelDungeon.scene().add(
					new WndMessage(Messages.get(StartScene.class, "mp_blocked")));
				return;
			}
			// 开房设置选档：已有档记录到 RoomSetup；空档进原版新建界面。
			if (setupSelectMode) {
				if (!newGame && Mp.get().isRoomSetupCrossMode()) {
					ShatteredPixelDungeon.scene().add(new WndMessage(
							Messages.get(Mp.class, "cross_need_new_save")));
					return;
				}
				if (newGame) {
					Mp.get().beginSetupNewGameConfig(slot);
					GamesInProgress.curSlot = slot;
					ShatteredPixelDungeon.switchScene(HeroSelectScene.class);
					return;
				}
				Mp.get().selectSetupSave(slot);
				setupSelectMode = false;
				ShatteredPixelDungeon.switchNoFade(MpRoomSetupScene.class);
				return;
			}
			// 房间选档模式：已有档直接记录并回房间；空档先进入原版新建游戏
			// 界面（选职业/种子/挑战等），设置完成后由 HeroSelectScene 返回房间。
			if (roomSelectMode) {
				if (!newGame && Mp.get().isCrossMode()) {
					ShatteredPixelDungeon.scene().add(new WndMessage(
							Messages.get(Mp.class, "cross_need_new_save")));
					return;
				}
				if (newGame) {
					Mp.get().beginRoomNewGameConfig(slot);
					GamesInProgress.curSlot = slot;
					ShatteredPixelDungeon.switchScene(HeroSelectScene.class);
					return;
				}
				Mp.get().selectRoomSave(slot);
				roomSelectMode = false;
				ShatteredPixelDungeon.switchNoFade(MpRoomScene.class);
				return;
			}
			if (newGame) {
				GamesInProgress.selectedClass = null;
				GamesInProgress.curSlot = slot;
				ShatteredPixelDungeon.switchScene(HeroSelectScene.class);
			} else {
				ShatteredPixelDungeon.scene().add( new WndGameInProgress(slot));
			}
		}
	}
}
