package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.tomb;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ElementalBuff.BaseBuff.DeathBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.ColorTargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.LifeDeathTalisman;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.hollow.CustomLuaRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DeadTowerSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class DeadTowerRoom extends CustomLuaRoom.FullLuaCustomRoom {

    {
        width = 17;
        height = 17;
        map_lua_file = Assets.Map_Luas.Tomb_DeathTower_MapLua;
    }

    public static class DeadTower extends Mob {

        public boolean spawnRecorded = false;

        public static final String SPAWN_RECORDED = "spawn_recorded";

        {
            spriteClass = DeadTowerSprite.class;
            HT = HP = 150;
            defenseSkill = 0;
            baseSpeed = 0f;
            properties.add(Property.IMMOVABLE);
            properties.add(Property.TUMULUS);
            properties.add(Property.INORGANIC);
            properties.add(Property.NOKOCK);
            properties.add(Property.MINIBOSS);

            state = WANDERING;
            immunities.add(Sleep.class);
        }

        // ==========配置常量==========
        private static final int SHIELD_REGION1 = 15;    //古墓一区（11~14层）
        private static final int SHIELD_REGION2 = 20;    //古墓二区（16~19层）
        private static final int SHIELD_MAX_MULTIPLIER = 4;
        private static final int AURA_RADIUS = 4;        //9x9光环
        private static final int SUMMON_RADIUS = 3;      //7x7召唤投放区域
        private static final int SUMMON_CD = 10;
        private static final float TALISMAN_DROP_CHANCE = 0.325f;

        private static final int REGION1_MIN_DEPTH = 11, REGION1_MAX_DEPTH = 14;
        private static final int REGION2_MIN_DEPTH = 16, REGION2_MAX_DEPTH = 19;

        private int summonTimer = 0;
        private boolean firstSummon = false;
        private int nextSummonPos = -1;

        private static final String TAG_SUMMON_TIMER = "summonTimer";
        private static final String TAG_FIRST_SUMMON = "firstSummon";
        private static final String TAG_NEXT_SPAWN = "nextSummonPos";

        //精准0
        @Override
        public int attackSkill(Char target) {
            return 0;
        }

        //移动速度0
        @Override
        public float speed() {
            return 0f;
        }

        @Override
        public void move(int step) {

        }

        @Override
        protected boolean act() {

            if (!spawnRecorded){
                recordTowerAlive();
                spawnRecorded = true;
            }

            // 光环1：玩家死亡侵蚀最低锁定30%
            DeathBuff buff = hero.buff(DeathBuff.class);
            if (buff == null) {
                buff = Buff.affect(hero, DeathBuff.class);
            }
            if (buff != null && DeathBuff.level < 30) {
                DeathBuff.level = 30;
                buff.decayTimer = 0;
            }

            // 光环2：9x9范围内的死灵单位每回合获得护盾（15/20点，基于区域），上限4倍
            int shield = shieldPerTurn();
            int maxShield = shield * SHIELD_MAX_MULTIPLIER;
            int width = Dungeon.level.width();
            int cx = pos % width;
            int cy = pos / width;
            for (int dy = -AURA_RADIUS; dy <= AURA_RADIUS; dy++){
                int y = cy + dy;
                if (y < 0 || y >= Dungeon.level.height()) continue;
                for (int dx = -AURA_RADIUS; dx <= AURA_RADIUS; dx++){
                    int x = cx + dx;
                    if (x < 0 || x >= width) continue;
                    Char c = Actor.findChar(x + y * width);
                    if (c instanceof Mob && isNecroUnit((Mob) c)) {
                        Mob mob = (Mob) c;
                        Barrier barrier = mob.buff(Barrier.class);
                        if (barrier == null) {
                            barrier = Buff.affect(mob, Barrier.class);
                        }
                        if (barrier != null) {
                            int current = barrier.shielding();
                            if (current < maxShield) {
                                barrier.setShield(Math.min(current + shield, maxShield));
                            }
                        }
                    }
                }
            }

            // 索敌：先刷新自身视野，再按常规 AI 选取目标
            if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()) {
                fieldOfView = new boolean[Dungeon.level.length()];
            }
            Dungeon.level.updateFieldOfView(this, fieldOfView);
            enemy = chooseEnemy();

            boolean hasTarget = enemy != null && enemy.isAlive();
            boolean enemyTarget = enemy != null && Dungeon.level.distance(pos,enemy.pos)<=viewDistance;
            if (hasTarget && enemyTarget) {
                if (!firstSummon) {
                    // 初次索敌：立刻准备召唤，预警标记
                    nextSummonPos = pickSpawnCell();
                    if (nextSummonPos != -1){
                        triggerWarningEffect(nextSummonPos);
                    }
                    summonEnemy();
                    firstSummon = true;
                    summonTimer = SUMMON_CD;
                    nextSummonPos = -1;
                } else {
                    summonTimer--;
                    //倒计时剩余2回合 预警目标格子
                    if (summonTimer == 2) {
                        nextSummonPos = pickSpawnCell();
                        if (nextSummonPos != -1) {
                            triggerWarningEffect(nextSummonPos);
                        }
                    }
                    if (summonTimer <= 0) {
                        if (nextSummonPos == -1) {
                            nextSummonPos = pickSpawnCell();
                            if (nextSummonPos != -1) {
                                triggerWarningEffect(nextSummonPos);
                            }
                        }
                        summonEnemy();
                        summonTimer = SUMMON_CD;
                        nextSummonPos = -1;
                    }
                }
            } else {
                // 失去目标，停止召唤，重置状态
                firstSummon = false;
                summonTimer = 0;
                nextSummonPos = -1;
            }

            spend(TICK);
            return true;
        }

        /** 基于区域的每回合护盾值：古墓一区 15，古墓二区 20。 */
        private int shieldPerTurn() {
            int depth = Dungeon.depth;
            if (depth >= REGION2_MIN_DEPTH && depth <= REGION2_MAX_DEPTH) {
                return SHIELD_REGION2;
            }
            return SHIELD_REGION1;
        }

        /** 死灵单位：带有亡灵或死灵标记的生物。 */
        private static boolean isNecroUnit(Mob mob) {
            return mob != null && (mob.properties().contains(Property.UNDEAD)
                    || mob.properties().contains(Property.NECRO));
        }

        private void triggerWarningEffect(int cellPos){
            sprite.parent.add(new ColorTargetedCell(cellPos, Window.CYELLOW));
        }

        // 仅挑选可用出生格子（不生成怪物，只获取坐标用于预警）
        private int pickSpawnCell() {
            ArrayList<Integer> spawnCells = new ArrayList<>();
            for (int cell = 0; cell < Dungeon.level.length(); cell++) {
                if (Dungeon.level.insideMap(cell)
                        && Dungeon.level.passable[cell]
                        && Actor.findChar(cell) == null
                        && Dungeon.level.distance(pos, cell) <= SUMMON_RADIUS) {
                    spawnCells.add(cell);
                }
            }
            if (spawnCells.isEmpty()) return -1;
            return Random.element(spawnCells);
        }



        /**
         * 召唤机制：从本层7x7范围之外随机挑选1个死灵单位，传送到7x7范围内的随机位置。
         * 范围外没有符合条件的死灵时不进行召唤。
         */
        private void summonEnemy() {
            int spawnPos;
            if(nextSummonPos != -1
                    && Dungeon.level.passable[nextSummonPos]
                    && Actor.findChar(nextSummonPos) == null){
                spawnPos = nextSummonPos;
            }else {
                spawnPos = pickSpawnCell();
            }
            if (spawnPos == -1) return;

            // 寻找：距离塔 >3 的死灵（7×7范围外）
            ArrayList<Mob> candidates = new ArrayList<>();
            for (Mob mob : Dungeon.level.mobs){
                if (mob != this
                        && mob.isAlive()
                        && isNecroUnit(mob)
                        && Dungeon.level.distance(pos, mob.pos) > SUMMON_RADIUS){
                    candidates.add(mob);
                }
            }
            if (candidates.isEmpty()) return;

            Mob targetMob = Random.element(candidates);
            ScrollOfTeleportation.appear(targetMob, spawnPos);
            sprite.parent.add(new Beam.DeathRayS(sprite.center(), targetMob.sprite.center()));
        }

        @Override
        public void die(Object cause) {
            super.die(cause);

            DeathBuff buff = hero.buff(DeathBuff.class);
            if (buff != null) {
                DeathBuff.level = Math.max(0, DeathBuff.level - 10);
            }

            // 每个区域最后一个晶塔必定掉落生死符咒；否则 32.5% 掉落，未掉落时改为随机符石
            boolean lastOfRegion = markTowerDestroyed();
            Item drop;
            if (lastOfRegion || Random.Float() < TALISMAN_DROP_CHANCE) {
                drop = new LifeDeathTalisman();
            } else {
                drop = Generator.random(Generator.Category.STONE);
            }
            if (drop != null) {
                Dungeon.level.drop(drop, pos).sprite.drop();
            }

            GLog.h(Messages.get(this, "on_death"));
        }

        private int drDroll = Dungeon.depth;
        private int getDamageDroll;

        private static final String TAG_DAMAGE_DROLL = "damageDroll";
        private static final String TAG_DR_DROLL = "drDroll";

        @Override
        public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);
            bundle.put(TAG_SUMMON_TIMER, summonTimer);
            bundle.put(TAG_FIRST_SUMMON, firstSummon);
            bundle.put(TAG_NEXT_SPAWN, nextSummonPos);
            bundle.put(SPAWN_RECORDED, spawnRecorded);
            bundle.put(TAG_DAMAGE_DROLL, getDamageDroll);
            bundle.put(TAG_DR_DROLL, drDroll);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);
            summonTimer = bundle.getInt(TAG_SUMMON_TIMER);
            firstSummon = bundle.getBoolean(TAG_FIRST_SUMMON);
            nextSummonPos = bundle.getInt(TAG_NEXT_SPAWN);
            spawnRecorded = bundle.getBoolean(SPAWN_RECORDED);
            getDamageDroll = bundle.getInt(TAG_DAMAGE_DROLL);
            if (bundle.contains(TAG_DR_DROLL)) {
                drDroll = bundle.getInt(TAG_DR_DROLL);
            }
        }

        public void getDamageDroll(int dr){
            getDamageDroll += dr;
        }

        @Override
        public int drRoll() {
            int maxDefense = Math.max(0, drDroll - getDamageDroll);
            return Random.NormalIntRange(0, maxDefense);
        }

        // ==========古墓晶塔状态追踪==========
        private static int towerBit() {
            int depth = Dungeon.depth;
            if ((depth >= REGION1_MIN_DEPTH && depth <= REGION1_MAX_DEPTH)
                    || (depth >= REGION2_MIN_DEPTH && depth <= REGION2_MAX_DEPTH)) {
                return 1 << depth;
            }
            return 0;
        }

        private static int regionMask(int depth) {
            if (depth >= REGION1_MIN_DEPTH && depth <= REGION1_MAX_DEPTH) {
                return ((1 << (REGION1_MAX_DEPTH - REGION1_MIN_DEPTH + 1)) - 1) << REGION1_MIN_DEPTH;
            }
            if (depth >= REGION2_MIN_DEPTH && depth <= REGION2_MAX_DEPTH) {
                return ((1 << (REGION2_MAX_DEPTH - REGION2_MIN_DEPTH + 1)) - 1) << REGION2_MIN_DEPTH;
            }
            return 0;
        }

        private void recordTowerAlive() {
            int bit = towerBit();
            if (bit == 0) {
                Statistics.spawnersTombTownAlive++;
                return;
            }
            if ((Statistics.tombTowerDestroyedMask & bit) != 0) return;
            if ((Statistics.tombTowerAliveMask & bit) == 0) {
                Statistics.tombTowerAliveMask |= bit;
                Statistics.spawnersTombTownAlive++;
            }
        }

        /** 标记本层晶塔被摧毁，返回它是否是本区域最后一个被摧毁的晶塔。 */
        private boolean markTowerDestroyed() {
            int bit = towerBit();
            if (bit == 0) {
                if (spawnRecorded) Statistics.spawnersTombTownAlive = Math.max(0, Statistics.spawnersTombTownAlive - 1);
                return false;
            }
            if ((Statistics.tombTowerAliveMask & bit) != 0) {
                Statistics.tombTowerAliveMask &= ~bit;
                Statistics.spawnersTombTownAlive = Math.max(0, Statistics.spawnersTombTownAlive - 1);
            } else if (spawnRecorded && (Statistics.tombTowerDestroyedMask & bit) == 0) {
                // 兼容旧存档：此前没有掩码记录，按 spawnRecorded 扣减
                Statistics.spawnersTombTownAlive = Math.max(0, Statistics.spawnersTombTownAlive - 1);
            }
            if ((Statistics.tombTowerDestroyedMask & bit) != 0) {
                return false;
            }
            Statistics.tombTowerDestroyedMask |= bit;
            int mask = regionMask(Dungeon.depth);
            return mask != 0 && (Statistics.tombTowerDestroyedMask & mask) == mask;
        }


    }


    protected void placeDeathSpire( Level level ) {
        // 该层晶塔已被摧毁过时不再重新生成（读档/重进时保持拆除状态）
        if (Dungeon.depth > 0 && Dungeon.depth < 31
                && (Statistics.tombTowerDestroyedMask & (1 << Dungeon.depth)) != 0) {
            return;
        }
        int deadPos = (top + 8) * level.width() + left + 8;
        Mob n = new DeadTower();
        n.pos = deadPos;
        level.mobs.add(n);
    }

    @Override
    public void paint(Level level) {
        super.paint(level);
        placeDeathSpire(level);
    }

    @Override
    public boolean canConnect(Point p) {
        int midX = left + 8;
        int midY = top + 8;
        if (p.x == midX && p.y == top) return true;
        if (p.x == midX && p.y == bottom) return true;
        if (p.x == left && p.y == midY) return true;
        return p.x == right && p.y == midY;
    }

}
