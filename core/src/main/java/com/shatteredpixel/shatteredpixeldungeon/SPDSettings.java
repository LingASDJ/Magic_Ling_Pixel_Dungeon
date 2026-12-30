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

package com.shatteredpixel.shatteredpixeldungeon;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder.SeedFindLogScene;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.Constants;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameSettings;
import com.watabou.utils.Point;

import java.util.Locale;

public class SPDSettings extends GameSettings {


	//Texure System
	public static final String KEY_CUSTOM_TEXTURE = "custom_texture";

	public static String customTexturePack() {
		return getString(KEY_CUSTOM_TEXTURE, null);
	}

	public static void customTexturePack(String value) {
		put(KEY_CUSTOM_TEXTURE, value);
	}


	//Version info

	public static final String KEY_VERSION      = "version";

	public static void addPrayCount(){
		put(KEY_PRAYCOUNT,prayCount()+1);
	}

	public static int prayCount(){
		return getInt(KEY_PRAYCOUNT,0);
	}

	public static void resetPrayCount(){
		put(KEY_PRAYCOUNT,0);
	}

	public static void quickslots( int value ){
		put( KEY_QUICKSLOTS, value );
	}

	public static int quickslots(){
		return getInt( KEY_QUICKSLOTS, 4, Constants.MIN_QUICKSLOTS, Constants.MAX_QUICKSLOTS);
	}

	public static void level1boss(int value ){
		put( KEY_L3BOSS, value );
	}

	public static int level1boss(){
		return getInt( KEY_L3BOSS, 2, 1, 3);
	}

	public static void TimeLimit(boolean value) {
		put(KEY_TIME, value );
	}

	public static boolean TimeLimit() {
		return getBoolean(KEY_TIME, true);
	}

	public static void HiICE(boolean value) {
		put(KEY_ICE, value );
	}

	public static boolean HiICE() {
		return getBoolean(KEY_ICE, true);
	}

	public static void UPICE(boolean value) {
		put(KEY_UP_ICE, value );
	}

	public static boolean UPICE() {
		return getBoolean(KEY_UP_ICE, true);
	}


	private static final String DEBUG_REPORT  = "debug_report";
	public static boolean debugReport() {
		return getBoolean(DEBUG_REPORT,false);
	}

	public static boolean startPort(boolean value) {
		return getBoolean(START_PORT, value);
	}

	public static void version( int value)  {
		put( KEY_VERSION, value );
	}

	public static int version() {
		return getInt( KEY_VERSION, 0 );
	}

	//Graphics

	public static String heroName() {
		return !Badges.isUnlocked(Badges.Badge.BOSS_SLAIN_1) ? "" : GameSettings.getString("name", "", 20);
	}

	public static void heroName(String str) {
		GameSettings.put("name", str);
	}

	public static final String KEY_CUSTOM_SEED	= "custom_seed";

	public static final String KEY_FULLSCREEN	= "fullscreen";
	public static final String KEY_LANDSCAPE	= "landscape";
	public static final String KEY_POWER_SAVER 	= "power_saver";
	public static final String KEY_FIRE_BASE    = "fire_base";

	public static final String KEY_FIRE_BASE_RECORDS    = "fire_base_records";
	public static final String KEY_SCALE		= "scale";
	public static final String KEY_ZOOM			= "zoom";
	public static final String KEY_BRIGHTNESS	= "brightness";
	public static final String KEY_GRID 	    = "visual_grid";
	public static final String KEY_SPLASH_SCREEN= "splash_screen_2025";
	public static final String KEY_PRAYCOUNT = "pray_count";

	public static final String KEY_TIMEOUT= "timeout";

	private static final String START_PORT  = "start_report";

	//瀑布系统
	public static void splashScreen( int value ) {
		put( KEY_SPLASH_SCREEN, value );
	}

	public static int splashScreen() {
		return getInt( KEY_SPLASH_SCREEN, 1 );
	}

	public static void timeOutSeed( int value ) {
		put( KEY_TIMEOUT, value );
	}

	public static int  timeOutSeed() {
		return getInt( KEY_TIMEOUT, 4 );
	}

	public static void customSeed( String value ){
		put( KEY_CUSTOM_SEED, value );
	}

	public static String customSeed() {
		return getString( KEY_CUSTOM_SEED, "", 20);
	}

	private static final String KEY_TIME = "fps";

	private static final String KEY_ICE = "hice";

	private static final String KEY_UP_ICE = "iceupdate_60";

	private static final String KEY_DARK	= "dark_ui";

	private static final String KEY_CUSTOM_BANNER	= "custom_banner";

	private static final String KEY_BSC_TEXT	= "custom_bsc_text";

	private static final String KEY_HDPS	= "hd_ps";

	private static final String KEY_SKIN	= "skin_ui";

	private static final String KEY_PAGE	= "page_ui";

	private static final String HelpSettings	= "helpsettings";


	private static final String ATBSettings	= "ATBsettings";

	private static final String V1TOOL = "v1tool";

	private static final String KEY_SMALLLEAF = "SMALLLEAF_ALR";
	private static final String KEY_SMALLLEAF_HC = "SMALLLEAF_ALC";

	private static final String KEY_DRAGON = "DRAGON";

	private static final String KEY_KILLADF = "DWAXF";
	private static final String KEY_VISUAL_BUDDLE = "visual_buddle";
	private static final String KEY_FAYINA = "FAYINA";

	private static final String KEY_CAT = "CATS";

	private static final String KEY_LEGEND_WEAPON_KILLS = "legend_weapon_kills_";

	public static int legendaryWeaponKills(Class<?> weaponClass) {
		return getInt(KEY_LEGEND_WEAPON_KILLS + weaponClass.getName(), 0);
	}

	public static void addLegendaryWeaponKill(Class<?> weaponClass) {
		String key = KEY_LEGEND_WEAPON_KILLS + weaponClass.getName();
		put(key, getInt(key, 0) + 1);
	}

	public static void fullscreen( boolean value ) {
		put( KEY_FULLSCREEN, value );

		ShatteredPixelDungeon.updateSystemUI();
	}

	public static boolean fullscreen() {
		return getBoolean( KEY_FULLSCREEN, DeviceCompat.isDesktop() );
	}

	public static void landscape( boolean value ){
		put( KEY_LANDSCAPE, value );
		((ShatteredPixelDungeon)ShatteredPixelDungeon.instance).updateDisplaySize();
	}

	//can return null because we need to directly handle the case of landscape not being set
	// as there are different defaults for different devices
	public static Boolean landscape(){
		if (contains(KEY_LANDSCAPE)){
			return getBoolean(KEY_LANDSCAPE, false);
		} else {
			return null;
		}
	}

	public static void powerSaver( boolean value ){
		put( KEY_POWER_SAVER, value );
		((ShatteredPixelDungeon)ShatteredPixelDungeon.instance).updateDisplaySize();
	}

	public static boolean powerSaver(){
		return getBoolean( KEY_POWER_SAVER, false );
	}

	public static void firebase( boolean value ){
		put( KEY_FIRE_BASE, value );
		((ShatteredPixelDungeon)ShatteredPixelDungeon.instance).updateDisplaySize();
	}

	public static boolean firebase(){
		return getBoolean( KEY_FIRE_BASE, false );
	}

	public static void firebaseRecords( boolean value ){
		put( KEY_FIRE_BASE_RECORDS, value );
		((ShatteredPixelDungeon)ShatteredPixelDungeon.instance).updateDisplaySize();
	}

	public static boolean firebaseRecords(){
		return getBoolean( KEY_FIRE_BASE_RECORDS, false );
	}


	public static void scale( int value ) {
		put( KEY_SCALE, value );
	}

	public static int scale() {
		return getInt( KEY_SCALE, 0 );
	}

	public static void zoom( int value ) {
		put( KEY_ZOOM, value );
	}

	public static int zoom() {
		return getInt( KEY_ZOOM, 0 );
	}

	public static void brightness( int value ) {
		put( KEY_BRIGHTNESS, value );
		GameScene.updateFog();
	}

	public static int brightness() {
		return getInt( KEY_BRIGHTNESS, 0, -1, 1 );
	}

	public static void visualGrid( int value ){
		put( KEY_GRID, value );
		GameScene.updateMap();
	}

	public static int visualGrid() {
		return getInt( KEY_GRID, 0, -1, 2 );
	}

	//Interface

	public static final String KEY_VIBRATION    = "vibration";

	public static final String KEY_ONE_CONDUCT = "one_conduct";
	public static final String KEY_TWO_CONDUCT = "two_conduct";

	public static final String KEY_UI_SIZE = "full_ui";
	public static final String KEY_QUICKSLOTS = "quickslots";
	public static final String KEY_L3BOSS = "bossl3";
	public static final String KEY_FLIPTOOLBAR = "flipped_ui";
	public static final String KEY_FLIPTAGS = "flip_tags";
	public static final String KEY_BARMODE = "toolbar_mode";

	public static final String KEY_CAMERA_FOLLOW = "camera_follow";
	public static final String KEY_SCREEN_SHAKE = "screen_shake";

	//0 = mobile, 1 = mixed (large without inventory in main UI), 2 = large
	public static final String KEY_LAST_DAILY = "last_daily";
	public static final String KEY_SUPPORT_NAGGED = "support_nagged";
	public static final String KEY_CONTROLLER_SENS = "controller_sens";
	public static final String KEY_MOVE_SENS = "move_sens";

	public static final String KEY_ICECOIN = "iceGoldMagic2";

	public static final String KEY_UNLOCKITEM = "forever_unlock_item";

	public static final String KEY_CURRENTHEROSKIN = "current_hero_skin";

	public static final String KEY_BOSS_WEAPON_COUNT1 = "boss_weapon_count1";


	public static void vibration(boolean value){
		put(KEY_VIBRATION, value);
	}

	public static boolean vibration(){
		return getBoolean(KEY_VIBRATION, true);
	}

	public static void cameraFollow(int value) {
		put(KEY_CAMERA_FOLLOW, value);
	}

	public static int cameraFollow() {
		return getInt(KEY_CAMERA_FOLLOW, 4, 1, 4);
	}

	public static void flipToolbar( boolean value) {
		put(KEY_FLIPTOOLBAR, value );
	}

	public static boolean flipToolbar(){ return getBoolean(KEY_FLIPTOOLBAR, false); }

	public static void flipTags( boolean value) {
		put(KEY_FLIPTAGS, value );
	}

	public static boolean flipTags(){ return getBoolean(KEY_FLIPTAGS, false); }

	public static void toolbarMode( String value ) {
		put( KEY_BARMODE, value );
	}

	public static String toolbarMode() {
		return getString(KEY_BARMODE, PixelScene.landscape() ? "GROUP" : "SPLIT");
	}

	//Game State

	public static final String KEY_LAST_CLASS	= "last_class";
	public static final String KEY_CHALLENGES	= "challenges";

	public static final String KEY_FOUND_DEPTH	= "foundepth";

	public static final String KEY_DLC	= "dlc";
	public static final String KEY_DIFFICULTY	= "difficulty";

	public static final String KEY_INTRO		= "intro";

	public static final String KEY_HIDESCREEN		= "hidescreen";

	public static void screenShake(int value) {
		put(KEY_SCREEN_SHAKE, value);
	}

	public static int screenShake() {
		return getInt(KEY_SCREEN_SHAKE, 2, 0, 4);
	}


	public static final String KEY_YEARSSELECT = "years_select";
	public static void YearsSelect(int value) {
		put(KEY_YEARSSELECT, value);
	}

	public static int YearsSelect() {
		return getInt(KEY_YEARSSELECT, 5, 2, 5);
	}

	public static void interfaceSize(int value) {
		put(KEY_UI_SIZE, value);
	}

	public static int interfaceSize() {
		int size = getInt(KEY_UI_SIZE, DeviceCompat.isDesktop() ? 2 : 0);
		if (size > 0) {
			//force mobile UI if there is not enough space for full UI
			float wMin = Game.width / PixelScene.MIN_WIDTH_FULL;
			float hMin = Game.height / PixelScene.MIN_HEIGHT_FULL;
			if (Math.min(wMin, hMin) < 2*Game.density){
				size = 0;
			}
		}
		return size;
	}

	public static void intro( boolean value ) {
		put( KEY_INTRO, value );
	}

	public static boolean intro() {
		return getBoolean(KEY_INTRO, true);
	}

	public static void HideScreen( boolean value ) {
		put( KEY_HIDESCREEN, false );
	}

	public static boolean HideScreen() {
		return false;
	}

	public static void lastClass(int value) {
		put(KEY_LAST_CLASS, value);
	}

	public static int lastClass() {
		return getInt(KEY_LAST_CLASS, 0, 0, 3);
	}

	public static void challenges(int value) {
		put(KEY_CHALLENGES, value);
	}

	public static int challenges() {
		return getInt(KEY_CHALLENGES, 0, 0, Challenges.MAX_VALUE);
	}

	public static void lastDaily(long value) {
		put(KEY_LAST_DAILY, value);
	}

	public static long lastDaily() {
		return getLong(KEY_LAST_DAILY, 0);
	}

	//DLC SYSTEM
	public static void dlc(Conducts.ConductStorage value) {
		put(KEY_DLC, value);
	}

	public static void difficulty(Difficulty.HardStorage value ) {
		cut( KEY_DIFFICULTY, value);
	}

	private static final String BUNDLABLE="b";

	public static <T extends Bundlable> T getBundlable(String key, T defValue){
		try {
			Bundle b = Bundle.fromString(getString(key,""));
			return (T)b.get(BUNDLABLE);
		} catch (Exception e) {
			return defValue;
		}
	}

	private static final String CUNDLABLE="c";

	public static <T extends Bundlable> T getCundlable(String key, T defValue){
		try {
			Bundle b = Bundle.fromString(getString(key,""));
			return (T)b.get(CUNDLABLE);
		} catch (Exception e) {
			return defValue;
		}
	}
	public static void put( String key, Bundlable value ) {
		Bundle b = new Bundle();
		b.put(BUNDLABLE,value);
		put(key,b.toString());
	}

	public static void cut( String key, Bundlable value ) {
		Bundle b = new Bundle();
		b.put(CUNDLABLE,value);
		put(key,b.toString());
	}

	public static boolean twoConduct() {return getBoolean(KEY_TWO_CONDUCT, true);}

	public static boolean oneConduct() {return getBoolean(KEY_ONE_CONDUCT, true);}

	public static void supportNagged( boolean value ) {
		put( KEY_SUPPORT_NAGGED, value );
	}

	public static boolean supportNagged() {
		return getBoolean(KEY_SUPPORT_NAGGED, false);
	}

	//Audio

	public static final String KEY_MUSIC		= "music";
	public static final String KEY_MUSIC_VOL    = "music_vol";
	public static final String KEY_SOUND_FX		= "soundfx";
	public static final String KEY_SFX_VOL      = "sfx_vol";
	public static final String KEY_IGNORE_SILENT= "ignore_silent";

	public static final String KEY_MUSIC_BG     = "music_bg";
	public static void playMusicInBackground( boolean value ){
		put( KEY_MUSIC_BG, value);
	}

	public static boolean playMusicInBackground(){
		return getBoolean( KEY_MUSIC_BG, true);
	}

	public static void music( boolean value ) {
		Music.INSTANCE.enable( value );
		put( KEY_MUSIC, value );
	}

	public static boolean music() {
		return getBoolean( KEY_MUSIC, true );
	}

	public static void musicVol( int value ){
		Music.INSTANCE.volume(value*value/100f);
		put( KEY_MUSIC_VOL, value );
	}

	public static int musicVol(){
		return getInt( KEY_MUSIC_VOL, 10, 0, 10 );
	}

	public static void soundFx( boolean value ) {
		Sample.INSTANCE.enable( value );
		put( KEY_SOUND_FX, value );
	}

	public static boolean soundFx() {
		return getBoolean( KEY_SOUND_FX, true );
	}

	public static void SFXVol( int value ) {
		Sample.INSTANCE.volume(value*value/100f);
		put( KEY_SFX_VOL, value );
	}

	public static int SFXVol() {
		return getInt( KEY_SFX_VOL, 10, 0, 10 );
	}

	public static void ignoreSilentMode( boolean value ){
		put( KEY_IGNORE_SILENT, value);
		Game.platform.setHonorSilentSwitch(!value);
	}

	public static boolean ignoreSilentMode(){
		return getBoolean( KEY_IGNORE_SILENT, false);
	}

	//Languages and Font

	public static final String KEY_LANG         = "language";
	public static final String KEY_SYSTEMFONT	= "system_font";

	public static void language(Languages lang) {
		put( KEY_LANG, lang.code());
	}

	public static Languages language() {
		String code = getString(KEY_LANG, null);
		if (code == null){
			return Languages.matchLocale(Locale.getDefault());
		} else {
			return Languages.matchCode(code);
		}
	}

	public static void systemFont(boolean value){
		put(KEY_SYSTEMFONT, value);
	}

	public static boolean systemFont(){
		return getBoolean(KEY_SYSTEMFONT,
				(language() == Languages.CHINESE || language() == Languages.JAPANESE));
	}

	//Connectivity

	public static final String KEY_NEWS     = "news";
	public static final String KEY_UPDATES	= "updates";
	public static final String KEY_BETAS	= "betas";
	public static final String KEY_WIFI     = "wifi";
	/** 多人聊天气泡：是否在局内左上角联机日志显示聊天内容。 */
	public static final String KEY_MP_CHAT_BUBBLE = "mp_chat_bubble";

	public static final String KEY_NEWS_LAST_READ = "news_last_read";

	public static final String KEY_UPDATE_LAST_READ = "news_update_read";

	public static final String KEY_NEWS_TICKER_SEEN = "news_ticker_seen";

	public static void news(boolean value){
		put(KEY_NEWS, value);
	}

	public static boolean news(){
		return getBoolean(KEY_NEWS, true);
	}

	public static void updates(boolean value){
		put(KEY_UPDATES, value);
	}

	public static boolean updates(){
		return getBoolean(KEY_UPDATES, true);
	}

	public static void betas(boolean value){
		put(KEY_BETAS, value);
	}

	public static boolean betas(){
		return getBoolean(KEY_BETAS, Game.version.contains("BETA") || Game.version.contains("RC"));
	}

	public static void WiFi(boolean value){
		put(KEY_WIFI, value);
	}

	public static boolean WiFi(){
		return getBoolean(KEY_WIFI, true);
	}

	/** 是否在局内左上角联机日志中显示聊天内容。 */
	public static void mpChatBubble(boolean value){
		put(KEY_MP_CHAT_BUBBLE, value);
	}

	/** 是否在局内左上角联机日志中显示聊天内容（默认开启）。 */
	public static boolean mpChatBubble(){
		return getBoolean(KEY_MP_CHAT_BUBBLE, true);
	}

	/** 上一次加入/创建的房间号（用于重进上次房间预填）。 */
	public static void mpLastRoomCode(String code){
		put("mp_last_room_code", code == null ? "" : code);
	}

	public static String mpLastRoomCode(){
		return getString("mp_last_room_code", "");
	}

	/** 上一次房间密码（仅本机保存，用于重进预填）。 */
	public static void mpLastRoomPassword(String password){
		put("mp_last_room_password", password == null ? "" : password);
	}

	public static String mpLastRoomPassword(){
		return getString("mp_last_room_password", "");
	}

	public static void updatenewsLastRead(long updatelastRead){
		put(KEY_UPDATE_LAST_READ, updatelastRead);
	}

	public static long updatenewsLastRead(){
		return getLong(KEY_UPDATE_LAST_READ, 0);
	}

	public static void newsLastRead(long lastRead){
		put(KEY_NEWS_LAST_READ, lastRead);
	}

	public static long newsLastRead(){
		return getLong(KEY_NEWS_LAST_READ, 0);
	}

	/** 已经滚动展示过的 runNews 新闻标识（逗号分隔）。 */
	public static String newsTickerSeen(){
		return getString(KEY_NEWS_TICKER_SEEN, "");
	}

	public static void newsTickerSeen(String seen){
		put(KEY_NEWS_TICKER_SEEN, seen == null ? "" : seen);
	}

	//Window management (desktop only atm)

	public static final String KEY_WINDOW_WIDTH     = "window_width";
	public static final String KEY_WINDOW_HEIGHT    = "window_height";
	public static final String KEY_WINDOW_MAXIMIZED = "window_maximized";

	public static void windowResolution( Point p ){
		put(KEY_WINDOW_WIDTH, p.x);
		put(KEY_WINDOW_HEIGHT, p.y);
	}

	public static Point windowResolution(){
		return new Point(
				getInt( KEY_WINDOW_WIDTH, 800, 720, Integer.MAX_VALUE ),
				getInt( KEY_WINDOW_HEIGHT, 600, 400, Integer.MAX_VALUE )
		);
	}

	public static void windowMaximized( boolean value ){
		put( KEY_WINDOW_MAXIMIZED, value );
	}

	public static boolean windowMaximized(){
		return getBoolean( KEY_WINDOW_MAXIMIZED, false );
	}

	// 垂直同步（桌面端 / 安卓端）：开启后渲染与显示器刷新率同步，减少画面撕裂与细节像素抖动；可在 设置 → 显示设置 中开关
	public static final String KEY_VSYNC = "vsync";

	public static void vsync( boolean value ){
		put( KEY_VSYNC, value );
		// 桌面端由 LWJGL3 直接生效；安卓端 libGDX 的 AndroidGraphics.setVSync 是空实现，
		// 由 AndroidLauncher 中自定义的 AndroidGraphics 通过 EGL swap interval 实现
		if ((DeviceCompat.isDesktop() || DeviceCompat.isAndroid()) && Gdx.graphics != null){
			Gdx.graphics.setVSync( value );
		}
	}

	public static boolean vsync(){
		return getBoolean( KEY_VSYNC, true );
	}

	public static void ClassUI(boolean value) {
		put( KEY_DARK, value );
	}

	public static boolean ClassUI() {
		return getBoolean(KEY_DARK, false);
	}

	public static void isCustomBanner(boolean value) {
		put( KEY_CUSTOM_BANNER, value );
	}

	public static boolean isCustomBanner() {
		return getBoolean(KEY_CUSTOM_BANNER, false);
	}

	public static void CustomBanner_Text(String value) {
		put(KEY_BSC_TEXT, value);
	}

	public static String CustomBanner_Text() {
		return getString(KEY_BSC_TEXT, Messages.get(GameRules.class,"initial_value"));
	}

	public static void UPos(boolean value) {
		put( KEY_HDPS, value );
	}

	public static boolean UPos() {
		return getBoolean(KEY_HDPS, false);
	}

	public static void HelpSettings(boolean value) {
		put( HelpSettings, value );
	}

	public static boolean HelpSettings() {
		return getBoolean(HelpSettings, false);
	}

	public static void ATBSettings(boolean value) {
		put( ATBSettings, value );
	}

	public static boolean ATBSettings() {
		return getBoolean(ATBSettings, false);
	}

	public static boolean V2IconDamage() {
		return getBoolean(KEY_SKIN, true);
	}

	public static void V2IconDamage(boolean value) {
		put( KEY_SKIN, value );
	}

	public static boolean ClassPage() {
		return getBoolean(KEY_PAGE, false);
	}

	public static Conducts.ConductStorage dlc() {
		return getBundlable(KEY_DLC, new Conducts.ConductStorage());
	}

	//HARD SYSTEM
	public static Difficulty.HardStorage difficulty() {
		return getCundlable(KEY_DIFFICULTY, new Difficulty.HardStorage());
	}

	/**
	 * 保存“新游戏规则”快照（挑战/DLC/难度/自定义种子）。
	 *
	 * <p>联机房间、重生、访客世界等临时对局规则不得永久写入本机设置；
	 * 需要借用 SPDSettings 的 UI 流程时，先用本方法快照，结束后
	 * {@link #restoreGameRules(Bundle)} 恢复。</p>
	 */
	public static Bundle saveGameRules() {
		Bundle b = new Bundle();
		b.put("challenges", challenges());
		b.put("dlc", dlc());
		b.put("difficulty", difficulty());
		b.put("customSeed", customSeed());
		return b;
	}

	/** 恢复 {@link #saveGameRules()} 保存的新游戏规则快照。 */
	public static void restoreGameRules(Bundle b) {
		if (b == null) return;
		challenges(b.getInt("challenges"));
		Conducts.ConductStorage d = (Conducts.ConductStorage) b.get("dlc");
		if (d != null) dlc(d);
		Difficulty.HardStorage h = (Difficulty.HardStorage) b.get("difficulty");
		if (h != null) difficulty(h);
		customSeed(b.getString("customSeed"));
	}

	public static void ClassPage(boolean value) {
		put(KEY_PAGE, value);
	}


	//Input

	public static boolean quickSwapper() {
		return getBoolean(V1TOOL, false);
	}

	public static void quickSwapper(boolean value) {
		put(V1TOOL, value);
	}

	public static void controllerPointerSensitivity(int value) {
		put(KEY_CONTROLLER_SENS, value);
	}

	public static int controllerPointerSensitivity() {
		return getInt(KEY_CONTROLLER_SENS, 5, 1, 10);
	}

	public static void movementHoldSensitivity(int value) {
		put(KEY_MOVE_SENS, value);
	}

	public static int movementHoldSensitivity() {
		return getInt(KEY_MOVE_SENS, 3, 0, 4);
	}

	public static void Cheating(boolean value) {
		put("cheatingfuck", value);
	}

	public static boolean Cheating() {
		return getBoolean("cheatingfuck", false);
	}



	public static void WT3(boolean value) {
		put("WT3", value);
	}

	public static boolean WT3() {
		return getBoolean("WT3", false);
	}


	//永久货币逻辑
	public static void iceCoin(int value) {
		int currentCoin = iceCoin();
		int newCoin = currentCoin + value;
		put(KEY_ICECOIN, newCoin);
	}

	public static void iceTestCoin(int value) {
		put(KEY_ICECOIN, value);
	}

	public static void iceDownCoin(int value) {
		int currentCoin = iceCoin();
		int newCoin = currentCoin - value;
		put(KEY_ICECOIN, newCoin);
	}

	public static int iceCoin(){
		return getInt( KEY_ICECOIN, 0);
	}

	// 1. 更新默认值，增加第 6 个英雄的数据 (0;0;0;0;0;0)
	public static String getSkin(){
		// 注意：这里建议不要以分号结尾，避免 split 的陷阱，或者配合 split(";", -1) 使用
		// 这里改为 6 个 0，对应 6 个英雄
		return getString( KEY_CURRENTHEROSKIN, "0;0;0;0;0;0");
	}

	// 2. 修复获取皮肤的逻辑，增加安全检查
	public static int getHeroSkin(int hero){
		String[] itemArray = getSkin().split( ";", -1 ); // 使用 -1 防止末尾空字符串丢失

		// 安全检查：如果索引越界（旧存档数据不足），返回默认皮肤 0
		if (hero < 0 || hero >= itemArray.length) {
			return 0;
		}

		try {
			return Integer.parseInt(itemArray[hero]);
		} catch (NumberFormatException e) {
			return 0; // 防止数据损坏导致解析失败
		}
	}

	// 3. 重写设置皮肤的逻辑，不再使用字符位置计算，而是使用数组操作
	public static void setHeroSkin(int hero, int skinIndex) {
		String[] currentSkins = getSkin().split(";", -1);

		// 动态扩容：如果当前数组长度不够（例如旧存档只有5个，现在要设置第6个），扩容数组
		if (hero >= currentSkins.length) {
			String[] newArray = new String[hero + 1];
			System.arraycopy(currentSkins, 0, newArray, 0, currentSkins.length);
			// 将新增的位置填充为默认值 "0"
			for (int i = currentSkins.length; i < newArray.length; i++) {
				newArray[i] = "0";
			}
			currentSkins = newArray;
		}

		// 更新指定英雄的皮肤
		currentSkins[hero] = String.valueOf(skinIndex);

		// 重新组合成字符串
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < currentSkins.length; i++) {
			sb.append(currentSkins[i]);
			if (i < currentSkins.length - 1) {
				sb.append(";");
			}
		}

		put(KEY_CURRENTHEROSKIN, sb.toString());
	}


	//TODO: 使用新接口替换物品解锁的旧方法
	/*
	 * @Breif 永久解锁物品，允许批量解锁，以","作为元素分隔符,";"作为物品分隔符
	 * 输入格式为String itemName1,boolean allowMulti1,int itemLimit1;String itemName2,boolean allowMulti2,int itemLimit2;...
	 * @Pramas String
	 * @NativeName: unlockItem
	 * @NativeFunction: void unlockItem(String)
	 */
	public static void unlockItem( String itemName ){
		String[] itemArray = itemName.split( ";" );
		StringBuilder items = new StringBuilder( unlockItem() );

		for( String item : itemArray) {
			String[] tempItem = item.split( "," );
			if( !isItemUnlock( tempItem[0] ) ){
				switch( tempItem.length ){
					case 1:
						items.append( item ).append( ",false,1;" );
						break;
					case 2:
						if( tempItem[1].matches( "\\d+" ) ){
							items.append( tempItem[0] ).append( ",false," ).append( tempItem[1] ).append( ";" );
						}else if( tempItem[1].equals( "true" ) || tempItem[1].equals( "false" ) ){
							items.append( item ).append( ",1;" );
						}else {
							continue;
						}
						break;
					case 3:
						items.append( item ).append( ";" );
						break;
				}
			}
		}

		put( KEY_UNLOCKITEM, items.toString() );
	}

	/*
	 * @Breif 永久解锁物品，第一个参数为itemName，即物品的名称；第二个参数为allowMulti，即是否允许多持该物品
	 * @Pramas String,boolean
	 * @NativeName: unlockItem
	 * @NativeFunction: void unlockItem(String,boolean)
	 */
	public static void unlockItem( String itemName, boolean allowMulti ){
		if( !isItemUnlock( itemName ) ){
			StringBuilder items = new StringBuilder( unlockItem() );
			items.append( itemName ).append( "," );
			items.append( allowMulti ).append( ",1;" );
			put( KEY_UNLOCKITEM, items.toString() );
		}
	}

	/*
	 * @Breif 永久解锁物品，第一个参数为itemName，即物品的名称；第二个参数为allowMulti，即是否允许多持该物品；第三个参数为limit，即持有该物品的上限
	 * @Pramas String,boolean,int
	 * @NativeName: unlockItem
	 * @NativeFunction: void unlockItem(String,boolean,int)
	 */
	public static void unlockItem( String itemName, boolean allowMulti, int limit ){
		if( !isItemUnlock( itemName ) ){
			StringBuilder items = new StringBuilder( unlockItem() );
			items.append( itemName ).append( "," );
			items.append( allowMulti ).append( "," );
			items.append( limit ).append( ";" );
			put( KEY_UNLOCKITEM, items.toString() );
		}
	}

	/*
	 * @Breif 获取已解锁的物品列表，以","作为元素分隔符,";"作为物品分隔符
	 * 输出格式为String itemName1,boolean allowMulti1,int itemLimit1;String itemName2,boolean allowMulti2,int itemLimit2;...
	 * @Pramas
	 * @NativeName: unlockItem
	 * @NativeFunction: String unlockItem()
	 */
	public static String unlockItem(){ return getString( KEY_UNLOCKITEM, ""); }

	/*
	 * @Breif 返回目标物品是否已经解锁
	 * @Pramas String
	 * @NativeName: isItemUnlock
	 * @NativeFunction: Boolean isItemUnlock(String)
	 */
	public static Boolean isItemUnlock( String itemName ){ return unlockItem().indexOf( itemName ) != -1; }

	/*
	 * @Breif 返回目标物品是否允许多持
	 * @Pramas String
	 * @NativeName: isUnlockItemAllowMulti
	 * @NativeFunction: Boolean isUnlockItemAllowMulti(String)
	 */
	public static Boolean isUnlockItemAllowMulti( String itemName ){
		if( !isItemUnlock( itemName ) ){
			return false;
		}

		String[] items = unlockItem().split( ";" );
		for( String item : items ){
			if( item.indexOf( itemName ) != -1 ){
				return Boolean.parseBoolean( item.split( "," )[1] );
			}
		}

		return false;
	}

	/*
	 * @Breif 返回目标物品的持有上限
	 * @Pramas int
	 * @NativeName: getUnlockItemLimit
	 * @NativeFunction: int getUnlockItemLimit(String)
	 */
	public static int getUnlockItemLimit( String itemName ){
		if( !isItemUnlock( itemName ) ){
			return -1;
		}

		String[] items = unlockItem().split( ";" );
		for( String item : items ){
			if( item.indexOf( itemName ) != -1 ){
				return Integer.parseInt( item.split( ",")[2] );
			}
		}

		return -1;
	}


	/*
	 * @Breif 将已解锁物品移除，允许同时移除多个物品
	 * @Pramas String
	 * @NativeName: removeUnlockItem
	 * @NativeFunction: void removeUnlockItem(String)
	 */
	public static void removeUnlockItem( String itemName ){
		String[] itemArray = itemName.split( ";" );
		StringBuilder items = new StringBuilder( unlockItem() );

		int index;
		for( String target : itemArray ) {
			if ( ( index = items.indexOf( target ) ) != -1 ) {
				items.delete( index, index + items.indexOf( ";", index ) + 1 );
			}
		}

		put( KEY_UNLOCKITEM, items.toString() );
	}

	//首次给予钴币 斗地主 常规
	public static void SmallLeafGetCoin(boolean value) {
		put(KEY_SMALLLEAF, value );
	}

	public static boolean SmallLeafGetCoin() {
		return getBoolean(KEY_SMALLLEAF, false);
	}

	//首次给予钴币 斗地主 高挑
	public static void SmallLeafHCGetCoin(boolean value) {
		put(KEY_SMALLLEAF_HC, value );
	}

	public static boolean SmallLeafHCGetCoin() {
		return getBoolean(KEY_SMALLLEAF_HC, false);
	}


	//首次击败火龙
	public static void KillDragon(boolean value) {
		put(KEY_DRAGON, value );
	}

	public static boolean KillDragon() {
		return getBoolean(KEY_DRAGON, false);
	}

	//法伊娜春节剧情
	public static void FayiNaBerry(boolean value) {
		put(KEY_FAYINA, value );
	}

	public static boolean FayiNaBerry() {
		return getBoolean(KEY_FAYINA, false);
	}

	public static void CatSee(boolean value) {
		put(KEY_CAT, value );
	}

	public static boolean CatSee() {
		return getBoolean(KEY_CAT, false);
	}


	//首次击败将军
	public static void KillDwarf(boolean value) {
		put(KEY_KILLADF, value );
	}

	public static boolean KillDwarf() {
		return getBoolean(KEY_KILLADF, false);
	}


	//查找深度
	public static void FoundDepth(int value) {
		put(KEY_FOUND_DEPTH, value);
	}

	public static int FoundDepth() {
		return getInt(KEY_FOUND_DEPTH, 0, 0, 30);
	}

	public static void BossWeaponCount1(int value) {
		put(KEY_BOSS_WEAPON_COUNT1, value);
	}

	public static int BossWeaponCount1(){
		return getInt( KEY_BOSS_WEAPON_COUNT1, 0);
	}

	public static void visualBuddle(boolean value) {
		put(KEY_VISUAL_BUDDLE, value);
	}

	public static boolean visualBuddle() {
		return getBoolean(KEY_VISUAL_BUDDLE, true);
	}

	//Seedfinder

	public static final String KEY_FLOORS	= "number_of_floors";
	public static final String KEY_PLUSSEACH = "use_rooms";
	public static final String KEY_IGNOREBLACKLIST	= "ignore_blacklist";

	public static final String KEY_BRANCHRECORD	= "logging_branchrecord";
	public static final String KEY_LOGEQUIPMENT	= "logging_option_equipment";
	public static final String KEY_LOGSCROLLS	= "logging_option_scrolls";
	public static final String KEY_LOGPOTIONS= "logging_option_potions";
	public static final String KEY_LOGRINGS	= "logging_option_rings";
	public static final String KEY_LOGWANDS= "logging_option_wands";
	public static final String KEY_LOGARTIFACTS	= "logging_option_artifacts";
	public static final String KEY_LOGMISC= "logging_option_other";

	public static final String KEY_SEEDITEMS_TEXT= "remember_seeditems_text";
	public static final String KEY_SEEDINPUT_TEXT= "remember_seedinput_text";
	public static final String KEY_CONDITION= "seedfinder_condition";

	public static void seedfinderFloors( int value ) {
		put( KEY_FLOORS, value );
	}

	public static int seedfinderFloors() {
		return getInt( KEY_FLOORS, 8, 1, 30 );
	}

	public static void seeditemsText(String value) {
		put(KEY_SEEDITEMS_TEXT, value);
	}

	public static String seeditemsText() {
		return getString(KEY_SEEDITEMS_TEXT, Messages.get(SeedFindLogScene.class,"initial_value",seedfinderFloors()));
	}

	public static void seedinputText(String value) {
		put(KEY_SEEDINPUT_TEXT, value);
	}

	public static String seedinputText() {
		return getString(KEY_SEEDINPUT_TEXT, "");
	}

	public static void seedfinderConditionANY(boolean value) {
		put(KEY_CONDITION, value);
	}

	public static boolean seedfinderConditionANY() {
		return getBoolean(KEY_CONDITION, false);
	}

	public static void PlusSearch( boolean value ) {
		put(KEY_PLUSSEACH, value );
	}

	public static boolean PlusSearch() {
		return getBoolean(KEY_PLUSSEACH, false );
	}

	public static final String KEY_PLUSTR = "plussearchts";

	public static void PlusThread( int value ){
		put( KEY_PLUSTR, value);
	}
	public static int PlusThread(){
		return getInt(KEY_PLUSTR, 1 );
	}

	public static void ignoreBlacklist( boolean value ) {
		put( KEY_IGNOREBLACKLIST, value );
	}

	public static boolean ignoreBlacklist() {
		return getBoolean( KEY_IGNOREBLACKLIST, false );
	}

	public static void logBranch( boolean value ) {
		put( KEY_BRANCHRECORD, value );
	}

	public static boolean logBranch() {
		return getBoolean( KEY_BRANCHRECORD, false );
	}

	public static void logEquipment( boolean value ) {
		put( KEY_LOGEQUIPMENT, value );
	}

	public static boolean logEquipment() {
		return getBoolean( KEY_LOGEQUIPMENT, true );
	}

	public static void logScrolls( boolean value ) {
		put( KEY_LOGSCROLLS, value );
	}

	public static boolean logScrolls() {
		return getBoolean( KEY_LOGSCROLLS, true );
	}
	public static void logPotions( boolean value ) {
		put( KEY_LOGPOTIONS, value );
	}

	public static boolean logPotions() {
		return getBoolean( KEY_LOGPOTIONS, true );
	}
	public static void logRings( boolean value ) {
		put( KEY_LOGRINGS, value );
	}

	public static boolean logRings() {
		return getBoolean( KEY_LOGRINGS, true );
	}
	public static void logWands( boolean value ) {
		put( KEY_LOGWANDS, value );
	}

	public static boolean logWands() {
		return getBoolean( KEY_LOGWANDS, true );
	}
	public static void logArtifacts( boolean value ) {
		put( KEY_LOGARTIFACTS, value );
	}

	public static boolean logArtifacts() {
		return getBoolean( KEY_LOGARTIFACTS, true );
	}
	public static void logMisc( boolean value ) {
		put( KEY_LOGMISC, value );
	}

	public static boolean logMisc() {
		return getBoolean( KEY_LOGMISC, false );
	}

	public static final String KEY_VICTORY_NAGGED= "victory_nagged";

	public static void victoryNagged( boolean value ) {
		put( KEY_VICTORY_NAGGED, value );
	}

	public static boolean victoryNagged() {
		return getBoolean(KEY_VICTORY_NAGGED, false);
	}

	public static final String KEY_FULLSCREEN_MONITOR = "fullscreen_monitor";

	public static void fulLScreenMonitor( int value ){
		put( KEY_FULLSCREEN_MONITOR, value);
	}

	public static int fulLScreenMonitor(){
		return getInt( KEY_FULLSCREEN_MONITOR, 0 );
	}

	public static final String KEY_GIFT_DATA = "gift_data";

	//保存礼物数据
	public static void saveGift( String[] target ){
		put( KEY_GIFT_DATA, target );
	}

	//查询礼物是否存在
	public static boolean queryGiftExist( String target ){
		String[] keyArrays = getAllStringArray( KEY_GIFT_DATA );
		for( String keyArray : keyArrays ){
			if( keyArray.split(",")[0].equals( target ) )
				return true;
		}

		return false;
	}

	//查询礼物数组元素
	public static String queryGiftPart( String target, int index ){
		return getArrayElement( KEY_GIFT_DATA, target, index );
	}

	//修改礼物数组元素
	public static void modifyGiftPart( String target, int index ,String value){
		modifyArrayElement( KEY_GIFT_DATA, target, index, value ) ;
	}

	//清理过期礼物数组
	public static void deleteOutdatedGift(){
		String[] keyArrays = getAllStringArray( KEY_GIFT_DATA );
		StringBuilder outdatedKeys = new StringBuilder();

		long currentTime = System.currentTimeMillis() / 1000;
		long expirationDate = 0;

		for( String keyArray : keyArrays ){
			expirationDate = Long.parseLong( keyArray.split(",")[1] );
			if( currentTime > expirationDate )
				outdatedKeys.append( keyArray.split(",")[0] ).append( ";" );
		}

		if( !outdatedKeys.toString().isEmpty() ){
			delete( KEY_GIFT_DATA, outdatedKeys.toString() );
		}
	}


	//Challanges

	public static final String KEY_RECORD	= "record";

	public static void RecordChallengs(int value) {
		put(KEY_RECORD, value);
	}

	public static int RecordChallengs() {
		return getInt(KEY_RECORD, 0);
	}

	public static final String KEY_FLOWER_RECORD	= "flowerrecord";

	public static void RecordFlowerChallengs(int value) {
		put(KEY_FLOWER_RECORD,value);
	}

	public static int RecordFlowerChallengs() {
		return getInt(KEY_FLOWER_RECORD, 0);
	}

	public static final String KEY_PACMANSOCRE	= "pacman";
	public static final String KEY_MOVEBOXSCORE = "movebox";
	public static final String KEY_ALLSEACHSCORE = "allseach";

	public static void PacManScore(int value) {
		put(KEY_PACMANSOCRE, value);
	}

	public static int PacManScore() {
		return getInt(KEY_PACMANSOCRE, 0);
	}

	public static void MoveBoxScore(int value) {
		put(KEY_MOVEBOXSCORE, value);
	}

	public static int MoveBoxScore() {
		return getInt(KEY_MOVEBOXSCORE, 0);
	}

	public static void AllSearchScore(int value) {
		put(KEY_ALLSEACHSCORE, value);
	}

	public static int AllSearchScore() {
		return getInt(KEY_ALLSEACHSCORE, 0);
	}

	public static final String KEY_BLOOD = "bloodxsd";
	public static boolean blood() {
		return getBoolean(KEY_BLOOD, false);
	}
	public static void blood( boolean value ) {
		put(KEY_BLOOD, value );
	}


	public static final String KEY_HIROS = "hiros";

    public static boolean HiroFirstDialog() {
		return getBoolean(KEY_HIROS, false);
    }

	public static void HiroFirstDialog( boolean value ) {
		put(KEY_HIROS, value );
	}

	public static final String KEY_HIROS_SEE = "SEE_HIROS";

	public static void seeHiros(int value) {
		int currentSee = see_Hiros();
		int newSee = currentSee + value;
		put( KEY_HIROS_SEE, newSee);
	}

	public static int see_Hiros(){
		return getInt( KEY_HIROS_SEE, 1);
	}


	// ====================== 远拓石碑配置 ======================
	public static final String KEY_YUANTUO_LAST_READ = "yuantuo_last_read";

	// 远拓石碑最后阅读时间
	public static long yuantuoLastRead() {
		return getLong(KEY_YUANTUO_LAST_READ, 0);
	}

	public static void yuantuoLastRead(long value) {
		put(KEY_YUANTUO_LAST_READ, value);
	}

	// ====================== BOSS强化设置 ======================
	private static final String BOSS_ENHANCE = "boss_enhance";

	// 保存BOSS强化总开关值
	public static void setBossEnhance(int value) {
		put(BOSS_ENHANCE, value);
	}

	// 获取BOSS强化总开关值
	public static int getBossEnhance() {
		return getInt(BOSS_ENHANCE, 0);
	}

	// 判断单个BOSS强化是否启用（对应索引i）
	public static boolean isBossEnhanceEnabled(int index) {
		return (getBossEnhance() & (1 << index)) != 0;
	}

	//===============弦

	public static final String KEY_AROT = "arots";

	public static boolean ArchettoSeeFirst() {
		return getBoolean(KEY_AROT, false);
	}

	public static void ArchettoSeeFirst( boolean value ) {
		put(KEY_AROT, value );
	}


	// ====================== 全局BGM音乐配置 ======================
	public static final String KEY_CURRENT_BGM = "current_bgm";

	// BGM选项索引：0=星空 1=沙漠 2=桃源 3=游戏默认
	public static void currentBGM(int value) {
		put(KEY_CURRENT_BGM, value);
	}

	// 获取当前全局BGM状态（默认返回3=默认音乐）
	public static int currentBGM() {
		return getInt(KEY_CURRENT_BGM, 3);
	}

	// 快捷栏多技能物品的选择模式设置键
	public static final String KEY_QUICKSLOT_SKILL_MODE = "quickslot_skill_mode";
	// 保存快捷栏技能选择模式
	public static void quickslotSkillMode(int value) {
		put(KEY_QUICKSLOT_SKILL_MODE, value);
	}
	// 读取快捷栏技能选择模式
	public static int quickslotSkillMode() {
		return getInt(KEY_QUICKSLOT_SKILL_MODE, 0, 0, 1);
	}

}
