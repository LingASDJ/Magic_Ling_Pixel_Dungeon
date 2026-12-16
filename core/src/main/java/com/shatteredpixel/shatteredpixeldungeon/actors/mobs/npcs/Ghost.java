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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FetidRat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollTrickster;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GreatCrab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LamellarArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.MailArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ScaleArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ElectricalSmoke;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SmallRation;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ParchmentScrap;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.BossRushItemLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GhostSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndSadGhost;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

public class Ghost extends NPC {

	{
		spriteClass = GhostSprite.class;

		flying = true;

		WANDERING = new Wandering();
		state = WANDERING;

		//not actually large of course, but this makes the ghost stick to the exit room
		properties.add(Property.LARGE);
	}

	protected class Wandering extends Mob.Wandering{
		@Override
		protected int randomDestination() {
			int pos = super.randomDestination();
			//cannot wander onto heaps or the level exit
			if (Dungeon.level.heaps.get(pos) != null || pos == Dungeon.level.exit()){
				return -1;
			}
			return pos;
		}
	}

	@Override
	public Notes.Landmark landmark() {
		return Notes.Landmark.GHOST;
	}


	@Override
	protected boolean act() {
		if (Dungeon.hero.buff(AscensionChallenge.class) != null){
			die(null);
			Notes.remove( landmark() );
			return true;
		}
		return super.act();
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}

	@Override
	public float speed() {
		return Quest.processed() ? 2f : 0.5f;
	}

	@Override
	protected Char chooseEnemy() {
		return null;
	}

	@Override
	public void damage(int dmg, Object src, DamageType type) {
	}

	@Override
	public boolean add(Buff buff ) {
		return false;
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public boolean interact(Char c) {
		sprite.turnTo( pos, c.pos );

		Sample.INSTANCE.play( Assets.Sounds.GHOST );

		if (c != Dungeon.hero){
			return super.interact(c);
		}

		if (Quest.given) {
			if (Quest.weapon != null) {
				if (Quest.processed) {
					Game.runOnRenderThread(() -> GameScene.show(new WndSadGhost(Ghost.this, Quest.type)));
				} else {
					Game.runOnRenderThread(() -> {
                        switch (Quest.type) {
                            case 1:
                            default:
                                GameScene.show(new WndQuest(Ghost.this, Messages.get(Ghost.this, "rat_2")));
                                break;
                            case 2:
                                GameScene.show(new WndQuest(Ghost.this, Messages.get(Ghost.this, "gnoll_2")));
                                break;
                            case 3:
                                GameScene.show(new WndQuest(Ghost.this, Messages.get(Ghost.this, "crab_2")));
                                break;
                        }
                    });

				}
			}
		} else {
			final String txt_quest;
			switch (Quest.type){
				case 2:
					txt_quest = Messages.get(this, "gnoll_1", Messages.titleCase(Dungeon.hero.name())); break;
				case 3:
					txt_quest = Messages.get(this, "crab_1", Messages.titleCase(Dungeon.hero.name())); break;
				case 1: default:
					txt_quest = Messages.get(this, "rat_1", Messages.titleCase(Dungeon.hero.name())); break;
			}

			if(Dungeon.hero.buff(ElectricalSmoke.SmokingAlloy.class)!=null) GLog.i(Messages.get(ElectricalSmoke.class,"conversation_ghost"));

			// 联机非权威端：请求房主/楼层主控在权威世界生成任务小 Boss，
			// 结果通过 GHOST_EVENT 同步，所有人共享同一个任务状态。
			if (com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get().isCoopMode()
					&& !com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get().isLocalAuthorityForGhost()) {
				com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get().requestGhostQuestSpawn();
				final Ghost self = this;
				Game.runOnRenderThread(new Callback() {
					@Override
					public void call() {
						GameScene.show( new WndQuest( self, txt_quest ));
					}
				});
				return true;
			}

			if (spawnQuestBossForAuthority(this)) {
				Game.runOnRenderThread(new Callback() {
					@Override
					public void call() {
						GameScene.show( new WndQuest( Ghost.this, txt_quest ));
					}
				});
			}

		}

		return true;
	}

	/** 联机：权威端（房主/楼层主控）本地 Ghost 处生成任务小 Boss 并置 given，然后同步任务状态。 */
	public static boolean spawnQuestBossForAuthority(Ghost ghost) {
		if (Quest.given || ghost == null || Dungeon.level == null) return false;
		Mob questBoss;
		switch (Quest.type){
			case 2: questBoss = new GnollTrickster(); break;
			case 3: questBoss = new GreatCrab(); break;
			case 1: default: questBoss = new FetidRat(); break;
		}
		questBoss.notice();
		questBoss.pos = Dungeon.level.randomRespawnCell(ghost);
		if (questBoss.pos == -1) return false;
		GameScene.add(questBoss);
		Quest.given = true;
		com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get().onGhostQuestChanged();
		return true;
	}

	public static class Quest {

		private static boolean spawned;

		private static int type;

		private static boolean given;
		private static boolean processed;

		public static int depth;

		public static Weapon weapon;
		public static Food food;
		public static Armor armor;
		public static Weapon.Enchantment enchant;
		public static Armor.Glyph glyph;

		public static boolean active(){
			return spawned && given && !processed && depth == Dungeon.depth;
		}

		public static void reset() {
			spawned = false;
			food = null;
			weapon = null;
			armor = null;
			enchant = null;
			glyph = null;
		}

		private static final String NODE		= "sadGhost";

		private static final String SPAWNED		= "spawned";
		private static final String TYPE        = "type";
		private static final String GIVEN		= "given";
		private static final String PROCESSED	= "processed";
		private static final String DEPTH		= "depth";
		private static final String WEAPON		= "weapon";

		private static final String FOOD		= "food";
		private static final String ARMOR		= "armor";
		private static final String ENCHANT		= "enchant";
		private static final String GLYPH		= "glyph";

		public static void storeInBundle( Bundle bundle ) {

			Bundle node = new Bundle();

			node.put( SPAWNED, spawned );

			if (spawned) {

				node.put( TYPE, type );

				node.put( GIVEN, given );
				node.put( DEPTH, depth );
				node.put( PROCESSED, processed );

				node.put( WEAPON, weapon );
				node.put( FOOD, food );
				node.put( ARMOR, armor );

				if (enchant != null) {
					node.put(ENCHANT, enchant);
					node.put(GLYPH, glyph);
				}
			}

			bundle.put( NODE, node );
		}

		public static void restoreFromBundle( Bundle bundle ) {

			Bundle node = bundle.getBundle( NODE );

			if (!node.isNull() && (spawned = node.getBoolean( SPAWNED ))) {

				type = node.getInt(TYPE);
				given	= node.getBoolean( GIVEN );
				processed = node.getBoolean( PROCESSED );

				depth	= node.getInt( DEPTH );

				weapon	= (Weapon)node.get( WEAPON );
				armor	= (Armor)node.get( ARMOR );
				food     = (Food)node.get(FOOD);

				if (node.contains(ENCHANT)) {
					enchant = (Weapon.Enchantment) node.get(ENCHANT);
					glyph   = (Armor.Glyph) node.get(GLYPH);
				}
			} else {
				reset();
			}
		}

		public static void spawn( SewerLevel level, Room room ) {
			if (com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get().isCoopGhostSpawned()) {
				return;   // 联机同一世界只允许出现一次幽灵事件
			}
			if (!spawned && Dungeon.depth > 1 && Random.Int( 5 - Dungeon.depth ) == 0) {

				Ghost ghost = new Ghost();
				do {
					ghost.pos = level.pointToCell(room.random());
				} while (ghost.pos == -1 || level.solid[ghost.pos] || ghost.pos == level.exit());
				level.mobs.add( ghost );

				spawned = true;
				//dungeon depth determines type of quest.
				//depth2=fetid rat, 3=gnoll trickster, 4=great crab
				type = Dungeon.depth-1;

				given = false;
				processed = false;
				depth = Dungeon.depth;

				//48%:tier2, 29%:tier3, 14%:tier4, 4%:tier5 2%:tier6
				switch (Random.chances(new float[]{0, 0, 10, 6, 3, 1, 0.5f})){
					default:
					case 2: armor = new LeatherArmor(); break;
					case 3: armor = new MailArmor();    break;
					case 4: armor = new ScaleArmor();   break;
					case 5: armor = new PlateArmor();   break;
					case 6: armor = new LamellarArmor();   break;
				}
				//50%:tier2, 30%:tier3, 15%:tier4, 5%:tier5
				int wepTier = Random.chances(new float[]{0, 0, 10, 6, 3, 1});
				weapon = (Weapon) Generator.random(Generator.wepTiers[wepTier - 1]);

				//clear weapon's starting properties
				weapon.level(0);
				weapon.enchant(null);
				weapon.cursed = false;

				if(RegularLevel.chinaHoliday == RegularLevel.ChinaHoliday.ZQJ){
					food = new SmallRation.BlackMoon();
				}

				/**
				 * < 0.50f：50% 概率，物品等级为 0。
				 * < 0.70f：20% 概率，物品等级为 1（50% + 20% = 70%）。
				 * < 0.85f：15% 概率，物品等级为 2（70% + 15% = 85%）。
				 * < 0.97f：12% 概率，物品等级为 3（85% + 12% = 97%）。
				 * >= 0.97f：3% 概率，物品等级为 4。
				 * */
				float itemLevelRoll = Random.Float(); // 生成一个 0 到 1 之间的随机数
				int itemLevel;
				if (itemLevelRoll < 0.50f) { // 50% 概率
					itemLevel = 0; // 物品等级为 0
				} else if (itemLevelRoll < 0.70f) { // 20% 概率
					itemLevel = 1; // 物品等级为 1
				} else if (itemLevelRoll < 0.85f) { // 15% 概率
					itemLevel = 2; // 物品等级为 2
				} else if (itemLevelRoll < 0.97f) { // 12% 概率
					itemLevel = 3; // 物品等级为 3
					// 如果没有解锁特定徽章，则更新统计数据
					if (!Badges.isUnlocked(Badges.Badge.GHOSTDAGE)) {
						Statistics.dageCollected = 1;
					}
				} else { // 3% 概率
					itemLevel = 4; // 物品等级为 4
					// 如果没有解锁另一个特定徽章，则更新统计数据
					if (!Badges.isUnlocked(Badges.Badge.DAGETO)) {
						Statistics.dageCollected = 2;
					}
				}
				weapon.upgrade(itemLevel);
				armor.upgrade(itemLevel);

				// 20% base chance to be enchanted, stored separately so status isn't revealed early
				//we generate first so that the outcome doesn't affect the number of RNG rolls
				enchant = Weapon.Enchantment.random();
				glyph = Armor.Glyph.random();

				float enchantRoll = Random.Float();
				if (enchantRoll > 0.2f * ParchmentScrap.enchantChanceMultiplier()){
					enchant = null;
					glyph = null;
				}

				// 联机：记录“本世界已出现幽灵事件”并同步完整任务状态（类型/奖励/进度）
				com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get().markCoopGhostSpawned();
				com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get().onGhostQuestChanged();
			}
		}

		public static void spawnBossRush(BossRushItemLevel level, Room room ) {
			if (!spawned && Dungeon.depth == 4) {
				if(RegularLevel.chinaHoliday == RegularLevel.ChinaHoliday.ZQJ){
					food = new SmallRation.BlackMoon();
				}
				Ghost ghost = new Ghost();
				do {
					ghost.pos = level.pointToCell(room.random());
				} while (ghost.pos == -1 || level.solid[ghost.pos] || ghost.pos == level.exit());
				level.mobs.add( ghost );

				spawned = true;
				//dungeon depth determines type of quest.
				//depth2=fetid rat, 3=gnoll trickster, 4=great crab
				type = Dungeon.depth-1;

				given = false;
				processed = false;
				depth = Dungeon.depth;

				//48%:tier2, 29%:tier3, 14%:tier4, 4%:tier5 2%:tier6
				switch (Random.chances(new float[]{0, 0, 10, 6, 3, 1, 0.5f})){
					default:
					case 2: armor = new LeatherArmor(); break;
					case 3: armor = new MailArmor();    break;
					case 4: armor = new ScaleArmor();   break;
					case 5: armor = new PlateArmor();   break;
					case 6: armor = new LamellarArmor();   break;
				}
				//50%:tier2, 30%:tier3, 15%:tier4, 5%:tier5
				int wepTier = Random.chances(new float[]{0, 0, 10, 6, 3, 1});
				weapon = (Weapon) Generator.random(Generator.wepTiers[wepTier - 1]);

				//clear weapon's starting properties
				weapon.level(0);
				weapon.enchant(null);
				weapon.cursed = false;

				float itemLevelRoll = Random.Float(); // 生成一个 0 到 1 之间的随机数
				int itemLevel;
				if (itemLevelRoll < 0.50f) { // 50% 概率
					itemLevel = 0; // 物品等级为 0
				} else if (itemLevelRoll < 0.70f) { // 20% 概率
					itemLevel = 1; // 物品等级为 1
				} else if (itemLevelRoll < 0.85f) { // 15% 概率
					itemLevel = 2; // 物品等级为 2
				} else if (itemLevelRoll < 0.97f) { // 12% 概率
					itemLevel = 3; // 物品等级为 3
					// 如果没有解锁特定徽章，则更新统计数据
					if (!Badges.isUnlocked(Badges.Badge.GHOSTDAGE)) {
						Statistics.dageCollected = 1;
					}
				} else { // 3% 概率
					itemLevel = 4; // 物品等级为 4
					// 如果没有解锁另一个特定徽章，则更新统计数据
					if (!Badges.isUnlocked(Badges.Badge.DAGETO)) {
						Statistics.dageCollected = 2;
					}
				}

				weapon.upgrade(itemLevel);
				armor.upgrade(itemLevel);

				// 20% base chance to be enchanted, stored separately so status isn't revealed early
				//we generate first so that the outcome doesn't affect the number of RNG rolls
				enchant = Weapon.Enchantment.random();
				glyph = Armor.Glyph.random();

				float enchantRoll = Random.Float();
				if (enchantRoll > 0.2f * ParchmentScrap.enchantChanceMultiplier()){
					enchant = null;
					glyph = null;
				}

			}
		}

		public static void process() {
			if (spawned && given && !processed && (depth == Dungeon.depth)) {
				GLog.n( Messages.get(Ghost.class, "find_me") );
				GameScene.bossSlain();
				Sample.INSTANCE.play( Assets.Sounds.GHOST );
				processed = true;
				Statistics.questScores[0] = 1000;
				Dungeon.level.playLevelMusic();
				com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get().onGhostQuestChanged();
			}
		}

		public static void complete() {
			weapon = null;
			armor = null;
			food = null;
			Notes.remove( Notes.Landmark.GHOST );
			com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get().onGhostQuestChanged();
		}

		public static boolean spawned(){
			return spawned;
		}

		public static boolean processed(){
			return spawned && processed;
		}

		public static boolean completed(){
			return processed() && weapon == null && armor == null;
		}
	}
}
