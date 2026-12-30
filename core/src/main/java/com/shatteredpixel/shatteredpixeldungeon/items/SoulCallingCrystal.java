package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostSoul;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/**
 * 招魂水晶：炼金道具，消耗 1 个魂质与 1 点炼金能量合成。
 * 使用后消除 1 层失魂（{@link LostSoul}）。
 * 图标：{@link ItemSpriteSheet#SOUL_CALLING_CRYSTAL}（items.png 的 FOOD+31 格）。
 */
public class SoulCallingCrystal extends Item {

    public static final String AC_USE = "USE";

    {
        image = ItemSpriteSheet.SOUL_CALLING_CRYSTAL;
        defaultAction = AC_USE;
        stackable = true;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(AC_USE);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);
        if (action.equals(AC_USE)) {
            LostSoul target = null;
            for (LostSoul soul : hero.buffs(LostSoul.class)) {
                target = soul;
                break;
            }
            if (target == null) {
                GLog.w(Messages.get(this, "no_lost_soul"));
                return;
            }

            hero.spend(1f);
            hero.busy();
            hero.sprite.operate(hero.pos);
            Sample.INSTANCE.play(Assets.Sounds.READ);
            target.detach();
            BuffIndicator.refreshHero();
            int remain = 0;
            for (LostSoul ignored : hero.buffs(LostSoul.class)) {
                remain++;
            }
            GLog.p(Messages.get(this, "used", remain));
            detach(hero.belongings.backpack);
            updateQuickslot();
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

    @Override
    public int value() {
        return 50 * quantity;
    }

    /** 炼金配方：1 魂质 + 1 炼金能量 → 1 招魂水晶 */
    public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {
        {
            inputs = new Class[]{SoulEssence.class};
            inQuantity = new int[]{1};
            cost = 1;
            output = SoulCallingCrystal.class;
            outQuantity = 1;
        }
    }
}
