/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2023 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import static com.shatteredpixel.shatteredpixeldungeon.Challenges.CS;
import static com.shatteredpixel.shatteredpixeldungeon.Challenges.DHXD;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.bossLevel;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.level;
import static com.shatteredpixel.shatteredpixeldungeon.Statistics.lanterfireactive;

import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageContext;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionHero;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ElementalBuff.BaseBuff.DeathBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.GoodLuck;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.GreaterHaste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HalomethaneBurning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HellBurning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MonkEnergy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Preparation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PropBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Revealed;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SmokeAlly;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SoulMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Feint;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword.DemonicWillTracker;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.hollow.MyCoreHeart;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.hollow.bad.TowerGodsBad;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.hollow.bad.TowerMachineBad;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.hollow.bad.TowerMindBad;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.hollow.bad.TowerTimeBad;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.tumulus.Roger;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.zero.fiveyears.BzmdrNewYears;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.pets.Pets;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.pets.SmallLight;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.rare.DemonFodder;
import com.shatteredpixel.shatteredpixeldungeon.custom.buffs.ZeroDefense;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Surprise;
import com.shatteredpixel.shatteredpixeldungeon.effects.Wound;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.multiplayer.GuestHeroProxy;
import com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Viscosity;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ElectricalSmoke;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.MasterThievesArmband;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.props.BrokenBone;
import com.shatteredpixel.shatteredpixeldungeon.items.props.HellButterfly;
import com.shatteredpixel.shatteredpixeldungeon.items.props.NoteOfBzmdr;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.extra.ScrollOfSoul;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAggression;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ExoticCrystals;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfDisintegration;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Lucky;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RedBloodMoon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.legend.LegendWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.tomb.DeadTowerRoom;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import net.iharder.Base64;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;

public abstract class Mob extends Char {
    protected static final String TXT_NOTICE1 = "?!";
    protected static final String TXT_RAGE = "#$%^";
    private static final String TXT_DIED = "You hear something died in the distance";
    private static ArrayList<Mob> heldAllies = new ArrayList<>();
    //FIXME this is sort of a band-aid correction for allies needing more intelligent behaviour
	protected boolean intelligentAlly = false;
	protected static final String TXT_EXP		= "%+dEXP";
	public static ArrayList<Mob> Mobs = new ArrayList<>();
	public boolean discovered = false;
	public AiState SLEEPING     = new Sleeping();
	public AiState HUNTING		= new Hunting();
	public AiState WANDERING	= new Wandering();
	public AiState FLEEING		= new Fleeing();
	public AiState PASSIVE		= new Passive();
	public AiState state = SLEEPING;

	/** 大同步线：访客端的只读怪物镜像（不跑 AI，伤害转发给房主）。 */
	public boolean mpMirror = false;
	/** 联机：友方召唤物的网络 id（>=0 表示需要同步；见 Mp.ALLY_EVENT）。 */
	public int mpAllyNetId = -1;
	/** 联机：友方召唤物的所有者玩家 id（-1=未登记）。 */
	public int mpAllyOwner = -1;
	/** 联机：这是远端玩家召唤物的只读镜像。 */
	public boolean mpAllyMirror = false;
	/** 大同步线：镜像对应的房主端 Actor id（-1=非镜像）。 */
	public int mpNetId = -1;
	/** 大同步线：当前模拟所有者（0=房主，>0=访客 peer id，Integer.MIN_VALUE=未知）。 */
	public int mpOwner = Integer.MIN_VALUE;
	/** 大同步线：房主端的冻结副本（不跑 AI，等待访客所有权/共享模式）。 */
	public boolean mpFrozen = false;
	/** 多组战斗调度：该怪所在战斗组正在等待玩家输入，暂停 AI。 */
	public boolean mpBattlePaused = false;
	/** 异界同战：该 Boss 的血量由跨世界共享池控制。 */
	public boolean mpCrossBoss = false;

	public boolean isOldDay = false;

	public boolean isEndLess;

	public Class<? extends CharSprite> spriteClass;

	protected int target = -1;

	public int defenseSkill = 0;

	public int EXP = 1;
	public int maxLvl = Hero.MAX_LEVEL-1;

	//该敌人死亡时是否实际为英雄提供过经验值。用于“仅在击杀获得经验值时触发”的效果（例如铲子的遗骸）
	public boolean grantedExpOnDeath = false;

	//非玩家击杀且不需要结算奖励时置为true（例如古墓当铺激光防御）：
	//死亡时不掉落战利品，也不提供经验值。
	public boolean suppressDeathRewards = false;

	/** 联机：最后一次造成伤害的访客 peer id（0=本机英雄/环境）。 */
	public int mpKillerPeerId = 0;
	/** 联机：对本怪造成过实际伤害的访客 peer id（经验助攻分账）。 */
	public final HashSet<Integer> mpExpPeers = new HashSet<>();
	/** 联机：本机英雄是否对本怪造成过实际伤害。 */
	public boolean mpHostHeroDamaged = false;

	protected Char enemy;
	protected int enemyID = -1; //used for save/restore
	protected boolean enemySeen;
	protected boolean alerted = false;

	/**
	 * 演示用：渲染线程请求重置该怪物的敌对目标。
	 * 渲染线程只置标记，实际清理在 Actor 线程的 act() 里完成，避免与回合处理竞争。
	 */
	public volatile boolean pendingAggroReset = false;

	public void requestAggroReset() {
		pendingAggroReset = true;
	}

	public boolean isAnimal = false;

	public boolean firstAttack = false;

	public Char enemy(){
		return enemy;
	}

	public void enemyReset(){
		enemy = null;
	}

	//whether the hero should interact with the mob (true) or attack it (false)
	public boolean heroShouldInteract(){
		return alignment != Alignment.ENEMY && buff(Amok.class) == null;
	}

	protected static final float TIME_TO_WAKE_UP = 1f;
	@Override
	public int attackProc(Char enemy, int damage) {

		if(Dungeon.isChallenged(DHXD)||lanterfireactive){
			damageAttackProcLanterMob();
		}


		if(Dungeon.isChallenged(CS)){
			if(properties.contains(Property.UNDEAD)){
				if(Statistics.gameNight){
					if(Random.Float() > 0.5f){
						Buff.affect( enemy, Poison.class). set(damage/3f);
					} else {
						Buff.affect( enemy, Bleeding.class).set(damage/3f);
					}
				}
			}
			if(properties.contains(Property.DEMONIC)){
				if(Statistics.gameNight){
					if(buff(Barrier.class)==null){
						if(Random.NormalFloat(0f,2f) < 0.50f){
							Buff.affect(this, Barrier.class).setShield(7 + Dungeon.depth / 5);
						}
					}
				}
			}
		}


		return super.attackProc(enemy, damage);
	}

	private void damageAttackProcLanterMob() {
		// 近战判定，如果不是英雄直接返回
		if (!(enemy instanceof Hero)) return;

		float chance = Random.Float();
		boolean GhostQuestMob = this instanceof GreatCrab || this instanceof GnollTrickster || this instanceof FetidRat;
		Hero hero = (Hero) enemy;

		// 使用策略模式或类似机制来处理不同怪物的逻辑
		if (this instanceof Rat && chance <= 0.15f && hero.lanterfire < 95) {
			hero.damageLantern(1);
		} else if (this instanceof Guard && chance <= 0.25f && hero.lanterfire < 90) {
			hero.damageLantern(1);
		} else if (this instanceof Shaman && chance <= 0.15f && hero.lanterfire < 80) {
			hero.damageLantern(2);
		} else if (GhostQuestMob && chance <= 0.50f) {
			hero.damageLantern(4);
		} else if (this instanceof Wraith) {
			if (chance <= 0.75f) {
				hero.damageLantern(6);
				this.die(true);
			}
		} else if (this instanceof Elemental.NewbornFireElemental && chance <= 0.25f && hero.lanterfire < 80) {
			hero.damageLantern(6);
		} else if (this instanceof Warlock && chance <= 0.85f && hero.lanterfire < 70) {
			hero.damageLantern(5);
		} else if (this instanceof BlackHost && chance <= 0.85f && hero.lanterfire < 90) {
			hero.damageLantern(5);
		} else if(chance <= 0.35f && hero.lanterfire<20) {
			hero.damageLantern(Random.NormalIntRange(1,Challenges.activeChallenges()/5));
		}
	}


	protected boolean firstAdded = true;
	protected void onAdd(){
		if (firstAdded) {

			initAttribute();

			HT = (int) (HT * HPMultiplier);
			HP = (int) (HP * HPMultiplier);

			baseSpeed *= speedMultiplier;

			//modify health for ascension challenge if applicable, only on first add
			float percent = HP / (float) HT;
			HT = Math.round(HT * AscensionChallenge.statModifier(this));
			if(Dungeon.isChallenged(CS) && Dungeon.depth>2 && Dungeon.depth<25 && !properties.contains(Property.NPC) && !bossLevel() && !Statistics.bossRushMode){
				HT = Math.round(HT * ChampionEnemy.AloneCity.statModifier(this));
			}
			HP = Math.round(HT * percent);
			// 联合对抗：按队伍人数放大怪物生命值（只在新怪物首次加入时执行）。
			Mp.get().scaleMobOnAdd(this);
			firstAdded = false;
		}
	}

	private static final String STATE	= "state";
	private static final String SEEN	= "seen";
	private static final String TARGET	= "target";
	private static final String MAX_LVL	= "max_lvl";
	private static final String ENEMY_ID= "enemy_id";
	private static final String  OLDDAY	= "oldday";

	private static final String  FIRST_ATTACK	= "first_attack";

	private static final String  ENDLESS	= "endless";

    protected Object loot = null;

	public Object setLootItem() {
        return loot;
	}

	public float getLootChance(){
		return lootChance;
	}

    {
        actPriority = MOB_PRIO;

        alignment = Alignment.ENEMY;
    }

	//mobs need to remember their targets after every actor is added
	public void restoreEnemy(){
		if (enemyID != -1 && enemy == null) {
			// Actor id 在跨层读档/联机快照恢复时可能被 buff/其他 Actor 复用；
			// 直接强转成 Char 会在返回楼层时崩溃。只接受真正的 Char。
			Actor found = Actor.findById(enemyID);
			enemy = found instanceof Char ? (Char) found : null;
			if (enemy == null) enemyID = -1;
		}
	}

	public CharSprite sprite() {
		return Reflection.newInstance(spriteClass);
	}

	public static void holdAllies( Level level, int holdFromPos ){
		heldAllies.clear();
		for (Mob mob : level.mobs.toArray( new Mob[0] )) {
			//preserve directable allies no matter where they are
			if (mob instanceof DirectableAlly) {
				((DirectableAlly) mob).clearDefensingPos();
				level.mobs.remove(mob);
				heldAllies.add(mob);
			} else if(mob instanceof Pets){
				((Pets) mob).clearDefensingPos();
				level.mobs.remove(mob);
				heldAllies.add(mob);
			} else if(mob instanceof BloodBat){
				((BloodBat) mob).clearDefensingPos();
				level.mobs.remove(mob);
				heldAllies.add(mob);
            } else if (mob.alignment == Alignment.ALLY
					&& mob.intelligentAlly
					&& Dungeon.level.distance(holdFromPos, mob.pos) <= 5){
				level.mobs.remove( mob );
				heldAllies.add(mob);
			}
		}
	}

	public static void restoreAllies( Level level, int pos, int gravitatePos ){
		if (!heldAllies.isEmpty()){

            ArrayList<Integer> candidatePositions = new ArrayList<>();
			for (int i : PathFinder.NEIGHBOURS8) {
				if (!Dungeon.level.solid[i+pos] && level.findMob(i+pos) == null){
					candidatePositions.add(i+pos);
				}
			}

			//gravitate pos sets a preferred location for allies to be closer to
			if (gravitatePos == -1) {
				Collections.shuffle(candidatePositions);
			} else {
				Collections.sort(candidatePositions, new Comparator<Integer>() {
					@Override
					public int compare(Integer t1, Integer t2) {
						return Dungeon.level.distance(gravitatePos, t1) -
								Dungeon.level.distance(gravitatePos, t2);
					}
				});
			}

            for (Mob ally : heldAllies) {
				level.mobs.add(ally);
				ally.state = ally.WANDERING;

                if (!candidatePositions.isEmpty()){
					ally.pos = candidatePositions.remove(0);
				} else {
					ally.pos = pos;
				}
				if (ally.sprite != null) ally.sprite.place(ally.pos);

				if (ally.fieldOfView == null || ally.fieldOfView.length != level.length()){
					ally.fieldOfView = new boolean[level.length()];
				}
				Dungeon.level.updateFieldOfView( ally, ally.fieldOfView );

            }
		}
		heldAllies.clear();
	}

    public static void clearHeldAllies(){
		heldAllies.clear();
	}

    public void onZapComplete() {
        next();
    }

	@Override
	public void storeInBundle( Bundle bundle ) {

		super.storeInBundle( bundle );

		if (state == SLEEPING) {
			bundle.put( STATE, Sleeping.TAG );
		} else if (state == WANDERING) {
			bundle.put( STATE, Wandering.TAG );
		} else if (state == HUNTING) {
			bundle.put( STATE, Hunting.TAG );
		} else if (state == FLEEING) {
			bundle.put( STATE, Fleeing.TAG );
		} else if (state == PASSIVE) {
			bundle.put( STATE, Passive.TAG );
		}
		bundle.put( SEEN, enemySeen );
		bundle.put( TARGET, target );
		bundle.put( MAX_LVL, maxLvl );

		if (enemy != null) {
			bundle.put(ENEMY_ID, enemy.id() );
		}

		bundle.put( OLDDAY, isOldDay);

		bundle.put( ENDLESS, isEndLess);

		bundle.put( FIRST_ATTACK, firstAttack);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {

		super.restoreFromBundle( bundle );
		String state = bundle.getString( STATE );
		if (state.equals( Sleeping.TAG )) {
			this.state = SLEEPING;
		} else if (state.equals( Wandering.TAG )) {
			this.state = WANDERING;
		} else if (state.equals( Hunting.TAG )) {
			this.state = HUNTING;
		} else if (state.equals( Fleeing.TAG )) {
			this.state = FLEEING;
		} else if (state.equals( Passive.TAG )) {
			this.state = PASSIVE;
		}

		enemySeen = bundle.getBoolean( SEEN );

		target = bundle.getInt( TARGET );

		if (bundle.contains(MAX_LVL)) maxLvl = bundle.getInt(MAX_LVL);

		if (bundle.contains(ENEMY_ID)) {
			enemyID = bundle.getInt(ENEMY_ID);
		}

		//no need to actually save this, must be false
		firstAdded = false;

		isOldDay = bundle.getBoolean( OLDDAY );
		firstAttack = bundle.getBoolean(FIRST_ATTACK);
		isEndLess = bundle.getBoolean(ENDLESS);
	}

	private boolean cellIsPathable( int cell ){
		if (!Dungeon.level.passable[cell]){
			if (flying || buff(Amok.class) != null){
				if (!Dungeon.level.avoid[cell]){
					return false;
				}
			} else {
				return false;
			}
		}
		if (Char.hasProp(this, Char.Property.LARGE) && !Dungeon.level.openSpace[cell]){
			return false;
		}
		Char c = Actor.findChar(cell);
		if (c != null){
			if (this instanceof SmallLight) {
				if (c instanceof Mob && !(c instanceof SmallLight) && ((SmallLight) this).canTele(c.pos)) {
					// 确保传送后位置满足 canTele，否则会死循环
					if (((SmallLight) this).canTele(c.pos)) {
						((SmallLight) this).teleportEnemy(c.pos);
						Buff.affect(c, MagicalSleep.class);
						c.sprite.centerEmitter().start(Speck.factory(Speck.NOTE), 0.3f, 5);
						return true;
					}
				}
			}
			return false;
		}

		return true;
	}

	public boolean focusingHero() {
		return enemySeen && Dungeon.level.heroFOV[pos];
	}

	@Override
	protected boolean act() {

		// 大同步线：共享模式下访客本地所有的怪也不允许继续跑 AI，
		// 防止它在房主权威回合之外额外攻击访客。
		if (mpBattlePaused) {
			// 战斗组等待访客输入：暂停本怪，不阻塞 Actor 线程。
			spendConstant(100000f);
			return true;
		}
		if (Mp.get().shouldFreezeGuestLocalMob(this)) {
			mpMirror = true;
			mpRetireFromQueue();
			return true;
		}
		if (mpMirror || mpFrozen) {
			// 访客镜像/房主冻结副本：AI 由当前所有者运行；这里只保持调度，不执行行为。
			spendConstant(100000f);
			return true;
		}
		if (Mp.get().shouldFreezeNpcMob(this)) {
			// 联机：普通 NPC 停止自行游走，避免各端位置分叉后玩家移动崩溃。
			spendConstant(100000f);
			return true;
		}

		super.act();

		// 演示世界：渲染线程请求过的目标重置在这里安全执行（本方法运行在 Actor 线程）
		if (pendingAggroReset) {
			pendingAggroReset = false;
			enemy = null;
			if (state == HUNTING) {
				state = WANDERING;
			}
		}

		NoteOfBzmdr noteOfBzmdr = Dungeon.hero.belongings.getItem(NoteOfBzmdr.class);
		float exView;
		if(noteOfBzmdr != null){
			exView = 1.25f;
		} else {
			exView = 1;
		}
		//让敌人在视野计算中“看见”英雄
		if (alignment == Alignment.ENEMY
				&& Dungeon.hero.buff(Revealed.class) != null) {
			fieldOfView[Dungeon.hero.pos] = true;
		}

		HellButterfly hellButterfly = Dungeon.hero.belongings.getItem(HellButterfly.class);
		if(hellButterfly != null){
			if(alignment == Alignment.ENEMY){
				if(buff(HalomethaneBurning.class)!=null){
					HalomethaneBurning burning = buff(HalomethaneBurning.class);
					Buff.affect(this,HellBurning.class).reignite( this, burning.getTime() );
					Buff.detach(this, HalomethaneBurning.class);
				}
			}
		}

		BzmdrNewYears.BzmdrGift bzmdrGift = Dungeon.hero.belongings.getItem(BzmdrNewYears.BzmdrGift.class);
		int ex2View = 0;
		if(bzmdrGift != null){
			ex2View = Statistics.BzmdrCJHeroViewDistance;
			if(buff(ChampionEnemy.UnnameBless.class)==null) {
				if(alignment == Alignment.ENEMY){
					Buff.affect(this, ChampionEnemy.UnnameBless.class);
				}
			}
		}

		viewDistance = (int) ((8 + ex2View) * exView);

		if(hero.buff(ElectricalSmoke.SmokingAlloy.class) == null) {
			for (SmokeAlly ally : buffs(SmokeAlly.class)) {
				ally.detach();
			}
		}

		if(hero.buff(ElectricalSmoke.SmokingAlloy.class)!=null){
			if(hero.buff(ElectricalSmoke.SmokingAlloy.class).isCursed()){
				if(state == SLEEPING) state = HUNTING;
				beckon(hero.pos);
			}
		}

		//相位体
		if (!Dungeon.level.heroFOV[pos] && HP < HT && buff(ChampionEnemy.HealRight.class) != null) {
			HP += Math.min(1, HT);
			spend(12f);
			return true;
		}

		boolean justAlerted = alerted;
		alerted = false;

        if (justAlerted){
			sprite.showAlert();
		} else {
			sprite.hideAlert();
			sprite.hideLost();
		}

        if (paralysed > 0) {
			enemySeen = false;
			spend( TICK );
			return true;
		}

		if (buff(Terror.class) != null || buff(Dread.class) != null ){
			state = FLEEING;
		}

        enemy = chooseEnemy();

        boolean enemyInFOV = enemy != null && enemy.isAlive() && inFov(enemy) && enemy.invisible <= 0;

		//prevents action, but still updates enemy seen status
		if (buff(Feint.AfterImage.FeintConfusion.class) != null){
			enemySeen = enemyInFOV;
			spend( TICK );
			return true;
		}

		return state.act( enemyInFOV, justAlerted );
	}

	@Override
	public int drRoll() {
		int dr = super.drRoll();
		if(buff(ZeroDefense.class) != null){
			dr = 0;
		}
		return dr;
	}

	boolean hasZapMethod = false;
	boolean hasBallisticaReference = false;
	boolean hasGetCloserOverride = false;
	boolean hasGetonZapComplete = false;
	boolean hasCall = false;
	/**
	 * 安全地判断某个 Char 是否在视野内。
	 * 某些临时/已销毁的 Char 可能 pos = -1（例如正在被推拽、或刚刚移除），
	 * 直接读 fieldOfView[pos] 会触发 ArrayIndexOutOfBoundsException。
	 * 解决类似于火龙的问题
	 */
	private boolean inFov(Char ch) {
		return ch != null
				&& fieldOfView != null
				&& ch.pos >= 0
				&& ch.pos < fieldOfView.length
				&& fieldOfView[ch.pos];
	}

    protected Char chooseEnemy() {

		Class<?> clazz = getClass();

		Method[] methods = clazz.getDeclaredMethods();
		for (Method method : methods) {
			if (method.getName().equals("zap")) {
				hasZapMethod = true;
				break;
			}
		}

		Field[] fields = clazz.getDeclaredFields();
		for (Field field : fields) {
			if (field.getType().equals(Ballistica.class)) {
				hasBallisticaReference = true;
				break;
			}
		}

		Method[] methods2 = clazz.getDeclaredMethods();
		for (Method method : methods2) {
			if (method.getName().equals("getCloser")) {
				hasGetCloserOverride = true;
				break;
			}
		}

		Method[] methods3 = clazz.getDeclaredMethods();
		for (Method method : methods3) {
			if (method.getName().equals("onZapComplete")) {
				hasGetonZapComplete = true;
				break;
			}
		}

		Method[] methods4 = clazz.getDeclaredMethods();
		for (Method method : methods4) {
			if (method.getName().equals("call")) {
				hasCall = true;
				break;
			}
		}

		if(isOldDay && !hasGetCloserOverride && !hasGetonZapComplete && !hasBallisticaReference && !hasZapMethod && !hasCall) {
			for (Mob mob : Dungeon.level.mobs) {
				if (!(mob == this)
						&& mob.alignment != Alignment.NEUTRAL
						&& !mob.isInvulnerable(getClass())
						&& mob instanceof MyCoreHeart
						&& inFov(mob)) {
					return mob;
				}
			}
		}

		Dread dread = buff( Dread.class );
		if (dread != null) {
			Char source = (Char)Actor.findById( dread.object );
			if (source != null) {
				return source;
			}
		}

		Terror terror = buff( Terror.class );
		if (terror != null) {
			Char source = (Char)Actor.findById( terror.object );
			if (source != null) {
				return source;
			}
		}

        //if we are an alert enemy, auto-hunt a target that is affected by aggression, even another enemy
		if (alignment == Alignment.ENEMY && state != PASSIVE && state != SLEEPING) {
			if (enemy != null && enemy.buff(StoneOfAggression.Aggression.class) != null){
				state = HUNTING;
				return enemy;
			}
			for (Char ch : Actor.chars()) {
				if (ch != this && inFov(ch) &&
						ch.buff(StoneOfAggression.Aggression.class) != null) {
					state = HUNTING;
					return ch;
				}
			}
		}

		//find a new enemy if..
		boolean newEnemy = false;
		//we have no enemy, or the current one is dead/missing
		if ( enemy == null || !enemy.isAlive() || !Actor.chars().contains(enemy) || state == WANDERING) {
			newEnemy = true;
            //We are amoked and current enemy is the hero
		} else if (buff( Amok.class ) != null && enemy == hero) {
			newEnemy = true;
            //We are charmed and current enemy is what charmed us
		} else if (buff(Charm.class) != null && buff(Charm.class).object == enemy.id()) {
			newEnemy = true;
		}

		//additionally, if we are an ally, find a new enemy if...
		if (!newEnemy && alignment == Alignment.ALLY){
			//current enemy is also an ally
			if (enemy.alignment == Alignment.ALLY){
				newEnemy = true;
                //current enemy is invulnerable
			} else if (enemy.isInvulnerable(getClass())){
				newEnemy = true;
			}
		}

		if ( newEnemy ) {

			HashSet<Char> enemies = new HashSet<>();

			//if we are amoked...
			if ( buff(Amok.class) != null) {
				//try to find an enemy mob to attack first.
				for (Mob mob : Dungeon.level.mobs)
					if (mob.alignment == Alignment.ENEMY && mob != this
							&& inFov(mob) && mob.invisible <= 0) {
						enemies.add(mob);
					}

                if (enemies.isEmpty()) {
					//try to find ally mobs to attack second.
					for (Mob mob : Dungeon.level.mobs)
						if (mob.alignment == Alignment.ALLY && mob != this
								&& inFov(mob) && mob.invisible <= 0) {
                            enemies.add(mob);
                        }

                    if (enemies.isEmpty()) {
                        //try to find the hero third
                        if (hero.isAlive() && inFov(hero) && hero.invisible <= 0) {
                            enemies.add(hero);
                        }
                    }
                }

                //if we are an ally...
            } else if ( alignment == Alignment.ALLY ) {
                //look for hostile mobs to attack
                for (Mob mob : Dungeon.level.mobs)
                    if (mob.alignment == Alignment.ENEMY &&
							!(mob instanceof TowerMachineBad || mob instanceof TowerGodsBad || mob instanceof TowerTimeBad || mob instanceof TowerMindBad)
							&& inFov(mob)
                            && mob.invisible <= 0 && !mob.isInvulnerable(getClass()))
                        //intelligent allies do not target mobs which are passive, wandering, or asleep
                        if (!intelligentAlly ||
                                (mob.state != mob.SLEEPING && mob.state != mob.PASSIVE && mob.state != mob.WANDERING)) {
                            enemies.add(mob);
                        }

                //if we are an enemy...
            } else if (alignment == Alignment.ENEMY) {
				//标题演示：全敌对世界，其它怪物也是目标，会自相残杀
				if (GameScene.demoAllHostile) {
					for (Mob mob : Dungeon.level.mobs)
						if (mob != this && mob.alignment == Alignment.ENEMY
								&& inFov(mob) && mob.invisible <= 0
								&& !mob.isInvulnerable(getClass()))
							enemies.add(mob);
				}

				for (Mob mob : Dungeon.level.mobs)
					if (mob instanceof DemonFodder && inFov(mob) && mob.invisible <= 0)
						enemies.add(mob);

				//如果没有找到DemonFodder，再寻找其他目标
				if (enemies.isEmpty()) {
					//look for ally mobs to attack
					for (Mob mob : Dungeon.level.mobs)
						if (mob.alignment == Alignment.ALLY && inFov(mob) && mob.invisible <= 0)
							enemies.add(mob);

					//and look for the hero
					if (hero.isAlive() && inFov(hero) && hero.invisible <= 0) {
						enemies.add(hero);
					}
				}
				//look for ally mobs to attack
				for (Mob mob : Dungeon.level.mobs)
					if (mob.alignment == Alignment.ALLY && inFov(mob) && mob.invisible <= 0)
						enemies.add(mob);

				//and look for the hero
				if (hero.isAlive() && inFov(hero) && hero.invisible <= 0) {
					enemies.add(hero);
				}

				// 大同步线：房主端的访客英雄代理（不在 level.mobs 中）
				Mp.get().addGuestProxyTargets(enemies, this);

            }

			//do not target anything that's charming us
			Charm charm = buff( Charm.class );
			if (charm != null){
				Char source = (Char)Actor.findById( charm.object );
				if (source != null && enemies.contains(source) && enemies.size() > 1){
					enemies.remove(source);
				}
			}

			//neutral characters in particular do not choose enemies.
			if (enemies.isEmpty()){
				return null;
			} else {
				//go after the closest potential enemy, preferring enemies that can be reached/attacked, and the hero if two are equidistant
				PathFinder.buildDistanceMap(pos, Dungeon.findPassable(this, Dungeon.level.passable, fieldOfView, true));
				Char closest = null;
				int closestDist = Integer.MAX_VALUE;

				for (Char curr : enemies){
					int currDist = Integer.MAX_VALUE;
					//we aren't trying to move into the target, just toward them
					for (int i : PathFinder.NEIGHBOURS8){
						if (PathFinder.distance[curr.pos+i] < currDist){
							currDist = PathFinder.distance[curr.pos+i];
						}
					}
					if (closest == null){
						closest = curr;
						closestDist = currDist;
					} else if (canAttack(closest) && !canAttack(curr)){
						continue;
					} else if ((canAttack(curr) && !canAttack(closest))
							|| (currDist < closestDist)){
						closest = curr;
					} else if ( curr == Dungeon.hero &&
							(currDist == closestDist) || (canAttack(curr) && canAttack(closest))){
						closest = curr;
					}
				}
				//if we were going to target the hero, but an afterimage exists, target that instead
				if (closest == hero){
					for (Char ch : enemies){
						if (ch instanceof Feint.AfterImage){
							closest = ch;
							break;
						}
					}
				}

				return closest;
			}

		} else
			return enemy;
	}

	@Override
	public void updateSpriteState() {
		super.updateSpriteState();
		if (hero.buff(TimekeepersHourglass.timeFreeze.class) != null
				|| hero.buff(Swiftthistle.TimeBubble.class) != null)
			sprite.add( CharSprite.State.PARALYSED );
	}

    @Override
	public boolean add( Buff buff ) {
		if (super.add( buff )) {
			if (buff instanceof Amok || buff instanceof AllyBuff) {
				state = HUNTING;
			} else if (buff instanceof Terror || buff instanceof Dread) {
				state = FLEEING;
			} else if (buff instanceof Sleep) {
				state = SLEEPING;
				postpone(Sleep.SWS);
			}
			return true;
		}
		return false;
	}

    @Override
	public boolean remove( Buff buff ) {
		if (super.remove( buff )) {
			if (state == FLEEING && ((buff instanceof Terror && buff(Dread.class) == null)
					|| (buff instanceof Dread && buff(Terror.class) == null))) {
				if (enemySeen) {
					sprite.showStatus(CharSprite.NEGATIVE, Messages.get(this, "rage"));
					state = HUNTING;
				} else {
					state = WANDERING;
				}
			}
			return true;
		}
		return false;
	}

    protected boolean canAttack( Char enemy ) {
		if (Dungeon.level.adjacent( pos, enemy.pos )){
			return true;
		}

		for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
			if (buff.canAttackWithExtraReach( enemy )){
				return true;
			}
		}
		return false;
	}

	public boolean canAttack( Char enemy,int d ) {
		if (Dungeon.level.adjacent( pos, enemy.pos )){
			return true;
		}

		for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
			if (buff.canAttackWithExtraReach( enemy )){
				return true;
			}
		}
		return false;
	}

	protected boolean getCloser( int target ) {

        if (rooted || target == pos) {
			return false;
		}

		int step = -1;

		if (Dungeon.level.adjacent( pos, target )) {

			path = null;

			if (cellIsPathable(target)) {
				step = target;
			}

		} else {

			boolean newPath = false;
			float longFactor = state == WANDERING ? 2f : 1.33f;
			//scrap the current path if it's empty, no longer connects to the current location
			//or if it's quite inefficient and checking again may result in a much better path
			//mobs are much more tolerant of inefficient paths if wandering
			if (path == null || path.isEmpty()
					|| !Dungeon.level.adjacent(pos, path.getFirst())
					|| path.size() > longFactor*Dungeon.level.distance(pos, target))
				newPath = true;
			else if (path.getLast() != target) {
				//if the new target is adjacent to the end of the path, adjust for that
				//rather than scrapping the whole path.
				if (Dungeon.level.adjacent(target, path.getLast())) {
					int last = path.removeLast();

					if (path.isEmpty()) {

						//shorten for a closer one
						if (Dungeon.level.adjacent(target, pos)) {
							path.add(target);
                            //extend the path for a further target
						} else {
							path.add(last);
							path.add(target);
						}

					} else {
						//if the new target is simply 1 earlier in the path shorten the path
						if (path.getLast() == target) {

                            //if the new target is closer/same, need to modify end of path
						} else if (Dungeon.level.adjacent(target, path.getLast())) {
							path.add(target);

                            //if the new target is further away, need to extend the path
						} else {
							path.add(last);
							path.add(target);
						}
					}

				} else {
					newPath = true;
				}

			}

			//checks if the next cell along the current path can be stepped into
			if (!newPath) {
				int nextCell = path.removeFirst();
				if (!cellIsPathable(nextCell)) {

					newPath = true;
					//If the next cell on the path can't be moved into, see if there is another cell that could replace it
					if (!path.isEmpty()) {
						for (int i : PathFinder.NEIGHBOURS8) {
							if (Dungeon.level.adjacent(pos, nextCell + i) && Dungeon.level.adjacent(nextCell + i, path.getFirst())) {
								if (cellIsPathable(nextCell+i)){
									path.addFirst(nextCell+i);
									newPath = false;
									break;
								}
							}
						}
					}
				} else {
					path.addFirst(nextCell);
				}
			}

			//generate a new path
			if (newPath) {
				//If we aren't hunting, always take a full path
				PathFinder.Path full = Dungeon.findPath(this, target, Dungeon.level.passable, fieldOfView, true);
				if (state != HUNTING){
					path = full;
				} else {
					//otherwise, check if other characters are forcing us to take a very slow route
					// and don't try to go around them yet in response, basically assume their blockage is temporary
					PathFinder.Path ignoreChars = Dungeon.findPath(this, target, Dungeon.level.passable, fieldOfView, false);
					if (ignoreChars != null && (full == null || full.size() > 2*ignoreChars.size())){
						//check if first cell of shorter path is valid. If it is, use new shorter path. Otherwise do nothing and wait.
						path = ignoreChars;
						if (!cellIsPathable(ignoreChars.getFirst())) {
							return false;
						}
					} else {
						path = full;
					}
				}
			}

			if (path != null) {
				step = path.removeFirst();
			} else {
				return false;
			}
		}
		if (step != -1) {
			move( step );
			return true;
		} else {
			return false;
		}
	}

    protected boolean getFurther( int target ) {
		if (rooted || target == pos) {
			return false;
		}

        int step = Dungeon.flee( this, target, Dungeon.level.passable, fieldOfView, true );
		if (step != -1) {
			move( step );
			return true;
		} else {
			return false;
		}
	}

	@Override
	public float speed() {
		return super.speed() * AscensionChallenge.enemySpeedModifier(this) * Roger.enemySlowFactor(this);
	}

	public final boolean surprisedBy( Char enemy ){
		return surprisedBy( enemy, true);
	}

	public boolean surprisedBy( Char enemy, boolean attacking ){

		int s = Dungeon.depth/5;
		PropBuff props = hero.buff(PropBuff.class);

		return enemy == hero && (enemy.invisible > 0 || !enemySeen || fieldOfView != null && fieldOfView.length == Dungeon.level.length() && !inFov(enemy)) && (!attacking || enemy.canSurpriseAttack()) ||props != null && props.timeG >= 13 - s;


	}

	public void aggro( Char ch ) {
		enemy = ch;
		if (state != PASSIVE){
			state = HUNTING;
		}
	}

	public void clearEnemy(){
		enemy = null;
		enemySeen = false;
		if (state == HUNTING) state = WANDERING;
	}

	/** 大同步线：把镜像怪物移出 Actor 调度（仍保留在 chars 中，可被选为目标）。 */
	public void mpRetireFromQueue() {
		spendConstant(100000f);
	}

	/** 大同步线：共享回合切换时给怪一个短暂延迟，等另一端冻结完成。 */
	public void mpPostpone(float time) {
		postpone(time);
	}

	/** 大同步线：移除镜像怪物，不发经验/掉落/统计。 */
	public void mpRemoveMirror() {
		super.destroy();
		if (Dungeon.level != null) {
			Dungeon.level.mobs.remove(this);
		}
		if (sprite != null) {
			sprite.killAndErase();
			sprite = null;
		}
	}

    public float attackDelay() {
		float delay = 1f;
		if ( buff(Adrenaline.class) != null) delay /= 1.5f;
		if(buff(ChampionEnemy.Sider.class) != null){
			delay = 4.0f;
		}

		if(Dungeon.isChallenged(CS)){
			if(properties.contains(Property.BOSS) || properties.contains(Property.MINIBOSS)){
				if(Statistics.gameNight){
					delay /= 1.25f;
				}
			}
		}

		//千军辟易：罗杰在场时，其敌人的攻击速度同样降低
		float rogerSlow = Roger.enemySlowFactor(this);
		if (rogerSlow < 1f) {
			delay /= rogerSlow;
		}

		return delay;
	}

	protected boolean doAttack( Char enemy ) {
		if (!mpMirror && !mpFrozen) {
			Mp.get().onHostMobAttack(this, enemy);
		}
        if (sprite != null && (sprite.visible
				|| (enemy.sprite != null && enemy.sprite.visible))) {
			sprite.attack( enemy.pos );
			return false;

        } else {
			attack( enemy );
			Invisibility.dispel(this);
			spend( attackDelay() );
			return true;
		}
	}

    @Override
	public void onAttackComplete() {
		attack( enemy );
		Invisibility.dispel(this);
		spend( attackDelay() );
		super.onAttackComplete();
	}

    @Override
	public int defenseSkill( Char enemy ) {
		if ( !surprisedBy(enemy)
				&& paralysed == 0
				&& !(alignment == Alignment.ALLY && enemy == hero)) {
			return this.defenseSkill;
		} else {
			return 0;
		}
	}

	public float lootChance(){
		float lootChance = this.lootChance;

		float dropBonus = RingOfWealth.dropChanceMultiplier( Dungeon.hero );

		Talent.BountyHunterTracker bhTracker = Dungeon.hero.buff(Talent.BountyHunterTracker.class);
		if (bhTracker != null){
			Preparation prep = Dungeon.hero.buff(Preparation.class);
			if (prep != null){
				// 2/4/8/16% per prep level, multiplied by talent points
				float bhBonus = 0.02f * (float)Math.pow(2, prep.attackLevel()-1);
				bhBonus *= Dungeon.hero.pointsInTalent(Talent.BOUNTY_HUNTER);
				dropBonus += bhBonus;
			}
		}

		dropBonus += ShardOfOblivion.lootChanceMultiplier()-1f;

		if(hero.belongings.getItem(BrokenBone.class)!=null) dropBonus *= 0.7f;
		return lootChance * dropBonus;
	}

    @Override
	public int defenseProc( Char enemy, int damage ) {

		if (enemy instanceof Hero
				&& ((Hero) enemy).belongings.attackingWeapon() instanceof MissileWeapon){
			Statistics.thrownAssists++;
			Badges.validateHuntressUnlock();
		}

        if (surprisedBy(enemy)) {
            Statistics.sneakAttacks++;
            Badges.validateRogueUnlock();
            //TODO this is somewhat messy, it would be nicer to not have to manually handle delays here
            // playing the strong hit sound might work best as another property of weapon?
            if (hero.belongings.attackingWeapon() instanceof SpiritBow.SpiritArrow
                    || hero.belongings.attackingWeapon() instanceof Dart) {
                Sample.INSTANCE.playDelayed(Assets.Sounds.HIT_STRONG, 0.125f);
            } else {
                Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
            }
            if (enemy.buff(Preparation.class) != null) {
                Wound.hit(this);
            } else {
                Surprise.hit(this);
            }

			int s = Dungeon.depth/5;
			PropBuff props = hero.buff(PropBuff.class);
			if(props != null){
				if(props.timeG >= 13 - s){
					props.timeG = 0;
				}
			}
		}

		//if attacked by something else than current target, and that thing is closer, switch targets
		if (this.enemy == null
				|| (enemy != this.enemy && (Dungeon.level.distance(pos, enemy.pos) < Dungeon.level.distance(pos, this.enemy.pos)))) {
			aggro(enemy);
			target = enemy.pos;
		}

		if (buff(SoulMark.class) != null) {
			int restoration = Math.min(damage, HP+shielding());

            //physical damage that doesn't come from the hero is less effective
			if (enemy != hero){
				restoration = Math.round(restoration * 0.4f* hero.pointsInTalent(Talent.SOUL_SIPHON)/3f);
			}
			if (restoration > 0) {
				float demonPlague = Talent.consumeDemonPlagueMultiplier(hero);
				// 本次物理伤害致死时，让死亡结算复用同一层倍率
				if (damage >= HP + shielding()) {demonPlagueDeathMultiplier = demonPlague;}
				Buff.affect(hero, Hunger.class).affectHunger(restoration* hero.pointsInTalent(Talent.SOUL_EATER)/3f* demonPlague);
				hero.heal((int) Math.ceil(restoration * 0.4f * demonPlague));
				hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
			}
		}

		return super.defenseProc(enemy, damage);
	}

    public boolean isTargeting( Char ch){
		return enemy == ch;
	}
	protected float lootChance = 0;
	//灵魂分食怨灵爪牙的友军伤害辅助方法
	private Char friendlyDamageSource(Object src) {
		Char source = null;

		if (src instanceof Char) {
			source = (Char) src;
		} else if (src instanceof Wand) {
			source = ((Wand) src).caster();
		}

		if (source == null
				|| source == hero
				|| source.alignment != Alignment.ALLY) {
			return null;
		}
		return source;
	}

	private void tryApplySoulSiphonMark(int damage, Char source) {
		if (hero == null
				|| hero.subClass != HeroSubClass.WARLOCK
				|| damage <= 0
				|| !isAlive()
				|| source == this
				|| source.alignment == alignment) {
			return;
		}
		int points = hero.pointsInTalent(Talent.SOUL_SIPHON);
		if (points <= 0) {
			return;
		}
		// +1：伤害值×0.33%
		// +2：伤害值×0.66%
		// +3：伤害值×1%
		float chance = Math.min(1f, damage * points / 300f);
		if (Random.Float() < chance) {SoulMark.prolong(this, SoulMark.class, SoulMark.DURATION);}
	}

	@Override
	public void damage(int dmg, Object src, DamageType type) {

		// 共享模式下即使本地所有权状态还没更新，也把该怪按镜像处理，避免
		// 本地扣血而房主世界没有同步。
		if (!mpMirror && Mp.get().shouldFreezeGuestLocalMob(this)) {
			mpMirror = true;
			mpRetireFromQueue();
		}
		if (mpMirror && Mp.get().onMirrorMobDamaged(this, dmg, src, type)) {
			return;
		}
		if (mpFrozen && Mp.get().onFrozenMobDamaged(this, dmg, src, type)) {
			return;
		}

		if(this.buff(ChampionEnemy.AntiMagic.class) != null && type == DamageType.MAGIC && !(src instanceof WandOfDisintegration)){
			dmg *= 0.5f;
		}

		ChampionHero.Element doubleBuff = hero.buff(ChampionHero.Element.class);
		if (doubleBuff != null) {
			boolean isMagicDamage = type == DamageType.MAGIC || type == DamageType.Element;
			Class<?> srcCls = src.getClass();
			for (Class<?> magicCls : AntiMagic.RESISTS) {
				if (magicCls.isAssignableFrom(srcCls)) {
					isMagicDamage = true;
					break;
				}
			}
			if (isMagicDamage) {
				dmg *= 2;
			}
		}

		ScrollOfSoul.UpgradeSoul upgradeSoul = hero.buff(ScrollOfSoul.UpgradeSoul.class);
		if(upgradeSoul != null){
			float atkMul = 1f + upgradeSoul.attackDamageMulti / 100f;
			atkMul = Math.min(1.9f, atkMul);
			dmg *= atkMul;
		}

		Char friendlySource = friendlyDamageSource(src);
		if (friendlySource != null
				&& friendlySource != this
				&& friendlySource.alignment != alignment) {
			int minionPoints = hero.pointsInTalent(Talent.NECROMANCERS_MINIONS);
			if (minionPoints > 0) {dmg = Math.round(dmg * (1f + 0.2f * minionPoints));}
			tryApplySoulSiphonMark(dmg, friendlySource);
		}

		if (state == SLEEPING) {
			state = WANDERING;
		}

		LockedFloor lock = hero.buff(LockedFloor.class);
		if (lock != null){
			if(isOldDay){
				lock.addTime(dmg*0.5f);
			}
		}

		if (state != HUNTING && !(src instanceof Corruption)) {
			alerted = true;
		}

		if(this.buff(ChampionEnemy.DelayMob.class) != null && dmg> 0 && HP<HT/2){
			Viscosity.DeferedDamage deferred = Buff.affect( this, Viscosity.DeferedDamage.class );
			deferred.prolong( dmg/6 );
		}
		//魔幻的魔法加成
		RedBloodMoon.MagicForm magicForm =
				hero.buff(RedBloodMoon.MagicForm.class);
		// DamageType.MAGIC 或直接来自法杖的伤害都视为英雄直接法术伤害。
		boolean directSpellDamage = type == DamageType.MAGIC || src instanceof Wand;
		if (directSpellDamage && magicForm != null) {
			Hero sourceHero = DamageContext.sourceHero();
			if (sourceHero == null) {
				sourceHero = Talent.phantomFlashDamageSource(src);
			}
			if (sourceHero == hero) {
				dmg += Random.NormalIntRange(
						magicForm.minMagicBonus(),
						magicForm.maxMagicBonus()
				);
			}
		}

        int hpBefore = HP;
        super.damage( dmg, src , type);
        // 只有实际掉血才记账，避免 0 伤害/免疫攻击抢走击杀与助攻归属。
        if (HP < hpBefore) {
            if (src instanceof GuestHeroProxy || src instanceof Hero) {
                Mp.get().onPartyAttackedMob(this, src);
            }
            if (src instanceof GuestHeroProxy) {
                int pid = Mp.get().proxyPeerId((GuestHeroProxy) src);
                if (pid > 0) {
                    mpKillerPeerId = pid;
                    mpExpPeers.add(pid);
                }
            } else if (src instanceof Hero) {
                mpKillerPeerId = 0;
                mpHostHeroDamaged = true;
            }
        }
	}

	//how many mobs this one should count as when determining spawning totals
	public float spawningWeight(){
		return 1;
	}

    @Override
	public void destroy() {

		// 镜像移除不能走 Mob.destroy：那会给本机英雄加经验/掉落。
		if (mpMirror) {
			Mp.get().onMirrorMobDestroyed(this);
			return;
		}
		if (mpFrozen) {
			Mp.get().onFrozenMobDestroyed(this);
			return;
		}
		Mp.get().onHostMobDestroyed(this);
		if (mpOwner > 0 && mpOwner == Mp.get().myIdValue()) {
			Mp.get().onLocalOwnedMobDestroyed(this);
		}

        super.destroy();

        Dungeon.level.mobs.remove( this );

		if (hero.buff(MindVision.class) != null){
			Dungeon.observe();
			GameScene.updateFog(pos, 2);
		}

		// 联机：按击杀/助攻/旁观分账。先算本机英雄份额，再给访客发各自的份额。
		float hostExpMult = 1f;
		if (alignment == Alignment.ENEMY && !suppressDeathRewards) {
			hostExpMult = Mp.get().hostMobExpMultiplier(this);
			Mp.get().awardGuestMobExp(this);
		}

		if (hero.isAlive()) {

            if (alignment == Alignment.ENEMY) {
				Statistics.enemiesSlain++;
				Badges.validateMonstersSlain();

				ScrollOfSoul.UpgradeSoul upgradeSoul = hero.buff(ScrollOfSoul.UpgradeSoul.class);
				if(upgradeSoul != null){
					upgradeSoul.shieldDamageMulti += 2;
					upgradeSoul.attackDamageMulti += 2;
				}

				Statistics.qualifiedForNoKilling = false;
				Bestiary.setSeen(getClass());
				Bestiary.countEncounter(getClass());

				AscensionChallenge.processEnemyKill(this);

				if (!suppressDeathRewards) {
					int exp = hero.lvl <= maxLvl ? EXP : 0;

					//during ascent, under-levelled enemies grant 10 xp each until level 30
					// after this enemy kills which reduce the amulet curse still grant 10 effective xp
					// for the purposes of on-exp effects, see AscensionChallenge.processEnemyKill
					if (hero.buff(AscensionChallenge.class) != null &&
							exp == 0 && maxLvl > 0 && EXP > 0 && hero.lvl < Hero.MAX_LEVEL){
						exp = Math.round(10 * spawningWeight());
					}

					// 多人分账：击杀 1.0 / 助攻 0.8 / 旁观 0.5；Boss 全队满额。
					exp = Math.round(exp * hostExpMult);
					if (exp > 0) {
						hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "exp", exp));
						grantedExpOnDeath = true;
					}
					hero.earnExp(exp, getClass());

					if (hostExpMult > 0 && hero.subClass == HeroSubClass.MONK) {
						Buff.affect(hero, MonkEnergy.class).gainEnergy(this);
					}
				}
			}
		}
	}

    @Override
	public void die( Object cause ) {
		if (!mpMirror && Mp.get().shouldFreezeGuestLocalMob(this)) {
			mpMirror = true;
			mpRetireFromQueue();
		}
		if (mpMirror && Mp.get().onMirrorMobDied(this, cause)) {
			return;
		}
		if (mpFrozen && Mp.get().onFrozenMobDied(this, cause)) {
			return;
		}
		discovered = true;
		// 片影惊鸿的击杀登记
		// 不限击杀方式的全伤害增益
		// 不限敌人/友军：只要是英雄造成的最后一击，就叠加增伤。
		Hero phantomKiller = lastDamageSourceHero();

		if (phantomKiller != null) {
			Talent.onPhantomFlashKill(phantomKiller);
		}
		DemonicWillTracker.trySpreadFrom(this);
		// 在super.die()前读取，此时伏击状态和本次伤害的溢出值仍然有效。
		if (alignment == Alignment.ENEMY && !suppressDeathRewards) {
			Talent.onAmbushKill(
					Dungeon.hero,
					this,
					lastDamageOverkill()
			);

			if (lastDamageSourceHero() == Dungeon.hero) {
				Item.LengedsItem legendWeapon =
						LegendWeapon.weaponForLegendaryKill(cause);

				if (legendWeapon != null) {
					SPDSettings.addLegendaryWeaponKill(legendWeapon.getClass());
				}
			}
		}

		if (cause == Chasm.class) {
			//50% chance to round up, 50% to round down
			if (EXP % 2 == 1) EXP += Random.Int(2);
			EXP /= 2;
		}

		// 死亡晶塔光环：9x9范围内的亡灵死亡时，永久削减晶塔自身 0~5 防御
		if (properties.contains(Property.NECRO) || properties.contains(Property.UNDEAD)) {
			for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (mob instanceof DeadTowerRoom.DeadTower && mob.isAlive()) {
					DeadTowerRoom.DeadTower tower = (DeadTowerRoom.DeadTower) mob;
					if (Dungeon.level.distance(this.pos, tower.pos) <= 4) {
						tower.getDamageDroll(Random.NormalIntRange(0, 5));
					}
				}
			}
		}

		if (Dungeon.level.feeling == Level.Feeling.SKYCITY && alignment == Alignment.ENEMY && !suppressDeathRewards) {
			rollToDropLoot();
		} else if (alignment == Alignment.ENEMY && !suppressDeathRewards) {
			rollToDropLoot();

			if (phantomKiller != null) {
				Talent.onManaRecycleKill(phantomKiller);
			}

			if (cause == hero) {
				//New 钢铁意志
				if (hero.hasTalent(Talent.IRON_WILL)) {
					Buff.affect(hero, Barrier.class).setShield(1 + hero.pointsInTalent(Talent.IRON_WILL));
				}
			}
			// 片影惊鸿的击杀登记
			// 限近战或投掷武器击杀的限制的增益
			// 近战攻击的伤害来源通常记录为英雄，因此需要同时检查当前动作和攻击武器；
			// *投掷过程中，thrownWeapon会暂时保存正在使用的投掷武器。
			boolean meleeOrThrownWeaponKill =
					cause instanceof MeleeWeapon
							|| cause instanceof MissileWeapon
							|| Dungeon.hero.belongings.thrownWeapon instanceof MissileWeapon
							|| (Dungeon.hero.curAction instanceof HeroAction.Attack
							&& Dungeon.hero.belongings.attackingWeapon()
							instanceof MeleeWeapon);

			if (meleeOrThrownWeaponKill) {
				Talent.onEnemyKilledByHero(Dungeon.hero);
			}

			// 手起刀落只作用于近战/物理武器击杀：投掷武器击杀不触发（投掷流程里还有回收逻辑）
			boolean thrownWeaponKill = cause instanceof MissileWeapon
					|| Dungeon.hero.belongings.thrownWeapon instanceof MissileWeapon;
			if (cause == Dungeon.hero || cause instanceof Weapon || cause instanceof Weapon.Enchantment) {
				if (!thrownWeaponKill
						&& Dungeon.hero.hasTalent(Talent.LETHAL_MOMENTUM)
						&& Random.Float() < 0.34f + 0.33f * Dungeon.hero.pointsInTalent(Talent.LETHAL_MOMENTUM)) {
					Buff.affect(Dungeon.hero, Talent.LethalMomentumTracker.class, 0f);
				}
				if (Dungeon.hero.heroClass != HeroClass.DUELIST
						&& Dungeon.hero.hasTalent(Talent.LETHAL_HASTE)
						&& Dungeon.hero.buff(Talent.LethalHasteCooldown.class) == null) {
					Buff.affect(Dungeon.hero, Talent.LethalHasteCooldown.class, 100f);
					Buff.affect(Dungeon.hero, GreaterHaste.class).set(2 + 2 * Dungeon.hero.pointsInTalent(Talent.LETHAL_HASTE));
				}
			}

		}

		if (hero.isAlive() && !Dungeon.level.heroFOV[pos]) {
			GLog.i(Messages.get(this, "died"));
		}

		boolean soulMarked = buff(SoulMark.class) != null;

		super.die(cause);

		int wraithPoints = hero.pointsInTalent(Talent.NECROMANCERS_MINIONS);
		if (!(this instanceof Wraith)
				&& soulMarked
				&& wraithPoints > 0) {
			float demonPlague = resolveDemonPlagueDeathMultiplier();
			float wraithChance = Math.min(1f, 0.4f * wraithPoints / 3f * demonPlague);
			if (Random.Float() < wraithChance) {
				int wraithCount = Talent.demonPlagueEffectCount(demonPlague);
				for (int i = 0; i < wraithCount; i++) {
					Wraith w = Wraith.spawnAt(pos, Wraith.class);
					if (w != null) {
						Buff.affect(w, Corruption.class);
						if (Dungeon.level.heroFOV[pos]) {
						    CellEmitter.get(pos).burst(ShadowParticle.CURSE, 6);
							Sample.INSTANCE.play(Assets.Sounds.CURSED
							);
						}
					}
				}
			}
		}

		if (soulMarked) {
		    Talent.onDemonPlagueMarkedDeath(hero, pos);
		}
	}

	public void rollToDropLoot(){

		if (suppressDeathRewards) {
			return;
		}

		if (lanterfireactive && hero.lanterfire <= 25) {
			return;
		}

		if (Dungeon.hero.lvl > maxLvl + 2) {
			return;
		}

		MasterThievesArmband.StolenTracker stolen = buff(MasterThievesArmband.StolenTracker.class);
		if (stolen == null || !stolen.itemWasStolen()) {
			if (Random.Float() < lootChance()) {
				Item loot = createLoot();
				if (loot != null) {
					if (Dungeon.branch == 0){
						Dungeon.level.drop(loot, pos).sprite.drop();
					} else if(Dungeon.level.map[pos] == Terrain.CHASM) {
						Dungeon.level.drop(loot, level.entrance()).sprite.drop();
					} else {
						Dungeon.level.drop(loot, pos).sprite.drop();
					}
				}
			}
		}

        //ring of wealth logic
		if (Ring.getBuffedBonus(hero, RingOfWealth.Wealth.class) > 0) {
			int rolls = 1;
			if (properties.contains(Property.BOSS)) rolls = 15;
			else if (properties.contains(Property.MINIBOSS)) rolls = 5;
			ArrayList<Item> bonus = RingOfWealth.tryForBonusDrop(hero, rolls);
			if (bonus != null && !bonus.isEmpty()) {
				for (Item b : bonus) Dungeon.level.drop(b, pos).sprite.drop();
				RingOfWealth.showFlareForBonusDrop(sprite);
			}
		}

		//GoodLuck Buff
		if(hero.buff(GoodLuck.class)!=null){
			int rolls = 1;
			ArrayList<Item> bonus = RingOfWealth.tryForBonusDropLimit(hero, rolls);
			if (bonus != null && !bonus.isEmpty()) {
				for (Item b : bonus) Dungeon.level.drop(b, pos).sprite.drop();
				RingOfWealth.showFlareForBonusDrop(sprite);
			}
		}

        //lucky enchant logic
		if (buff(Lucky.LuckProc.class) != null){
			Dungeon.level.drop(buff(Lucky.LuckProc.class).genLoot(), pos).sprite.drop();
			Lucky.showFlare(sprite);
		}

		//soul eater talent
		int soulEaterPoints = hero.pointsInTalent(Talent.SOUL_EATER);
		if (buff(SoulMark.class) != null && soulEaterPoints > 0) {
			float demonPlague = resolveDemonPlagueDeathMultiplier();
			float foodChance = Math.min(1f, 0.1f * soulEaterPoints * demonPlague);
			if (Random.Float() < foodChance) {
				int foodCount = Talent.demonPlagueEffectCount(demonPlague);
				for (int i = 0; i < foodCount; i++) {Talent.onFoodEaten(hero, 0, null);
				}
			}
		}

	}


	public String encodeWithLineBreak(String text) {
		byte[] bytes = text.getBytes();
		byte[] encodedBytes = Base64.encodeBytes(bytes).getBytes();

		StringBuilder sb = new StringBuilder();
		int index = 0;
		while (index < encodedBytes.length) {
			sb.append(new String(encodedBytes, index, Math.min(32, encodedBytes.length - index)));
			sb.append("\n");
			index += 32;
		}

		return sb.toString();
	}

	public String name(){
		if(isOldDay){
			return Messages.get(Mob.class, "name_old");
		}
		return Messages.get(this, "name");
	}

	public String info(){
		String desc = description();

		if(isOldDay){
			return Messages.get(Mob.class, "desc_old");
		}

		for (Buff b : buffs(ChampionEnemy.class)){
			desc += "\n\n_" + Messages.titleCase(b.name()) + "_\n" + b.desc();
		}

		return desc;
	}

    @SuppressWarnings("unchecked")
	public Item createLoot() {
		Item item;
		if (loot instanceof Generator.Category) {

			item = Generator.randomUsingDefaults( (Generator.Category)loot );

		} else if (loot instanceof Class<?>) {

			if (ExoticPotion.regToExo.containsKey(loot)){
				if (Random.Float() < ExoticCrystals.consumableExoticChance()){
					return Generator.random(ExoticPotion.regToExo.get(loot));
				}
			} else if (ExoticScroll.regToExo.containsKey(loot)){
				if (Random.Float() < ExoticCrystals.consumableExoticChance()){
					return Generator.random(ExoticScroll.regToExo.get(loot));
				}
			}
			item = Generator.random( (Class<? extends Item>)loot );

		} else {

			item = (Item)loot;

		}
		return item;
	}

    public boolean reset() {
		return false;
	}

	//some mobs have an associated landmark entry, which is added when the hero sees them
	//mobs may also remove this landmark in some cases, such as when a quest is complete or they die
	public Notes.Landmark landmark(){
		return null;
	}

	public interface AiState {
		boolean act( boolean enemyInFOV, boolean justAlerted );
	}

	public interface NoMobSpawn {}

	protected class Sleeping implements AiState {

		public static final String TAG	= "SLEEPING";

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {

			//debuffs cause mobs to wake as well
			for (Buff b : buffs()){
				if (b.type == Buff.buffType.NEGATIVE){
					awaken(enemyInFOV);
					if (state == SLEEPING){
						spend(TICK); //wait if we can't wake up for some reason
					}
					return true;
				}
			}

			//can be awoken by the least stealthy hostile present, not necessarily just our target
			if (enemyInFOV || (enemy != null && enemy.invisible > 0)) {

				float closestHostileDist = Float.POSITIVE_INFINITY;

				for (Char ch : Actor.chars()){
					if (inFov(ch) && ch.invisible == 0 && ch.alignment != alignment && ch.alignment != Alignment.NEUTRAL){
						float chDist = ch.stealth() + distance(ch);
						//flying characters are naturally stealthy
						if (ch.flying && distance(ch) >= 2){
							chDist = Float.POSITIVE_INFINITY;
						}
						if (chDist < closestHostileDist){
							closestHostileDist = chDist;
						}
					}
				}

				if (Random.Float( closestHostileDist ) < 1) {
					awaken(enemyInFOV);
					if (state == SLEEPING){
						spend(TICK); //wait if we can't wake up for some reason
					}
					return true;
				}

			}

			enemySeen = false;
			spend( TICK );

			return true;
		}

		protected void awaken( boolean enemyInFOV ){
			if (enemyInFOV) {
				enemySeen = true;
				notice();
				state = HUNTING;
				target = enemy.pos;
			} else {
				notice();
				state = WANDERING;
				target = Dungeon.level.randomDestination( Mob.this );
			}

			if (alignment == Alignment.ENEMY && Dungeon.isChallenged(Challenges.SWARM_INTELLIGENCE)) {
				for (Mob mob : Dungeon.level.mobs) {
					if (mob.paralysed <= 0
							&& Dungeon.level.distance(pos, mob.pos) <= 8
							&& mob.state != mob.HUNTING) {
						mob.beckon(target);
					}
				}
			}
			spend(TIME_TO_WAKE_UP);
		}
	}

    public void beckon( int cell ) {
        notice();
        if (state != HUNTING && state != FLEEING) {
			state = WANDERING;
		}
		target = cell;
	}

    public String description() {
		return Messages.get(this, "desc");
	}

    public void notice() {
		sprite.showAlert();
	}

	protected class Passive implements AiState {

		public static final String TAG	= "PASSIVE";

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			enemySeen = enemyInFOV;
			spend( TICK );
			return true;
		}
	}

    public void yell( String str ) {
		GLog.newLine();
		GLog.n( "%s: \"%s\" ", Messages.titleCase(name()), str );
	}

	public static void holdAllies( Level level ){
		holdAllies(level, hero.pos);
	}

	protected class Wandering implements AiState {

		public static final String TAG	= "WANDERING";


		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			if (enemyInFOV && (justAlerted || Random.Float( distance( enemy ) / 2f + enemy.stealth() ) < 1)) {

				return noticeEnemy();

			} else {

				return continueWandering();

			}
		}

		protected boolean noticeEnemy(){
			enemySeen = true;

			notice();
			alerted = true;
			state = HUNTING;
			target = enemy.pos;

			if (Dungeon.isChallenged( Challenges.SWARM_INTELLIGENCE )) {
				for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (Dungeon.level.distance(pos, mob.pos) <= 8 && mob.state != mob.HUNTING) {
						mob.beckon( target );
					}
				}
			}

			return true;
		}

		protected boolean continueWandering(){
			enemySeen = false;

			int oldPos = pos;
			// 添加target有效性检查
			if (target != -1 && target < Dungeon.level.length() &&
					getCloser(target)) {
				spend(1 / speed());
				return moveSprite(oldPos, pos);
			} else {
				target = Dungeon.level.randomDestination(Mob.this);
				// 添加target边界检查
				if (target != -1 && target < Dungeon.level.length()) {
					spend(TICK);
				} else {
					// 如果目标位置无效，花费时间但不移动
					spend(TICK);
					return true;
				}
			}

			return true;
		}

		protected int randomDestination() {
			// 确保返回的目标位置在有效范围内
			int dest = Dungeon.level.randomDestination(Mob.this);
			return (dest != -1 && dest < Dungeon.level.length()) ? dest : pos;
		}
	}



	public static void restoreAllies( Level level, int pos ){
		restoreAllies(level, pos, -1);
	}

	protected class Hunting implements AiState {

		public static final String TAG	= "HUNTING";

		//prevents rare infinite loop cases
		private boolean recursing = false;

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			enemySeen = enemyInFOV;
			if (enemyInFOV && !isCharmedBy( enemy ) && canAttack( enemy )) {

				target = enemy.pos;
				return doAttack( enemy );

			} else {

				if (enemyInFOV) {
					target = enemy.pos;
				} else if (enemy == null) {
					sprite.showLost();
					state = WANDERING;
					target = Dungeon.level.randomDestination( Mob.this );
					spend( TICK );
					return true;
				}

                int oldPos = pos;
				if (target != -1 && getCloser( target )) {

                    spend( 1 / speed() );
					return moveSprite( oldPos,  pos );

				} else {

					//if moving towards an enemy isn't possible, try to switch targets to another enemy that is closer
					//unless we have already done that and still can't move toward them, then move on.
					if (!recursing) {
						Char oldEnemy = enemy;
						enemy = null;
						enemy = chooseEnemy();
						if (enemy != null && enemy != oldEnemy) {
							recursing = true;
							boolean result = act(enemyInFOV, justAlerted);
							recursing = false;
							return result;
						}
					}

					spend( TICK );
					if (!enemyInFOV) {
						sprite.showLost();
						state = WANDERING;
						target = Dungeon.level.randomDestination( Mob.this );
					}
					return true;
				}
			}
		}
	}

	protected class Fleeing implements AiState {

		public static final String TAG	= "FLEEING";

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			enemySeen = enemyInFOV;
			//triggers escape logic when 0-dist rolls a 6 or greater.
			if (enemy == null || !enemyInFOV && 1 + Random.Int(Dungeon.level.distance(pos, target)) >= 6) {
                escaped();
                if (state != FLEEING) {
                    spend(TICK);
                    return true;
                }

                //if enemy isn't in FOV, keep running from their previous position.
            } else if (enemyInFOV) {
				target = enemy.pos;
			}

			int oldPos = pos;
			if (target != -1 && getFurther( target )) {

				spend( 1 / speed() );
				return moveSprite( oldPos, pos );

			} else {

				spend( TICK );
				nowhereToRun();

				return true;
			}
		}

		protected void escaped(){
			//does nothing by default, some enemies have special logic for this
		}

		//enemies will turn and fight if they have nowhere to run and aren't affect by terror
		protected void nowhereToRun() {
			if (buff( Terror.class ) == null && buff( Dread.class ) == null) {
				if (enemySeen) {
					sprite.showStatus(CharSprite.NEGATIVE, Messages.get(Mob.class, "rage"));
					state = HUNTING;
				} else {
					state = WANDERING;
				}
			}
		}
	}


	//MLPD
	//Boss Rush 掉落规则
	public void GetBossLoot(int pos){
		int flakes = Random.chances(new float[]{0, 0, 6, 3, 1});
		for (int i = 0; i < flakes; i++){
			int dropPos = pos;
			int attempts = 0;

			// 尝试找到合适的位置
			while(attempts < 20) {
				int ofs = PathFinder.NEIGHBOURS8[Random.Int(8)];
				int tryPos = pos + ofs;

				if(Dungeon.level.passable[tryPos] && Actor.findChar(tryPos) == null) {
					dropPos = tryPos;
					break;
				}
				attempts++;
			}

			// 如果没找到合适位置，使用英雄位置
			if(attempts >= 20) {
				dropPos = Dungeon.hero.pos;
			}

			// 掉落物品
			switch (Random.Int(5)) {
				case 0:
					Dungeon.level.drop( Generator.random(Generator.Category.POTION), dropPos );
					break;
				case 1:
					Dungeon.level.drop( Generator.randomMissile(), dropPos );
					break;
				case 2:
					Dungeon.level.drop( Generator.randomArmor(), dropPos );
					break;
				case 3:
					Dungeon.level.drop( Generator.randomWeapon(), dropPos );
					break;
				case 4:
					Dungeon.level.drop( Generator.random(Generator.Category.RING), dropPos );
					break;
			}
		}

		// 基础物品直接放到英雄位置
		Dungeon.level.drop( new Food(), Dungeon.hero.pos ).sprite.drop();
		Dungeon.level.drop( new PotionOfExperience(), Dungeon.hero.pos ).sprite.drop();
	}


//	@Override
//	/**
//	 * 移动方法
//	 *
//	 * @param step 移动的步数
//	 */
//	public void move(int step) {
//		//npcs永远不会死！
//		if(!(this instanceof NPC) && Dungeon.isChallenged(WARLING)){
//			//部分属性生物不需要植物
//			if(!properties.contains(Property.INORGANIC) || !properties.contains(Property.IMMOVABLE)){
//				//检查布尔值和增益，因为每次对每个怪物调用的CP最少 且眩晕 飞行不会生效
//				if(!flying && buff( Vertigo.class ) == null){
//					//只有当HP达到50%或更低时才寻求踩在植物上
//					if(HP <= HT / 2){
//						//检查所有周围的瓷砖
//						for(int p : PathFinder.NEIGHBOURS8){
//							if(Dungeon.level.plants.get(pos+p) != null){
//								if(!isStupid){
//									//如果怪物很聪明，它只会寻找其.class中指定的有益植物
//									if(beneficialPlants.contains(Dungeon.level.plants.get(pos+p).getClass())){
//										//这个变量使得一切更容易输入
//										int newPos = pos+p;
//										//不能让两个怪物同时去同一个植物
//										if(Actor.findChar(newPos) == null){
//											triggerPlant(newPos);
//											return;
//										}
//									}
//									//只有在飞行怪物以某种方式失去了飞行状态时，才会发生这种情况，在这种情况下，我们假设它没有在地面上进化，也不知道什么是植物。
//									if(beneficialPlants.isEmpty()){
//										//这个变量使得一切更容易输入
//										int newPos = pos+p;
//										//不能让两个怪物同时去同一个植物
//										if(Actor.findChar(newPos) == null){
//											triggerPlant(newPos);
//											return;
//										} else {
//											super.move(step);
//										}
//									}
//								} else {
//									//如果怪物很笨，它会走进任何植物
//									//这个变量使得一切更容易输入
//									int newPos = pos+p;
//									//不能让两个怪物同时去同一个植物
//									if(Actor.findChar(newPos) == null){
//										triggerPlant(newPos);
//										return;
//									} else {
//										super.move(step);
//									}
//								}
//							}
//						}
//					}
//				}
//			}
//		}
//		super.move(step);
//	}

	private void triggerPlant(int newPos){
		//当位于水瓦片上时
		if(Dungeon.level.map[newPos] == Terrain.WATER){
			//将位置设置为新位置，更新瓦片并触发植物，然后从此方法返回，跳过最后的正常移动
			pos = newPos;
			Level.set(newPos, Terrain.WATER);
			GameScene.updateMap(newPos);
			Dungeon.level.plants.get(newPos).trigger();
		}
		//当位于其他瓦片上时
		if(Dungeon.level.map[newPos] == Terrain.GRASS){
			//将位置设置为新位置，更新瓦片并触发植物，然后从此方法返回，跳过最后的正常移动
			pos = newPos;
			Level.set(newPos, Terrain.WATER);
			GameScene.updateMap(newPos);
			Dungeon.level.plants.get(newPos).trigger();
		}
	}

	private float demonPlagueDeathMultiplier = -1f;

	private float resolveDemonPlagueDeathMultiplier() {
		if (demonPlagueDeathMultiplier < 0f) {
			demonPlagueDeathMultiplier = buff(SoulMark.class) != null
					? Talent.consumeDemonPlagueMultiplier(hero)
					: 1f;
		}

		return demonPlagueDeathMultiplier;
	}

}
