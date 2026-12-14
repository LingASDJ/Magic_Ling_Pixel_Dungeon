/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2024 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.actors;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.level;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.RotGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StormCloud;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.VenomGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArcaneArmor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Berserk;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BuffsOringinForWeapon.DoomsdayScepterVulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BuffsOringinForWeapon.FloatingTargetDefenseIgnore;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionHero;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ClearBleesdGoodBuff.BlessMobDied;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Daze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Doom;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ElementalBuff.BaseBuff.ScaryBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ElementalBuff.DamageBuff.ScaryDamageBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.EternalFrost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FireImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FrostBurning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FrostImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Fury;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HaloFireImBlue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HalomethaneBurning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HasteLing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Killer;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LifeLink;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicGirlDebuff.MagicGirlSayKill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MarigoldBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Momentum;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MonkEnergy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Preparation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PropBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.RoseShiled;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ShieldBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Smashed;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SnipersMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Speed;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Stamina;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.StellarKill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TimeStasis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TipsyEffect;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.WorstBlizzard;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.status.BloodLoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Challenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.DeathMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.Endure;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalSpire;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollGeomancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Necromancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.CrivusFruits;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.DwarfGeneral;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.hollow.DeadDogCerberus;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.hollow.TowerGods;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MageHand;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.PrismaticImage;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.IconFloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.StarAscension;
import com.shatteredpixel.shatteredpixeldungeon.effects.Transmuting;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.curses.Stone;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Potential;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Viscosity;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CapeOfThorns;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.items.props.KillEye;
import com.shatteredpixel.shatteredpixeldungeon.items.props.KnightStabbingSword;
import com.shatteredpixel.shatteredpixeldungeon.items.props.PureRouge;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.RandomChest;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfElements;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRetribution;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfChallenge;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfSirensSong;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.FerretTuft;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfDisintegration;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLivingEarth;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blazing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.DeadBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Kinetic;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.EndingBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RedBloodMoon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sickle;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.CursedBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.ExorcistMaul;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.LifeCutter;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.StaffofMyriadThings;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.CrossReback;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.ShockingDart;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Door;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GeyserTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GnollRockfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrimTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Earthroot;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSkins;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;

public abstract class Char extends Actor {

	public int pos = 0;

	public CharSprite sprite;

	public int HT;
	public int HP;

	public float baseSpeed	= 1;
	protected PathFinder.Path path;

	public int paralysed	    = 0;
	public boolean rooted		= false;
	public boolean flying		= false;
	public int invisible		= 0;

	//these are relative to the hero
	public enum Alignment{
		ENEMY,
		NEUTRAL,
		ALLY
	}
	public enum DamageType {
		PHYSICAL,
		MAGIC,
		REAL,
		Element,
		HG,
		/** 真实伤害：跳过护甲/减伤/护盾等结算，用于祭坛雷击。 */
		TRUE
	}

	public Alignment alignment;
	public int venodamage = 0;

	public int viewDistance	= 8;

	public boolean[] fieldOfView = null;

	private LinkedHashSet<Buff> buffs = new LinkedHashSet<>();

	protected float HPMultiplier = 1f;
	protected float speedMultiplier = 1f;
	protected float damageMultiplier = 1f;
	protected boolean secondChance = false;

	public void initAttribute(){
		for (Dungeon.Attribute att : Dungeon.Attribute.values()){
			if(att.enabled){
				if(att == Dungeon.Attribute.MultiHP){
					HPMultiplier = 1+ (0.25f * Dungeon.Attribute.MultiHP.severity);
				}
			}
		}
	}

	@Override
	protected boolean act() {
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView( this, fieldOfView );

		//throw any items that are on top of an immovable char
		if (properties().contains(Property.IMMOVABLE)){
			throwItems();
		}
		return false;
	}

	protected void throwItems(){
		Heap heap = Dungeon.level.heaps.get( pos );
		if (heap != null && heap.type == Heap.Type.HEAP
				&& !(heap.peek() instanceof Tengu.BombAbility.BombItem)
				&& !(heap.peek() instanceof Tengu.ShockerAbility.ShockerItem)) {
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS8){
				if (Dungeon.level.passable[pos+n]){
					candidates.add(pos+n);
				}
			}
			if (!candidates.isEmpty()){
				Dungeon.level.drop( heap.pickUp(), Random.element(candidates) ).sprite.drop( pos );
			}
		}
	}

	public String name(){
		return Messages.get(this, "name");
	}

	public boolean canInteract(Char c){
		if (Dungeon.level.adjacent( pos, c.pos )){
			return true;
		} else if (c instanceof Hero
				&& alignment == Alignment.ALLY
				&& !hasProp(this, Property.IMMOVABLE)
				&& Dungeon.level.distance(pos, c.pos) <= 2* hero.pointsInTalent(Talent.ALLY_WARP)){
			return true;
		} else {
			return false;
		}
	}

	//swaps places by default
	public boolean interact(Char c){

		//don't allow char to swap onto hazard unless they're flying
		//you can swap onto a hazard though, as you're not the one instigating the swap
		if (!Dungeon.level.passable[pos] && !c.flying){
			return true;
		}

		//can't swap into a space without room
		if (properties().contains(Property.LARGE) && !Dungeon.level.openSpace[c.pos]
				|| c.properties().contains(Property.LARGE) && !Dungeon.level.openSpace[pos]){
			return true;
		}

		//we do a little raw position shuffling here so that the characters are never
		// on the same cell when logic such as occupyCell() is triggered
		int oldPos = pos;
		int newPos = c.pos;

		//can't swap or ally warp if either char is immovable
		if (hasProp(this, Property.IMMOVABLE) || hasProp(c, Property.IMMOVABLE)){
			return true;
		}
		Char ch = this;
		//warp instantly with allies in this case
		if (c == hero && hero.hasTalent(Talent.ALLY_WARP)){
			PathFinder.buildDistanceMap(c.pos, BArray.or(Dungeon.level.passable, Dungeon.level.avoid, null));
			if (PathFinder.distance[pos] == Integer.MAX_VALUE){
				return true;
			}
			if(ch instanceof MageHand && level.distance(ch.pos,c.pos) <= 1){
				pos = newPos;
				c.pos = oldPos;
				ScrollOfTeleportation.appear(this, newPos);
				ScrollOfTeleportation.appear(c, oldPos);
				Dungeon.observe();
				GameScene.updateFog();
			} else if(!(ch instanceof MageHand)) {
				pos = newPos;
				c.pos = oldPos;
				ScrollOfTeleportation.appear(this, newPos);
				ScrollOfTeleportation.appear(c, oldPos);
				Dungeon.observe();
				GameScene.updateFog();
			}
			return true;
		}

		//can't swap places if one char has restricted movement
		if (paralysed > 0 || c.paralysed > 0 || rooted || c.rooted
				|| buff(Vertigo.class) != null || c.buff(Vertigo.class) != null){
			return true;
		}

		c.pos = oldPos;
		moveSprite( oldPos, newPos );
		move( newPos );

		c.pos = newPos;
		c.sprite.move( newPos, oldPos );
		c.move( oldPos );

		c.spend( 1 / c.speed() );

		if (c == hero){
			if (hero.subClass == HeroSubClass.FREERUNNER){
				Buff.affect(hero, Momentum.class).gainStack();
			}

			hero.busy();
		}

		return true;
	}

	protected boolean moveSprite( int from, int to ) {

		if (sprite.isVisible() && sprite.parent != null && (Dungeon.level.heroFOV[from] || Dungeon.level.heroFOV[to])) {
			sprite.move( from, to );
			return true;
		} else {
			sprite.turnTo(from, to);
			sprite.place( to );
			return true;
		}
	}

	public void hitSound( float pitch ){
		Sample.INSTANCE.play(Assets.Sounds.HIT, 1, pitch);
	}

	public boolean blockSound( float pitch ) {
		return false;
	}

	protected static final String POS       = "pos";
	protected static final String TAG_HP    = "HP";
	protected static final String TAG_HT    = "HT";
	protected static final String TAG_SHLD  = "SHLD";
	protected static final String BUFFS	    = "buffs";
	protected static final String VENOMDAMAGE	    = "venomdamage";

	@Override
	public void storeInBundle( Bundle bundle ) {

		super.storeInBundle( bundle );

		bundle.put( POS, pos );
		bundle.put( TAG_HP, HP );
		bundle.put( TAG_HT, HT );
		bundle.put( BUFFS, buffs );
		bundle.put( VENOMDAMAGE, venodamage );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {

		super.restoreFromBundle( bundle );

		pos = bundle.getInt( POS );
		HP = bundle.getInt( TAG_HP );
		HT = bundle.getInt( TAG_HT );
		venodamage = bundle.getInt( VENOMDAMAGE );

		for (Bundlable b : bundle.getCollection( BUFFS )) {
			if (b != null) {
				((Buff)b).attachTo( this );
			}
		}
	}

	public boolean attack( Char enemy ){
		return attack(enemy, 1f, 0f, 1f , DamageType.PHYSICAL);
	}

	public boolean attack( Char enemy, float damageMulti){
		return attack(enemy, damageMulti, 0f, 1f , DamageType.PHYSICAL);
	}

	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti){
		return attack(enemy, dmgMulti, dmgBonus, accMulti , DamageType.PHYSICAL);
	}
	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti , DamageType type) {
		return attack(enemy, dmgMulti, dmgBonus, accMulti, type, 0);
	}

	// 参数:攻击目标,伤害倍率,伤害加值,命中倍率,伤害类型,无视护甲点数(绝对值, 0 表示不无视)
	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti , DamageType type, int armorIgnore) {
		// 只允许非负值: 负数会让护甲变高(变相减伤)
		armorIgnore = Math.max(0, armorIgnore);
		// 秒杀标记
		boolean kill = false;
		// 空保护
		if (enemy == null) return false;

		// 玩家主动攻击时立即让待命的法师之手出现，不依赖视野扫描。
		if (this == Dungeon.hero){
			MageHand.onHeroAttack((Hero)this);
		}

		// 是视野外战斗标记 ,用于动画控制,通过一张布尔表实现pos自然是发起攻击者的位置,enemy.pos是被攻击者的位置,也就是战斗双方有一方处于英雄视野内则播放战斗动画
		boolean visibleFight = Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[enemy.pos];
		//  判断目标对自身这个攻击类型是无敌的
		if (enemy.isInvulnerable(getClass())) {
			// 判断是视野内战斗
			if (visibleFight) {
				// 飘无敌字体
				enemy.sprite.showStatus( CharSprite.POSITIVE, Messages.get(this, "invulnerable") );
				// 播放格挡音效,第一个参数是音效类型这里是格挡音效,第二个参数是音量倍率,第三个参数是音调,这里取个随机值使得音效不显得机械
				Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY, 1f, Random.Float(0.96f, 1.05f));
			}
			// 返回值表示是有效命中
			return false;
		}
		// 这里取攻方(this)命中属性,取防方(enemy)闪避属性,accMulti是命中倍率,标记是魔法攻击(魔法攻击具有2倍的命中率),若防方是英雄则打断其当前动作
		// 隐身偷袭必中,武僧专注必闪,必闪大于必中,
		// 攻方骰修正:祝福1.25倍,地狱犬祝福1.5倍,心魔损伤大于50的0.7倍,幻惑0.8倍,恍惚0.5倍,精英怪系数修正,水晶诅咒修正
		// 防方骰修正:祝福1.25倍,幻惑0.8倍,恍惚0.5倍,精英怪/精英英雄系数修正,雪貂护符闪避倍率修正,水晶诅咒修正修正
		else if (hit( this, enemy, accMulti, false )) {
			// dr:damage reduction , 护甲减免 , 调用受击方由受击方掷出
			int dr = Math.round(enemy.drRoll() * AscensionChallenge.statModifier(enemy));
			// 英雄(玩家)专属判定
			if (this instanceof Hero){
				// 先把this从char转成hero,因为char不具备belongings字段
				Hero h = (Hero)this;
				// 当攻击方(英雄) 攻击武器为远程武器(MissileWeapon) 职业为神射手(SNIPER) 与敌人不相邻 则护甲减免归0
				if (h.belongings.attackingWeapon() instanceof MissileWeapon
						&& h.subClass == HeroSubClass.SNIPER
						&& !Dungeon.level.adjacent(h.pos, enemy.pos)){
					dr = 0;
				}
				// 当攻击方(英雄) 处于武僧空手状态 则 受击方 护甲减免归0
				if (h.buff(MonkEnergy.MonkAbility.UnarmedAbilityTracker.class) != null){
					dr = 0;
				}
				// 猎杀者的独眼 的 充能需求降低值
				int s = Dungeon.depth/5;
				// 猎杀者的独眼 的 表示当前充能的 辅助buff
				PropBuff props = hero.buff(PropBuff.class);
				// 当攻击方(英雄) 有猎杀者的独眼
				if(hero.belongings.getItem(KillEye.class)!=null){
					// props空保护 当timeG(表示充能量)足够时 则 护甲减免归0
					if(props != null && props.timeG >= 13 - s){
						dr = 0;
					}
					// 面对怪物时 当处于伏击状态时 则 护甲减免归0
					if(enemy instanceof Mob){
						if(((Mob) enemy).surprisedBy(h)){
							dr = 0;
						}
					}
				}
				// 当攻击方(英雄) 有珍贵的胭脂时
				if(hero.belongings.getItem(PureRouge.class)!=null) {
					// 取珍贵的胭脂
					PureRouge pr = hero.belongings.getItem(PureRouge.class);
					// 目标为怪物 当处于伏击状态时 触发珍贵的胭脂的效果
					if(enemy instanceof Mob) {
						if (((Mob) enemy).surprisedBy(hero)) {
							pr.PureRougeEffect(enemy,this,false);
						}
					}
				}
				// 当攻击方(英雄) 有好运不会眷顾傻瓜! 且 武器为近战武器 且 目标不为BOSS 则 秒杀标记置真
				if(h.buff(Killer.class)!=null
						&& h.belongings.attackingWeapon() instanceof MeleeWeapon
						&& !(enemy instanceof Boss)){
					kill = true;
				}
			}

			// =======================伤害数值计算=======================

			// 建一个浮点数存伤害
			float dmg;

			// 攻击方 刺客的准备阶段效果
			Preparation prep = buff(Preparation.class);
			if (prep != null){
				// 准备阶段的效果是根据隐身累计回合数投多个骰子取最大值再乘增伤
				dmg = prep.damageRoll(this);
				// 赏金猎人天赋为本次攻击挂一个0时长的标记用于结算本次蓄力击杀的额外收益
				if (this == hero && hero.hasTalent(Talent.BOUNTY_HUNTER)) {
					Buff.affect(hero, Talent.BountyHunterTracker.class, 0.0f);
				}
			} else {
				dmg = damageRoll();
			}
			// attack调用处传入伤害倍率
			dmg = dmg*dmgMulti;
			// 珍贵的胭脂的判定
			// 攻击方 有珍贵的胭脂 目标为怪物 本次伤害足以击杀 魅惑转化率骰拼点成功 对方不免疫沉沦
			// 则 挂沉沦buff 按击杀掉落结算(此处未倒查) 伤害归0 转化概率重置 播放特效与日志 清除幻惑和魅惑
			if(hero.belongings.getItem(PureRouge.class)!=null) {
				PureRouge pr = hero.belongings.getItem(PureRouge.class);
				if(enemy instanceof Mob) {
					if (((Mob) enemy).surprisedBy(hero)) {
						if(enemy.HT <= dmg){
							if(pr.CheckEnthralled() && !enemy.isImmune(ScrollOfSirensSong.Enthralled.class)) {
								if(!(enemy instanceof NPC)){
									Buff.affect(enemy, ScrollOfSirensSong.Enthralled.class);
									AllyBuff.affectAndLoot((Mob) enemy, hero, ScrollOfSirensSong.Enthralled.class);
									dmg = 0;
									pr.entrlledchance = 0.05f;
									Transmuting.show(Dungeon.hero, new RandomChest(), pr);
									Dungeon.hero.sprite.emitter().start(Speck.factory(Speck.BLIZZARD), 0.2f, 10);
									GLog.pink(Messages.get(pr,"pure_charm",enemy.name()));
									Buff.detach(enemy, Hex.class);
									Buff.detach(enemy, Charm.class);
								}

							}
						}
					}
				}
			}

			// attack调用处传入固定增伤
			dmg += dmgBonus;
			// 攻击方 处于 微醺 物理伤害1.15倍
			TipsyEffect tipsyEffect = buff(TipsyEffect.class);
			if (tipsyEffect != null && type == DamageType.PHYSICAL) dmg *= tipsyEffect.PhysicDamageModifier();
			// 攻击方 处于 酩酊大醉 攻击（就是普攻）伤害1.4倍
			Smashed smashed = buff(Smashed.class);
			if (smashed != null) dmg *= smashed.PhysicDamageModifier();
			// 攻击方 处于 狂战领主 狂暴 至多2倍
			Berserk berserk = buff(Berserk.class);
			if (berserk != null) dmg = berserk.damageFactor(dmg);
			// 攻击方 处于 愤怒 1.5倍
			if (buff( Fury.class ) != null) dmg *= 1.5f;
			// 攻击方 精英怪修正系数
			for (ChampionEnemy buff : buffs(ChampionEnemy.class)) dmg *= buff.meleeDamageFactor();
			// 攻击方 精英怪对应的生效于玩家的祝福修正系数
			for (ChampionHero buff : buffs(ChampionHero.class)) dmg *= buff.meleeDamageFactor();
			// 攻击方 水晶诅咒的怪物伤害修正系数
			dmg *= AscensionChallenge.statModifier(this);
			// 攻击方 忍耐技能 加值 加上忍耐期间积攒的伤害
			Endure.EndureTracker endure = buff(Endure.EndureTracker.class);
			if (endure != null) dmg = endure.damageFactor(dmg);
			// 受击方 忍耐技能 0.2~0.5倍 (初始的50%被转换成积攒的伤害)
			endure = enemy.buff(Endure.EndureTracker.class);
			if (endure != null) dmg = endure.adjustDamageTaken(dmg);
			// 受击方 处于 决斗区域 0.67倍 先于护甲结算
			if (enemy.buff(ScrollOfChallenge.ChallengeArena.class) != null) dmg *= 0.67f;
			// 受击方 处于 武僧冥想 0.2倍
			if (enemy.buff(MonkEnergy.MonkAbility.Meditate.MeditateResistance.class) != null) dmg *= 0.2f;
			// 攻击方 处于 虚弱 0.67倍
			if (buff(Weakness.class) != null ) dmg *= 0.67f;
			// 攻击方(英雄) 处于 魔女的低语-审判 近战0.9倍
			if (buff(MagicGirlSayKill.class) != null
					&& this instanceof Hero
					&& (((Hero)this).belongings.attackingWeapon() == null
					|| ((Hero)this).belongings.attackingWeapon() instanceof MeleeWeapon) ) dmg *= 0.90f;
			// 攻击方(英雄) 处于 纯洁的祝福-安息 物理1.5倍
			if (buff(BlessMobDied.class) != null
					&& this instanceof Hero
					&& type == DamageType.PHYSICAL) dmg *= 1.5f;
			// 攻击方 持有诅咒之剑 造成的所有伤害呈 cursedCost 倍
			CursedBlade.CursedSword cursedSword = hero.buff(CursedBlade.CursedSword.class);
			if(cursedSword == null){
				if (this instanceof Char) {
					CursedBlade attackerBlade = CursedBlade.heldBy((Char) this);
					if (attackerBlade != null) {
						long multiplied = (long) dmg * attackerBlade.cursedCost();
						dmg = multiplied > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) multiplied;
					}
				}
				// 受击方 持有诅咒之剑 受到的所有伤害呈 cursedCost 倍
				if (enemy instanceof Char) {
					CursedBlade cursedBlade = CursedBlade.heldBy(enemy);
					if (cursedBlade != null) {
						long multiplied = (long) dmg * cursedBlade.cursedCost();
						dmg = multiplied > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) multiplied;
					}
				}
			}

			// =======================定整=======================
			int effectiveDamage = Math.round(dmg);
			// 物理伤害走受击方防御处理逻辑
			if(type == DamageType.PHYSICAL ) effectiveDamage = enemy.defenseProc( this, Math.round(dmg) );

			// =======================护甲结算=======================
			// 攻击有效(大于0) 若为物理伤害则伤害值减去护甲值
			if (effectiveDamage >= 0 ) {
				// 浮空目标防御忽略buff 的 忽略防御效果（默认值为50%）
				if (buff(FloatingTargetDefenseIgnore.class) != null && enemy.flying) dr *= buff(FloatingTargetDefenseIgnore.class).DefenseIgnoreRate;
				if (type == DamageType.PHYSICAL) {
					// 无视护甲点数: armorIgnore=0 原样结算, 大于目标护甲时等同于完全穿甲
					effectiveDamage = Math.max(effectiveDamage - Math.max(0, dr - armorIgnore), 0);
				}
				// 受击方 处于 易伤 物理伤害1.33倍
				if (enemy.buff(Vulnerable.class) != null && type == DamageType.PHYSICAL) effectiveDamage *= 1.33f;
				// 粘滞处理:伤害延时(未查)
				if (enemy.buff(Viscosity.ViscosityTracker.class) != null) {
					effectiveDamage = enemy.buff(Viscosity.ViscosityTracker.class).deferDamage(effectiveDamage);
					enemy.buff(Viscosity.ViscosityTracker.class).detach();
				}
				// 攻击特效
				effectiveDamage = attackProc(enemy, effectiveDamage);
			}
			// 攻击可视标记 attack的开头定义 这里对音效进行控制
			if (visibleFight) {
				if (effectiveDamage > 0 || !enemy.blockSound(Random.Float(0.96f, 1.05f))) {
					hitSound(Random.Float(0.87f, 1.15f));
				}
			}

			// 受击方防御效果可能致自身死亡,故做一次判定
			if (!enemy.isAlive()){
				return true;
			}
			// 伤害结算
			enemy.damage( effectiveDamage, this ,type);
			// 即死结算
			if(kill){
				enemy.HP = 0;
				enemy.die(this);
			}
			// 火焰之力与晶触之力施加效果
			if (buff(FireImbue.class) != null)  buff(FireImbue.class).proc(enemy);
			if (buff(FrostImbue.class) != null) buff(FrostImbue.class).proc(enemy);
			if (buff(HaloFireImBlue.class) != null) buff(HaloFireImBlue.class).proc(enemy);
			if (enemy.isAlive()
					&& enemy.alignment != alignment
					&& prep != null
					&& prep.canKO(enemy)){
				enemy.HP = 0;
				if (!enemy.isAlive()) {
					enemy.die(this);
				} else {
					//helps with triggering any on-damage effects that need to activate
					enemy.damage(-1, this,type);
					DeathMark.processFearTheReaper(enemy);
				}
				if (enemy.sprite != null) {
					enemy.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(Preparation.class, "assassinated"));
				}
			}

			Talent.CombinedLethalityAbilityTracker combinedLethality = buff(Talent.CombinedLethalityAbilityTracker.class);
			if (combinedLethality != null && this instanceof Hero && ((Hero) this).belongings.attackingWeapon() instanceof MeleeWeapon && combinedLethality.weapon != ((Hero) this).belongings.attackingWeapon()){
				if ( enemy.isAlive() && enemy.alignment != alignment && !Char.hasProp(enemy, Property.BOSS)
						&& !Char.hasProp(enemy, Property.MINIBOSS) &&
						(enemy.HP/(float)enemy.HT) <= 0.4f*((Hero)this).pointsInTalent(Talent.COMBINED_LETHALITY)/3f) {
					enemy.HP = 0;
					if (!enemy.isAlive()) {
						enemy.die(this);
					} else {
						//helps with triggering any on-damage effects that need to activate
						enemy.damage(-1, this,type);
						DeathMark.processFearTheReaper(enemy);
					}
					if (enemy.sprite != null) {
						enemy.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(Talent.CombinedLethalityAbilityTracker.class, "executed"));
					}
				}
				combinedLethality.detach();
			}

			if (enemy.sprite != null) {
				enemy.sprite.bloodBurstA(sprite.center(), effectiveDamage);
				enemy.sprite.flash();
			}

			if (!enemy.isAlive() && visibleFight) {
				if (enemy == hero) {

					if (this == hero) {
						return true;
					}

					if (this instanceof WandOfLivingEarth.EarthGuardian
							|| this instanceof MirrorImage || this instanceof PrismaticImage){
						Badges.validateDeathFromFriendlyMagic();
					}
					Dungeon.fail( this );
					GLog.n( Messages.capitalize(Messages.get(Char.class, "kill", name())) );

				} else if (this == hero) {
					GLog.i( Messages.capitalize(Messages.get(Char.class, "defeat", enemy.name())) );
				}
			}
			// 命中后触发武器的命中后效果，也就是所谓的命中后钩子
			if (this instanceof Hero
					&& !RingOfForce.fightingUnarmed((Hero) this)) {
				KindOfWeapon w = ((Hero) this).belongings.attackingWeapon();
				if (w != null) w.onAttackHit(this, enemy, effectiveDamage);
			}

			return true;

		} else {

			//enemy.sprite.showStatus( CharSprite.NEUTRAL, enemy.defenseVerb() );

			// 未命中后触发武器的命中后效果，也就是所谓的未命中后钩子
			if (this instanceof Hero) {
				KindOfWeapon w = ((Hero) this).belongings.attackingWeapon();
				if (w != null) w.onAttackMissed(this, enemy);
			}

			if(enemy instanceof Hero && ((Hero) enemy).belongings.getItem(KnightStabbingSword.class) !=null){
				if(Random.Float()<=0.40f && hero.buff(KnightStabbingSword.NoRoundTracker.class) == null){
					Buff.affect(Dungeon.hero, KnightStabbingSword.NoRoundTracker.class, 1f);
					GLog.n(Messages.get(KnightStabbingSword.class,"attack"));
				}
			}

			if (enemy.sprite != null){
				if (hitMissIcon != -1){
					//dooking is a playful sound Ferrets can make, like low pitched chirping
					// I doubt this will translate, so it's only in English
					if (hitMissIcon == FloatingText.MISS_TUFT && Messages.lang() == Languages.ENGLISH && Random.Int(10) == 0) {
						enemy.sprite.showStatusWithIcon(CharSprite.NEUTRAL, "dooked", hitMissIcon);
					} else {
						enemy.sprite.showStatusWithIcon(CharSprite.NEUTRAL, enemy.defenseVerb(), hitMissIcon);
					}
					hitMissIcon = -1;
				} else {
					enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
				}
			}

			if (visibleFight) {
				//TODO enemy.defenseSound? currently miss plays for monks/crab even when they parry
				Sample.INSTANCE.play(Assets.Sounds.MISS);
			}

			return false;

		}
	}

	public static int INFINITE_ACCURACY = 1_000_000;
	public static int INFINITE_EVASION = 1_000_000;

	public void dispel() {
		Invisibility buff = buff( Invisibility.class );
		if (buff != null) {
			buff.detach();
		}

		CloakOfShadows.cloakStealth cloakBuff = buff( CloakOfShadows.cloakStealth.class );
		if (cloakBuff != null) {
			cloakBuff.dispel();
		}

		Preparation prep = buff( Preparation.class );
		if (prep != null){
			prep.detach();
		}

		Swiftthistle.TimeBubble bubble = buff( Swiftthistle.TimeBubble.class );
		if (bubble != null){
			bubble.detach();
		}
		// 某些强制显形路径不经过Invisibility.dispel()，在这里补做片影惊鸿结算。
		Talent.applyPendingPhantomFlash(this);
	}


	final public static boolean hit( Char attacker, Char defender, boolean magic ) {
		return hit(attacker, defender, magic ? 2f : 1f, magic);
	}

	private static int hitMissIcon = -1;

	public static boolean hit( Char attacker, Char defender, float accMulti, boolean magic ) {
		float acuStat = attacker.attackSkill( defender );
		float defStat = defender.defenseSkill( attacker );
		// 打断玩家动作
		if (defender instanceof Hero && ((Hero) defender).damageInterrupt){
			((Hero) defender).interrupt();
		}
		// "attacker.invisible > 0"表示攻击者处于隐身状态,
		// "attacker.canSurpriseAttack()"默认为true,表示能够偷袭
		// 当attacker来自英雄时会作以下对canSurpriseAttack()判断
		// 当前是(空手/非武器)则返回true
		// 力量小于当前武器需求(STR() < STRReq())则返回false
		// 武器是链枷/魔法火把则返回false
		if (attacker.invisible > 0 && attacker.canSurpriseAttack()){
			acuStat = INFINITE_ACCURACY;
		}
		// 判定是有武僧FocusBuff即武僧专注状态
		if (defender.buff(MonkEnergy.MonkAbility.Focus.FocusBuff.class) != null){
			defStat = INFINITE_EVASION;
		}

		// 无限闪避大于无限命中，无限闪避优先判定
		if (defStat >= INFINITE_EVASION){
			// 显示未命中图标
			hitMissIcon = FloatingText.getMissReasonIcon(attacker, acuStat, defender, INFINITE_EVASION);
			return false;
		} else if (acuStat >= INFINITE_ACCURACY){
			return true;
		}

		// =====================命中骰子=====================
		float acuRoll = Random.Float( acuStat );
		// 攻击者 处于 微醺buff 命中0.85倍
		TipsyEffect attackerTipsyEffect = attacker.buff(TipsyEffect.class);
		if (attackerTipsyEffect != null) acuRoll *= attackerTipsyEffect.AccuracyModifier();
		// 攻击者 处于 酩酊大醉buff 命中0.7倍
		Smashed attackerSmashed = attacker.buff(Smashed.class);
		if (attackerSmashed != null) acuRoll *= attackerSmashed.AccuracyModifier();
		// 万象之杖特判 加值：每种已击杀敌人 +1 命中（Boss 翻倍）
		if (attacker instanceof Hero){
			Belongings b = ((Hero)attacker).belongings;
			if(b != null && b.weapon instanceof StaffofMyriadThings) acuRoll += ((StaffofMyriadThings) b.weapon).CengShu();
		}
		// 祝福buff的1.25倍
		if (attacker.buff(Bless.class) != null) acuRoll *= 1.25f;
		// 地狱犬的祝福buff的1.5倍
		if (attacker.buff(DeadDogCerberus.CerberusBless.class) != null) acuRoll *= 1.5f;
		// 幻惑buff的0.8倍
		if (attacker.buff(  Hex.class) != null) acuRoll *= 0.8f;
		// 恍惚buff的0.5倍
		if (attacker.buff( Daze.class) != null) acuRoll *= 0.5f;
		// 心魔损伤大于50时的0.7倍
		ScaryBuff scaryBuff = attacker.buff(ScaryBuff.class);
		if(scaryBuff != null){
			if(scaryBuff.Scary>50){
				acuRoll *= 0.7f;
			}
		}
		// 精英怪修正系数
		for (ChampionEnemy buff : attacker.buffs(ChampionEnemy.class)){
			acuRoll *= buff.evasionAndAccuracyFactor();
		}
		// 精英怪对应的生效于玩家的祝福修正系数
		for (ChampionHero buff : attacker.buffs(ChampionHero.class)){
			acuRoll *= buff.evasionAndAccuracyFactor();
		}
		// 水晶诅咒修正系数
		acuRoll *= AscensionChallenge.statModifier(attacker);
		// =====================闪避骰子=====================
		float defRoll = Random.Float( defStat );
		// 受击者微醺buff的0.85倍
		TipsyEffect defenderTipsyEffect = defender.buff(TipsyEffect.class);
		if (defenderTipsyEffect != null) defRoll *= defenderTipsyEffect.DefenceModifier();
		// 受击者 处于 酩酊大醉buff 闪避0倍
		Smashed defenderSmashed = defender.buff(Smashed.class);
		if (defenderSmashed != null) defRoll *= defenderSmashed.DefenceModifier();
		// 祝福buff的1.25倍
		if (defender.buff(Bless.class) != null) defRoll *= 1.25f;
		// 幻惑buff的0.8倍
		if (defender.buff(  Hex.class) != null) defRoll *= 0.8f;
		// 恍惚buff的0.5倍
		if (defender.buff( Daze.class) != null) defRoll *= 0.5f;
		// 精英怪修正系数
		for (ChampionEnemy buff : defender.buffs(ChampionEnemy.class)){
			defRoll *= buff.evasionAndAccuracyFactor();
		}
		// 精英怪对应的生效于玩家的祝福修正系数
		for (ChampionHero buff : defender.buffs(ChampionHero.class)){
			defRoll *= buff.evasionAndAccuracyFactor();
		}
		// 雪貂绒束修正系数
		defRoll *= FerretTuft.evasionMultiplier();
		// 水晶诅咒修正系数
		defRoll *= AscensionChallenge.statModifier(defender);

		// ==========特判==========
		// 终焉 注:终焉特判小于无限
		if (acuStat == INFINITE_ACCURACY){
			if(attacker instanceof Hero){
				Belongings b = ((Hero)attacker).belongings;
				if(b != null && b.weapon instanceof EndingBlade)
					return Random.Float(0,1) <= ((EndingBlade) b.weapon).AccRate();
			}
		}

		if (hero.belongings.armor() != null && hero.belongings.armor().hasGlyph(Stone.class, hero) && !Stone.testingEvasion()){
			return true;
		} else if ((acuRoll * accMulti) >= defRoll){
			return true;
		} else {
			// 通过未命中原因分析器计算是谁导致的未命中,并弹出图标
			hitMissIcon = FloatingText.getMissReasonIcon(attacker, acuRoll, defender, defRoll);
			return false;
		}
	}

	public int attackSkill( Char target ) {
		return 0;
	}

	public int defenseSkill( Char enemy ) {
		return 0;
	}

	public String defenseVerb() {
		return Messages.get(this, "def_verb");
	}

	public int drRoll() {
		int dr = 0;

		dr += Random.NormalIntRange( 0 , Barkskin.currentLevel(this) + MarigoldBuff.currentDefense(this));

		return dr;
	}

	public int damageRoll() {
		return 1;
	}

	/**
	 * Restores health and returns the amount actually restored.
	 * Hero overrides this to enforce effects which completely prevent healing.
	 */
	public int heal(int amount) {
		if (amount <= 0 || !isAlive() || HP >= HT) {
			return 0;
		}

		int healed = Math.min(amount, HT - HP);
		if (healed <= 0) {
			return 0;
		}

		HP += healed;
		return healed;
	}

	//TODO it would be nice to have a pre-armor and post-armor proc.
	// atm attack is always post-armor and defence is already pre-armor

	public int attackProc( Char enemy, int damage ) {
		float _damage = (float) damage;

		for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
			buff.onAttackProc( enemy );
		}

		for (ChampionHero buff : buffs(ChampionHero.class)){
			buff.onAttackProc( enemy );
		}

		// 心魔损伤大于50时攻击者造成伤害变为0.65倍
		ScaryBuff scaryBuff = buff(ScaryBuff.class);
		if(scaryBuff != null){
			if(scaryBuff.Scary>50){
				_damage *= 0.65f;
			}
		}
		return Math.round(_damage);
	}

	public int defenseProc( Char enemy, int damage ) {

		Earthroot.Armor armor = buff( Earthroot.Armor.class );
		if (armor != null) {
			damage = armor.absorb( damage );
		}

		return damage;
	}

	//Returns the level a glyph is at for a char, or -1 if they are not benefitting from that glyph
	//This function is needed as (unlike enchantments) many glyphs trigger in a variety of cases
	public int glyphLevel(Class<? extends Armor.Glyph> cls){
		if (Dungeon.hero != null && Dungeon.level != null
				&& this != Dungeon.hero && Dungeon.hero.alignment == alignment
				&& (Dungeon.level.distance(pos, Dungeon.hero.pos) <= 2)) {
			return Dungeon.hero.glyphLevel(cls);
		} else {
			return -1;
		}
	}

	public float speed() {
		float speed = baseSpeed;

		if ( buff( Invulnerability.GodDied.class ) != null ) speed *= 2f;

		ScaryBuff scaryBuff = Dungeon.hero.buff(ScaryBuff.class);
		if(scaryBuff != null){
			if(scaryBuff.Scary>70){
				speed /= 1.2f;
			}
		}

		for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
			if(buff instanceof ChampionEnemy.Bomber){
				speed *= 0.5f;
			} else {
				if(buff instanceof ChampionEnemy.Small){
					speed *= 1.3f;
				}
				if(buff instanceof ChampionEnemy.Middle){
					speed *= 1.5f;
				}
			}
		}

		if (this instanceof Mob
				&& alignment == Alignment.ENEMY
				&& Statistics.BzmdrCJMobSpeed != 0f) {
			speed *= 1f + Statistics.BzmdrCJMobSpeed;
		}

		if ( buff( Cripple.class ) != null ) speed /= 2f;
		if ( buff( Stamina.class ) != null) speed *= 1.5f;
		if ( buff( Adrenaline.class ) != null) speed *= 2f;
		if ( buff( Haste.class ) != null) speed *= 3f;

		if (buff(HasteLing.class) != null) speed *= 3f;

		if (buff(WorstBlizzard.class)!=null) speed *= buff(WorstBlizzard.class).speedFactor();

		if ( buff( Dread.class ) != null) speed *= 2f;
		return speed;
	}

	//currently only used by invisible chars, or by the hero
	public boolean canSurpriseAttack(){
		return true;
	}

	//used so that buffs(Shieldbuff.class) isn't called every time unnecessarily
	private int cachedShield = 0;
	public boolean needsShieldUpdate = true;

	public int shielding(){
		if (!needsShieldUpdate){
			return cachedShield;
		}

		cachedShield = 0;
		for (ShieldBuff s : buffs(ShieldBuff.class)){
			cachedShield += s.shielding();
		}
		needsShieldUpdate = false;
		return cachedShield;
	}

	public void damage(int dmg, Object src) {
		damage(dmg, src, null);
	}

	public void damage(int dmg, Object src, DamageType type) {
		Hero sourceHero = DamageContext.sourceHero();

		if (sourceHero == null) {
			sourceHero = Talent.phantomFlashDamageSource(src);
		}

		lastDamageSourceHero = sourceHero;
		//重置lastDamageOverkill，使溢出伤害为0时，不会错误的转化为血雾缭绕
		lastDamageOverkill = 0;

		if (!isAlive() || dmg < 0) {
			return;
		}

		// 玩家法杖施法期间记录真实命中目标，供法师之手选择追加施法对象。
		MageHand.recordSpellHit(this, src);

		String str = "";

		if(DeviceCompat.isDesktop() && DeviceCompat.isDebug()){
			if(this instanceof Hero){
				str = "玩家";
			}else {
				str = "非玩家";
			}
			if (type == DamageType.Element) GLog.n(str + "受到元素伤害");
			if (type == DamageType.REAL || type == DamageType.TRUE) GLog.i(str + "受到真实伤害");
			if (type == DamageType.PHYSICAL) GLog.w(str + "受到物理伤害");
			if (type == DamageType.MAGIC) GLog.pink(str + "受到魔法伤害");
		}


		if(isInvulnerable(src.getClass())){
			sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "invulnerable"));
			return;
		}

		if (type != DamageType.TRUE && !(src instanceof LifeLink) && buff(LifeLink.class) != null){
			HashSet<LifeLink> links = buffs(LifeLink.class);
			for (LifeLink link : links.toArray(new LifeLink[0])){
				if (Actor.findById(link.object) == null){
					links.remove(link);
					link.detach();
				}
			}
			dmg = (int)Math.ceil(dmg / (float)(links.size()+1));
			for (LifeLink link : links){
				Char ch = (Char)Actor.findById(link.object);
				if (ch != null) {
					ch.damage(dmg, link);
					if (!ch.isAlive()) {
						link.detach();
					}
				}
			}
		}

		Terror t = buff(Terror.class);
		if (t != null){
			t.recover();
		}
		Dread d = buff(Dread.class);
		if (d != null){
			d.recover();
		}
		Charm c = buff(Charm.class);
		if (c != null){
			c.recover(src);
		}
		if (this.buff(Frost.class) != null){
			Buff.detach( this, Frost.class );
		}
		if (this.buff(MagicalSleep.class) != null){
			Buff.detach(this, MagicalSleep.class);
		}
		//片影惊鸿的伤害增益
		if (sourceHero != null
				&& this != sourceHero
				&& alignment == Alignment.ENEMY) {
			dmg = Math.round(
					dmg * Talent.phantomFlashDamageMultiplier(sourceHero)
			);
		}
		if (this.buff(Doom.class) != null && !isImmune(Doom.class)){
			dmg *= 1.67f;
		}

		if (alignment != Alignment.ALLY && this.buff(DeathMark.DeathMarkTracker.class) != null){
			dmg *= 1.25f;
		}

		if(buff(TowerGods.Double_AttackUP_Palf.class) != null){
			dmg *= 2;
		} else if(buff(TowerGods.AttackUP_Palf.class) != null){
			dmg *= 1.5f;
		}

		// 末日节杖武技的最终增伤效果
		if(buff(DoomsdayScepterVulnerable.class) != null){
			dmg *= 1.5f;
		}

		if (buff(Sickle.HarvestBleedTracker.class) != null){
			buff(Sickle.HarvestBleedTracker.class).detach();

			if (!isImmune(Bleeding.class)){
				Bleeding b = buff(Bleeding.class);
				if (b == null){
					b = new Bleeding();
				}
				b.announced = false;
				b.set(dmg, Sickle.HarvestBleedTracker.class);
				b.attachTo(this);
				sprite.showStatus(CharSprite.WARNING, Messages.titleCase(b.name()) + " " + (int)b.level());
				return;
			}
		}

		/*** 伤害减免 ***/
		Hero attackerHero = (src instanceof Hero) ? (Hero) src : null;
		if (type != DamageType.TRUE) {
			dmg = processDamageReduction(dmg, src, attackerHero);
		}
		/*** 伤害减免 ***/



		CapeOfThorns.ThornsTime thornsTime = buff(CapeOfThorns.ThornsTime.class);

		Artifact artR = hero.belongings.artifact instanceof CapeOfThorns ? hero.belongings.artifact : null;
		artR = hero.belongings.misc instanceof CapeOfThorns ? (Artifact) hero.belongings.misc : artR;
		if(artR != null && artR.cursed && src != hero && this ==hero ){
			Buff.affect( hero, Bleeding.class ).set( (float) dmg /5 );
		} else if(thornsTime != null && type != DamageType.TRUE){
			Artifact art = thornsTime.getEquippedArtifact();
			if (art != null) {
				float drPct = thornsTime.damageReductionPercent();
				if (drPct > 0) {
					int reduced = Math.round(dmg * drPct);
					dmg -= reduced;
					if (dmg < 0) dmg = 0;
					sprite.showStatus(CharSprite.POSITIVE, Messages.get(CapeOfThorns.ThornsTime.class, "block", reduced));
				}
			}
		}


		if (buff( Paralysis.class ) != null) {
			buff( Paralysis.class ).processDamage(dmg);
		}

		// 受击方 处于 驱魔重锤 驱魔护盾buff 则 抵免法术攻击并使buff层数-1
		if (type == DamageType.MAGIC && buff(ExorcistMaul.QuMoHuDun.class) != null){
			dmg = 0;
			buff(ExorcistMaul.QuMoHuDun.class).detach();
		}
		int shielded = dmg;
		//FIXME: when I add proper damage properties, should add an IGNORES_SHIELDS property to use here.
		if (!(src instanceof Hunger) && type != DamageType.REAL && type != DamageType.TRUE){
			for (ShieldBuff s : buffs(ShieldBuff.class)){
				dmg = s.absorbDamage(dmg);
				if (dmg == 0) break;
			}
		}
		shielded -= dmg;

		// ========== 酩酊大醉的延时伤害实现 ==========
		Smashed smashed = buff(Smashed.class);
		if (type != DamageType.TRUE && smashed != null && dmg > 0 && !(src instanceof Viscosity.DeferedDamage)) {
			int delayed = (int)(dmg * smashed.damageDelayMultiplier);
			if (delayed > 0) {
				Buff.affect(this, Viscosity.DeferedDamage.class).prolong(delayed);
				dmg -= delayed;
			}
		}
		HP -= dmg;

		// 异界同战：共享 Boss 的实际扣血上报给房主，由共享血量统一结算。
		if (dmg > 0 && this instanceof Mob && ((Mob) this).mpCrossBoss) {
			com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get()
					.onCrossBossHpLost((Mob) this, dmg);
		}

		if (HP > 0 && shielded > 0 && shielding() == 0){
			if (this instanceof Hero && ((Hero) this).hasTalent(Talent.PROVOKED_ANGER)){
				Buff.affect(this, Talent.ProvokedAngerTracker.class, 5f);
			}
		}

		if (HP > 0 && buff(Grim.GrimTracker.class) != null){

			float finalChance = buff(Grim.GrimTracker.class).maxChance;
			finalChance *= (float)Math.pow( ((HT - HP) / (float)HT), 2);

			if (Random.Float() < finalChance) {
				int extraDmg = Math.round(HP*resist(Grim.class));
				dmg += extraDmg;
				HP -= extraDmg;

				sprite.emitter().burst( ShadowParticle.UP, 5 );
				if (!isAlive() && buff(Grim.GrimTracker.class).qualifiesForBadge){
					Badges.validateGrimWeapon();
				}
			}
		}

		if (HP < 0 && src instanceof Char && alignment == Alignment.ENEMY){
			if (((Char) src).buff(Kinetic.KineticTracker.class) != null){
				int dmgToAdd = -HP;
				dmgToAdd -= ((Char) src).buff(Kinetic.KineticTracker.class).conservedDamage;
				dmgToAdd = Math.round(dmgToAdd * Weapon.Enchantment.genericProcChanceMultiplier((Char) src));
				if (dmgToAdd > 0) {
					Buff.affect((Char) src, Kinetic.ConservedDamage.class).setBonus(dmgToAdd);
				}
				((Char) src).buff(Kinetic.KineticTracker.class).detach();
			}
		}

		if (sprite != null) {
			//defaults to normal damage icon if no other ones apply
			int                                                         icon = FloatingText.PHYS_DMG;

			if(type == DamageType.PHYSICAL){
				icon = FloatingText.PHYS_DMG;
			} else if(type == DamageType.MAGIC){
				icon = FloatingText.MAGIC_DMG;
            } else if(type == DamageType.REAL || type == DamageType.TRUE){
				icon = FloatingText.TRUE_DAMAGE;
			}

			if (NO_ARMOR_PHYSICAL_SOURCES.contains(src.getClass()))     icon = FloatingText.PHYS_DMG_NO_BLOCK;
			if (AntiMagic.RESISTS.contains(src.getClass()))             icon = FloatingText.MAGIC_DMG;
			if (src instanceof Pickaxe)                                 icon = FloatingText.PICK_DMG;

			//special case for sniper when using ranged attacks
			if (src == hero
					&& hero.subClass == HeroSubClass.SNIPER
					&& !Dungeon.level.adjacent(hero.pos, pos)
					&& hero.belongings.attackingWeapon() instanceof MissileWeapon){
				icon = FloatingText.PHYS_DMG_NO_BLOCK;
			}

			if (AntiMagic.RESISTS.contains(src.getClass())) {
				icon = IconFloatingText.MAGIC_DMG;
			}
			if (src instanceof Pickaxe) {
				icon = IconFloatingText.PICK_DMG;
			}
			if (src == hero && hero.subClass == HeroSubClass.SNIPER && !Dungeon.level.adjacent(hero.pos, this.pos) && (hero.belongings.attackingWeapon() instanceof MissileWeapon)) {
				icon = IconFloatingText.PHYS_DMG_NO_BLOCK;
			}
			if (src instanceof Hunger) {
				icon = IconFloatingText.HUNGER;
			}
			if (src instanceof Burning) {
				icon = IconFloatingText.BURNING;
			}
			if ((src instanceof Chill) || (src instanceof Frost)) {
				icon = IconFloatingText.FROST;
			}
			if ((src instanceof GeyserTrap) || (src instanceof StormCloud)) {
				icon = IconFloatingText.WATER;
			}
			if (src instanceof Electricity || src instanceof CrossReback.Electricity) {
				icon = IconFloatingText.SHOCKING;
			}
			if (src instanceof Bleeding || src instanceof BloodLoss) {
				icon = IconFloatingText.BLEEDING;
			}
			if (src instanceof ToxicGas || src instanceof RotGas) {
				icon = IconFloatingText.TOXIC;
			}
			if (src instanceof CrivusFruits.DiedBlobs) {
				icon = IconFloatingText.REDGAS;
			}

			if (src instanceof HalomethaneBurning) {
				icon = IconFloatingText.HALO;
			}

			if (src instanceof FrostBurning) {
				icon = IconFloatingText.ICEFIRE;
			}

			if(src instanceof ScaryBuff){
				icon = IconFloatingText.HEARTDEMON;
			}

			if (src instanceof Corrosion) {
				icon = IconFloatingText.CORROSION;
			}
			if (src instanceof Poison) {
				icon = IconFloatingText.POISON;
			}
			if (src instanceof Ooze) {
				icon = IconFloatingText.OOZE;
			}
			if (src instanceof Viscosity.DeferedDamage) {
				icon = IconFloatingText.DEFERRED;
			}
			if (src instanceof Corruption) {
				icon = IconFloatingText.CORRUPTION;
			}
			if (src instanceof AscensionChallenge) {
				icon = IconFloatingText.AMULET;
			}
			if (src instanceof ScaryDamageBuff || src instanceof DwarfGeneral.Wither) {
				icon = IconFloatingText.HEARTDEMON_DMG;
			}

			if(SPDSettings.V2IconDamage()){
				sprite.showStatusWithIcon(CharSprite.NEGATIVE, Integer.toString(dmg + shielded), icon);
			} else {
				sprite.showStatus(HP > HT / 2 ?
								CharSprite.WARNING :
								CharSprite.NEGATIVE,
						Integer.toString(dmg + shielded));
			}
		}

		if(src instanceof VenomGas){
			venodamage += dmg;
		}
		//在HP被限制为0之前保存真实溢出伤害，Mob.die()随后会读取该值，交给血雾掩身转化为护盾。
		if (HP < 0) {
			lastDamageOverkill = -HP;
			HP = 0;
		}

		//断生者：伤害结算后若目标存活则分裂
		if (buff(LifeCutter.SplitMark.class) != null){
			buff(LifeCutter.SplitMark.class).detach();
			LifeCutter.trySplit(this, src);
		}

		if (!isAlive()) {
			// 联机联合对抗：Boss 死亡结算期间的掉落标记为队伍份额
			// （部分副本 Boss 不是 Boss 类，但带 BOSS 属性，也要覆盖）
			boolean bossDeath = this instanceof Boss || hasProp(this, Property.BOSS);
			if (bossDeath) {
				com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get().beginBossLootDup();
			}
			try {
				die( src );
			} finally {
				if (bossDeath) {
					com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get().endBossLootDup();
				}
			}
		} else if (HP == 0 && buff(DeadBomb.TargetDead.class) != null){
			DeathMark.processFearTheReaper(this);
		} else if (HP == 0 && buff(DeathMark.DeathMarkTracker.class) != null){
			DeathMark.processFearTheReaper(this);
		}
	}

	public final void damageWithSource(
			int dmg,
			Object src,
			DamageType type,
			Hero sourceHero
	) {
		Hero previous = DamageContext.push(sourceHero);

		try {
			damage(dmg, src, type); // 仍会进入 Mob/Boss 的 damage 重写
		} finally {
			DamageContext.restore(previous);
		}
	}

	private Hero lastDamageSourceHero;

	public Hero lastDamageSourceHero() {
		return lastDamageSourceHero;
	}
	// 当前伤害结算产生的溢出值。
	private int lastDamageOverkill = 0;

	public int lastDamageOverkill() {
		return lastDamageOverkill;
	}

	/**
	 * 处理伤害减免逻辑
	 * @param dmg 原始伤害值
	 * @param src 伤害来源
	 * @param hero 攻击方玩家（外部传入，避免多次获取）
	 * @return 处理后的伤害值
	 */
	private int processDamageReduction(int dmg, Object src, Hero hero) {
		if (hero == null) {
			return calculateNormalDamageReduction(dmg, src);
		}

		boolean hasKillEye = hero.belongings != null && hero.belongings.getItem(KillEye.class) != null;
		if (hasKillEye) {
			if (this instanceof Mob) {
				Mob mobTarget = (Mob) this;
				boolean isAmbushed = mobTarget.surprisedBy(hero);
				if (isAmbushed) {
					return dmg;
				}
			}
		}

		return calculateNormalDamageReduction(dmg, src);
	}

	/**
	 * 计算常规伤害减免
	 * @param dmg 原始伤害值
	 * @param src 伤害来源
	 * @return 减免后的伤害值
	 */
	private int calculateNormalDamageReduction(int dmg, Object src) {

		for (ChampionHero buff : buffs(ChampionHero.class)){
			if (buff instanceof ChampionHero.AntiMagic) {
				// 单独处理 AntiMagic 精英,对魔法伤害生效额外减伤
				if (AntiMagic.RESISTS.contains(src.getClass())) {
					dmg = (int) Math.ceil(dmg * ((ChampionHero.AntiMagic) buff).magicDamageTakenFactor());
				} else {
					dmg = (int) Math.ceil(dmg * buff.damageTakenFactor());
				}
			} else {
				dmg = (int) Math.ceil(dmg * buff.damageTakenFactor());
			}
		}

		if(! (src instanceof WandOfDisintegration) ){
			for (ChampionEnemy buff : buffs(ChampionEnemy.class)) {
				if (buff instanceof ChampionEnemy.AntiMagic) {
					// 单独处理 AntiMagic 精英,对魔法伤害生效额外减伤
					if (AntiMagic.RESISTS.contains(src.getClass())) {
						dmg = (int) Math.ceil(dmg * ((ChampionEnemy.AntiMagic) buff).magicDamageTakenFactor());
					} else {
						dmg = (int) Math.ceil(dmg * buff.damageTakenFactor());
					}
				} else {
					dmg = (int) Math.ceil(dmg * buff.damageTakenFactor());
				}
			}
		}

		Class<?> srcClass = src.getClass();
		if (isImmune( srcClass )) {
			dmg = 0;
		} else {
			dmg = Math.round( dmg * resist( srcClass ));
		}

		if (AntiMagic.RESISTS.contains(src.getClass()) && buff(ArcaneArmor.class) != null){
			dmg -= Random.NormalIntRange(0, buff(ArcaneArmor.class).level());
			if (dmg < 0) dmg = 0;
		}

		return dmg;
	}

	//these are misc. sources of physical damage which do not apply armor, they get a different icon
	private static HashSet<Class> NO_ARMOR_PHYSICAL_SOURCES = new HashSet<>();
	{
		NO_ARMOR_PHYSICAL_SOURCES.add(CrystalSpire.SpireSpike.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(GnollGeomancer.Boulder.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(GnollGeomancer.GnollRockFall.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(GnollRockfallTrap.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(DwarfKing.KingDamager.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(DwarfKing.Summoning.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(LifeLink.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(Chasm.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(WandOfBlastWave.Knockback.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(Heap.class); //damage from wraiths attempting to spawn from heaps
		NO_ARMOR_PHYSICAL_SOURCES.add(Necromancer.SummoningBlockDamage.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(DriedRose.GhostHero.NoRoseDamage.class);
	}

	public void destroy() {
		HP = 0;
		Actor.remove( this );

		for (Char ch : Actor.chars().toArray(new Char[0])){
			if (ch.buff(Charm.class) != null && ch.buff(Charm.class).object == id()){
				ch.buff(Charm.class).detach();
			}
			if (ch.buff(Dread.class) != null && ch.buff(Dread.class).object == id()){
				ch.buff(Dread.class).detach();
			}
			if (ch.buff(Terror.class) != null && ch.buff(Terror.class).object == id()){
				ch.buff(Terror.class).detach();
			}
			if (ch.buff(SnipersMark.class) != null && ch.buff(SnipersMark.class).object == id()){
				ch.buff(SnipersMark.class).detach();
			}
			if (ch.buff(Talent.FollowupStrikeTracker.class) != null
					&& ch.buff(Talent.FollowupStrikeTracker.class).object == id()){
				ch.buff(Talent.FollowupStrikeTracker.class).detach();
			}
			if (ch.buff(Talent.DeadlyFollowupTracker.class) != null
					&& ch.buff(Talent.DeadlyFollowupTracker.class).object == id()){
				ch.buff(Talent.DeadlyFollowupTracker.class).detach();
			}
		}
	}

	public void die( Object src ) {
		// 群星契约：被 SpiritBow 击杀的目标会化成星空飞升
		boolean stellarAscension = buff(StellarKill.class) != null
				&& HeroSkins.hasSpiritBowFx(Dungeon.hero);
		if (stellarAscension) {
			buff(StellarKill.class).detach();
		}

		if (Dungeon.hero != null) {
			RedBloodMoon.onUnitDeath(Dungeon.hero);
		}

		// 广播死亡事件：供依赖“任意单位死亡”的 Boss 机制使用。
		for (Char ch : Actor.chars().toArray(new Char[0])) {
			if (ch != this && ch instanceof DeathListener) {
				try {
					((DeathListener) ch).onCharDeath(this);
				} catch (RuntimeException ignored) {
					// 监听器异常不能阻断正常死亡流程
				}
			}
		}

		destroy();
		if(sprite != null){
			if (src != Chasm.class) {
				sprite.die();
				if (flying && Dungeon.level != null && sprite instanceof MobSprite && Dungeon.level.map[pos] == Terrain.CHASM){
					((MobSprite) sprite).fall();
				}
			}

			// 飞升特效叠加在死亡动画上：尸体在星空光柱里淡出消散
			if (stellarAscension) {
				StarAscension.play( sprite );
			}
		}
	}

	//we cache this info to prevent having to call buff(...) in isAlive.
	//This is relevant because we call isAlive during drawing, which has both performance
	//and thread coordination implications
	public boolean deathMarked = false;
	public boolean TrueDied = false;

	public boolean isAlive() {
		return HP > 0 || deathMarked || TrueDied;
	}

	public boolean isActive() {
		return isAlive();
	}

	@Override
	protected void spendConstant(float time) {
		TimekeepersHourglass.timeFreeze freeze = buff(TimekeepersHourglass.timeFreeze.class);
		if (freeze != null) {
			freeze.processTime(time);
			return;
		}

		Swiftthistle.TimeBubble bubble = buff(Swiftthistle.TimeBubble.class);
		if (bubble != null){
			bubble.processTime(time);
			return;
		}

		super.spendConstant(time);
	}

	@Override
	protected void spend( float time ) {

		float timeScale = 1f;
		if (buff( Slow.class ) != null) {
			timeScale *= 0.5f;
			//slowed and chilled do not stack
		} else if (buff( Chill.class ) != null) {
			timeScale *= buff( Chill.class ).speedFactor();
		}
		if (buff( Speed.class ) != null) {
			timeScale *= 2.0f;
		}

		super.spend( time / timeScale );
	}

	public synchronized LinkedHashSet<Buff> buffs() {
		return new LinkedHashSet<>(buffs);
	}

	@SuppressWarnings("unchecked")
	//returns all buffs assignable from the given buff class
	public synchronized <T extends Buff> HashSet<T> buffs( Class<T> c ) {
		HashSet<T> filtered = new HashSet<>();
		for (Buff b : buffs) {
			if (c.isInstance( b )) {
				filtered.add( (T)b );
			}
		}
		return filtered;
	}

	@SuppressWarnings("unchecked")
	//returns an instance of the specific buff class, if it exists. Not just assignable
	public synchronized  <T extends Buff> T buff( Class<T> c ) {
		for (Buff b : buffs) {
			if (b.getClass() == c) {
				return (T)b;
			}
		}
		return null;
	}

	public synchronized boolean isCharmedBy( Char ch ) {
		int chID = ch.id();
		for (Buff b : buffs) {
			if (b instanceof Charm && ((Charm)b).object == chID) {
				return true;
			}
		}
		return false;
	}

	public synchronized boolean add( Buff buff ) {

		if (buff(PotionOfCleansing.Cleanse.class) != null) { //cleansing buff
			if (buff.type == Buff.buffType.NEGATIVE
					&& !(buff instanceof AllyBuff)
					&& !(buff instanceof LostInventory)){
				return false;
			}
		}

		if (sprite != null && buff(Challenge.SpectatorFreeze.class) != null){
			return false; //can't add buffs while frozen and game is loaded
		}

		buffs.add( buff );
		if (Actor.chars().contains(this)) Actor.add( buff );

		if (sprite != null && buff.announced) {
			switch (buff.type) {
				case POSITIVE:
					sprite.showStatus(CharSprite.POSITIVE, Messages.titleCase(buff.name()));
					break;
				case NEGATIVE:
					sprite.showStatus(CharSprite.WARNING, Messages.titleCase(buff.name()));
					break;
				case NEUTRAL:
				default:
					sprite.showStatus(CharSprite.NEUTRAL, Messages.titleCase(buff.name()));
					break;
			}
		}

		return true;

	}

	public synchronized boolean remove( Buff buff ) {

		buffs.remove( buff );
		Actor.remove( buff );

		return true;
	}

	public synchronized void remove( Class<? extends Buff> buffClass ) {
		for (Buff buff : buffs( buffClass )) {
			remove( buff );
		}
	}

	@Override
	protected synchronized void onRemove() {
		for (Buff buff : buffs.toArray(new Buff[buffs.size()])) {
			buff.detach();
		}
	}

	public void updateSpriteState() {
		// Iterate a defensive snapshot of buffs (built under the intrinsic Char lock
		// inside buffs()) and invoke each buff's visual FX OUTSIDE that lock.
		//
		// Why: this game runs actor logic on a dedicated "SHPD Actor Thread" while
		// rendering happens on the GL/render thread. Some buff FX mutate the scene
		// graph, e.g. ChampionEnemy -> CharSprite.aura -> Flare.show -> Group.addToBack.
		// If we kept the Char monitor while doing that, the actor thread would hold
		// Char-lock -> Group-lock. Meanwhile the render thread, inside Group.update()
		// (Group-lock), iterates sprites and calls Char.isAlive() (Char-lock). That is
		// an AB-BA lock-order inversion and deadlocks the two threads -> ANR. It triggers
		// easily when a boss (e.g. MyCoreHeart.TryGetSummonedMobs) summons a burst of
		// mobs that get champion auras on the actor thread.
		for (Buff buff : buffs()) {
			buff.fx( true );
		}
	}

	public float stealth() {
		return 0;
	}

	public void move(int step) {
		move( step, true );
	}

	//travelling may be false when a character is moving instantaneously, such as via teleportation
	public void move( int step, boolean travelling ) {

		boolean vertigo = buff( Vertigo.class ) != null;
		boolean smashedWalk = buff( Smashed.class ) != null && Random.Int(2) == 0;
		if (travelling && Dungeon.level.adjacent( step, pos ) && (vertigo || smashedWalk)) {
			sprite.interruptMotion();
			int newPos = pos + PathFinder.NEIGHBOURS8[Random.Int( 8 )];
			if (!(Dungeon.level.passable[newPos] || Dungeon.level.avoid[newPos])
					|| (properties().contains(Property.LARGE) && !Dungeon.level.openSpace[newPos])
					|| Actor.findChar( newPos ) != null)
				return;
			else {
				sprite.move(pos, newPos);
				step = newPos;
			}
		}

		if (Dungeon.level.map[pos] == Terrain.OPEN_DOOR) {
			Door.leave( pos );
		}

		pos = step;

		if (this != hero) {
			sprite.visible = Dungeon.level.heroFOV[pos];
		}

		Dungeon.level.occupyCell(this );
	}

	public int distance( Char other ) {
		return Dungeon.level.distance( pos, other.pos );
	}

	public boolean[] modifyPassable( boolean[] passable){
		//do nothing by default, but some chars can pass over terrain that others can't
		return passable;
	}

	public void onMotionComplete() {
		//Does nothing by default
		//The main actor thread already accounts for motion,
		// so calling next() here isn't necessary (see Actor.process)
	}

	public void onAttackComplete() {
		next();
	}

	public void onOperateComplete() {
		next();
	}

	protected final HashSet<Class> resistances = new HashSet<>();

	//returns percent effectiveness after resistances
	//TODO currently resistances reduce effectiveness by a static 50%, and do not stack.
	public float resist( Class effect ){
		HashSet<Class> resists = new HashSet<>(resistances);
		for (Property p : properties()){
			resists.addAll(p.resistances());
		}
		for (Buff b : buffs()){
			resists.addAll(b.resistances());
		}

		float result = 1f;
		for (Class c : resists){
			if (c.isAssignableFrom(effect)){
				result *= 0.5f;
			}
		}
		return result * RingOfElements.resist(this, effect)* MarigoldBuff.resist(this, effect);
	}

	public final HashSet<Class> immunities = new HashSet<>();

	public boolean isImmune(Class effect ){
		HashSet<Class> immunes = new HashSet<>(immunities);
		for (Property p : properties()){
			immunes.addAll(p.immunities());
		}
		for (Buff b : buffs()){
			immunes.addAll(b.immunities());
		}

		for (Class c : immunes){
			if (c.isAssignableFrom(effect)){
				return true;
			}
		}
		return false;
	}

	public boolean isInvulnerable( Class effect ){
		return buff(Challenge.SpectatorFreeze.class) != null || buff(Invulnerability.class) != null || buff(RoseShiled.class) != null || buff(TimeStasis.class) != null;
	}

	public HashSet<Property> properties = new HashSet<>();

	public HashSet<Property> properties() {
		HashSet<Property> props = new HashSet<>(properties);
		//TODO any more of these and we should make it a property of the buff, like with resistances/immunities
		if (buff(ChampionEnemy.Giant.class) != null) {
			props.add(Property.LARGE);
		}
		return props;
	}

	public enum Property{
		BOSS ( new HashSet<Class>( Arrays.asList(Grim.class, GrimTrap.class, ScrollOfRetribution.class, ScrollOfPsionicBlast.class)), new HashSet<Class>( Arrays.asList(AllyBuff.class, Dread.class) )),
		MINIBOSS ( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(AllyBuff.class, Dread.class) )),
		BOSS_MINION,
		UNDEAD,
		NECRO,
		DEMONIC,
		INORGANIC ( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(Bleeding.class, ToxicGas.class, Poison.class) )),
		FIERY ( new HashSet<Class>( Arrays.asList(WandOfFireblast.class, Elemental.FireElemental.class)),
				new HashSet<Class>( Arrays.asList(Burning.class, Blazing.class))),
		ICY ( new HashSet<Class>( Arrays.asList(WandOfFrost.class, Elemental.FrostElemental.class)),
				new HashSet<Class>( Arrays.asList(Frost.class, Chill.class))),
		/**
		 * 永冻魔力：比普通冰属性更高阶的诅咒。
		 * 普通的冰属性（{@link #ICY} 的 Frost/Chill 免疫）挡不住永冻，
		 * 只有拥有这个属性的存在才免疫 {@link EternalFrost}。
		 */
		ETERNALFROST ( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(EternalFrost.class, EternalFrost.FrostImmunity.class))),
		ACIDIC ( new HashSet<Class>( Arrays.asList(Corrosion.class)),
				new HashSet<Class>( Arrays.asList(Ooze.class))),
		ELECTRIC ( new HashSet<Class>( Arrays.asList(WandOfLightning.class, Shocking.class, Potential.class,
				Electricity.class, ShockingDart.class, Elemental.ShockElemental.class )),
				new HashSet<Class>()),
		LARGE,
		IMMOVABLE ( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(Vertigo.class) )),
		NOBIG,
		NPC,
		HUNTER,
		MIMIC,
		HOLLOW,
		PETS,
		ABYSS,
		UNKNOWN,
		GODCRACK,
		UNLESS,
		TUMULUS,
		NOKOCK,
		SEARCH,
		//A character that acts in an unchanging manner. immune to AI state debuffs or stuns/slows
		STATIC( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(AllyBuff.class, Dread.class, Terror.class, Amok.class, Charm.class, Sleep.class,
						Paralysis.class, Frost.class, Chill.class, Slow.class, Speed.class) ));

		private HashSet<Class> resistances;
		private HashSet<Class> immunities;

		Property(){
			this(new HashSet<Class>(), new HashSet<Class>());
		}

		Property( HashSet<Class> resistances, HashSet<Class> immunities){
			this.resistances = resistances;
			this.immunities = immunities;
		}

		public HashSet<Class> resistances(){
			return new HashSet<>(resistances);
		}

		public HashSet<Class> immunities(){
			return new HashSet<>(immunities);
		}

	}

	public static boolean hasProp( Char ch, Property p){
		if (ch == null) return false;
		synchronized (ch.properties()) {
			return ch.properties().contains(p);
		}
	}

	public float talentProc(){//for RUNIC_TRANSFERENCE
		return 1f;
	}

}
