package com.shatteredpixel.shatteredpixeldungeon.scenes;

import static com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel.WestHoliday.XMAS;
import static com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel.holiday;
import static com.shatteredpixel.shatteredpixeldungeon.ui.StatusPane.asset;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.Gregorian;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.NetIcons;
import com.shatteredpixel.shatteredpixeldungeon.effects.BadgeBanner;
import com.shatteredpixel.shatteredpixeldungeon.effects.BannerSprites;
import com.shatteredpixel.shatteredpixeldungeon.effects.Fireball;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp;
import com.shatteredpixel.shatteredpixeldungeon.multiplayer.MpLobbyScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.demo.DemoBackdrop;
import com.shatteredpixel.shatteredpixeldungeon.scenes.demo.DemoSeed;
import com.shatteredpixel.shatteredpixeldungeon.scenes.demo.WndTitleMore;
import com.shatteredpixel.shatteredpixeldungeon.services.daily.DailyConfig;
import com.shatteredpixel.shatteredpixeldungeon.services.multiplayer.MultiplayerImpl;
import com.shatteredpixel.shatteredpixeldungeon.services.news.News;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GudaziSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Archs;
import com.shatteredpixel.shatteredpixeldungeon.ui.EndButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.update.MLChangesButton;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndHardNotification;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndKeyBindings;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndSettings;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndVictoryCongrats;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.ColorMath;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameMath;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.io.IOException;
import java.net.URL;
import java.net.URLConnection;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class TitleScene extends PixelScene {
	public static boolean Reusable = false;

	public static boolean NightDay = false;

	public static boolean NTP_ERROR = false;

	public static boolean NTP_ERROR_VEFY = false;

	public static boolean NTP_NOINTER = false;

	public static boolean NTP_NOINTER_VEFY = false;

	public static boolean NTP_LINK = false;

	public void noInter(){
		if(NTP_NOINTER || NTP_ERROR || NTP_NOINTER_VEFY || NTP_ERROR_VEFY){
			final Calendar calendar = Calendar.getInstance();
			//chinaHoliday = RegularLevel.ChinaHoliday.NONE;
		}
	}

	// 联机补丁：每帧通知 Mp 检测"退出存档回标题"（踢访客/保存访客英雄等）
	@Override
	public synchronized void update() {
		super.update();
		MultiplayerImpl.getService().tickTitle(this);
	}

	@Override
	public void create() { // skipcq: JAVA-R1000 作者原有的大方法，本 PR 仅追加联机按钮
		super.create();

		// 启动/回标题时清理失效的多人缓存（game99、超期世界、孤立快照）
		Mp.get().cleanupMultiplayerStorageOnStartup();

		// If a daily run was abandoned (or the app restarted mid-daily), put the
		// player's normal difficulty/challenge settings back.
		DailyConfig.restoreIfNeeded();

		// 联机临时规则不得写回本机：清掉未消费的规则覆盖。
		Dungeon.clearNextInitRules();

		TexturePackScene.loadCustomTexture();

		Calendar calendar = Calendar.getInstance();
		int currentHour = calendar.get(Calendar.HOUR_OF_DAY);
		Dungeon.whiteDaymode = currentHour > 7 && currentHour < 22;

		Badges.loadGlobal();
		// 修正旧版本残留的“未通关却有挑战”状态（否则挑战按钮被锁死，
		// 玩家无法关闭）。必须在 Badges.loadGlobal() 之后判断解锁状态。
		Challenges.repairLockedSettings();
		boolean whiteDaymode = currentHour > 7 && currentHour < 22;

		if(!NTP_LINK){
			ExecutorService executor = Executors.newSingleThreadExecutor();
			Future<?> future = executor.submit(() -> {
				try {
					String ntpServer;
					switch (SPDSettings.language()){
						default:
						case CHINESE:
							ntpServer = "www.baidu.com";
							break;
						case GREEK:case ENGLISH:case RUSSIAN:case JAPANESE:case HARDCHINESE:
							ntpServer = "www.bing.com";
							break;
					}
					URL url = new URL("https://" + ntpServer);
					URLConnection conn = url.openConnection();
					conn.connect();
					long dateL = conn.getDate();
					Date onlineDate = new Date(dateL);

					Date localDate = new Date(); // 获取本地时间
					String strDateFormat = "yyyy-MM-dd";
					SimpleDateFormat dateFormat = new SimpleDateFormat(strDateFormat, Locale.getDefault());
					String onlineTimeStr = dateFormat.format(onlineDate); // 在线时间的字符串表示
					String localTimeStr = dateFormat.format(localDate); // 本地时间的字符串表示

					if (onlineTimeStr.equals(localTimeStr)) {
						if (Random.Int(10) <= 4 && !NightDay && !whiteDaymode) {
							NightDay = true;
						} else if (Badges.isUnlocked(Badges.Badge.VICTORY) && Random.Int(10) == 1 && !Reusable) {
							Reusable = true;
						}
						/**农历计算*/
						Gregorian.LunarCheckDate();
					} else if (!NTP_ERROR_VEFY) {
						noInter();

						NTP_ERROR = true;
						NTP_ERROR_VEFY = true;
					}

				} catch (IOException e) {
					if (!NTP_NOINTER_VEFY || SPDSettings.WiFi() && !Game.platform.connectedToUnmeteredNetwork()) {
						NTP_NOINTER = true;

						NTP_NOINTER_VEFY = true;
					}
				}
			});

			try {
				//超时1s 实际3s
				future.get(4, TimeUnit.SECONDS);
			} catch (InterruptedException | ExecutionException | TimeoutException e) {
				if (!NTP_NOINTER_VEFY || SPDSettings.WiFi() && !Game.platform.connectedToUnmeteredNetwork()) {
					NTP_NOINTER = true;
					NTP_NOINTER_VEFY = true;
				}
				noInter();
			}
			NTP_LINK = true;
			executor.shutdown();
		}

		uiCamera.visible = false;

		Music.INSTANCE.play(Assets.Music.THEME, true);

		int w = Camera.main.width;
		int h = Camera.main.height;

		// 动态“游戏实况”背景：真实生成的地牢 + 真实图层渲染
		// 注：轻量演示对部分依赖 GameScene 粒子的怪物精灵不安全，暂时关闭，
		// 改用原来的 Archs 背景，等 TitleDemoScene 的输入层问题解决后再启用。
		DemoBackdrop backdrop = null;
		try {
			backdrop = null;
		} catch (Throwable t) {
			backdrop = null;
		}

		Image title = BannerSprites.get( BannerSprites.Type.PIXEL_DUNGEON );

		// 标题整体缩小一些，给中间的实况演示留出可视区域
		float titleScale = Math.min( 1f, Math.min( (w * 0.94f) / title.width(), (h * 0.40f) / title.height() ) );
		title.scale.set( titleScale );

		float topRegion = title.height() + 4;

		title.x = (w - title.width()) / 2f;
		title.y = 3;

		align(title);

		placeTorch(title.x + 22 * titleScale, title.y + 46 * titleScale);
		placeTorch(title.x + title.width() - 22 * titleScale, title.y + 46 * titleScale);

		Image swordLeft = new Image( BannerSprites.get( BannerSprites.Type.SWORD ) ) {
			private float preCurTime = 0;
			private float curTime = 0;

			@Override
			public void update() {
				super.update();
				this.origin.set( this.width / 2, this.height / 2 );
				float time = 0.8f;
				this.x = - this.width + curTime/ time * (Camera.main.width / 2f + this.width / 2f);
				this.angle = 90 - curTime/ time *225;
				am = curTime*curTime*curTime/(time * time * time);
				asset = Assets.Interfaces.STATUS;
				float preTime = 0.6f;
				if (preCurTime < preTime) {
					preCurTime += Game.elapsed;
					return;
				}
				if (curTime < time) {
					curTime += Game.elapsed;
					if (curTime >= time) Camera.main.shake( GameMath.gate( 1, 2, 5), 0.3f );
				}
			}
		};
		swordLeft.center(title.center());
		add( swordLeft );

		Image swordRight = new Image( BannerSprites.get( BannerSprites.Type.SWORD ) ) {
			private float preCurTime = 0;
			private float curTime = 0;

			@Override
			public void update() {
				super.update();
				this.origin.set( this.width / 2, this.height / 2 );
				float time = 0.8f;
				this.x = Camera.main.width - curTime/ time * (Camera.main.width / 2f + this.width / 2f);
				this.angle = 90 + curTime/ time * 225;
				am = curTime*curTime*curTime/(time * time * time);

				float preTime = 0.6f;
				if (preCurTime < preTime) {
					preCurTime += Game.elapsed;
					return;
				}
				if (curTime < time) curTime += Game.elapsed;
			}
		};
		swordRight.center(title.center());
		add( swordRight );

		add( title );

		Flare flare = new Flare( 7, 128 ) {
			private float time1 = 0;
			private float time2 = 0;
			private float time3 = 0;
			@Override
			public void update() {
				super.update();
				am = Math.max(0f, (float)Math.sin(time1 += Game.elapsed));
				if (time1 >= 1.5f * Math.PI) time1 = 0;
				rm = Math.max(0f, (float)Math.sin(time2 += Game.elapsed));
				if (time2 >= 1.0f * Math.E) time2 = 3;
				ra = Math.max(0f, (float)Math.sin(time3 += Game.elapsed));
				if (time3 >= 1.0f * Math.PI) time3 = 1;
			}
		};
		flare.color( Window.BLUE_COLOR, true ).show( title, 0 ).angularSpeed = +27;

		if (backdrop == null) {
			Archs archs = new Archs();
			archs.setSize( w, h );
			addToBack( archs );
		}

		Image signs = new Image( BannerSprites.get( BannerSprites.Type.PIXEL_DUNGEON_SIGNS ) ) {
			private float time = 0;
			@Override
			public void update() {
				super.update();
				am = Math.max(0f, (float)Math.sin(time += Game.elapsed));
				if (time >= 1.5f * Math.PI) time = 0;
			}
			@Override
			public void draw() {
				Blending.setLightMode();
				super.draw();
				Blending.setNormalMode();
			}
		};
		signs.x = title.x + (title.width() - signs.width()) / 2f;
		signs.y = title.y;
		add(signs);

		final Chrome.Type GREY_TR = Chrome.Type.GREY_BUTTON_TR;

		StyledButton btnPlay = new StyledButton(GREY_TR, Messages.get(this, "enter")){
			@Override
			protected void onClick() {
				if(NTP_ERROR) {

					ExecutorService executor = Executors.newSingleThreadExecutor();
					executor.submit(() -> {
						try {
							// NTP服务器有严重延迟，直接使用百度的地址进行监测
							String ntpServer;
							switch (SPDSettings.language()){
								default:
								case CHINESE:
									ntpServer = "www.baidu.com";
									break;
								case GREEK:case ENGLISH:case RUSSIAN:case JAPANESE:case HARDCHINESE:
									ntpServer = "www.bing.com";
									break;
							}
							URL url = new URL("https://" + ntpServer);
							URLConnection conn = url.openConnection();
							conn.connect();
							long dateL = conn.getDate();
							Date onlineDate = new Date(dateL);

							Date localDate = new Date(); // 获取本地时间
							String strDateFormat = "yyyy-MM-dd";
							SimpleDateFormat dateFormat = new SimpleDateFormat(strDateFormat, Locale.getDefault());
							String onlineTimeStr = dateFormat.format(onlineDate); // 在线时间的字符串表示
							String localTimeStr = dateFormat.format(localDate); // 本地时间的字符串表示

							// 在主线程中更新UI
							Gdx.app.postRunnable(() -> {
								ShatteredPixelDungeon.scene().add(new WndHardNotification(NetIcons.get(NetIcons.ALERT),
										Messages.get(this, "ntp_error"),
										Messages.get(this, "ntp_desc", onlineTimeStr, localTimeStr),
										Messages.get(this, "ok"),
										0) {
									@Override
									public void hide() {
										NTP_ERROR = false;
										if (GamesInProgress.checkAll().size() == 0) {
											GamesInProgress.selectedClass = null;
											GamesInProgress.curSlot = 1;
										}
										ShatteredPixelDungeon.switchNoFade(StartScene.class);
									}

									@Override
									public void onBackPressed() {
										NTP_ERROR = false;
										ShatteredPixelDungeon.switchNoFade(TitleScene.class);
									}
								});
							});

						} catch (IOException ignored) {}
					});
					executor.shutdown();
				} else if(NTP_NOINTER){
					ShatteredPixelDungeon.scene().add(new WndHardNotification(NetIcons.get(NetIcons.ALERT),
							Messages.get(this, "lntp_error"),
							Messages.get(this, "lntp_desc"),
							Messages.get(this, "ok"),
							0){
						@Override
						public void hide() {
							NTP_NOINTER = false;
							if (GamesInProgress.checkAll().size() == 0) {
								GamesInProgress.selectedClass = null;
								GamesInProgress.curSlot = 1;
							}
							ShatteredPixelDungeon.switchNoFade( StartScene.class );
						}
						@Override
						public void onBackPressed() {
							NTP_NOINTER = false;
							ShatteredPixelDungeon.switchNoFade(TitleScene.class);
						}
					});
				} else {
					if (GamesInProgress.checkAll().size() == 0) {
						GamesInProgress.selectedClass = null;
						GamesInProgress.curSlot = 1;
					}
					ShatteredPixelDungeon.switchNoFade( StartScene.class );
				}
			}

			@Override
			public void update() {
				super.update();

				if(TitleScene.NightDay){
					textColor(ColorMath.interpolate( 0xFFFFFF, Window.CBLACK,
							0.1f + (float)Math.sin(Game.timeTotal*5)/2f));
					text(Messages.get(TitleScene.class, "dark"));
					icon(BadgeBanner.image(Badges.Badge.STORM.image));
				} else if (TitleScene.Reusable){
					textColor(ColorMath.interpolate( 0xFFFFFF, Window.CYELLOW,
							0.5f + (float)Math.sin(Game.timeTotal*5)/2f));
					text(Messages.get(TitleScene.class, "go"));
					icon(BadgeBanner.image(Badges.Badge.HAPPY_END.image));
				} else if(TitleScene.NTP_ERROR){
					textColor(ColorMath.interpolate( 0xFFFFFF, Window.GDX_COLOR,
							0.5f + (float)Math.sin(Game.timeTotal*5)/2f));
					text(Messages.get(TitleScene.class, "ntp"));
					icon(NetIcons.get(NetIcons.ALERT));
				} else if(TitleScene.NTP_NOINTER){
					textColor(ColorMath.interpolate( 0xFFFFFF, Window.WATA_COLOR,
							0.5f + (float)Math.sin(Game.timeTotal*5)/2f));
					text(Messages.get(TitleScene.class, "ntp_ns"));
					icon(NetIcons.get(NetIcons.ALERT));
				}
			}

			@Override
			protected boolean onLongClick() {
				//making it easier to start runs quickly while debugging
				if (DeviceCompat.isDebug()) {
					GamesInProgress.selectedClass = null;
					GamesInProgress.curSlot = 1;
					ShatteredPixelDungeon.switchScene(StartScene.class);
					return true;
				}
				return super.onLongClick();
			}
		};
		btnPlay.icon(holiday == XMAS ?  new Image(new GudaziSprite()) :
				new Image(Icons.get(Icons.ENTER)));
		add(btnPlay);

		StyledButton btnRankings = new StyledButton(GREY_TR, Messages.get(this, "rankings"), 8) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade(RankingsScene.class);
			}

			@Override
			protected boolean onLongClick() {
				ShatteredPixelDungeon.switchNoFade(CollectRankingsScene.class);
                return false;
            }
		};
		btnRankings.icon(new Image(Icons.get(Icons.RANKINGS)));
		add(btnRankings);

		StyledButton btnBadges = new StyledButton(GREY_TR, Messages.get(this, "badges"), 8) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade(JournalScene.class);
			}
			@Override
			protected boolean onLongClick() {
				Badges.silentValidateHDEX();
				ShatteredPixelDungeon.switchNoFade(PassWordBadgesScene.class);
				return super.onLongClick();
			}
		};
		btnBadges.icon(new Image(Icons.get(Icons.CATALOG)));
		add(btnBadges);

		// 设置仍保留在主界面，其余入口收进「更多」
		StyledButton btnSettings = new StyledButton(GREY_TR, Messages.get(this, "settings"), 8) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.scene().add(new WndSettings());
			}
		};
		btnSettings.icon(new Image(Icons.get(Icons.PREFS)));
		add(btnSettings);

		// 次要入口统一收进「更多」
		StyledButton btnMore = new StyledButton(GREY_TR, Messages.get(this, "more"), 8) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.scene().add(new WndTitleMore());
			}
		};
		btnMore.icon(new Image(Icons.get(Icons.INFO)));
		add(btnMore);

		StyledButton btnMp = new StyledButton(GREY_TR, Messages.get(TitleScene.class, "mp"), 8) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade(MpLobbyScene.class);
			}
		};
		btnMp.icon(NetIcons.get(NetIcons.PLAYERS));
		add(btnMp);

		final int BTN_HEIGHT = 24;
		final int BTN_GAP = 4;
		final int MARGIN = 6;

		BitmapText version = new BitmapText("v" + Game.version, pixelFont);
		version.measure();
		version.alpha(0.4f);
		version.x = w - version.width() - 4;
		version.y = h - version.height() - 2;
		add(version);

		// 背景演示用的彩蛋种子（新开一局输入它即可看到同样的地牢）
		BitmapText seedLabel = new BitmapText("SEED", pixelFont);
		seedLabel.measure();
		seedLabel.alpha(0.45f);
		seedLabel.x = 4;
		seedLabel.y = h - seedLabel.height() - 2;
		add(seedLabel);

		BitmapText seedHint = new BitmapText(DemoSeed.CODE, pixelFont);
		seedHint.measure();
		seedHint.alpha(0.45f);
		seedHint.x = seedLabel.x + seedLabel.width() + 4;
		seedHint.y = seedLabel.y;
		add(seedHint);

		// 按钮全部沉到底部，把屏幕中间留给背景演示
		btnMp.textBelowIcon = true;
		btnRankings.textBelowIcon = true;
		btnBadges.textBelowIcon = true;
		btnSettings.textBelowIcon = true;
		btnMore.textBelowIcon = true;

		float smallH = 26;
		float rowY = h - 16 - smallH;
		float playY = rowY - BTN_GAP - BTN_HEIGHT;

		btnPlay.setRect(MARGIN, playY, w - MARGIN * 2, BTN_HEIGHT);
		align(btnPlay);

		float rowW = w - MARGIN * 2;
		float sw = (rowW - 4 * 3) / 5f;
		btnMp.setRect(MARGIN, rowY, sw, smallH);
		btnRankings.setRect(MARGIN + (sw + 3), rowY, sw, smallH);
		btnBadges.setRect(MARGIN + (sw + 3) * 2, rowY, sw, smallH);
		btnSettings.setRect(MARGIN + (sw + 3) * 3, rowY, sw, smallH);
		btnMore.setRect(MARGIN + (sw + 3) * 4, rowY, sw, smallH);
		align(btnMp);
		align(btnRankings);
		align(btnBadges);
		align(btnSettings);
		align(btnMore);

		// 让演示相机把英雄放在“标题与按钮之间”的可视区域
		if (backdrop != null) {
			float demoTop = topRegion;
			float demoBottom = playY;
			backdrop.setFocusY((demoTop + demoBottom) * 0.5f / h);
		}

		Point p = SPDSettings.windowResolution();
		if (p.x >= 640 && p.y >= 480) {
			EndButton btnExit = new EndButton();
			btnExit.setPos(w - btnExit.width(), 0);
			add(btnExit);
		}

		Badges.loadGlobal();
		if (Badges.isUnlocked(Badges.Badge.VICTORY) && !SPDSettings.victoryNagged()) {
			SPDSettings.victoryNagged(true);
			add(new WndVictoryCongrats());
		}

		fadeIn();
	}

	@Override
	public void destroy() {
		// 背景演示会临时借用 Dungeon.level/depth，离开标题时复位，避免影响开局
		Dungeon.level = null;
		Dungeon.depth = 0;
		super.destroy();
	}

	private void placeTorch( float x, float y ) {
		Fireball fb2 = new Fireball();
		fb2.setPos( x, y );
		add( fb2 );
	}

	private static class NewsButton extends StyledButton {

		public NewsButton(Chrome.Type type, String label ){
			super(type, label);
			if (SPDSettings.news()) News.checkForNews();
		}

		int unreadCount = -1;

		@Override
		public void update() {
			super.update();

			if (unreadCount == -1 && News.articlesAvailable()){
				long lastRead = SPDSettings.newsLastRead();
				if (lastRead == 0){
					if (News.articles().get(0) != null) {
						SPDSettings.newsLastRead(News.articles().get(0).date.getTime());
					}
				} else {
					unreadCount = News.unreadArticles(new Date(SPDSettings.newsLastRead()));
					if (unreadCount > 0) {
						unreadCount = Math.min(unreadCount, 9);
						text(text() + "(" + unreadCount + ")");
					}
				}
			}

			if (unreadCount > 0){
				textColor(ColorMath.interpolate( 0xFFFFFF, Window.TITLE_COLOR,
						0.5f + (float)Math.sin(Game.timeTotal*5)/2f));
			}
		}

		@Override
		protected void onClick() {
			super.onClick();
			ShatteredPixelDungeon.switchNoFade( NewsScene.class );
		}
	}

	private static class TexturesButton extends StyledButton {

		public TexturesButton( Chrome.Type type, String label ){
			super(type, label);
		}

		@Override
		protected void onClick() {
			super.onClick();
			ShatteredPixelDungeon.switchNoFade( TexturePackScene.class );
		}
	}

	public static class ChangesButton extends StyledButton {

		public ChangesButton( Chrome.Type type, String label ){
			super(type, label);
		}

		@Override
		protected void onClick() {
			ShatteredPixelDungeon.switchNoFade( ChangesScene.class );
		}

	}

	private static class SeedButton extends StyledButton {

		public SeedButton( Chrome.Type type, String label ){
			super(type, label);
		}

		@Override
		protected void onClick() {
			ShatteredPixelDungeon.switchNoFade(SeedFinderScene.class);
		}

		@Override
		protected boolean onLongClick() {
			ShatteredPixelDungeon.switchNoFade(SeedFinderScene.class);
			return true;
		}

	}




	private static class SettingsButton extends StyledButton {

		public SettingsButton(Chrome.Type type, String label){
			super(type, label);
			icon(new Image(Icons.get(Icons.PREFS)));
		}

		@Override
		public void update() {
			super.update();
		}

		@Override
		protected void onClick() {
			ShatteredPixelDungeon.scene().add(new WndSettings());
		}
	}

	private static class SupportButton extends StyledButton {

		public SupportButton( Chrome.Type type, String label ){
			super(type, label);
			icon(new Image(Icons.get(Icons.THANKS)));
		}

		@Override
		protected void onClick() {
			ShatteredPixelDungeon.switchNoFade(ThanksScene.class);
		}
	}

	public static class ErrorsButton extends IconButton {

		public  ErrorsButton() {
			super(Icons.WARNING.get());

			width = 20;
			height = 20;
		}

		@Override
		protected void onClick() {
			ShatteredPixelDungeon.switchNoFade( CrashReportScene.class );
		}

		@Override
		protected String hoverText() {
			return Messages.titleCase(Messages.get(WndKeyBindings.class, "error"));
		}
	}

	public static class SavesButton extends IconButton {

		public  SavesButton() {
			super(NetIcons.NEWS.get());

			width = 20;
			height = 20;
		}

		@Override
		protected void onClick() {
			ShatteredPixelDungeon.switchNoFade( BackupSaveScene.class );
		}

		@Override
		protected String hoverText() {
			return Messages.titleCase(Messages.get(WndKeyBindings.class, "saves"));
		}
	}

}
