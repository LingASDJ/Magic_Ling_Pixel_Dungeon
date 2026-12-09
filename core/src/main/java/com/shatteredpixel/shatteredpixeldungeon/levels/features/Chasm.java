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

package com.shatteredpixel.shatteredpixeldungeon.levels.features;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.branch;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.level;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CrossTownProc;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.CrossDiedTower;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.notsync.CrivusStarFruits;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Imp;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.SmallLeafHardDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.hollow.SliceGirl;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfFeatherFall;
import com.shatteredpixel.shatteredpixeldungeon.items.props.StarDust;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.WeakFloorRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

public class Chasm implements Hero.Doom {

	public static boolean jumpConfirmed = false;
	private static int heroPos;
	
	public static void heroJump( final Hero hero ) {
		// 标题演示：AI 操控时不弹“跳楼”确认，避免打断演示；玩家试玩时正常弹确认
		if (GameScene.demoMode && !GameScene.demoPlayerInControl) {
			return;
		}
		heroPos = hero.pos;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(
						new WndOptions( new Image(Dungeon.level.tilesTex(), 176, 16, 16, 16),
								Messages.get(Chasm.class, "chasm"),
								Messages.get(Chasm.class, "jump"),
								Messages.get(Chasm.class, "yes"),
								Messages.get(Chasm.class, "no") ) {

							private float elapsed = 0f;

							@Override
							public synchronized void update() {
								super.update();
								elapsed += Game.elapsed;
							}

							@Override
							public void hide() {
								if (elapsed > 0.2f){
									super.hide();
								}
							}

							@Override
							protected void onSelect( int index ) {
								if (index == 0 && elapsed > 0.2f) {
									if (Dungeon.hero.pos == heroPos) {
										jumpConfirmed = true;
										for (Buff buff : hero.buffs()) {
											if (buff instanceof CrossTownProc) {
												buff.detach();
											}
										}
										for (Mob mob : (Iterable<Mob>)Dungeon.level.mobs.clone()) {
											if (mob instanceof CrossDiedTower) {
												mob.die( true );
											}
										}
										hero.resume();
									}
								}
							}
						}
				);
			}
		});
	}

	public static boolean isSliceGirl = false;
	public static void heroFall( int pos ) {

		jumpConfirmed = false;

		// 标题演示：试玩中跳楼则留在演示世界内换到下一层（不进入真实游戏/存档）
		if (GameScene.demoMode && GameScene.demoPlayerInControl) {
			GameScene.requestDemoLevel(Dungeon.depth + 1, Dungeon.branch);
			return;
		}

		Sample.INSTANCE.play( Assets.Sounds.FALLING );

		Level.beforeTransition();

		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
            if (mob instanceof SliceGirl) {
                isSliceGirl = true;
                break;
            } else {
				isSliceGirl = false;
			}
		}

		if(isSliceGirl) {
			for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (mob instanceof SliceGirl) {
					ScrollOfTeleportation.appear(hero, mob.pos - 1);
					Dungeon.hero.interrupt();
					Dungeon.observe();
					break;
				}
			}
		} else if(Statistics.isSmallLeaf){
			GLog.n(Messages.get(SmallLeafHardDungeon.class,"must_reload"));
			ScrollOfTeleportation.appear(hero, level.entrance());
			Dungeon.hero.interrupt();
			Dungeon.observe();
		} else if(Dungeon.depth == 5 && Dungeon.branch == 0 && Statistics.ExFruit || Dungeon.depth == 7 && Statistics.bossRushMode || Dungeon.depth == 1 && branch == 12) {
			int SafePos = 0;
			switch (Random.NormalIntRange(0, 4)) {
				case 0:
					SafePos = 325;
					break;
				case 1:
					SafePos = 301;
					break;
				case 2:
					SafePos = 861;
					break;
				case 3:
					SafePos = 855;
					break;
			}
			ScrollOfTeleportation.appear(hero, SafePos);
			Dungeon.hero.interrupt();
			Dungeon.observe();
			if (Statistics.crivusfruitslevel2) {
				hero.damage(3, CrivusStarFruits.class);
			}
		} else if(branch!=0){
			ScrollOfTeleportation.appear(hero, level.entrance());
			Dungeon.hero.interrupt();
			Dungeon.observe();
		} else if(Dungeon.depth == 37 && Statistics.bossRushMode) {
			GLog.n(Messages.get(Imp.class,"must_god"));
			ScrollOfTeleportation.appear(hero, level.entrance());
			Dungeon.hero.interrupt();
			Dungeon.observe();
		} else if(Dungeon.depth > 28) {
			GLog.n(Messages.get(Imp.class,"must_go"));
			ScrollOfTeleportation.appear(hero, level.entrance());
			Dungeon.hero.interrupt();
			Dungeon.observe();
		} else if(Statistics.DwarfMasterKing && Dungeon.depth == 19 && !Statistics.dwarfKill) {
			GLog.n(Messages.get(Imp.class,"mustdown"));
		} else if (Dungeon.hero.isAlive() && Dungeon.branch == 0 && Dungeon.depth!=30|| Statistics.bossRushMode) {
			Dungeon.hero.interrupt();
			InterlevelScene.mode = InterlevelScene.Mode.FALL;
			if (Dungeon.level instanceof RegularLevel && Dungeon.branch == 0) {
				Room room = ((RegularLevel) Dungeon.level).room(pos);
				InterlevelScene.fallIntoPit = room instanceof WeakFloorRoom;
			} else {
				InterlevelScene.fallIntoPit = false;
			}
			Game.switchScene(InterlevelScene.class);
		}
	}

	@Override
	public void onDeath() {
		Badges.validateDeathFromFalling();

		Dungeon.fail( Chasm.class );
		GLog.n( Messages.get(Chasm.class, "ondeath") );
	}

	public static void heroLand() {
		
		Hero hero = Dungeon.hero;

		ElixirOfFeatherFall.FeatherBuff b = hero.buff(ElixirOfFeatherFall.FeatherBuff.class);
		
		if (b != null){
			hero.sprite.emitter().burst( Speck.factory( Speck.JET ), 20);
			b.processFall();
			return;
		}
		
		PixelScene.shake( 4, 1f );

		Dungeon.level.occupyCell(hero );
		Buff.prolong( hero, Cripple.class, Cripple.DURATION );

		//The lower the hero's HP, the more bleed and the less upfront damage.
		//Hero has a 50% chance to bleed out at 66% HP, and begins to risk instant-death at 25%
		Buff.affect( hero, Bleeding.class).set( Math.round(hero.HT / (6f + (6f*(hero.HP/(float)hero.HT)))), Chasm.class);

		StarDust starDust = Dungeon.hero.belongings.getItem(StarDust.class);
		int orgDamage = Math.max( hero.HP / 2, Random.NormalIntRange( hero.HP / 2, hero.HT / 4 ));
		if(starDust != null){
			orgDamage = (int) (orgDamage * 1.25f);
		}

		hero.damage( orgDamage, new Chasm() );
	}

	public static void mobFall( Mob mob ) {
		if (mob.isAlive()) mob.die( Chasm.class );
		if (mob.sprite != null) ((MobSprite)mob.sprite).fall();
	}
	
	public static class Falling extends Buff {
		
		{
			actPriority = VFX_PRIO;
		}
		
		@Override
		public boolean act() {
			heroLand();
			detach();
			return true;
		}
	}

}
