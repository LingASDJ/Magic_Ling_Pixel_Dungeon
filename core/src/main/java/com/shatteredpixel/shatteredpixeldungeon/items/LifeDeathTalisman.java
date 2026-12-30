package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ElementalBuff.BaseBuff.DeathBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/**
 * 生死符咒：一次性道具。
 * 使用后使英雄的死亡损伤进度反转（0% 与 100% 互换）。
 *
 * <p>图标：{@link ItemSpriteSheet#LIFE_DEATH_TALISMAN}（items.png 的 QUEST+31 格）。</p>
 */
public class LifeDeathTalisman extends Item {

    public static final String AC_USE = "USE";

    {
        image = ItemSpriteSheet.LIFE_DEATH_TALISMAN;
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
            hero.spend(1f);
            hero.busy();
            hero.sprite.operate(hero.pos);
            Sample.INSTANCE.play(Assets.Sounds.READ);
            int after = DeathBuff.reverse(hero);
            GLog.p(Messages.get(this, "used", after));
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
        return 40 * quantity;
    }
}
