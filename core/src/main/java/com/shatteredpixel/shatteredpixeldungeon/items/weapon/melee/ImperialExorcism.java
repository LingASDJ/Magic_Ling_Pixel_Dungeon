package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class ImperialExorcism extends MeleeWeapon {

    {
        tier = 1;
        image = ItemSpriteSheet.IMPRIA_EXORCISM;
    }

    @Override
    public int min(int lvl) {
        return 2 + lvl;
    }
    @Override
    public int max(int lvl) {
        return 7 + lvl * 3;
    }

    // TODO 将此特效提取出来做成可转移的
    @Override
    public int proc(Char attacker, Char defender, int damage) {
        // 目标冻伤或冻结下的武器特效
        if (defender.buff(Chill.class) != null || defender.buff(Frost.class) != null) damage+= Random.Int(1, 3+buffedLvl());
        return super.proc(attacker, defender, damage);
    }

    private static final String AC_TRANSFER = "TRANSFER";

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        if (isIdentified()) actions.add(AC_TRANSFER);
        return actions;
    }

    @Override
    public String actionName(String action, Hero hero) {
        if (action.equals(AC_TRANSFER))
            return Messages.get(this, "ac_transfer");   // 也可不覆写
        return super.actionName(action, hero);          // 默认 Messages.get(this, "ac_" + action)
    }

    @Override
    public void execute(final Hero hero, String action) {
        super.execute(hero, action);                    // 先让 DROP/THROW 等父类分支跑
        if (!action.equals(AC_TRANSFER)) return;

        GameScene.selectItem(new WndBag.ItemSelector() {
            @Override public String textPrompt() {
                return Messages.get(ImperialExorcism.class, "ac_transfer_prompt");
            }
            @Override public boolean itemSelectable(Item item) {
                return item instanceof Weapon
                        && item != ImperialExorcism.this
                        && item.isIdentified();
            }
            @Override public void onSelect(Item item) {
                if (item == null) return;               // 取消
                Weapon target = (Weapon) item;

                if (target.enchantment != null) {
                    GLog.w(Messages.get(ImperialExorcism.class, "ac_transfer_enchanted"));
                }
                else {
                    Enchantment ench = enchantment;
                    boolean infused = curseInfusionBonus;
                    enchant(null);                          // 消除自身的附魔
                    target.enchant(ench);                   // 使目标武器获得附魔
                    target.curseInfusionBonus = infused;    // 诅咒灌注标记
                }
                // TODO 通过标记与buff实现效果的转移
                target.imperialLegacy = true;

                GLog.p(Messages.get(ImperialExorcism.class, "ac_transfer_done"));
                if (hero.belongings.weapon == ImperialExorcism.this) {
                    hero.belongings.weapon = target;
                    target.activate(hero);
                }
                detach(hero.belongings.backpack);
                hero.sprite.operate(hero.pos);
                Sample.INSTANCE.play(Assets.Sounds.EVOKE);
                hero.spend(1f);
                hero.busy();
            }
        });
    }

}
