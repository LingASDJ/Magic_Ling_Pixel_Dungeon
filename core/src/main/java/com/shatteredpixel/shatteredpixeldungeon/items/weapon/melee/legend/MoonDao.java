package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.legend;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blocking;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

public class MoonDao extends MeleeWeapon implements Item.LengedsItem{
    public MoonDao() {
        image = ItemSpriteSheet.MOONDAILY;
        tier = 4;
        ACC = 1f;
        DLY = 0.5F;
    }

    public String statsInfo(){
    return (Messages.get(this,"stats_info"));
}
    @Override
    public int proc(Char attacker, Char defender, int damage) {

        if (attacker instanceof Hero) {
            Hero hero = (Hero) attacker;
            Char enemy = hero.enemy();
            if (enemy instanceof Mob && ((Mob) enemy).surprisedBy(hero)) {
                Buff.affect(defender, Chill.class, 2+buffedLvl()/4f);
            }
        }

        return super.proc(attacker, defender, damage);
    }


    public int min(int level) {
        return 3 + level;
    }

    @Override
    public int iceCoinValue() {
        if (Badges.isUnlocked(Badges.Badge.NYZ_SHOP)){
            return (int) ((175 + tier*25) * 0.9f);
        }
        return 175 + tier*25;
    }

    public int max(int level) {
        return (int)(10 + level * 3.5);
    }
    @Override
    public String targetingPrompt() {
        return Messages.get(this, "prompt");
    }
    @Override
    protected void duelistAbility(Hero hero, Integer target) {
        if (hero.HP / (float)hero.HT >= 0.8f){
            GLog.w(Messages.get(this, "ability_cant_use"));
            return;
        }

        if (target == null) {
            return;
        }

        Char enemy = Actor.findChar(target);
        if (enemy == null || enemy == hero || hero.isCharmedBy(enemy) || !Dungeon.level.heroFOV[target]) {
            GLog.w(Messages.get(this, "ability_no_target"));
            return;
        }

        hero.belongings.abilityWeapon = this;
        if (!hero.canAttack(enemy)){
            GLog.w(Messages.get(this, "ability_bad_position"));
            hero.belongings.abilityWeapon = null;
            return;
        }
        hero.belongings.abilityWeapon = null;

        hero.sprite.attack(enemy.pos, new Callback() {
            @Override
            public void call() {
                beforeAbilityUsed(hero, enemy);
                AttackIndicator.target(enemy);
                if (hero.attack(enemy, 1.40f, 0, Char.INFINITE_ACCURACY)){
                    Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH);
                    if (!enemy.isAlive()){
                        onAbilityKill(hero, enemy);
                    }
                }

                Buff.affect(hero, Barrier.class).setShield(10);

                Invisibility.dispel();
                hero.spendAndNext(hero.attackDelay());
                afterAbilityUsed(hero);
            }
        });
    }
    //伏击修正
    private static boolean shouldUseAmbush(
            Char attacker,
            Char defender
    ) {
        if (!(attacker instanceof Hero) || !(defender instanceof Mob)) {
            return false;
        }

        Hero hero = (Hero) attacker;
        Mob mob = (Mob) defender;

        return mob.surprisedBy(hero)
                || mob.buff(Chill.class) != null;
    }

    @Override
    public int damageRoll(Char owner) {
        if (owner instanceof Hero) {
            Hero hero = (Hero) owner;
            Char enemy = hero.enemy();

            if (shouldUseAmbush(hero, enemy)) {
                int ambushMin = Math.round(max() * 0.25f);
                int ambushMax = max();

                int damage = augment.damageFactor(
                        Random.NormalIntRange(ambushMin, ambushMax)
                );

                int exStr = hero.STR() - STRReq();
                if (exStr > 0) {
                    damage += Hero.heroDamageIntRange(0, exStr);
                }

                return damage;
            }
        }

        return super.damageRoll(owner);
    }
    //在攻击后提供不可叠加的6+1v点护盾（不要求护盾）
    private void grantBlockingShield(Char attacker) {
        if (!(attacker instanceof Hero)) {
            return;
        }

        int shield = 6 + buffedLvl();

        Blocking.BlockBuff buff = Buff.affect(
                attacker,
                Blocking.BlockBuff.class
        );
        buff.setShield(shield);

        attacker.sprite.showStatusWithIcon(
                CharSprite.POSITIVE,
                Integer.toString(shield),
                FloatingText.SHIELDING
        );
        attacker.sprite.emitter().burst(
                Speck.factory(Speck.LIGHT),
                5
        );
    }

    @Override
    public void onAttackHit(
            Char attacker,
            Char defender,
            int damageDealt
    ) {
        super.onAttackHit(attacker, defender, damageDealt);
        grantBlockingShield(attacker);
    }

    @Override
    public void onAttackMissed(Char attacker, Char defender) {
        super.onAttackMissed(attacker, defender);
        grantBlockingShield(attacker);
    }

    @Override
    public String lengedsDesc() {
        int shield = 6 + buffedLvl();
        float defender = 2 + buffedLvl()/4f;

        return Messages.get(
                this,
                "xdesc",
                shield,
                defender
        );
    }
}
