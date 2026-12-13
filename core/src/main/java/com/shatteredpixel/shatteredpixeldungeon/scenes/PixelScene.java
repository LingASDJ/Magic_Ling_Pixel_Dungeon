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

import com.badlogic.gdx.Input;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.PaswordBadges;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.effects.BadgeBanner;
import com.shatteredpixel.shatteredpixeldungeon.effects.PasswordBadgeBanner;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Tooltip;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.Holiday;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndJournal;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Blending;
import com.watabou.input.ControllerHandler;
import com.watabou.input.KeyEvent;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.BitmapText.Font;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Image;
import com.watabou.noosa.Scene;
import com.watabou.noosa.Visual;
import com.watabou.noosa.ui.Component;
import com.watabou.noosa.ui.Cursor;
import com.watabou.utils.Callback;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameMath;
import com.watabou.utils.PointF;
import com.watabou.utils.Reflection;
import com.watabou.utils.Signal;

import java.util.ArrayList;

public class PixelScene extends Scene {

	// Minimum virtual display size for mobile portrait orientation
	public static final float MIN_WIDTH_P = 135;
	public static final float MIN_HEIGHT_P = 225;

	// Minimum virtual display size for mobile landscape orientation
	public static final float MIN_WIDTH_L = 240;
	public static final float MIN_HEIGHT_L = 160;

	// Minimum virtual display size for full desktop UI (landscape only)
	//TODO maybe include another scale for mixed UI? might make it more accessible to mobile devices
	// mixed UI has similar requirements to mobile landscape tbh... Maybe just merge them?
	// mixed UI can possible be used on mobile portrait for tablets though.. Does that happen often?
	public static final float MIN_WIDTH_FULL = 260;
	public static final float MIN_HEIGHT_FULL = 100;

	public static int defaultZoom = 0;
	public static int maxDefaultZoom = 0;
	public static int maxScreenZoom = 0;
	// 玩家可选的 UI 缩放最小值：不再强制从 2x 设备密度起步，允许手机端选择更小的缩放进
	public static int minUserZoom = 2;
	public static float minZoom;
	public static float maxZoom;

	public static Camera uiCamera;

	//stylized 3x5 bitmapped pixel font. Only latin characters supported.
	public static BitmapText.Font pixelFont;

	protected boolean inGameScene = false;

	private Signal.Listener<KeyEvent> fullscreenListener;

	public boolean hasOpenWindows(){
		if (members == null) return false;
		for (Gizmo g : members.toArray(new Gizmo[0])){
			if (g instanceof Window && g.alive && g.visible){
				return true;
			}
		}
		return false;
	}

	@Override
	public void create() {

		super.create();

		GameScene.scene = null;

		//flush the texture cache whenever moving from ingame to menu, helps reduce memory load
		if (!inGameScene && InterlevelScene.lastRegion != -1){
			InterlevelScene.lastRegion = -1;
			TextureCache.clear();
			//good time to clear holiday cache as well
			Holiday.clearCachedHoliday();
		}

		float minWidth, minHeight, scaleFactor;
		if (SPDSettings.interfaceSize() > 0){
			minWidth = MIN_WIDTH_FULL;
			minHeight = MIN_HEIGHT_FULL;
			scaleFactor = 3.75f;
		} else if (landscape()) {
			minWidth = MIN_WIDTH_L;
			minHeight = MIN_HEIGHT_L;
			scaleFactor = 2.5f;
		} else {
			minWidth = MIN_WIDTH_P;
			minHeight = MIN_HEIGHT_P;
			scaleFactor = 2.5f;
		}

		maxDefaultZoom = (int)Math.min(Game.width/minWidth, Game.height/minHeight);
		maxScreenZoom = (int)Math.min(Game.dispWidth/minWidth, Game.dispHeight/minHeight);
		// 允许玩家选择更小的 UI 缩放（手机端不再固定从 7x 起步），默认值仍按设备密度自动选择
		minUserZoom = Math.max(2, (int)Math.ceil( Game.density * 1.5 ));
		defaultZoom = SPDSettings.scale();

		if (defaultZoom < minUserZoom || defaultZoom > maxDefaultZoom){
			defaultZoom = (int)GameMath.gate(minUserZoom, (int)Math.ceil( Game.density * 2.5 ), maxDefaultZoom);

			if (SPDSettings.interfaceSize() > 0 && defaultZoom < (maxDefaultZoom+1)/2){
				defaultZoom = (maxDefaultZoom+1)/2;
			}
		}

		minZoom = 1;
		maxZoom = defaultZoom * 2;

		Camera.reset( new PixelCamera( defaultZoom ) );

		float uiZoom = defaultZoom;
		uiCamera = Camera.createFullscreen( uiZoom );
		Camera.add( uiCamera );

		// 3x5 (6)
		pixelFont = Font.colorMarked(
				TextureCache.get( Assets.Fonts.PIXELFONT), 0x00000000, BitmapText.Font.LATIN_FULL );
		pixelFont.baseLine = 6;
		pixelFont.tracking = -1;

		//set up the texture size which rendered text will use for any new glyphs.
		int renderedTextPageSize;
		if (defaultZoom <= 3){
			renderedTextPageSize = 256;
		} else if (defaultZoom <= 8){
			renderedTextPageSize = 512;
		} else {
			renderedTextPageSize = 1024;
		}
		//asian languages have many more unique characters, so increase texture size to anticipate that
		//asian languages have many more unique characters, so increase texture size to anticipate that
		if (Messages.lang() == Languages.CHINESE ||
				Messages.lang() == Languages.JAPANESE){
			renderedTextPageSize *= 2;
		}
		Game.platform.setupFontGenerators(renderedTextPageSize, SPDSettings.systemFont());

		Tooltip.resetLastUsedTime();

		Cursor.setCustomCursor(Cursor.Type.DEFAULT, defaultZoom);

	}

	@Override
	public void update() {
		//we create this here so that it is last in the scene
		if (DeviceCompat.isDesktop() && fullscreenListener == null){
			KeyEvent.addKeyListener(fullscreenListener = new Signal.Listener<KeyEvent>() {

				private boolean alt;
				private boolean enter;

				@Override
				public boolean onSignal(KeyEvent keyEvent) {

					//we don't use keybindings for these as we want the user to be able to
					// bind these keys to other actions when pressed individually
					if (keyEvent.code == Input.Keys.ALT_RIGHT){
						alt = keyEvent.pressed;
					} else if (keyEvent.code == Input.Keys.ENTER){
						enter = keyEvent.pressed;
					}

					if (alt && enter){
						SPDSettings.fullscreen(!SPDSettings.fullscreen());
						return true;
					}

					return false;
				}
			});
		}

		super.update();
		//20% deadzone
		if (!Cursor.isCursorCaptured()) {
			if (Math.abs(ControllerHandler.rightStickPosition.x) >= 0.2f
					|| Math.abs(ControllerHandler.rightStickPosition.y) >= 0.2f) {
				if (!ControllerHandler.controllerPointerActive()) {
					ControllerHandler.setControllerPointer(true);
				}

				int sensitivity = SPDSettings.controllerPointerSensitivity() * 100;

				//cursor moves 100xsens scaled pixels per second at full speed
				//35x at 50% movement, ~9x at 20% deadzone threshold
				float xMove = (float) Math.pow(Math.abs(ControllerHandler.rightStickPosition.x), 1.5);
				if (ControllerHandler.rightStickPosition.x < 0) xMove = -xMove;

				float yMove = (float) Math.pow(Math.abs(ControllerHandler.rightStickPosition.y), 1.5);
				if (ControllerHandler.rightStickPosition.y < 0) yMove = -yMove;

				PointF virtualCursorPos = ControllerHandler.getControllerPointerPos();
				virtualCursorPos.x += defaultZoom * sensitivity * Game.elapsed * xMove;
				virtualCursorPos.y += defaultZoom * sensitivity * Game.elapsed * yMove;

				PointF cameraShift = new PointF();

				if (virtualCursorPos.x < 0){
					cameraShift.x = virtualCursorPos.x;
					virtualCursorPos.x = 0;
				} else if (virtualCursorPos.x > Camera.main.screenWidth()){
					cameraShift.x = (virtualCursorPos.x - Camera.main.screenWidth());
					virtualCursorPos.x = Camera.main.screenWidth();
				}

				if (virtualCursorPos.y < 0){
					cameraShift.y = virtualCursorPos.y;
					virtualCursorPos.y = 0;
				} else if (virtualCursorPos.y > Camera.main.screenHeight()){
					cameraShift.y = (virtualCursorPos.y - Camera.main.screenHeight());
					virtualCursorPos.y = Camera.main.screenHeight();
				}

				cameraShift.invScale(Camera.main.zoom);
				cameraShift.x *= Camera.main.edgeScroll.x;
				cameraShift.y *= Camera.main.edgeScroll.y;
				if (cameraShift.length() > 0){
					Camera.main.shift(cameraShift);
				}
				ControllerHandler.updateControllerPointer(virtualCursorPos, true);
			}
		}
	}

	private Image cursor = null;

	@Override
	public synchronized void draw() {
		// 子类 update() 里动态重建的列表会在弹窗之后注册新的 PointerArea，
		// 若只在 update 开头处理会被它们抢先。draw() 在整帧 update 之后、
		// 下一帧输入分发之前执行，在这里提升弹窗优先级可以稳定防止点击穿透。
		if (hasOpenWindows()) {
			raiseWindowPointers();
		}
		super.draw();

		//cursor is separate from the rest of the scene, always appears above
		if (ControllerHandler.controllerPointerActive()){
			if (cursor == null){
				cursor = new Image(Cursor.Type.CONTROLLER.file);
			}

			PointF virtualCursorPos = ControllerHandler.getControllerPointerPos();
			cursor.x = (virtualCursorPos.x / defaultZoom) - cursor.width()/2f;
			cursor.y = (virtualCursorPos.y / defaultZoom) - cursor.height()/2f;
			cursor.camera = uiCamera;
			align(cursor);
			cursor.draw();
		}
	}

	//this system only preserves windows with a public zero-arg constructor
	private static ArrayList<Class<?extends Window>> savedWindows = new ArrayList<>();
	private static Class<?extends PixelScene> savedClass = null;

	public synchronized void saveWindows(){
		if (members == null) return;

		savedWindows.clear();
		savedClass = getClass();
		for (Gizmo g : members.toArray(new Gizmo[0])){
			if (g instanceof Window){
				savedWindows.add((Class<? extends Window>) g.getClass());
			}
		}
	}

	public synchronized void restoreWindows(){
		if (getClass().equals(savedClass)){
			for (Class<?extends Window> w : savedWindows){
				try{
					add(Reflection.newInstanceUnhandled(w));
				} catch (Exception e){
					//just eat the exception
				}
			}
		}
		savedWindows.clear();
	}

	@Override
	public void destroy() {
		super.destroy();
		PointerEvent.clearListeners();
		if (fullscreenListener != null){
			KeyEvent.removeKeyListener(fullscreenListener);
		}
		if (cursor != null){
			cursor.destroy();
		}
	}

	/**
	 * 弹窗始终位于场景最上层。
	 *
	 * <p>场景内的玩家列表、联机幽灵、聊天按钮等元素会动态增删；若它们晚于弹窗
	 * 加入场景，就会画在弹窗之上。这里统一把 {@link Window} 提升到成员末尾：
	 * 新增弹窗直接置顶，新增普通元素后重新把所有已有弹窗按原顺序置顶。</p>
	 */
	@Override
	public synchronized Gizmo add( Gizmo g ) {
		Gizmo result = (g instanceof Window) ? super.addToFront( g ) : super.add( g );
		raiseWindows();
		raiseWindowPointers();
		return result;
	}

	@Override
	public synchronized Gizmo addToFront( Gizmo g ) {
		Gizmo result = super.addToFront( g );
		raiseWindows();
		raiseWindowPointers();
		return result;
	}

	@Override
	public synchronized Gizmo bringToFront( Gizmo g ) {
		Gizmo result = super.bringToFront( g );
		if (result != null) {
			raiseWindows();
			raiseWindowPointers();
		}
		return result;
	}

	/** 把场景内所有弹窗的 PointerArea 按弹窗顺序提升到指针事件队首，防止点击穿透。 */
	private void raiseWindowPointers() {
		for (int i = 0; i < length; i++) {
			Gizmo g = members.get( i );
			// 只提升仍可见的弹窗，避免隐藏但未销毁的窗口抢走点击。
			if (g instanceof Window && g.alive && g.visible) {
				((Window) g).raisePointerPriority();
			}
		}
	}

	/** 把场景内所有弹窗按原有相对顺序移到成员列表末尾（即绘制在最上层）。 */
	private void raiseWindows() {
		int lastWindow = -1;
		int lastOther = -1;
		for (int i = 0; i < length; i++) {
			Gizmo g = members.get( i );
			if (g == null) continue;
			if (g instanceof Window) {
				lastWindow = i;
			} else {
				lastOther = i;
			}
		}
		if (lastWindow < 0 || lastWindow > lastOther) return;

		ArrayList<Gizmo> windows = new ArrayList<>();
		for (int i = 0; i < members.size(); i++) {
			Gizmo g = members.get( i );
			if (g instanceof Window) windows.add( g );
		}
		members.removeAll( windows );
		members.addAll( windows );
	}

	public static boolean landscape(){
		return SPDSettings.interfaceSize() > 0 || Game.width > Game.height;
	}


	public static RenderedTextBlock renderTextBlock(int size ){
		return renderTextBlock("", size);
	}

	public static RenderedTextBlock renderTextBlock(String text, int size ){
		RenderedTextBlock result = new RenderedTextBlock( text, size*defaultZoom);
		result.zoom(1/(float)defaultZoom);
		return result;
	}

	/**
	 * These methods align UI elements to device pixels.
	 * e.g. if we have a scale of 3x then valid positions are #.0, #.33, #.67
	 */

	public static float align( float pos ) {
		return Math.round(pos * defaultZoom) / (float)defaultZoom;
	}

	public static float align( Camera camera, float pos ) {
		return Math.round(pos * camera.zoom) / camera.zoom;
	}

	public static void align( Visual v ) {
		v.x = align( v.x );
		v.y = align( v.y );
	}

	public static void align( Component c ){
		c.setPos(align(c.left()), align(c.top()));
	}
	public static boolean forceFade = false;
	public static boolean noFade = false;
	protected void fadeIn() {
		if (noFade) {
			noFade = false;
		} else {
			fadeIn( 0xFF000000, false );
		}
	}

	protected void fadeIn( int color, boolean light ) {
		add( new Fader( color, light ) );
	}

	public static void showProBadge( PaswordBadges.Badge badge ) {
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Scene s = Game.scene();
				if (s != null) {
					PasswordBadgeBanner banner = PasswordBadgeBanner.show(badge.image);
					s.add(banner);
					float offset = Camera.main.centerOffset.y;

					int left = uiCamera.width/2 - PasswordBadgeBanner.SIZE/2;
					left -= (PasswordBadgeBanner.SIZE * PasswordBadgeBanner.DEFAULT_SCALE * (PasswordBadgeBanner.showing.size()-1))/2;
					for (int i = 0; i < PasswordBadgeBanner.showing.size(); i++){
						banner = PasswordBadgeBanner.showing.get(i);
						banner.camera = uiCamera;
						banner.x = align(banner.camera, left);
						banner.y = align(uiCamera, (uiCamera.height - banner.height) / 2 - banner.height / 2 - 16 - offset);
						left += PasswordBadgeBanner.SIZE * PasswordBadgeBanner.DEFAULT_SCALE;
					}

				}
			}
		});
	}

	public static void showBadge( Badges.Badge badge ) {
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Scene s = Game.scene();
				if (s != null) {
					BadgeBanner banner = BadgeBanner.show(badge.image);
					s.add(banner);
					float offset = Camera.main.centerOffset.y;

					int left = uiCamera.width/2 - BadgeBanner.SIZE/2;
					left -= (BadgeBanner.SIZE * BadgeBanner.DEFAULT_SCALE * (BadgeBanner.showing.size()-1))/2;
					for (int i = 0; i < BadgeBanner.showing.size(); i++){
						banner = BadgeBanner.showing.get(i);
						banner.camera = uiCamera;
						banner.x = align(banner.camera, left);
						banner.y = align(uiCamera, (uiCamera.height - banner.height) / 2 - banner.height / 2 - 16 - offset);
						left += BadgeBanner.SIZE * BadgeBanner.DEFAULT_SCALE;
					}

					WndJournal.last_index = 4;
					WndJournal.BadgesTab.global = badge.type != Badges.BadgeType.LOCAL;

				}
			}
		});
	}

	public static void shake( float magnitude, float duration){
		magnitude *= SPDSettings.screenShake();
		Camera.main.shake(magnitude, duration);
	}

	protected static class Fader extends ColorBlock {

		private static float FADE_TIME = 1f;

		private boolean light;

		private float time;

		private static Fader INSTANCE;

		public Fader( int color, boolean light ) {
			super( uiCamera.width, uiCamera.height, color );

			this.light = light;

			camera = uiCamera;

			alpha( 1f );
			time = FADE_TIME;

			if (INSTANCE != null){
				INSTANCE.killAndErase();
			}
			INSTANCE = this;
		}

		@Override
		public void update() {

			super.update();

			if ((time -= Game.elapsed) <= 0) {
				alpha( 0f );
				parent.remove( this );
				destroy();
				if (INSTANCE == this) {
					INSTANCE = null;
				}
			} else {
				alpha( time / FADE_TIME );
			}
		}

		@Override
		public void draw() {
			if (light) {
				Blending.setLightMode();
				super.draw();
				Blending.setNormalMode();
			} else {
				super.draw();
			}
		}
	}

	private static class PixelCamera extends Camera {

		public PixelCamera( float zoom ) {
			super(
					(int)(Game.width - Math.ceil( Game.width / zoom ) * zoom) / 2,
					(int)(Game.height - Math.ceil( Game.height / zoom ) * zoom) / 2,
					(int)Math.ceil( Game.width / zoom ),
					(int)Math.ceil( Game.height / zoom ), zoom );
			fullScreen = true;
		}

		@Override
		protected void updateMatrix() {
			float sx = align( this, scroll.x + shakeX );
			float sy = align( this, scroll.y + shakeY );

			matrix[0] = +zoom * invW2;
			matrix[5] = -zoom * invH2;

			matrix[12] = -1 + x * invW2 - sx * matrix[0];
			matrix[13] = +1 - y * invH2 - sy * matrix[5];

		}
	}
}