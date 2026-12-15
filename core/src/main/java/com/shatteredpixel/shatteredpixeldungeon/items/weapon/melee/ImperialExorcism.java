package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class ImperialExorcism extends MeleeWeapon {

    {
        tier = 1;
        image = ItemSpriteSheet.IMPRIA_EXORCISM;
        unique = true;
    }

    @Override
    public int min(int lvl) {
        return 2 + lvl;
    }
    @Override
    public int max(int lvl) {
        return 7 + lvl * 3;
    }

    // ---------------------------------------------------------------
    // 特效：本体与「嵌入它的宿主武器」共用同一套判定
    // ---------------------------------------------------------------

    /** 这把武器是否携带御前除魔（本体，或被转移后的宿主武器）。 */
    public static boolean isImperial( KindOfWeapon weapon ){
        return weapon instanceof ImperialExorcism
                || (weapon instanceof Weapon && ((Weapon) weapon).hasImperialBlade());
    }

    /** 取出提供特效的魔剑：本体就是自己，宿主则取体内那把。 */
    public static ImperialExorcism bladeOf( KindOfWeapon weapon ){
        if (weapon instanceof ImperialExorcism) {
            return (ImperialExorcism) weapon;
        }
        if (weapon instanceof Weapon) {
            return ((Weapon) weapon).imperialBlade();
        }
        return null;
    }

    /**
     * 目标处于冻伤或冻结状态时的额外伤害修正。
     * 返回 0 表示不触发；等级取当前挥动的武器的等级。
     */
    public static int coldBonusDamage( KindOfWeapon weapon, Char defender ){
        if (bladeOf(weapon) == null || defender == null) {
            return 0;
        }
        if (defender.buff(Chill.class) == null && defender.buff(Frost.class) == null) {
            return 0;
        }
        return Random.IntRange(1, 3 + Math.max(0, weapon.buffedLvl()));
    }

    @Override
    public int image() {
        if (Dungeon.hero != null
                && Dungeon.hero.heroClass == HeroClass.SPELLSWORD) {

            if (Dungeon.hero.subClass == HeroSubClass.ARCANE_SWORD_SAINT) {
                return ItemSpriteSheet.IMPRIA_EXORCISM1;
            }

            if (Dungeon.hero.subClass == HeroSubClass.OVERLIMIT_MAGIC_WARRIOR) {
                return ItemSpriteSheet.IMPRIA_EXORCISM2;
            }
        }

        return ItemSpriteSheet.IMPRIA_EXORCISM;
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc", 3+buffedLvl());
    }

    // ---------------------------------------------------------------
    // 转移：参考破损纹章，整把剑收进宿主武器体内
    // ---------------------------------------------------------------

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
            return Messages.get(this, "ac_transfer");
        return super.actionName(action, hero);
    }

    @Override
    public void execute(final Hero hero, String action) {
        super.execute(hero, action);
        if (!action.equals(AC_TRANSFER)) return;

        GameScene.selectItem(new WndBag.ItemSelector() {
            @Override public String textPrompt() {
                return Messages.get(ImperialExorcism.class, "ac_transfer_prompt");
            }
            @Override public boolean itemSelectable(Item item) {
                // 只接受近战武器
                return item instanceof MeleeWeapon
                        && item != ImperialExorcism.this
                        && item.isIdentified()
                        && !((Weapon) item).hasImperialBlade();
            }
            @Override public void onSelect(Item item) {
                if (item == null) return;
                Weapon target = (Weapon) item;
                if (target.hasImperialBlade()) {
                    GLog.w(Messages.get(ImperialExorcism.class, "ac_transfer_enchanted"));
                    return;
                }
                transfer(hero, target);
            }
        });
    }

    private void transfer( Hero hero, Weapon target ){
        boolean wasMain = hero.belongings.weapon == this;
        boolean wasSecond = hero.belongings.secondWep == this;

        if (wasMain) hero.belongings.weapon = null;
        if (wasSecond) hero.belongings.secondWep = null;
        detach(hero.belongings.backpack);

        target.embedImperialBlade(this);

        GLog.p(Messages.get(ImperialExorcism.class, "ac_transfer_done"));
        hero.sprite.operate(hero.pos);
        Sample.INSTANCE.play(Assets.Sounds.EVOKE);

        hero.spend(1f);
        hero.busy();
        ActionIndicator.refresh();
    }

}
