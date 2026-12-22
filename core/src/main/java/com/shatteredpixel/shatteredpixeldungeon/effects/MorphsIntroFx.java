package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.hollow.Morphs;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.MorphsIntroShader;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.MorphsTitleShader;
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
 * 墨菲斯（墨菲厄斯 / Morpheus · 古堡的东道主 / 梦神）梦魇开场
 * ——“梦魇入梦 → 古堡在梦中苏醒 → 群眼与血月 → 梦神自巨眼竖瞳中降临 → 梦醒收束”。
 *
 * <p>墨菲斯是古堡真正的东道主、不可名状的外神，也是希腊神话中的梦神。祂的登场并不温柔，
 * 而是一场将玩家拖入祂领域的噩梦：BZMDR 是“命运纺轮 + 魂流 + 故障标题斩裂 + 从天而降落地拔刀 + 空间斩”；
 * 墨菲斯则是“紫黑梦雾 → 哥特古堡尖塔在噩梦中升起、猩红窗眼与黑暗中的群眼睁开 → 血月蚀空、星海被梦涡拖入中央
 * → 巨眼睁开，竖瞳中墨菲斯由虚到实降临 → 巨眼闭合、古堡沉入黑雾，梦醒回到现实”。
 * 保留星海/弯月/梦泡/星云/梦涡等现有梦境语汇，但整体异化为血月、梦瞳与巨眼的噩梦；不替换关卡现有
 * GalaxyBackGround 与梦境玩法。
 *
 * <p>开场流程（{@link #DURATION} 7.6 秒）：
 * <ol>
 *   <li>现实暗下，紫黑梦雾与零星星点渗入，血月与梦涡开始显现；</li>
 *   <li>古堡尖塔在黑雾中升起，猩红窗眼睁开；黑暗中的群眼陆续睁开；镜头移向墨菲斯；</li>
 *   <li>标题 PNG（{@link Assets.Interfaces#Morpheus_Title}）在墨焰/黑雾中凝聚（{@link MorphsTitleShader}），
 *       副标题（读 {@code intro_subtitle}）淡入；</li>
 *   <li>画面中央的巨眼睁开，竖瞳中墨菲斯原地<b>由虚到实浮现</b>并上升到位；</li>
 *   <li>巨眼闭合、古堡与梦涡沉没，标题燃尽为余烬，黑雾散去回到现实；</li>
 *   <li>开场结束后由关卡 {@code finishIntro()} 接管：墨菲斯喊出台词并进入正式战斗
 *       （封门、生成四座塔、分配血条、镜头回到玩家并解锁）。</li>
 * </ol>
 *
 * <p>Boss 实体在进入关卡时已生成并放置；本开场在 REVEAL 时刻才显示它并让其从原位下方升起。
 * 期间镜头先保持玩家视角、待噩梦成形后再聚焦墨菲斯。生命周期保证：update 播完或 kill/destroy 时只调用一次
 * {@code onFinish}，并恢复 Boss 的 y 偏移/透明度/可见性。
 */
public class MorphsIntroFx extends Group {

	/**
	 * 总时长（秒）；与着色器时间线（uProgress）对应。
	 * 时间线：梦雾/噩梦成形（0.00~0.30）→ 标题凝聚（0.24~0.42）→ 巨眼睁开/墨菲斯降临（0.46~0.64）→
	 * 巨眼闭合/墨菲斯隐没（0.74~0.89）→ 噩梦散尽（0.88~0.995）。
	 */
	public static final float DURATION = 7.6f;

	/** 标题开始由黑雾/余烬凝聚的时刻（1.82s）。 */
	private static final float TITLE_IN_START = 0.24f;
	/** 标题完全凝聚清晰的时刻（3.19s）。 */
	private static final float TITLE_IN_END = 0.42f;
	/** 标题开始被墨焰燃尽的时刻（5.17s）。 */
	private static final float TITLE_OUT_START = 0.68f;
	/** 标题完全燃尽的时刻（6.38s）。 */
	private static final float TITLE_OUT_END = 0.84f;

	/** 副标题淡入/淡出的时间比例。 */
	private static final float SUB_IN_START = 0.32f;
	private static final float SUB_IN_END = 0.44f;
	private static final float SUB_OUT_START = 0.68f;
	private static final float SUB_OUT_END = 0.78f;

	/** 墨菲斯开始自巨眼竖瞳中浮现的时刻（3.65s）。 */
	private static final float REVEAL_AT = 0.48f;
	/** 墨菲斯完全实体化、升到原位的时刻（4.86s）。 */
	private static final float REVEAL_END = 0.64f;

	/** 噩梦成形后镜头开始移向墨菲斯（此前保留玩家视角，看梦雾与古堡升起）。 */
	private static final float CAMERA_START = 0.06f;

	/** 墨菲斯自巨眼竖瞳深处升起的像素距离（从下方降临）。 */
	private static final float RISE_OFFSET = 26f;

	/** 镜头拉向墨菲斯的强度（越大越快；1/intensity 秒量级收敛）。 */
	private static final float CAMERA_INTENSITY = 2.5f;

	private final Veil veil;
	private final DreamTitle title;
	private final RenderedTextBlock subtitle;
	private final Morphs boss;

	private final PointF bossFocus;
	private final float baseBossY;

	private Runnable onFinish;
	private float time;
	private boolean finished;
	private boolean revealed;
	private boolean revealDone;

	/**
	 * 播放一次梦魇开场（要求墨菲斯已生成并放置在场上）。
	 *
	 * @param onFinish 结束（或被打断）时回调，保证只调用一次
	 * @param boss     场上墨菲斯；开场期间负责镜头聚焦、由虚到实显形
	 * @return 开场实例；场景未就绪时返回 null（调用方应立即走结束流程）
	 */
	public static MorphsIntroFx play( Runnable onFinish, Morphs boss ) {
		if (GameScene.scene == null || PixelScene.uiCamera == null) {
			return null;
		}
		MorphsIntroFx fx = new MorphsIntroFx( onFinish, boss );
		GameScene scene = GameScene.scene;
		scene.add( fx );
		scene.bringToFront( fx );
		return fx;
	}

	private MorphsIntroFx( Runnable onFinish, Morphs boss ) {
		this.onFinish = onFinish;
		this.boss = boss;

		// 屏幕坐标：整场开场覆盖在场景与 UI 之上
		camera = PixelScene.uiCamera;
		float w = PixelScene.uiCamera.width;
		float h = PixelScene.uiCamera.height;

		veil = new Veil( w, h );
		add( veil );

		// 梦境标题：直接显示 PNG（Assets.Interfaces.Morpheus_Title）
		title = new DreamTitle( Assets.Interfaces.Morpheus_Title );
		float texW = Math.max( 1f, title.width );
		float texH = Math.max( 1f, title.height );
		// 标题占比约为屏幕宽度 42%（高度不超过屏幕 35%）
		float targetW = Math.max( 1f, w * 0.42f );
		float targetH = texH * (targetW / texW);
		if (targetH > h * 0.35f) {
			targetH = h * 0.35f;
			targetW = texW * (targetH / texH);
		}
		title.setDisplaySize( targetW, targetH );
		add( title );

		// 副标题纯文本渲染
		String subText = Messages.get( Morphs.class, "intro_subtitle" );
		subtitle = PixelScene.renderTextBlock( subText, 12 );
		// 尸白/暗红副标题：与外神梦魇、血月和巨眼协调，同时保持可读
		subtitle.hardlight( 0xEAD6CE );
		subtitle.align( RenderedTextBlock.CENTER_ALIGN );
		add( subtitle );

		// 开场构图：标题靠上，副标题置于画面下方（避开中央巨眼/竖瞳与墨菲斯），像古堡门楣上的铭文。
		boolean portrait = w < h;
		float titleY = Math.round( h * (portrait ? 0.19f : 0.17f) );
		title.setPos( Math.round( (w - targetW) / 2f ), titleY );
		float subtitleY = Math.round( h * (portrait ? 0.86f : 0.88f) );
		subtitle.setPos( Math.round( (w - subtitle.width()) / 2f ), subtitleY );
		subtitle.alpha( 0f );
		title.setParams( 0f, 0f, 0f, 0f );

		// Boss：开场时隐藏；记录其原始 y 与聚焦点，供巨眼显形/结束还原。
		// 这里不立即把镜头拉向 Boss，先让玩家看到梦雾与古堡在噩梦中升起，再移向墨菲斯。
		if (boss != null && boss.sprite != null) {
			bossFocus = boss.sprite.center();
			baseBossY = boss.sprite.y;
			boss.sprite.visible = false;
			boss.sprite.alpha( 0f );
		} else {
			bossFocus = new PointF( w / 2f, h / 2f );
			baseBossY = 0f;
		}

		// 梦魇降临的低频蓄势（与后续 GHOST / MELD 音效配合，替代原先温柔的摇篮曲）
		Sample.INSTANCE.play( Assets.Sounds.CHARGEUP, 0.72f );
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

		// ---------- 外神标题（PNG）：黑雾凝聚 → 墨焰燃尽 ----------
		float titleFade = smooth( 0.20f, 0.28f, t ) * (1f - smooth( 0.86f, 0.94f, t ));
		float reveal = smooth( TITLE_IN_START, TITLE_IN_END, t );
		float dissolve = smooth( TITLE_OUT_START, TITLE_OUT_END, t );
		title.setParams( time, reveal, dissolve, titleFade );

		// 副标题：标题凝聚后淡入，梦醒前淡出
		subtitle.alpha( smooth( SUB_IN_START, SUB_IN_END, t )
				* (1f - smooth( SUB_OUT_START, SUB_OUT_END, t )) );

		// ---------- 镜头：先保留玩家视角，噩梦成形/巨眼睁开前再压向墨菲斯 ----------
		if (t >= CAMERA_START && boss != null && boss.sprite != null) {
			Camera.main.panTo( bossFocus, CAMERA_INTENSITY );
		}

		// ---------- 巨眼睁开：墨菲斯自竖瞳中由虚到实降临 ----------
		if (!revealed && t >= REVEAL_AT) {
			revealed = true;
			if (boss != null && boss.sprite != null) {
				boss.sprite.visible = true;
			}
			// 巨眼撑开/梦神降临：震屏 + 幽鸣（不是落地，也不是斩击）
			Camera.main.shake( 0.85f, 0.55f );
			Sample.INSTANCE.play( Assets.Sounds.GHOST, 0.80f );
		}

		// 自竖瞳/深渊下方升起：屏幕 y 向下为正，所以起点在目标点下方（baseBossY + 偏移），
		// 随降临进度回到 baseBossY；alpha 同步由 0 到 1（“从噩梦中凝实”）。
		if (revealed && boss != null && boss.sprite != null) {
			float rise = smooth( REVEAL_AT, REVEAL_END, t );
			boss.sprite.y = baseBossY + RISE_OFFSET * (1f - rise);
			boss.sprite.alpha( rise );
		}

		// ---------- 实体化完成：沉重震屏 + 暗金梦光音效（无落地冲击/无斩击） ----------
		if (!revealDone && t >= REVEAL_END) {
			revealDone = true;
			if (boss != null && boss.sprite != null) {
				boss.sprite.y = baseBossY;
				boss.sprite.alpha( 1f );
			}
			Camera.main.shake( 1.15f, 0.60f );
			Sample.INSTANCE.play( Assets.Sounds.MELD, 0.85f );
		}

		// ---------- 可见性 ----------
		if (boss != null && boss.sprite != null && Dungeon.level != null) {
			if (revealed) {
				if (boss.pos >= 0 && boss.pos < Dungeon.level.heroFOV.length) {
					Dungeon.level.heroFOV[boss.pos] = true;
				}
				boss.sprite.visible = true;
			} else {
				boss.sprite.visible = false;
			}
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

	/** 保证结束回调只执行一次，并恢复 Boss 的 y 偏移/透明度/可见性（被打断时也不留下悬空/隐藏）。 */
	private void finish() {
		if (finished) return;
		finished = true;
		if (boss != null && boss.sprite != null) {
			boss.sprite.y = baseBossY;
			boss.sprite.alpha( 1f );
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

	/** 外神标题图片：{@link MorphsTitleShader} 承载（不使用文本渲染）。 */
	private static class DreamTitle extends Image {

		private float time;
		private float reveal;
		private float dissolve;
		private float fade;

		DreamTitle( String asset ) {
			super( asset );
		}

		void setDisplaySize( float w, float h ) {
			width = w;
			height = h;
			updateVertices();
		}

		void setParams( float time, float reveal, float dissolve, float fade ) {
			this.time = time;
			this.reveal = reveal;
			this.dissolve = dissolve;
			this.fade = fade;
			visible = fade > 0.001f && dissolve < 0.999f;
		}

		@Override
		public void draw() {
			Blending.setNormalMode();
			super.draw();
		}

		@Override
		protected NoosaScript script() {
			MorphsTitleShader shader = MorphsTitleShader.get();
			shader.resetCamera();
			shader.setTime( time );
			shader.setSize( width, height );
			shader.setReveal( reveal );
			shader.setDissolve( dissolve );
			shader.setFade( fade );
			return shader;
		}
	}

	/** 全屏遮罩：白色矩形 + {@link MorphsIntroShader} 程序化绘制外神梦魇（梦涡/血月/古堡/群眼/巨眼竖瞳）。 */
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
			// 普通 alpha 混合：噩梦覆盖场景，巨眼竖瞳处透出 Boss，梦醒时整层淡出
			Blending.setNormalMode();
			super.draw();
		}

		@Override
		protected NoosaScript script() {
			MorphsIntroShader shader = MorphsIntroShader.get();
			// ShaderScript 的相机缓存不会被 Game 每帧重置，必须手动刷新
			shader.resetCamera();
			shader.setTime( time );
			shader.setProgress( progress );
			shader.setSize( width, height );
			return shader;
		}
	}
}
