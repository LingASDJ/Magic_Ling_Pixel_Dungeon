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

package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.LockSword;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public abstract class WellWater extends Blob {

	@Override
	protected void evolve() {
		int cell;
		for (int i=area.top-1; i <= area.bottom; i++) {
			for (int j = area.left-1; j <= area.right; j++) {
				cell = j + i* Dungeon.level.width();
				if (Dungeon.level.insideMap(cell)) {
					off[cell] = cur[cell];
					volume += off[cell];
				}
			}
		}
	}
	
	protected boolean affect( int pos ) {
		
		Heap heap;
		
		if (pos == Dungeon.hero.pos && affectHero( Dungeon.hero )) {
			
			clear(pos);
			if (volume <= 0 && landmark() != null) Notes.remove(landmark());
			return true;
			
		} else if ((heap = Dungeon.level.heaps.get( pos )) != null) {
			
			Item oldItem = heap.peek();
			Item newItem = affectItem( oldItem, pos );
			
			if (newItem != null) {
				
				if (newItem == oldItem || oldItem instanceof LockSword) {

				} else if (oldItem.quantity() > 1) {

					oldItem.quantity( oldItem.quantity() - 1 );
					heap.drop( newItem );
					
				} else {
					heap.replace( oldItem, newItem );
				}
				
				heap.sprite.link();
				// 房主端井水祝福/转化后堆内容已变化（物品被原地祝福），广播最终堆给访客。
				com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get().onHostHeapChanged(pos);
				clear(pos);
				if (volume <= 0 && landmark() != null) Notes.remove(landmark());
				
				return true;
				
			} else {
				
				int newPlace;
				do {
					newPlace = pos + PathFinder.NEIGHBOURS8[Random.Int( 8 )];
				} while (!Dungeon.level.passable[newPlace] && !Dungeon.level.avoid[newPlace]);
				Dungeon.level.drop( heap.pickUp(), newPlace ).sprite.drop( pos );
				
				return false;
				
			}
			
		} else {
			
			return false;
			
		}
	}
	
	protected abstract boolean affectHero( Hero hero );
	
	protected abstract Item affectItem( Item item, int pos );

	/**
	 * 联机：访客本地“喝一口”井水（只执行对英雄本人的效果，不改本地共享井水状态）。
	 * 真正的消耗由房主权威端收到请求后通过 {@link #consumeForGuest(int)} 执行。
	 */
	public static boolean applyHeroDrink( Hero hero, int cell ) {
		if (Dungeon.level == null || hero == null) return false;
		Class<?>[] waters = {WaterOfHealth.class, WaterOfAwareness.class, WaterOfTransmutation.class, WaterOfOil.class};
		for (Class<?> waterClass : waters) {
			WellWater water = (WellWater) Dungeon.level.blobs.get( waterClass );
			if (water != null && water.volume > 0 && water.cur != null
					&& cell >= 0 && cell < water.cur.length && water.cur[cell] > 0) {
				return water.affectHero(hero);
			}
		}
		return false;
	}

	/**
	 * 联机：房主权威端替访客消耗一格井水（清该格 blob、地形改为 EMPTY_WELL、井空地标）。
	 * 不改房主自己的英雄状态；其他端通过 blob 同步 / 地形补丁看到井水消失。
	 */
	public static boolean consumeForGuest( int cell ) {
		if (Dungeon.level == null || Dungeon.level.blobs == null) return false;
		Class<?>[] waters = {WaterOfHealth.class, WaterOfAwareness.class, WaterOfTransmutation.class, WaterOfOil.class};
		for (Class<?> waterClass : waters) {
			WellWater water = (WellWater) Dungeon.level.blobs.get( waterClass );
			if (water != null && water.volume > 0 && water.cur != null
					&& cell >= 0 && cell < water.cur.length && water.cur[cell] > 0) {
				water.clear(cell);
				Level.set(cell, Terrain.EMPTY_WELL);
				GameScene.updateMap(cell);
				if (water.volume <= 0 && water.landmark() != null) Notes.remove(water.landmark());
				return true;
			}
		}
		return false;
	}

	public static void affectCell( int cell ) {

		// 外层数组包含所有井水类型
		Class<?>[] waters = {WaterOfHealth.class, WaterOfAwareness.class, WaterOfTransmutation.class, WaterOfOil.class};

		for (Class<?>waterClass : waters) {
			WellWater water = (WellWater)Dungeon.level.blobs.get( waterClass );
			if (water != null &&
					water.volume > 0 &&
					water.cur[cell] > 0 &&
					water.affect( cell )) {

				Level.set( cell, Terrain.EMPTY_WELL );
				GameScene.updateMap( cell );

				if (Dungeon.level.feeling == Level.Feeling.THREEWELL) {
					Class<?>[] threeWaters = {WaterOfHealth.class, WaterOfAwareness.class, WaterOfTransmutation.class};
					for (Class<?> threeWaterClass : threeWaters) {
						Blob blob = Dungeon.level.blobs.get(threeWaterClass);
						if (blob != null) {

							for (int blobCell : blob.getActiveCells()) {
								Level.set(blobCell, Terrain.EMPTY_WELL);
								GameScene.updateMap(blobCell);
							}
							blob.fullyClear();
						}
					}
				}
			}
		}
	}
}
