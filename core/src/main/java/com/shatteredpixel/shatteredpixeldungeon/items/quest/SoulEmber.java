package com.shatteredpixel.shatteredpixeldungeon.items.quest;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.utils.Bundle;

/**
 * 复活祭坛的“魂火”。
 *
 * <p>死亡玩家的灵魂在死亡位置凝聚成魂火，由存活玩家带回商店祭坛。
 * 拾取后权威端会生成护送怪；丢在地上时护送怪改为追魂火落点。</p>
 *
 * <p>暂无专用美术，暂时复用灵魂碎片贴图 + 蓝色发光。</p>
 */
public class SoulEmber extends Item {

	/** 死亡玩家 id（房主为 0）。 */
	public int ownerPlayerId = -1;
	/** 死亡玩家名。 */
	public String ownerName = "";
	/** 死亡位置（用于失败/永久死亡掉落参考）。 */
	public int deathDepth = -1;
	public int deathBranch = -1;
	public int deathPos = -1;
	/** 已经失败的仪式次数（0/1/2）。 */
	public int ritualFailures = 0;

	{
		image = ItemSpriteSheet.SOUL_CRACK_A;
		unique = true;
		stackable = false;
		cursed = false;
		cursedKnown = true;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return new ItemSprite.Glowing(Window.BLUE_COLOR, 3f);
	}

	/** 多人同时死亡时给魂火打上玩家名标签，避免拿错/复活错人。 */
	@Override
	public String name() {
		String n = ownerName == null ? "" : ownerName.trim();
		if (!n.isEmpty()) {
			return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(
					this, "name_with_owner", n);
		}
		return super.name();
	}

	@Override
	public String desc() {
		String n = ownerName == null ? "" : ownerName.trim();
		String base = super.desc();
		if (!n.isEmpty()) {
			return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(
					this, "desc_with_owner", n) + "\n\n" + base;
		}
		return base;
	}

	@Override
	public int value() {
		return 0;
	}

	@Override
	public boolean doPickUp(Hero hero, int pos) {
		// 魂火已归位在祭坛中心：仪式期间不可再被拾取（房主权威端判定）。
		if (Mp.get().isAltarEmberPosLocked(pos)) {
			com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w(
					com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(
							Mp.class, "altar_ember_locked"));
			return false;
		}
		boolean ok = super.doPickUp(hero, pos);
		// 真正的拾取入口是 doPickUp（内部走 collect(Bag)）；只覆写无参 collect()
		// 不会在正常拾取时触发，导致护送怪永远不生成。
		if (ok && hero != null && hero.belongings != null
				&& hero.belongings.contains(this)) {
			Mp.get().onSoulEmberPickedUp(this);
		}
		return ok;
	}

	private static final String OWNER_ID = "owner_player_id";
	private static final String OWNER_NAME = "owner_name";
	private static final String DEATH_DEPTH = "death_depth";
	private static final String DEATH_BRANCH = "death_branch";
	private static final String DEATH_POS = "death_pos";
	private static final String FAILURES = "ritual_failures";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(OWNER_ID, ownerPlayerId);
		bundle.put(OWNER_NAME, ownerName);
		bundle.put(DEATH_DEPTH, deathDepth);
		bundle.put(DEATH_BRANCH, deathBranch);
		bundle.put(DEATH_POS, deathPos);
		bundle.put(FAILURES, ritualFailures);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		ownerPlayerId = bundle.getInt(OWNER_ID);
		ownerName = bundle.getString(OWNER_NAME);
		deathDepth = bundle.getInt(DEATH_DEPTH);
		deathBranch = bundle.getInt(DEATH_BRANCH);
		deathPos = bundle.getInt(DEATH_POS);
		ritualFailures = bundle.getInt(FAILURES);
	}
}
