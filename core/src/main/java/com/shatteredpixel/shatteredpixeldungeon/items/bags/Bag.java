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

package com.shatteredpixel.shatteredpixeldungeon.items.bags;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.PreviewMode;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuickBag;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;

public class Bag extends Item implements Iterable<Item> {

	public static final String AC_OPEN	= "OPEN";

	public static final int UNIFIED_CAPACITY = 49;

	{
		image = 11;
		
		defaultAction = AC_OPEN;

		unique = true;
	}
	
	public Char owner;
	
	public ArrayList<Item> items = new ArrayList<>();

	public int capacity(){
		return  UNIFIED_CAPACITY;
	}
	
	@Override
	public void execute( Hero hero, String action ) {

		super.execute( hero, action );

		if (action.equals( AC_OPEN ) && !items.isEmpty()) {
			
			GameScene.show( new WndQuickBag( this ) );
			
		}
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		// 背包类拓展不可“放下/扔出”：删除所有背包（含各类背包扩展）的放下与扔出按钮
		actions.remove(AC_DROP);
		actions.remove(AC_THROW);
		return actions;
	}

	@Override
	public boolean collect( Bag container ) {

		// 防止把袋子收进自己/形成循环引用
		if (container == this) {
			return false;
		}
		if (container != null && container.contains( this )) {
			return false;
		}

		grabItems(container);

		//if there are any quickslot placeholders that match items in this bag, assign them
		//(never while previewing another player: those are not our items)
		if (!PreviewMode.active()) {
			for (Item item : items) {
				Dungeon.quickslot.replacePlaceholder(item);
			}
		}

		if (super.collect( container )) {

			owner = container.owner;

			if (!PreviewMode.active()) {
				Badges.validateAllBagsBought( this );
			}

			return true;
		} else {
			return false;
		}
	}

	@Override
	public void onDetach( ) {
		this.owner = null;
		for (Item item : items) {
			Dungeon.quickslot.clearItem(item);
		}
		updateQuickslot();
	}

	public void grabItems(){
		if (owner != null && owner instanceof Hero && this != ((Hero) owner).belongings.backpack) {
			grabItems(((Hero) owner).belongings.backpack);
		}
	}

	public void grabItems( Bag container ){
		if (container == null || container == this) {
			return;
		}
		for (Item item : container.items.toArray( new Item[0] )) {
			if (item == this) {
				continue;
			}
			if (canHold( item )) {
				// 在 detach 之前记录全部快捷栏位置
				ArrayList<Integer> slots =
						Dungeon.quickslot.getSlots(item);
				item.detachAll(container);
				if (!item.collect(this)) {
					item.collect(container);
				}
				// 背包整理只改变物品所在容器，不改变快捷栏技能选择
				for (int slot : slots) {
					Dungeon.quickslot.setSlotPreservingAction(slot, item);
				}
			}
		}
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}
	
	@Override
	public boolean isIdentified() {
		return true;
	}
	
	public void clear() {
		items.clear();
	}
	
	public void resurrect() {
		for (Item item : items.toArray(new Item[0])){
			if (!item.unique) items.remove(item);
		}
	}
	
	private static final String ITEMS	= "inventory";
	
	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ITEMS, items );
	}

	//temp variable so that bags can load contents even with lost inventory debuff
	private boolean loading;

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );

		loading = true;
		for (Bundlable item : bundle.getCollection( ITEMS )) {
			if (item != null){
				if (!((Item)item).collect( this )){
					//force-add the item if necessary, such as if its item category changed after an update
					items.add((Item) item);
				}
			}
		}
		loading = false;
	}
	
	public boolean contains( Item item ) {
		return contains( item, new HashSet<Bag>() );
	}

	private boolean contains( Item item, HashSet<Bag> visited ) {
		if (!visited.add( this )) {
			return false;
		}
		for (Item i : items) {
			if (i == item) {
				return true;
			} else if (i instanceof Bag && ((Bag)i).contains( item, visited )) {
				return true;
			}
		}
		return false;
	}

	public boolean canHold( Item item ){
		if (!loading && owner != null && owner.buff(LostInventory.class) != null
			&& !item.keptThroughLostInventory()){
			return false;
		}

		if (items.contains(item) || item instanceof Bag || items.size() < capacity()){
			return true;
		} else if (item.stackable) {
			for (Item i : items) {
				if (item.isSimilar( i )) {
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public Iterator<Item> iterator() {
		return new ItemIterator();
	}

	// 扁平化遍历（防止循环引用的袋子导致无限迭代）
	private ArrayList<Item> flatten( HashSet<Bag> visited ) {
		ArrayList<Item> result = new ArrayList<>();
		for (Item item : items) {
			result.add( item );
			if (item instanceof Bag) {
				Bag bag = (Bag)item;
				if (visited.add( bag )) {
					result.addAll( bag.flatten( visited ) );
				}
			}
		}
		return result;
	}

	private class ItemIterator implements Iterator<Item> {

		private final Iterator<Item> delegate = flatten( new HashSet<Bag>() ).iterator();

		@Override
		public boolean hasNext() {
			return delegate.hasNext();
		}

		@Override
		public Item next() {
			return delegate.next();
		}

		@Override
		public void remove() {
			delegate.remove();
		}
	}
	

}
