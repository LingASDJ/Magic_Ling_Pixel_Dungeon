//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.TragicCode;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

public class RedBloodMoon extends MeleeWeapon implements Item.LengedsItem {

    public static final String AC_MAGIC = "MAGIC";

    /**
     * 所有守卫都保存自己的召唤时武器等级。
     * 再次通过主动技能刷新时，会重新按照当前红魔炽剑等级生成属性。
     */
    public abstract static class RedGuard extends Mob {
        protected int ownerId = -1;
        protected int swordLevel;
        protected boolean ranged;

        public void setOwner(Char owner) {
            ownerId = owner == null ? -1 : owner.id();
        }

        public int ownerId() {
            return ownerId;
        }

        protected Char holder() {
            if (ownerId <= 0) {
                return null;
            }

            Actor owner = Actor.findById(ownerId);
            return owner instanceof Char ? (Char) owner : null;
        }

        public abstract void setSwordLevel(int level);

        protected void applyStats(int level) {
            swordLevel = level;

            int strength = hero == null ? 10 : hero.STR();
            int health = 23 + (strength / 2 - 16) + 3 * swordLevel;

            HT = Math.max(1, health);
            if (HP <= 0) {HP = HT;}

            Char owner = holder();
            alignment = owner != null
                    && RedBloodMoon.swordHeldBy(owner) != null
                    ? Alignment.ALLY
                    : Alignment.ENEMY;
        }

        protected int combatSkillValue() {
            return (int) Math.ceil(13 + 2.25 * swordLevel);
        }

        protected int defenseMinValue() {
            int value = Math.round(1 + 0.5f * swordLevel);

            if (ranged) {
                value = Math.round(value * 0.5f);
            }

            return Math.max(1, value);
        }

        protected int defenseMaxValue() {
            int value = Math.round(3 + 1.25f * swordLevel);

            if (ranged) {
                value = Math.round(value * 0.5f);
            }
            return Math.max(defenseMinValue(), value);
        }
        @Override
        public int attackSkill(Char target) {
            return combatSkillValue();
        }
        @Override
        public int defenseSkill(Char enemy) {
            return combatSkillValue();
        }
        @Override
        public int drRoll() {
            return Random.NormalIntRange(defenseMinValue(), defenseMaxValue());
        }

        protected boolean isMagicFormActive() {
            return Dungeon.hero != null
                    && Dungeon.hero.buff(MagicForm.class) != null;
        }

        private boolean resolvingAttack = false;

        protected final boolean resolveGuardAttack(Char enemy, float damageMulti) {
            if (enemy == null || resolvingAttack) {
                return false;
            }

            resolvingAttack = true;

            try {float accuracy = isMagicFormActive() ? Char.INFINITE_ACCURACY : 1f;
                DamageType type = isMagicFormActive() ? DamageType.REAL : DamageType.PHYSICAL;
                return super.attack(enemy, damageMulti, 0f, accuracy, type);
            } finally {
                resolvingAttack = false;
            }
        }

        @Override
        public boolean attack(Char enemy) {
            return resolveGuardAttack(enemy, 1f);
        }

        @Override
        public int attackProc(Char enemy, int damage) {
            int result = super.attackProc(enemy, damage);

            if (enemy != null && enemy.isAlive()) {
                float duration = (float) Math.ceil(
                        Math.pow(1.2, swordLevel + 1)
                );

                if (ranged) {
                    Buff.affect(enemy, Hex.class, duration);
                } else {
                    Buff.affect(enemy, Amok.class, duration);
                }
            }

            return result;
        }

        public void refreshFaction() {
            Char owner = holder();

            boolean armed = owner != null
                    && RedBloodMoon.swordHeldBy(owner) != null;

            alignment = armed
                    ? Alignment.ALLY
                    : Alignment.ENEMY;

            // 清除存档或下楼时遗留下来的旧攻击目标。
            enemy = null;
            enemyID = -1;
            enemySeen = false;
            alerted = armed;

            state = WANDERING;

            if (armed && owner != null) {
                target = owner.pos;
            } else {
                target = pos;
            }
        }

        @Override
        protected boolean act() {
            Char owner = holder();
            boolean armed = owner != null && RedBloodMoon.swordHeldBy(owner) != null;

            Alignment desired = armed
                    ? Alignment.ALLY
                    : Alignment.ENEMY;

            if (alignment != desired) {
                alignment = desired;
                enemy = null;
                enemySeen = false;
                state = WANDERING;
                alerted = true;
            }

            /**
             * 持有武器且没有可见目标时跟随持有者。
             * 一旦发现目标，chooseEnemy() 会让守卫进入追击状态。
             */
            if (alignment == Alignment.ALLY
                    && owner != null
                    && owner.isAlive()) {

                boolean targetVisible = enemy != null
                        && enemy.isAlive()
                        && enemy.pos >= 0
                        && enemy.pos < fieldOfView.length
                        && fieldOfView[enemy.pos];

                if (!targetVisible) {
                    enemy = null;

                    if (state == HUNTING) {
                        state = WANDERING;
                    }

                    if (Dungeon.level.distance(pos, owner.pos) > 1) {
                        beckon(owner.pos);
                    }
                }
            }

            return super.act();
        }

        @Override
        protected Char chooseEnemy() {
            if (alignment == Alignment.ALLY) {
                return super.chooseEnemy();
            }

            Char closest = null;
            int bestDistance = Integer.MAX_VALUE;

            for (Char ch : Actor.chars()) {
                if (ch == this
                        || ch instanceof RedGuard
                        || !ch.isAlive()
                        || ch.invisible > 0
                        || !canSee(ch)) {
                    continue;
                }

                int distance = Dungeon.level.distance(pos, ch.pos);
                if (distance < bestDistance || (distance == bestDistance && ch == hero)) {
                    closest = ch;
                    bestDistance = distance;
                }
            }

            if (closest != null) {
                state = HUNTING;
            }

            return closest;
        }

        private boolean canSee(Char ch) {
            return ch != null
                    && fieldOfView != null
                    && ch.pos >= 0
                    && ch.pos < fieldOfView.length
                    && fieldOfView[ch.pos];
        }

        @Override
        public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);
            bundle.put("guard_owner", ownerId);
            bundle.put("guard_level", swordLevel);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);

            int savedHP = HP;

            ownerId = bundle.getInt("guard_owner");

            if (bundle.contains("guard_level")) {
                swordLevel = bundle.getInt("guard_level");
            } else {
                Char owner = holder();
                RedBloodMoon sword = RedBloodMoon.swordHeldBy(owner);
                swordLevel = sword == null ? 0 : sword.buffedLvl();
            }

            applyStats(swordLevel);
            HP = Math.max(1, Math.min(savedHP, HT));

            alignment = ownerId > 0
                    ? Alignment.ALLY
                    : Alignment.ENEMY;

            enemy = null;
            enemyID = -1;
            enemySeen = false;
        }
    }

    private static final String SUMMONED_FLOORS = "summoned_floors";
    private final HashSet<String> summonedFloors = new HashSet<>();
    private static String currentFloorKey() {
        return Dungeon.cycle
                + ":" + Dungeon.branch
                + ":" + Dungeon.depth
                + ":" + Dungeon.level.getClass().getName();
    }

        public static class GuardianKnight extends RedGuard {
            {
                spriteClass = SRPDHBLRTT.class;
                state = WANDERING;
                EXP = 0;
                maxLvl = 0;
                lootChance = 0f;
                ranged = false;
            }
            @Override
            public void setSwordLevel(int level) {
                applyStats(level);
            }
            @Override
            public int damageRoll() {
                return Random.NormalIntRange(2 + swordLevel, 10 + 2 * swordLevel);
            }
        }

    public static class RedMagicDied extends RedGuard {
        {
            spriteClass = REDPDHBLRTT.class;
            state = WANDERING;
            EXP = 0;
            maxLvl = 0;
            lootChance = 0f;
            ranged = true;
        }

        @Override
        public void setSwordLevel(int level) {
            applyStats(level);
        }
        @Override
        public int damageRoll() {
            return Random.NormalIntRange(2 * (2 + swordLevel), 2 * (10 + 2 * swordLevel));
        }
        @Override
        protected boolean canAttack(Char enemy) {
            return enemy != null && (super.canAttack(enemy) || new Ballistica(pos, enemy.pos, Ballistica.MAGIC_BOLT).collisionPos == enemy.pos);
        }
        @Override
        protected boolean doAttack(Char enemy) {
            if (Dungeon.level.adjacent(pos, enemy.pos) || new Ballistica(pos, enemy.pos, Ballistica.MAGIC_BOLT).collisionPos != enemy.pos) {
                return super.doAttack(enemy);
            }
            if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
                sprite.zap(enemy.pos);
                return false;
            }
            zap();
            return true;
        }

        private void zap() {
            Char enemy = this.enemy;

            if (enemy == null || !enemy.isAlive()) {
                return;
            }

            spend(1f);
            Invisibility.dispel(this);
            resolveGuardAttack(enemy, 1f);
        }

        public void onZapComplete() {
            zap();
            next();
        }
    }

    public static class MagicForm extends FlavourBuff {
        private int swordLevel;
        private int extraCooldown;

        {
            announced = true;
            type = buffType.POSITIVE;
        }
        public void setSwordLevel(int level) {
            swordLevel = level;
        }
        public int minMagicBonus() {
            return swordLevel;
        }
        public int maxMagicBonus() {
            return swordLevel * 2;
        }
        public void onUnitDeath() {
            // 每有一个单位死亡，持续时间增加5回合。
            spend(5f);
            extraCooldown += 10;
        }

        @Override
        public void detach() {
            if (Dungeon.hero != null && Dungeon.hero.isAlive()) {
                RedBloodMoon sword = RedBloodMoon.findSwordInInventory(Dungeon.hero);

                if (sword != null) {
                    sword.beginCooldown(10 + extraCooldown);
                }
            }

            super.detach();
        }

        @Override
        public String desc() {
            return Messages.get(this, "desc", minMagicBonus(), maxMagicBonus(), dispTurns());
        }

        @Override
        public int icon() {
            return BuffIndicator.VERTIGO;
        }

        @Override
        public void tintIcon(Image icon) {
            icon.hardlight(0x7A0000);
        }

        @Override
        public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);
            bundle.put("sword_level", swordLevel);
            bundle.put("extra_cooldown", extraCooldown);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);
            swordLevel = bundle.getInt("sword_level");
            extraCooldown = bundle.getInt("extra_cooldown");
        }
    }

    //魔幻结束后启动的隐藏冷却计时器。
    public static class SwordCooldown extends Buff {
        {
            announced = false;
        }

        @Override
        public boolean act() {
            if (hero == null || hero.buff(MagicForm.class) != null) {
                detach();
                return true;
            }

            RedBloodMoon sword = findSwordInInventory(hero);

            if (sword == null) {
                detach();
                return true;
            }
            if (sword.magicCooldown > 0) {
                sword.magicCooldown--;
                sword.updateQuickslot();
            }
            if (sword.magicCooldown > 0) {
                spend(TICK);
                return true;
            }

            detach();
            return true;
        }

        @Override
        public int icon() {
            return BuffIndicator.NONE;
        }
    }

    public static class RedBloodMoonEX extends RedBloodMoon {
        {
            image = ItemSpriteSheet.RedBloodMoonEX;
        }
    }

    public static class SRPDHBLRTT
            extends com.shatteredpixel.shatteredpixeldungeon.sprites.SRPDHBLRTT {
        public SRPDHBLRTT() {super();
            tint(1, 0, 0, 0.4f);
        }

        @Override
        public void resetColor() {
            super.resetColor();
            tint(1, 0, 0, 0.4f);
        }
    }

    public static class REDPDHBLRTT extends com.shatteredpixel.shatteredpixeldungeon.sprites.MolotovHuntsmanSprite {
        public REDPDHBLRTT() {
            super();
            zap = attack.clone();
            tint(1, 0, 0, 0.4f);
        }
        @Override
        public void zap(int cell) {
            // 恢复远程守卫投掷红魔剑的动画。
            ((MissileSprite) parent.recycle(MissileSprite.class)).reset(ch.pos, cell, new RedBloodMoon.RedBloodMoonEX(),
                    new Callback() {
                        @Override
                        public void call() {REDPDHBLRTT.this.idle();
                            if (ch instanceof RedMagicDied) {
                                ((RedMagicDied) ch).onZapComplete();
                            }
                        }
                    });
            play(attack);
            turnTo(ch.pos, cell);
        }

        @Override
        public void resetColor() {
            super.resetColor();
            tint(1, 0, 0, 0.4f);
        }
    }

    private static final String MAGIC_COOLDOWN = "magic_cooldown";
    private int magicCooldown = 0;

    public RedBloodMoon() {
        image = ItemSpriteSheet.RedBloodMoon;
        tier = 4;
    }

    @Override
    public int iceCoinValue() {
        if (Badges.isUnlocked(Badges.Badge.NYZ_SHOP)) {
            return (int) ((235 + tier * 25) * 0.9f);
        }
        return 235 + tier * 25;
    }

    @Override
    public String lengedsDesc() {
        int strength = hero == null ? 10 : hero.STR();

        int health = Math.max(1, 23 + (strength / 2 - 16) + 3 * level);

        int meleeMin = 2 + level;
        int meleeMax = 10 + 2 * level;

        int rangedMin = 2 * meleeMin;
        int rangedMax = 2 * meleeMax;

        int meleeDefMin = Math.max(1, Math.round(1 + 0.5f * level));
        int meleeDefMax = Math.max(meleeDefMin, Math.round(3 + 1.25f * level));

        int rangedDefMin = Math.max(1, Math.round(meleeDefMin * 0.5f));
        int rangedDefMax = Math.max(rangedDefMin, Math.round(meleeDefMax * 0.5f));

        int combatSkill = (int) Math.ceil(13 + 2.25 * level);
        long controlTurns = (long) Math.ceil(Math.pow(1.2, level + 1));

        return Messages.get(
                this,
                "xdesc",
                health,
                meleeMin,
                meleeMax,
                rangedMin,
                rangedMax,
                meleeDefMin,
                meleeDefMax,
                rangedDefMin,
                rangedDefMax,
                combatSkill,
                controlTurns
        );
    }

    @Override
    public int min(int level) {
        return 3 + level;
    }

    @Override
    public int max(int level) {
        return 12 + level * 5;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);

        if (!actions.contains(AC_MAGIC)) {
            actions.add(AC_MAGIC);
        }

        return actions;
    }

    @Override
    public String defaultAction() {
        return AC_MAGIC;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);

        if (!action.equals(AC_MAGIC)) {
            return;
        }

        if (!isEquipped(hero)) {
            GLog.w(Messages.get(this, "magic_need_equip"));
        } else if (hero.buff(MagicForm.class) != null) {
            GLog.w(Messages.get(this, "magic_active"));
        } else if (magicCooldown > 0) {
            GLog.w(Messages.get(this, "magic_cooldown", magicCooldown));
        } else {
            activateMagic(hero);
        }
    }

    private void activateMagic(Hero hero) {
        cleanupBrokenGuards();
        int level = buffedLvl();
        // 只补齐英雄自己的守卫。
        ensureGuardians(hero, level);
        //记录该层
        cleanupBrokenGuards();
        ensureGuardians(hero, buffedLvl());
        RedBloodMoon sword = swordHeldBy(hero);
        if (sword != null) {
            sword.summonedFloors.add(currentFloorKey());
        }
        // 回复当前层所有红魔守卫，不改变它们原来的召唤等级。
        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (mob instanceof RedGuard && mob.isAlive()) {
                mob.HP = mob.HT;

                if (mob.sprite != null) {
                    mob.sprite.showStatus(CharSprite.POSITIVE, "MAX");
                }
            }
        }

        Buff.detach(hero, SwordCooldown.class);

        MagicForm form = Buff.affect(hero, MagicForm.class, 10f);
        form.setSwordLevel(level);

        CellEmitter.get(hero.pos).burst(Speck.factory(Speck.EVOKE), 12);
        GLog.p(Messages.get(this, "magic_started"));

        hero.sprite.operate(hero.pos);
        hero.spendAndNext(1f);
        updateQuickslot();
    }

    private void beginCooldown(int amount) {
        magicCooldown = Math.max(0, amount);
        updateQuickslot();

        if (magicCooldown > 0 && hero != null) {
            Buff.affect(hero, SwordCooldown.class);
        }
    }

    @Override
    public String status() {
        if (hero != null && isEquipped(hero)) {
            MagicForm form = hero.buff(MagicForm.class);

            if (form != null) {
                return "M:" + Math.max(0, (int) Math.ceil(form.cooldown()));
            }

            if (magicCooldown > 0) {
                return "CD:" + magicCooldown;
            }
        }

        return super.status();
    }

    public static RedBloodMoon swordHeldBy(Char holder) {
        if (holder == null) {
            return null;
        }

        if (holder instanceof Hero) {
            Hero user = (Hero) holder;

            if (user.belongings.weapon() instanceof RedBloodMoon) {
                return (RedBloodMoon) user.belongings.weapon();
            }
            if (user.belongings.secondWep() instanceof RedBloodMoon) {
                return (RedBloodMoon) user.belongings.secondWep();
            }
            return null;
        }

        if (holder instanceof Statue) {
            if (((Statue) holder).weapon instanceof RedBloodMoon) {
                return (RedBloodMoon) ((Statue) holder).weapon;
            }
        }
        if (holder instanceof Ghost) {
            if (Ghost.Quest.weapon instanceof RedBloodMoon) {
                return (RedBloodMoon) Ghost.Quest.weapon;
            }
        }
        return null;
    }

    private static RedBloodMoon findSwordInInventory(Hero hero) {
        if (hero.belongings.weapon() instanceof RedBloodMoon) {
            return (RedBloodMoon) hero.belongings.weapon();
        }

        if (hero.belongings.secondWep() instanceof RedBloodMoon) {
            return (RedBloodMoon) hero.belongings.secondWep();
        }

        return hero.belongings.getItem(RedBloodMoon.class);
    }

    //由 LevelSwitchListener 调用。
    public static void onLevelSwitch() {
        cleanupBrokenGuards();
        Hero hero = Dungeon.hero;

        if (hero == null) {
            return;
        }
        // 此时 Actor.init() 已完成，持有者和武器都能可靠恢复。
        refreshGuardFactions();
        ArrayList<Char> holders = new ArrayList<>();

        if (swordHeldBy(hero) != null) {
            holders.add(hero);
        }

        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (mob instanceof Statue || mob instanceof Ghost) {
                if (swordHeldBy(mob) != null
                        && !holders.contains(mob)) {
                    holders.add(mob);
                }
            }
        }
        String floorKey = currentFloorKey();
        for (Char holder : holders) {
            RedBloodMoon sword = swordHeldBy(holder);

            if (sword == null) {
                continue;
            }
            /**
             * 该剑已经在该层召唤过：
             * 无论守卫死亡、读档还是返回该层，都不自动补兵。
             */
            if (sword.summonedFloors.contains(floorKey)) {
                continue;
            }
            /**
             * 兼容旧存档：
             * 如果该层已经有这只剑的守卫，只补记楼层，不再补齐缺少的类型。
             */
            if (!hasAnyGuardFor(holder)) {
                ensureGuardians(holder, sword.buffedLvl());
            }
            sword.summonedFloors.add(floorKey);
        }
        // 新召唤的守卫也立即获得正确阵营。
        refreshGuardFactions();

        RedBloodMoon heroSword = swordHeldBy(hero);

        if (heroSword != null && heroSword.magicCooldown > 0) {
            Buff.affect(hero, SwordCooldown.class);
        }
    }

    private static boolean hasAnyGuardFor(Char holder) {
        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (mob instanceof RedGuard
                    && ((RedGuard) mob).ownerId() == holder.id()) {
                return true;
            }
        }

        return false;
    }
    private static void refreshGuardFactions() {
        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (mob instanceof RedGuard) {
                ((RedGuard) mob).refreshFaction();
            }
        }
    }

    private static void ensureGuardians(Char holder, int level) {
        boolean hasMelee = false;
        boolean hasRanged = false;

        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (mob instanceof RedGuard
                    && ((RedGuard) mob).ownerId() == holder.id()) {

                if (mob instanceof GuardianKnight) {
                    hasMelee = true;
                } else if (mob instanceof RedMagicDied) {
                    hasRanged = true;
                }
            }
        }

        if (!hasMelee) {
            spawnGuard(new GuardianKnight(), holder, level);
        }

        if (!hasRanged) {
            spawnGuard(new RedMagicDied(), holder, level);
        }
    }

    private static void spawnGuard(RedGuard guard, Char holder, int level) {
        int cell = findSummonCell(holder);

        if (cell == -1) {
            if (holder == Dungeon.hero) {
                GLog.w(Messages.get(RedBloodMoon.class, "magic_no_space"));
            }
            return;
        }

        guard.pos = cell;
        guard.setOwner(holder);
        guard.setSwordLevel(level);
        guard.HP = guard.HT;

        Dungeon.level.mobs.add(guard);
        // scene 为空时也必须把实体加入 Actor 队列。
        Actor.add(guard);
        // 场景已经存在时才立即创建精灵。
        // 楼层恢复时会由 GameScene.create() 统一创建精灵。
        if (GameScene.scene != null) {
            GameScene.addSprite(guard);
        }

        Dungeon.level.occupyCell(guard);

        if (GameScene.scene != null) {
            CellEmitter.get(cell).burst(Speck.factory(Speck.EVOKE), 6);
        }
    }

    private static int findSummonCell(Char holder) {
        if (holder == null || holder.pos < 0 || Dungeon.level == null) {
            return -1;
        }
        PathFinder.buildDistanceMap(holder.pos, Dungeon.level.passable, 6);

        int best = -1;
        int bestDistance = Integer.MAX_VALUE;

        for (int cell = 0; cell < Dungeon.level.length(); cell++) {
            int distance = PathFinder.distance[cell];

            if (distance <= 0
                    || distance > 6
                    || Dungeon.level.avoid[cell]
                    || Actor.findChar(cell) != null) {
                continue;
            }

            if (distance < bestDistance) {
                bestDistance = distance;
                best = cell;
            }
        }

        return best;
    }

    //由 Char.die() 调用。

    public static void onUnitDeath(Hero hero) {
        if (hero == null) {
            return;
        }

        MagicForm form = hero.buff(MagicForm.class);

        if (form != null) {
            form.onUnitDeath();
        }
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(MAGIC_COOLDOWN, magicCooldown);
        bundle.put(SUMMONED_FLOORS, summonedFloors.toArray(new String[0]));
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        magicCooldown = bundle.getInt(MAGIC_COOLDOWN);
        summonedFloors.clear();

        if (bundle.contains(SUMMONED_FLOORS)) {
            String[] floors = bundle.getStringArray(SUMMONED_FLOORS);
            if (floors != null) {
                for (String floor : floors) {
                    summonedFloors.add(floor);
                }
            }
        }
    }

    @Override
    protected int baseChargeUse(Hero hero, Char target) {
        if (hero.buff(TragicCode.CleaveTracker.class) != null) {
            return 0;
        }

        return 1;
    }

    @Override
    public String targetingPrompt() {
        return Messages.get(this, "prompt");
    }

    @Override
    protected void duelistAbility(Hero hero, Integer target) {
        int dmgBoost = augment.damageFactor(
                (int) (2.5f + buffedLvl())
        );

        TragicCode.cleaveAbility(hero, target, 1, dmgBoost, this);
    }

    @Override
    public String abilityInfo() {
        int dmgBoost = levelKnown
                ? (int) (2.5f + buffedLvl())
                : 2;

        if (levelKnown) {
            return Messages.get(this, "ability_desc",
                    augment.damageFactor(min() + dmgBoost),
                    augment.damageFactor(max() + dmgBoost)
            );
        }
        return Messages.get(this, "typical_ability_desc", min(0) + dmgBoost, max(0) + dmgBoost);
    }

    @Override
    public String upgradeAbilityStat(int level) {
        int dmgBoost = (int) (2.5f + level);
        return augment.damageFactor(min(level) + dmgBoost) + "-" + augment.damageFactor(max(level) + dmgBoost);
    }

    private static void cleanupBrokenGuards() {
        HashSet<String> seen = new HashSet<>();

        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (!(mob instanceof RedGuard)) {
                continue;
            }

            RedGuard guard = (RedGuard) mob;
            String key = guard.getClass().getName() + ":" + guard.ownerId();

            if (guard.ownerId() <= 0 || !seen.add(key)) {
                if (mob.sprite != null) {
                    mob.sprite.killAndErase();
                }

                mob.destroy();
            }
        }
    }
}
