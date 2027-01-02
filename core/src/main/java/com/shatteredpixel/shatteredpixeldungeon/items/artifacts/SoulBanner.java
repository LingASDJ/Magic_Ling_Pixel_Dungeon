package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;

import static com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune.isMagicImmuned;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Boss;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ghoul;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.SoulCircleShader;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;

public class SoulBanner extends Artifact {

    public static final String AC_CAPTURE = "CAPTURE";
    public static final String AC_REFINE = "REFINE";
    public static final String AC_RELEASE = "RELEASE";
    public static final String AC_SOUL_SPACE = "SOUL_SPACE";

    private final ArrayList<CapturedSoul> captured = new ArrayList<>();
    private final ArrayList<CapturedSoul> refined = new ArrayList<>();

    private int captureCooldown = 0;

    // refineInitial为0表示当前没有正在炼化的灵魂
    private float refineInitial = 0f;
    private float refineProgress = 0f;
    private int refineSoulIndex = -1;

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

        if (isEquipped(hero) && !cursed && !isMagicImmuned(hero)) {
            actions.add(AC_SOUL_SPACE);
            actions.add(AC_CAPTURE);
        }
        return actions;
    }

    private int occupiedSoulSlots() {
        return captured.size() + refined.size();
    }

    @Override
    public void execute(Hero hero, String action) {
        // 每次动作先清除上一次囚禁遗留的目标选取状态
        usesTargeting = false;

        super.execute(hero, action);

        if (isMagicImmuned(hero)) {
            return;
        }

        if (action.equals(AC_SOUL_SPACE)) {
            if (!isEquipped(hero)) {
                GLog.i(Messages.get(Artifact.class, "need_to_equip"));
            } else if (cursed) {
                GLog.w(Messages.get(this, "cursed"));
            } else {
                GameScene.show(new WndSoulSpace(this));
            }

        } else if (action.equals(AC_CAPTURE)) {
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

        }
    }

    private final CellSelector.Listener capturer = new CellSelector.Listener() {
        @Override
        public void onSelect(Integer target) {
            usesTargeting = false;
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

            Ballistica bolt = new Ballistica(hero.pos, target, Ballistica.PROJECTILE);
            Char ch = Actor.findChar(bolt.collisionPos);

            if (!(ch instanceof Mob)) {
                GLog.i(Messages.get(SoulBanner.class, "no_target"));
                return;
            }

            Mob mob = (Mob) ch;
            boolean corrupted = mob.buff(Corruption.class) != null;
            // 正常囚禁仍受施法距离限制；
            // 腐化目标属于回收，不受囚禁距离限制。
            if (!corrupted
                    && Dungeon.level.distance(hero.pos, bolt.collisionPos)
                    > captureRange()) {
                GLog.w(Messages.get(SoulBanner.class, "out_of_range"));
                return;
            }

            if (mob.alignment != Char.Alignment.ENEMY && !corrupted) {
                GLog.i(Messages.get(SoulBanner.class, "not_enemy"));
                return;
            }

            if (mob instanceof Boss
                    || Char.hasProp(mob, Char.Property.STORY)
                    || mob.properties().contains(Char.Property.BOSS)
                    || mob.properties().contains(Char.Property.MINIBOSS)) {
                GLog.w(Messages.get(SoulBanner.class, "boss"));
                return;
            }
            // 腐化目标直接回收为已炼化灵魂。
            if (corrupted) {
                captureMob(hero, mob, true);
                return;
            }

            if (mob instanceof Wraith) {
                mob.die(hero);
                hero.spendAndNext(1f);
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

            // 精英/突变词条越多的灵魂越难被强行囚禁。
            int eliteTraitCount = mob.buffs(ChampionEnemy.class).size();
            threshold *= (float) Math.pow(0.9f, eliteTraitCount);

            boolean canCapture = mob.HP <= mob.HT * threshold;
            boolean doomed = mob.buff(Doom.class) != null;

            if (!canCapture && !doomed) {
                GLog.w(Messages.get(SoulBanner.class, "too_strong"));
                return;
            }

            captureMob(hero, mob, false);
        }

        @Override
        public String prompt() {
            return Messages.get(SoulBanner.class, "capture_prompt");
        }
    };

    private void captureMob(Hero hero, Mob mob, boolean directlyRefined) {
        int capturePos = mob.pos;
        String soulName = mob.name();
        int soulHP = mob.HP;

        int soulExperience = directlyRefined ? 0 : killedExp(hero, mob);

        ArrayList<Class<? extends ChampionEnemy>> savedTraits =
                snapshotTraits(mob, traitLimit());

        ArrayList<SavedBuff> savedBuffs = snapshotBuffs(mob);

        if (level() >= 8 && savedTraits.size() < traitLimit()) {
            Class<? extends ChampionEnemy> granted =
                    randomGrantedTrait(savedTraits);

            if (granted != null) {
                savedTraits.add(granted);
            }
        }

        CapturedSoul soul = new CapturedSoul(mob, soulHP, savedTraits, soulExperience, savedBuffs);
        soul.noExperience = directlyRefined;

        if (directlyRefined) {
            removeRecycledMob(mob);
        } else {
            // 普通囚禁保留掉落、击杀统计与死亡触发，英雄经验延迟结算。
            Object deathCause = hero;
            if (mob instanceof Ghoul) {
                // 直接囚禁的 Ghoul 不应进入待复活形态。
                Ghoul.GhoulLifeLink.breakLinksTo((Ghoul) mob);
                deathCause = Ghoul.GhoulLifeLink.class;
            }

            int originalDeathExp = mob.EXP;
            try {
                mob.EXP = 0;
                mob.die(deathCause);
            } finally {
                mob.EXP = originalDeathExp;
            }
        }

        // 恢复成可保存的灵魂对象。
        mob.sprite = null;
        mob.pos = -1;
        mob.clearEnemy();
        mob.state = mob.WANDERING;
        mob.grantedExpOnDeath = false;

        if (directlyRefined) {
            refined.add(soul);
            grantSoulExperience(soul, false);
        } else {
            captured.add(soul);
        }

        captureCooldown = 2;

        charge =  occupiedSoulSlots();
        chargeCap = soulCapacity();

        Invisibility.dispel(hero);
        Talent.onArtifactUsed(hero);

        GLog.p(Messages.get(this, directlyRefined ? "recycle_success" : "capture_success", soulName));

        if (capturePos >= 0) {
            CellEmitter.get(capturePos)
                    .burst(ShadowParticle.CURSE, 8);
        }

        Dungeon.observe();
        updateQuickslot();

        hero.spendAndNext(1f);
    }

    /**
     * 回收不是死亡：不广播死亡事件、不结算击杀，也不触发 Buff 的移除/爆炸回调。
     * 词条已在调用前单独快照，释放时会重新施加。
     */
    private void removeRecycledMob(Mob mob) {
        if (mob instanceof Ghoul) {
            Ghoul.GhoulLifeLink.breakLinksTo((Ghoul) mob);
        }

        mob.grantedExpOnDeath = false;
        mob.clearEnemy();
        mob.state = mob.WANDERING;

        for (Buff buff : mob.buffs().toArray(new Buff[0])) {
            mob.remove(buff);
        }

        Actor.remove(mob);
        Dungeon.level.mobs.remove(mob);
        if (mob.sprite != null) {
            mob.sprite.killAndErase();
        }
    }

    private void gainHeroExperience(int heroExperience) {
        if (heroExperience <= 0 || level() >= levelCap) {
            return;
        }

        exp += heroExperience;

        while (level() < levelCap && exp >= expNeeded()) {
            exp -= expNeeded();

            upgrade();

            GLog.p(Messages.get(
                    this,
                    level() >= levelCap ? "maxlevel" : "levelup"
            ));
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

    private float refineSpeedMultiplier() {
        if (level() >= 9) return 2f;
        if (level() >= 7) return 1.8f;
        if (level() >= 5) return 1.6f;
        if (level() >= 3) return 1.4f;
        if (level() >= 1) return 1.2f;
        return 1f;
    }

    private int refineSpeedBonusPercent() {
        return Math.round((refineSpeedMultiplier() - 1f) * 100f);
    }

    private float currentRefineSpeed(Hero hero) {
        float speed = refineSpeedMultiplier();
        if (hero != null) {
            speed *= RingOfEnergy.artifactChargeMultiplier(hero);
            if (hero.buff(ArtifactRecharge.class) != null) {
                speed *= 2f;
            }
        }
        return speed;
    }

    private CapturedSoul refiningSoul() {
        if (refineInitial <= 0f || captured.isEmpty()) {
            return null;
        }
        if (refineSoulIndex < 0 || refineSoulIndex >= captured.size()) {
            refineSoulIndex = 0;
        }
        return captured.get(refineSoulIndex);
    }

    private boolean beginRefine(Hero hero, CapturedSoul soul) {
        int index = captured.indexOf(soul);
        if (hero == null || index < 0) {
            return false;
        }
        if (refineInitial > 0f) {
            GLog.i(Messages.get(this, "already_refining"));
            return false;
        }

        refineSoulIndex = index;
        refineInitial = Math.max(1f, soul.hp);
        refineProgress = 0f;

        GLog.i(Messages.get(this, "refine_start", soul.name()));
        hero.spendAndNext(1f);
        updateQuickslot();
        return true;
    }

    /**
     * 正常炼化获得一倍经验；碾碎会让该灵魂累计贡献双倍经验。
     * 已经因炼化结算过经验的奴仆，碾碎时只补足剩余的另一倍。
     */
    private void grantSoulExperience(CapturedSoul soul, boolean crushed) {
        if (soul == null) {
            return;
        }

        if (soul.noExperience) {
            soul.expGranted = true;
            soul.heroExpGranted = true;
            return;
        }

        Hero hero = Dungeon.hero;
        if (hero != null && !soul.heroExpGranted && soul.exp > 0) {
            hero.earnExp(soul.exp, soul.mob != null ? soul.mob.getClass() : SoulBanner.class);
            hero.sprite.showStatus(CharSprite.POSITIVE,
                    Messages.get(soul.mob != null ? soul.mob.getClass() : Mob.class, "exp", soul.exp));
            soul.heroExpGranted = true;
        }

        if (soul.exp <= 0) {
            soul.expGranted = true;
            soul.heroExpGranted = true;
            return;
        }

        int targetTotal = soul.exp * (crushed ? 2 : 1);
        int alreadyGranted = soul.expGranted ? soul.exp : 0;
        int grant = Math.max(0, targetTotal - alreadyGranted);

        gainHeroExperience(grant);
        soul.expGranted = true;
    }

    private void completeRefine() {
        CapturedSoul soul = refiningSoul();
        if (soul == null) {
            refineInitial = 0f;
            refineProgress = 0f;
            refineSoulIndex = -1;
            return;
        }

        captured.remove(refineSoulIndex);
        refined.add(soul);

        refineInitial = 0f;
        refineProgress = 0f;
        refineSoulIndex = -1;

        charge = occupiedSoulSlots();
        chargeCap = soulCapacity();

        grantSoulExperience(soul, false);
        GLog.p(Messages.get(this, "refine_done", soul.name()));
        updateQuickslot();
    }

    private boolean crushSoul(Hero hero, CapturedSoul soul) {
        if (hero == null || soul == null) {
            return false;
        }

        int capturedIndex = captured.indexOf(soul);
        int refinedIndex = refined.indexOf(soul);
        if (capturedIndex < 0 && refinedIndex < 0) {
            return false;
        }
        if (capturedIndex >= 0
                && refineInitial > 0f
                && capturedIndex == refineSoulIndex) {
            GLog.w(Messages.get(this, "cannot_crush_refining"));
            return false;
        }

        int healPercent = 3 * level();

        if (capturedIndex >= 0) {
            captured.remove(capturedIndex);
            if (refineSoulIndex > capturedIndex) {
                refineSoulIndex--;
            }
        } else {
            refined.remove(refinedIndex);
        }

        // 只有已经炼化的奴仆才能从养料中恢复。
        for (CapturedSoul other : refined) {
            if (other.mob == null || other.hp >= other.mob.HT) {
                continue;
            }
            int amount = Math.max(1, Math.round(other.mob.HT * healPercent / 100f));
            other.hp = Math.min(other.mob.HT, other.hp + amount);
        }

        if (refineInitial > 0f) {
            float reducedProgress = healPercent * currentRefineSpeed(hero);
            refineProgress = Math.min(
                    refineInitial,
                    refineProgress + reducedProgress
            );
            if (refineProgress >= refineInitial) {
                completeRefine();
            }
        }

        grantSoulExperience(soul, true);
        charge = occupiedSoulSlots();
        chargeCap = soulCapacity();

        GLog.p(Messages.get(this, "crush_success", soul.name()));
        updateQuickslot();
        Dungeon.observe();
        return true;
    }

    private boolean releaseSoul(Hero hero, CapturedSoul soul) {
        if (hero == null || soul == null || !refined.contains(soul)) {
            return false;
        }

        Mob mob = soul.mob;
        int cell = findSpawnCell();
        if (mob == null || cell == -1) {
            GLog.w(Messages.get(this, "no_space"));
            return false;
        }

        refined.remove(soul);

        mob.pos = cell;
        mob.sprite = null;
        mob.clearEnemy();
        mob.state = mob.WANDERING;
        mob.HP = Math.min(soul.hp, mob.HT);
        mob.clearTime();

        for (SavedBuff savedBuff : soul.savedBuffs) {
            Buff restored = savedBuff.restoreBuff();
            if (restored != null) {
                restored.attachTo(mob);
            }
        }

        GameScene.add(mob);
        Dungeon.level.occupyCell(mob);

        for (Class<? extends ChampionEnemy> trait : soul.traits) {
            Buff.affect(mob, trait);
        }
        Buff.affect(mob, Corruption.class);

        Talent.onArtifactUsed(hero);
        Invisibility.dispel(hero);
        charge = occupiedSoulSlots();
        chargeCap = soulCapacity();
        updateQuickslot();
        Dungeon.observe();

        hero.spendAndNext(1f);
        return true;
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
    public boolean doUnequip(Hero hero, boolean collect, boolean single) {
        if (refineInitial > 0f) {
            GLog.w(Messages.get(this, "cannot_unequip_refining"));
            return false;
        }
        return super.doUnequip(hero, collect, single);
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

            if (!cursed && refineInitial > 0f) {
                float refineSpeed = currentRefineSpeed(hero);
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
        if (refineInitial > 0f) {
            int percent = Math.min(99, (int) (refineProgress * 100f / refineInitial));
            return Messages.format("%d%%", percent);
        }

        return null;
    }

    @Override
    public String desc() {
        String desc = super.desc();

        desc += "\n\n" + Messages.get(
                this,
                "desc_base",
                20 + 2 * level(),
                captureRange(),
                soulCapacity(),
                refineSpeedBonusPercent(),
                3 * level()
        );
        desc += "\n\n_当前等级额外效果：_\n";
        desc += currentLevelEffects();

        if (isIdentified()) {
            desc += "\n\n" + Messages.get(this, "soul_count", occupiedSoulSlots(), soulCapacity());
            CapturedSoul refining = refiningSoul();
            if (refining != null) {
                desc += "\n" + Messages.get(
                        this,
                        "refining",
                        refining.name(),
                        Math.round(refineProgress),
                        Math.round(refineInitial)
                );
            }
            if (!refined.isEmpty()) {desc += "\n" + Messages.get(this, "ready_to_release", refined.size());}
        }
        if (cursed) {desc += "\n\n" + Messages.get(this, "cursed");}

        return desc;
    }
    private String currentLevelEffects() {
        ArrayList<String> effects = new ArrayList<>();

        // 炼化速度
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

    private static ArrayList<Class<? extends ChampionEnemy>> snapshotTraits(Mob mob, int limit) {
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

    private static ArrayList<SavedBuff> snapshotBuffs(Mob mob) {
        ArrayList<SavedBuff> result = new ArrayList<>();

        for (Buff buff : mob.buffs()) {
            // 精英词条仍走原有的数量限制与 +8 规则；Corruption 在释放时会重新施加
            if (buff instanceof ChampionEnemy || buff instanceof Corruption) {
                continue;
            }

            SavedBuff saved = SavedBuff.capture(buff);
            if (saved != null) {
                result.add(saved);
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
    private static final String REFINE_SOUL_INDEX = "refine_soul_index";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);

        bundle.put(CAPTURED, captured);
        bundle.put(REFINED, refined);
        bundle.put(CAPTURE_COOLDOWN, captureCooldown);
        bundle.put(REFINE_INITIAL, refineInitial);
        bundle.put(REFINE_PROGRESS, refineProgress);
        bundle.put(REFINE_SOUL_INDEX, refineSoulIndex);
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
        refineSoulIndex = bundle.getInt(REFINE_SOUL_INDEX);

        chargeCap = soulCapacity();
        charge = occupiedSoulSlots();
        cooldown = 0;

        if (captured.isEmpty()) {
            refineInitial = 0f;
            refineProgress = 0f;
            refineSoulIndex = -1;
        } else if (refineInitial > 0f
                && (refineSoulIndex < 0 || refineSoulIndex >= captured.size())) {
            refineSoulIndex = 0;
        }
    }

    public static class CapturedSoul implements Bundlable {

        private Mob mob;
        private int hp;
        private int exp;
        private boolean expGranted;
        private boolean heroExpGranted;
        private ArrayList<Class<? extends ChampionEnemy>> traits =
                new ArrayList<>();

        public CapturedSoul() {
            // Bundle restores collection elements through a public no-arg constructor.
        }

        public CapturedSoul(Mob mob, int hp, ArrayList<Class<? extends ChampionEnemy>> traits, int exp) {
            this.mob = mob;
            this.hp = hp;
            this.exp = exp;
            this.traits.addAll(traits);
        }

        private ArrayList<SavedBuff> savedBuffs =
                new ArrayList<>();

        public CapturedSoul(Mob mob, int hp, ArrayList<Class<? extends ChampionEnemy>> traits, int exp, ArrayList<SavedBuff> savedBuffs) {
            this.mob = mob;
            this.hp = hp;
            this.exp = exp;
            this.traits.addAll(traits);
            this.savedBuffs.addAll(savedBuffs);
        }

        private static final String SAVED_BUFFS = "saved_buffs";

        public String name() {
            return mob == null ? "???" : mob.name();
        }

        private boolean noExperience;
        private static final String MOB = "mob";
        private static final String HP = "hp";
        private static final String EXP = "exp";
        private static final String EXP_GRANTED = "exp_granted";
        private static final String HERO_EXP_GRANTED = "hero_exp_granted";
        private static final String NO_EXPERIENCE = "no_experience";
        private static final String TRAITS = "traits";

        @Override
        public void storeInBundle(Bundle bundle) {
            if (mob != null) {
                bundle.put(MOB, mob);
            }

            bundle.put(HP, hp);
            bundle.put(EXP, exp);
            bundle.put(EXP_GRANTED, expGranted);
            bundle.put(HERO_EXP_GRANTED, heroExpGranted);
            bundle.put(SAVED_BUFFS, savedBuffs);
            bundle.put(NO_EXPERIENCE, noExperience);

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
            exp = bundle.getInt(EXP);
            expGranted = bundle.getBoolean(EXP_GRANTED);
            // 旧版灵魂在囚禁时就立即领取了英雄经验。
            heroExpGranted = bundle.contains(HERO_EXP_GRANTED)
                    ? bundle.getBoolean(HERO_EXP_GRANTED)
                    : true;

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

            savedBuffs.clear();
            if (bundle.contains(SAVED_BUFFS)) {
                for (Bundlable b : bundle.getCollection(SAVED_BUFFS)) {
                    if (b instanceof SavedBuff) {
                        savedBuffs.add((SavedBuff) b);
                    }
                }
            }
            noExperience = bundle.contains(NO_EXPERIENCE) && bundle.getBoolean(NO_EXPERIENCE);

            if (mob != null) {
                mob.pos = -1;
                mob.sprite = null;
                mob.clearEnemy();
                mob.state = mob.WANDERING;
            }
        }
    }

    public static class SavedBuff implements Bundlable {

        private static final String BUFF_CLASS = "buff_class";
        private static final String DATA = "data";
        private static final String TIME = "time";

        private String buffClass;
        private Bundle data;

        public SavedBuff() {
        }

        private SavedBuff(String buffClass, Bundle data) {
            this.buffClass = buffClass;
            this.data = data;
        }

        static SavedBuff capture(Buff buff) {
            if (buff == null) {
                return null;
            }

            Class<? extends Buff> clazz = buff.getClass();
            if (Reflection.isMemberClass(clazz) && !Reflection.isStatic(clazz)) {
                return null;
            }

            try {
                Bundle data = new Bundle();
                buff.storeInBundle(data);

                // Actor.add 会在释放时加上当前 Actor 时间，这里存相对剩余时间
                data.put(TIME, Math.max(0f, buff.cooldown()));

                return new SavedBuff(clazz.getName(), data);
            } catch (RuntimeException ignored) {
                return null;
            }
        }

        Buff restoreBuff() {
            if (buffClass == null || data == null) {
                return null;
            }

            try {
                Class<? extends Buff> clazz =
                        Class.forName(buffClass).asSubclass(Buff.class);

                Buff buff = Reflection.newInstance(clazz);
                if (buff != null) {
                    buff.restoreFromBundle(data);
                }
                return buff;
            } catch (Exception ignored) {
                return null;
            }
        }

        @Override
        public void storeInBundle(Bundle bundle) {
            bundle.put(BUFF_CLASS, buffClass);
            if (data != null) {
                bundle.put(DATA, data);
            }
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            buffClass = bundle.getString(BUFF_CLASS);
            data = bundle.contains(DATA) ? bundle.getBundle(DATA) : new Bundle();
        }
    }

    /** 二级菜单：万魂幡内部的独立灵魂空间。 */
    private static class WndSoulSpace extends Window {
        private static final int ORIGINAL_WIDTH = 164;
        private static final int BUTTON_HEIGHT = 20;
        private static final int GAP = 3;

        WndSoulSpace(SoulBanner banner) {
            int width = Math.min(ORIGINAL_WIDTH, Math.max(104, (int) PixelScene.uiCamera.width - 16));

            IconTitle title = new IconTitle(new ItemSprite(ItemSpriteSheet.ARTIFACT_SOUL_BANNER), Messages.get(SoulBanner.class, "space_title"));
            title.setRect(0, 0, width, 0);
            add(title);

            RenderedTextBlock prompt = PixelScene.renderTextBlock(Messages.get(SoulBanner.class, "space_prompt"), 7);
            prompt.maxWidth(width);
            prompt.setPos(0, title.bottom() + GAP);
            add(prompt);

            ArrayList<CapturedSoul> souls = new ArrayList<>(banner.refined);
            souls.addAll(banner.captured);

            float y = prompt.bottom() + GAP + 2;
            for (int i = 0; i < banner.soulCapacity(); i++) {
                final CapturedSoul soul = i < souls.size() ? souls.get(i) : null;

                String label;
                if (soul == null) {
                    label = Messages.get(SoulBanner.class, "space_slot_empty", i + 1);
                } else {
                    boolean servant = banner.refined.contains(soul);
                    String type = Messages.get(SoulBanner.class, servant ? "space_servant" : "space_raw");
                    if (banner.refiningSoul() == soul) {
                        type = Messages.get(SoulBanner.class, "space_refining", type);
                    }
                    label = Messages.get(SoulBanner.class, "space_slot", i + 1, type, soul.name());
                }

                StyledButton button = new StyledButton(Chrome.Type.GREY_BUTTON, label, 6) {
                    @Override
                    protected void onClick() {
                        if (soul != null) {
                            hide();
                            GameScene.show(new WndSoulDetail(banner, soul));
                        }
                    }
                };
                button.multiline = true;
                button.setRect(0, y, width, BUTTON_HEIGHT);
                button.enable(soul != null);
                add(button);
                y += BUTTON_HEIGHT + GAP;
            }

            resize(width, (int) Math.ceil(y + 2));
        }
    }

    /** 三级菜单：灵魂单位面板与炼化、碾碎、释放操作。 */
    private static class WndSoulDetail extends Window {
        private static final int ORIGINAL_WIDTH = 164;
        private static final int BUTTON_HEIGHT = 18;
        private static final int GAP = 3;

        WndSoulDetail(SoulBanner banner, CapturedSoul soul) {
            int width = Math.min(ORIGINAL_WIDTH, Math.max(104, (int) PixelScene.uiCamera.width - 16));
            boolean refined = banner.refined.contains(soul);
            boolean refining = banner.refiningSoul() == soul;

            IconTitle title = new IconTitle(new ItemSprite(ItemSpriteSheet.ARTIFACT_SOUL_BANNER), soul.name());
            title.setRect(0, 0, width, 0);
            add(title);

            RenderedTextBlock type = PixelScene.renderTextBlock(Messages.get(SoulBanner.class, refined ? "space_servant" : "space_raw"), 7);
            type.hardlight(refined ? 0xC89BFF : 0xFF7373);
            type.setPos(0, title.bottom() + GAP);
            add(type);

            float contentTop = type.bottom() + GAP + 2;
            float circleSize = Math.min(74f, width * 0.48f);
            float cx = circleSize / 2f + 4f;
            float cy = contentTop + circleSize / 2f;
            float rightX = circleSize + 11f;
            float rightWidth = width - rightX - 3f;

            SoulCircle circle = new SoulCircle(
                    cx - circleSize / 2f,
                    cy - circleSize / 2f,
                    circleSize,
                    refined
            );
            add(circle);

            CharSprite preview = createPreview(soul.mob, circleSize * 0.62f);
            if (preview != null) {
                preview.x = cx - preview.width() / 2f;
                preview.y = cy - preview.height() / 2f;
                add(preview);
            }

            RenderedTextBlock stats = PixelScene.renderTextBlock(statsText(soul), 6);
            stats.maxWidth((int) rightWidth);
            stats.setPos(rightX, contentTop);
            add(stats);

            float contentBottom = Math.max(cy + circleSize / 2f, stats.bottom());
            float buttonY = contentBottom + GAP + 3;
            float buttonWidth = (width - GAP * 4f) / 3f;

            StyledButton refine = actionButton(
                    Messages.get(SoulBanner.class, refining ? "action_refining" : "ac_refine"),
                    !refined && banner.refiningSoul() == null,
                    () -> {
                        if (banner.beginRefine(Dungeon.hero, soul)) {
                            hide();
                            GameScene.show(new WndSoulSpace(banner));
                        }
                    }
            );
            refine.setRect(GAP, buttonY, buttonWidth, BUTTON_HEIGHT);
            refine.enable(!refined && banner.refiningSoul() == null);
            add(refine);

            StyledButton crush = actionButton(
                    Messages.get(SoulBanner.class, "action_crush"),
                    !refining,
                    () -> {
                        if (banner.crushSoul(Dungeon.hero, soul)) {
                            hide();
                            GameScene.show(new WndSoulSpace(banner));
                        }
                    }
            );
            crush.setRect(GAP * 2f + buttonWidth, buttonY, buttonWidth, BUTTON_HEIGHT);
            crush.enable(!refining);
            add(crush);

            StyledButton release = actionButton(Messages.get(SoulBanner.class, "ac_release"), refined,
                    () -> {
                        if (banner.releaseSoul(Dungeon.hero, soul)) {
                            hide();
                            GameScene.show(new WndSoulSpace(banner));
                        }
                    }
            );
            release.setRect(GAP * 3f + buttonWidth * 2f, buttonY, buttonWidth, BUTTON_HEIGHT);
            release.enable(refined);
            add(release);

            resize(width, (int) Math.ceil(buttonY + BUTTON_HEIGHT + GAP));
        }

        private static StyledButton actionButton(String label, boolean enabled, Runnable action) {
            StyledButton button = new StyledButton(enabled ? Chrome.Type.RED_BUTTON : Chrome.Type.GREY_BUTTON, label, 7) {
                @Override
                protected void onClick() {
                    action.run();
                }
            };
            button.enable(enabled);
            return button;
        }

        private static String statsText(CapturedSoul soul) {
            Mob mob = soul.mob;
            String statistics;
            if (mob == null) {
                statistics = Messages.get(SoulBanner.class, "stats_missing");
            } else {
                Hero hero = Dungeon.hero;
                statistics = Messages.get(
                        SoulBanner.class,
                        "stats",
                        soul.hp,
                        mob.HT,
                        mob.damageRoll(),
                        mob.drRoll(),
                        mob.attackSkill(hero),
                        mob.defenseSkill,
                        Messages.decimalFormat("#.##", mob.speed()),
                        Messages.decimalFormat("#.##", mob.attackDelay()),
                        mob.maxLvl,
                        soul.exp
                );
            }

            return statistics + "\n\n" + traitsText(soul);
        }

        private static String traitsText(CapturedSoul soul) {
            if (soul.traits.isEmpty()) {
                return Messages.get(SoulBanner.class, "traits_none");
            }

            StringBuilder result = new StringBuilder();
            for (Class<? extends ChampionEnemy> trait : soul.traits) {
                if (result.length() > 0) {
                    result.append("、");
                }
                result.append(Messages.get(trait, "name"));
            }
            return Messages.get(SoulBanner.class, "traits", result.toString());
        }

        private static CharSprite createPreview(Mob mob, float maxSize) {
            if (mob == null || mob.spriteClass == null) {
                return null;
            }

            try {
                CharSprite sprite = mob.spriteClass.getDeclaredConstructor().newInstance();
                sprite.linkVisuals(mob);
                float size = Math.max(1f, Math.max(sprite.width(), sprite.height()));
                sprite.scale.set(Math.min(2f, maxSize / size));
                sprite.idle();
                return sprite;
            } catch (Exception ignored) {
                return null;
            }
        }
    }

    /** 由 ShaderScript 绘制的万魂幡囚魂法阵，怪物贴图叠放在法阵中央。 */
    private static class SoulCircle extends Image {
        private float time;
        private final boolean refined;

        SoulCircle(float x, float y, float size, boolean refined) {
            super(Assets.Interfaces.WHITE_RECT);
            this.refined = refined;
            this.x = x;
            this.y = y;
            width = size;
            height = size;
            updateVertices();
        }

        @Override
        public void update() {
            time += Game.elapsed;
            super.update();
        }

        @Override
        protected NoosaScript script() {
            SoulCircleShader shader = SoulCircleShader.get();
            shader.resetCamera();
            shader.setTime(time);
            shader.setSize(width, height);
            shader.setRefined(refined);
            return shader;
        }
    }
}
