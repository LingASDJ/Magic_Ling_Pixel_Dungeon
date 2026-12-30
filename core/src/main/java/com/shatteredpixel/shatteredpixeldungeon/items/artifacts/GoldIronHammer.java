package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;

import static com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune.isMagicImmuned;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Expose;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.custom.buffs.ZeroDefense;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemContainer;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Fragile;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.Camera;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Locale;

public class GoldIronHammer extends Artifact {

    public static final String AC_BLAST = "BLAST";
    public static final String AC_WEAPON_PLUS = "WEAPON_PLUS";

    private static final int MAX_CHARGE_CAP = 10;

    /** 辉耀：每次消耗的充能 */
    public static final int GILD_COST = 4;
    /** 每件物品最多增辉次数 */
    public static final int MAX_GILD = 3;
    /** 巨魔铁匠处首次学习「辉耀锻造术」所需的铁匠人情 */
    public static final int LEARN_COST = 1500;
    /** 恶魔铁匠处第二次学习（进修）所需的铁匠人情：暂定 */
    public static final int DEMON_LEARN_COST = 1500;

    {
        image = ItemSpriteSheet.Gold_Iron;

        levelCap = 10;

        updateChargeCap(true);
        usesTargeting = true;
    }

    private void updateChargeCap(boolean refill) {
        chargeCap = Math.min(MAX_CHARGE_CAP, level() / 2 + 1);

        if (refill) {
            charge = chargeCap;
            partialCharge = 0f;
        } else {
            charge = Math.min(charge, chargeCap);
            if (charge >= chargeCap) {
                partialCharge = 0f;
            }
        }
    }

    @Override
    public Item upgrade() {
        super.upgrade();

        updateChargeCap(true);

        return this;
    }

    @Override
    protected ArtifactBuff passiveBuff() {
        return new GoldIronHammer.BlastRecharger();
    }

    @Override
    public String defaultAction() {
        return AC_BLAST;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);

        if (isMagicImmuned(hero)) {
            return actions;
        }

        if (isEquipped(hero)) {
            actions.add(AC_BLAST);
            if (charge >= GILD_COST && Statistics.shiningForgeLearned) {
                actions.add(AC_WEAPON_PLUS);
            }
        }

        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);

        if (AC_BLAST.equals(action)) {
            GameScene.selectCell(blaster);
        } else if (AC_WEAPON_PLUS.equals(action)) {
            if (!isEquipped(hero)) {
                GLog.i(Messages.get(Artifact.class, "need_to_equip"));
            } else if (isMagicImmuned(hero)) {
                // 魔法免疫时无法使用
            } else if (!Statistics.shiningForgeLearned) {
                GLog.w(Messages.get(this, "not_learned"));
            } else if (charge < GILD_COST) {
                GLog.w(Messages.get(this, "cant_no_charge_gild", GILD_COST));
            } else {
                curUser = hero;
                GameScene.selectItem(gildSelector);
            }
        }
    }

    /**
     * 神器充能，每回合 0.1f * amount 充能。
     */
    @Override
    public void charge(Hero target, float amount) {
        if (cursed || isMagicImmuned(target) || amount <= 0f) {
            return;
        }

        if (charge >= chargeCap) {
            return;
        }

        partialCharge += 0.1f * amount;

        while (partialCharge >= 1f && charge < chargeCap) {
            partialCharge -= 1f;
            charge++;
        }

        if (charge >= chargeCap) {
            charge = chargeCap;
            partialCharge = 0f;
        }

        updateQuickslot();
    }

    public class BlastRecharger extends ArtifactBuff {

        @Override
        public boolean act() {
            updateCrystalCurse();

            if (charge < chargeCap && !cursed && !isMagicImmuned(target)) {

                double loseCharge = chargeCap - charge;

                float denominator = Math.max(
                        1f,
                        80f - (float) (loseCharge * loseCharge)
                );

                float chargeGain = 1f / denominator;
                chargeGain *= RingOfEnergy.artifactChargeMultiplier(target);

                if (chargeGain > 0f) {
                    partialCharge += chargeGain;

                    while (partialCharge >= 1f && charge < chargeCap) {
                        partialCharge -= 1f;
                        charge++;
                    }

                    if (charge >= chargeCap) {
                        charge = chargeCap;
                        partialCharge = 0f;
                    }
                }
            }

            updateQuickslot();
            spend(TICK);
            return true;
        }

        @Override
        public void detach() {
            // 神器取下后清除其施加的晶化诅咒
            clearCrystalCurses(target instanceof Hero ? (Hero) target : Dungeon.hero);
            super.detach();
        }

        /**
         * 诅咒效果：镀金铁锤被诅咒时，使当前装备的武器带有晶化诅咒；
         * 神器被净化（不再诅咒）或取下后清除。
         */
        private void updateCrystalCurse() {
            Hero hero = target instanceof Hero ? (Hero) target : Dungeon.hero;
            if (hero == null || hero.belongings == null) {
                return;
            }
            if (isCursed()) {
                Weapon current = hero.belongings.weapon instanceof Weapon ? (Weapon) hero.belongings.weapon : null;
                if (current != null && current.gildCrystalCurse == null) {
                    current.gildCrystalCurse = new Fragile();
                }
                for (Weapon w : hero.belongings.getAllItems(Weapon.class)) {
                    if (w != current && w.gildCrystalCurse != null) {
                        w.gildCrystalCurse = null;
                    }
                }
            } else {
                clearCrystalCurses(hero);
            }
        }
    }

    /** 清除镀金铁锤施加在英雄武器上的晶化诅咒。 */
    private static void clearCrystalCurses(Hero hero) {
        if (hero == null || hero.belongings == null) {
            return;
        }
        for (Weapon w : hero.belongings.getAllItems(Weapon.class)) {
            if (w != null && w.gildCrystalCurse != null) {
                w.gildCrystalCurse = null;
            }
        }
    }

    // ====================== 辉耀：对武器/投掷武器进行增辉 ======================

    private final WndBag.ItemSelector gildSelector = new WndBag.ItemSelector() {
        @Override
        public String textPrompt() {
            return Messages.get(GoldIronHammer.class, "gild_prompt");
        }

        @Override
        public boolean itemSelectable(Item item) {
            return ItemContainer.resolve(item) instanceof Weapon;
        }

        @Override
        public void onSelect(Item item) {
            if (item == null) {
                return;
            }
            Item resolved = ItemContainer.resolve(item);
            if (!(resolved instanceof Weapon)) {
                return;
            }
            Weapon weapon = (Weapon) resolved;
            Hero hero = Dungeon.hero;
            if (hero == null || !isEquipped(hero)) {
                GLog.i(Messages.get(Artifact.class, "need_to_equip"));
                return;
            }
            if (isMagicImmuned(hero)) {
                return;
            }
            if (charge < GILD_COST) {
                GLog.w(Messages.get(GoldIronHammer.class, "cant_no_charge_gild", GILD_COST));
                return;
            }
            if (weapon.gildCount >= MAX_GILD) {
                GLog.w(Messages.get(GoldIronHammer.class, "gild_max"));
                return;
            }
            if (weapon.gildEnchantments == null) {
                weapon.gildEnchantments = new ArrayList<>();
            }

            applyGild(weapon);
            weapon.gildCount++;

            charge -= GILD_COST;
            curUser = hero;
            curUser.spendAndNext(Actor.TICK);
            curUser.sprite.operate(curUser.pos);
            updateQuickslot();
            weapon.updateQuickslot();
            GLog.p(Messages.get(GoldIronHammer.class, "gild_success", weapon.name(), weapon.gildCount, MAX_GILD));
        }
    };

    /** 随机挑选一种已解锁的增辉效果并应用到武器上。 */
    private void applyGild(Weapon weapon) {
        boolean advanced = Statistics.shiningForgeAdvanced;
        ArrayList<Integer> pool = new ArrayList<>();
        // 基础效果：伤害1倍/1.5倍、精准+0.1/+0.2、力量-1
        pool.add(0);
        pool.add(1);
        pool.add(3);
        pool.add(4);
        pool.add(6);
        // 进修解锁：伤害2倍、精准+0.3、力量-2、额外附魔
        if (advanced) {
            pool.add(2);
            pool.add(5);
            pool.add(7);
            pool.add(8);
        }

        int effect = pool.get(Random.Int(pool.size()));
        int tier = 1;
        if (weapon instanceof MeleeWeapon) {
            tier = ((MeleeWeapon) weapon).tier;
        } else if (weapon instanceof MissileWeapon) {
            tier = ((MissileWeapon) weapon).tier;
        }
        tier = Math.max(1, tier);

        switch (effect) {
            case 0:
                addGildDamage(weapon, Random.IntRange(1, Math.max(1, tier)));
                break;
            case 1:
                addGildDamage(weapon, Random.IntRange(1, Math.max(1, Math.round(tier * 1.5f))));
                break;
            case 2:
                addGildDamage(weapon, Random.IntRange(1, Math.max(1, tier * 2)));
                break;
            case 3:
                addGildAccuracy(weapon, 0.1f);
                break;
            case 4:
                addGildAccuracy(weapon, 0.2f);
                break;
            case 5:
                addGildAccuracy(weapon, 0.3f);
                break;
            case 6:
                addGildStrength(weapon, 1);
                break;
            case 7:
                addGildStrength(weapon, 2);
                break;
            default: {
                Weapon.Enchantment ench = Weapon.Enchantment.random();
                weapon.gildEnchantments.add(ench);
                GLog.p(Messages.get(this, "gild_gain_enchant", ench.name()));
                break;
            }
        }
    }

    private void addGildDamage(Weapon weapon, int amount) {
        weapon.gildDamageBonus += amount;
        GLog.p(Messages.get(this, "gild_gain_damage", amount));
    }

    private void addGildAccuracy(Weapon weapon, float amount) {
        weapon.gildAccBonus += amount;
        GLog.p(Messages.get(this, "gild_gain_accuracy", String.format(Locale.ROOT, "%.1f", amount)));
    }

    private void addGildStrength(Weapon weapon, int amount) {
        weapon.gildStrReduction += amount;
        GLog.p(Messages.get(this, "gild_gain_strength", amount));
    }

    // ====================== 震击 ======================

    protected CellSelector.Listener blaster = new CellSelector.Listener() {

        @Override
        public void onSelect(Integer target) {
            if (target == null) {
                return;
            }

            final int targetPos = target;
            final Char enemy = Actor.findChar(targetPos);

            if (Dungeon.level.avoid[targetPos]
                    || !Dungeon.level.passable[targetPos]
                    || (enemy != null && enemy.alignment != Char.Alignment.ENEMY)) {
                GLog.w(Messages.get(GoldIronHammer.class, "cant_reach"));
                return;
            }

            int RCH = 4 + (level() >= 4 ? 2 : 0);
            if (level() >= 10) {
                RCH = 7;
            }

            if (Dungeon.level.distance(curUser.pos, targetPos) > RCH) {
                GLog.w(Messages.get(GoldIronHammer.class, "cant_long_distance", RCH));
                return;
            }

            if (charge < 1) {
                GLog.w(Messages.get(GoldIronHammer.class, "cant_no_charge"));
                return;
            }

            if (enemy == null
                    || enemy == curUser
                    || curUser.isCharmedBy(enemy)
                    || !Dungeon.level.heroFOV[targetPos]) {
                GLog.w(Messages.get(GoldIronHammer.class, "ability_no_target"));
                return;
            }

            QuickSlotButton.target(enemy);

            int lvlForDamage = buffedLvl();
            int baseDMG;
            if (level() >= 8) {
                int dmgBase = 20 + lvlForDamage;
                baseDMG = Random.NormalIntRange(dmgBase, Math.round(dmgBase * 2.5f));
            } else {
                int dmgBase = 10 + lvlForDamage;
                baseDMG = Random.NormalIntRange(dmgBase, dmgBase * 2);
            }

            if (enemy instanceof Mob && enemy.alignment == Char.Alignment.ENEMY) {
                int lvl = level();

                if (lvl >= 10) {
                    // 5x5范围：中心125%、内圈(3x3)100%、外圈75%
                    int width = Dungeon.level.width();
                    int tx = targetPos % width;
                    int ty = targetPos / width;
                    for (int dy = -2; dy <= 2; dy++) {
                        for (int dx = -2; dx <= 2; dx++) {
                            int x = tx + dx;
                            int y = ty + dy;
                            if (x < 0 || x >= width || y < 0 || y >= Dungeon.level.height()) {
                                continue;
                            }
                            int cell = x + y * width;
                            Char ch = Actor.findChar(cell);
                            if (!(ch instanceof Mob) || ch.alignment != Char.Alignment.ENEMY) {
                                continue;
                            }
                            int dist = Dungeon.level.distance(targetPos, cell);
                            float mult = dist == 0 ? 1.25f : (dist == 1 ? 1.0f : 0.75f);
                            int dmg = Math.round(baseDMG * mult);

                            ch.damage(dmg, GoldIronHammer.this, Char.DamageType.PHYSICAL);
                            WandOfBlastWave.BlastWave.blast(ch.pos, 3, 0.5f);
                            applyBlastDebuffs(ch, lvl);
                        }
                    }
                    Camera.main.shake(0.75f, 1f);

                } else if (lvl >= 4) {

                    for (int i : PathFinder.NEIGHBOURS9) {
                        int cell = targetPos + i;

                        if (cell < 0 || cell >= Dungeon.level.passable.length) {
                            continue;
                        }

                        Char ch = Actor.findChar(cell);

                        if (ch instanceof Mob && ch.alignment == Char.Alignment.ENEMY) {
                            int dmg = ch.pos == targetPos ? baseDMG : baseDMG / 2;

                            ch.damage(dmg, GoldIronHammer.this, Char.DamageType.PHYSICAL);
                            WandOfBlastWave.BlastWave.blast(ch.pos, 3, 0.5f);
                            applyBlastDebuffs(ch, lvl);
                        }
                    }

                    Camera.main.shake(0.75f, 1f);

                } else if (lvl >= 2) {

                    if (enemy.buff(ZeroDefense.class) == null) {
                        Buff.affect(enemy, ZeroDefense.class, 1.5f * lvl);
                    }

                } else {

                    enemy.damage(baseDMG, GoldIronHammer.this, Char.DamageType.PHYSICAL);
                    Camera.main.shake(0.75f, 1f);
                    WandOfBlastWave.BlastWave.blast(targetPos, 3, 0.5f);
                }

                charge--;
            }

            curUser.sprite.turnTo(curUser.pos, targetPos);
            curUser.sprite.zap(curUser.pos);
            curUser.spendAndNext(Actor.TICK);
            updateQuickslot();
        }

        /**
         * 震击命中后的破甲与破绽效果：
         * +6 起施加 lv/2 层破绽；+10 起破甲时长提升至 2*lv。
         */
        private void applyBlastDebuffs(Char ch, int lvl) {
            if (ch.buff(ZeroDefense.class) == null) {
                Buff.affect(ch, ZeroDefense.class, lvl >= 10 ? 2f * lvl : 1.5f * lvl);
            }
            if (lvl >= 6) {
                int layers = lvl / 2;
                if (layers > 0) {
                    Expose expose = Buff.affect(ch, Expose.class);
                    expose.addLayers(layers);
                }
            }
        }

        @Override
        public String prompt() {
            return Messages.get(GoldIronHammer.this, "blast");
        }
    };
}
