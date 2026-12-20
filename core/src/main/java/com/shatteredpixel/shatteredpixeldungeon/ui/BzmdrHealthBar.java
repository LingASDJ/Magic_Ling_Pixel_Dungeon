package com.shatteredpixel.shatteredpixeldungeon.ui;

import static com.shatteredpixel.shatteredpixeldungeon.ui.Window.CYELLOW;
import static com.shatteredpixel.shatteredpixeldungeon.ui.Window.TITLE_COLOR;

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.tumulus.BZMDR;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoMob;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.ui.Component;

/**
 * BZMDR 专属 Boss 血条。
 *
 * <p>使用 interfaces/boss_hp_bzmdr.png 的专属素材，不使用基础 BossHealthBar 的样式。
 * 上方：阶段文案 / 实际有效血量数字轮换渐变 + 由中心向两侧展开、血量减少时向中心收拢的大血条；
 * 下方：三格能量槽，槽位血条放在卡槽框体底层，由卡槽窗口裁切露出。</p>
 */
public class BzmdrHealthBar extends Component {

	private static final int FRAME_W = 128;
	private static final int FRAME_H = 15;
	private static final int FILL_X = 6;
	private static final int FILL_Y = 3;
	private static final int FILL_W = 116;
	private static final int FILL_HALF_W = 58;
	private static final int SLOT_Y = 10;
	private static final int SLOT_BACK_W = 40;
	private static final int[] SLOT_X = { 44, 58, 72 };
	private static final int[] SLOT_SEG_X = { 0, 13, 26 };
	private static final int SLOT_W = 12;
	private static final int SLOT_H = 2;

	private static final int EFFECTIVE_HP = 5000;
	private static final int PHASE_TWO_HP = 498000;
	private static final int LAST_GIFT_HP = 495000;

	// 阶段文案与实际血量数字轮换：各显示 1.6 秒，渐变 0.4 秒，4 秒一轮
	private static final float LABEL_CYCLE = 4f;
	private static final float LABEL_FADE = 0.4f;

	// 第三阶段“莫比乌斯”无限血条：程序生成的彩虹滚动帧
	private static final int DEATH_FRAMES = 32;
	private static final float DEATH_FPS = 24f;

	// BossHealthBar 风格残血条：受到伤害后残血先停留，再平滑向当前血量收拢
	private static final float LOST_ANIM_SPEED = 1.8f;
	private static final float LOST_ALPHA = 0.55f;
	private static final int LOST_TINT = 0x8A6CFF;

	// 阶段条消失动画：先闪烁约 1.1s，再隐藏
	private static final float SLOT_BLINK_TIME = 1.1f;
	private static final float SLOT_BLINK_SPEED = 28f;

	private final Image frame;
	private final Image fillLeft;
	private final Image fillRight;
	private final Image fillLeftLost;
	private final Image fillRightLost;
	private final Image deathFill;
	private final SmartTexture deathTexture;
	private final TextureFilm deathFilm;
	private int deathFrame = -1;
	private float deathTime;
	private final Image[] slotFill = new Image[3];
	private final float[] slotBlink = new float[3];
	private int lastFilledSlots = -1;
	private final ColorBlock slotBack;
	private float lostFill;

	// 与 BossHealthBar.hpText 一致：使用 pixelFont 的 BitmapText，无阴影、alpha 0.6
	private final BitmapText labelFake;
	private final BitmapText labelActual;

	private final Button bossInfo;

	private BuffIndicator buffs;
	private Mob boss;

	private String currentFake = "";
	private String currentActual = "";
	private float labelTime;
	private float colorTime;
	// 开场演出用：>=0 时强制指定填充比例（0..1），不影响正常战斗血条
	private float introFill = -1f;
	// 开场演出用：整体透明度（1 为正常显示），用于血条渐显而不是突然出现
	private float introAlpha = 1f;

	public BzmdrHealthBar() {
		super();

		width = FRAME_W;
		height = FRAME_H;

		String asset = Assets.Interfaces.BOSSHP_BZMDR;

		// 槽位底层：未填充时显示黑底；槽位填充条放在框体窗口下方，由框体裁出三格能量槽
		slotBack = new ColorBlock( SLOT_BACK_W, SLOT_H, 0x000000FF );
		slotBack.x = SLOT_X[0];
		slotBack.y = SLOT_Y;
		add( slotBack );

		for (int i = 0; i < 3; i++) {
			slotFill[i] = new Image( asset, SLOT_SEG_X[i], 24, SLOT_W, SLOT_H );
			slotFill[i].x = SLOT_X[i];
			slotFill[i].y = SLOT_Y;
			slotFill[i].visible = false;
			add( slotFill[i] );
		}

		frame = new Image( asset, 0, 0, FRAME_W, FRAME_H );
		add( frame );

		// BossHealthBar 风格残血条：位于实血下方，受伤后残血先停留再收拢
		fillLeftLost = new Image( asset, 0, 16, FILL_HALF_W, 4 );
		fillLeftLost.tint( LOST_TINT, 1f );
		fillLeftLost.y = FILL_Y;
		fillLeftLost.visible = false;
		add( fillLeftLost );

		fillRightLost = new Image( asset, FILL_HALF_W, 16, FILL_HALF_W, 4 );
		fillRightLost.tint( LOST_TINT, 1f );
		fillRightLost.y = FILL_Y;
		fillRightLost.x = FRAME_W / 2f;
		fillRightLost.visible = false;
		add( fillRightLost );

		// 顶部大血条：左右两段；减血时各自从外侧向中心收拢
		fillLeft = new Image( asset, 0, 16, FILL_HALF_W, 4 );
		fillLeft.y = FILL_Y;
		add( fillLeft );

		fillRight = new Image( asset, FILL_HALF_W, 16, FILL_HALF_W, 4 );
		fillRight.y = FILL_Y;
		fillRight.x = FRAME_W / 2f;
		add( fillRight );

		// 第三阶段：无限血条，生成 32 帧紫色死亡主题滚动纹理
		Pixmap deathPixmap = new Pixmap( FILL_W * DEATH_FRAMES, 4, Pixmap.Format.RGBA8888 );
		for (int f = 0; f < DEATH_FRAMES; f++) {
			for (int px = 0; px < FILL_W; px++) {
				for (int py = 0; py < 4; py++) {
					int argb = deathColor( px, py, f );
					// Noosa ARGB -> libGDX RGBA8888
					int gdxColor = (argb << 8) | (argb >>> 24);
					deathPixmap.drawPixel( f * FILL_W + px, py, gdxColor );
				}
			}
		}
		deathTexture = new SmartTexture( deathPixmap );
		deathFilm = new TextureFilm( deathTexture, FILL_W, 4 );
		deathFill = new Image( deathTexture );
		deathFill.frame( deathFilm.get( 0 ) );
		deathFill.x = FILL_X;
		deathFill.y = FILL_Y;
		deathFill.visible = false;
		add( deathFill );

		labelFake = new BitmapText( PixelScene.pixelFont );
		labelFake.alpha( 0.6f );
		add( labelFake );

		labelActual = new BitmapText( PixelScene.pixelFont );
		labelActual.alpha( 0.6f );
		add( labelActual );

		bossInfo = new Button() {
			@Override
			protected void onClick() {
				super.onClick();
				if (boss != null) {
					GameScene.show( new WndInfoMob( boss ) );
				}
			}

			@Override
			protected String hoverText() {
				return boss != null ? boss.name() : super.hoverText();
			}
		};
		add( bossInfo );

		setFakeLabel( "500000/500000" );
		setActualLabel( "5000/5000" );
		layout();
	}

	/** 紫色死亡主题滚动纹理：深紫底色 + 紫红/苍白能量波 + 游魂火星。 */
	private static int deathColor( int px, int py, int frame ) {
		float u = px / (float)FILL_W;
		float t = frame / (float)DEATH_FRAMES;
		float s1 = (float)Math.sin( (u * 2.0f - t * 2.0f) * 2f * (float)Math.PI );
		float s2 = (float)Math.sin( (u * 5.0f + t * 3.0f) * 2f * (float)Math.PI + 1.3f );
		float s3 = (float)Math.sin( (u * 9.0f - t * 5.0f) * 2f * (float)Math.PI + 2.1f );
		float energy = 0.5f + 0.28f * s1 + 0.17f * s2 + 0.08f * s3;
		energy = Math.max( 0f, Math.min( 1f, energy ) );

		float vy = 1f - Math.abs( py - 1.5f ) / 2.2f;
		float glow = Math.max( 0f, Math.min( 1f, energy * (0.65f + 0.35f * vy) ) );
		float pulse = 0.86f + 0.14f * (float)Math.sin( (t * 4.0f + u) * 2f * (float)Math.PI );
		float highlight = Math.max( 0f, glow - 0.72f );
		float ember = (float)Math.pow( Math.max( 0f,
				(float)Math.sin( (u * 3.0f + t * 4.0f) * 2f * (float)Math.PI ) ), 8f );

		float r = 0.10f + 0.55f * glow + 0.28f * highlight + ember * 0.35f;
		float g = 0.015f + 0.18f * glow * glow + ember * 0.14f;
		float b = 0.15f + 0.62f * glow + 0.23f * highlight + ember * 0.40f;
		r *= pulse;
		g *= pulse;
		b *= pulse;

		int ri = Math.max( 0, Math.min( 255, Math.round( r * 255f ) ) );
		int gi = Math.max( 0, Math.min( 255, Math.round( g * 255f ) ) );
		int bi = Math.max( 0, Math.min( 255, Math.round( b * 255f ) ) );
		return 0xFF000000 | (ri << 16) | (gi << 8) | bi;
	}

	@Override
	public synchronized void destroy() {
		super.destroy();
		if (deathTexture != null) {
			deathTexture.delete();
		}
	}

	/** 开场演出用：强制指定血条填充比例（0..1）；传负数恢复按实际生命计算。 */
	public void setIntroFill( float fill ) {
		introFill = fill < 0f ? -1f : Math.max( 0f, Math.min( 1f, fill ) );
	}

	/** 开场演出用：整体渐显透明度（0..1）；正常战斗保持 1。 */
	public void setIntroAlpha( float alpha ) {
		introAlpha = Math.max( 0f, Math.min( 1f, alpha ) );
	}

	public void setBoss( Mob boss ) {
		if (this.boss == boss) {
			if (buffs != null) {
				BuffIndicator.setBossInstance( buffs );
			}
			return;
		}
		this.boss = boss;
		if (buffs != null) {
			remove( buffs );
			buffs.destroy();
			buffs = null;
		}
		if (boss != null) {
			buffs = new BuffIndicator( boss, true );
			buffs.maxBuffs = buffThreshold();
			buffs.scrollThreshold = buffThreshold();
			add( buffs );
			BuffIndicator.setBossInstance( buffs );
			// 构造 BossHealthBar 时相机可能还没绑定，ScrollPane 在无相机时布局会抛 NPE。
			// 等 BossHealthBar 设置 camera 并调用 layout 时再真正布局 Buff 指示器。
			if (camera() != null) {
				layout();
			}
		}
	}

	private void setFakeLabel( String text ) {
		if (text.equals( currentFake )) return;
		currentFake = text;
		labelFake.text( text );
		labelFake.measure();
		layoutLabel();
	}

	private void setActualLabel( String text ) {
		if (text.equals( currentActual )) return;
		currentActual = text;
		labelActual.text( text );
		labelActual.measure();
		layoutLabel();
	}

	private void layoutLabel() {
		layoutBitmap( labelFake, FILL_X, FILL_W );
		layoutBitmap( labelActual, FILL_X, FILL_W );
	}

	// 与 BossHealthBar 中 hpText 的定位方式一致：相对血条填充区域居中
	private void layoutBitmap( BitmapText text, float fillX, float fillW ) {
		float tx = x + fillX + (fillW - text.width()) / 2f;
		float ty = y + FILL_Y + (4f - (text.baseLine() + text.scale.y)) / 2f - 0.001f;
		text.x = PixelScene.align( tx );
		text.y = PixelScene.align( ty );
	}

	private int currentTextColor( float fill ) {
		if (fill > 0.75f) {
			return TITLE_COLOR;
		} else if (fill > 0.35f) {
			return CYELLOW;
		}
		colorTime += Game.elapsed / 3.5f;
		float r = 0.93f + 0.57f * Math.max( 0f, (float)Math.sin( colorTime ) );
		float g = 0.53f + 0.57f * Math.max( 0f, (float)Math.sin( colorTime - 10 / Math.PI / 5 ) );
		float b = 0.03f + 0.57f * Math.max( 0f, (float)Math.sin( colorTime + 4 / Math.PI / 2 ) );
		int ri = Math.max( 0, Math.min( 255, Math.round( r * 255f ) ) );
		int gi = Math.max( 0, Math.min( 255, Math.round( g * 255f ) ) );
		int bi = Math.max( 0, Math.min( 255, Math.round( b * 255f ) ) );
		return (ri << 16) | (gi << 8) | bi;
	}

	/** Buff 栏固定使用大图标：每行 5 个，可见 2 行，超过 10 个启用 ScrollPane。 */
	private static final int BUFF_COLUMNS = 5;
	private static final int BUFF_ROWS_VISIBLE = 2;
	private static final int BUFF_HEIGHT = 34;

	private int buffThreshold() {
		return BUFF_COLUMNS * BUFF_ROWS_VISIBLE;
	}

	private int buffHeight() {
		return BUFF_HEIGHT;
	}

	@Override
	protected void layout() {
		// Noosa 的子元素坐标是绝对坐标，需要叠加当前组件自身的 x/y
		slotBack.x = x + SLOT_X[0];
		slotBack.y = y + SLOT_Y;
		for (int i = 0; i < 3; i++) {
			slotFill[i].x = x + SLOT_X[i];
			slotFill[i].y = y + SLOT_Y;
		}
		frame.x = x;
		frame.y = y;
		fillLeft.y = y + FILL_Y;
		fillRight.y = y + FILL_Y;
		fillLeftLost.y = y + FILL_Y;
		fillRightLost.y = y + FILL_Y;
		deathFill.x = x + FILL_X;
		deathFill.y = y + FILL_Y;

		bossInfo.setRect( x, y, FRAME_W, FRAME_H );
		if (buffs != null) {
			buffs.maxBuffs = buffThreshold();
			buffs.scrollThreshold = buffThreshold();
			if (camera() != null) {
				buffs.setRect( x, y + 18, FRAME_W, buffHeight() );
			}
		}
		layoutLabel();
	}

	@Override
	public void update() {
		// 像基础 BossHealthBar 一样每帧重排 Buff 栏：新增/到期的冷却与“平衡”Buff 才会及时显示/移除
		// （只依赖 refreshBoss() 时，自定义血条不会自动重排 BuffIndicator，导致血条下方没有图标）
		if (boss != null && buffs != null && camera() != null) {
			buffs.maxBuffs = buffThreshold();
			buffs.scrollThreshold = buffThreshold();
			buffs.setRect( x, y + 18, FRAME_W, buffHeight() );
		}
		super.update();
		// 开场渐显：边框、填充、卡槽、文字统一乘以 introAlpha
		frame.alpha( introAlpha );
		fillLeft.alpha( introAlpha );
		fillRight.alpha( introAlpha );
		fillLeftLost.alpha( introAlpha * LOST_ALPHA );
		fillRightLost.alpha( introAlpha * LOST_ALPHA );
		deathFill.alpha( introAlpha );
		slotBack.alpha( introAlpha );
		if (boss == null) return;

		int hp = boss.HP;
		boolean firstAttackDone = !(boss instanceof BZMDR) || ((BZMDR)boss).isFirstAttackDone();
		// 阶段外观以 Boss 逻辑阶段为准：进入二阶段后即使碧落黄泉回满血，也保持二阶段素材/数字/槽位。
		boolean bzmdrPhaseTwo = boss instanceof BZMDR && ((BZMDR)boss).isPhaseTwo();
		// 二阶段转场期间先保持一阶段外观（此时转场特效盖住 HUD）；转场结束再切二阶段，
		// 这样阶段条 3→2 的闪烁消失不会在转场遮罩期间悄悄播完。
		boolean bzmdrTransitioning = boss instanceof BZMDR && ((BZMDR)boss).isPhaseTwoTransitioning();
		int stage = !firstAttackDone || !bzmdrPhaseTwo || bzmdrTransitioning ? 1 : (hp > LAST_GIFT_HP ? 2 : 3);
		int effective = firstAttackDone
				? Math.max( 0, Math.min( EFFECTIVE_HP, hp - LAST_GIFT_HP ) )
				: EFFECTIVE_HP;

		// 首次攻击前只做显示层欺骗：真实 HP 照常结算，但顶部数字和血条保持 500000 的满血观感。
		// 首次攻击结算后恢复按真实有效生命 5000 计算，左右两段从外侧向中心收拢。
		boolean deathMode = stage == 3 && firstAttackDone;
		boolean introFillActive = introFill >= 0f;
		float fill = introFillActive ? introFill : effective / (float) EFFECTIVE_HP;
		// 残血条动画：实血立即变化，残血先停留再按 LOST_ANIM_SPEED 收拢；回血/开场填充时直接跟上
		if (deathMode || fill >= lostFill) {
			lostFill = fill;
		} else {
			lostFill -= (lostFill - fill) * LOST_ANIM_SPEED * Math.min( Game.elapsed, 0.1f );
			if (lostFill < fill) lostFill = fill;
		}
		fillLeftLost.scale.x = lostFill;
		fillLeftLost.x = x + FRAME_W / 2f - FILL_HALF_W * lostFill;
		fillLeftLost.y = y + FILL_Y;
		fillLeftLost.visible = !deathMode && lostFill > 0f;
		fillRightLost.scale.x = lostFill;
		fillRightLost.x = x + FRAME_W / 2f;
		fillRightLost.y = y + FILL_Y;
		fillRightLost.visible = !deathMode && lostFill > 0f;
		fillLeft.scale.x = fill;
		fillLeft.x = x + FRAME_W / 2f - FILL_HALF_W * fill;
		fillLeft.y = y + FILL_Y;
		fillLeft.visible = !deathMode && fill > 0f;
		fillRight.scale.x = fill;
		fillRight.x = x + FRAME_W / 2f;
		fillRight.y = y + FILL_Y;
		fillRight.visible = !deathMode && fill > 0f;

		// 第三阶段：血条无限，整条彩虹横向滚动
		deathFill.visible = deathMode;
		if (deathMode) {
			deathTime += Game.elapsed;
			int rf = ((int)(deathTime * DEATH_FPS)) % DEATH_FRAMES;
			if (rf != deathFrame) {
				deathFrame = rf;
				deathFill.frame( deathFilm.get( rf ) );
			}
		}

		// 下方阶段条：一阶段 3 个、二阶段 2 个、三阶段 1 个。
		// 阶段切换导致卡槽消失时，先一闪一闪约 1.1s 再隐藏，而不是直接消失。
		int filledSlots = stage == 1 ? 3 : (stage == 2 ? 2 : 1);
		if (lastFilledSlots < 0) {
			lastFilledSlots = filledSlots;
		} else if (filledSlots < lastFilledSlots) {
			for (int i = filledSlots; i < lastFilledSlots; i++) {
				slotBlink[i] = SLOT_BLINK_TIME;
			}
			lastFilledSlots = filledSlots;
		} else if (filledSlots > lastFilledSlots) {
			for (int i = lastFilledSlots; i < filledSlots; i++) {
				slotBlink[i] = 0f;
			}
			lastFilledSlots = filledSlots;
		}
		float dt = Math.min( Game.elapsed, 0.1f );
		for (int i = 0; i < 3; i++) {
			if (i < filledSlots) {
				slotFill[i].visible = true;
				slotFill[i].alpha( introAlpha );
			} else if (slotBlink[i] > 0f) {
				float blinkPhase = SLOT_BLINK_TIME - slotBlink[i];
				slotBlink[i] = Math.max( 0f, slotBlink[i] - dt );
				float blink = 0.2f + 0.8f * (0.5f + 0.5f * (float)Math.sin( blinkPhase * SLOT_BLINK_SPEED ));
				slotFill[i].visible = true;
				slotFill[i].alpha( introAlpha * blink );
				if (slotBlink[i] <= 0f) {
					slotFill[i].visible = false;
				}
			} else {
				slotFill[i].visible = false;
			}
		}

		// 轮换数字：阶段文案与实际有效血量（当前有效生命 / 5000）
		// 第三阶段显示 END-X-GIFT（X 为当前倒计时）；血条变成紫色死亡主题滚动，表达无限血量
		String fake;
		if (stage == 1) {
			fake = "500000/500000";
		} else if (stage == 2) {
			fake = "250000/250000";
		} else {
			// 第三阶段：END-X-GIFT，X 为本轮临终礼物当前倒计时回合（5→...→0）
			int turns = boss instanceof BZMDR ? ((BZMDR)boss).lastGiftTurns() : 0;
			fake = "END-" + turns + "-GIFT";
		}
		setFakeLabel( fake );
		// 首次攻击前：实际数字也持续显示 500000/500000，不暴露 5000 的有效血量
		setActualLabel( firstAttackDone ? effective + "/" + EFFECTIVE_HP : "500000/500000" );

		// 与 BossHealthBar.hpText 相同的颜色规则：高血量青色、中血量黄色、低血量彩虹
		int color = stage == 3 ? 0xE7C4FF : currentTextColor( introFillActive ? 1f : fill );
		labelFake.hardlight( color );
		labelActual.hardlight( color );

		// 一阶段与二阶段（且首次攻击已开始）做“阶段假血量 ↔ 实际有效血量”的轮换渐变；
		// 三阶段只显示 END-X-GIFT 并让血条变成紫色死亡主题滚动，不再轮换。
		boolean rotating = (stage == 1 || stage == 2) && firstAttackDone;
		if (!rotating) {
			labelFake.visible = true;
			labelActual.visible = false;
			labelFake.alpha( 0.6f * introAlpha );
			labelActual.alpha( 0f );
			return;
		}

		// 轮换渐变（无阴影，alpha 与 hpText 一致为 0.6）
		labelTime += Game.elapsed;
		float hold = (LABEL_CYCLE - 2f * LABEL_FADE) / 2f;
		float t = labelTime % LABEL_CYCLE;
		float fakeAlpha;
		float actualAlpha;
		if (t < hold) {
			fakeAlpha = 1f;
			actualAlpha = 0f;
		} else if (t < hold + LABEL_FADE) {
			float k = (t - hold) / LABEL_FADE;
			fakeAlpha = 1f - k;
			actualAlpha = k;
		} else if (t < hold * 2f + LABEL_FADE) {
			fakeAlpha = 0f;
			actualAlpha = 1f;
		} else {
			float k = (t - (hold * 2f + LABEL_FADE)) / LABEL_FADE;
			fakeAlpha = k;
			actualAlpha = 1f - k;
		}

		labelFake.visible = fakeAlpha > 0.001f;
		labelActual.visible = actualAlpha > 0.001f;
		labelFake.alpha( 0.6f * fakeAlpha * introAlpha );
		labelActual.alpha( 0.6f * actualAlpha * introAlpha );
	}
}
