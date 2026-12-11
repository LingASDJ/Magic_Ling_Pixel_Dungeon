package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.legend;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.WellFed;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Mace;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class RiceSword extends MeleeWeapon implements Item.LengedsItem{

    {
        image = ItemSpriteSheet.RICESWORD;
        hitSound = Assets.Sounds.HIT_STAB;
        hitSoundPitch = 1.3f;
        tier = 5;
        RCH = 2;
    }

    @Override
    public int iceCoinValue() {
        if (Badges.isUnlocked(Badges.Badge.NYZ_SHOP)){
            return (int) (200 * 0.9f);
        }
        return 200;
    }


    @Override
    public int proc(Char attacker, Char defender, int damage) {
        if (attacker instanceof Hero) {
            Hero hero = (Hero) attacker;

            if (defender instanceof Mob && ((Mob) defender).surprisedBy(hero)) {
                Buff.affect(defender, Hex.class, 2 + buffedLvl() / 2f);
            }
        }

        return super.proc(attacker, defender, damage);
    }

    @Override
    public int min(int lvl) {
        return 5 + lvl;
    }

    @Override
    public int max(int lvl) {
        return 30 + lvl * 2;
    }
    //根据饱食度改变附伤倍率
    private static int currentSatiety(Hunger hunger) {
        return Math.max(0, Math.round(Hunger.STARVING - hunger.hunger()));
    }

    private static int hungerRatePercent(Hero hero, Hunger hunger) {
        if (hunger == null || hunger.isStarving()) {
            return 0;
        }
        if (hero.buff(WellFed.class) != null) {
            return 150;
        }
        if (hunger.isSmallHunger()) {
            return 50;
        }
        return 100;
    }

    private static int hungerDamageBonus(Hero hero, int weaponLevel) {
        Hunger hunger = hero.buff(Hunger.class);
        if (hunger == null) {
            return 0;
        }
        int satiety = currentSatiety(hunger);
        int rate = hungerRatePercent(hero, hunger);

        return (int) Math.floor(weaponLevel * satiety * rate / 10000f);
    }
    //附伤数值
    @Override
    public int damageRoll(Char owner) {
        int damage = super.damageRoll(owner);

        if (owner instanceof Hero) {
            damage += hungerDamageBonus(
                    (Hero) owner,
                    buffedLvl()
            );
        }

        return damage;
    }

    @Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		//+(4+1.5*lvl) damage, roughly +55% base dmg, +75% scaling
		int dmgBoost = augment.damageFactor(4 + Math.round(1.5f*buffedLvl()));
		Mace.heavyBlowAbility(hero, target, 1, dmgBoost, this);
	}

	@Override
	public String abilityInfo() {
		int dmgBoost = levelKnown ? 4 + Math.round(1.5f*buffedLvl()) : 4;
		if (levelKnown){
			return Messages.get(this, "ability_desc", augment.damageFactor(min()+dmgBoost), augment.damageFactor(max()+dmgBoost));
		} else {
			return Messages.get(this, "typical_ability_desc", min(0)+dmgBoost, max(0)+dmgBoost);
		}
	}

	public String upgradeAbilityStat(int level){
		int dmgBoost = 4 + Math.round(1.5f*level);
		return augment.damageFactor(min(level)+dmgBoost) + "-" + augment.damageFactor(max(level)+dmgBoost);
	}

    @Override
    public String lengedsDesc() {
        Hero hero = Dungeon.hero;

        int bonus = hero == null
                ? 0
                : hungerDamageBonus(hero, buffedLvl());
        float defender= 2 + buffedLvl() / 2f;

        return Messages.get(
                this,
                "xdesc",
                bonus,
                defender
        );
    }
}
