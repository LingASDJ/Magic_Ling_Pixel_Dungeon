package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.hollow.Morphs;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.MorphsIntroShader;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.MorphsTitleShader;
import com.shatteredpixel.shatteredpixeldungeon.levels.hollow.MorpheusBossLevel;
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
 * 墨菲斯（墨菲厄斯 / Morpheus · 梦神 · 古堡东道主）开场演出
 * ——<b>宇宙中的剧场开幕式</b>。
 *
 * <p>星海为幕，金紫丝绒帷幕向两侧拉开，顶部帷幔与底部脚灯构成剧场台口；舞台中央的“开场之眼”
 * 是一只宇宙巨眼，开幕时瞳孔在眼眶内乱转，像在打量剧场与观众。
 * 随后四塔按序登场（{@link MorpheusBossLevel#spawnIntroTower(int)} 逐座生成，镜头逐一推近，
 * 巨眼的圆形瞳孔成为舞台窗口），最后梦神墨菲斯在窗口中央由虚到实降临，谢幕时巨眼闭合、舞台淡出。
 *
 * <p>与 BZMDR 的出场刻意区分：BZMDR 是“命运纺轮 + 魂流 + 故障标题斩裂 + 从天而降落地拔刀 + 空间斩”；
 * 本场是剧场开幕式，使用帷幕/帷幔/聚光灯/脚灯/巨眼与星海舞台，没有故障标题、斩裂、坠落或斩击；
 * 四塔也不是在开场结束后才一次性出现，而是作为演出的一部分相继登台。
 *
 * <p>演出流程（{@link #DURATION} 9.6 秒）：
 * <ol>
 *   <li>星海舞台与金紫帷幕渐入，左右帷幕拉开，巨眼睁开；</li>
 *   <li>标题 PNG（{@link Assets.Interfaces#Morpheus_Title}）在星辉中凝聚，副标题（读 {@code intro_subtitle}）
 *       淡入，像剧场门楣上的铭牌；</li>
 *   <li>开场之眼的瞳孔乱转；</li>
 *   <li>四塔按序登台：每座塔在对应时刻生成、由虚到实升起，镜头推近该塔，瞳孔成为圆形舞台窗口；</li>
 *   <li>梦神墨菲斯在窗口中央由虚到实降临；</li>
 *   <li>谢幕：巨眼闭合、标题散作星尘、舞台淡出；随后由关卡 {@code finishIntro()} 接管：
 *       墨菲斯喊出台词、封门、补齐未登场的塔/核心/警报陷阱、分配血条、镜头回到玩家并解锁。</li>
 * </ol>
 *
 * <p>竖屏适配：标题/副标题的占比与位置按横竖屏分别计算；着色器内部对巨眼、帷幕、帷幔、脚灯与舞台做竖屏适配。
 * 生命周期保证：update 播完或 kill/destroy 时只调用一次 {@code onFinish}，并恢复 Boss 与已登场塔的
 * y 偏移/透明度/可见性。
 */
public class MorphsIntroFx extends Group {

	/**
	 * 总时长（秒）；与着色器时间线（uProgress）对应。
	 * 时间线：帷幕拉开/巨眼睁开（0.08~0.26）→ 瞳孔乱转（0.15~0.415）→
	 * 四塔依次登台（0.42~0.86，每塔 0.11）→ 墨菲斯登场（0.86~0.94）→ 谢幕淡出（0.95~1.00）。
	 */
	public static final float DURATION = 9.6f;

	/** 标题开始由星辉凝聚/开始谢幕散作星尘的时刻。 */
	private static final float TITLE_IN_START = 0.14f;
	private static final float TITLE_IN_END = 0.30f;
	private static final float TITLE_OUT_START = 0.86f;
	private static final float TITLE_OUT_END = 0.95f;

	/** 副标题淡入/淡出的时间比例。 */
	private static final float SUB_IN_START = 0.18f;
	private static final float SUB_IN_END = 0.32f;
	private static final float SUB_OUT_START = 0.86f;
	private static final float SUB_OUT_END = 0.95f;

	/** 四塔依次登台的时间比例：0.42 起每 0.11 一座，共四座，0.86 结束。 */
	private static final int TOWER_COUNT = 4;
	private static final float TOWER_START = 0.42f;
	private static final float TOWER_STAGE = 0.11f;
	private static final float TOWER_END = TOWER_START + TOWER_STAGE * TOWER_COUNT;

	/** 提前一点把镜头移向第一座塔，让舞台窗口打开时塔已在接近画面中心。 */
	private static final float TOWER_CAMERA_START = TOWER_START - 0.02f;

	/**
	 * 剧场开场阶段把镜头移向墨菲斯所在区域：帷幕拉开后舞台透出真实星系背景，
	 * 镜头先落到星系/巨眼所在的舞台中央（墨菲斯此时仍隐藏），避免玩家入口处的角色入镜。
	 */
	private static final float OPEN_CAMERA_START = 0.02f;
	private static final float OPEN_CAMERA_INTENSITY = 2.8f;

	/** 墨菲斯在舞台窗口中央由虚到实降临的时间比例。 */
	private static final float REVEAL_AT = TOWER_END;
	private static final float REVEAL_END = 0.94f;

	/** 塔与墨菲斯自原位下方升起的像素距离。 */
	private static final float TOWER_RISE_OFFSET = 16f;
	private static final float BOSS_RISE_OFFSET = 26f;

	/** 镜头推近四塔/墨菲斯的强度（越大越快）。 */
	private static final float TOWER_CAMERA_INTENSITY = 4.8f;
	private static final float BOSS_CAMERA_INTENSITY = 5.0f;

	private final Veil veil;
	private final DreamTitle title;
	private final RenderedTextBlock subtitle;
	private final Morphs boss;
	private final MorpheusBossLevel level;

	private final PointF bossFocus;
	private final float baseBossY;

	/** 四塔：场上引用、初始 y、初始聚焦点（仅用于开场镜头与显形动画）。 */
	private final Mob[] towers = new Mob[TOWER_COUNT];
	private final float[] towerBaseY = new float[TOWER_COUNT];
	private final PointF[] towerFocus = new PointF[TOWER_COUNT];

	private Runnable onFinish;
	private float time;
	private boolean finished;
	private boolean revealed;
	private boolean revealDone;

	/**
	 * 播放一次宇宙剧场开幕式（要求墨菲斯已生成并放置在场上）。
	 *
	 * @param onFinish 结束（或被打断）时回调，保证只调用一次
	 * @param boss     场上墨菲斯；开场期间负责镜头聚焦、由虚到实显形
	 * @param level    墨菲斯 Boss 层；负责在开场中按序生成四塔（不提前加入 Actor）
	 * @return 演出实例；场景未就绪时返回 null（调用方应立即走结束流程）
	 */
	public static MorphsIntroFx play( Runnable onFinish, Morphs boss, MorpheusBossLevel level ) {
		if (GameScene.scene == null || PixelScene.uiCamera == null) {
			return null;
		}
		MorphsIntroFx fx = new MorphsIntroFx( onFinish, boss, level );
		GameScene scene = GameScene.scene;
		scene.add( fx );
		scene.bringToFront( fx );
		return fx;
	}

	private MorphsIntroFx( Runnable onFinish, Morphs boss, MorpheusBossLevel level ) {
		this.onFinish = onFinish;
		this.boss = boss;
		this.level = level;

		// 屏幕坐标：整场开场覆盖在场景与 UI 之上
		camera = PixelScene.uiCamera;
		float w = PixelScene.uiCamera.width;
		float h = PixelScene.uiCamera.height;
		boolean portrait = w < h;

		veil = new Veil( w, h );
		add( veil );

		// 剧场标题（PNG）：直接显示 Assets.Interfaces.Morpheus_Title
		title = new DreamTitle( Assets.Interfaces.Morpheus_Title );
		float texW = Math.max( 1f, title.width );
		float texH = Math.max( 1f, title.height );
		// 横屏/竖屏分别取宽度占比：横屏避免标题压住巨眼上缘，竖屏适当放大便于阅读
		float targetW = Math.max( 1f, w * (portrait ? 0.58f : 0.38f) );
		float targetH = texH * (targetW / texW);
		float maxTitleH = h * (portrait ? 0.20f : 0.26f);
		if (targetH > maxTitleH) {
			targetH = maxTitleH;
			targetW = texW * (targetH / texH);
		}
		title.setDisplaySize( targetW, targetH );
		add( title );

		// 副标题纯文本渲染：星海决战时刻
		String subText = Messages.get( Morphs.class, "intro_subtitle" );
		subtitle = PixelScene.renderTextBlock( subText, 14 );
		// 星月白/淡金：与宇宙剧场、金紫帷幕协调，同时保证可读
		subtitle.hardlight( 0xF2E6C8 );
		subtitle.align( RenderedTextBlock.CENTER_ALIGN );
		add( subtitle );

		// 开场构图：标题作为舞台门楣铭牌靠上，副标题置于画面下方；均避开中央巨眼与舞台窗口。
		float titleY = Math.round( h * (portrait ? 0.09f : 0.06f) );
		title.setPos( Math.round( (w - targetW) / 2f ), titleY );
		float subtitleY = Math.round( h * (portrait ? 0.875f : 0.885f) );
		subtitle.setPos( Math.round( (w - subtitle.width()) / 2f ), subtitleY );
		subtitle.alpha( 0f );
		title.setParams( 0f, 0f, 0f, 0f );

		// Boss：开场时隐藏；记录其原始 y 与聚焦点，供墨菲斯登场/结束还原。
		// 镜头在帷幕拉开前先移向舞台中央（真实星系背景），四塔登台时逐一推近，最后推到墨菲斯。
		if (boss != null && boss.sprite != null) {
			bossFocus = boss.sprite.center();
			baseBossY = boss.sprite.y;
			boss.sprite.visible = false;
			boss.sprite.alpha( 0f );
		} else {
			bossFocus = new PointF( w / 2f, h / 2f );
			baseBossY = 0f;
		}

		// 剧场开幕的蓄势音（与后续逐塔 TELEPORT、墨菲斯 GHOST/MELD 配合）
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

		// ---------- 剧场门楣标题（PNG）：星辉凝聚 → 谢幕散作星尘 ----------
		float titleFade = smooth( 0.10f, 0.20f, t ) * (1f - smooth( 0.92f, 0.98f, t ));
		float reveal = smooth( TITLE_IN_START, TITLE_IN_END, t );
		float dissolve = smooth( TITLE_OUT_START, TITLE_OUT_END, t );
		title.setParams( time, reveal, dissolve, titleFade );

		// 副标题：星海决战时刻；标题凝聚后淡入，谢幕前淡出
		subtitle.alpha( smooth( SUB_IN_START, SUB_IN_END, t )
				* (1f - smooth( SUB_OUT_START, SUB_OUT_END, t )) );

		// 开场阶段（帷幕拉开/巨眼乱转）先把镜头移向舞台中央，让真实星系背景作为剧场背景
		if (t >= OPEN_CAMERA_START && t < TOWER_CAMERA_START) {
			Camera.main.panTo( bossFocus, OPEN_CAMERA_INTENSITY );
		}

		// ---------- 四塔依次登台 ----------
		int stage = towerStageAt( t );
		boolean towerWindow = t >= TOWER_CAMERA_START && t < TOWER_END;
		if (towerWindow) {
			int active = Math.max( 0, stage );
			Mob tower = ensureTower( active );
			if (tower != null && tower.sprite != null) {
				float u = (t - (TOWER_START + active * TOWER_STAGE)) / TOWER_STAGE;
				float rise = smooth( 0.18f, 0.62f, u );
				tower.sprite.y = towerBaseY[active] + TOWER_RISE_OFFSET * (1f - rise);
				tower.sprite.alpha( rise );
				Camera.main.panTo( towerFocus[active], TOWER_CAMERA_INTENSITY );
			}
		}

		// 已登场的塔保持可见并计入视野（开场期间不做 FOV 剔除）
		for (int i = 0; i < TOWER_COUNT; i++) {
			Mob tower = towers[i];
			if (tower != null && tower.sprite != null && Dungeon.level != null) {
				if (tower.pos >= 0 && tower.pos < Dungeon.level.heroFOV.length) {
					Dungeon.level.heroFOV[tower.pos] = true;
				}
				tower.sprite.visible = true;
			}
		}

		// ---------- 梦神墨菲斯在舞台窗口中央登场 ----------
		if (!revealed && t >= REVEAL_AT) {
			revealed = true;
			if (boss != null && boss.sprite != null) {
				boss.sprite.visible = true;
			}
			// 巨眼聚焦/梦神降临：震屏 + 幽鸣（不是落地，也不是斩击）
			Camera.main.shake( 0.85f, 0.55f );
			Sample.INSTANCE.play( Assets.Sounds.GHOST, 0.80f );
		}

		// 自原位下方升起：屏幕 y 向下为正，起点在目标点下方（baseBossY + 偏移），
		// 随登场进度回到 baseBossY；alpha 同步由 0 到 1（“从星海中凝实”）。
		if (revealed && boss != null && boss.sprite != null) {
			float rise = smooth( REVEAL_AT, REVEAL_END, t );
			boss.sprite.y = baseBossY + BOSS_RISE_OFFSET * (1f - rise);
			boss.sprite.alpha( rise );
		}

		// 塔登台结束后，镜头推近墨菲斯
		if (t >= REVEAL_AT && boss != null && boss.sprite != null) {
			Camera.main.panTo( bossFocus, BOSS_CAMERA_INTENSITY );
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

		// ---------- 墨菲斯可见性 ----------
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

	/** 当前处于第几座塔的登台时段（0..3）；不在四塔时段返回 -1。 */
	private int towerStageAt( float t ) {
		if (t < TOWER_START || t >= TOWER_END) {
			return -1;
		}
		return Math.min( TOWER_COUNT - 1, (int)((t - TOWER_START) / TOWER_STAGE) );
	}

	/**
	 * 确保第 index 座塔已在场上并初始化开场动画参数。
	 * 真正生成由关卡 {@link MorpheusBossLevel#spawnIntroTower(int)} 完成（只加入 mobs + 精灵，不加入 Actor）。
	 */
	private Mob ensureTower( int index ) {
		if (index < 0 || index >= TOWER_COUNT) {
			return null;
		}
		if (towers[index] != null) {
			return towers[index];
		}
		if (level == null) {
			return null;
		}
		Mob tower = level.spawnIntroTower( index );
		if (tower == null || tower.sprite == null) {
			return tower;
		}
		towers[index] = tower;
		// 先记录原始位置/聚焦点，再施加“自原位下方升起”的初始偏移
		towerBaseY[index] = tower.sprite.y;
		towerFocus[index] = tower.sprite.center();
		tower.sprite.alpha( 0f );
		tower.sprite.y = towerBaseY[index] + TOWER_RISE_OFFSET;
		tower.sprite.visible = true;
		Camera.main.shake( 0.30f, 0.22f );
		Sample.INSTANCE.play( Assets.Sounds.TELEPORT, 0.50f );
		return tower;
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

	/** 保证结束回调只执行一次，并恢复 Boss 与已登场塔的 y 偏移/透明度/可见性。 */
	private void finish() {
		if (finished) return;
		finished = true;
		for (int i = 0; i < TOWER_COUNT; i++) {
			Mob tower = towers[i];
			if (tower != null && tower.sprite != null) {
				tower.sprite.y = towerBaseY[i];
				tower.sprite.alpha( 1f );
				tower.sprite.visible = true;
			}
		}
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

	/** 剧场门楣标题图片：{@link MorphsTitleShader} 承载（不使用文本渲染）。 */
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

	/** 全屏遮罩：白色矩形 + {@link MorphsIntroShader} 程序化绘制宇宙剧场开幕式。 */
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
			// 普通 alpha 混合：剧院舞台覆盖场景，圆形舞台窗口处透出塔/墨菲斯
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
