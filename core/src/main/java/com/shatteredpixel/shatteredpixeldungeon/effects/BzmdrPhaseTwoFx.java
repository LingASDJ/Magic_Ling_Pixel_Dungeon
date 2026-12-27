package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.tumulus.BZMDR;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.BzmdrGlitchShader;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.BzmdrPhaseTwoTransitionShader;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BZMDRBossSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * BZMDR 二阶段转换演出（屏幕空间 Group，叠加在场景与 UI 之上）。
 *
 * <p>演出流程（总时长约 8.2 秒，详见各 T_* 常量）：
 * <ol>
 *   <li>Bzmdr 被传送到地图正中心（由 BZMDR.enterPhaseTwo 处理），镜头锁定 Boss；</li>
 *   <li>0~1.8s 汇聚死灵能量：向心魂流、收缩光环、魂柱/光核（紫色主题）；</li>
 *   <li>约 1.6~3.45s 全屏画面扭曲：全屏扭曲叠层 + 世界镜头缩放抖动；</li>
 *   <li>约 2.25s 播放二阶段转换动画（BZMDRBossSprite 48..61），Boss 悬浮上升；</li>
 *   <li>约 3.45s 重重落地：紫色冲击波环 + 强震屏（不做全屏白闪）；</li>
 *   <li>约 3.85s 再次显示赛博故障 BZMDR 标题 PNG；</li>
 *   <li>约 4.1~5.0s Bzmdr 自己飞到标题附近（World sprite 上移贴近标题，镜头仍锁定中心）；</li>
 *   <li>约 5.0~6.85s 标题下方显示滚动文本“终于有让我尽兴的人类了……”；</li>
 *   <li>约 6.95s Bzmdr 挥刀把标题斩成碎片（标题按网格碎成 10×5 块像素碎片飞散），随后飞回中心；</li>
 *   <li>演出结束回调 onFinish（由 BZMDR.finishPhaseTwoTransition 收尾：镜头回玩家、解锁、下一回合 2.0 劲爆开头杀）。</li>
 * </ol>
 *
 * <p>镜头/镜头缩放/Boss 偏移都在渲染线程本类 update() 中处理；
 * Boss 的真实攻击动画回调（Actor 线程等待的 onAttackComplete）不会被本演出修改。
 * 生命周期保证：update 播完或 kill/destroy 时只回调一次 onFinish，并恢复 Boss 的 y 偏移与镜头缩放。
 */
public class BzmdrPhaseTwoFx extends Group {

	/** 总时长（秒）。 */
	public static final float DURATION = 8.2f;

	/** 镜头拉向 Boss 的强度。 */
	private static final float CAMERA_INTENSITY = 2.4f;

	// ---- 时间线（秒，绝对时间） ----
	/** 释放二阶段转换动画（48..61 @14，约 1.0s）。 */
	private static final float T_PHASE_ANIM = 2.25f;
	/** Boss 开始悬浮上升（镜头扭曲期间）。 */
	private static final float T_LIFT_START = 2.0f;
	/** 悬浮到最高点。 */
	private static final float T_LIFT_PEAK = 3.15f;
	/** 重重落地 + 冲击波。 */
	private static final float T_LAND = 3.45f;
	private static final float T_SHOCK = 3.45f;
	/** 冲击波持续时长。 */
	private static final float SHOCK_DURATION = 0.60f;
	/** 再次显示标题。 */
	private static final float T_TITLE_IN = 3.85f;
	/** Boss 飞向标题。 */
	private static final float T_FLY_START = 4.10f;
	private static final float T_FLY_END = 5.00f;
	/** 标题下方滚动文本。 */
	private static final float T_TEXT_START = 5.00f;
	private static final float T_TEXT_END = 6.85f;
	/** Boss 挥刀斩标题、标题碎成碎片。 */
	private static final float T_SLASH = 6.95f;
	private static final float T_BREAK = 7.10f;
	/** Boss 飞回中心。 */
	private static final float T_RETURN_START = 7.20f;
	private static final float T_RETURN_END = 7.70f;

	/** Boss 悬浮高度（世界像素）。 */
	private static final float LIFT_WORLD = 46f;
	/** 标题碎裂网格。 */
	private static final int SHARD_COLS = 10;
	private static final int SHARD_ROWS = 5;

	private static final int COLOR_BASE = 0x9B6BFF;
	private static final int COLOR_LIGHT = 0xD9C2FF;
	private static final int COLOR_ACCENT = 0xD45BFF;

	private final BZMDR boss;
	private final PointF bossFocus;
	private final float baseBossY;
	private final float baseZoom;
	private float flyWorld;

	private Backdrop backdrop;
	private Overlay overlay;
	private GlitchTitle title;
	private BZMDRBossSprite titleBoss; // 独立的巨大化 Bzmdr（屏幕空间，仅用于斩标题；不是实际 Boss）
	private float titleBossScale;
	private float giantTargetX, giantTargetY;
	private RenderedTextBlock scrollText;
	private String fullText;
	private float textLeftX;
	private int typeCount;
	private static final float TYPE_INTERVAL = 0.05f;
	private final ArrayList<Shard> shards = new ArrayList<>();

	private final float screenW;
	private final float screenH;
	private float titleX;
	private float titleY;
	private float titleDispW;
	private float titleDispH;
	private float textY;

	private Runnable onFinish;
	private float time;
	private boolean finished;
	private boolean phaseAnimPlayed;
	private boolean landed;
	private boolean slashed;
	private boolean broken;
	private boolean shardsActive;
	private boolean built;
	private boolean zoomDistorted;

	/**
	 * 播放一次二阶段转换演出（Boss 必须已传送到地图中心并处于 phaseTwoTransitioning 状态）。
	 *
	 * @param centerCell Boss 当前所在格（地图中心）
	 * @param boss       场上 BZMDR（用于镜头聚焦、可见性、播放转换/斩击动画与位置偏移）
	 * @param onFinish   结束（或被打断）回调，保证只调用一次
	 * @return 实例；场景未就绪返回 null（调用方应立即走结束流程）
	 */
	public static BzmdrPhaseTwoFx play( int centerCell, BZMDR boss, Runnable onFinish ) {
		if (GameScene.scene == null || PixelScene.uiCamera == null || centerCell < 0) {
			return null;
		}
		BzmdrPhaseTwoFx fx = new BzmdrPhaseTwoFx( centerCell, boss, onFinish );
		GameScene scene = GameScene.scene;
		scene.add( fx );
		scene.bringToFront( fx );
		return fx;
	}

	private BzmdrPhaseTwoFx( int centerCell, BZMDR boss, Runnable onFinish ) {
		this.boss = boss;
		this.onFinish = onFinish;

		camera = PixelScene.uiCamera;
		screenW = camera.width;
		screenH = camera.height;

		if (boss != null && boss.sprite != null) {
			bossFocus = new PointF( boss.sprite.center() );
			baseBossY = boss.sprite.y;
		} else {
			bossFocus = DungeonTilemap.tileCenterToWorld( centerCell );
			baseBossY = 0f;
		}
baseZoom = Camera.main.zoom;

		// 子节点延后到渲染线程首帧创建（避免在 Actor 线程测量文本/加载贴图）
		built = false;
	}

	/** 首帧在渲染线程创建叠加层/标题/滚动文本/碎片（PixelScene.renderTextBlock 只能渲染线程调用）。 */
	private void build() {
		// 轻微黑屏（类似开场暗幕，但更轻一些，Boss 仍可见）
		backdrop = new Backdrop( screenW, screenH );
		add( backdrop );

		// 全屏叠加层（能量汇聚 / 画面扭曲 / 落地冲击波）
		overlay = new Overlay( screenW, screenH );
		add( overlay );

		// 再次显示 BZMDR 标题（与开场同一张 PNG，同样赛博故障）
		title = new GlitchTitle( Assets.Interfaces.BZMDR_TITLE );
		float texW = Math.max( 1f, title.width );
		float texH = Math.max( 1f, title.height );
		titleDispW = Math.max( 1f, screenW * 0.42f );
		float th = texH * (titleDispW / texW);
		if (th > screenH * 0.24f) {
			th = screenH * 0.24f;
			titleDispW = texW * (th / texH);
		}
		titleDispH = th;
		titleX = Math.round( (screenW - titleDispW) / 2f );
		titleY = Math.round( screenH * 0.14f );
		title.setDisplaySize( titleDispW, titleDispH );
		title.setPos( titleX, titleY );
		title.setParams( 0f, 0f, 0f, 0f );
		add( title );

		// 实际 Boss 不再飞向标题：标题斩击由下面独立的巨大化 Bzmdr 完成
		flyWorld = 0f;

		// 标题下方滚动文本（WndDialog 风格逐字显示；文本走多语言资源，不硬编码）
		fullText = Messages.get( BZMDR.class, "phase_two_intro" );
		// 二阶段副描述同样放大字号，避免相比标题/血条过小
		scrollText = PixelScene.renderTextBlock( fullText, 12 );
		scrollText.hardlight( 0xE8D8FF );
		float fullW = scrollText.width();
		textLeftX = Math.round( (screenW - fullW) / 2f );
		textY = Math.min( screenH - 20f, titleY + titleDispH + 90f );
		scrollText.text( "" );
		scrollText.setPos( textLeftX, textY );
		scrollText.alpha( 0f );
		add( scrollText );

		// 独立的巨大化 Bzmdr（屏幕空间，phase-two 外观；飞向标题并斩碎标题，与实际 Boss 无关）
		titleBoss = new BZMDRBossSprite();
		// 默认朝向为右（flipHorizontal=false），这里让它面向左方斩击标题
		titleBoss.flipHorizontal = true;
		titleBoss.setPhaseTwo( true );
		float uiZoom = Math.max( 0.1f, PixelScene.uiCamera.zoom );
		titleBossScale = 2.4f * (baseZoom / uiZoom); // 约为正常 Boss 屏幕尺寸的 2.4 倍
		titleBoss.scale.set( titleBossScale );
		titleBoss.frame( titleBoss.frame() ); // 立即应用水平翻转
		titleBoss.visible = false;
		add( titleBoss );
		// 位置放在标题右侧，朝左挥砍；限制在屏幕右边界内
		float giantW = titleBoss.width * titleBossScale;
		giantTargetX = Math.min( screenW - giantW * 0.5f - 4f,
				titleX + titleDispW + giantW * 0.30f );
		giantTargetY = titleY + titleDispH * 0.82f;

		// 标题碎片（10×5 像素块，初始隐藏；到 T_BREAK 时激活飞散）

		// 标题碎片（10×5 像素块，初始隐藏；到 T_BREAK 时激活飞散）
		for (int row = 0; row < SHARD_ROWS; row++) {
			for (int col = 0; col < SHARD_COLS; col++) {
				int x0 = (int)(col * texW / SHARD_COLS);
				int x1 = (int)((col + 1) * texW / SHARD_COLS);
				int y0 = (int)(row * texH / SHARD_ROWS);
				int y1 = (int)((row + 1) * texH / SHARD_ROWS);
				if (x1 <= x0 || y1 <= y0) continue;
				Piece piece = new Piece( x0, y0, x1 - x0, y1 - y0 );
				float pw = titleDispW * (x1 - x0) / texW;
				float ph = titleDispH * (y1 - y0) / texH;
				piece.setDisplaySize( pw, ph );
				Shard s = new Shard();
				s.image = piece;
				s.baseX = titleX + titleDispW * ((x0 + x1) * 0.5f / texW);
				s.baseY = titleY + titleDispH * ((y0 + y1) * 0.5f / texH);
				piece.x = s.baseX;
				piece.y = s.baseY;
				piece.visible = false;
				add( piece );
				shards.add( s );
			}
		}

		if (Camera.main != null) {
			Camera.main.panTo( bossFocus, CAMERA_INTENSITY );
		}
		built = true;
	}

	@Override
	public void update() {
		if (!built) {
			try {
				build();
			} catch (Throwable t) {
				finish();
				killAndErase();
				return;
			}
		}

		super.update();

		time += Math.min( Game.elapsed, 0.1f );
		if (time >= DURATION) {
			finish();
			killAndErase();
			return;
		}

		float tm = time;

		// ---------- 全屏扭曲：镜头缩放抖动（实际画面变形）+ 叠加层波浪 ----------
		float distEnv = smooth( 1.6f, 2.1f, tm ) * (1f - smooth( 3.15f, 3.45f, tm ));
		if (Camera.main != null) {
			if (distEnv > 0.001f) {
				float wob = 1f + distEnv * (0.060f * (float)Math.sin( tm * 21f )
						+ 0.040f * (float)Math.sin( tm * 12.7f ));
				Camera.main.zoom( baseZoom * wob );
				zoomDistorted = true;
			} else if (zoomDistorted) {
				// 只在退出扭曲时恢复一次：Camera.zoom() 内部会 snapTo 并清掉 panTo 的强度和目标，
				// 如果每帧都调用 zoom(baseZoom)，镜头永远不会跟随 Bzmdr（之前“摄像头没跟过去”的原因）。
				Camera.main.zoom( baseZoom );
				zoomDistorted = false;
			}
		}

		// ---------- Boss 位置：悬浮→落地→飞向标题→悬停→斩击→飞回中心 ----------
		if (boss != null && boss.sprite != null) {
			float off = 0f; // 世界像素，负值向上
			if (tm < T_LIFT_START) {
				off = 0f;
			} else if (tm < T_LIFT_PEAK) {
				off = -LIFT_WORLD * smooth( T_LIFT_START, T_LIFT_PEAK, tm );
			} else if (tm < T_LAND) {
				float p = (tm - T_LIFT_PEAK) / (T_LAND - T_LIFT_PEAK);
				off = -LIFT_WORLD * (1f - p * p);
			} else if (tm < T_FLY_START) {
				off = 0f;
			} else if (tm < T_FLY_END) {
				off = -flyWorld * smooth( T_FLY_START, T_FLY_END, tm );
			} else if (tm < T_SLASH) {
				off = -flyWorld + (float)Math.sin( (tm - T_FLY_END) * 3.0f ) * 1.5f;
			} else if (tm < T_RETURN_START) {
				off = -flyWorld;
			} else if (tm < T_RETURN_END) {
				off = -flyWorld * (1f - smooth( T_RETURN_START, T_RETURN_END, tm ));
			} else {
				off = 0f;
			}
			boss.sprite.y = baseBossY + off;
		}

		// ---------- 镜头跟随 Bzmdr（放在缩放和 Boss 位移更新之后；结束由 finishPhaseTwoTransition 恢复给玩家） ----------
		// 飞向标题阶段跟随 50%：镜头跟着他向上走，同时仍能看出 Boss 相对屏幕飞向标题。
		if (boss != null && boss.sprite != null && Dungeon.level != null && Camera.main != null) {
			if (boss.pos >= 0 && boss.pos < Dungeon.level.heroFOV.length) {
				Dungeon.level.heroFOV[boss.pos] = true;
			}
			// 独立巨大化 Bzmdr 出场期间隐藏实际 Boss，避免同屏出现两个 Bzmdr
			boss.sprite.visible = !(tm >= T_FLY_START && tm < T_RETURN_START);
			PointF target = boss.sprite.center();
			if (tm > T_FLY_START && tm < T_RETURN_END) {
				target = new PointF(
						bossFocus.x + (target.x - bossFocus.x) * 0.50f,
						bossFocus.y + (target.y - bossFocus.y) * 0.50f );
			}
			Camera.main.panTo( target, CAMERA_INTENSITY );
		}

		// ---------- 独立的巨大化 Bzmdr：飞向标题 → 悬停 → 斩碎标题 → 淡出 ----------
		if (titleBoss != null) {
			boolean giantOn = tm >= T_FLY_START && tm < T_RETURN_END;
			titleBoss.visible = giantOn;
			if (giantOn) {
				float p = smooth( T_FLY_START, T_FLY_END, tm );
				float gw = titleBoss.width * titleBossScale;
				float gh = titleBoss.height * titleBossScale;
				float cx = screenW * 0.5f + (giantTargetX - screenW * 0.5f) * p;
				float cy = screenH * 0.5f + (giantTargetY - screenH * 0.5f) * p;
				if (tm >= T_FLY_END && tm < T_SLASH) {
					cy += (float)Math.sin( (tm - T_FLY_END) * 3.0f ) * 2f;
				}
				titleBoss.x = cx - gw * 0.5f;
				titleBoss.y = cy - gh * 0.5f;
				titleBoss.alpha( 1f - smooth( T_RETURN_START, T_RETURN_END, tm ) );
			}
		}

		// ---------- 事件触发 ----------
		if (!phaseAnimPlayed && tm >= T_PHASE_ANIM) {
			phaseAnimPlayed = true;
			if (boss != null && boss.sprite instanceof BZMDRBossSprite) {
				((BZMDRBossSprite) boss.sprite).playPhaseTwoTransition();
			}
		}
		if (!landed && tm >= T_LAND) {
			landed = true;
			if (Camera.main != null) {
				Camera.main.shake( 2.4f, 0.55f );
			}
		}
		if (!slashed && tm >= T_SLASH) {
			slashed = true;
			if (titleBoss != null) {
				// 二阶段标题斩断必须使用二阶段斩击动画（气爆斩 83..88），不能用一阶段的十方斩 35..41
				titleBoss.playQiBurstSlash();
			}
		}
		if (!broken && tm >= T_BREAK) {
			broken = true;
			activateShards();
		}

		// ---------- 轻微黑屏（类似开场暗幕，但更轻；首尾淡入淡出） ----------
		float darkAlpha = 0.60f * smooth( 0.0f, 0.8f, tm ) * (1f - smooth( 7.35f, 8.05f, tm ));
		backdrop.alpha( darkAlpha );

		// ---------- 叠加层参数：死灵能量在标题/斩击阶段保留一层余韵（执政死亡的气息不散） ----------
		float energy = smooth( 0.0f, 1.2f, tm )
				* (1f - 0.55f * smooth( 3.10f, 3.80f, tm ))
				* (1f - smooth( 7.35f, 8.05f, tm ));
		float shock = clamp( (tm - T_SHOCK) / SHOCK_DURATION, 0f, 1f );
		overlay.setParams( tm, energy, distEnv, shock );

		// ---------- 标题：赛博故障显示 → 被斩出裂痕 → 碎裂消失 ----------
		float titleFade = smooth( T_TITLE_IN, T_TITLE_IN + 0.15f, tm )
				* (1f - smooth( T_BREAK, T_BREAK + 0.05f, tm ));
		float glitch = 0.35f + 0.35f * (0.5f + 0.5f * (float)Math.sin( tm * 17f ))
				* (0.5f + 0.5f * (float)Math.sin( tm * 7.3f ));
		if (tm >= T_SLASH) glitch = 1f;
		float cut = smooth( T_SLASH, T_BREAK, tm );
		title.setParams( tm, glitch, cut, titleFade );

		// ---------- 标题下方滚动文本（WndDialog 风格：逐字出现，全部显示后停留，标题碎裂时淡出） ----------
		float textAlpha = 0f;
		if (tm >= T_TEXT_START && tm <= T_BREAK + 0.25f) {
			int want = (int)( (tm - T_TEXT_START) / TYPE_INTERVAL ) + 1;
			want = Math.max( 0, Math.min( fullText.length(), want ) );
			if (want != typeCount) {
				typeCount = want;
				scrollText.text( fullText.substring( 0, typeCount ) );
			}
			textAlpha = smooth( T_TEXT_START, T_TEXT_START + 0.10f, tm )
					* (1f - smooth( T_BREAK, T_BREAK + 0.25f, tm ));
		}
		scrollText.setPos( textLeftX, textY );
		scrollText.alpha( textAlpha );

		// ---------- 标题碎片飞散 ----------
		if (shardsActive) {
			updateShards( tm, Math.min( Game.elapsed, 0.1f ) );
		}
	}

	private void activateShards() {
		if (shardsActive) return;
		shardsActive = true;
		float cx = titleX + titleDispW * 0.5f;
		float cy = titleY + titleDispH * 0.5f;
		for (Shard s : shards) {
			s.image.visible = true;
			s.image.x = s.baseX;
			s.image.y = s.baseY;
			s.image.angle = 0f;
			s.image.alpha( 1f );
			float dx = s.baseX - cx;
			float dy = s.baseY - cy;
			s.vx = dx * 1.7f + Random.Float( -45f, 45f );
			s.vy = dy * 1.2f + Random.Float( -80f, -20f );
			s.gravity = 420f;
			s.rotV = Random.Float( -260f, 260f );
		}
	}

	private void updateShards( float tm, float dt ) {
		float age = tm - T_BREAK;
		for (Shard s : shards) {
			if (s.image == null || !s.image.visible) continue;
			s.vy += s.gravity * dt;
			s.image.x += s.vx * dt;
			s.image.y += s.vy * dt;
			s.image.angle += s.rotV * dt;
			float a = clamp( 1f - (age - 0.55f) / 0.65f, 0f, 1f );
			s.image.alpha( a );
			if (a <= 0f) s.image.visible = false;
		}
	}

	@Override
	public void kill() {
		finish();
		super.kill();
	}

	@Override
	public void destroy() {
		finish();
		super.destroy();
	}

	/** 保证回调只执行一次；恢复 Boss 位置与镜头缩放（场景销毁/中途打断也安全）。 */
	private void finish() {
		if (finished) return;
		finished = true;
		if (boss != null && boss.sprite != null) {
			boss.sprite.y = baseBossY;
			boss.sprite.visible = true;
		}
		if (titleBoss != null) {
			titleBoss.visible = false;
		}
		if (Camera.main != null) {
			Camera.main.zoom( baseZoom );
		}
		Runnable callback = onFinish;
		onFinish = null;
		if (callback != null) {
			callback.run();
		}
	}

	private static float smooth( float edge0, float edge1, float x ) {
		float t = (x - edge0) / (edge1 - edge0);
		t = t < 0f ? 0f : (t > 1f ? 1f : t);
		return t * t * (3f - 2f * t);
	}

	private static float clamp( float v, float lo, float hi ) {
		return v < lo ? lo : (v > hi ? hi : v);
	}

	/** 轻微黑屏底幕（比一阶段开场的 0.90 暗幕轻，最大约 0.60）。 */
	private static class Backdrop extends Image {

		Backdrop( float w, float h ) {
			super( Assets.Interfaces.WHITE_RECT );
			width = w;
			height = h;
			x = 0f;
			y = 0f;
			updateVertices();
			hardlight( 0x08040F );
			alpha( 0f );
		}
	}

	/** 全屏叠加层：能量汇聚 / 画面扭曲 / 落地冲击波。 */
	private static class Overlay extends Image {

		private float time;
		private float energy;
		private float distort;
		private float shock;

		Overlay( float w, float h ) {
			super( Assets.Interfaces.WHITE_RECT );
			width = w;
			height = h;
			x = 0f;
			y = 0f;
			updateVertices();
		}

		void setParams( float time, float energy, float distort, float shock ) {
			this.time = time;
			this.energy = energy;
			this.distort = distort;
			this.shock = shock;
		}

		@Override
		public void draw() {
			Blending.setNormalMode();
			super.draw();
		}

		@Override
		protected NoosaScript script() {
			BzmdrPhaseTwoTransitionShader shader = BzmdrPhaseTwoTransitionShader.get();
			shader.resetCamera();
			shader.setTime( time );
			shader.setSize( width, height );
			shader.setEnergy( energy );
			shader.setDistort( distort );
			shader.setShock( shock );
			shader.setColors( COLOR_BASE, COLOR_LIGHT, COLOR_ACCENT );
			return shader;
		}
	}

	/** 赛博故障标题 PNG（复用 BzmdrGlitchShader）。 */
	private static class GlitchTitle extends Image {

		private float time;
		private float glitch;
		private float cut;
		private float fade;

		GlitchTitle( String asset ) {
			super( asset );
		}

		void setDisplaySize( float w, float h ) {
			width = w;
			height = h;
			updateVertices();
		}

		void setParams( float time, float glitch, float cut, float fade ) {
			this.time = time;
			this.glitch = glitch;
			this.cut = cut;
			this.fade = fade;
			visible = fade > 0.001f && cut < 0.999f;
		}

		@Override
		public void draw() {
			Blending.setNormalMode();
			super.draw();
		}

		@Override
		protected NoosaScript script() {
			BzmdrGlitchShader shader = BzmdrGlitchShader.get();
			shader.resetCamera();
			shader.setTime( time );
			shader.setSize( width, height );
			shader.setGlitch( glitch );
			shader.setCut( cut );
			shader.setFade( fade );
			return shader;
		}
	}

	/** 标题碎片图片：从标题贴图截取一块，并缩放到屏幕显示尺寸。 */
	private static class Piece extends Image {

		Piece( int left, int top, int width, int height ) {
			super( Assets.Interfaces.BZMDR_TITLE, left, top, width, height );
		}

		void setDisplaySize( float w, float h ) {
			width = w;
			height = h;
			updateVertices();
			originToCenter();
		}
	}

	private static class Shard {
		Image image;
		float baseX, baseY;
		float vx, vy, gravity, rotV;
	}
}
