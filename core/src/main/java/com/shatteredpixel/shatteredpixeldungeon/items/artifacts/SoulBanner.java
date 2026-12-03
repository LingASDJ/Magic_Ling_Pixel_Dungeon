package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;

import static com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune.isMagicImmuned;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Boss;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;

public class SoulBanner extends Artifact {

    public static final String AC_CAPTURE = "CAPTURE";
    public static final String AC_REFINE = "REFINE";
    public static final String AC_RELEASE = "RELEASE";

    private final ArrayList<CapturedSoul> captured = new ArrayList<>();
    private final ArrayList<CapturedSoul> refined = new ArrayList<>();

    private int captureCooldown = 0;

    // refineInitial为0表示当前没有正在炼化的灵魂
    private float refineInitial = 0f;
    private float refineProgress = 0f;

    {
        image = ItemSpriteSheet.ARTIFACT_SOUL_BANNER;

        levelCap = 10;
        unique = true;
        bones = false;

        charge = 0;
        partialCharge = 0;
        chargeCap = 1;

        defaultAction = AC_CAPTURE;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);

        if (!isEquipped(hero) || cursed || isMagicImmuned(hero)) {
            return actions;
        }
        actions.add(AC_CAPTURE);
        actions.add(AC_REFINE);
        actions.add(AC_RELEASE);
        return actions;
    }

    private int occupiedSoulSlots() {
        return captured.size() + refined.size();
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);

        if (isMagicImmuned(hero)) {
            return;
        }

        if (action.equals(AC_CAPTURE)) {
            curUser = hero;

            if (!isEquipped(hero)) {
                GLog.i(Messages.get(Artifact.class, "need_to_equip"));
            } else if (cursed) {
                GLog.w(Messages.get(this, "cursed"));
            } else if (captureCooldown > 0) {
                GLog.i(Messages.get(this, "capture_cooldown", captureCooldown));
            } else if (occupiedSoulSlots() >= soulCapacity()) {
                GLog.i(Messages.get(this, "souls_full"));
            } else {
                usesTargeting = true;
                GameScene.selectCell(capturer);
            }

        } else if (action.equals(AC_REFINE)) {
            usesTargeting = false;

            if (!isEquipped(hero)) {
                GLog.i(Messages.get(Artifact.class, "need_to_equip"));
            } else if (cursed) {
                GLog.w(Messages.get(this, "cursed"));
            } else if (captured.isEmpty()) {
                GLog.i(Messages.get(this, "no_souls"));
            } else if (cooldown > 0) {
                GLog.i(Messages.get(this, "refine_cooldown", cooldown));
            } else if (refineInitial > 0f) {
                GLog.i(Messages.get(this, "already_refining"));
            } else {
                CapturedSoul soul = captured.get(0);

                refineInitial = Math.max(1f, soul.hp);
                refineProgress = 0f;

                GLog.i(Messages.get(this, "refine_start", soul.name()));

                hero.spendAndNext(1f);
                updateQuickslot();
            }

        } else if (action.equals(AC_RELEASE)) {
            usesTargeting = false;
            releaseSouls(hero);
        }
    }

    private final CellSelector.Listener capturer = new CellSelector.Listener() {
        @Override
        public void onSelect(Integer target) {
            if (target == null) {
                return;
            }

            Hero hero = Dungeon.hero;

            if (!isEquipped(hero)
                    || cursed
                    || captureCooldown > 0
                    || occupiedSoulSlots() >= soulCapacity()) {
                return;
            }

            Ballistica bolt = new Ballistica(
                    hero.pos,
                    target,
                    Ballistica.PROJECTILE
            );

            if (Dungeon.level.distance(hero.pos, bolt.collisionPos)
                    > captureRange()) {
                GLog.w(Messages.get(SoulBanner.class, "out_of_range"));
                return;
            }

            Char ch = Actor.findChar(bolt.collisionPos);

            if (!(ch instanceof Mob)) {
                GLog.i(Messages.get(SoulBanner.class, "no_target"));
                return;
            }

            Mob mob = (Mob) ch;

            if (mob.alignment != Char.Alignment.ENEMY) {
                GLog.i(Messages.get(SoulBanner.class, "not_enemy"));
                return;
            }

            if (mob instanceof Wraith) {
                mob.die(hero);
                hero.spendAndNext(1f);
                return;
            }

            if (mob instanceof Boss
                    || mob.properties().contains(Char.Property.BOSS)) {
                GLog.w(Messages.get(SoulBanner.class, "boss"));
                return;
            }

            HashSet<Class<?>> debuffTypes = new HashSet<>();
            for (Buff buff : mob.buffs()) {
                if (buff.type == Buff.buffType.NEGATIVE) {
                    debuffTypes.add(buff.getClass());
                }
            }

            float threshold = 0.20f + 0.02f * level();
            threshold += 0.15f * debuffTypes.size();

            boolean canCapture = mob.HP <= mob.HT * threshold;
            boolean doomed = mob.buff(Doom.class) != null;

            if (!canCapture && !doomed) {
                GLog.w(Messages.get(SoulBanner.class, "too_strong"));
                return;
            }

            captureMob(hero, mob);
        }

        @Override
        public String prompt() {
            return Messages.get(SoulBanner.class, "capture_prompt");
        }
    };

    private void captureMob(Hero hero, Mob mob) {
        int capturePos = mob.pos;
        String soulName = mob.name();
        int soulHP = mob.HP;

        int heroExperience = killedExp(hero, mob);

        ArrayList<Class<? extends ChampionEnemy>> savedTraits =
                snapshotTraits(mob, traitLimit());

        if (level() >= 8 && savedTraits.size() < traitLimit()) {
            Class<? extends ChampionEnemy> granted =
                    randomGrantedTrait(savedTraits);

            if (granted != null) {
                savedTraits.add(granted);
            }
        }

        CapturedSoul soul = new CapturedSoul(
                mob,
                soulHP,
                savedTraits
        );

        // 按正常击杀结算：经验、掉落、击杀统计和击杀触发都会生效
        mob.die(hero);

        // die() 会清空HP和Buff，这里恢复成可保存的灵魂对象
        mob.sprite = null;
        mob.pos = -1;
        mob.clearEnemy();
        mob.state = mob.WANDERING;
        mob.grantedExpOnDeath = false;

        captured.add(soul);

        // 囚禁新灵魂时，缩短当前炼化的初始进度25%
        if (refineInitial > 0f) {
            refineProgress += refineInitial * 0.25f;
        }

        captureCooldown = 2;

        // 万魂幡获得的经验，等于英雄这次正常击杀获得的经验
        gainHeroExperience(heroExperience);

        charge =  occupiedSoulSlots();
        chargeCap = soulCapacity();

        Invisibility.dispel(hero);
        Talent.onArtifactUsed(hero);

        GLog.p(Messages.get(this, "capture_success", soulName));

        if (capturePos >= 0) {
            CellEmitter.get(capturePos)
                    .burst(ShadowParticle.CURSE, 8);
        }

        Dungeon.observe();
        updateQuickslot();

        hero.spendAndNext(1f);
    }

    private void gainHeroExperience(int heroExperience) {
        if (heroExperience <= 0 || level() >= levelCap) {
            return;
        }

        exp += heroExperience;

        while (level() < levelCap && exp >= expNeeded()) {
            exp -= expNeeded();

            upgrade();

            GLog.p(Messages.get(this, "levelup"));
        }
    }

    private static int killedExp(Hero hero, Mob mob) {
        int exp = hero.lvl <= mob.maxLvl ? mob.EXP : 0;

        if (hero.buff(AscensionChallenge.class) != null
                && exp == 0
                && mob.maxLvl > 0
                && mob.EXP > 0
                && hero.lvl < Hero.MAX_LEVEL) {
            exp = Math.round(10 * mob.spawningWeight());
        }

        return exp;
    }

    private int expNeeded() {
        return 15 + 5 * level();
    }

    private int soulCapacity() {
        if (level() >= 6) return 3;
        if (level() >= 2) return 2;
        return 1;
    }

    private int traitLimit() {
        if (level() >= 10) return 2;
        if (level() >= 4) return 1;
        return 0;
    }

    private int captureRange() {
        return (int) Math.ceil(1f + 0.3f * level());
    }

    private float refineCooldownFactor() {
        if (level() >= 9) return 0.5f;
        if (level() >= 7) return 0.6f;
        if (level() >= 5) return 0.7f;
        if (level() >= 3) return 0.8f;
        if (level() >= 1) return 0.9f;
        return 1f;
    }

    private void completeRefine() {
        if (captured.isEmpty()) {
            refineInitial = 0f;
            refineProgress = 0f;
            return;
        }

        CapturedSoul soul = captured.remove(0);
        refined.add(soul);

        cooldown = Math.max(
                1,
                Math.round(soul.mob.HT * refineCooldownFactor())
        );

        refineInitial = 0f;
        refineProgress = 0f;

        charge = occupiedSoulSlots();
        chargeCap = soulCapacity();

        GLog.p(Messages.get(this, "refine_done", soul.name()));
        updateQuickslot();
    }

    private void releaseSouls(Hero hero) {
        if (refined.isEmpty()) {
            GLog.i(Messages.get(this, "no_refined_souls"));
            return;
        }

        int released = 0;

        while (!refined.isEmpty()) {
            int cell = findSpawnCell();
            if (cell == -1) {
                break;
            }

            CapturedSoul soul = refined.remove(0);
            Mob mob = soul.mob;

            if (mob == null) {
                continue;
            }

            mob.pos = cell;
            mob.sprite = null;
            mob.clearEnemy();
            mob.state = mob.WANDERING;
            mob.HP = Math.min(soul.hp, mob.HT);
            mob.clearTime();

            GameScene.add(mob);
            Dungeon.level.occupyCell(mob);

            for (Class<? extends ChampionEnemy> trait : soul.traits) {
                Buff.affect(mob, trait);
            }

            Buff.affect(mob, Corruption.class);

            released++;
        }

        if (released == 0) {
            GLog.w(Messages.get(this, "no_space"));
            return;
        }

        Talent.onArtifactUsed(hero);
        Invisibility.dispel(hero);
        charge = occupiedSoulSlots();
        chargeCap = soulCapacity();
        updateQuickslot();

        Dungeon.observe();
        updateQuickslot();

        hero.spendAndNext(1f);
    }

    private int findSpawnCell() {
        for (int i : PathFinder.NEIGHBOURS8) {
            int cell = Dungeon.hero.pos + i;

            if (!Dungeon.level.insideMap(cell)
                    || Dungeon.level.solid[cell]
                    || Actor.findChar(cell) != null
                    || !Dungeon.level.passable[cell]) {
                continue;
            }

            return cell;
        }

        return -1;
    }

    @Override
    public void charge(Hero target, float amount) {
        // 万魂幡没有常规充能
    }

    @Override
    public boolean doEquip(Hero hero) {
        boolean equipped = super.doEquip(hero);

        if (equipped && cursed) {
            clampCursedHP(hero);
        }

        return equipped;
    }

    @Override
    protected ArtifactBuff passiveBuff() {
        return new SoulBannerPassive();
    }

    public class SoulBannerPassive extends ArtifactBuff {
        @Override
        public boolean act() {
            Hero hero = Dungeon.hero;

            if (hero == null) {
                detach();
                return true;
            }

            boolean artifactRecharging = hero.buff(ArtifactRecharge.class) != null;

            if (cursed) {clampCursedHP(hero);
            } else if (artifactRecharging) {
                for (Char ch : Actor.chars().toArray(new Char[0])) {
                    if (ch == hero || ch.alignment == Char.Alignment.ALLY) {
                        refreshAdrenaline(ch);
                    }
                }
            }

            if (captureCooldown > 0) {
                captureCooldown--;
            }

            if (cooldown > 0) {
                cooldown--;
            } else if (!cursed && refineInitial > 0f) {
                int refineSpeed = artifactRecharging ? 2 : 1;
                refineProgress += refineSpeed;

                if (refineProgress >= refineInitial) {
                    completeRefine();
                }
            }

            updateQuickslot();
            spend(TICK);
            return true;
        }
    }

    private static void refreshAdrenaline(Char ch) {
        if (ch == null || !ch.isAlive()) {
            return;
        }

        Adrenaline adrenaline = Buff.affect(ch, Adrenaline.class);
        adrenaline.timeToNow();
        Buff.prolong(ch, Adrenaline.class, 2f);
    }

    private static void clampCursedHP(Hero hero) {
        int cap = Math.max(1, Math.round(hero.HT * 0.70f));

        if (hero.HP > cap) {
            hero.HP = cap;
        }
    }

    @Override
    public Item upgrade() {
        super.upgrade();
        chargeCap = soulCapacity();
        charge = occupiedSoulSlots();
        updateQuickslot();

        return this;
    }

    @Override
    public void level(int value) {
        super.level(value);

        chargeCap = soulCapacity();
        charge = Math.min(occupiedSoulSlots(), chargeCap);
    }

    @Override
    public String status() {
        if (!isIdentified()) {
            return null;
        }

        return Messages.format("%d/%d", occupiedSoulSlots(), soulCapacity());
    }

    @Override
    public String extraStatus() {
        if (!isIdentified()) {
            return null;
        }
        if (cooldown > 0) {return Messages.format("CD:%d", cooldown);}
        if (refineInitial > 0f) {
            int percent = Math.min(99, (int) (refineProgress * 100f / refineInitial));
            return Messages.format("%d%%", percent);
        }

        return null;
    }

    @Override
    public String desc() {
        String desc = super.desc();

        desc += "\n\n" + Messages.get(this, "desc_base", 20 + 2 * level(), captureRange(), soulCapacity(), Math.round(refineCooldownFactor() * 100f));
        desc += "\n\n_当前等级特殊效果：_\n";
        desc += currentLevelEffects();

        if (isIdentified()) {
            desc += "\n\n" + Messages.get(this, "soul_count", occupiedSoulSlots(), soulCapacity());
            if (refineInitial > 0f) {desc += "\n" + Messages.get(this, "refining", captured.get(0).name(), Math.round(refineProgress), Math.round(refineInitial));
            } else if (cooldown > 0) {desc += "\n" + Messages.get(this, "cooling", cooldown);}
            if (!refined.isEmpty()) {desc += "\n" + Messages.get(this, "ready_to_release", refined.size());}
        }
        if (cursed) {desc += "\n\n" + Messages.get(this, "cursed");}

        return desc;
    }
    private String currentLevelEffects() {
        ArrayList<String> effects = new ArrayList<>();

        // 炼化冷却
        if (level() >= 9) {
            effects.add(Messages.get(this, "effect_level_9"));
        } else if (level() >= 7) {
            effects.add(Messages.get(this, "effect_level_7"));
        } else if (level() >= 5) {
            effects.add(Messages.get(this, "effect_level_5"));
        } else if (level() >= 3) {
            effects.add(Messages.get(this, "effect_level_3"));
        } else if (level() >= 1) {
            effects.add(Messages.get(this, "effect_level_1"));
        }
        // 囚禁上限
        if (level() >= 6) {
            effects.add(Messages.get(this, "effect_level_6"));
        } else if (level() >= 2) {
            effects.add(Messages.get(this, "effect_level_2"));
        }
        // 词条保存上限
        if (level() >= 10) {
            effects.add(Messages.get(this, "effect_level_10"));
        } else if (level() >= 4) {
            effects.add(Messages.get(this, "effect_level_4"));
        }
        // 独立的额外词条效果
        if (level() >= 8) {
            effects.add(Messages.get(this, "effect_level_8"));
        }
        if (effects.isEmpty()) {
            return Messages.get(this, "effect_level_none");
        }
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < effects.size(); i++) {
            if (i > 0) {result.append('\n');}
            result.append(effects.get(i));
        }
        return result.toString();
    }

    private static ArrayList<Class<? extends ChampionEnemy>> snapshotTraits(
            Mob mob,
            int limit
    ) {
        ArrayList<Class<? extends ChampionEnemy>> result = new ArrayList<>();

        if (limit <= 0) {
            return result;
        }

        ArrayList<ChampionEnemy> active = new ArrayList<>(mob.buffs(ChampionEnemy.class));
        active.sort(Comparator.comparingInt(buff -> traitPriority(buff.getClass())));

        for (ChampionEnemy trait : active) {
            result.add(trait.getClass().asSubclass(ChampionEnemy.class));

            if (result.size() >= limit) {
                break;
            }
        }

        return result;
    }

    private static int traitPriority(Class<?> clazz) {
        if (clazz == ChampionEnemy.Blazing.class) return 0;
        if (clazz == ChampionEnemy.Projecting.class) return 1;
        if (clazz == ChampionEnemy.AntiMagic.class) return 2;
        if (clazz == ChampionEnemy.Giant.class) return 3;
        if (clazz == ChampionEnemy.Blessed.class) return 4;
        if (clazz == ChampionEnemy.Growing.class) return 5;
        if (clazz == ChampionEnemy.Halo.class) return 6;
        if (clazz == ChampionEnemy.DelayMob.class) return 7;
        if (clazz == ChampionEnemy.Small.class) return 8;
        if (clazz == ChampionEnemy.Middle.class) return 9;
        if (clazz == ChampionEnemy.Big.class) return 10;
        if (clazz == ChampionEnemy.Bomber.class) return 11;
        if (clazz == ChampionEnemy.HealRight.class) return 12;
        if (clazz == ChampionEnemy.LongSider.class) return 13;
        if (clazz == ChampionEnemy.Sider.class) return 14;
        if (clazz == ChampionEnemy.King.class) return 15;
        if (clazz == ChampionEnemy.AloneCity.class) return 16;
        return 100;
    }

    private static Class<? extends ChampionEnemy> randomGrantedTrait(
            ArrayList<Class<? extends ChampionEnemy>> existing) {
        ArrayList<Class<? extends ChampionEnemy>> pool = new ArrayList<>();

        pool.add(ChampionEnemy.Blazing.class);
        pool.add(ChampionEnemy.Projecting.class);
        pool.add(ChampionEnemy.AntiMagic.class);
        pool.add(ChampionEnemy.Blessed.class);

        boolean extended = Dungeon.isChallenged(Challenges.CHAMPION_ENEMIES) || Dungeon.isChallenged(Challenges.SBSG);

        if (extended) {
            pool.add(ChampionEnemy.Small.class);
            pool.add(ChampionEnemy.Middle.class);
            pool.add(ChampionEnemy.Big.class);
            pool.add(ChampionEnemy.Bomber.class);
            pool.add(ChampionEnemy.HealRight.class);
            pool.add(ChampionEnemy.LongSider.class);
        }

        if (Dungeon.isChallenged(Challenges.CS)) {
            pool.add(ChampionEnemy.AloneCity.class);
        }

        pool.removeAll(existing);

        return pool.isEmpty() ? null : Random.element(pool);
    }

    private static final String CAPTURED = "captured";
    private static final String REFINED = "refined";
    private static final String CAPTURE_COOLDOWN = "capture_cooldown";
    private static final String REFINE_INITIAL = "refine_initial";
    private static final String REFINE_PROGRESS = "refine_progress";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);

        bundle.put(CAPTURED, captured);
        bundle.put(REFINED, refined);
        bundle.put(CAPTURE_COOLDOWN, captureCooldown);
        bundle.put(REFINE_INITIAL, refineInitial);
        bundle.put(REFINE_PROGRESS, refineProgress);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);

        captured.clear();
        refined.clear();

        for (Bundlable b : bundle.getCollection(CAPTURED)) {
            if (b instanceof CapturedSoul) {
                captured.add((CapturedSoul) b);
            }
        }

        for (Bundlable b : bundle.getCollection(REFINED)) {
            if (b instanceof CapturedSoul) {
                refined.add((CapturedSoul) b);
            }
        }

        captureCooldown = bundle.getInt(CAPTURE_COOLDOWN);
        refineInitial = bundle.getFloat(REFINE_INITIAL);
        refineProgress = bundle.getFloat(REFINE_PROGRESS);

        chargeCap = soulCapacity();
        charge = occupiedSoulSlots();

        if (captured.isEmpty()) {
            refineInitial = 0f;
            refineProgress = 0f;
        }
    }

    public static class CapturedSoul implements Bundlable {

        private Mob mob;
        private int hp;
        private ArrayList<Class<? extends ChampionEnemy>> traits =
                new ArrayList<>();

        public CapturedSoul(Mob mob, int hp, ArrayList<Class<? extends ChampionEnemy>> traits) {
            this.mob = mob;
            this.hp = hp;
            this.traits.addAll(traits);
        }

        public String name() {
            return mob == null ? "???" : mob.name();
        }

        private static final String MOB = "mob";
        private static final String HP = "hp";
        private static final String TRAITS = "traits";

        @Override
        public void storeInBundle(Bundle bundle) {
            if (mob != null) {
                bundle.put(MOB, mob);
            }

            bundle.put(HP, hp);

            String[] names = new String[traits.size()];

            for (int i = 0; i < traits.size(); i++) {
                names[i] = traits.get(i).getName();
            }

            bundle.put(TRAITS, names);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            if (bundle.contains(MOB)) {
                Bundlable saved = bundle.get(MOB);
                if (saved instanceof Mob) {
                    mob = (Mob) saved;
                }
            }

            hp = bundle.getInt(HP);

            traits.clear();

            if (bundle.contains(TRAITS)) {
                for (String name : bundle.getStringArray(TRAITS)) {
                    try {Class<?> clazz = Class.forName(name);

                        if (ChampionEnemy.class.isAssignableFrom(clazz)) {
                            traits.add(clazz.asSubclass(ChampionEnemy.class));
                        }} catch (Exception ignored) {
                    }
                }
            }

            if (mob != null) {
                mob.pos = -1;
                mob.sprite = null;
                mob.clearEnemy();
                mob.state = mob.WANDERING;
            }
        }
    }
}