package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.tumulus.BZMDR;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.BzmdrGlitchShader;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.BzmdrIntroShader;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;

/**
 * BZMDR 开场演出（全屏紫黑底幕 + 赛博故障标题 PNG + 副标题纯文本 + Bzmdr 斩开标题落地）。
 *
 * <p>主题：Bzmdr 是“维系者”，掌管死亡；玩家死亡后的重生由他维系。
 * 演出流程（{@link #DURATION} 4.2 秒）：
 * <ol>
 *   <li>暗幕与紫色死亡之环/魂流（{@link BzmdrIntroShader}）铺开；</li>
 *   <li>屏幕中央出现 <b>赛博故障标题 PNG</b>（{@link Assets.Interfaces#BZMDR_TITLE}，不再用文本渲染），
 *       由 {@link BzmdrGlitchShader} 做 RGB 错位、水平切片抖动、扫描线与颗粒；</li>
 *       下方小字副标题仍为纯文本（{@link RenderedTextBlock}，读 {@code intro_subtitle}）；</li>
 *   <li>Bzmdr 现身并挥刀<b>斩开标题</b>：标题沿斜线被分成两半飞散/淡出，刀光划过；副标题同时淡出；</li>
 *   <li>Bzmdr 从文本处<b>落到指定坐标</b>（Boss 出生点 312）：下落、落地紫色光环 + 落地拔刀（2.0 秒）；</li>
 *   <li>落地时即显示 Boss 血条（{@link BZMDR#showHealthBarEarly()}），初始拔刀动画 2.0 秒完成，
 *       拔刀期间不做全屏闪屏（保证动画可见）；拔刀完成后（{@link #FLASH_AT}）才触发震屏/音效，
 *       再停留约 1s（期间玩家仍不可行动、镜头留在 Boss，底幕的死亡之环/魂柱/魂流持续显露“死亡的维系者”）；</li>
 *   <li>演出结束后由关卡 {@code finishIntro()} 调 {@link BZMDR#endIntro()} + {@code notice()}
 *       触发 bossReady、恢复镜头跟随玩家并解锁——Boss 战正式开始。</li>
 * </ol>
 *
 * <p>Boss 实体由关卡在开场前生成（{@code beginIntro()} 待机）并设为隐藏；本演出在 CUT 时刻才显示它、
 * 播放斩击动画，并以上下落方式落到 {@code boss.pos}。演出期间每帧把镜头聚焦到 Boss 位置（312）。
 * 生命周期保证：update 播完或 kill/destroy 时只调用一次 {@code onFinish}，并恢复 Boss 的 y 偏移/可见性。
 */
public class BzmdrIntroFx extends Group {

	/**
	 * 总时长（秒）；与着色器时间线（uProgress）对应。
	 * 时间线：标题/底幕 → 0.34 斩开 → 0.474 落地（血条显示+落地拔刀 2.0s）→ 4.70s 震屏/音效
	 * → 再停约 1s → 5.7s 结束（恢复镜头/解锁，正式开战）。
	 */
	public static final float DURATION = 5.7f;

	/** 标题被斩开时刻（占总时长比例）：Bzmdr 现身、挥刀、标题开始裂开（1.94s）。 */
	private static final float CUT_AT = 0.34f;
	/** 标题完全斩开/两半分离完成的时刻（2.62s）。 */
	private static final float CUT_END = 0.46f;
	/** Bzmdr 落到指定坐标（312）的时刻（2.70s）：显示 Boss 血条并开始落地拔刀（2.0s）。 */
	private static final float LAND_AT = 0.474f;
	/**
	 * 落地拔刀完成时刻（2.70s + 2.0s 拔刀动画 = 4.70s）；
	 * 强震屏/音效推迟到这里，避免遮住拔刀动画；此后还要再停约 1s 才恢复镜头/解锁。
	 */
	private static final float FLASH_AT = LAND_AT + 2.0f / DURATION;

	/** Bzmdr 从标题处落到 312 的下落像素距离。 */
	private static final float DROP_OFFSET = 84f;

	/** 镜头拉向 Bzmdr 的强度（越大越快；1/intensity 秒量级收敛）。 */
	private static final float CAMERA_INTENSITY = 2.4f;

	private final Veil veil;
	private final GlitchTitle title;
	private final RenderedTextBlock subtitle;
	private final BZMDR boss;

	private final PointF bossFocus;
	private final float baseBossY;

	private Runnable onFinish;
	private float time;
	private boolean finished;
	private boolean revealed;
	private boolean landed;
	private boolean flashed;

	/**
	 * 播放一次开场演出（要求开场 Boss 已生成、{@code beginIntro()} 并隐藏）。
	 *
	 * @param onFinish 结束（或被打断）时回调，保证只调用一次
	 * @param boss     场上 Bzmdr；演出期间负责镜头聚焦、CUT 现身斩击、落地拔刀
	 * @return 演出实例；场景未就绪时返回 null（调用方应立即走结束流程）
	 */
	public static BzmdrIntroFx play( Runnable onFinish, BZMDR boss ) {
		if (GameScene.scene == null || PixelScene.uiCamera == null) {
			return null;
		}
		BzmdrIntroFx fx = new BzmdrIntroFx( onFinish, boss );
		GameScene scene = GameScene.scene;
		scene.add( fx );
		scene.bringToFront( fx );
		return fx;
	}

	private BzmdrIntroFx( Runnable onFinish, BZMDR boss ) {
		this.onFinish = onFinish;
		this.boss = boss;

		// 屏幕坐标：整场演出覆盖在场景与 UI 之上
		camera = PixelScene.uiCamera;
		float w = PixelScene.uiCamera.width;
		float h = PixelScene.uiCamera.height;

		veil = new Veil( w, h );
		add( veil );

		// 赛博故障标题：直接显示 PNG（不再用 intro_title 文本）
		title = new GlitchTitle( Assets.Interfaces.BZMDR_TITLE );
		float texW = Math.max( 1f, title.width );
		float texH = Math.max( 1f, title.height );
		// 标题显示大小对齐画师预览图：约为屏幕宽度 42%（高度不超过屏幕 35%）；不再按 80% 放大
		float targetW = Math.max( 1f, w * 0.42f );
		float targetH = texH * (targetW / texW);
		if (targetH > h * 0.35f) {
			targetH = h * 0.35f;
			targetW = texW * (targetH / texH);
		}
		title.setDisplaySize( targetW, targetH );
		add( title );

		// 副标题仍纯文本渲染
		String subText = Messages.get( BZMDR.class, "intro_subtitle" );
		subtitle = PixelScene.renderTextBlock( subText, 7 );
		subtitle.hardlight( 0xD8B4C8 );
		subtitle.align( RenderedTextBlock.CENTER_ALIGN );
		add( subtitle );

		float titleY = Math.round( h * 0.26f );
		title.setPos( Math.round( (w - targetW) / 2f ), titleY );
		subtitle.setPos( Math.round( (w - subtitle.width()) / 2f ),
				Math.round( titleY + targetH + 12f ) );
		subtitle.alpha( 0f );
		title.setParams( 0f, 0f, 0f, 0f );

		// Boss：开场时隐藏；记录其原始 y 与聚焦点（312），供 CUT 现身/下落/落地还原
		if (boss != null && boss.sprite != null) {
			bossFocus = boss.sprite.center();
			baseBossY = boss.sprite.y;
			boss.sprite.visible = false;
			Camera.main.panTo( bossFocus, CAMERA_INTENSITY );
		} else {
			bossFocus = new PointF( w / 2f, h / 2f );
			baseBossY = 0f;
		}

		// 开场低频蓄势音（现有音效占位，后续可换专属音）
		Sample.INSTANCE.play( Assets.Sounds.CHARGEUP, 0.8f );
	}

	@Override
	public void update() {
		super.update();

		// 限制单帧推进量：读档/切后台恢复后 Game.elapsed 可能突然很大，避免时间线被跳帧甚至瞬间结束
		time += Math.min( Game.elapsed, 0.1f );
		float t = time / DURATION;
		if (t >= 1f) {
			finish();
			killAndErase();
			return;
		}

		veil.setTime( time );
		veil.setProgress( t );

		// ---------- 赛博故障标题（PNG） ----------
		float titleFade = smooth( 0.06f, 0.14f, t );
		float glitch = t < CUT_AT
				? 0.35f + 0.35f * (0.5f + 0.5f * (float)Math.sin( time * 17f ))
					* (0.5f + 0.5f * (float)Math.sin( time * 7.3f ))
				: 1.0f;
		float cut = smooth( CUT_AT, CUT_END, t );
		title.setParams( time, glitch, cut, titleFade );

		// 小文本仍纯文本渲染；在 Boss 斩开标题时淡出
		subtitle.alpha( smooth( 0.10f, 0.22f, t ) * (1f - smooth( 0.28f, 0.36f, t )) );

		// ---------- Bzmdr 现身并斩开标题 ----------
		if (!revealed && t >= CUT_AT) {
			revealed = true;
			if (boss != null && boss.sprite != null) {
				boss.sprite.visible = true;
				boss.playIntroSlash();
				Camera.main.shake( 0.5f, 0.35f );
			}
		}

		// ---------- 从天而降，落到指定坐标（boss.pos = 312） ----------
		// 注意：屏幕 y 向下为正；起点要在目标点“上方”，所以用 baseBossY - 偏移，
		// 随 dropT→1 回到 baseBossY（此前写成 +偏移，视觉上会变成从下往上跳）。
		if (revealed && boss != null && boss.sprite != null) {
			float dropT = smooth( CUT_AT, LAND_AT, t );
			boss.sprite.y = baseBossY - DROP_OFFSET * (1f - dropT);
		}

		// ---------- 落地：显示 Boss 血条 + 落地拔刀（2.0s）+ 紫色死亡光环（无全屏闪屏） ----------
		// 血条在落地时就显示；拔刀 2.0s（2.70s→4.70s）期间没有任何全屏闪屏；
		// 拔刀完成后触发震屏/音效（见 FLASH_AT），之后再停约 1s（期间玩家不可行动、镜头留在 Boss），
		// 到本演出结束（finishIntro）才把镜头还给玩家并正式开战。
		if (!landed && t >= LAND_AT) {
			landed = true;
			if (boss != null && boss.sprite != null) {
				boss.sprite.y = baseBossY;
				boss.playIntroUnsheathe();
				// 先显示 Boss 血条/封门（不触发 bossReady/震屏；那些留到 finishIntro 正式开战）
				boss.showHealthBarEarly();
				// 围绕 Boss 的紫色死亡光环持续到停驻结束（约 2s）
				BzmdrSkillFx.burstRing( boss.pos, 0f, 2.2f, 2.0f );
			}
			// 落地轻震（不遮动画）
			Camera.main.shake( 0.5f, 0.4f );
		}

		// ---------- 拔刀完成：强震屏/音效/紫色光环（避开拔刀动画；不做全屏闪屏，避免伤眼） ----------
		if (!flashed && t >= FLASH_AT) {
			flashed = true;
			Camera.main.shake( 1.2f, 0.8f );
			Sample.INSTANCE.play( Assets.Sounds.RAY, 0.9f );
			if (boss != null && boss.sprite != null) {
				BzmdrSkillFx.burstRing( boss.pos, 0f, 2.2f, 0.8f );
			}
		}

		// ---------- 镜头与可见性 ----------
		if (boss != null && boss.sprite != null && Dungeon.level != null) {
			if (revealed) {
				if (boss.pos >= 0 && boss.pos < Dungeon.level.heroFOV.length) {
					Dungeon.level.heroFOV[boss.pos] = true;
				}
				boss.sprite.visible = true;
			} else {
				boss.sprite.visible = false;
			}
			Camera.main.panTo( bossFocus, CAMERA_INTENSITY );
		}
	}

	@Override
	public void kill() {
		// 场景切换/特效被强杀时也要放行回调，避免关卡永远等不到开场结束
		finish();
		super.kill();
	}

	@Override
	public void destroy() {
		finish();
		super.destroy();
	}

	/** 保证结束回调只执行一次，并恢复 Boss 的 y 偏移/可见性（被打断时也不留下悬空/隐藏）。 */
	private void finish() {
		if (finished) return;
		finished = true;
		if (boss != null && boss.sprite != null) {
			boss.sprite.y = baseBossY;
			boss.sprite.visible = true;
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

	/** 赛博故障标题图片：{@link BzmdrGlitchShader} 承载（不再使用文本渲染）。 */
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

	/** 全屏底幕：白色矩形 + {@link BzmdrIntroShader} 程序化绘制全部效果。 */
	private static class Veil extends Image {

		private float time;
		private float progress;

		Veil( float w, float h ) {
			super( Assets.Interfaces.WHITE_RECT );
			width = w;
			height = h;
			x = 0f;
			y = 0f;
			updateVertices();
			visible = true;
		}

		void setTime( float value ) {
			time = value;
		}

		void setProgress( float value ) {
			progress = value;
		}

		@Override
		public void draw() {
			// 普通 alpha 混合：暗幕压暗场景，亮部覆盖其上
			Blending.setNormalMode();
			super.draw();
		}

		@Override
		protected NoosaScript script() {
			BzmdrIntroShader shader = BzmdrIntroShader.get();
			// ShaderScript 的相机缓存不会被 Game 每帧重置，必须手动刷新
			shader.resetCamera();
			shader.setTime( time );
			shader.setProgress( progress );
			shader.setSize( width, height );
			return shader;
		}
	}
}
