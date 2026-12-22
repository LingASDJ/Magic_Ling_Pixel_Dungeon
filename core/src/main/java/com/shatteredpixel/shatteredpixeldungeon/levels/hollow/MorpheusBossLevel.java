package com.shatteredpixel.shatteredpixeldungeon.levels.hollow;

import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.CHASM;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.EMPTY_SP;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.WALL;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.hollow.Morphs;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.hollow.TowerGods;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.hollow.TowerMachine;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.hollow.TowerMind;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.hollow.TowerTime;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.timing.VirtualActor;
import com.shatteredpixel.shatteredpixeldungeon.effects.MorphsIntroFx;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.AlarmTrap;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class MorpheusBossLevel extends Level {

    public int levelIDStatus = 0;

    /** 开场演出是否已播完（或读档跳过）；保证每次开战只播一次。 */
    private boolean introPlayed = false;

    /** 开场演出是否进行中（期间不封门、不生成四塔，锁定英雄操作）。 */
    private boolean introPlaying = false;

    /** 开场演出开始时刻（Game.realTime），用于兜底超时。 */
    private long introStartTime = 0L;

    /** 当前开场演出实例，仅用于超时强制结束。 */
    private MorphsIntroFx introFx = null;

    /** 四座塔是否已在此次开战中生成，避免 seal() 被重复调用时重复刷塔。 */
    private boolean towersSpawned = false;

    /** 开场演出兜底超时（毫秒）：演出正常 7.6s；超过该值仍未回调（场景异常等）则强制收尾。 */
    private static final long INTRO_TIMEOUT = 14000L;

    private static final String STATUS_KEY = "level_id_status";
    private static final String INTRO_PLAYED_KEY = "intro_played";

    {
        color1 = 0x801500;
        color2 = 0xa68521;
        viewDistance = 16;
        extraGlass = false;
    }

    @Override
    public void storeInBundle( Bundle bundle ) {
        super.storeInBundle(bundle);
        bundle.put(STATUS_KEY, levelIDStatus);
        bundle.put(INTRO_PLAYED_KEY, introPlayed);
    }

    @Override
    public void restoreFromBundle( Bundle bundle ) {
        super.restoreFromBundle( bundle );
        levelIDStatus = bundle.contains(STATUS_KEY) ? bundle.getInt(STATUS_KEY) : 0;

        // 读档时不再处于演出中；进行中的演出实例由场景重建自行清理
        introPlaying = false;
        introFx = null;
        introStartTime = 0L;

        // 是否跳过开场：
        //  - 存档记录了“开场已播完”（INTRO_PLAYED_KEY=true）：跳过，继续战斗；
        //  - 已开战（levelIDStatus>=1 或楼层已锁定，兼容旧存档）：视为已播完，避免重复演出；
        //  - 开战前读档（levelIDStatus=0）或开场中退出重进（演出未置位）：不跳过，重播开场。
        boolean savedIntro = bundle.contains(INTRO_PLAYED_KEY)
                ? bundle.getBoolean(INTRO_PLAYED_KEY)
                : (levelIDStatus >= 1 || locked);
        introPlayed = savedIntro || levelIDStatus >= 1 || locked;

        // 四塔是否已生成（四塔随存档恢复）：已开战的存档不再补刷
        towersSpawned = levelIDStatus >= 1;
    }

    @Override
    public boolean activateTransition(Hero hero, LevelTransition transition) {
        return false;
    }

    @Override
    public void playLevelMusic(){
        Music.playModeBGM(Assets.Music.MORP_BOSS, true);
    }

    @Override
    public void playBossMusic(){
        Music.playModeBGM(Assets.Music.MORP_BOSS,true);
    }

    private static final int WIDTH = 25;
    private static final int HEIGHT = 25;

    private static final int S = CHASM;
    private static final int G = WALL;
    private static final int E = EMPTY_SP;

    private static final int[] code_map = {
            S,S,S,S,S,S,S,S,G,G,G,G,G,G,G,G,S,S,S,S,S,S,S,S,S,
            S,S,S,S,S,G,G,G,G,E,E,E,E,E,E,G,G,G,G,S,S,S,S,S,S,
            S,S,S,S,G,G,E,E,E,E,E,E,E,E,E,E,E,E,G,G,S,S,S,S,S,
            S,S,S,S,G,E,E,E,E,E,E,E,E,E,E,E,E,E,E,G,G,S,S,S,S,
            S,S,G,G,G,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,G,G,G,S,S,
            S,S,G,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,G,G,S,
            S,S,G,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,G,S,
            S,G,G,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,G,S,
            S,G,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,G,G,
            G,G,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,G,
            G,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,G,
            G,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,G,
            G,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,G,
            G,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,G,
            G,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,G,
            G,G,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,G,
            S,G,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,G,G,
            S,G,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,G,S,
            S,G,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,G,S,
            S,G,G,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,G,G,S,
            S,S,G,G,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,G,G,S,S,
            S,S,S,G,G,G,E,E,E,E,E,E,E,E,E,E,E,E,E,E,E,G,S,S,S,
            S,S,S,S,S,G,G,G,E,E,E,E,E,E,E,E,E,E,G,G,G,G,S,S,S,
            S,S,S,S,S,S,S,G,G,G,E,E,E,E,E,G,G,G,G,S,S,S,S,S,S,
            S,S,S,S,S,S,S,S,S,G,G,G,G,G,G,G,S,S,S,S,S,S,S,S,S,
    };

    @Override
    protected boolean build() {
        setSize(WIDTH, HEIGHT);
        map = code_map.clone();

        int entrance = 412;
        int exit = 0;

        LevelTransition enter = new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE);
        transitions.add(enter);

        LevelTransition exits = new LevelTransition(this, exit, LevelTransition.Type.REGULAR_EXIT);
        transitions.add(exits);

        CustomTilemap vis = new GalaxyBackGround();
        vis.pos(0, 0);
        customTiles.add(vis);

        return true;
    }

    @Override
    protected void createMobs() {
        Morphs morphs = new Morphs();
        morphs.pos = 312;
        mobs.add(morphs);
    }

    @Override
    public void occupyCell( Char ch ) {
        super.occupyCell(ch);

        // 首次踏入即进入 Boss 战：先播一次墨菲斯的梦境开场，演出结束再封门/刷塔
        if (levelIDStatus == 0 && ch == Dungeon.hero) {
            startBattle();
        }
    }

    // ==================== 开场演出（MorphsIntroFx） ====================

    /**
     * 由 {@code GameScene.create} 在场景与 UI 全部构建完成后调用：
     * 本层尚未开战且开场未播过时，<b>立即自动播放</b>墨菲斯梦境剧场开场（梦雾 → 梦幕拉开 → 梦神显形 → 谢幕），无需玩家先移动。
     * 这样进入楼层、重置楼层（InterlevelScene.Mode.RESET）与读档重进都能稳定看到开场；
     * 已开战的存档（introPlayed/levelIDStatus）仍会跳过。
     */
    public void ensureIntroForScene() {
        if (Dungeon.level != this || introPlaying || introPlayed || levelIDStatus != 0) {
            return;
        }
        if (Dungeon.hero == null || !Dungeon.hero.isAlive()) {
            return;
        }
        if (GameScene.scene == null || PixelScene.uiCamera == null) {
            return;
        }
        startBattle();
    }

    /**
     * 触发 Boss 战：进入楼层（{@link #ensureIntroForScene()}）或首次移动时先播一次墨菲斯的梦境剧场开场
     * （“梦雾入梦 → 梦幕拉开/演出开幕 → 星海舞台 → 梦神显形 → 幕布合拢谢幕”，与 BZMDR 的出场不同），
     * 演出结束后在 {@link #finishIntro()} 中封门、刷出四塔并正式开战。
     * 异常/场景未就绪时回退到直接开战的旧流程。
     */
    private void startBattle() {
        if (levelIDStatus != 0 || introPlaying) {
            return;
        }
        if (introPlayed) {
            // 兜底：开场已标记完成但尚未开战（旧档/异常）→ 直接开战
            levelIDStatus = 1;
            seal();
            return;
        }
        // 场景尚未就绪（读档早期/切场景瞬间）：等下一次移动再触发，避免在空场景上生成特效/塔
        if (GameScene.scene == null || PixelScene.uiCamera == null) {
            return;
        }
        Morphs boss = findMorphs();
        if (boss == null) {
            // Boss 缺失（异常/旧档）：不卡流程，按旧逻辑直接开战
            levelIDStatus = 1;
            introPlayed = true;
            seal();
            return;
        }
        startIntro(boss);
    }

    /**
     * 开战开场：锁定英雄 → 播放 {@link MorphsIntroFx}（约 7.6 秒：“梦雾入梦 → 梦境剧场开幕 →
     * 星海舞台 → 梦神显形 → 幕布合拢谢幕”）→ 结束后由 finishIntro 开战。
     * 镜头交给演出控制：先保留玩家视角看梦雾蔓延，入梦后再移向墨菲斯。
     */
    private void startIntro(Morphs boss) {
        introPlaying = true;
        introStartTime = Game.realTime;
        introFx = null;

        // 开场即锁住英雄；镜头不立即拉到 Boss，由 MorphsIntroFx 在入梦后再移动，避免与 BZMDR 的开场同质化
        lockHero();
        playBossMusic();

        try {
            introFx = MorphsIntroFx.play(this::finishIntro, boss);
        } catch (Throwable t) {
            // 演出创建异常（字体/UI 资源等）：输出堆栈便于排查，同时不卡流程，直接走结束流程进入普通开战
            t.printStackTrace();
            introFx = null;
        }
        if (introFx == null) {
            finishIntro();
            return;
        }
        // 兜底：演出回调异常丢失时，超过 INTRO_TIMEOUT 强制收尾
        VirtualActor.delayVisual(INTRO_TIMEOUT / 1000f, this::checkIntroTimeout);
    }

    private void checkIntroTimeout() {
        if (introPlaying && Game.realTime - introStartTime > INTRO_TIMEOUT) {
            forceFinishIntro();
        }
    }

    /**
     * 开场演出结束（或被打断）：墨菲斯喊出台词、封门并刷出四塔/给英雄隐身，
     * 镜头还给玩家并解锁操作。正常路径下四塔在演出结束后才生成。
     */
    private void finishIntro() {
        if (!introPlaying) {
            return;
        }
        MorphsIntroFx fx = introFx;
        introFx = null;
        introPlaying = false;

        // 场景销毁/切换中（例如玩家在开场演出期间退出游戏）：Sprite/UI/镜头都已销毁，
        // 绝不能再调用 seal()/notice()/Camera 等，只解除英雄暂停标记。
        if (GameScene.scene == null || Dungeon.level != this) {
            if (Dungeon.hero != null) {
                Dungeon.hero.transforming = false;
            }
            return;
        }

        introPlayed = true;

        if (Dungeon.hero == null || !Dungeon.hero.isAlive()) {
            unlockHero();
            return;
        }

        // 演出正常播放过：先让墨菲斯喊出开战台词（此时 BossHealthBar 尚未分配给四塔）
        if (fx != null) {
            Morphs boss = findMorphs();
            if (boss != null && boss.sprite != null) {
                boss.notice();
            }
        }

        if (levelIDStatus == 0) {
            levelIDStatus = 1;
            // 开场内已展示过 Morpheus 标题 PNG，不再让 bossReady() 重复显示顶部横幅
            seal(fx == null);
        }

        if (Dungeon.hero.sprite != null) {
            // 镜头回到玩家并恢复跟随（开场期间由 MorphsIntroFx 在入梦后 panTo 墨菲斯）
            Camera.main.panFollow(Dungeon.hero.sprite, 5f);
        }
        unlockHero();
    }

    /** 开场兜底：强制结束正在播放的演出（kill 会触发 onFinish → finishIntro，重复调用安全）。 */
    private void forceFinishIntro() {
        if (!introPlaying) {
            return;
        }
        MorphsIntroFx fx = introFx;
        introFx = null;
        if (fx != null) {
            fx.killAndErase();
        }
        finishIntro();
    }

    /**
     * 开场期间锁定玩家：用 {@code Hero.transforming} 让英雄与整个世界暂停（比单独 busy() 更彻底），
     * 同时 busy() 阻止 CellSelector 等输入。参考 BZMDR 开场。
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

    /** 查找场上存活的墨菲斯（供关卡逻辑与开场演出使用）。 */
    public Morphs findMorphs() {
        if (mobs == null) {
            return null;
        }
        for (Mob mob : mobs.toArray(new Mob[0])) {
            if (mob instanceof Morphs && mob.isAlive()) {
                return (Morphs) mob;
            }
        }
        return null;
    }

    // ==================== 封门 / 四塔 ====================

    @Override
    public void seal() {
        // 开场演出期间不提前封门/刷塔：由 finishIntro 统一收尾，避免演出中途被外部 seal() 打断开局。
        if (introPlaying) {
            return;
        }
        seal(true);
    }

    /**
     * 封门并生成四座塔/核心/警报陷阱。
     *
     * @param showBanner 是否调用 {@link GameScene#bossReady()} 显示顶部 Boss 标题横幅；
     *                   开场演出内已展示过标题时传 false，避免重复显示。
     */
    private void seal(boolean showBanner) {
        super.seal();

        if (towersSpawned) {
            return;
        }
        towersSpawned = true;

        TowerGods towerGods = new TowerGods();
        towerGods.pos = 304;
        Buff.affect(towerGods, Barrier.class).setShield(100);
        BossHealthBar.assignBoss(towerGods);
        GameScene.add(towerGods);

        TowerTime towerTime = new TowerTime();
        towerTime.pos = 512;
        Buff.affect(towerTime, Barrier.class).setShield(100);
        BossHealthBar.assignBoss(towerTime);
        GameScene.add(towerTime);

        TowerMachine towerMachine = new TowerMachine();
        towerMachine.pos = 112;
        Buff.affect(towerMachine, Barrier.class).setShield(100);
        BossHealthBar.assignBoss(towerMachine);
        GameScene.add(towerMachine);

        TowerMind towerMind = new TowerMind();
        towerMind.pos = 320;
        Buff.affect(towerMind, Barrier.class).setShield(100);
        BossHealthBar.assignBoss(towerMind);
        GameScene.add(towerMind);

        TowerMind.MindCore mindCore = new TowerMind.MindCore();
        mindCore.pos = 272;
        GameScene.add(mindCore);

        TowerMind.MindCore mindCore2 = new TowerMind.MindCore();
        mindCore2.pos = 396;
        GameScene.add(mindCore2);

        TowerMind.MindCore mindCore3 = new TowerMind.MindCore();
        mindCore3.pos = 293;
        GameScene.add(mindCore3);

        AlarmTrap alarmTrap = new AlarmTrap();
        alarmTrap.pos = 312;
        alarmTrap.activate();
        if (showBanner) {
            GameScene.bossReady();
        }
        Buff.affect(Dungeon.hero, Invisibility.class, 10f);
    }

    public static class GalaxyBackGround extends CustomTilemap {

        {
            texture = Assets.Environment.GALAXY_BACKGROUND;

            tileW = 25;
            tileH = 25;
        }

        final int TEX_WIDTH = 25*16;

        @Override
        public Tilemap create() {

            Tilemap v = super.create();

            int[] data = mapSimpleImage(0, 0, TEX_WIDTH);

            v.map(data, tileW);
            return v;
        }

    }

    @Override
    protected void createItems() {
        Random.pushGenerator(Random.Long());
        ArrayList<Item> bonesItems = Bones.get();
        if (bonesItems != null) {
            for (Item i : bonesItems) {
                drop(i, entrance()-width()).setHauntedIfCursed().type = Heap.Type.REMAINS;
            }
        }
        Random.popGenerator();
    }

    @Override
    public String tilesTex() {
        return Assets.Environment.TILES_MORGALAXY;
    }

    @Override
    public String waterTex() {
        return Assets.Interfaces.BLACK_RECT;
    }
}
