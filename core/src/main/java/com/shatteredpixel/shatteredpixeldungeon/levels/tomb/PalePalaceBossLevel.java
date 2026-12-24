package com.shatteredpixel.shatteredpixeldungeon.levels.tomb;

import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.CHASM;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.EMPTY_SP;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.ENTRANCE;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.EXIT;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.SIGN;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.tumulus.Egret;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.plot.EgretPlot;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.timing.VirtualActor;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.DeadLaser;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.WhiteFlowerCircle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndDialog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class PalePalaceBossLevel extends Level {

    private static final int WIDTH = 25;
    private static final int HEIGHT = 30;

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
            S, S, S, S, S, S, S, S, S, S, S, W, W, W, S, S, S, S, S, S, S, S, S, S, S,
            S, S, S, S, S, S, S, S, W, W, W, W, W, W, W, W, W, S, S, S, S, S, S, S, S,
            S, S, S, S, S, S, S, W, W, W, W, W, W, W, W, W, W, W, S, S, S, S, S, S, S,
            S, S, S, S, S, S, W, W, W, W, W, W, W, W, W, W, W, W, W, S, S, S, S, S, S,
            S, S, S, S, S, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, S, S, S, S, S,
            S, S, S, S, S, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, S, S, S, S, S,
            S, S, S, S, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, S, S, S, S,
            S, S, S, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, S, S, S,
            S, S, S, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, S, S, S,
            S, S, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, S, S,
            S, S, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, S, S,
            S, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, S,
            S, W, W, W, W, W, W, W, W, W, W, W, P, W, W, W, W, W, W, W, W, W, W, W, S,
            W, W, W, W, W, W, W, W, W, P, P, P, P, P, P, P, W, W, W, W, W, W, W, W, W,
            W, W, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, W, W,
            W, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, W,
            W, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, W,
            W, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, W,
            W, W, W, W, W, P, P, P, P, P, P, P, R, P, P, P, P, P, P, P, W, W, W, W, W,
            W, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, W,
            W, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, W,
            W, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, W,
            S, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, S,
            S, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, S,
            S, W, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, W, S,
            S, S, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, S, S,
            S, S, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, S, S,
            S, S, S, W, W, W, P, P, P, P, P, P, P, P, P, P, P, P, P, W, W, W, S, S, S,
            S, S, S, S, W, W, W, P, P, P, P, P, P, P, P, P, P, P, W, W, W, S, S, S, S,
            S, S, S, S, S, S, W, W, W, W, W, W, W, W, W, W, W, W, W, S, S, S, S, S, S
    };

    private static final int BOSS_SPAWN = 312;
    private static final int FLOWER_SPAWN = 512;
    /** palace_apse 顶部玫瑰花窗在游戏里的格子坐标 */
    private static final int LASER_SOURCE = 162;

    private int status = 0;
    private boolean introStarted = false;
    private boolean bossDefeated = false;
    private long introStartTime = 0L;
    private WhiteFlowerCircle introFlower = null;

    private boolean awaitingDialogue = false;
    private boolean dialogueStarted = false;
    private boolean dialogueDone = false;

    /** 暂时关闭对话，直接开始 Boss 战。恢复对话时改回 true。 */
    private static final boolean DIALOGUE_ENABLED = false;

    /** 读档后等待 GameScene/英雄精灵就绪的最大重试帧数（约 20 秒@60fps）。 */
    private static final int SCENE_READY_MAX_RETRIES = 1200;

    //TODO 等待正式音乐到达
    @Override
    public void playLevelMusic(){
        Music.playModeBGM("music/tomb/tomb2.mp3",true);
    }

    @Override
    public void playBossMusic() {
        Music.playModeBGM("music/tomb/egret.ogg", true);
    }

    @Override
    public void occupyCell(Char ch) {
        super.occupyCell(ch);

        if (ch != Dungeon.hero) {
            return;
        }

        // 参考 RogerBossLevel：玩家进入楼层后向前走两步（离入口 2 格）触发锁定
        if (status == 0 && !bossDefeated
                && entrance() >= 0 && distance(Dungeon.hero.pos, entrance()) >= 3) {
            status = 1;
            seal();
            return;
        }

        // 开场特效被窗口调整/读档打断时，直接兜底生成白鹭
        if (introStarted && !hasEgret() && !bossDefeated
                && introStartTime > 0L && Game.realTime - introStartTime > 4000L) {
            Game.runOnRenderThread(this::spawnEgretFallback);
        }

        // 白鹭在 throne 等待对话，玩家靠近后开始
        if (DIALOGUE_ENABLED && awaitingDialogue
                && !dialogueStarted && !dialogueDone && !bossDefeated) {
            Egret egret = findEgret();
            if (egret != null
                    && Dungeon.level.distance(Dungeon.hero.pos, egret.pos) <= 1) {
                startDialogue();
            }
        }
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

        if (!introStarted && !bossDefeated && !hasEgret()) {
            introStarted = true;
            introStartTime = Game.realTime;
            Game.runOnRenderThread(this::startIntro);

            // 参考 Roger：即使开场特效被窗口调整/读档中断，也必须保证白鹭最终登场
            VirtualActor.delay(6f, () -> Game.runOnRenderThread(this::spawnEgretFallback));
        }

        Level.set(entrance(), EMPTY_SP);
        GameScene.updateMap(entrance());
        Dungeon.observe();

        Level.set(exit(), EMPTY_SP);
        GameScene.updateMap(exit());
        Dungeon.observe();
    }

    private void startIntro() {
        if (Dungeon.level != this || bossDefeated || hasEgret()) {
            return;
        }

        introStartTime = Game.realTime;

        float cx = (FLOWER_SPAWN % width() + 0.5f) * DungeonTilemap.SIZE;
        float cy = (FLOWER_SPAWN / width() + 0.5f) * DungeonTilemap.SIZE;

        // 从 palace_apse 顶部的玫瑰花窗（162）向 537 落下一道持续天降光柱
        PointF from = new PointF(
                (LASER_SOURCE % width() + 0.5f) * DungeonTilemap.SIZE,
                (LASER_SOURCE / width() + 0.5f) * DungeonTilemap.SIZE);
        PointF to = new PointF(cx, cy);

        DeadLaser beam = new DeadLaser(cx, from.y, to.y);
        if (Dungeon.hero != null && Dungeon.hero.sprite != null && Dungeon.hero.sprite.parent != null) {
            Dungeon.hero.sprite.parent.add(beam);
        }

        GameScene.flash(0x28BFEFFF);
        Camera.main.shake(0.9f, 1.4f);
        Sample.INSTANCE.play(Assets.Sounds.RAY);

        // 光柱落地的同时花就开始绽放，避免特效链中断时看不到花
        bloomFlower(cx, cy);
    }

    private void bloomFlower(float cx, float cy) {
        if (Dungeon.level != this || bossDefeated || hasEgret()) {
            return;
        }

        if (introFlower != null) {
            introFlower.killAndErase();
            introFlower = null;
        }

        introFlower = new WhiteFlowerCircle(cx, cy, 48f);
        introFlower.setOnShatter(this::onFlowerShattered);
        if (Dungeon.hero != null && Dungeon.hero.sprite != null && Dungeon.hero.sprite.parent != null) {
            Dungeon.hero.sprite.parent.add(introFlower);
        }

        CellEmitter.get(FLOWER_SPAWN).burst(Speck.factory(Speck.LIGHT), 40);
        CellEmitter.get(FLOWER_SPAWN).burst(Speck.factory(Speck.STAR), 16);
        Splash.at(new PointF(cx, cy), 0x37E3D0, 24);
        Camera.main.shake(0.6f, 1f);
    }

    /** 花破碎的同一帧生成白鹭，之后由她自行尝试回到王座。 */
    private void onFlowerShattered() {
        introFlower = null;

        CellEmitter.get(FLOWER_SPAWN).burst(Speck.factory(Speck.LIGHT), 30);
        CellEmitter.get(FLOWER_SPAWN).burst(Speck.factory(Speck.STAR), 12);
        Sample.INSTANCE.play(Assets.Sounds.SHATTER);

        final Egret egret = spawnEgretAt(FLOWER_SPAWN);
        if (egret != null) {
            VirtualActor.delayVisual(1f, () -> moveEgretToThrone(egret));
        }
    }

    private Egret spawnEgretAt(int cell) {
        if (Dungeon.level != this || bossDefeated || hasEgret()) {
            return null;
        }

        // 目标格被玩家占用或不可站立时就近落到安全空格，绝不让玩家参与换位/叠格
        int spawnCell = nearestFreeStandCell(cell);
        if (spawnCell < 0) {
            return null;
        }

        Egret egret = new Egret();
        egret.pos = spawnCell;
        egret.state = egret.HUNTING;
        egret.setIntroPending(true);
        GameScene.add(egret);
        Dungeon.level.occupyCell(egret);

        if (egret.sprite != null) {
            egret.sprite.visible = true;
            egret.sprite.alpha(0f);
            if (Dungeon.hero != null && Dungeon.hero.sprite != null && Dungeon.hero.sprite.parent != null) {
                Dungeon.hero.sprite.parent.add(new AlphaTweener(egret.sprite, 1f, 0.8f));
            } else {
                egret.sprite.alpha(1f);
            }
        }

        return egret;
    }

    private void spawnEgretFallback() {
        if (Dungeon.level != this || bossDefeated) {
            return;
        }
        if (!isBossSceneReady()) {
            runWhenBossSceneReady(this::spawnEgretFallback);
            return;
        }

        // 若白鹭已经生成（例如还停在花的位置），直接把她送回王座
        Egret existing = findEgret();
        if (existing != null) {
            moveEgretToThrone(existing);
            return;
        }

        if (introFlower != null) {
            introFlower.killAndErase();
            introFlower = null;
        }

        Egret egret = spawnEgretAt(BOSS_SPAWN);
        if (egret != null) {
            egret.setIntroPending(false);
            if (DIALOGUE_ENABLED && !dialogueDone) {
                awaitingDialogue = true;
                egret.setAwaitingDialogue(true);
            }
            if (egret.sprite != null) {
                egret.sprite.alpha(1f);
            }
            unlockHero();
            if (DIALOGUE_ENABLED) {
                tryStartDialogue();
            } else {
                startBossImmediately(egret);
            }
        }
    }

    private void moveEgretToThrone(Egret egret) {
        if (egret == null || !egret.isAlive() || Dungeon.level != this) {
            return;
        }

        egret.setIntroPending(false);

        if (DIALOGUE_ENABLED && !dialogueDone) {
            awaitingDialogue = true;
            egret.setAwaitingDialogue(true);
        }

        // 这次只是白鹭自己传送到王座，不参与和玩家的换位。
        // 王座被玩家占住时就近找安全空格落脚，避免强制写入王座坐标后两人叠在同一格。
        int target = nearestFreeStandCell(BOSS_SPAWN);
        if (target < 0) {
            VirtualActor.delayVisual(0.5f, () -> moveEgretToThrone(egret));
            return;
        }

        // 场景尚未创建精灵时不能走 teleport（appear 会直接访问 sprite）
        if (egret.sprite == null) {
            egret.pos = target;
            GameScene.add(egret);
            Dungeon.level.occupyCell(egret);
            if (egret.sprite == null) {
                return;
            }
        }

        if (!ScrollOfTeleportation.teleportToLocation(egret, target)) {
            // 目标可能刚被占用或不可达：重新找最近的空格再直接放置
            target = nearestFreeStandCell(target);
            if (target < 0) {
                VirtualActor.delayVisual(0.5f, () -> moveEgretToThrone(egret));
                return;
            }
            egret.pos = target;
            if (egret.sprite != null) {
                egret.sprite.place(target);
            }
            Dungeon.level.occupyCell(egret);
        }

        egret.sprite.alpha(1f);
        unlockHero();
        if (DIALOGUE_ENABLED) {
            tryStartDialogue();
        } else {
            startBossImmediately(egret);
        }
    }

    private void tryStartDialogue() {
        if (!DIALOGUE_ENABLED || !awaitingDialogue
                || dialogueStarted || dialogueDone || bossDefeated) {
            return;
        }

        Egret egret = findEgret();
        if (egret == null || Dungeon.hero == null || !Dungeon.hero.isAlive()) {
            return;
        }

        if (Dungeon.level.distance(Dungeon.hero.pos, egret.pos) <= 1) {
            startDialogue();
        }
    }

    private void startDialogue() {
        if (!DIALOGUE_ENABLED || !awaitingDialogue
                || dialogueStarted || dialogueDone || bossDefeated) {
            return;
        }
        dialogueStarted = true;

        Game.runOnRenderThread(() -> {
            if (Dungeon.level == this && awaitingDialogue && !dialogueDone) {
                GameScene.show(new WndDialog(new EgretPlot(this::finishDialogue), false));
            }
        });
    }

    private void finishDialogue() {
        if (dialogueDone) {
            return;
        }
        dialogueDone = true;
        awaitingDialogue = false;

        Egret egret = findEgret();
        if (egret != null) {
            egret.setAwaitingDialogue(false);
            egret.enrage();
            moveEgretToFront(egret);
            egret.startBossFight();
        }
        unlockHero();
    }

    /** 对话暂时关闭时，白鹭到王座后直接进入 Boss 战。 */
    private void startBossImmediately(Egret egret) {
        if (egret == null || !egret.isAlive()) {
            return;
        }
        if (!isBossSceneReady()) {
            runWhenBossSceneReady(() -> {
                if (Dungeon.level == this && egret.isAlive()) {
                    startBossImmediately(egret);
                }
            });
            return;
        }

        awaitingDialogue = false;
        dialogueStarted = false;
        dialogueDone = true;

        egret.setAwaitingDialogue(false);
        egret.startBossFight();
        unlockHero();
    }

    private void moveEgretToFront(Egret egret) {
        int front = 512;
        if (front >= length() || solid[front] || !passable[front] || Actor.findChar(front) != null) {
            front = findDialogueFrontCell();
        }

        if (front < 0) {
            return;
        }

        if (!ScrollOfTeleportation.teleportToLocation(egret, front)) {
            egret.pos = front;
            if (egret.sprite != null) {
                egret.sprite.place(front);
            }
            Dungeon.level.occupyCell(egret);
        }

        if (egret.sprite != null) {
            egret.sprite.alpha(1f);
        }
    }

    /**
     * 返回离 origin 最近的安全空格：origin 本身可站立且无人时优先使用，
     * 否则按距离由近到远搜索。用于白鹭出场/回王座时避开玩家，不进行任何换位。
     */
    private int nearestFreeStandCell(int origin) {
        if (origin < 0 || origin >= length()) {
            return -1;
        }
        int maxRadius = Math.max(width(), height());
        for (int r = 0; r <= maxRadius; r++) {
            for (int cell = 0; cell < length(); cell++) {
                if (distance(origin, cell) != r) {
                    continue;
                }
                if (solid[cell] || !passable[cell] || avoid[cell] || Actor.findChar(cell) != null) {
                    continue;
                }
                return cell;
            }
        }
        return -1;
    }

    private int findDialogueFrontCell() {
        int origin = BOSS_SPAWN + width();
        for (int r = 1; r <= 6; r++) {
            for (int cell = 0; cell < length(); cell++) {
                if (distance(origin, cell) != r) {
                    continue;
                }
                if (solid[cell] || !passable[cell] || Actor.findChar(cell) != null) {
                    continue;
                }
                return cell;
            }
        }
        return -1;
    }

    /** 白鹭到达王座后立刻解除出场期间的玩家回合锁定。 */
    private void unlockHero() {
        if (Dungeon.level != this) {
            return;
        }
        if (Dungeon.hero == null || !Dungeon.hero.isAlive()) {
            return;
        }
        // 读档/开场阶段请等英雄精灵挂到 GameScene 后再 ready()，否则 sprite/场景相关逻辑会空指针
        if (!isBossSceneReady()) {
            runWhenBossSceneReady(this::unlockHero);
            return;
        }

        Dungeon.hero.ready();

        // Actor 线程可能在同帧再次把英雄置忙，补几次确保输入真正恢复
        VirtualActor.delayVisual(0.2f, this::unlockHeroOnce);
        VirtualActor.delayVisual(0.6f, this::unlockHeroOnce);
        VirtualActor.delayVisual(1.0f, this::unlockHeroOnce);
    }

    private void unlockHeroOnce() {
        if (Dungeon.level != this) {
            return;
        }
        if (Dungeon.hero != null && Dungeon.hero.isAlive() && isBossSceneReady()) {
            Dungeon.hero.ready();
        }
    }

    private Egret findEgret() {
        if (Dungeon.level == null) {
            return null;
        }
        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (mob instanceof Egret && mob.isAlive()) {
                return (Egret) mob;
            }
        }
        return null;
    }

    private boolean hasEgret() {
        return findEgret() != null;
    }

    /**
     * 读档专用：Dungeon.loadLevel 在反序列化关卡时 Dungeon.level 仍为 null，
     * 此时不能通过 findEgret()（它依赖 Dungeon.level）判断白鹭是否存在，
     * 否则会误走保底逻辑并把已移动的白鹭传回王座。
     */
    private Egret findEgretLocal() {
        for (Mob mob : mobs.toArray(new Mob[0])) {
            if (mob instanceof Egret && mob.isAlive()) {
                return (Egret) mob;
            }
        }
        return null;
    }

    public void onEgretDefeated() {
        bossDefeated = true;
    }

    private static final String INTRO_KEY = "egret_intro";
    private static final String DEFEATED_KEY = "egret_defeated";
    private static final String STATUS_KEY = "egret_status";
    private static final String AWAITING_DIALOGUE_KEY = "egret_awaiting_dialogue";
    private static final String DIALOGUE_DONE_KEY = "egret_dialogue_done";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(INTRO_KEY, introStarted);
        bundle.put(DEFEATED_KEY, bossDefeated);
        bundle.put(STATUS_KEY, status);
        bundle.put(AWAITING_DIALOGUE_KEY, awaitingDialogue);
        bundle.put(DIALOGUE_DONE_KEY, dialogueDone);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        introStarted = bundle.getBoolean(INTRO_KEY);
        bossDefeated = bundle.getBoolean(DEFEATED_KEY);
        status = bundle.getInt(STATUS_KEY);
        awaitingDialogue = bundle.contains(AWAITING_DIALOGUE_KEY)
                && bundle.getBoolean(AWAITING_DIALOGUE_KEY);
        dialogueDone = bundle.contains(DIALOGUE_DONE_KEY)
                && bundle.getBoolean(DIALOGUE_DONE_KEY);
        dialogueStarted = false;

        // 白鹭结局已完成（或 BZMDR 已被击败）后再次进入20层：不再触发白鹭Boss战/保底生成
        if (Statistics.bzmdrDefeated || Statistics.egretDefeated) {
            bossDefeated = true;
            awaitingDialogue = false;
            dialogueDone = true;
        }

        if (!DIALOGUE_ENABLED) {
            awaitingDialogue = false;
            dialogueDone = true;
        }

        Egret restoredEgret = findEgretLocal();
        if (introStarted && !bossDefeated && restoredEgret == null) {
            runWhenBossSceneReady(this::spawnEgretFallback);
        } else if (introStarted && !bossDefeated && !DIALOGUE_ENABLED) {
            if (restoredEgret != null) {
                final Egret egret = restoredEgret;
                runWhenBossSceneReady(() -> {
                    if (Dungeon.level == this && egret.isAlive()) {
                        startBossImmediately(egret);
                    }
                });
            }
        } else if (introStarted && !bossDefeated && awaitingDialogue && !dialogueDone) {
            if (restoredEgret != null) {
                restoredEgret.setAwaitingDialogue(true);
            }
            runWhenBossSceneReady(this::tryStartDialogue);
        }
    }

    /**
     * 读档流程在 InterlevelScene 的加载线程中调用 {@link #restoreFromBundle(Bundle)}，
     * 此时 GameScene 与英雄精灵都还没有创建。若立刻在渲染线程执行依赖 UI/精灵的逻辑，
     * 会在 {@code Dungeon.hero.ready()} 等处触发空指针。
     *
     * <p>这里逐帧等待 GameScene 与英雄精灵就绪后再执行；离开当前楼层则直接取消。
     * 设最大重试次数，避免加载失败时无限重投。</p>
     */
    private void runWhenBossSceneReady(Runnable action) {
        runWhenBossSceneReady(action, 0);
    }

    private void runWhenBossSceneReady(Runnable action, int attempt) {
        Game.runOnRenderThread(() -> {
            if (Dungeon.level != this) {
                return;
            }
            if (!isBossSceneReady()) {
                if (attempt < SCENE_READY_MAX_RETRIES) {
                    runWhenBossSceneReady(action, attempt + 1);
                }
                return;
            }
            action.run();
        });
    }

    /** GameScene 是否已创建完成，且英雄精灵已挂到场景中。 */
    private boolean isBossSceneReady() {
        return GameScene.scene != null
                && Dungeon.hero != null
                && Dungeon.hero.sprite != null
                && Dungeon.hero.sprite.parent != null;
    }

    @Override
    protected boolean build() {
        feeling = Feeling.NONE;
        setSize(WIDTH, HEIGHT);
        map = code_map.clone();

        int enter = 712;
        LevelTransition entrance = new LevelTransition(this, enter, LevelTransition.Type.REGULAR_ENTRANCE);
        transitions.add(entrance);

        int entra = 462;
        LevelTransition exit = new LevelTransition(this, entra, LevelTransition.Type.REGULAR_EXIT);
        transitions.add(exit);

        CustomTilemap vis = new townBehind();
        vis.pos(0, 0);
        customTiles.add(vis);

        CustomTilemap via = new townAbove();
        via.pos(0, 0);
        customTiles.add(via);

        // 白鹭结局已完成（或 BZMDR 已被击败）后再次进入20层：白鹭战后楼层，入口/出口直接开放
        if (Statistics.bzmdrDefeated || Statistics.egretDefeated) {
            bossDefeated = true;
            Level.set(entrance(), ENTRANCE, this);
            Level.set(exit(), EXIT, this);
        }

        return true;
    }

    @Override
    protected void createMobs() {
        // 白魔女不再常驻：由 seal() 开场动画结束后在 BOSS_SPAWN 生成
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
            texture = Assets.Environment.TOMB_PALACE;

            tileW = 25;
            tileH = 30;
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


    public static class townAbove extends CustomTilemap {

        {
            texture = Assets.Environment.TOMB_PALACE;

            tileW = 25;
            tileH = 30;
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
    public boolean activateTransition(Hero hero, LevelTransition transition) {
        // 结局2（等她醒来）后返程：清掉20层的已生成缓存，让20层按 amuletObtained 重新生成
        // 为 AbyssBzmdrBossLevel，而不是继续读档回到已击败白鹭的 PalePalace。
        if (Dungeon.depth == 20 && Statistics.Tomb_Reach && Statistics.amuletObtained) {
            Dungeon.generatedLevels.remove(Integer.valueOf(Dungeon.depth + 1000 * Dungeon.branch));
        }
        if(Dungeon.depth == 20 && Statistics.Tomb_Reach && transition.type == LevelTransition.Type.REGULAR_ENTRANCE){
            TimekeepersHourglass.timeFreeze timeFreeze = Dungeon.hero.buff(TimekeepersHourglass.timeFreeze.class);
            if (timeFreeze != null) timeFreeze.disarmPresses();
            Swiftthistle.TimeBubble timeBubble = Dungeon.hero.buff(Swiftthistle.TimeBubble.class);
            if (timeBubble != null) timeBubble.disarmPresses();
            InterlevelScene.mode = InterlevelScene.Mode.ASCEND;
            InterlevelScene.curTransition = new LevelTransition();
            InterlevelScene.curTransition.destDepth = 20;
            InterlevelScene.curTransition.destType = LevelTransition.Type.REGULAR_EXIT;
            InterlevelScene.curTransition.destBranch = 1;
            InterlevelScene.curTransition.type = LevelTransition.Type.REGULAR_EXIT;
            InterlevelScene.curTransition.centerCell = -1;
            Game.switchScene(InterlevelScene.class);
            return false;
        } else {
            return super.activateTransition(hero,transition);
        }
    }

}
