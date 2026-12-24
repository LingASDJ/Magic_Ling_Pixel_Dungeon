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
 * 墨菲斯（墨菲厄斯 / Morpheus · 梦神 / 梦境的剧团长）开场演出
 * ——“梦雾入梦 → 梦境剧场开幕 → 梦神在聚光灯下显形 → 谢幕醒来”。
 *
 * <p>墨菲斯是游戏中唯一的外神级 Boss，也是希腊神话中的梦神；在本作中祂是古堡剧院的剧团长。
 * 演出刻意与 BZMDR 的出场区分：BZMDR 是“命运纺轮 + 魂流 + 故障标题斩裂 + 从天而降落地拔刀 + 空间斩”；
 * 墨菲斯则是“梦雾中合拢的梦幕 → 紫绒幕布向两侧拉开（演出开幕）→ 星海、弯月、梦泡、星云与梦涡构成的梦境舞台
 * → 追光与梦窗中梦神由虚到实显形 → 幕布合拢谢幕、梦醒回到现实”。
 * 没有故障/切片/斩裂，也没有高空坠落与落地冲击；保留星海/弯月/梦泡/星云/梦涡等梦境元素，调色与关卡现有
 * 的 GalaxyBackGround 星系背景一致，不替换现有梦境玩法与背景。
 *
 * <p>演出流程（{@link #DURATION} 7.6 秒）：
 * <ol>
 *   <li>现实场景上，紫色梦雾自四周涌起，闭合的梦幕/台口淡入（尚未开幕）；</li>
 *   <li>梦幕向两侧拉开（演出开幕），露出星海舞台、弯月、梦泡、星云、梦涡、脚灯与追光；镜头此时才移向墨菲斯；</li>
 *   <li>标题 PNG（{@link Assets.Interfaces#Morpheus_Title}）由星尘凝聚显现
 *       （{@link MorphsTitleShader}），副标题纯文本淡入（读 {@code intro_subtitle}）；</li>
 *   <li>舞台中央的梦窗/聚光打开，墨菲斯自梦窗中原地<b>由虚到实浮现</b>并轻微上升到位；</li>
 *   <li>梦幕合拢谢幕，标题散作星尘，梦境与梦雾淡去，退回现实场景；</li>
 *   <li>演出结束后由关卡 {@code finishIntro()} 接管：墨菲斯喊出台词并进入正式战斗
 *       （封门、生成四座塔、分配血条、镜头回到玩家并解锁）。</li>
 * </ol>
 *
 * <p>Boss 实体在进入关卡时已生成并放置；本演出在 REVEAL 时刻才显示它并让其从原位下方浮起。
 * 演出期间镜头先保持玩家视角、待梦幕拉开/入梦后再聚焦墨菲斯。生命周期保证：update 播完或 kill/destroy 时
 * 只调用一次 {@code onFinish}，并恢复 Boss 的 y 偏移/透明度/可见性。
 */
public class MorphsIntroFx extends Group {

	/**
	 * 总时长（秒）；与着色器时间线（uProgress）对应。
	 * 时间线：梦雾/闭合梦幕（0.00~0.10）→ 幕布拉开/梦境舞台（0.10~0.30）→ 标题凝聚（0.28~0.48）→
	 * 梦神显形（0.46~0.62）→ 幕布合拢谢幕（0.64~0.86）→ 梦境/梦雾散尽（0.86~0.99）。
	 */
	public static final float DURATION = 7.6f;

	/** 标题开始由星尘凝聚的时刻（2.13s）。 */
	private static final float TITLE_IN_START = 0.28f;
	/** 标题完全凝聚清晰的时刻（3.65s）。 */
	private static final float TITLE_IN_END = 0.48f;
	/** 标题开始散作星尘（谢幕）的时刻（4.86s）。 */
	private static final float TITLE_OUT_START = 0.64f;
	/** 标题完全散尽的时刻（6.08s）。 */
	private static final float TITLE_OUT_END = 0.80f;

	/** 副标题淡入/淡出的时间比例。 */
	private static final float SUB_IN_START = 0.38f;
	private static final float SUB_IN_END = 0.50f;
	private static final float SUB_OUT_START = 0.64f;
	private static final float SUB_OUT_END = 0.74f;

	/** 墨菲斯开始自梦窗中浮现的时刻（3.65s）。 */
	private static final float REVEAL_AT = 0.48f;
	/** 墨菲斯完全实体化、落到原位的时刻（4.71s）。 */
	private static final float REVEAL_END = 0.62f;

	/** 梦幕拉开、入梦后镜头才开始移向墨菲斯（此前保持玩家视角，看到梦雾与闭合梦幕）。 */
	private static final float CAMERA_START = 0.06f;

	/** 墨菲斯从原位下方浮起的像素距离（向上浮现，不是从天而降）。 */
	private static final float RISE_OFFSET = 18f;

	/** 镜头拉向墨菲斯的强度（越大越快；1/intensity 秒量级收敛）。 */
	private static final float CAMERA_INTENSITY = 2.2f;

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
	 * 播放一次开场演出（要求墨菲斯已生成并放置在场上）。
	 *
	 * @param onFinish 结束（或被打断）时回调，保证只调用一次
	 * @param boss     场上墨菲斯；演出期间负责镜头聚焦、由虚到实显形
	 * @return 演出实例；场景未就绪时返回 null（调用方应立即走结束流程）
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

		// 屏幕坐标：整场演出覆盖在场景与 UI 之上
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
		// 暖金/月白副标题：与紫绒幕布、金色台口和粉色标题协调，同时保持舞台报幕的感觉
		subtitle.hardlight( 0xF2DFC4 );
		subtitle.align( RenderedTextBlock.CENTER_ALIGN );
		add( subtitle );

		// 开场构图：标题均靠上（竖屏也要避开画面中央梦窗中显形的墨菲斯，所以不放屏幕中部）；
		// 副标题紧随标题下方。
		boolean portrait = w < h;
		float titleY = Math.round( h * (portrait ? 0.19f : 0.17f) );
		title.setPos( Math.round( (w - targetW) / 2f ), titleY );
		// 副描述紧跟在标题下方约 7% 屏高，竖屏限制在 86% 屏高以内
		float subtitleY = Math.round( Math.min( h * (portrait ? 0.86f : 0.90f),
				titleY + targetH + h * 0.07f ) );
		subtitle.setPos( Math.round( (w - subtitle.width()) / 2f ), subtitleY );
		subtitle.alpha( 0f );
		title.setParams( 0f, 0f, 0f, 0f );

		// Boss：开场时隐藏；记录其原始 y 与聚焦点，供显形/结束还原。
		// 注意：这里不立即把镜头拉向 Boss，先让玩家看到梦雾与闭合梦幕，入梦/开幕后再移动镜头。
		if (boss != null && boss.sprite != null) {
			bossFocus = boss.sprite.center();
			baseBossY = boss.sprite.y;
			boss.sprite.visible = false;
			boss.sprite.alpha( 0f );
		} else {
			bossFocus = new PointF( w / 2f, h / 2f );
			baseBossY = 0f;
		}

		// 梦幕/入梦的摇篮曲（与 BZMDR 的 CHARGEUP 开场区分）
		Sample.INSTANCE.play( Assets.Sounds.LULLABY, 0.85f );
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

		// ---------- 梦境标题（PNG）：凝聚显现 → 谢幕散作星尘 ----------
		float titleFade = smooth( 0.24f, 0.32f, t ) * (1f - smooth( 0.84f, 0.92f, t ));
		float reveal = smooth( TITLE_IN_START, TITLE_IN_END, t );
		float dissolve = smooth( TITLE_OUT_START, TITLE_OUT_END, t );
		title.setParams( time, reveal, dissolve, titleFade );

		// 副标题：标题凝聚后淡入，谢幕前淡出
		subtitle.alpha( smooth( SUB_IN_START, SUB_IN_END, t )
				* (1f - smooth( SUB_OUT_START, SUB_OUT_END, t )) );

		// ---------- 镜头：先保留玩家视角，梦幕拉开/入梦后再缓缓聚焦墨菲斯 ----------
		if (t >= CAMERA_START && boss != null && boss.sprite != null) {
			Camera.main.panTo( bossFocus, CAMERA_INTENSITY );
		}

		// ---------- 墨菲斯自梦窗中由虚到实浮现 ----------
		if (!revealed && t >= REVEAL_AT) {
			revealed = true;
			if (boss != null && boss.sprite != null) {
				boss.sprite.visible = true;
			}
		}

		// 由原位下方浮起：屏幕 y 向下为正，所以起点在目标点下方（baseBossY + 偏移），
		// 随浮现进度回到 baseBossY；alpha 同步由 0 到 1（“从梦中凝实”）。
		if (revealed && boss != null && boss.sprite != null) {
			float rise = smooth( REVEAL_AT, REVEAL_END, t );
			boss.sprite.y = baseBossY + RISE_OFFSET * (1f - rise);
			boss.sprite.alpha( rise );
		}

		// ---------- 实体化完成：轻震 + 魔法微光音效（无落地冲击/无斩击） ----------
		if (!revealDone && t >= REVEAL_END) {
			revealDone = true;
			if (boss != null && boss.sprite != null) {
				boss.sprite.y = baseBossY;
				boss.sprite.alpha( 1f );
			}
			Camera.main.shake( 0.45f, 0.35f );
			Sample.INSTANCE.play( Assets.Sounds.MELD, 0.80f );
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

	/** 梦境标题图片：{@link MorphsTitleShader} 承载（不使用文本渲染）。 */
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

	/** 全屏底幕：白色矩形 + {@link MorphsIntroShader} 程序化绘制梦境剧场（梦雾/梦幕开合/星海舞台/追光/谢幕）。 */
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
			// 普通 alpha 混合：梦幕/梦境舞台覆盖场景，梦窗处透出 Boss，谢幕时整层淡出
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
