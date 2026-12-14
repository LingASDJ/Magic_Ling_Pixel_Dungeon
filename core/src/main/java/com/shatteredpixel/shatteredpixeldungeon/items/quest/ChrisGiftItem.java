package com.shatteredpixel.shatteredpixeldungeon.items.quest;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

/** choco 的委托物品，由任务怪 ChrisGift 固定掉落，也可通过测试模式杂物生成器获取。 */
public class ChrisGiftItem extends Item {

    public static final String AC_UNWRAP = "UNWRAP";

    {
        image = ItemSpriteSheet.CHRIS_GIFT;
        unique = true;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(AC_UNWRAP);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);
        if (action.equals(AC_UNWRAP)) {
            detach(hero.belongings.backpack);
            GLog.i(Messages.get(this, "empty"));
            hero.spendAndNext(1f);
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
}
