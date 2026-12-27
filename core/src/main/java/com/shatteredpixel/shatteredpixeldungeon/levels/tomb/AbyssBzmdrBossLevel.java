package com.shatteredpixel.shatteredpixeldungeon.levels.tomb;

import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.CHASM;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.EMPTY_SP;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.ENTRANCE;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.EXIT;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.SIGN;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.timing.VirtualActor;
import com.shatteredpixel.shatteredpixeldungeon.effects.BzmdrIntroFx;
import com.shatteredpixel.shatteredpixeldungeon.effects.BzmdrPortalFx;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.BzmdrPalaceGlowShader;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.tumulus.BZMDR;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BZMDRBossSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayDeque;
import java.util.ArrayList;

public class AbyssBzmdrBossLevel extends Level {

    private static final int WIDTH = 25;
    private static final int HEIGHT = 29;

    {
        color1 = 0x801500;
        color2 = 0xa68521;
        viewDistance = 100;
        extraGlass = false;
    }

    private static final int S = CHASM;
    private static final int W = SIGN;
    private static final int P = EMPTY_SP;
    private static final int R = EXIT	;

    private static final int[] code_map = {
            S, S, S, S, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, S, S, S, S,
            S, S, S, S, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, S, S, S, S,
            S, S, S, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, S, S, S,
            S, S, S, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, S, S, S,
            S, S, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, S, S,
            S, S, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, S, S,
            S, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, S,
            S, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, S,
            W, W, W, W, W, W, W, W, W, P, P, P, P, P, P, P, W, W, W, W, W, W, W, W, S,
            W, W, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, W, W,
            W, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, W,
            W, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, W,
            W, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, W,
            W, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, W,
            W, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, W,
            W, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, W,
            W, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, W,
            S, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, S,
            S, W, W, W, W, P, P, P, P, P, P, P, R, P, P, P, P, P, P, P, W, W, W, W, S,
            S, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, S,
            S, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, S,
            S, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, S,
            S, W, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, W, S,
            S, S, W, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, W, S, S,
            S, S, S, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, S, S, S,
            S, S, S, S, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, S, S, S, S,
            S, S, S, S, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, S, S, S, S,
            S, S, S, S, S, S, S, W, W, W, W, W, W, W, W, W, W, W, S, S, S, S, S, S, S,
            S, S, S, S, S, S, S, W, W, W, W, W, W, W, W, W, W, W, S, S, S, S, S, S, S
    };

    private static final boolean DIALOGUE_ENABLED = false;

    /** BZMDR 出生格：场地中央的 EMPTY_SP（row 12 / col 12，已确认可行走）。 */
    private static final int BOSS_SPAWN = 312;

    /** 开战触发距离：英雄离入口的切比雪夫距离（Level.distance，即八方向最短步数）达到该值即开战。 */
    private static final int BATTLE_TRIGGER_DISTANCE = 3;

    /** 出生格被占用/不可走时，在 BOSS_SPAWN 周围按距离由近到远搜索备用格的半径。 */
    private static final int SPAWN_SEARCH_RADIUS = 12;

    /**
     * 场景尚未就绪（读档早期/切场景瞬间）时，逐帧重试生成 Boss 的最长时间（毫秒）。
     * 超时后停止重试，改由下一次英雄移动（occupyCell 保底）再次发起，避免无限空转。
     */
    private static final long SPAWN_RETRY_TIMEOUT = 15000L;

    /** 传送门特效等待场景就绪的最长时间（毫秒）。 */
    private static final long PORTAL_FX_RETRY_TIMEOUT = 15000L;

    /** 开场演出兜底超时（毫秒）：演出正常 4.2s；超过该值仍未回调（场景异常等）则强制收尾并生成 Boss。 */
    private static final long INTRO_TIMEOUT = 9000L;

    /** 开场演出是否已播放（或读档跳过）；保证每次开战只播一次。 */
    private boolean introPlayed = false;

    /** 开场演出是否进行中（期间不生成 Boss、锁定玩家操作）。 */
    private boolean introPlaying = false;

    /** 本次开场开始的 Game.realTime，用于超时兜底。 */
    private long introStartTime = 0L;

    /** 当前开场演出实例，仅用于超时强制结束。 */
    private BzmdrIntroFx introFx = null;

    /** 0 = 尚未开战；1 = 已触发开战（Boss 生成中或已生成）。 */
    private int status = 0;

    /** Boss 已被击败；由 BZMDR.die() 调用 onBzmdrDefeated() 置位，阻止保底再次生成。 */
    private boolean bossDefeated = false;

    /** 战后紫色漩涡传送门：位于 BZMDR 倒下的格子；进入后回到上一层（WitchRoad）。 */
    private int portalCell = -1;
    private boolean portalActive = false;
    private transient boolean portalTriggered = false;
    private transient BzmdrPortalFx portalFx = null;
    private transient boolean portalFxRequested = false;
    private transient long portalFxRequestTime = 0L;

    /** 是否已向渲染线程投递生成请求，避免同一帧重复投递。 */
    private boolean spawnRequested = false;

    /** 最近一次投递生成请求时的 Game.realTime，用于限制场景未就绪时的重试时长。 */
    private long spawnRequestTime = 0L;

    //TODO 等待正式音乐到达
    @Override
    public void playLevelMusic(){
        Music.playModeBGM("music/tomb/tomb2.mp3",true);
    }

    /** BZMDR 专属 Boss 战音乐。 */
    @Override
    public void playBossMusic() {
        Music.playModeBGM("music/tomb/bzmdr.mp3", true);
    }

    @Override
    public void occupyCell(Char ch) {
        super.occupyCell(ch);

        // 只在英雄移动时判定开战/保底；Boss 自身 occupyCell 时直接跳过
        if (Dungeon.hero == null || ch != Dungeon.hero) {
            return;
        }

        // BZMDR 已击败：踏入紫色漩涡传送门 → 回到上一层（WitchRoad）。
        if (bossDefeated && portalActive && !portalTriggered
                && portalCell >= 0 && ch.pos == portalCell) {
            portalTriggered = true;
            returnToWitchRoad();
            return;
        }

        // 玩家离开入口区域（距入口 >= 3 格）触发开战：先封门，再在场地中央生成 BZMDR
        if (status == 0 && !bossDefeated
                && entrance() >= 0 && distance(ch.pos, entrance()) >= BATTLE_TRIGGER_DISTANCE) {
            startBattle();
            return;
        }

        // 保底：已触发开战但 Boss 不存在（开场被窗口调整/读档中断等）时补生成。
        // 要求 locked：Boss 被击败后 unseal() 会解除锁定，此时不应再补生成。
        if (status == 1 && locked && !bossDefeated && !hasBzmdr()) {
            requestBossSpawn();
        }
    }

    /** 触发 Boss 战：置位开战标记并封门（seal 内部会请求生成 BZMDR）。 */
    private void startBattle() {
        status = 1;
        // seal() 会封闭入口/出口、播放 Boss 音乐，并在 Boss 尚未生成时投递生成请求。
        // BZMDR.notice() 内部还会再调一次 seal()，此时 Boss 已在 mobs 中，不会重复生成。
        seal();
    }

    @Override
    public void unseal() {
        super.unseal();

        Level.set(entrance(), ENTRANCE);
        GameScene.updateMap(entrance());
        Dungeon.observe();

        Level.set(exit(), EXIT);
        GameScene.updateMap(exit());
        Dungeon.observe();
    }

    @Override
    public void seal() {
        super.seal();

        Level.set(entrance(), EMPTY_SP);
        GameScene.updateMap(entrance());
        Dungeon.observe();

        Level.set(exit(), EMPTY_SP);
        GameScene.updateMap(exit());
        Dungeon.observe();

        // 已触发开战但 Boss 尚未生成时，借封门时机补一次生成请求。
        // BZMDR.notice() 里也会调 seal()，但那时 Boss 已加入 mobs，hasBzmdr() 为真，不会重复生成。
        if (status == 1 && !bossDefeated && !hasBzmdr()) {
            requestBossSpawn();
        }
    }

    // ==================== BZMDR 生成 / 保底 ====================

    /** 向渲染线程投递一次生成请求（幂等：已投递时不重复投递）。 */
    private void requestBossSpawn() {
        if (spawnRequested) {
            return;
        }
        spawnRequested = true;
        spawnRequestTime = Game.realTime;
        Game.runOnRenderThread(this::trySpawnBoss);
    }

    /**
     * 在渲染线程中生成 BZMDR。
     * 读档恢复早期：Dungeon.level 可能还指向旧关卡、GameScene/英雄精灵尚未创建；
     * 此时既不能 GameScene.add（不会挂上 Actor）也不能调 boss.notice()（会访问空场景），
     * 因此在超时窗口内逐帧重试，待关卡与场景就绪后再生效。
     */
    private void trySpawnBoss() {
        spawnRequested = false;

        if (bossDefeated) {
            return;
        }
        // 已有 Boss 且已正式开场（introPlayed）才什么都不做；
        // 若 Boss 已随存档恢复但开场尚未播完（开场中退出重进），仍需继续走 startIntro 重播开场。
        if (hasBzmdr() && introPlayed) {
            return;
        }

        if (Dungeon.level != this
                || GameScene.scene == null
                || PixelScene.uiCamera == null
                || Dungeon.hero == null
                || Dungeon.hero.sprite == null) {
            retrySpawnWithinTimeout();
            return;
        }

        // 开场演出进行中：不生成 Boss；若回调异常丢失，超过 INTRO_TIMEOUT 则强制收尾
        if (introPlaying) {
            if (Game.realTime - introStartTime > INTRO_TIMEOUT) {
                forceFinishIntro();
            }
            return;
        }

        // 新开战：先播放一次 BZMDR 开场演出（着色器 + “维系者”标题），结束后再生成 Boss
        if (!introPlayed) {
            startIntro();
            return;
        }

        spawnBoss();
    }

    // ==================== 开场演出（BzmdrIntroFx） ====================

    /**
     * 开战开场：BZMDR 先登场待机 + 锁定玩家/镜头 → 播放 {@link BzmdrIntroFx}（全屏着色器约 4.2 秒）→
     * 结束后回调 {@link #finishIntro()} 结束待机、注册血条/开战提示、镜头还给玩家并解锁操作。
     *
     * <p>Bzmdr 与特效一起出现：开场开始时就生成到场地上（开战前待机 preIdle），
     * 由 BzmdrIntroFx 每帧把镜头拉向它；0.74 重生脉冲时拔刀，暗幕淡出时随脉冲显现。
     */
    private void startIntro() {
        if (introPlaying || introPlayed || bossDefeated
                || Dungeon.level != this || GameScene.scene == null || Dungeon.hero == null) {
            return;
        }
        if (PixelScene.uiCamera == null) {
            // UI 相机尚未就绪（读档早期等）：稍后重试，不要跳过开场
            spawnRequestTime = Game.realTime;
            retrySpawnWithinTimeout();
            return;
        }
        introPlaying = true;
        introStartTime = Game.realTime;

        // 先把 Bzmdr 生成到场地上并进入开战前待机（此时不 notice/不注册血条/不行动）
        BZMDR boss = findBoss();
        if (boss == null) {
            boss = spawnBossEntity();
        }
        if (boss == null) {
            // 出生格被占满（几乎不会发生）：不卡流程，走结束流程让保底重试生成
            finishIntro();
            return;
        }
        boss.beginIntro();
        if (boss.sprite != null) {
            boss.sprite.place( boss.pos );
            // 开场先隐藏：由 BzmdrIntroFx 在标题被斩开时才显示 Boss 并让其落到 312
            boss.sprite.visible = false;
        }

        // 开场即切入 Bzmdr 战曲（之前由 bossReady 播；提前到开场让音乐与画面同步）
        playBossMusic();
        lockHero();
        if (boss.sprite != null) {
            Camera.main.panTo( boss.sprite.center(), 2.4f );
        }

        try {
            introFx = BzmdrIntroFx.play( this::finishIntro, boss );
        } catch (Throwable t) {
            // 演出创建异常（字体/UI 资源等）：不卡流程，直接进入战斗提示
            introFx = null;
            finishIntro();
            return;
        }
        if (introFx == null) {
            // 场景/UI 资源异常：不卡流程，直接进入战斗提示（trySpawnBoss 已保证 scene/uiCamera 就绪，
            // 正常不会走到这里；只有极端情况下才会回退为无演出开战）
            finishIntro();
        }
    }

    /**
     * 开场演出结束（或被打断）：结束待机、注册血条/开战提示、镜头还给玩家并解锁操作。
     * 正常路径下 Bzmdr 已在开场时生成；只有异常缺失时才走普通生成。
     */
    private void finishIntro() {
        if (!introPlaying) {
            return;
        }
        introPlaying = false;
        introFx = null;
        // 场景销毁/切换中（例如玩家在开场演出期间退出游戏）：GameScene.scene 已为 null，
        // 此时 Sprite/UI/镜头都已销毁，绝不能再调用 notice()/bossReady()/Camera 等，只解除英雄暂停标记。
        if (GameScene.scene == null) {
            if (Dungeon.hero != null) {
                Dungeon.hero.transforming = false;
            }
            return;
        }
        if (Dungeon.level != this) {
            // 场景/关卡已切走：只解除英雄暂停标记，不访问新场景 UI/Actor（新场景会自行恢复）
            if (Dungeon.hero != null) {
                Dungeon.hero.transforming = false;
            }
            return;
        }
        if (bossDefeated) {
            unlockHero();
            return;
        }
        introPlayed = true;
        BZMDR boss = findBoss();
        if (boss != null) {
            boss.endIntro();
            // sprite 可能已被场景销毁流程清空：此时跳过 notice，避免 Mob.notice -> sprite.showAlert NPE
            if (boss.sprite != null) {
                boss.notice(); // 血条 + 封门 + 震屏 + bossReady（音乐已在开场时播，同曲不重播）
            }
        } else {
            spawnBoss(); // 异常兜底：Boss 缺失时按普通路径补生成
        }
        if (Dungeon.hero != null && Dungeon.hero.sprite != null) {
            // 镜头回到玩家并恢复跟随（开场期间由 BzmdrIntroFx 每帧 panTo Boss）
            Camera.main.panFollow( Dungeon.hero.sprite, 5f );
        }
        unlockHero();
    }

    /** 开场兜底：强制结束正在播放的演出（kill 会触发 onFinish → finishIntro，重复调用安全）。 */
    private void forceFinishIntro() {
        if (!introPlaying) {
            return;
        }
        BzmdrIntroFx fx = introFx;
        introFx = null;
        if (fx != null) {
            fx.killAndErase();
        }
        finishIntro();
    }

    /**
     * 开场期间锁定玩家：用 {@code Hero.transforming} 让英雄与整个世界暂停（比单独 busy() 更彻底：
     * 即使键盘/摇杆/点击把 ready 置回 true，Hero.act 也会清掉 curAction，不会移动/攻击），
     * 同时 busy() 阻止 CellSelector 等输入。参考 TarotTransform.playSkinSwitch 的锁法。
     */
    private void lockHero() {
        if (Dungeon.hero != null && Dungeon.hero.isAlive()) {
            Dungeon.hero.transforming = true;
            Dungeon.hero.busy();
        }
    }

    /** 开场结束后解锁玩家：解除 transforming、立即 ready 并唤醒 Actor；后续几帧补 ready 防止被再次 busy。 */
    private void unlockHero() {
        if (Dungeon.hero == null || !Dungeon.hero.isAlive()) {
            return;
        }
        Dungeon.hero.transforming = false;
        Dungeon.hero.ready();
        Dungeon.hero.next();
        VirtualActor.delayVisual( 0.2f, this::unlockHeroOnce );
        VirtualActor.delayVisual( 0.6f, this::unlockHeroOnce );
        VirtualActor.delayVisual( 1.0f, this::unlockHeroOnce );
    }

    private void unlockHeroOnce() {
        if (Dungeon.hero != null && Dungeon.hero.isAlive()) {
            Dungeon.hero.ready();
        }
    }

    /** 场景/关卡尚未就绪时，在 SPAWN_RETRY_TIMEOUT 内逐帧重试；超时则等下一次 occupyCell 保底。 */
    private void retrySpawnWithinTimeout() {
        if (spawnRequested || Game.realTime - spawnRequestTime >= SPAWN_RETRY_TIMEOUT) {
            return;
        }
        spawnRequested = true;
        Game.runOnRenderThread(this::trySpawnBoss);
    }

    /**
     * 生成 BZMDR 实体（不拔刀、不 notice）：供开场（先登场、后演出）与普通生成共用。
     *
     * @return 场上 BZMDR（含已存在的存活实例）；生成失败（出生格不可用等）返回 null
     */
    private BZMDR spawnBossEntity() {
        if (Dungeon.level != this || bossDefeated) {
            return null;
        }
        BZMDR existing = findBoss();
        if (existing != null) {
            return existing;
        }

        int cell = findBossSpawnCell();
        if (cell < 0) {
            // 出生格附近全被占用（几乎不会发生）：等下一次 occupyCell 保底重试
            return null;
        }

        BZMDR boss = new BZMDR();
        boss.pos = cell;
        boss.state = boss.HUNTING;

        GameScene.add(boss);
        Dungeon.level.occupyCell(boss);
        return boss;
    }

    /**
     * 普通生成路径（读档补生成/保底/异常兜底）：生成后直接拔刀 + 注册血条 + Boss 战提示。
     * 新开战走开场演出时不会到这里（由 startIntro 先登场、finishIntro 再 notice）。
     */
    private void spawnBoss() {
        BZMDR boss = spawnBossEntity();
        if (boss == null) {
            return;
        }
        if (boss.sprite != null) {
            boss.sprite.place( boss.pos );
        }
        if (boss.sprite instanceof BZMDRBossSprite) {
            ((BZMDRBossSprite) boss.sprite).playUnsheathe();
        }
        boss.notice();
    }

    /** 优先使用场地中央 BOSS_SPAWN；被占用/不可走时在附近按距离由近到远找备用格。 */
    private int findBossSpawnCell() {
        if (isBossSpawnable(BOSS_SPAWN)) {
            return BOSS_SPAWN;
        }
        for (int r = 1; r <= SPAWN_SEARCH_RADIUS; r++) {
            for (int cell = 0; cell < length(); cell++) {
                if (distance(BOSS_SPAWN, cell) != r) {
                    continue;
                }
                if (isBossSpawnable(cell)) {
                    return cell;
                }
            }
        }
        return -1;
    }

    /**
     * 可作为 BZMDR 出生格的判定：在界内、可行走、非入口/出口、无角色占据。
     * 注意 seal() 会把入口/出口地形改成 EMPTY_SP，所以除地形外还按坐标排除 entrance()/exit()。
     */
    private boolean isBossSpawnable(int cell) {
        return cell >= 0 && cell < length()
                && cell != entrance() && cell != exit()
                && map[cell] != ENTRANCE && map[cell] != EXIT
                && passable[cell] && !solid[cell] && !pit[cell]
                && Actor.findChar(cell) == null;
    }

    /** 查找场上存活的 BZMDR（供关卡逻辑与后续演出使用；恢复早期不依赖 Dungeon.level）。 */
    public BZMDR findBoss() {
        if (mobs == null) {
            return null;
        }
        for (Mob mob : mobs.toArray(new Mob[0])) {
            if (mob instanceof BZMDR && mob.isAlive()) {
                return (BZMDR) mob;
            }
        }
        return null;
    }

    private boolean hasBzmdr() {
        return findBoss() != null;
    }

    /**
     * Boss 被击败后由 BZMDR.die() 调用：标记已击败，禁止读档/保底逻辑再次生成 BZMDR。
     * 解除封锁（unseal）与 Boss 死亡演出（bossSlain）仍由 BZMDR.die() 负责，本关不重复处理。
     */
    public void onBzmdrDefeated() {
        onBzmdrDefeated( BOSS_SPAWN );
    }

    /**
     * BZMDR 被击败：记录传送门位置、标记全局“BZMDR 已击败”，并清掉 20 层缓存。
     * 之后无论从传送门/入口回上一层再回来，20 层都会按 bzmdrDefeated 生成白鹭战后楼层。
     */
    public void onBzmdrDefeated( int portalCell ) {
        bossDefeated = true;
        Statistics.bzmdrDefeated = true;

        // 在 BZMDR 倒下位置附近找一格可站立、无掉落物/无怪物/非入口出口的格子；
        // 避免传送门压在 Boss 掉落物上导致玩家踩门离开时漏拿战利品。
        int cell = findPortalCell( portalCell );
        if (cell < 0) {
            cell = BOSS_SPAWN;
        }
        this.portalCell = cell;
        this.portalActive = cell >= 0 && insideMap(cell);
        this.portalTriggered = false;

        // 不缓存白鹭/阿比斯20层：之后回来重新生成白鹭战后楼层
        Dungeon.generatedLevels.remove(Integer.valueOf(20));

        // 战后禁用自带楼层出入口：只能通过紫色漩涡传送门返回上一层
        closeNativeTransitions(true);

        if (portalActive) {
            requestPortalFx();
        }
    }

    /** 关闭本关自带入口/出口地形；战后仅保留紫色传送门作为离开方式。 */
    private void closeNativeTransitions( boolean updateScene ) {
        int e = entrance();
        int x = exit();
        if (e >= 0 && insideMap(e)) {
            Level.set(e, EMPTY_SP, this);
            if (updateScene) {
                GameScene.updateMap(e);
            }
        }
        if (x >= 0 && insideMap(x)) {
            Level.set(x, EMPTY_SP, this);
            if (updateScene) {
                GameScene.updateMap(x);
            }
        }
        if (updateScene) {
            Dungeon.observe();
        }
    }

    /** 在指定格附近（优先相邻）寻找适合放置传送门的格子；避开掉落物、怪物、英雄与入口/出口。 */
    private int findPortalCell( int around ) {
        if (!insideMap(around)) {
            around = BOSS_SPAWN;
        }
        if (!insideMap(around)) {
            return -1;
        }
        boolean[] seen = new boolean[length()];
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.add(around);
        seen[around] = true;
        int[] dx = {1, -1, 0, 0, 1, 1, -1, -1};
        int[] dy = {0, 0, 1, -1, 1, -1, 1, -1};
        while (!queue.isEmpty()) {
            int cell = queue.poll();
            if (isPortalCellUsable(cell)) {
                return cell;
            }
            int cx = cell % width;
            int cy = cell / width;
            for (int i = 0; i < dx.length; i++) {
                int nx = cx + dx[i];
                int ny = cy + dy[i];
                if (nx < 0 || ny < 0 || nx >= width || ny >= height) {
                    continue;
                }
                int n = nx + ny * width;
                if (!seen[n]) {
                    seen[n] = true;
                    queue.add(n);
                }
            }
        }
        return BOSS_SPAWN;
    }

    private boolean isPortalCellUsable( int cell ) {
        if (!insideMap(cell) || !passable[cell] || solid[cell]) {
            return false;
        }
        if (cell == entrance() || cell == exit()) {
            return false;
        }
        if (heaps.get(cell) != null || findMob(cell) != null) {
            return false;
        }
        return Dungeon.hero == null || Dungeon.hero.pos != cell;
    }

    // ==================== 存档 / 读档 ====================

    private static final String STATUS_KEY = "bzmdr_status";
    private static final String DEFEATED_KEY = "bzmdr_defeated";
    private static final String INTRO_KEY = "bzmdr_intro_played";
    private static final String PORTAL_CELL_KEY = "bzmdr_portal_cell";
    private static final String PORTAL_ACTIVE_KEY = "bzmdr_portal_active";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(STATUS_KEY, status);
        bundle.put(DEFEATED_KEY, bossDefeated);
        bundle.put(INTRO_KEY, introPlayed);
        bundle.put(PORTAL_CELL_KEY, portalCell);
        bundle.put(PORTAL_ACTIVE_KEY, portalActive);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);

        status = bundle.contains(STATUS_KEY) ? bundle.getInt(STATUS_KEY) : 0;
        bossDefeated = bundle.contains(DEFEATED_KEY) && bundle.getBoolean(DEFEATED_KEY);
        spawnRequested = false;
        introPlaying = false;
        introFx = null;

        // 兼容旧存档/异常中断：已封门且 Boss 未被击败时按“已开战”处理，保证后续可补生成
        if (locked && !bossDefeated) {
            status = 1;
        }

        // 读档是否跳过开场演出（此前无条件置 true，导致“开战前读档/开场前读档/开场中退出重进”直接开战、没有出场效果）：
        //  - 已击败：跳过；
        //  - 存档里记录了“开场已播完”（INTRO_KEY=true，即正式开打后）：跳过，继续战斗；
        //  - 开战前读档（status=0）、开场中退出重进（INTRO_KEY=false）、开战中但 Boss 缺失：不跳过，重播/补播开场；
        //  - 旧存档无 INTRO_KEY：开战中且 Boss 已在场按“已开场”处理（避免老档重复播），否则保留开场。
        boolean savedIntro = bundle.contains(INTRO_KEY)
                ? bundle.getBoolean(INTRO_KEY)
                : (status == 1 && hasBzmdr());
        introPlayed = bossDefeated || savedIntro;

        // 战后传送门与20层战后状态
        portalCell = bundle.contains(PORTAL_CELL_KEY) ? bundle.getInt(PORTAL_CELL_KEY) : -1;
        portalActive = bundle.contains(PORTAL_ACTIVE_KEY) && bundle.getBoolean(PORTAL_ACTIVE_KEY) && portalCell >= 0;
        portalTriggered = false;
        portalFx = null;
        portalFxRequested = false;
        if (!insideMap(portalCell)) {
            portalCell = -1;
            portalActive = false;
        }
        if (bossDefeated) {
            Statistics.bzmdrDefeated = true;
            Dungeon.generatedLevels.remove(Integer.valueOf(20));
            // 兼容旧存档：已击败但没有记录传送门时，在 Boss 出生格补一个
            if (!portalActive) {
                portalCell = BOSS_SPAWN;
                portalActive = true;
            }
            closeNativeTransitions(false);
            requestPortalFx();
        }

        // 开战中存档但 Boss 未随存档恢复（封门后/开场前），或 Boss 已恢复但开场尚未播完：
        // 读档后在渲染线程补生成 / 重播开场。Boss 已击败（bossDefeated 或已 unseal 解除 locked）不会补。
        if (status == 1 && locked && !bossDefeated && (!hasBzmdr() || !introPlayed)) {
            // Boss 已随存档恢复但开场未播完：先让它在渲染线程启动开场前保持待机/无敌，
            // 避免读档到 re-start 开场之间的空档被 Boss 提前行动/提前进入战斗。
            if (!introPlayed && hasBzmdr()) {
                BZMDR pendingBoss = findBoss();
                if (pendingBoss != null) {
                    pendingBoss.beginIntro();
                }
            }
            requestBossSpawn();
        }
    }

    @Override
    protected boolean build() {
        feeling = Feeling.NONE;
        setSize(WIDTH, HEIGHT);
        map = code_map.clone();

        int enter = 587;
        LevelTransition entrance = new LevelTransition(this, enter, LevelTransition.Type.REGULAR_ENTRANCE);
        transitions.add(entrance);

        // 出口从 CHASM 孤岛（0）改到入口正上方 5 格的中轴线可行走格（row 18 / col 12，EMPTY_SP）。
        // 距入口 5 格：玩家走到距入口 3 格处即触发封门，seal() 会把出口改为 EMPTY_SP，
        // 所以开战前/开战中都无法提前踩出口离开；击败 BZMDR 后 unseal() 恢复 EXIT。
        // 该格与 BZMDR 出生格 312（row 12 / col 12）相距 6 格，互不冲突。
        int entra = 462;
        LevelTransition exit = new LevelTransition(this, entra, LevelTransition.Type.REGULAR_EXIT);
        transitions.add(exit);

        CustomTilemap vis = new townBehind();
        vis.pos(0, 0);
        customTiles.add(vis);

        CustomTilemap via = new townAbove();
        via.pos(0, 0);
        customTiles.add(via);

        return true;
    }

    @Override
    protected void createMobs() {
        // BZMDR 不常驻：由 occupyCell() 触发开战后在 BOSS_SPAWN（312）生成，见 startBattle/spawnBoss
    }

    @Override
    protected void createItems() {
        Random.pushGenerator(Random.Long());
        ArrayList<Item> bonesItems = Bones.get();
        if (bonesItems != null) {
            int pos;
            do {
                pos = randomRespawnCell(null);
            } while (pos == entrance());
            for (Item i : bonesItems) {
                drop(i, pos).setHauntedIfCursed().type = Heap.Type.REMAINS;
            }
        }
        Random.popGenerator();
    }

    @Override
    public String tilesTex() {
        return Assets.Environment.TILES_PLACE;
    }

    @Override
    public String waterTex() {
        return Assets.Environment.WATER_PLACE;
    }

    public static class townBehind extends CustomTilemap {

        {
            texture = Assets.Environment.TOMB_B_PALACE;

            tileW = 25;
            tileH = 30;
        }

        final int TEX_WIDTH = 25*16;

        @Override
        public Tilemap create() {
            // 大厅背景贴图（palace_apse_bzmder.png）：常驻动态紫光（只增强贴图里的紫色区域）
            if (vis != null && vis.alive) vis.killAndErase();

            vis = new Tilemap(texture, new TextureFilm(texture, SIZE, SIZE)) {
                @Override
                protected NoosaScript script() {
                    BzmdrPalaceGlowShader shader = BzmdrPalaceGlowShader.get();
                    shader.resetCamera();
                    // 必须用游戏累计秒 timeTotal；realTime/1000 是 1.7e9 量级，float 精度会让 sin 相位错乱、动画卡住
                    shader.setTime(Game.timeTotal);
                    shader.setTextureSize(400f, 464f);
                    return shader;
                }
            };
            vis.x = tileX * SIZE;
            vis.y = tileY * SIZE;

            int[] data = mapSimpleImage(0, 0, TEX_WIDTH);

            vis.map(data, tileW);
            return vis;
        }

    }


    public static class townAbove extends CustomTilemap {

        {
            texture = Assets.Environment.TOMB_B_PALACE;

            tileW = 25;
            tileH = 30;
        }

        final int TEX_WIDTH = 25*16;

        @Override
        public Tilemap create() {
            // 同上：townAbove 也使用 palace_apse_bzmder.png，同样挂常驻动态紫光着色器
            if (vis != null && vis.alive) vis.killAndErase();

            vis = new Tilemap(texture, new TextureFilm(texture, SIZE, SIZE)) {
                @Override
                protected NoosaScript script() {
                    BzmdrPalaceGlowShader shader = BzmdrPalaceGlowShader.get();
                    shader.resetCamera();
                    // 必须用游戏累计秒 timeTotal；realTime/1000 是 1.7e9 量级，float 精度会让 sin 相位错乱、动画卡住
                    shader.setTime(Game.timeTotal);
                    shader.setTextureSize(400f, 464f);
                    return shader;
                }
            };
            vis.x = tileX * SIZE;
            vis.y = tileY * SIZE;

            int[] data = mapSimpleImage(0, 0, TEX_WIDTH);

            vis.map(data, tileW);
            return vis;
        }

    }


    @Override
    public boolean activateTransition(Hero hero, LevelTransition transition) {
        // BZMDR 战后：禁用自带入口/出口，只能踏入紫色传送门返回上一层
        if (bossDefeated) {
            return false;
        }
        if(Dungeon.depth == 20 && Statistics.Tomb_Reach && transition.type == LevelTransition.Type.REGULAR_ENTRANCE){
            returnToWitchRoad();
            return false;
        } else {
            return super.activateTransition(hero,transition);
        }
    }

    /** 回到上一层：WitchRoad（20层 branch 1），与阿比斯入口的返程路线一致。 */
    private void returnToWitchRoad() {
        TimekeepersHourglass.timeFreeze timeFreeze = Dungeon.hero.buff(TimekeepersHourglass.timeFreeze.class);
        if (timeFreeze != null) timeFreeze.disarmPresses();
        Swiftthistle.TimeBubble timeBubble = Dungeon.hero.buff(Swiftthistle.TimeBubble.class);
        if (timeBubble != null) timeBubble.disarmPresses();

        // 不缓存20层：之后从WitchRoad返回时重新生成白鹭战后楼层
        Dungeon.generatedLevels.remove(Integer.valueOf(20));

        InterlevelScene.mode = InterlevelScene.Mode.ASCEND;
        InterlevelScene.curTransition = new LevelTransition();
        InterlevelScene.curTransition.destDepth = 20;
        InterlevelScene.curTransition.destType = LevelTransition.Type.REGULAR_EXIT;
        InterlevelScene.curTransition.destBranch = 1;
        InterlevelScene.curTransition.type = LevelTransition.Type.REGULAR_EXIT;
        InterlevelScene.curTransition.centerCell = -1;
        Game.switchScene(InterlevelScene.class);
    }

    /**
     * 由 GameScene.create 在特效层就绪后调用：退出重进/读档重建场景时恢复战后传送门特效。
     * 若旧特效已不在当前场景中则重新生成，避免只依赖读档时的一次性时间窗口。
     */
    public void ensurePortalFxForScene() {
        if (GameScene.scene == null || Dungeon.level != this) {
            return;
        }
        if (!portalActive) {
            if (!bossDefeated) {
                return;
            }
            // 兼容存档中已击败但传送门位置缺失的情况
            portalCell = BOSS_SPAWN;
            portalActive = true;
        }
        if (portalCell < 0 || !insideMap(portalCell)) {
            portalCell = BOSS_SPAWN;
        }
        if (portalFx != null && GameScene.isEffectInCurrentScene(portalFx)) {
            return;
        }
        portalFx = BzmdrPortalFx.spawn(portalCell);
    }

    /** 请求在渲染线程生成/恢复战后传送门特效（带超时重试，等待场景就绪）。 */
    private void requestPortalFx() {
        if (!portalActive || portalFx != null || portalFxRequested) {
            return;
        }
        portalFxRequested = true;
        portalFxRequestTime = Game.realTime;
        Game.runOnRenderThread(this::trySpawnPortalFx);
    }

    private void trySpawnPortalFx() {
        portalFxRequested = false;
        if (!portalActive || portalCell < 0 || portalFx != null) {
            return;
        }
        // 读档时 Dungeon.level 可能尚未指向本关、场景也尚未创建：在超时窗口内逐帧重试
        if (Dungeon.level != this || GameScene.scene == null) {
            if (Game.realTime - portalFxRequestTime < PORTAL_FX_RETRY_TIMEOUT) {
                portalFxRequested = true;
                Game.runOnRenderThread(this::trySpawnPortalFx);
            }
            return;
        }
        portalFx = BzmdrPortalFx.spawn(portalCell);
    }

}
