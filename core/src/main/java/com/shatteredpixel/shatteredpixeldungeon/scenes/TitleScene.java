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
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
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

		Image title = BannerSprites.get( BannerSprites.Type.PIXEL_DUNGEON );

		float topRegion = Math.max(title.height - 6, h * 0.45f);

		title.x = (w - title.width()) / 2f;
		title.y = 2 + (topRegion - title.height()) / 2f;

		align(title);

		placeTorch(title.x + 22, title.y + 46);
		placeTorch(title.x + title.width - 22, title.y + 46);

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

		Archs archs = new Archs();
		archs.setSize( w, h );
		addToBack( archs );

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

		StyledButton btnRankings = new StyledButton(GREY_TR,Messages.get(this, "rankings")) {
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

		StyledButton btnBadges = new StyledButton(GREY_TR, Messages.get(this, "badges")) {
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

		StyledButton btnSupport = new SupportButton(GREY_TR, Messages.get(this, "support"));
		add(btnSupport);

		StyledButton btnChanges = new MLChangesButton(GREY_TR, Messages.get(this, "changes"));
		btnChanges.icon(new Image(Icons.get(Icons.CHANGES)));
		add(btnChanges);

		StyledButton btnSettings = new SettingsButton(GREY_TR, Messages.get(this, "settings"));
		add(btnSettings);

		StyledButton btnAbout = new StyledButton(GREY_TR, Messages.get(this, "about")){
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade( AboutSelectScene.class );
			}
		};
		btnAbout.icon(new Image(Icons.get(Icons.SHPX)));
		add(btnAbout);

		StyledButton seed = new SeedButton(landscape() ? Chrome.Type.GREY_BUTTON_TR : Chrome.Type.BLANK, Messages.get(this, "seed"));
		seed.icon(NetIcons.get(NetIcons.CHAT));
		add(seed);

		StyledButton btnNews = new NewsButton(GREY_TR, Messages.get(this, "news"));
		btnNews.icon(new Image(Icons.get(Icons.NEWS)));
		add(btnNews);

		StyledButton btnErrors = new TexturesButton(GREY_TR, Messages.get(this, "texture"));
		btnErrors.icon(new Image(Icons.get(Icons.DISPLAY)));
		add(btnErrors);

		final int BTN_HEIGHT = 20;
		int GAP = (int)(h - topRegion - (landscape() ? 3 : 4) * BTN_HEIGHT) / 3;
		GAP /= landscape() ? 3 : 5;
		GAP = Math.max(GAP, 2);

		BitmapText version = new BitmapText( "v" + Game.version, pixelFont);
		version.measure();
		version.alpha( 0.4f);
		version.x = w - version.width() - 4;
		version.y = h - version.height() - 2;

		add( version );

		if (landscape()) {
			btnPlay.setRect(title.x - 50, topRegion + GAP, title.width() + 100 - 1, BTN_HEIGHT);
			align(btnPlay);
			btnRankings.setRect(btnPlay.left(), btnPlay.bottom()+ GAP, (btnPlay.width() * 0.332f) - 1, BTN_HEIGHT);
			btnBadges.setRect(btnRankings.left(), btnRankings.bottom()+GAP, btnRankings.width(), BTN_HEIGHT);
			btnSupport.setRect(btnRankings.right() + 2, btnRankings.top(), btnRankings.width(), BTN_HEIGHT);
			btnChanges.setRect(btnSupport.left(), btnSupport.bottom() + GAP, btnRankings.width(), BTN_HEIGHT);
			btnSettings.setRect(btnSupport.right() + 2, btnSupport.top(), btnRankings.width(), BTN_HEIGHT);
			btnAbout.setRect(btnSettings.left(), btnSettings.bottom() + GAP, btnRankings.width(), BTN_HEIGHT);
			btnNews.setRect(btnPlay.left(), btnAbout.bottom() + GAP, btnAbout.width() + 39, BTN_HEIGHT);
			btnErrors.setRect(btnNews.right() + 2, btnNews.top(), btnNews.width(), BTN_HEIGHT);
			seed.setRect(0, 0,40,20);

			align(btnNews);
		}
		else {
			seed.setRect(0, version.y-10,40,20);
			btnPlay.setRect(title.x, topRegion + GAP, title.width(), BTN_HEIGHT);
			align(btnPlay);
			btnRankings.setRect(btnPlay.left(), btnPlay.bottom()+ GAP, (btnPlay.width() / 2) - 1, BTN_HEIGHT);
			btnBadges.setRect(btnRankings.right() + 2, btnRankings.top(), btnRankings.width(), BTN_HEIGHT);
			btnSupport.setRect(btnRankings.left(), btnRankings.bottom()+ GAP, btnRankings.width(), BTN_HEIGHT);
			btnChanges.setRect(btnSupport.right() + 2, btnSupport.top(), btnSupport.width(), BTN_HEIGHT);
			btnSettings.setRect(btnSupport.left(), btnSupport.bottom()+GAP, btnRankings.width(), BTN_HEIGHT);
			btnAbout.setRect(btnSettings.right() + 2, btnSettings.top(), btnSettings.width(), BTN_HEIGHT);
			btnNews.setRect(btnPlay.left(), btnAbout.bottom() + GAP, btnAbout.width(), BTN_HEIGHT);
			btnErrors.setRect(btnNews.right() + 2, btnNews.top(), btnNews.width(), BTN_HEIGHT);
			align(btnNews);
		}

		Point p = SPDSettings.windowResolution();
		if ( p.x >= 640 && p.y >= 480) {
			EndButton btnExit = new EndButton();
			btnExit.setPos( w - btnExit.width(), 0 );
			add( btnExit );
		}

		ErrorsButton btnError = new  ErrorsButton();
		btnError.setPos( w-25, version.y-20 );
		add(btnError);

		SavesButton btnSaves = new SavesButton();
		btnSaves.setPos( btnError.left()-15, version.y-20 );
		add(btnSaves);

		Badges.loadGlobal();
		if (Badges.isUnlocked(Badges.Badge.VICTORY) && !SPDSettings.victoryNagged()) {
			SPDSettings.victoryNagged(true);
			add(new WndVictoryCongrats());
		}

		// 联机补丁：「联机」按钮并入「开始游戏」这一行——把「开始游戏」缩短出「联机」的宽度，
		// 两者合计仍占满原按钮组的整行宽度（右边界与下方各行对齐），不再向右溢出、显得突兀。
		StyledButton btnMp = new StyledButton(Chrome.Type.GREY_BUTTON_TR,
				Messages.get(TitleScene.class, "mp"), 8){
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade(MpLobbyScene.class);
			}
		};
		add(btnMp);
		// 宽度：目标 32（原 64 的一半）；文字确实放不下时适度加宽，最多 48
		float mpWidth = Math.min(48f, Math.max(32f, btnMp.reqWidth() + 10f));
		float rowRight = btnPlay.right();                    // 原按钮组这一行的右边界
		float playWidth = btnPlay.width() - mpWidth - 2f;    // 缩短量 = 联机按钮宽 + 2px 间隙
		if (playWidth < 40f) playWidth = 40f;                // 极端窄屏兜底，避免把开始按钮压没
		btnPlay.setRect(btnPlay.x, btnPlay.y, playWidth, btnPlay.height());
		btnMp.setRect(btnPlay.right() + 2f, btnPlay.top(), mpWidth, 20f);
		if (btnMp.right() > rowRight) {
			// 兜底：无论如何不超出原按钮组右边界（屏幕上也不会溢出）
			btnMp.setRect(rowRight - mpWidth, btnMp.top(), mpWidth, 20f);
		}

		fadeIn();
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
			if (Mp.get().isMultiplayerActive()) {
				ShatteredPixelDungeon.scene().addToFront(new WndMessage(
						Messages.get(Mp.class, "feature_locked")));
				return;
			}
			ShatteredPixelDungeon.switchNoFade(SeedFinderScene.class);
		}

		@Override
		protected boolean onLongClick() {
			if (Mp.get().isMultiplayerActive()) {
				ShatteredPixelDungeon.scene().addToFront(new WndMessage(
						Messages.get(Mp.class, "feature_locked")));
				return true;
			}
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
