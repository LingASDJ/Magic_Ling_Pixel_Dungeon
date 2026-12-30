/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2022 Evan Debenham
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

import static com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene.landscape;
import static com.watabou.utils.DeviceCompat.isDesktop;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder.SeedFinder;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.Constants;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.NetIcons;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HeroSelectScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.SeedFinderScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.demo.TitleDemoScene;
import com.shatteredpixel.shatteredpixeldungeon.services.news.News;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CrossDiedSprites;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.GameLog;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.OptionSlider;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ToobarV;
import com.shatteredpixel.shatteredpixeldungeon.ui.Toolbar;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;

public class WndSettings extends WndTabbed {

	private static final int WIDTH_P	    = 122;
	private static final int WIDTH_L	    = 240;

	private static final int SLIDER_HEIGHT	= 24;
	private static final int BTN_HEIGHT	    = 18;
	private static final float GAP          = 2;

	private DisplayTab  display;
	private UITab       ui;
	private DataTab     data;
	private AudioTab    audio;
	private LangsTab    langs;
	private ExtendTab    extabs;
	private HelpTab    helps;
	private SeedfinderTab    seeds;

	public static int last_index = 0;

	public WndSettings() {
		super();

		float height;

		int width = landscape() ? WIDTH_L : WIDTH_P;

		display = new DisplayTab();
		display.setSize(width, 0);
		height = display.height();
		add( display );

		add( new IconTab(Icons.get(Icons.DISPLAY)){
			@Override
			protected void select(boolean value) {
				super.select(value);
				display.visible = display.active = value;
				if (value) last_index = 0;
			}
		});

		ui = new UITab();
		ui.setSize(width, 0);
		height = Math.max(height, ui.height());
		add( ui );

		add( new IconTab(Icons.get(Icons.PREFS)){
			@Override
			protected void select(boolean value) {
				super.select(value);
				ui.visible = ui.active = value;
				if (value) last_index = 1;
			}
		});

		data = new DataTab();
		data.setSize(width, 0);
		height = Math.max(height, data.height());
		add( data );

		add( new IconTab(Icons.get(Icons.DATA)){
			@Override
			protected void select(boolean value) {
				super.select(value);
				data.visible = data.active = value;
				if (value) last_index = 2;
			}
		});

		audio = new AudioTab();
		audio.setSize(width, 0);
		height = Math.max(height, audio.height());
		add( audio );

		add( new IconTab(Icons.get(Icons.AUDIO)){
			@Override
			protected void select(boolean value) {
				super.select(value);
				audio.visible = audio.active = value;
				if (value) last_index = 3;
			}
		});

		langs = new LangsTab();
		langs.setSize(width, 0);
		height = Math.max(height, langs.height());
		add( langs );


		IconTab langsTab = new IconTab(Icons.get(Icons.LANGS)){
			@Override
			protected void select(boolean value) {
				super.select(value);
				langs.visible = langs.active = value;
				if (value) last_index = 4;
			}

			@Override
			protected void createChildren() {
				super.createChildren();
				switch(Messages.lang().status()){
					case INCOMPLETE:
						icon.hardlight(1.5f, 0, 0);
						break;
					case UNREVIEWED:
						icon.hardlight(1.5f, 0.75f, 0f);
						break;
				}
			}

		};
		add( langsTab );

		extabs = new ExtendTab();
		extabs.setSize(width, 0);
		height = Math.max(height, extabs.height());
		add( extabs );

		add( new IconTab(Icons.get(Icons.CHANGES)){
			@Override
			protected void select(boolean value) {
				super.select(value);
				extabs.visible = extabs.active = value;
				if (value) last_index = 5;
			}
		});

		helps = new HelpTab();
		helps.setSize(width, 0);
		height = Math.max(height, helps.height());
		add( helps );

		add( new IconTab(new CrossDiedSprites()){
			@Override
			protected void select(boolean value) {
				super.select(value);
				helps.visible = helps.active = value;
				if (value) last_index = 6;
			}
		});

		seeds = new SeedfinderTab();
		seeds.setSize(width, 0);
		height = Math.max(height, seeds.height());
		add( seeds );

		add( new IconTab(NetIcons.get(NetIcons.GLOBE)){
			@Override
			protected void select(boolean value) {
				super.select(value);
				seeds.visible = seeds.active = value;
				if (value) last_index = 7;
			}
		});

		resize(width, (int)Math.ceil(height));

		layoutTabs();

		select(last_index);

	}

	@Override
	public void hide() {
		super.hide();
		// 演示世界 / 查种界面不属于真实游戏场景：关闭设置时不要重置当前场景，
		// 否则会重建界面、丢失演示进度或查种结果。
		if (GameScene.demoMode
				|| Game.scene() instanceof TitleDemoScene
				|| Game.scene() instanceof SeedFinderScene) {
			return;
		}
		//resets generators because there's no need to retain chars for languages not selected
		ShatteredPixelDungeon.seamlessResetScene(new Game.SceneChangeCallback() {
			@Override
			public void beforeCreate() {
				Game.platform.resetGenerators();
			}
			@Override
			public void afterCreate() {
				//do nothing
			}
		});
	}

	private static class DisplayTab extends Component {

		RenderedTextBlock title;
		ColorBlock sep1;
		CheckBox chkFullscreen;
		OptionSlider optScale;
		CheckBox chkSaver;
		CheckBox chkVsync;
		RedButton btnOrientation;
		ColorBlock sep2;
		OptionSlider optBrightness;
		OptionSlider optVisGrid;
		OptionSlider optFollowIntensity;
		OptionSlider optScreenShake;

		@Override
		protected void createChildren() {
			title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
			title.hardlight(TITLE_COLOR);
			add(title);

			sep1 = new ColorBlock(1, 1, 0xFF000000);
			add(sep1);

			chkFullscreen = new CheckBox( Messages.get(this, "fullscreen") ) {
				@Override
				protected void onClick() {
					super.onClick();
					SPDSettings.fullscreen(checked());
				}
			};
			if (DeviceCompat.supportsFullScreen()){
				chkFullscreen.checked(SPDSettings.fullscreen());
			} else {
				chkFullscreen.checked(true);
				chkFullscreen.enable(false);
			}
			add(chkFullscreen);

			if (DeviceCompat.isAndroid() && PixelScene.maxScreenZoom >= 2) {
				chkSaver = new CheckBox(Messages.get(this, "saver")) {
					@Override
					protected void onClick() {
						super.onClick();
						if (checked()) {
							checked(!checked());
							ShatteredPixelDungeon.scene().add(new WndOptions(Icons.get(Icons.DISPLAY),
									Messages.get(DisplayTab.class, "saver"),
									Messages.get(DisplayTab.class, "saver_desc"),
									Messages.get(DisplayTab.class, "okay"),
									Messages.get(DisplayTab.class, "cancel")) {
								@Override
								protected void onSelect(int index) {
									if (index == 0) {
										checked(!checked());
										SPDSettings.powerSaver(checked());
									}
								}
							});
						} else {
							SPDSettings.powerSaver(checked());
						}
					}
				};
				chkSaver.checked( SPDSettings.powerSaver() );
				add( chkSaver );
			}

			if (DeviceCompat.isDesktop() || DeviceCompat.isAndroid()) {
				chkVsync = new CheckBox( Messages.get(this, "vsync") ) {
					@Override
					protected void onClick() {
						super.onClick();
						SPDSettings.vsync(checked());
					}
				};
				chkVsync.checked( SPDSettings.vsync() );
				add( chkVsync );
			}

			if (DeviceCompat.isAndroid()) {
				Boolean landscape = SPDSettings.landscape();
				if (landscape == null){
					landscape = Game.width > Game.height;
				}
				Boolean finalLandscape = landscape;
				btnOrientation = new RedButton(finalLandscape ?
						Messages.get(this, "portrait")
						: Messages.get(this, "landscape")) {
					@Override
					protected void onClick() {
						SPDSettings.landscape(!finalLandscape);
					}
				};
				add(btnOrientation);
			}

			sep2 = new ColorBlock(1, 1, 0xFF000000);
			add(sep2);

			optBrightness = new OptionSlider(Messages.get(this, "brightness"),
					Messages.get(this, "dark"), Messages.get(this, "bright"), -1, 1) {
				@Override
				protected void onChange() {
					SPDSettings.brightness(getSelectedValue());
				}
			};
			optBrightness.setSelectedValue(SPDSettings.brightness());
			add(optBrightness);

			optVisGrid = new OptionSlider(Messages.get(this, "visual_grid"),
					Messages.get(this, "off"), Messages.get(this, "high"), -1, 2) {
				@Override
				protected void onChange() {
					SPDSettings.visualGrid(getSelectedValue());
				}
			};
			optVisGrid.setSelectedValue(SPDSettings.visualGrid());
			add(optVisGrid);

			optFollowIntensity = new OptionSlider(Messages.get(this, "camera_follow"),
					Messages.get(this, "low"), Messages.get(this, "high"), 1, 4) {
				@Override
				protected void onChange() {
					SPDSettings.cameraFollow(getSelectedValue());
				}
			};
			optFollowIntensity.setSelectedValue(SPDSettings.cameraFollow());
			add(optFollowIntensity);

			optScreenShake = new OptionSlider(Messages.get(this, "screenshake"),
					Messages.get(this, "off"), Messages.get(this, "high"), 0, 4) {
				@Override
				protected void onChange() {
					SPDSettings.screenShake(getSelectedValue());
				}
			};
			optScreenShake.setSelectedValue(SPDSettings.screenShake());
			add(optScreenShake);

		}

		@Override
		protected void layout() {

			float bottom = y;

			title.setPos((width - title.width())/2, bottom + GAP);
			sep1.size(width, 1);
			sep1.y = title.bottom() + 3*GAP;

			bottom = sep1.y + 1;

			if (width > 200 && chkSaver != null) {
				chkFullscreen.setRect(0, bottom + GAP, width/2-1, BTN_HEIGHT);
				chkSaver.setRect(chkFullscreen.right()+ GAP, bottom + GAP, width/2-1, BTN_HEIGHT);
				bottom = chkFullscreen.bottom();
				if (chkVsync != null) {
					chkVsync.setRect(0, bottom + GAP, width, BTN_HEIGHT);
					bottom = chkVsync.bottom();
				}
			} else if (width > 200 && chkVsync != null) {
				chkFullscreen.setRect(0, bottom + GAP, width/2-1, BTN_HEIGHT);
				chkVsync.setRect(chkFullscreen.right()+ GAP, bottom + GAP, width/2-1, BTN_HEIGHT);
				bottom = chkFullscreen.bottom();
			} else {
				chkFullscreen.setRect(0, bottom + GAP, width, BTN_HEIGHT);
				bottom = chkFullscreen.bottom();

				if (chkSaver != null) {
					chkSaver.setRect(0, bottom + GAP, width, BTN_HEIGHT);
					bottom = chkSaver.bottom();
				}

				if (chkVsync != null) {
					chkVsync.setRect(0, bottom + GAP, width, BTN_HEIGHT);
					bottom = chkVsync.bottom();
				}
			}

			if (btnOrientation != null) {
				btnOrientation.setRect(0, bottom + GAP, width, BTN_HEIGHT);
				bottom = btnOrientation.bottom();
			}

			if (optScale != null){
				optScale.setRect(0, bottom + GAP, width, SLIDER_HEIGHT);
				bottom = optScale.bottom();
			}

			sep2.size(width, 1);
			sep2.y = bottom + GAP;
			bottom = sep2.y + 1;

			if (width > 200){
				optBrightness.setRect(0, bottom + GAP, width/2-GAP/2, SLIDER_HEIGHT);
				optVisGrid.setRect(optBrightness.right() + GAP, optBrightness.top(), width/2-GAP/2, SLIDER_HEIGHT);

				optFollowIntensity.setRect(0, optVisGrid.bottom() + GAP, width/2-GAP/2, SLIDER_HEIGHT);
				optScreenShake.setRect(optFollowIntensity.right() + GAP, optFollowIntensity.top(), width/2-GAP/2, SLIDER_HEIGHT);
			} else {
				optBrightness.setRect(0, bottom + GAP, width, SLIDER_HEIGHT);
				optVisGrid.setRect(0, optBrightness.bottom() + GAP, width, SLIDER_HEIGHT);

				optFollowIntensity.setRect(0, optVisGrid.bottom() + GAP, width, SLIDER_HEIGHT);
				optScreenShake.setRect(0, optFollowIntensity.bottom() + GAP, width, SLIDER_HEIGHT);
			}

			height = optScreenShake.bottom();
		}

	}

	private static class UITab extends Component {

		RenderedTextBlock title;

		ColorBlock sep1;
		OptionSlider optUIMode;
		RedButton btnKeyBindings;
		OptionSlider optUIScale;
		RedButton btnToolbarSettings;
		CheckBox chkFlipTags;
		ColorBlock sep2;
		CheckBox chkFont;

		OptionSlider quickslots;
		OptionSlider quickSlotSkillMode;

		@Override
		protected void createChildren() {
			title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
			title.hardlight(TITLE_COLOR);
			add(title);

			sep1 = new ColorBlock(1, 1, 0xFF000000);
			add(sep1);

			//add slider for UI size only if device has enough space to support it
			float wMin = Game.width / PixelScene.MIN_WIDTH_FULL;
			float hMin = Game.height / PixelScene.MIN_HEIGHT_FULL;
			if (Math.min(wMin, hMin) >= 2*Game.density && !SPDSettings.quickSwapper()){
				optUIMode = new OptionSlider(
						Messages.get(this, "ui_mode"),
						Messages.get(this, "mobile"),
						Messages.get(this, "full"),
						0,
						2
				) {
					@Override
					protected void onChange() {
						SPDSettings.interfaceSize(getSelectedValue());
						ShatteredPixelDungeon.seamlessResetScene();
					}
				};
				optUIMode.setSelectedValue(SPDSettings.interfaceSize());
				add(optUIMode);
			}

			if (PixelScene.minUserZoom < PixelScene.maxDefaultZoom) {
				optUIScale = new OptionSlider(Messages.get(this, "scale"),
						PixelScene.minUserZoom + "X",
						PixelScene.maxDefaultZoom + "X",
						PixelScene.minUserZoom,
						PixelScene.maxDefaultZoom ) {
					@Override
					protected void onChange() {
						if (getSelectedValue() != SPDSettings.scale()) {
							SPDSettings.scale(getSelectedValue());
							ShatteredPixelDungeon.seamlessResetScene();
						}
					}
				};
				optUIScale.setSelectedValue(PixelScene.defaultZoom);
				add(optUIScale);
			}

			if (SPDSettings.interfaceSize() == 0) {
				btnToolbarSettings = new RedButton(Messages.get(this, "toolbar_settings"), 9){
					@Override
					protected void onClick() {
						ShatteredPixelDungeon.scene().addToFront(new Window(){

							RenderedTextBlock barDesc;
							RedButton btnSplit; RedButton btnGrouped; RedButton btnCentered;
							CheckBox chkQuickSwapper;
							RenderedTextBlock swapperDesc;
							CheckBox chkFlipToolbar;
							CheckBox chkFlipTags;

							{
								barDesc = PixelScene.renderTextBlock(Messages.get(WndSettings.UITab.this, "mode"), 9);
								add(barDesc);

								btnSplit = new RedButton(Messages.get(WndSettings.UITab.this, "split")) {
									@Override
									protected void onClick() {
										textColor(TITLE_COLOR);
										btnGrouped.textColor(WHITE);
										btnCentered.textColor(WHITE);
										SPDSettings.toolbarMode(ToobarV.Mode.SPLIT.name());
										ToobarV.updateLayout();
									}
								};
								if (SPDSettings.toolbarMode().equals(ToobarV.Mode.SPLIT.name())) {
									btnSplit.textColor(TITLE_COLOR);
								}
								add(btnSplit);

								btnGrouped = new RedButton(Messages.get(WndSettings.UITab.this, "group")) {
									@Override
									protected void onClick() {
										btnSplit.textColor(WHITE);
										textColor(TITLE_COLOR);
										btnCentered.textColor(WHITE);
										SPDSettings.toolbarMode(ToobarV.Mode.GROUP.name());
										ToobarV.updateLayout();
									}
								};
								if (SPDSettings.toolbarMode().equals(ToobarV.Mode.GROUP.name())) {
									btnGrouped.textColor(TITLE_COLOR);
								}
								add(btnGrouped);

								btnCentered = new RedButton(Messages.get(WndSettings.UITab.this, "center")) {
									@Override
									protected void onClick() {
										btnSplit.textColor(WHITE);
										btnGrouped.textColor(WHITE);
										textColor(TITLE_COLOR);
										SPDSettings.toolbarMode(ToobarV.Mode.CENTER.name());
										ToobarV.updateLayout();
									}
								};
								if (SPDSettings.toolbarMode().equals(ToobarV.Mode.CENTER.name())) {
									btnCentered.textColor(TITLE_COLOR);
								}
								add(btnCentered);

								if(SPDSettings.quickSwapper()){
									btnSplit.alpha(0.5f);
									btnGrouped.alpha(0.5f);
									btnCentered.alpha(0.5f);
									btnCentered.active = false;
									btnGrouped.active = false;
									btnSplit.active = false;
								}

								chkQuickSwapper = new CheckBox(Messages.get(WndSettings.UITab.this, "quickslot_swapper")) {
									@Override
									protected void onClick() {
										super.onClick();
										SPDSettings.quickSwapper(checked());
										ShatteredPixelDungeon.resetScene();
									}
								};
								chkQuickSwapper.checked(SPDSettings.quickSwapper());
								chkQuickSwapper.enable(!SPDSettings.intro());
								add(chkQuickSwapper);

								swapperDesc = PixelScene.renderTextBlock(Messages.get(WndSettings.UITab.this, "swapper_desc"), 5);
								swapperDesc.hardlight(0x888888);
								add(swapperDesc);

								chkFlipToolbar = new CheckBox(Messages.get(WndSettings.UITab.this, "flip_toolbar")) {
									@Override
									protected void onClick() {
										super.onClick();
										SPDSettings.flipToolbar(checked());
										//ToobarV.updateLayout();
									}
								};
								chkFlipToolbar.checked(SPDSettings.flipToolbar());
								add(chkFlipToolbar);

								chkFlipTags = new CheckBox(Messages.get(WndSettings.UITab.this, "flip_indicators")){
									@Override
									protected void onClick() {
										super.onClick();
										SPDSettings.flipTags(checked());
										GameScene.layoutTags();
									}
								};
								chkFlipTags.checked(SPDSettings.flipTags());
								add(chkFlipTags);

								//layout
								resize(WIDTH_P, 0);

								barDesc.setPos((width - barDesc.width()) / 2f, GAP);
								PixelScene.align(barDesc);

								int btnWidth = (int) (width - 2 * GAP) / 3;

								btnSplit.setRect(0, barDesc.bottom() + GAP, btnWidth, BTN_HEIGHT-2);
								btnGrouped.setRect(btnSplit.right() + GAP, btnSplit.top(), btnWidth, BTN_HEIGHT-2);
								btnCentered.setRect(btnGrouped.right() + GAP, btnSplit.top(), btnWidth, BTN_HEIGHT-2);
								chkQuickSwapper.setRect(0, btnGrouped.bottom() + GAP, width, BTN_HEIGHT);


								swapperDesc.maxWidth(width);
								swapperDesc.setPos(0, chkQuickSwapper.bottom()+1);

								if (width > 200) {
									chkFlipToolbar.setRect(0, swapperDesc.bottom() + GAP, width / 2 - 1, BTN_HEIGHT);
									chkFlipTags.setRect(chkFlipToolbar.right() + GAP, chkFlipToolbar.top(), width / 2 - 1, BTN_HEIGHT);
								} else {
									chkFlipToolbar.setRect(0, swapperDesc.bottom() + GAP, width, BTN_HEIGHT);
									chkFlipTags.setRect(0, chkFlipToolbar.bottom() + GAP, width, BTN_HEIGHT);
								}

								resize(WIDTH_P, (int)chkFlipTags.bottom());

							}
						});
					}
				};
				add(btnToolbarSettings);

			} else {

				chkFlipTags = new CheckBox(Messages.get(this, "flip_indicators")) {
					@Override
					protected void onClick() {
						super.onClick();
						SPDSettings.flipTags(checked());
						GameScene.layoutTags();
					}
				};
				chkFlipTags.checked(SPDSettings.flipTags());
				add(chkFlipTags);

			}

			sep2 = new ColorBlock(1, 1, 0xFF000000);
			add(sep2);

			chkFont = new CheckBox(Messages.get(this, "system_font")){
				@Override
				protected void onClick() {
					super.onClick();
					ShatteredPixelDungeon.seamlessResetScene(new Game.SceneChangeCallback() {
						@Override
						public void beforeCreate() {
							SPDSettings.systemFont(checked());
						}

						@Override
						public void afterCreate() {
							//do nothing
						}
					});
				}
			};
			chkFont.checked(SPDSettings.systemFont());
			add(chkFont);

			quickslots = new OptionSlider(Messages.get(this, "quickslots"), "" + Constants.MIN_QUICKSLOTS,
					"" + Constants.MAX_QUICKSLOTS, Constants.MIN_QUICKSLOTS, Constants.MAX_QUICKSLOTS) {
				@Override
				protected void onChange() {
					SPDSettings.quickslots(getSelectedValue());
					if(SPDSettings.quickSwapper()){
						Toolbar.updateLayout();
					} else {
						ToobarV.updateLayout();
					}

				}
			};
			quickslots.setSelectedValue(SPDSettings.quickslots());
			add(quickslots);
			// 创建“多技能快捷栏”模式滑块
			quickSlotSkillMode = new OptionSlider(
					Messages.get(this, "quickslot_skill_mode"),
					Messages.get(this, "quickslot_skill_assign"),
					Messages.get(this, "quickslot_skill_use"),
					0,
					1
			) {
				@Override
				protected void onChange() {
					SPDSettings.quickslotSkillMode(getSelectedValue());
				}
			};

			quickSlotSkillMode.setSelectedValue(SPDSettings.quickslotSkillMode());
			add(quickSlotSkillMode);

			btnKeyBindings = new RedButton(Messages.get(this, "key_bindings")){
				@Override
				protected void onClick() {
					super.onClick();
					ShatteredPixelDungeon.scene().addToFront(new WndKeyBindings(false));
				}
			};

			add(btnKeyBindings);

		}

		@Override
		protected void layout() {
			title.setPos((width - title.width())/2, y + GAP);
			sep1.size(width, 1);
			sep1.y = title.bottom() + 3*GAP;



			height = sep1.y + 1;

			if (optUIMode != null && optUIScale != null && width > 200){
				optUIMode.setRect(0, height + GAP, width/2-1, SLIDER_HEIGHT);
				optUIScale.setRect(width/2+1, height + GAP, width/2-1, SLIDER_HEIGHT);
				height = optUIScale.bottom();
			} else {
				if (optUIMode != null) {
					optUIMode.setRect(0, height + GAP, width, SLIDER_HEIGHT);
					height = optUIMode.bottom();
				}

				if (optUIScale != null) {
					optUIScale.setRect(0, height + GAP, width, SLIDER_HEIGHT);
					height = optUIScale.bottom();
				}
			}



			if (btnToolbarSettings != null) {
				btnToolbarSettings.setRect(0, height + GAP, width, BTN_HEIGHT);
				height = btnToolbarSettings.bottom();
			} else {
				chkFlipTags.setRect(0, height + GAP, width, BTN_HEIGHT);
				height = chkFlipTags.bottom();
			}

			sep2.size(width, 1);
			sep2.y = height + GAP;


			if(!SPDSettings.quickSwapper()){
				quickslots.active = false;
				quickslots.visible = false;
			}

			if ((Game.scene() == null || Game.scene().getClass() != GameScene.class) && SPDSettings.quickSwapper()) {
				chkFont.setRect(0, sep2.y + 1 + GAP, width, BTN_HEIGHT);
				quickslots.visible = false;
				quickslots.active = false;
			} else {
				chkFont.setRect(0, sep2.y + 1 + GAP, width/2, BTN_HEIGHT);
				quickslots.setRect(width/2, sep2.y + 1 + GAP, width/2, BTN_HEIGHT);
			}



			height = chkFont.bottom();
			// 为快捷栏技能模式滑块设置实际位置和尺寸
			quickSlotSkillMode.setRect(
					0,
					height + GAP,
					width,
					SLIDER_HEIGHT
			);
			height = quickSlotSkillMode.bottom();


			if (!isDesktop()) {
				btnKeyBindings.active = false;
				btnKeyBindings.alpha(0.3f);
			}
			btnKeyBindings.setRect(0, height + GAP, width, BTN_HEIGHT);
			height = btnKeyBindings.bottom();

		}

	}

	private static class ExtendTab extends Component {

		RenderedTextBlock title;

		ColorBlock sep1;
		OptionSlider optSplashScreen;

		CheckBox optFPSLimit;
		CheckBox optIcon;

		CheckBox customBanner;
		RedButton CustomBannerSettings;

		OptionSlider yearsUI;

		@Override
		protected void createChildren() {
			title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
			title.hardlight(TITLE_COLOR);
			add(title);

			sep1 = new ColorBlock(1, 1, 0xFF000000);
			add(sep1);

			optSplashScreen = new OptionSlider(Messages.get(this, "splash_screen"),
					Messages.get(this, "disable" ),
					Messages.get( this, "full" ),
					0, 1) {
				@Override
				protected void onChange() {
					if (getSelectedValue() != SPDSettings.splashScreen()) {
						SPDSettings.splashScreen(getSelectedValue());
					}
				}
			};
			optSplashScreen.setSelectedValue(SPDSettings.splashScreen());
			add(optSplashScreen);

			optFPSLimit = new CheckBox( Messages.get(this, "fpsdisplay") ) {
				@Override
				protected void onClick() {
					super.onClick();
					SPDSettings.TimeLimit(checked());
				}
			};
			optFPSLimit.checked(SPDSettings.TimeLimit());
			add(optFPSLimit);

			optIcon = new CheckBox( Messages.get(this, "iconv2") ) {
				@Override
				protected void onClick() {
					super.onClick();
					SPDSettings.V2IconDamage(checked());
				}
			};
			optIcon.checked(SPDSettings.V2IconDamage());
			add(optIcon);

			customBanner = new CheckBox( Messages.get(this, "custom_banner"),8 ) {
				@Override
				protected void onClick() {
					super.onClick();
					SPDSettings.isCustomBanner(checked());
					if(SPDSettings.isCustomBanner()){
						CustomBannerSettings.active = true;
						CustomBannerSettings.alpha(1f);
					} else {
						CustomBannerSettings.active = false;
						CustomBannerSettings.alpha(0.5f);
						ShatteredPixelDungeon.resetScene();
					}

				}
			};
			customBanner.checked(SPDSettings.isCustomBanner());
			add(customBanner);

			CustomBannerSettings = new RedButton(Messages.get(this, "custom_banner_settings")){
				@Override
				protected void onClick() {
					String existingtext = SPDSettings.CustomBanner_Text();
					ShatteredPixelDungeon.scene().addToFront( new WndTextInput(Messages.get(this, "custom_banner_title"),
							Messages.get(HeroSelectScene.class, "custom_banner_desc"),
							existingtext,
							20,
							false,
							Messages.get(HeroSelectScene.class, "custom_banner_set"),
							Messages.get(HeroSelectScene.class, "custom_banner_clear")){
						@Override
						public void onSelect(boolean positive, String text) {
							text = DungeonSeed.formatText(text);
							long seed = DungeonSeed.convertFromText(text);
							if (positive && seed != -1){
								SPDSettings.CustomBanner_Text(text);
							} else {
								SPDSettings.CustomBanner_Text("");
							}
							ShatteredPixelDungeon.resetScene();
						}
					});
				}
			};
			if(!SPDSettings.isCustomBanner()){
				CustomBannerSettings.active = false;
				CustomBannerSettings.alpha(0.5f);
			}
			add(CustomBannerSettings);

			yearsUI = new OptionSlider(Messages.get(this, "yearsUI"),
					"2Years", "5Years", 2, 5) {
				@Override
				protected void onChange() {
					SPDSettings.YearsSelect(getSelectedValue());
				}
			};
			yearsUI.setSelectedValue(SPDSettings.YearsSelect());
			add(yearsUI);
		}

		@Override
		protected void layout() {

			float bottom = y;

			title.setPos((width - title.width())/2, bottom + GAP);
			sep1.size(width, 1);
			sep1.y = title.bottom() + 2*GAP;

			bottom = sep1.y + 1;

			if (width > 200){
				optSplashScreen.setRect(0, bottom, width, SLIDER_HEIGHT);
				optFPSLimit.setRect(0, optSplashScreen.bottom() + GAP, width/2, SLIDER_HEIGHT);
				optIcon.setRect(optFPSLimit.right(), optSplashScreen.bottom() + GAP, width/2, SLIDER_HEIGHT);
			} else {
				optSplashScreen.setRect(0, bottom + GAP, width, SLIDER_HEIGHT);
				optFPSLimit.setRect(0, optSplashScreen.bottom() + GAP, width, SLIDER_HEIGHT);
				optIcon.setRect(0, optFPSLimit.bottom() + GAP, width, SLIDER_HEIGHT);
			}
			customBanner.setRect(0, optIcon.bottom() + GAP, width/2, 16);
			CustomBannerSettings.setRect(customBanner.right(), customBanner.top(), width/2, 16);
			yearsUI.setRect(0, CustomBannerSettings.bottom() + GAP, width, 21);

			height = CustomBannerSettings.bottom();
		}

	}

	private static class SeedfinderTab extends Component {
		RenderedTextBlock title;
		ColorBlock sep1;
		OptionSlider numFloors;
		RedButton btnChallenges;
		RedButton btnMode;

		CheckBox PlusBranch;

		CheckBox PlusSeach;

		OptionSlider SeedThread;

		@Override
		protected void createChildren() {
			title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
			title.hardlight(TITLE_COLOR);
			add(title);

			numFloors = new OptionSlider(Messages.get(this, "floors_slider") + " (" + SPDSettings.seedfinderFloors() + ")",
					"1", "30", 1,  30) {
				@Override
				protected void onChange() {
					SPDSettings.seedfinderFloors(getSelectedValue());

					// reload scene for floor number desc
					ShatteredPixelDungeon.seamlessResetScene(new Game.SceneChangeCallback() {
						@Override
						public void beforeCreate() {
						}

						@Override
						public void afterCreate() {
							//do nothing
						}
					});
				}
			};
			numFloors.setSelectedValue(SPDSettings.seedfinderFloors());
			add(numFloors);

			sep1 = new ColorBlock(1, 1, 0xFF000000);
			add(sep1);

			btnChallenges = new RedButton(Messages.get(WndSettings.SeedfinderTab.this, "challenges")){
				@Override
				protected void onClick() {
					ShatteredPixelDungeon.scene().addToFront(new WndChallenges(SPDSettings.challenges(), true,null) {
						public void onBackPressed() {
							super.onBackPressed();

							// reload scene for new button color
							ShatteredPixelDungeon.seamlessResetScene(new Game.SceneChangeCallback() {
								@Override
								public void beforeCreate() {
								}

								@Override
								public void afterCreate() {
									//do nothing
								}
							});
						}
					});
				}
			};
			btnChallenges.textColor(SPDSettings.challenges() == 0 ? WHITE : TITLE_COLOR);
			add(btnChallenges);

			String modeBtnDescKey = SPDSettings.seedfinderConditionANY() ? "mode_any" : "mode_all";
			btnMode = new RedButton(Messages.get(WndSettings.SeedfinderTab.this, modeBtnDescKey)){
				@Override
				protected void onClick() {
					SPDSettings.seedfinderConditionANY(!SPDSettings.seedfinderConditionANY());

					// reload scene for new button text
					ShatteredPixelDungeon.seamlessResetScene(new Game.SceneChangeCallback() {
						@Override
						public void beforeCreate() {
						}

						@Override
						public void afterCreate() {
							//do nothing
						}
					});
				}
			};
			add(btnMode);

			PlusBranch = new CheckBox( Messages.get(this, "plusbranch_search") ) {
				@Override
				protected void onClick() {
					super.onClick();
					if (checked()) {
						checked(!checked());
						ShatteredPixelDungeon.scene().add(new WndOptions(new Image(Icons.get(Icons.WARNING)),
								Messages.get(SeedfinderTab.class, "plusbranch"),
								Messages.get(SeedfinderTab.class, "plusbranch_desc"),
								Messages.get(DisplayTab.class, "okay"),
								Messages.get(DisplayTab.class, "cancel")) {
							@Override
							protected void onSelect(int index) {
								if (index == 0) {
									checked(!checked());
									SeedFinder.Options.checkBranches = true;
									SPDSettings.logBranch(checked());
								}
							}
						});
					} else {
						SeedFinder.Options.checkBranches = false;
						SPDSettings.logBranch(checked());
					}
				}
			};
			PlusBranch.checked(SPDSettings.logBranch());
			add(PlusBranch);

			PlusSeach = new CheckBox( Messages.get(this, "plus_search") ) {
				@Override
				protected void onClick() {
					super.onClick();
					if (checked()) {
						checked(!checked());
						ShatteredPixelDungeon.scene().add(new WndOptions(new Image(Icons.get(Icons.WARNING)),
								Messages.get(SeedfinderTab.class, "plus"),
								Messages.get(SeedfinderTab.class, "plus_desc"),
								Messages.get(DisplayTab.class, "okay"),
								Messages.get(DisplayTab.class, "cancel")) {
							@Override
							protected void onSelect(int index) {
								if (index == 0) {
									checked(!checked());
									SPDSettings.PlusSearch(checked());
									if(SPDSettings.PlusSearch()){
										SeedThread.active = true;
										SeedThread.visible = true;
									}
								}
							}
						});
					} else {
						SPDSettings.PlusSearch(checked());
						if(!SPDSettings.PlusSearch()){
							SeedThread.active = false;
							SeedThread.visible = false;
						}
					}
				}
			};
			PlusSeach.checked(SPDSettings.PlusSearch());
			add(PlusSeach);

			SeedThread = new OptionSlider(Messages.get(this, "seed_thread"),
					"1", "8", 1,  8) {
				@Override
				protected void onChange() {
					SPDSettings.PlusThread(getSelectedValue());
					// reload scene for floor number desc
					ShatteredPixelDungeon.seamlessResetScene(new Game.SceneChangeCallback() {
						@Override
						public void beforeCreate() {
						}

						@Override
						public void afterCreate() {
							//do nothing
						}
					});
				}
				@Override
				public int getTitleTextSize(){
					return 6;
				}
			};
			if(!SPDSettings.PlusSearch()){
				SeedThread.active = false;
				SeedThread.visible = false;
			}
			SeedThread.setSelectedValue(SPDSettings.PlusThread());
			add(SeedThread);
		}

		@Override
		protected void layout() {

			float bottom = y;

			title.setPos((width - title.width())/2, bottom + GAP);
			sep1.size(width, 1);
			sep1.y = title.bottom() + 3*GAP;

			bottom = sep1.y + 1;

			numFloors.setRect(0, bottom + GAP, width, SLIDER_HEIGHT);

			btnChallenges.setRect(0, numFloors.bottom() + GAP, width / 2 - 1, BTN_HEIGHT);
			btnMode.setRect(width/2 + 1, numFloors.bottom() + GAP, width / 2, BTN_HEIGHT);

			PlusBranch.setRect(0, btnMode.bottom() + GAP, width, BTN_HEIGHT);
			if(landscape()){
				PlusSeach.setRect(0, PlusBranch.bottom() + GAP, width/2f, BTN_HEIGHT);
				SeedThread.setRect(PlusSeach.right(), PlusBranch.bottom() + GAP, width/2f, BTN_HEIGHT);
			} else {
				PlusSeach.setRect(0, PlusBranch.bottom() + GAP, width, BTN_HEIGHT);
				SeedThread.setRect(0, PlusSeach.bottom() + GAP, width, BTN_HEIGHT);
			}


		}

	}

	private static class HelpTab extends Component {

		RenderedTextBlock title;
		ColorBlock sep1;
		CheckBox LockFing;

		CheckBox ATBSwitch;

		CheckBox VSBwitch;

		CheckBox RTC_itch;

		CheckBox hide_screen;

		@Override
		protected void createChildren() {
			title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
			title.hardlight(TITLE_COLOR);
			add(title);

			sep1 = new ColorBlock(1, 1, 0xFF000000);
			add(sep1);

			LockFing = new CheckBox( Messages.get(this, "helpsettings") ) {
				@Override
				protected void onClick() {
					super.onClick();
					SPDSettings.HelpSettings(checked());
				}
			};
			LockFing.checked(SPDSettings.HelpSettings());
			add(LockFing);

			ATBSwitch = new CheckBox( Messages.get(this, "atbsettings") ) {
				@Override
				protected void onClick() {
					super.onClick();
					SPDSettings.ATBSettings(checked());
				}
			};
			ATBSwitch.checked(SPDSettings.ATBSettings());
			add(ATBSwitch);

			VSBwitch = new CheckBox( Messages.get(this, "vsbsettings") ) {
				@Override
				protected void onClick() {
					super.onClick();
					SPDSettings.visualBuddle(checked());
				}
			};
			VSBwitch.checked(SPDSettings.visualBuddle());
			add(VSBwitch);

			RTC_itch = new CheckBox( Messages.get(this, "rtb_settings") ) {
				@Override
				protected void onClick() {
					super.onClick();
					SPDSettings.UPos(checked());
				}
			};
			RTC_itch.checked(SPDSettings.UPos());
			add(RTC_itch);

			hide_screen = new CheckBox( Messages.get(this, "hide_screen") ) {
				@Override
				protected void onClick() {
					super.onClick();
					SPDSettings.HideScreen(checked());
				}
			};
			hide_screen.checked(SPDSettings.HideScreen());
			//add(hide_screen);
		}

		@Override
		protected void layout() {

			float bottom = y;

			title.setPos((width - title.width())/2, bottom + GAP);
			sep1.size(width, 1);
			sep1.y = title.bottom() + 2*GAP;

			bottom = sep1.y + 1;

			if (width > 200){
				LockFing.setRect(0, bottom, width, SLIDER_HEIGHT);
				ATBSwitch.setRect(0, LockFing.bottom() + GAP, width/2, SLIDER_HEIGHT);
				VSBwitch.setRect(width/2, LockFing.bottom() + GAP, width/2, SLIDER_HEIGHT);
				RTC_itch.setRect(0, VSBwitch.bottom() + GAP, width, SLIDER_HEIGHT);
				hide_screen.setRect(0, RTC_itch.bottom() + GAP, width, SLIDER_HEIGHT);
			} else {
				LockFing.setRect(0, bottom + GAP, width, SLIDER_HEIGHT);
				ATBSwitch.setRect(0, LockFing.bottom() + GAP, width, SLIDER_HEIGHT);
				VSBwitch.setRect(0, ATBSwitch.bottom() + GAP, width, SLIDER_HEIGHT);
				RTC_itch.setRect(0, VSBwitch.bottom() + GAP, width, SLIDER_HEIGHT);
				hide_screen.setRect(0, RTC_itch.bottom() + GAP, width, SLIDER_HEIGHT);
			}


			height = RTC_itch.bottom();
		}

	}

	private static class DataTab extends Component{

		RenderedTextBlock title;
		ColorBlock sep1;
		CheckBox chkNews;
		CheckBox chkBetas;
		CheckBox chkWifi;

		CheckBox chkFireBase;
		CheckBox chkMpChat;
		RedButton btnClearMp;

		@Override
		protected void createChildren() {
			title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
			title.hardlight(TITLE_COLOR);
			add(title);

			sep1 = new ColorBlock(1, 1, 0xFF000000);
			add(sep1);

			chkNews = new CheckBox(Messages.get(this, "news")){
				@Override
				protected void onClick() {
					super.onClick();
					SPDSettings.news(checked());
					News.clearArticles();
				}
			};
			chkNews.checked(SPDSettings.news());
			add(chkNews);

			if (!DeviceCompat.isDesktop()){
				chkWifi = new CheckBox(Messages.get(this, "wifi")){
					@Override
					protected void onClick() {
						super.onClick();
						SPDSettings.WiFi(checked());
					}
				};
				chkWifi.checked(SPDSettings.WiFi());
				add(chkWifi);
			}

			chkFireBase = new CheckBox(Messages.get(this, "firebase")){
				@Override
				protected void onClick() {
					super.onClick();
					SPDSettings.firebaseRecords(checked());
				}
			};
			chkFireBase.checked(SPDSettings.firebaseRecords());
			if (chkWifi != null){
				add(chkFireBase);
			}

			// 多人聊天气泡：关闭后局内左上角联机日志不再显示聊天内容
			chkMpChat = new CheckBox(Messages.get(this, "mp_chat_bubble")){
				@Override
				protected void onClick() {
					super.onClick();
					SPDSettings.mpChatBubble(checked());
				}
			};
			chkMpChat.checked(SPDSettings.mpChatBubble());
			add(chkMpChat);

			// 打开多人缓存管理：逐条显示英雄/创建时间/房主名，可单独删除。
			btnClearMp = new RedButton(Messages.get(this, "clear_mp_cache")){
				@Override
				protected void onClick() {
					super.onClick();
					if (ShatteredPixelDungeon.scene() == null) return;
					ShatteredPixelDungeon.scene().addToFront(new WndMpCache());
				}
			};
			add(btnClearMp);
		}

		@Override
		protected void layout() {
			title.setPos((width - title.width())/2, y + GAP);
			sep1.size(width, 1);
			sep1.y = title.bottom() + 2*GAP;

			float pos;

			if (width > 200){
				chkNews.setRect(0, sep1.y + 1 + GAP, width/2-1, BTN_HEIGHT);
			} else {
				chkNews.setRect(0, sep1.y + 1 + GAP, width, BTN_HEIGHT);
			}

			pos = chkNews.bottom();
			if (chkBetas != null){
				chkBetas.setRect(0, pos + GAP, width, BTN_HEIGHT);
				pos = chkBetas.bottom();
			}

			if (chkWifi != null){
				chkWifi.setRect(0, pos + GAP, width, BTN_HEIGHT);
				pos = chkWifi.bottom();
				chkFireBase.setRect(0, pos + GAP, width, BTN_HEIGHT);
				pos = chkFireBase.bottom();
			}

			// 多人聊天气泡开关始终显示（桌面/手机都可用）
			chkMpChat.setRect(0, pos + GAP, width, BTN_HEIGHT);
			pos = chkMpChat.bottom();

			btnClearMp.setRect(0, pos + GAP, width, BTN_HEIGHT);
			pos = btnClearMp.bottom();

			height = pos;

		}
	}

	private static class AudioTab extends Component {

		RenderedTextBlock title;
		ColorBlock sep1;
		OptionSlider optMusic;
		CheckBox chkMusicMute;
		ColorBlock sep2;
		OptionSlider optSFX;
		CheckBox chkMuteSFX;
		ColorBlock sep3;
		CheckBox chkIgnoreSilent;


		@Override
		protected void createChildren() {
			title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
			title.hardlight(TITLE_COLOR);
			add(title);

			sep1 = new ColorBlock(1, 1, 0xFF000000);
			add(sep1);

			optMusic = new OptionSlider(Messages.get(this, "music_vol"), "0", "10", 0, 10) {
				@Override
				protected void onChange() {
					SPDSettings.musicVol(getSelectedValue());
				}
			};
			optMusic.setSelectedValue(SPDSettings.musicVol());
			add(optMusic);

			chkMusicMute = new CheckBox(Messages.get(this, "music_mute")){
				@Override
				protected void onClick() {
					super.onClick();
					SPDSettings.music(!checked());
				}
			};
			chkMusicMute.checked(!SPDSettings.music());
			add(chkMusicMute);

			sep2 = new ColorBlock(1, 1, 0xFF000000);
			add(sep2);

			optSFX = new OptionSlider(Messages.get(this, "sfx_vol"), "0", "10", 0, 10) {
				@Override
				protected void onChange() {
					SPDSettings.SFXVol(getSelectedValue());
					if (Random.Int(100) == 0){
						Sample.INSTANCE.play(Assets.Sounds.MIMIC);
					} else {
						Sample.INSTANCE.play(Random.oneOf(Assets.Sounds.GOLD,
								Assets.Sounds.HIT,
								Assets.Sounds.ITEM,
								Assets.Sounds.SHATTER,
								Assets.Sounds.EVOKE,
								Assets.Sounds.SECRET));
					}
				}
			};
			optSFX.setSelectedValue(SPDSettings.SFXVol());
			add(optSFX);

			chkMuteSFX = new CheckBox( Messages.get(this, "sfx_mute") ) {
				@Override
				protected void onClick() {
					super.onClick();
					SPDSettings.soundFx(!checked());
					Sample.INSTANCE.play( Assets.Sounds.CLICK );
				}
			};
			chkMuteSFX.checked(!SPDSettings.soundFx());
			add( chkMuteSFX );

			if (DeviceCompat.isiOS() && Messages.lang() == Languages.ENGLISH){

				sep3 = new ColorBlock(1, 1, 0xFF000000);
				add(sep3);

				chkIgnoreSilent = new CheckBox( Messages.get(this, "ignore_silent") ){
					@Override
					protected void onClick() {
						super.onClick();
						SPDSettings.ignoreSilentMode(checked());
					}
				};
				chkIgnoreSilent.checked(SPDSettings.ignoreSilentMode());
				add(chkIgnoreSilent);
			}
		}

		@Override
		protected void layout() {
			title.setPos((width - title.width())/2, y + GAP);
			sep1.size(width, 1);
			sep1.y = title.bottom() + 2*GAP;

			if (width > 200) {
				optMusic.setRect(0, sep1.y + 1 + GAP, width/2-1, SLIDER_HEIGHT);
				chkMusicMute.setRect(0, optMusic.bottom() + GAP, width/2-1, BTN_HEIGHT);

				sep2.size(width, 1);
				sep2.y = sep1.y; //just have them overlap

				optSFX.setRect(optMusic.right()+2, sep2.y + 1 + GAP, width/2-1, SLIDER_HEIGHT);
				chkMuteSFX.setRect(chkMusicMute.right()+2, optSFX.bottom() + GAP, width/2-1, BTN_HEIGHT);

			} else {
				optMusic.setRect(0, sep1.y + 1 + GAP, width, SLIDER_HEIGHT);
				chkMusicMute.setRect(0, optMusic.bottom() + GAP, width, BTN_HEIGHT);

				sep2.size(width, 1);
				sep2.y = chkMusicMute.bottom() + GAP;

				optSFX.setRect(0, sep2.y + 1 + GAP, width, SLIDER_HEIGHT);
				chkMuteSFX.setRect(0, optSFX.bottom() + GAP, width, BTN_HEIGHT);
			}

			height = chkMuteSFX.bottom();

			if (chkIgnoreSilent != null){
				sep3.size(width, 1);
				sep3.y = chkMuteSFX.bottom() + GAP;

				chkIgnoreSilent.setRect(0, sep3.y + 1 + GAP, width, BTN_HEIGHT);
				height = chkIgnoreSilent.bottom();
			}
		}

	}

	private static class LangsTab extends Component{

		final static int COLS_P = 3;
		final static int COLS_L = 6;

		final static int BTN_HEIGHT = 11;

		RenderedTextBlock title;
		ColorBlock sep1;
		RenderedTextBlock txtLangInfo;
		ColorBlock sep2;
		RedButton[] lanBtns;
		ColorBlock sep3;
		RenderedTextBlock txtTranifex;
		RedButton btnCredits;

		@Override
		protected void createChildren() {
			title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
			title.hardlight(TITLE_COLOR);
			add(title);

			sep1 = new ColorBlock(1, 1, 0xFF000000);
			add(sep1);

			final ArrayList<Languages> langs = new ArrayList<>(Arrays.asList(Languages.values()));

			Languages nativeLang = Languages.matchLocale(Locale.getDefault());
			langs.remove(nativeLang);
			//move the native language to the top.
			langs.add(0, nativeLang);

			final Languages currLang = Messages.lang();

			txtLangInfo = PixelScene.renderTextBlock(6);
			String info = "_" + Messages.titleCase(currLang.nativeName()) + "_ - ";

			if (currLang == Languages.CHINESE) info += "这是源语言，由MLPD制作组撰写。";

			else if (currLang.status() == Languages.Status.REVIEWED) info += Messages.get(this, "completed");
			else if (currLang.status() == Languages.Status.UNREVIEWED) info += Messages.get(this, "unreviewed");
			else if (currLang.status() == Languages.Status.INCOMPLETE) info += Messages.get(this, "unfinished");

			if (currLang != Languages.CHINESE) {
				info += "\n\n" + Messages.get(this, "translation_progress") + ": "
						+ Messages.getTranslationProgressString(currLang);
			}

			txtLangInfo.text(info);

			if (currLang.status() == Languages.Status.UNREVIEWED) txtLangInfo.setHightlighting(true, CharSprite.WARNING);
			else if (currLang.status() == Languages.Status.INCOMPLETE) txtLangInfo.setHightlighting(true, CharSprite.NEGATIVE);
			add(txtLangInfo);

			sep2 = new ColorBlock(1, 1, 0xFF000000);
			add(sep2);

			lanBtns = new RedButton[langs.size()];
			for (int i = 0; i < langs.size(); i++){
				final int langIndex = i;
				RedButton btn = new RedButton(Messages.titleCase(langs.get(i).nativeName()), 6){
					@Override
					protected void onClick() {
						super.onClick();
						Messages.setup(langs.get(langIndex));
						ShatteredPixelDungeon.seamlessResetScene(new Game.SceneChangeCallback() {
							@Override
							public void beforeCreate() {
								SPDSettings.language(langs.get(langIndex));
								GameLog.wipe();
								Game.platform.resetGenerators();
							}
							@Override
							public void afterCreate() {
								//do nothing
							}
						});
					}
				};
				if (currLang == langs.get(i)){
					btn.textColor(TITLE_COLOR);
				} else {
					switch (langs.get(i).status()) {
						case INCOMPLETE:
							btn.textColor(0x888888);
							break;
						case UNREVIEWED:
							btn.textColor(0xBBBBBB);
							break;
					}
				}
				lanBtns[i] = btn;
				add(btn);
			}

			sep3 = new ColorBlock(1, 1, 0xFF000000);
			add(sep3);

			txtTranifex = PixelScene.renderTextBlock(5);
			txtTranifex.text(Messages.get(this, "transifex"));
			add(txtTranifex);

			if (currLang != Languages.CHINESE) {
				String credText = Messages.titleCase(Messages.get(this, "credits"));
				btnCredits = new RedButton(credText, credText.length() > 9 ? 6 : 9) {
					@Override
					protected void onClick() {
						super.onClick();
						String[] reviewers = currLang.reviewers();
						String[] translators = currLang.translators();

						int totalCredits = 2*reviewers.length + translators.length;
						int totalTokens = 2*totalCredits; //for spaces

						//additional space for titles, and newline chars
						if (reviewers.length > 0) totalTokens+=6;
						totalTokens +=4;

						String[] entries = new String[totalTokens];
						int index = 0;
						if (reviewers.length > 0){
							entries[0] = "_";
							entries[1] = Messages.titleCase(Messages.get(LangsTab.this, "reviewers"));
							entries[2] = "_";
							entries[3] = "\n";
							index = 4;
							for (int i = 0; i < reviewers.length; i++){
								entries[index] = reviewers[i];
								if (i < reviewers.length-1) entries[index] += ", ";
								entries[index+1] = " ";
								index += 2;
							}
							entries[index] = "\n";
							entries[index+1] = "\n";
							index += 2;
						}

						entries[index] = "_";
						entries[index+1] = Messages.titleCase(Messages.get(LangsTab.this, "translators"));
						entries[index+2] = "_";
						entries[index+3] = "\n";
						index += 4;

						//reviewers are also shown as translators
						for (int i = 0; i < reviewers.length; i++){
							entries[index] = reviewers[i];
							if (i < reviewers.length-1 || translators.length > 0) entries[index] += ", ";
							entries[index+1] = " ";
							index += 2;
						}

						for (int i = 0; i < translators.length; i++){
							entries[index] = translators[i];
							if (i < translators.length-1) entries[index] += ", ";
							entries[index+1] = " ";
							index += 2;
						}

						Window credits = new Window(0, 0, Chrome.get(Chrome.Type.TOAST));

						int w = landscape() ? 120 : 80;
						if (totalCredits >= 25) w *= 1.5f;

						RenderedTextBlock title = PixelScene.renderTextBlock(9);
						title.text(Messages.titleCase(Messages.get(LangsTab.this, "credits")), w);
						title.hardlight(TITLE_COLOR);
						title.setPos((w - title.width()) / 2, 0);
						credits.add(title);

						RenderedTextBlock text = PixelScene.renderTextBlock(7);
						text.maxWidth(w);
						text.tokens(entries);

						text.setPos(0, title.bottom() + 4);
						credits.add(text);

						credits.resize(w, (int) text.bottom() + 2);
						ShatteredPixelDungeon.scene().addToFront(credits);
					}
				};
				add(btnCredits);
			}

		}

		@Override
		protected void layout() {
			title.setPos((width - title.width())/2, y + GAP);
			sep1.size(width, 1);
			sep1.y = title.bottom() + 3*GAP;

			txtLangInfo.setPos(0, sep1.y + 1 + GAP);
			txtLangInfo.maxWidth((int)width);

			y = txtLangInfo.bottom() + 2*GAP;
			int x = 0;

			sep2.size(width, 1);
			sep2.y = y;
			y += 2;

			int cols = landscape() ? COLS_L : COLS_P;
			int btnWidth = (int)Math.floor((width - (cols-1)) / cols);
			for (RedButton btn : lanBtns){
				btn.setRect(x, y, btnWidth, BTN_HEIGHT);
				btn.setPos(x, y);
				x += btnWidth+1;
				if (x + btnWidth > width){
					x = 0;
					y += BTN_HEIGHT+1;
				}
			}
			if (x > 0){
				y += BTN_HEIGHT+1;
			}

			sep3.size(width, 1);
			sep3.y = y;
			y += 2;

			if (btnCredits != null){
				btnCredits.setSize(btnCredits.reqWidth() + 2, 16);
				btnCredits.setPos(width - btnCredits.width(), y);

				txtTranifex.setPos(0, y);
				txtTranifex.maxWidth((int)btnCredits.left());

				height = Math.max(btnCredits.bottom(), txtTranifex.bottom());
			} else {
				txtTranifex.setPos(0, y);
				txtTranifex.maxWidth((int)width);

				height = txtTranifex.bottom();
			}

		}
	}
}