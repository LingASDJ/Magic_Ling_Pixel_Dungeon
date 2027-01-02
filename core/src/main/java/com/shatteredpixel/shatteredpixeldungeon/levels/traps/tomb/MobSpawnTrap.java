package com.shatteredpixel.shatteredpixeldungeon.levels.traps.tomb;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.tomb.DeadTowerRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class MobSpawnTrap extends Trap {

    {
        color = TOMB;
        shape = STARS;
        canBeHidden = false;
    }

    @Override
    public void activate() {

        // 与塌方陷阱一样不在 Boss 层生效；
        if (Dungeon.bossLevel()
                || (Statistics.bossRushMode && Dungeon.RushBossLevel())) {
            GLog.w(Messages.get(this, "res_none"));
            return;
        }

        // 先清空本层敌人，再召唤新的一批（静默移除，不发经验/掉落/统计）
        // 不处理死亡晶塔、大小Boss、剧情怪物
        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (mob.alignment == Char.Alignment.ENEMY
                    && !isProtectedFromSpawnTrap(mob)) {
                mob.mpRemoveMirror();
            }
        }

        ArrayList<Class<? extends Mob>> mobPool = MobSpawner.getMobRotation(Dungeon.depth);

        int spawnedCount = 0;

        for (Class<? extends Mob> mobClass : mobPool) {

            Mob mob = Reflection.newInstance(mobClass);
            if (mob == null || isProtectedFromSpawnTrap(mob)) {
                continue;
            }

            if(Random.Int(16)<8){
                ChampionEnemy.rollForChampion(mob);
                ChampionEnemy.rollForStateLing(mob);
            }

            int spawnPos = Dungeon.level.randomRespawnCell(mob);
            if (spawnPos == -1) break;

            mob.pos = spawnPos;
            mob.state = mob.WANDERING;

            GameScene.add(mob);
            spawnedCount++;
        }

        if (spawnedCount > 0) {
            GLog.w(Messages.get(this, "res", spawnedCount));
        } else {
            GLog.w(Messages.get(this, "res_none"));
        }

        if (Dungeon.level.heroFOV[pos]) {
            GameScene.flash(0x80FFFFFF);
            Sample.INSTANCE.play(Assets.Sounds.DEATH);
        }
    }

    private static boolean isProtectedFromSpawnTrap(Mob mob) {
        return mob instanceof DeadTowerRoom.DeadTower
                || mob.properties().contains(Char.Property.BOSS)
                || mob.properties().contains(Char.Property.MINIBOSS)
                || mob.properties().contains(Char.Property.STORY);
    }
}