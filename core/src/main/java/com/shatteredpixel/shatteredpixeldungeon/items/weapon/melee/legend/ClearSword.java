package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.legend;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class ClearSword extends MeleeWeapon implements Item.LengedsItem {
    {
        image = ItemSpriteSheet.CLEARPRO;
        tier = 5;
        ACC = 0.9f;
        DLY = 1.20F;
    }

    public int min(int level) {
        return 5 + level;
    }

    @Override
    public int iceCoinValue() {
        if (Badges.isUnlocked(Badges.Badge.NYZ_SHOP)){
            return (int) (850 * 0.9f);
        }
        return 850;
    }

    public int max(int level) {
        return 40 + level * 7;
    }

    @Override
    public int proc(Char attacker, Char defender, int damage) {
        if (attacker instanceof Hero) {Hero hero = (Hero) attacker;
            applyClearSwordBleed(attacker, defender, damage);
            damage = applyHighHealthDamageBonus(damage, hero);
        }
        return super.proc(attacker, defender, damage);
    }

    private void applyClearSwordBleed(Char attacker, Char defender, int damage) {
        int level = buffedLvl();
        if (Random.Int(100) < 15 + 2 * level) {
            Buff.affect(defender, Bleeding.class).setWithHero(damage * 0.1f, Talent.phantomFlashDamageSource(attacker));
        }
    }
    //高血量增伤
    private static float highHealthDamageBonus(Hero hero) {
        float lifePercentage = hero.HP / (float) hero.HT;
        if (lifePercentage <= 0.34f) {
            return 0f;
        }
        return Math.min(0.33f, (lifePercentage - 0.34f) / 0.66f * 0.33f);
    }

    private static int applyHighHealthDamageBonus(
            int damage, Hero hero) {
        return damage + Math.round(damage * highHealthDamageBonus(hero));
    }
    private boolean cleavingSecondary = false;
    //范围攻击
    @Override
    public void onAttackHit(Char attacker, Char defender, int damageDealt) {
        super.onAttackHit(attacker, defender, damageDealt);
        if (!(attacker instanceof Hero)
                || damageDealt <= 0
                || cleavingSecondary) {
            return;
        }
        Hero hero = (Hero) attacker;
        int attackRange = reachFactor(hero);

        cleavingSecondary = true;

        try {
            for (Char ch : Actor.chars()) {
                if (ch == hero
                        || ch == defender
                        || !ch.isAlive()
                        || ch.alignment != Char.Alignment.ENEMY
                        || ch.pos < 0
                        || ch.pos >= Dungeon.level.length()
                        || !Dungeon.level.heroFOV[ch.pos]
                        || Dungeon.level.distance(hero.pos, ch.pos) > attackRange
                        || hero.isCharmedBy(ch)) {
                    continue;
                }
                Ballistica line = new Ballistica(hero.pos, ch.pos, Ballistica.MAGIC_BOLT);
                if (line.collisionPos != ch.pos) {
                    continue;
                }
                // 正常命中、闪避、护甲和武器 proc 流程，最终伤害为75%。
                hero.attack(ch, 0.75f, 0f, 1f, Char.DamageType.PHYSICAL);
            }
        } finally {
            cleavingSecondary = false;
        }
    }


    @Override
    public String lengedsDesc() {
        Hero hero = Dungeon.hero;

        int bleedChance = 15 + 2 * buffedLvl();
        int lifePercent = hero == null ? 0 : Math.round(hero.HP * 100f / hero.HT);
        int bonusPercent = hero == null ? 0 : Math.round(highHealthDamageBonus(hero) * 100f);

        return Messages.get(
                this,
                "xdesc",
                bleedChance,
                lifePercent,
                bonusPercent
        );
    }

    @Override
    protected int baseChargeUse(Hero hero, Char target){
        return 3;
    }
    @Override
    public String targetingPrompt() {
        return Messages.get(this, "prompt");
    }
    
    @Override
    protected void duelistAbility(Hero hero, Integer target) {
        if (target == null || !Dungeon.level.heroFOV[target]) {
            GLog.w(Messages.get(this, "ability_no_target"));
            return;
        }

        hero.belongings.abilityWeapon = this;
        Char xenemy = Actor.findChar(target);
        if (!hero.canAttack(xenemy)){
            GLog.w(Messages.get(this, "ability_bad_position"));
            hero.belongings.abilityWeapon = null;
            return;
        }

        try {
            int magicDamage = (int) (1.25f * Random.NormalIntRange(min(), max()));
            ArrayList<Char> targets = new ArrayList<>();

            int mapLength = Dungeon.level.length();

            for (int i : PathFinder.CIRCLE7) {
                int pos = target + i;
                if (pos >= 0 && pos < mapLength && Dungeon.level.heroFOV[pos]) {
                    Char enemy = Actor.findChar(pos);
                    if (enemy != null
                            && enemy != hero
                            && enemy.alignment == Char.Alignment.ENEMY
                            && !hero.isCharmedBy(enemy)) {
                        targets.add(enemy);
                    }
                }
            }

            if (targets.isEmpty()) {
                GLog.w(Messages.get(this, "ability_no_target"));
                return;
            }

            hero.sprite.zap(target);
            MagicMissile.boltFromChar(
                    hero.sprite.parent,
                    MagicMissile.BLOOD_CONE,
                    hero.sprite,
                    xenemy.pos,
                    new Callback() {
                        @Override
                        public void call() {
                            Sample.INSTANCE.play(Assets.Sounds.HIT_MAGIC);
                            for (Char enemy : targets) {
                                enemy.damage(magicDamage, Char.DamageType.MAGIC);
                                Buff.prolong(enemy, Vulnerable.class, 9f);
                                Buff.prolong(enemy, Weakness.class, 9f);
                                enemy.sprite.showStatus(CharSprite.NEGATIVE, Integer.toString(magicDamage));
                            }
                            updateQuickslot();
                            beforeAbilityUsed(hero, xenemy);
                            // 修复夺舍：beforeAbilityUsed 会把 abilityWeapon 重新设为 this，
                            // 必须调用 afterAbilityUsed 将其清空，否则后续普通攻击会错误触发本武器的 proc。
                            afterAbilityUsed(hero);
                        }
                    });

        } finally {
            hero.belongings.abilityWeapon = null;
        }
    }
}
