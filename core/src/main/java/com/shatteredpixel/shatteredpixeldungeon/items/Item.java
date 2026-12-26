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

package com.shatteredpixel.shatteredpixeldungeon.items;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Conducts;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.DailyTracker;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Degrade;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.status.ScoreBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.GameAPI;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.TippedDart;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.PreviewMode;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class Item implements Bundlable {

	public boolean noTRScroll = false;

	public interface AnimationItem{}

	public interface ThanksItem{}

	public interface LengedsItem {
		default String lengedsDesc() {
			return Messages.get(this, "xdesc");
		}
	}

	public boolean OnlyAllSearch = false;

	public String anonymousName() {
		return "ITEM_NAME_ANONYMOUS";
	}
	public void getCurse(boolean extraEffect){
		cursed=cursedKnown=true;
	}

	@Override
	public String toString() {

		String name = name();

		if (visiblyUpgraded() != 0)
			name = Messages.format( TXT_TO_STRING_LVL, name, visiblyUpgraded()  );

		if (quantity > 1)
			name = Messages.format( TXT_TO_STRING_X, name, quantity );

		return name;

	}

	protected static final String TXT_TO_STRING_LVL		= "%s %+d";
	protected static final String TXT_TO_STRING_X		= "%s x%d";
	
	protected static final float TIME_TO_THROW		= 1.0f;
	protected static final float TIME_TO_PICK_UP	= 1.0f;
	protected static final float TIME_TO_DROP		= 1.0f;
	
	public static final String AC_DROP		= "DROP";
	public static final String AC_THROW		= "THROW";
	
	public String defaultAction;
	public boolean usesTargeting;

	public boolean curseInfusionBonus = false;

	//TODO should these be private and accessed through methods?
	public int image = 0;
	public int icon = -1; //used as an identifier for items with randomized images


	
	public boolean stackable = false;
	public int quantity = 1;
	public boolean dropsDownHeap = false;
	
	public int level = 0;

	public boolean levelKnown = false;
	// 为真表示被诅咒，假则未被诅咒
	public boolean cursed;

	public boolean windowsBuy;


	public boolean cursedKnown;
	
	// Unique items persist through revival
	public boolean unique = false;

	// These items are preserved even if the hero's inventory is lost via unblessed ankh
	// this is largely set by the resurrection window, items can override this to always be kept
	public boolean keptThoughLostInvent = false;

	// whether an item can be included in heroes remains
	public boolean bones = false;

	/**
	 * 动态组
	 */
	public boolean animation;
	public boolean noUpgrade = false;

	/**
	 * 联机联合对抗：该地面物品是“队伍份额”。
	 * 每名在场玩家都可以领取一份，原物品堆保留给其他人，直到所有在场玩家都领取。
	 */
	public boolean mpPartyShare = false;

	/** 已领取该份额的玩家 UUID，分号分隔（仅房主维护，随物品 bundle 持久化）。 */
	public String mpPartyClaimedBy = "";

	/** 联机商店：每个玩家限购一份的物品，已购买玩家的 UUID（分号分隔）。 */
	public String mpShopClaimedBy = "";

	public boolean animationToidle = false;
	public String animationTotalFrame;
	public int animationWidth;
	public int animationHeight;
	public int animationSpeed;

	{
		 animation = false;
	}

	/**
	 *
	 * @param itemSprite
	 */
    public void frames(ItemSprite itemSprite){

	}
	
	public static final Comparator<Item> itemComparator = new Comparator<Item>() {
		@Override
		public int compare( Item lhs, Item rhs ) {
			return Generator.Category.order( lhs ) - Generator.Category.order( rhs );
		}
	};
	
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = new ArrayList<>();
		actions.add( AC_DROP );
		actions.add( AC_THROW );
		return actions;
	}
	/**
	 * 返回该物品可以在快捷栏中作为“主动技能”使用的 action 列表。
	 * 该方法会调用 actions(hero)，因此：
	 * - 决斗家装备近战武器时，MeleeWeapon.actions() 才会加入 AC_ABILITY；
	 * - 非决斗家不会把武技算作快捷栏技能；
	 * - LegendWeapon 等物品自带的主动技能仍会正常保留。
	 */
	public ArrayList<String> quickslotActions(Hero hero) {
		ArrayList<String> result = new ArrayList<>();

		for (String action : actions(hero)) {
			// 过滤通用物品动作：
			// DROP  丢弃
			// THROW 投掷
			// EQUIP 装备
			// UNEQUIP 卸下
			if (action.equals(AC_DROP)
					|| action.equals(AC_THROW)
					|| action.equals(EquipableItem.AC_EQUIP)
					|| action.equals(EquipableItem.AC_UNEQUIP)) {
				continue;
			}

			// 避免同一个 action 被重复加入列表
			if (!result.contains(action)) {
				result.add(action);
			}
		}

		return result;
	}
	/**
	 * 解析快捷栏中保存的动作在当前状态下应该执行哪个 action。
	 * 状态会变化的物品可以重写这个方法，
	 * 把同一个技能逻辑的不同状态动作互相兼容。
	 */
	public String resolveQuickslotAction(
			String savedAction,
			ArrayList<String> currentActions
	) {
		if (savedAction != null && currentActions.contains(savedAction)) {
			return savedAction;
		}

		return null;
	}

	public String actionName(String action, Hero hero){
		return Messages.get(this, "ac_" + action);
	}

	public boolean doPickUp(Hero hero) {
		return doPickUp( hero, hero.pos );
	}

	public boolean doPickUp(Hero hero, int pos) {
		DailyTracker.onPickup(hero, this, pos);
		//全面搜查
		if(hero.buff(ScoreBuff.class)!=null && Dungeon.hero != null && OnlyAllSearch){
			GameScene.pickUp( this, pos );
			Sample.INSTANCE.play( Assets.Sounds.ITEM );
			hero.spendAndNext( TIME_TO_PICK_UP );
			ScoreBuff buff = hero.buff(ScoreBuff.class);
			int score = value()/2;
			hero.sprite.showStatus(Window.Pink_COLOR, "+"+score);
			buff.addScore(score);
			OnlyAllSearch = false;
			return true;
		} else if (collect( hero.belongings.backpack )) {
			GameScene.pickUp( this, pos );
			Sample.INSTANCE.play( Assets.Sounds.ITEM );
			hero.spendAndNext( TIME_TO_PICK_UP );
			return true;
		} else {
			return false;
		}
    }
	
	public void doDrop( Hero hero ) {
		DailyTracker.onDrop(hero, this, false);
		hero.spendAndNext(TIME_TO_DROP);
		int pos = hero.pos;
		Item dropped = detachAll(hero.belongings.backpack);
		// 大同步线：访客的掉落由 Level.drop 统一登记到房主（见 Level.drop）。
		Dungeon.level.drop(dropped, pos).sprite.drop(pos);
	}

	/**
	 * 放下指定数量（可堆叠物品用）：只取走 qty 个，剩余数量留在背包里。
	 * qty &gt;= 当前数量时等价于全部放下。
	 */
	public void doDrop( Hero hero, int qty ) {
		if (hero == null) return;
		int max = quantity();
		if (qty <= 0) return;
		if (qty >= max || !stackable) {
			doDrop(hero);
			return;
		}
		Item dropped = split(qty);
		if (dropped == null) {
			doDrop(hero);
			return;
		}
		hero.spendAndNext(TIME_TO_DROP);
		updateQuickslot();
		// 大同步线：访客的掉落由 Level.drop 统一登记到房主（见 Level.drop）。
		Dungeon.level.drop(dropped, hero.pos).sprite.drop(hero.pos);
	}

	//resets an item's properties, to ensure consistency between runs
	public void reset(){
		keptThoughLostInvent = false;
	}

	public boolean keptThroughLostInventory(){
		return keptThoughLostInvent;
	}

	public void doThrow( Hero hero ) {
		DailyTracker.onDrop(hero, this, true);
		GameScene.selectCell(thrower);
	}
	
	public void execute( Hero hero, String action ) {

		GameScene.cancel();
		curUser = hero;
		curItem = this;
		
		if (action.equals( AC_DROP )) {

			if (hero.belongings.backpack.contains(this) || isEquipped(hero)) {
				// 可堆叠且数量 > 1：弹出二级菜单询问要放下的数量；单个物品保持直接放下。
				// 子类重写了 doDrop(Hero) 的特殊物品（如蜜罐碎片/仪式蜡烛）保留原行为。
				boolean customDrop = false;
				try {
					customDrop = getClass().getMethod("doDrop", Hero.class)
							.getDeclaringClass() != Item.class;
				} catch (Throwable ignored) {}
				if (stackable && quantity() > 1 && !customDrop) {
					GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows
							.WndDropQuantity(hero, this));
				} else {
					doDrop(hero);
				}
			}

		} else if (action.equals( AC_THROW )) {
			
			if (hero.belongings.backpack.contains(this) || isEquipped(hero)) {
				doThrow(hero);
			}
			
		}
	}

	//can be overridden if default action is variable
	public String defaultAction(){
		return defaultAction;
	}

	public void execute( Hero hero ) {
		String action = defaultAction();
		if (action != null) {
			execute(hero, defaultAction());
		}
	}
	
	protected void onThrow( int cell ) {
		Heap heap = Dungeon.level.drop( this, cell );
		if (!heap.isEmpty()) {
			heap.sprite.drop( cell );
		}

	}
	
	//takes two items and merges them (if possible)
	public Item merge( Item other ){
		if (other == this) return this;   // 防止同一对象自合并导致数量翻倍
		if (isSimilar( other )){
			quantity += other.quantity;
			other.quantity = 0;
		}
		return this;
	}
	
	public boolean collect( Bag container ) {

		if (quantity <= 0){
			return true;
		}

		ArrayList<Item> items = container.items;

		if (items.contains( this )) {
			return true;
		}

		for (Item item:items) {
			if (item instanceof Bag && ((Bag)item).canHold( this )) {
				if (collect( (Bag)item )){
					return true;
				}
			}
		}

		if (!container.canHold(this)){
			return false;
		}
		
		if (stackable) {
			for (Item item:items) {
				if (isSimilar( item )) {
					item.merge( this );
					item.updateQuickslot();
					// 预览他人英雄时会重走物品恢复流程：不能把对方的物品
					// 当成本机拾取（会解锁徽章/天赋/图鉴）。
					if (!PreviewMode.active() && hero != null && hero.isAlive()) {
						Badges.validateItemLevelAquired( this );
						Talent.onItemCollected(hero, item);
						if (isIdentified()) Catalog.setSeen(getClass());
					}
					if (TippedDart.lostDarts > 0){
						Dart d = new Dart();
						d.quantity(TippedDart.lostDarts);
						TippedDart.lostDarts = 0;
						if (!d.collect()){
							//have to handle this in an actor as we can't manipulate the heap during pickup
							Actor.add(new Actor() {
								{ actPriority = VFX_PRIO; }
								@Override
								protected boolean act() {
									Dungeon.level.drop(d, hero.pos).sprite.drop();
									Actor.remove(this);
									return true;
								}
							});
						}
					}
					return true;
				}
			}
		}

		if (!PreviewMode.active() && hero != null && hero.isAlive()) {
			Badges.validateItemLevelAquired( this );
			Talent.onItemCollected( hero, this );
			if (isIdentified()) Catalog.setSeen(getClass());
		}

		items.add( this );
		if (!PreviewMode.active()) {
			Dungeon.quickslot.replacePlaceholder(this);
		}
		Collections.sort( items, itemComparator );
		updateQuickslot();
		return true;

	}
	
	public boolean collect() {
		return collect( Dungeon.hero.belongings.backpack );
	}
	
	//returns a new item if the split was sucessful and there are now 2 items, otherwise null
	public Item split( int amount ){
		if (amount <= 0 || amount >= quantity()) {
			return null;
		} else {
			//pssh, who needs copy constructors?
			Item split = Reflection.newInstance(getClass());
			
			if (split == null){
				return null;
			}
			
			Bundle copy = new Bundle();
			this.storeInBundle(copy);
			split.restoreFromBundle(copy);
			split.quantity(amount);
			quantity -= amount;
			
			return split;
		}
	}

	public Item duplicate(){
		Item dupe = Reflection.newInstance(getClass());
		if (dupe == null){
			return null;
		}
		Bundle copy = new Bundle();
		this.storeInBundle(copy);
		dupe.restoreFromBundle(copy);
		return dupe;
	}
	
	public final Item detach( Bag container ) {
		
		if (quantity <= 0) {
			
			return null;
			
		} else
		if (quantity == 1) {

			if (stackable){
				Dungeon.quickslot.convertToPlaceholder(this);
			}

			return detachAll( container );
			
		} else {
			
			
			Item detached = split(1);
			updateQuickslot();
			if (detached != null) detached.onDetach( );
			return detached;
			
		}
	}
	
	public final Item detachAll( Bag container ) {
		Dungeon.quickslot.clearItem( this );

		for (Item item : container.items) {
			if (item == this) {
				container.items.remove(this);
				item.onDetach();
				container.grabItems(); //try to put more items into the bag as it now has free space
				updateQuickslot();
				return this;
			} else if (item instanceof Bag) {
				Bag bag = (Bag)item;
				if (bag.contains( this )) {
					return detachAll( bag );
				}
			}
		}

		updateQuickslot();
		return this;
	}
	
	public boolean isSimilar( Item item ) {
		return getClass() == item.getClass();
	}

	//快捷栏占位符匹配规则，默认与 isSimilar 一致，可被子类覆写以放宽/收紧回填条件
	public boolean quickslotSimilar( Item item ) {
		return isSimilar( item );
	}

	protected void onDetach(){}

	//returns the true level of the item, ignoring all modifiers aside from upgrades
	public final int trueLevel(){
		return level;
	}

	//returns the persistant level of the item, only affected by modifiers which are persistent (e.g. curse infusion)
	public int level(){
		return level;
	}
	
	//returns the level of the item, after it may have been modified by temporary boosts/reductions
	//note that not all item properties should care about buffs/debuffs! (e.g. str requirement)
	public int buffedLvl(){
		//only the hero can be affected by Degradation
		if (Dungeon.hero != null && Dungeon.hero.buff( Degrade.class ) != null
			&& (isEquipped( Dungeon.hero ) || Dungeon.hero.belongings.contains( this ))) {
			return Degrade.reduceLevel(level());
		} else {
			return level();
		}
	}

	public void level( int value ){
		level = value;

		updateQuickslot();
	}
	
	public Item upgrade() {
		
		this.level++;

		updateQuickslot();
		
		return this;
	}
	
	final public Item upgrade( int n ) {
		for (int i=0; i < n; i++) {
			upgrade();
		}
		
		return this;
	}
	
	public Item degrade() {
		
		this.level--;
		
		return this;
	}
	
	final public Item degrade( int n ) {
		for (int i=0; i < n; i++) {
			degrade();
		}
		
		return this;
	}
	
	public int visiblyUpgraded() {
		return levelKnown ? level() : 0;
	}

	public int buffedVisiblyUpgraded() {
		return levelKnown ? buffedLvl() : 0;
	}
	
	public boolean visiblyCursed() {
		return cursed && cursedKnown;
	}
	
	public boolean isUpgradable() {
		return true;
	}
	
	public boolean isIdentified() {
		return levelKnown && cursedKnown;
	}
	
	public boolean isEquipped( Hero hero ) {
		return false;
	}

	public final Item identify(){
		return identify(true);
	}

	public Item identify( boolean byHero ) {

		if (byHero && hero != null && hero.isAlive()){
			Catalog.setSeen(getClass());
			//if (!isIdentified()) Talent.onItemIdentified(hero, this);
		}

		levelKnown = true;
		cursedKnown = true;
		Item.updateQuickslot();
		
		return this;
	}
	
	public void onHeroGainExp( float levelPercent, Hero hero ){
		//do nothing by default
	}
	
	public static void evoke( Hero hero ) {
		hero.sprite.emitter().burst( Speck.factory( Speck.EVOKE ), 5 );
	}

	public String title() {

		String name = name();

		if (visiblyUpgraded() != 0)
			name = Messages.format( TXT_TO_STRING_LVL, name, visiblyUpgraded()  );

		if (quantity > 1)
			name = Messages.format( TXT_TO_STRING_X, name, quantity );

		return name;

	}
	
	public String name() {
		return trueName();
	}
	
	public final String trueName() {
		return Messages.get(this, "name");
	}
	
	public int image() {
		return image;
	}
	
	public ItemSprite.Glowing glowing() {
		return null;
	}

	public Emitter emitter() { return null; }
	
	public String info() {

		String info = desc();

		if (Dungeon.hero != null) {
			Notes.CustomRecord note;
			if (this instanceof EquipableItem) {
				note = Notes.findCustomRecord(((EquipableItem) this).customNoteID);
			} else {
				note = Notes.findCustomRecord(getClass());
			}
			if (note != null){
				info = Messages.get(this, "custom_note", note.title()) + "\n\n" + info;
			}
		}

		//仅开发者模式(Conducts.Conduct.DEV)下追加的调试描述,子类重写 devDesc() 提供文本
		if (Dungeon.isDLC(Conducts.Conduct.DEV)){
			String dev = devDesc();
			if (!dev.isEmpty()){
				info += "\n\n" + dev;
			}
		}

		return info;
	}

	//仅开发者模式下显示在描述末尾的调试文本,默认为空,子类重写后才会显示
	public String devDesc() {
		return Messages.get(this, "dev_desc");
	}
	
	public String desc() {
		return Messages.get(this, "desc");
	}
	
	public int quantity() {
		return quantity;
	}
	
	public Item quantity( int value ) {
		quantity = value;
		return this;
	}

	//item's value in gold coins
	public int value() {
		return 0;
	}

	//item's value in gold coins
	public int iceCoinValue() {
		return 0;
	}

	public int RushValue() {
		return (quantity + level) + Dungeon.depth/10;
	}

	//item's value in energy crystals
	public int energyVal() {
		return 0;
	}
	
	public Item virtual(){
		Item item = Reflection.newInstance(getClass());
		if (item == null) return null;
		
		item.quantity = 0;
		item.level = level;
		return item;
	}
	
	public Item random() {
		Item item = this;
		GameAPI.CodeCallback_OnItemCreation( item );
		return item;
	}
	
	public String status() {
		return quantity != 1 ? Integer.toString( quantity ) : null;
	}
	public String extraStatus() {return null;}

	public static void updateQuickslot() {
		GameScene.updateItemDisplays = true;
	}
	
	private static final String QUANTITY		= "quantity";
	private static final String LEVEL			= "level";
	private static final String LEVEL_KNOWN		= "levelKnown";
	private static final String CURSED			= "cursed";
	private static final String CURSED_KNOWN	= "cursedKnown";
	private static final String QUICKSLOT		= "quickslotpos";
	private static final String KEPT_LOST       = "kept_lost";
	private static final String PRESERVE_SEALED = "preserve_sealed";

	private static final String ANLIX       = "anlix";

	private static final String WINDOWSBUY       = "windowsbuy";

	public static final String ALLSEARCH = "allsearch";

	private static final String QUICKSLOTS = "quickslots";
	private static final String MP_PARTY_SHARE = "mp_party_share";
	private static final String MP_PARTY_CLAIMED = "mp_party_claimed";
	private static final String MP_SHOP_CLAIMED = "mp_shop_claimed";
	
	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put( QUANTITY, quantity );
		bundle.put( LEVEL, level );
		bundle.put( LEVEL_KNOWN, levelKnown );
		bundle.put( CURSED, cursed );

		bundle.put( WINDOWSBUY, windowsBuy );

		bundle.put( CURSED_KNOWN, cursedKnown );
		// 获取该物品当前占用的全部快捷栏槽位
		ArrayList<Integer> positions = Dungeon.quickslot.getSlots(this);
		// 没有放入快捷栏时，不保存位置字段
		if (!positions.isEmpty()) {
			int[] positionArray = new int[positions.size()];

			for (int i = 0; i < positions.size(); i++) {
				positionArray[i] = positions.get(i);
			}

			// 新存档保存全部快捷栏位置
			bundle.put(QUICKSLOTS, positionArray);

			// 旧字段保存第一个位置，兼容旧读取逻辑
			bundle.put(QUICKSLOT, positionArray[0]);
		}
		bundle.put( KEPT_LOST, keptThoughLostInvent );
		bundle.put(PRESERVE_SEALED, preserveOnSealedResurrect);

		bundle.put(ANLIX,animation);

		bundle.put("NOUP",noUpgrade);

		bundle.put(ALLSEARCH,OnlyAllSearch);

		if (mpPartyShare) {
			bundle.put(MP_PARTY_SHARE, true);
			bundle.put(MP_PARTY_CLAIMED, mpPartyClaimedBy == null ? "" : mpPartyClaimedBy);
		}
		if (mpShopClaimedBy != null && !mpShopClaimedBy.isEmpty()) {
			bundle.put(MP_SHOP_CLAIMED, mpShopClaimedBy);
		}
	}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		quantity	= bundle.getInt( QUANTITY );
		levelKnown	= bundle.getBoolean( LEVEL_KNOWN );
		cursedKnown	= bundle.getBoolean( CURSED_KNOWN );

		windowsBuy	= bundle.getBoolean( WINDOWSBUY );
		
		int level = bundle.getInt( LEVEL );
		if (level > 0) {
			upgrade( level );
		} else if (level < 0) {
			degrade( -level );
		}
		
		cursed	= bundle.getBoolean( CURSED );

		//only want to populate slot on first load.
		if (hero == null) {
			int[] positions;

			if (bundle.contains(QUICKSLOTS)) {
				// 新存档：恢复该物品占用的全部快捷栏位置
				positions = bundle.getIntArray(QUICKSLOTS);
			} else if (bundle.contains(QUICKSLOT)) {
				// 旧存档只有一个快捷栏位置
				positions = new int[]{
						bundle.getInt(QUICKSLOT)
				};
			} else {
				positions = new int[0];
			}

			// 兼容异常或损坏的数组
			if (positions == null) {
				positions = new int[0];
			}

			// 恢复物品到所有原快捷栏位置
			for (int slot : positions) {
				Dungeon.quickslot.setSlotPreservingAction(slot, this);
			}
		}

		keptThoughLostInvent = bundle.getBoolean( KEPT_LOST );
		preserveOnSealedResurrect = !bundle.contains(PRESERVE_SEALED) || bundle.getBoolean(PRESERVE_SEALED);

		animation = bundle.getBoolean(ANLIX);

		noUpgrade = bundle.getBoolean("NOUP");

		OnlyAllSearch = bundle.getBoolean(ALLSEARCH);

		mpPartyShare = bundle.getBoolean(MP_PARTY_SHARE);
		mpPartyClaimedBy = bundle.getString(MP_PARTY_CLAIMED);
		if (mpPartyClaimedBy == null) mpPartyClaimedBy = "";
		mpShopClaimedBy = bundle.getString(MP_SHOP_CLAIMED);
		if (mpShopClaimedBy == null) mpShopClaimedBy = "";
	}

	public int targetingPos( Hero user, int dst ){
		return throwPos( user, dst );
	}

	public int throwPos( Hero user, int dst){
		return new Ballistica( user.pos, dst, Ballistica.PROJECTILE ).collisionPos;
	}

	public void throwSound(){
		Sample.INSTANCE.play(Assets.Sounds.MISS, 0.6f, 0.6f, 1.5f);
	}

	public void cast( final Hero user, final int dst ) {

		final int cell = throwPos( user, dst );
		// 投掷/射箭动作：立即标记为远程，供双形态皮肤在投出瞬间切到持弓帧
		if (user instanceof Hero) {
			((Hero) user).lastAttackRanged = true;
		}
		user.sprite.zap( cell );
		user.busy();
		throwSound();

		Char enemy = Actor.findChar( cell );
		QuickSlotButton.target(enemy);

		final float delay = castDelay(user, dst);

		// 联机：队友的 GuestHeroProxy 只有不可见的占位精灵（SheepSprite），
		// 用它做投掷终点会让投掷动画飞向 (0,0) 等错误方向。此时改用格子坐标，
		// 实际伤害/命中仍由 onThrow(cell) 结算。
		boolean aimAtSprite = enemy != null && enemy.sprite != null
				&& !(enemy instanceof com.shatteredpixel.shatteredpixeldungeon.multiplayer.GuestHeroProxy);
		if (aimAtSprite) {
			((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
					reset(user.sprite,
							enemy.sprite,
							this,
							new Callback() {
								@Override
								public void call() {
									curUser = user;
									Item i = Item.this.detach(user.belongings.backpack);
									if (i != null) i.onThrow(cell);
									if (curUser.hasTalent(Talent.IMPROVISED_PROJECTILES)
											&& !(Item.this instanceof MissileWeapon)
											&& curUser.buff(Talent.ImprovisedProjectileCooldown.class) == null){
										if (enemy != null && enemy.alignment != curUser.alignment){
											Sample.INSTANCE.play(Assets.Sounds.HIT);
											Buff.affect(enemy, Blindness.class, 1f + curUser.pointsInTalent(Talent.IMPROVISED_PROJECTILES));
											Buff.affect(curUser, Talent.ImprovisedProjectileCooldown.class, 50f);
										}
									}
									user.spendAndNext(delay);
								}
							});
		} else {
			((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
					reset(user.sprite,
							cell,
							this,
							new Callback() {
								@Override
								public void call() {
									curUser = user;
									Item i = Item.this.detach(user.belongings.backpack);
									if (i != null) i.onThrow(cell);
									user.spendAndNext(delay);
								}
							});
		}
	}
	
	public float castDelay( Char user, int dst ){
		return TIME_TO_THROW;
	}
	
	public static Hero curUser = null;
	protected static Item curItem = null;
	protected static CellSelector.Listener thrower = new CellSelector.Listener() {

		@Override
		public void onSelect( Integer target ) {

			if (target != null) {
				curItem.cast( curUser, target );
			}
		}
		@Override
		public String prompt() {
			return Messages.get(Item.class, "prompt");
		}
	};
	//标记物品在重置楼层后要不要保留（目前主要服务于4-B,8-B的6选3房间）
	private boolean preserveOnSealedResurrect = true;

	public boolean preserveOnSealedResurrect() {
		return preserveOnSealedResurrect;
	}

	public Item noPreserveOnSealedResurrect() {
		preserveOnSealedResurrect = false;
		return this;
	}

	/**
	 * “使用时选择”模式下是否跳过快捷栏技能菜单，
	 * 直接执行物品的 defaultAction()。
	 * 默认返回 false，因此不会改变普通多技能物品的行为。
	 * 只有确实需要一键使用的物品才重写为 true。
	 */
	public boolean useDefaultQuickslotAction(Hero hero) {
		return false;
	}
}
