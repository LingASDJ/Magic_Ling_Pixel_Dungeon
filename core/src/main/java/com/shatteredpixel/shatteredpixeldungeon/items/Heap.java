/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2022 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.items;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.level;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BuffsOringinForWeapon.PreventTombWraithSpawn;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ElmoParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.ChargrilledMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.FrozenCarpaccio;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.tomb.CookGraveMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.tomb.FrozenGraveMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.tomb.GraveMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.DocumentPage;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.Guidebook;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.FireFishSword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.IceFishSword;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.levels.NormalZeroFiveLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.YuanTaStoneScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;

public class Heap implements Bundlable {

	public enum Type {
		HEAP,
		FOR_SALE,
		FOR_ICE,
		FOR_RUSH,
		CHEST,
		LOCKED_CHEST,
		CRYSTAL_CHEST,
		GREEN_CHSET,
		TOMB,
		TELECRYSTL,
		WHITETOMB,
		SKELETON,
		REMAINS,
		BLACK,
		MIMIC,
		GOLDEN_MIMIC,
		CRYSTAL_MIMIC,
		GRREN_MIMIC,
		STATUE,
		TrinketCatalyst,
		GOLDEN_CHEST,   // 来自寻宝武技生成的金箱子
	}

	//好好好
	public Type type =  Type.HEAP;
	
	public int pos = 0;

	public ItemSprite sprite;
	public boolean seen = false;
	public boolean haunted = false;

	public boolean autoExplored = false; //used to determine if this heap should count for exploration bonus

	public boolean hidden = false; //sets alpha to 15%

	//商店偷窃失败次数：每失败一次，价格上涨3倍（3倍/6倍/9倍，上限9倍）；达到上限后再次偷窃失败，物品将被摧毁
	public int stealFails = 0;

	public LinkedList<Item> items = new LinkedList<>();

	//偷窃失败导致的价格倍率：0次=1倍，之后每失败一次上涨3倍，封顶9倍
	public float stealPriceMultiplier(){
		if (stealFails <= 0) return 1f;
		return Math.min(9f, stealFails * 3f);
	}

	//是否已达到价格上限（9倍）：此时物品被商人禁锢，无法购买
	public boolean stealRefused(){
		return stealFails >= 3;
	}
	
	public void open( Hero hero ) {
		switch (type) {
		case TOMB:
			// 有小怨灵结界buff时阻断来自坟墓的怨灵生成
			// 注意：Char.buffs(Class) 返回的是集合（无匹配时为空集，永不为 null），
			// 这里必须用返回单个实例（无匹配时为 null）的 Char.buff(Class)
			if (hero.buff(PreventTombWraithSpawn.class) == null)
				Wraith.spawnAround( hero.pos,null );
			break;
		case WHITETOMB:
			if(level instanceof NormalZeroFiveLevel){
				ShatteredPixelDungeon.switchScene(YuanTaStoneScene.class);
			} else {
				ScrollOfTeleportation.appear( hero,hero.pos+5 );
				new PotionOfLiquidFlame().quantity(1).identify().collect();
				GLog.n(Messages.get(this,"warning"));
				Statistics.ankhToExit = true;
			}

			break;
		case TELECRYSTL:
			ScrollOfTeleportation.appear( hero,level.entrance );
			break;
			case REMAINS:
				if (Dungeon.level.diedname != null) {
					GameScene.show(new WndTitledMessage(new ItemSprite(ItemSpriteSheet.RIP, null), Messages.get(this, "rip"), level.diedname));
					Dungeon.level.diedname = null;
				}
			break;
		case SKELETON:
			CellEmitter.center( pos ).start(Speck.factory(Speck.RATTLE), 0.1f, 3);
			break;
		default:
		}

		if (haunted){
			if (Wraith.spawnAt( pos,null ) == null) {
				hero.sprite.emitter().burst( ShadowParticle.CURSE, 6 );
				hero.damage( hero.HP / 2, this );
			}
			Sample.INSTANCE.play( Assets.Sounds.CURSED );
		}
		boolean isYTS = level instanceof NormalZeroFiveLevel;
		// NormalZeroFiveLevel 的白色墓碑是元塔传送石碑，打开后需要保持原样；
		// 其他容器（例如铲子挖出的宝箱、骸骨、坟墓）必须正常变成普通物品堆，
		// 否则 0 层挖出的箱子永远无法打开/拾取。
		if(!(isYTS && type == Type.WHITETOMB)){
			type = Type.HEAP;
			ArrayList<Item> bonus = RingOfWealth.tryForBonusDrop(hero, 1);
			if (bonus != null && !bonus.isEmpty()) {
				items.addAll(0, bonus);
				RingOfWealth.showFlareForBonusDrop(sprite);
			}
			sprite.link();
			sprite.drop();
		}
		// 大同步线：房主开箱/打开容器后同步最终堆内容（类型 + 物品）
		// 队伍份额：容器内的关键道具在打开时才标记，避免提前泄露。
		Mp.get().onGuestHeapOpened(this);
		Mp.get().onHostHeapOpened(this);
		Mp.get().onHostHeapChanged(pos);
	}

	public Heap setHauntedIfCursed(){
		for (Item item : items) {
			if (item.cursed) {
				haunted = true;
				item.cursedKnown = true;
				break;
			}
		}
		return this;
	}

	public Heap MustCursed(){
		for (Item item : items) {
			item.cursed = true;
		}
		return this;
	}
	
	public int size() {
		return items.size();
	}
	
	public Item pickUp() {
		if (items.isEmpty()) {
			destroy();
			return null;
		}
		return pickUp(items.peek());
	}

	/**
	 * 拾取指定物品（大同步线：房主按访客请求精确取走匹配的物品）。
	 * 当前层的地面物品发生变化后会通知联机层广播。
	 *
	 * @param item 要拾取的物品
	 * @return 实际取走的物品；不在堆中返回 null
	 */
	public Item pickUp(Item item) {
		if (item == null) {
			return null;
		}
		// 联机：背包扩展/十字架每人限购一份；已买过的人不能再拿。
		if (Mp.get().isShopItemClaimedBySelf(item)) {
			return null;
		}
		Item perPlayerCopy = Mp.get().claimPerPlayerShopItem(this, item);
		if (perPlayerCopy != null) {
			return perPlayerCopy;
		}
		if (!items.remove(item)) {
			return null;
		}
		boolean current = Dungeon.level != null && Dungeon.level.heaps.get(pos) == this;
		// 联机：商店堆被买走后同步扣减权威库存（访客本地已经拿到物品）。
		if (type == Type.FOR_SALE || type == Type.FOR_ICE || type == Type.FOR_RUSH) {
			Mp.get().onShopItemPicked(this, item);
		}
		if (items.isEmpty()) {
			destroy();
		} else if (sprite != null) {
			sprite.view(this).place(pos);
		}
		if (current) {
			Mp.get().onHostHeapChanged(pos);
		}
		// 商店库存变化：房主把整店再推一遍，避免其他访客只收到单格事件
		// 后仍保留已售出的商品（退出重进才消失）。
		if (current && (type == Type.FOR_SALE || type == Type.FOR_ICE || type == Type.FOR_RUSH)) {
			Mp.get().onHostShopStockChanged();
		}
		return item;
	}
	
	public Item peek() {
		return items.peek();
	}
	
	public void drop( Item item ) {
		hidden = false;
		if (items.contains(item)) {
			// 同一对象重复入堆（例如 PinCushion.detach 重入/重复 sync）：不能和自己合并翻倍
			if (sprite != null) sprite.view(this).place( pos );
			return;
		}
		if (item.stackable && type != Type.FOR_SALE && type != Type.FOR_ICE && type != Type.FOR_RUSH ) {
			
			for (Item i : items) {
				if (i.isSimilar( item )) {
					item = i.merge( item );
					break;
				}
			}
			items.remove( item );
			
		}

		//lost backpack must always be on top of a heap
		if ((item.dropsDownHeap && type != Type.FOR_SALE && type != Type.FOR_ICE && type != Type.FOR_RUSH) || peek() instanceof LostBackpack) {
			items.add( item );
		} else {
			items.addFirst( item );
		}
		
		if (sprite != null) {
			sprite.view(this).place( pos );
		}
	}
	
	public void replace( Item a, Item b ) {
		hidden = false;
		int index = items.indexOf( a );
		if (index != -1) {
			items.remove( index );
			for (Item i : items) {
				if (i.isSimilar( b )) {
					i.merge( b );
					return;
				}
			}
			items.add( index, b );
		}
	}
	
	public void remove( Item a ){
		hidden = false;
		items.remove(a);
		if (items.isEmpty()){
			destroy();
		} else if (sprite != null) {
			sprite.view(this).place( pos );
		}
	}
	
	public void burn() {
		hidden = false;
		if (type != Type.HEAP) {
			return;
		}
		
		boolean burnt = false;
		boolean evaporated = false;
		
		for (Item item : items.toArray( new Item[0] )) {
			if (item instanceof Scroll && !item.unique) {
				items.remove( item );
				burnt = true;
			} else if (item instanceof Dewdrop) {
				items.remove( item );
				evaporated = true;
			} else if (item instanceof IceFishSword) {
				replace( item, FireFishSword.resetling( (IceFishSword) item ) );
				evaporated = true;
			} else if (item instanceof GraveMeat || item instanceof FrozenGraveMeat) {
				replace( item, CookGraveMeat.cook( item.quantity ) );
				burnt = true;
			} else if (item instanceof MysteryMeat || item instanceof FrozenCarpaccio) {
				replace( item, ChargrilledMeat.cook( item.quantity ) );
				burnt = true;
			} else if (item instanceof Bomb) {
				items.remove( item );
				((Bomb) item).explode( pos );
				if (((Bomb) item).explodesDestructively()) {
					//stop processing the burning, it will be replaced by the explosion.
					return;
				} else {
					burnt = true;
				}
			}
		}
		
		if (burnt || evaporated) {
			
			if (level.heroFOV[pos]) {
				if (burnt) {
					burnFX( pos );
				} else {
					evaporateFX( pos );
				}
			}
			
			if (isEmpty()) {
				destroy();
			} else if (sprite != null) {
				sprite.view(this).place( pos );
			}
			// 大同步线：房主侧燃烧/蒸发造成的堆变化同步给访客
			Mp.get().onHostHeapChanged(pos);

		}
	}

	//Note: should not be called to initiate an explosion, but rather by an explosion that is happening.
	public void explode() {
		hidden = false;
		//breaks open most standard containers, mimics die.
		if (type == Type.CHEST || type == Type.SKELETON || type == Type.TELECRYSTL) {
			type = Type.HEAP;
			sprite.link();
			sprite.drop();
			return;
		}

		if (type != Type.HEAP) {

		} else {

			for (Item item : items.toArray( new Item[0] )) {

				//unique items and equipment aren't affect by explosions
				if (item.unique || item.isUpgradable() || item instanceof EquipableItem){
					continue;
				}

				if (item instanceof Potion) {
					items.remove(item);
					((Potion) item).shatter(pos);

				} else if (item instanceof Honeypot.ShatteredPot) {
					items.remove(item);
					((Honeypot.ShatteredPot) item).destroyPot(pos);

				} else if (item instanceof Bomb) {
					items.remove( item );
					((Bomb) item).explode(pos);
					if (((Bomb) item).explodesDestructively()) {
						//stop processing current explosion, it will be replaced by the new one.
						return;
					}

				} else {
					items.remove( item );
				}

			}

			if (isEmpty()){
				destroy();
			} else if (sprite != null) {
				sprite.view(this).place( pos );
			}
		}
	}
	
	public void freeze() {

		if (type != Type.HEAP) {
			return;
		}
		
		boolean frozen = false;
		for (Item item : items.toArray( new Item[0] )) {
			if(item instanceof GraveMeat){
				replace(item, FrozenGraveMeat.cook((GraveMeat) item));
				frozen = true;
			} else if (item instanceof MysteryMeat) {
				replace(item, FrozenCarpaccio.cook((MysteryMeat) item));
				frozen = true;
			} else if (item instanceof FireFishSword) {
				replace(item, IceFishSword.cook((FireFishSword) item));
				frozen = true;
			} else if (item instanceof Potion && !item.unique) {
				items.remove(item);
				((Potion) item).shatter(pos);
				frozen = true;
			} else if (item instanceof Bomb){
				((Bomb) item).fuse = null;
				frozen = true;
			}
		}
		
		if (frozen) {
			if (isEmpty()) {
				destroy();
			} else if (sprite != null) {
				sprite.view(this).place( pos );
			}
		}
	}
	
	public static void burnFX( int pos ) {
		CellEmitter.get( pos ).burst( ElmoParticle.FACTORY, 6 );
		Sample.INSTANCE.play( Assets.Sounds.BURNING );
	}
	
	public static void evaporateFX( int pos ) {
		CellEmitter.get( pos ).burst( Speck.factory( Speck.STEAM ), 5 );
	}
	
	public boolean isEmpty() {
		return items == null || items.size() == 0;
	}
	
	public void destroy() {
		level.heaps.remove( this.pos );
		if (sprite != null) {
			sprite.kill();
		}
		items.clear();
	}

	@Override
	public String toString(){
		boolean isYTS = level instanceof NormalZeroFiveLevel;
		switch(type){
			case FOR_SALE:
				Item i = peek();
				if (size() == 1) {
					return Messages.get(this, "for_sale", (int) (Shopkeeper.sellPrice(i) * stealPriceMultiplier()), i.toString());
				} else {
					return i.toString();
				}
			case REMAINS:
				if(level != null){
					if (level.diedname != null) {
						return Messages.get(this, "grave");
					}
				}
				return Messages.get(this, "remains");
			case FOR_ICE:
				Item ix = peek();
				if (size() == 1) {
					return Messages.get(this, "for_ice", Shopkeeper.sellIcePrice(ix), ix.toString());
				} else {
					return ix.toString();
				}
			case FOR_RUSH:
				Item rush = peek();
				if (size() == 1) {
					return Messages.get(this, "for_dot", Shopkeeper.sellRushPrice(rush), rush.toString());
				} else {
					return rush.toString();
				}
			case CHEST:
				return Messages.get(this, "chest");
			case LOCKED_CHEST:
				return Messages.get(this, "locked_chest");
			case GREEN_CHSET:
				return Messages.get(this, "green_chest");
			case CRYSTAL_CHEST: case TELECRYSTL:
				return Messages.get(this, "crystal_chest");
			case TOMB:
				return Messages.get(this, "tomb");
			case WHITETOMB:
				return isYTS ? Messages.get(this, "yt") : Messages.get(this, "wtomb");
			case SKELETON:
				return Messages.get(this, "skeleton");
			case BLACK:
				return Messages.get(this, "black_chest");
			case TrinketCatalyst:
				return Messages.get(this, "catalyst");
			default:
				return peek().toString();
		}
	}

	public String info(){
		boolean isYTS = level instanceof NormalZeroFiveLevel;
		switch(type){
			case CHEST:case TELECRYSTL:
				return Messages.get(this, "chest_desc");
			case GOLDEN_CHEST:
				return Messages.get(this, "golden_chest_desc");
			case LOCKED_CHEST:
				return Messages.get(this, "locked_chest_desc");
			case GREEN_CHSET:
				return Messages.get(this, "green_chest_desc");
			case CRYSTAL_CHEST:
				if (peek() instanceof Artifact)
					return Messages.get(this, "crystal_chest_desc", Messages.get(this, "artifact") );
				else if (peek() instanceof Wand)
					return Messages.get(this, "crystal_chest_desc", Messages.get(this, "wand") );
				else if (peek() instanceof Ring)
					return Messages.get(this, "crystal_chest_desc", Messages.get(this, "ring") );
				else
					return Messages.get(this, "crystal_chest_desc", Messages.get(this, "unknow") );
			case TOMB:
				return Messages.get(this, "tomb_desc");
			case WHITETOMB:
				return isYTS ? Messages.get(this, "yt_desc") : Messages.get(this, "wtomb_desc");
			case BLACK:
				return Messages.get(this, "black_chest_desc");
			case SKELETON:
				return Messages.get(this, "skeleton_desc");
			case REMAINS:
				if (level.diedname != null) {
					return level.diedname;
				}
				return Messages.get(this, "remains_desc", new Object[0]);

			default:
				String info = peek().info();
				//偷窃失败导致价格翻倍的商店物品，在描述末尾追加商人的警告/禁锢文案
				if (type == Type.FOR_SALE && stealFails > 0){
					info += "\n\n" + Messages.get(this, stealRefused() ? "steal_sealed" : "steal_angry");
				}
				return info;
		}
	}

	private static final String POS		= "pos";
	private static final String SEEN	= "seen";
	private static final String TYPE	= "type";
	private static final String ITEMS	= "items";
	private static final String HAUNTED	= "haunted";

	private static final String AUTO_EXPLORED	= "auto_explored";
	private static final String HIDDEN	= "hidden";
	private static final String STEAL_FAILS	= "steal_fails";
	@SuppressWarnings("unchecked")
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		pos = bundle.getInt( POS );
		seen = bundle.getBoolean( SEEN );
		type = Type.valueOf( bundle.getString( TYPE ) );
		
		items = new LinkedList<>((Collection<Item>) ((Collection<?>) bundle.getCollection(ITEMS)));
		items.removeAll(Collections.singleton(null));
		
		//remove any document pages that either don't exist anymore or that the player already has
		for (Item item : items.toArray(new Item[0])){
			if (item instanceof DocumentPage
					&& ( !((DocumentPage) item).document().pageNames().contains(((DocumentPage) item).page())
					||    ((DocumentPage) item).document().isPageFound(((DocumentPage) item).page()))){
				items.remove(item);
			}
			if (item instanceof Guidebook && Document.ADVENTURERS_GUIDE.isPageRead(0)){
				items.remove(item);
			}
		}
		
		haunted = bundle.getBoolean( HAUNTED );

		//SPD
		autoExplored = bundle.getBoolean( AUTO_EXPLORED );
		hidden = bundle.getBoolean( HIDDEN );
		stealFails = bundle.contains( STEAL_FAILS ) ? bundle.getInt( STEAL_FAILS ) : 0;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put( POS, pos );
		bundle.put( SEEN, seen );
		bundle.put( TYPE, type.toString() );
		bundle.put( ITEMS, items );
		bundle.put( HAUNTED, haunted );

		//SPD
		bundle.put( AUTO_EXPLORED, autoExplored );
		bundle.put( HIDDEN, hidden );
		bundle.put( STEAL_FAILS, stealFails );
	}
	
}
