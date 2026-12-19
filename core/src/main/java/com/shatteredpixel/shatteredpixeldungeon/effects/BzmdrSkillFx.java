package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.BzmdrSkillShader;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

/**
 * BZMDR 技能结算光效（紫色主题）：{@link BzmdrSkillShader} 的载体（世界坐标，覆盖技能范围）。
 *
 * <p>只负责“结算瞬间”的紫光：细紫光痕（十字/X 为横竖/对角细光，射线的细线）、
 * 圆形爆裂（矩形范围改为圆形爆裂，不画框）、细光环 + 内环 + 扩散环 + 中心爆闪；
 * 不再画“半透明范围填充 + 亮边框”的几何色块，视觉更贴近游戏内刀光/爆炸特效。
 * 范围预警仍全部使用游戏原始的 {@code ColorTargetedCell} 色块（由 BZMDR.showCells 负责），
 * 本类不提供逐格符印/预警符阵。
 *
 * <p>结算光效使用圆形光环/爆裂/细光痕（不追求与格子范围逐格贴合，准确范围始终由原始色块表示）；
 * 颜色固定为 {@link #PURPLE} / {@link #PURPLE_LIGHT}，不传颜色参数。
 */
public class BzmdrSkillFx extends Image {

	public static final int MODE_CROSS = 0;
	public static final int MODE_X = 1;
	public static final int MODE_RECT = 2;
	public static final int MODE_RING = 3;
	public static final int MODE_CONE = 4;
	public static final int MODE_RAYS = 5;
	public static final int MODE_RITE = 6;
	/** 1.4 剑气：像素对齐的紫色水波状弧形剑气（沿射线推进的月牙波纹），按实际预警射线的角度/长度绘制（最多 3 道）。 */
	public static final int MODE_SWORD_QI = 7;
	/** 命中处的短促紫色斩击弧光（参考 Roger 的 SwordSlashFx）：目标格中心、按角度斜切。 */
	public static final int MODE_SLASH_IMPACT = 8;
	/** 1.2 十方斩：强魔裂空（DimensionalRiftShader）风格的紫色空间撕裂十字。 */
	public static final int MODE_RIFT_CROSS = 9;
	/** 2.0 劲爆开头杀：5×5 范围震荡专用死亡法阵（方形边界 + 双冲击波 + 裂地 + 亡魂）。 */
	public static final int MODE_INTRO_SLAM = 10;
	/** 2.1 巡视：四象限轮巡闪现的传送特效（裂口/收缩扩散环/符文/鬼火）。 */
	public static final int MODE_PATROL = 11;
	/** 2.2 气爆斩：目标 3×5 矩形区域的交叉气刃 + 矩形冲击波 + 推进气浪。 */
	public static final int MODE_QI_BURST = 12;
	/** 2.3 流星：屏幕空间从左上角斜向飞向目标点的流星（BzmdrMeteorFx 使用，不走本类世界特效）。 */
	public static final int MODE_METEOR_FALL = 13;
	/** 2.3 流星落地冲击：紫色/骨白爆闪、冲击波、放射火花、裂地。 */
	public static final int MODE_METEOR_IMPACT = 14;
	/** 2.6 上行妖星：150° 扇形内 5 条紫色空间裂隙射线。 */
	public static final int MODE_STAR_VOLLEY = 15;
	/** 2.7 祸不单行：3×3 锁定区域十字空间裂隙。 */
	public static final int MODE_AFTERSHOCK = 16;
	/** 2.8 最终审判：5×5 大范围四向空间裂隙。 */
	public static final int MODE_FINAL_JUDGMENT = 17;
	/** 2.8 最终审判锁定打击：十字/X 形空间裂隙。 */
	public static final int MODE_FINAL_STRIKE = 18;
	/** 2.9 末日：死亡气息区域裂隙风暴。 */
	public static final int MODE_DOOMSDAY = 19;
	/** 2.9 末日蓄力：死灵符环 + 向心魂流 + 魂柱。 */
	public static final int MODE_DOOMSDAY_CHARGE = 20;
	/** 3.0 临终礼物：全屏预警（BzmdrLastGiftFx 的屏幕空间着色器）。 */
	public static final int MODE_LAST_GIFT_WARN = 21;
	/** 3.0 临终礼物：9×9 死亡波 + 安全点屏障。 */
	public static final int MODE_LAST_GIFT_BLAST = 22;
	/** 3.0 临终礼物：屏幕空间全屏终结冲击。 */
	public static final int MODE_LAST_GIFT_BLAST_SCREEN = 23;
	/** 3.0 临终礼物：与地图融为一体的全地图半透明时钟。 */
	public static final int MODE_LAST_GIFT_CLOCK = 24;

	/** 技能光效统一主色：淡紫（与开场魂流/环的紫一致）。 */
	public static final int PURPLE = 0x9B6BFF;
	/** 高光/轮廓色：淡紫白。 */
	public static final int PURPLE_LIGHT = 0xD9C2FF;

	private final int mode;
	private final float life;
	private final float p0;
	private final float p1;
	private final float p2;
	private final float p3;
	private final float aim;
	private final float[] rayAngles;
	private final float[] rayLens;

	private float time;

	private BzmdrSkillFx( int mode, PointF center, float halfW, float halfH,
			float p0, float p1, float p2, float p3, float aim, float life,
			float[] rayAngles, float[] rayLens ) {
		super( Assets.Interfaces.WHITE_RECT );

		this.mode = mode;
		this.p0 = p0;
		this.p1 = p1;
		this.p2 = p2;
		this.p3 = p3;
		this.aim = aim;
		this.life = Math.max( 0.15f, life );
		this.rayAngles = rayAngles;
		this.rayLens = rayLens;

		float cell = DungeonTilemap.SIZE;
		// 统一用正方形包围盒（矩形模式在 shader 里改为圆形爆裂，需要能容纳最大半径的圆）
		float size = (Math.max( halfW, halfH ) * 2f + 1.2f) * cell;
		width = size;
		height = size;
		updateVertices();

		x = center.x - width / 2f;
		y = center.y - height / 2f;
	}

	private static BzmdrSkillFx spawn( int mode, PointF center, float halfW, float halfH,
			float p0, float p1, float p2, float p3, float aim, float life ) {
		return spawn( mode, center, halfW, halfH, p0, p1, p2, p3, aim, life, null, null );
	}

	private static BzmdrSkillFx spawn( int mode, PointF center, float halfW, float halfH,
			float p0, float p1, float p2, float p3, float aim, float life,
			float[] rayAngles, float[] rayLens ) {
		if (GameScene.scene == null || center == null) {
			return null;
		}
		BzmdrSkillFx fx = new BzmdrSkillFx( mode, center, halfW, halfH, p0, p1, p2, p3, aim, life,
				rayAngles, rayLens );
		GameScene.effect( fx );
		return fx;
	}

	// ====================== 结算：紫色光效 ======================

	/** 范围结算（气爆斩 3×5、5×5 最终审判/震荡、末日区域等）：按包围区域半径做圆形紫色爆裂。 */
	public static void burstCells( int[] cells, float life ) {
		float[] b = bounds( cells );
		if (b == null) return;
		float halfW = (b[2] - b[0] + 1f) * 0.5f;
		float halfH = (b[3] - b[1] + 1f) * 0.5f;
		spawn( MODE_RECT, boundsCenter( b ), halfW, halfH, halfW, halfH, 0f, 0f, 0f, life );
	}

	/** 十字范围结算（十方斩、最终审判锁定十字）。 */
	public static void burstCross( int[] cells, float life ) {
		float[] b = bounds( cells );
		if (b == null) return;
		float half = Math.max( (b[2] - b[0] + 1f) * 0.5f, (b[3] - b[1] + 1f) * 0.5f );
		spawn( MODE_CROSS, boundsCenter( b ), half, half, half, 0f, 0f, 0f, 0f, life );
	}

	/** 1.2 十方斩：强魔裂空（DimensionalRiftShader）风格的紫色空间撕裂十字（横竖两道裂缝，带暗核/亮边/空间条纹）。 */
	public static void burstRiftCross( int[] cells, float life ) {
		float[] b = bounds( cells );
		if (b == null) return;
		float half = Math.max( (b[2] - b[0] + 1f) * 0.5f, (b[3] - b[1] + 1f) * 0.5f );
		spawn( MODE_RIFT_CROSS, boundsCenter( b ), half, half, half, 0f, 0f, 0f,
				Random.Float( 10f ), life );
	}

	/** X 形范围结算（最终审判锁定 X）。 */
	public static void burstX( int[] cells, float life ) {
		float[] b = bounds( cells );
		if (b == null) return;
		float half = Math.max( (b[2] - b[0] + 1f) * 0.5f, (b[3] - b[1] + 1f) * 0.5f );
		spawn( MODE_X, boundsCenter( b ), half, half, half, 0f, 0f, 0f, 0f, life );
	}

	/** 环形结算（碧落黄泉）：以中心为圆心的紫色光环 + 内环 + 扩散环。 */
	public static void burstRing( int centerCell, float rMin, float rMax, float life ) {
		if (centerCell < 0) return;
		spawn( MODE_RING, DungeonTilemap.tileCenterToWorld( centerCell ), rMax, rMax,
				rMin, rMax, 0f, 0f, 0f, life );
	}

	/** 多条射线结算（剑气 3 道 / 上行妖星 5 条直线；spreadDeg 为总张角，aimRad 为方向）。 */
	public static void burstRays( int centerCell, float len, float spreadDeg, float aimRad,
			int count, float life ) {
		if (centerCell < 0) return;
		spawn( MODE_RAYS, DungeonTilemap.tileCenterToWorld( centerCell ), len, len,
				len, (float)Math.toRadians( spreadDeg ), 0f, count, aimRad, life );
	}

	/** 2.6 上行妖星：150° 扇形 5 条紫色空间裂隙射线。 */
	public static void burstStarVolley( int centerCell, float len, float spreadDeg, float aimRad,
			int count, float life ) {
		if (centerCell < 0) return;
		spawn( MODE_STAR_VOLLEY, DungeonTilemap.tileCenterToWorld( centerCell ), len, len,
				len, (float)Math.toRadians( spreadDeg ), 0f, count, aimRad, life );
	}

	/** 2.6 上行妖星：每条星轨使用各自到地图边缘的实际长度（无限距离）。 */
	public static void burstStarVolley( int centerCell, float[] angles, float[] lens,
			float spreadDeg, float aimRad, int count, float life ) {
		if (centerCell < 0) return;
		float maxLen = 0.5f;
		if (lens != null) {
			for (float l : lens) maxLen = Math.max( maxLen, l );
		}
		float fifth = (lens != null && lens.length > 4) ? lens[4] : maxLen;
		spawn( MODE_STAR_VOLLEY, DungeonTilemap.tileCenterToWorld( centerCell ), maxLen, maxLen,
				maxLen, (float)Math.toRadians( spreadDeg ), fifth, count, aimRad, life,
				angles, lens );
	}

	/** 2.7 祸不单行：3×3 区域十字空间裂隙。 */
	public static void burstAftershock( int[] cells, float life ) {
		float[] b = bounds( cells );
		if (b == null) return;
		float half = Math.max( (b[2] - b[0] + 1f) * 0.5f, (b[3] - b[1] + 1f) * 0.5f );
		spawn( MODE_AFTERSHOCK, boundsCenter( b ), half, half, half, 0f, 0f, 0f, 0f, life );
	}

	/** 2.8 最终审判：5×5 区域四向紫色空间裂隙。 */
	public static void burstFinalJudgment( int[] cells, float life ) {
		float[] b = bounds( cells );
		if (b == null) return;
		float half = Math.max( (b[2] - b[0] + 1f) * 0.5f, (b[3] - b[1] + 1f) * 0.5f );
		spawn( MODE_FINAL_JUDGMENT, boundsCenter( b ), half, half, half, 0f, 0f, 0f, 0f, life );
	}

	/** 2.8 最终审判锁定打击：十字或 X 形紫色空间裂隙。 */
	public static void burstFinalStrike( int[] cells, boolean xShape, float life ) {
		float[] b = bounds( cells );
		if (b == null) return;
		float half = Math.max( (b[2] - b[0] + 1f) * 0.5f, (b[3] - b[1] + 1f) * 0.5f );
		spawn( MODE_FINAL_STRIKE, boundsCenter( b ), half, half, half, xShape ? 1f : 0f,
				0f, 0f, 0f, life );
	}

	/** 2.9 末日：覆盖死亡气息区域的四向紫色空间裂隙风暴。 */
	public static void burstDoomsday( int[] cells, int fallbackCenterCell, float life ) {
		float[] b = bounds( cells );
		if (b == null) {
			if (fallbackCenterCell >= 0) {
				spawn( MODE_DOOMSDAY, DungeonTilemap.tileCenterToWorld( fallbackCenterCell ),
						5.5f, 5.5f, 5.5f, 5.5f, 0f, 0f, 0f, life );
			}
			return;
		}
		float halfW = (b[2] - b[0] + 1f) * 0.5f;
		float halfH = (b[3] - b[1] + 1f) * 0.5f;
		float half = Math.max( halfW, halfH );
		spawn( MODE_DOOMSDAY, boundsCenter( b ), half, half, halfW, halfH, 0f, 0f, 0f, life );
	}

	/** 2.9 末日蓄力：Boss 原地死灵符环/魂流/魂柱。 */
	public static void burstDoomsdayCharge( int centerCell, float life ) {
		if (centerCell < 0) return;
		spawn( MODE_DOOMSDAY_CHARGE, DungeonTilemap.tileCenterToWorld( centerCell ), 1.7f, 1.7f,
				1.7f, 0f, 0f, 0f, 0f, life );
	}

	/** 3.0 临终礼物结算：以 centerCell 为中心的 9×9 紫红死亡波，safeCell 处绘制绿色安全屏障。 */
	public static void burstLastGiftBlast( int centerCell, int safeCell, float life ) {
		if (centerCell < 0 || Dungeon.level == null) return;
		int w = Dungeon.level.width();
		int cx = centerCell % w, cy = centerCell / w;
		float sx = 0f, sy = 0f;
		if (safeCell >= 0) {
			sx = (safeCell % w) - cx;
			sy = (safeCell / w) - cy;
		}
		spawn( MODE_LAST_GIFT_BLAST, DungeonTilemap.tileCenterToWorld( centerCell ), 4.5f, 4.5f,
				4.5f, sx, sy, 0f, 0f, life );
	}

	/** 1.4 剑气：像素对齐紫色水波状弧形剑气，沿预警格的实际角度/长度绘制（最多 3 道）。 */
	public static void burstSwordQi( int centerCell, float[] angles, float[] lens, float life ) {
		if (centerCell < 0 || angles == null || lens == null) return;
		float maxLen = 0.5f;
		for (float l : lens) maxLen = Math.max( maxLen, l );
		spawn( MODE_SWORD_QI, DungeonTilemap.tileCenterToWorld( centerCell ), maxLen, maxLen,
				maxLen, 0f, 0f, 0f, 0f, life, angles, lens );
	}

	/** 命中处紫色重斩（参考 Roger 的 SwordSlashFx 强化：主斩 + 交叉副斩 + 冲击环）：目标格中心，angleRad 为斜切方向。 */
	public static void burstSlash( int targetCell, float angleRad, float life ) {
		if (targetCell < 0) return;
		spawn( MODE_SLASH_IMPACT, DungeonTilemap.tileCenterToWorld( targetCell ), 1.40f, 1.40f,
				1.40f, 0f, 0f, 0f, angleRad, life );
	}

	/** 2.0 劲爆开头杀专用：5×5 范围震荡死亡法阵（方形边界、双冲击波、裂地、亡魂鬼火）。 */
	public static void burstIntroSlam( int centerCell, float radius, float life ) {
		if (centerCell < 0) return;
		spawn( MODE_INTRO_SLAM, DungeonTilemap.tileCenterToWorld( centerCell ), radius, radius,
				radius, 0f, 0f, 0f, 0f, life );
	}

	/** 2.1 巡视：闪现传送特效；appear=0 为离开旧位置的消散，appear=1 为抵达新位置的出现。 */
	public static void burstPatrol( int centerCell, float appear, float life ) {
		if (centerCell < 0) return;
		spawn( MODE_PATROL, DungeonTilemap.tileCenterToWorld( centerCell ), 1.5f, 1.5f,
				1.5f, appear, 0f, 0f, 0f, life );
	}

	/** 2.2 气爆斩：按 3×5 区域包围盒绘制矩形交叉气刃/冲击波（横竖由 cells 形状自动决定）。 */
	public static void burstQiBurst( int[] cells, float life ) {
		float[] b = bounds( cells );
		if (b == null) return;
		float halfW = (b[2] - b[0] + 1f) * 0.5f;
		float halfH = (b[3] - b[1] + 1f) * 0.5f;
		spawn( MODE_QI_BURST, boundsCenter( b ), halfW, halfH, halfW, halfH, 0f, 0f, 0f, life );
	}

	/** 2.3 流星落地冲击（目标格中心）。 */
	public static void burstMeteorImpact( int centerCell, float life ) {
		if (centerCell < 0) return;
		spawn( MODE_METEOR_IMPACT, DungeonTilemap.tileCenterToWorld( centerCell ), 0.9f, 0.9f,
				0.9f, 0f, 0f, 0f, 0f, life );
	}

	/** 圆形大阵结算（开场杀 5×5、锁定、末日、临终礼物 9×9 等；radius 为半径格）。 */
	public static void burstRite( int centerCell, float radius, float life ) {
		if (centerCell < 0) return;
		spawn( MODE_RITE, DungeonTilemap.tileCenterToWorld( centerCell ), radius, radius,
				radius, 0f, 0f, 0f, 0f, life );
	}

	@Override
	public void update() {
		super.update();

		time += Math.min( Game.elapsed, 0.1f );
		if (time >= life) {
			killAndErase();
		}
	}

	@Override
	public void draw() {
		Blending.setNormalMode();
		super.draw();
	}

	@Override
	protected NoosaScript script() {
		BzmdrSkillShader shader = BzmdrSkillShader.get();
		shader.resetCamera();

		shader.setMode( mode );
		shader.setTime( time );
		shader.setProgress( time / life );
		shader.setSize( width, height );
		shader.setCell( DungeonTilemap.SIZE );
		shader.setParams( p0, p1, p2, p3 );
		shader.setAim( aim );
		shader.setRays( angle( 0 ), angle( 1 ), angle( 2 ), angle( 3 ) );
		shader.setRayLens( rayLen( 0 ), rayLen( 1 ), rayLen( 2 ), rayLen( 3 ) );
		shader.setColors( PURPLE, PURPLE_LIGHT );
		return shader;
	}

	private float angle( int index ) {
		return rayAngles != null && index < rayAngles.length ? rayAngles[index] : 0f;
	}

	private float rayLen( int index ) {
		return rayLens != null && index < rayLens.length ? rayLens[index] : 0f;
	}

	// ====================== 工具 ======================

	/** 格子集合的包围盒（格坐标）：[minX, minY, maxX, maxY]；空集返回 null。 */
	private static float[] bounds( int[] cells ) {
		if (cells == null || cells.length == 0 || Dungeon.level == null) return null;
		int w = Dungeon.level.width();
		int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = -1, maxY = -1;
		for (int cell : cells) {
			if (cell < 0) continue;
			int x = cell % w;
			int y = cell / w;
			if (x < minX) minX = x;
			if (y < minY) minY = y;
			if (x > maxX) maxX = x;
			if (y > maxY) maxY = y;
		}
		if (maxX < 0) return null;
		return new float[]{minX, minY, maxX, maxY};
	}

	/** 包围盒中心（世界像素坐标）。 */
	private static PointF boundsCenter( float[] b ) {
		float cell = DungeonTilemap.SIZE;
		return new PointF(
				(b[0] + b[2] + 1f) * 0.5f * cell,
				(b[1] + b[3] + 1f) * 0.5f * cell );
	}
}
