package com.shatteredpixel.shatteredpixeldungeon.items.thanks;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.journal.Journal;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

/**
 * 图鉴补偿物品：使用后补全冒险指南与炼金指南的记录。
 *
 * <p>只补 Document 中的 ADVENTURERS_GUIDE 与 ALCHEMY_GUIDE，
 * 不包含怪物图鉴（Bestiary）与区域志页面。</p>
 */
public class GuideRestoreScroll extends Item implements Item.ThanksItem {

	public static final String AC_USE = "USE";

	{
		image = ItemSpriteSheet.ALCH_PAGE;
		defaultAction = AC_USE;

		unique = true;
		bones = false;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_USE );
		return actions;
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
	public Item identify( boolean byHero ) {
		return this;
	}

	@Override
	public int value() {
		return 0;
	}

	@Override
	public void execute( Hero hero, String action ) {
		if (action.equals( AC_USE )) {
			Document.unlockGuides();
			Journal.saveGlobal( true );

			GLog.p( Messages.get( this, "used" ) );

			detach( hero.belongings.backpack );
			updateQuickslot();
		} else {
			super.execute( hero, action );
		}
	}
}
