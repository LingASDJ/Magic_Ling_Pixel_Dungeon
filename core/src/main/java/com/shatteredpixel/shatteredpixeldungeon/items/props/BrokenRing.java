package com.shatteredpixel.shatteredpixeldungeon.items.props;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindofMisc;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.thanks.BrokenRingArmorBind;
import com.shatteredpixel.shatteredpixeldungeon.items.thanks.BrokenRingArtifactBind;
import com.shatteredpixel.shatteredpixeldungeon.items.thanks.BrokenRingMiscBind;
import com.shatteredpixel.shatteredpixeldungeon.items.thanks.BrokenRingRingBind;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class BrokenRing extends Prop {

    {
        rareness = 2;
        kind = 1;
        image = ItemSpriteSheet.BROKEN_RING;
    }

    // ---- 伴生物共用逻辑 ----

    public static final String AC_RELEASE = "RELEASE";

    // 伴生物描述 = 本体描述 + 束缚提示
    public static String bindDesc(Item bound) {
        return (bound != null ? bound.desc() : "") + "\n\n"
                + Messages.get(BrokenRing.class, "bound_desc");
    }

    // 伴生物唯一的动作按钮文本
    public static String bindActionName(String action) {
        if (action.equals(AC_RELEASE)) return Messages.get(BrokenRing.class, "ac_release");
        return null;
    }

    // 判断是否为伴生物：伴生物不参与嬗变等卷轴交互
    public static boolean isBind(Item item) {
        return item instanceof BrokenRingArmorBind
                || item instanceof BrokenRingArtifactBind
                || item instanceof BrokenRingRingBind
                || item instanceof BrokenRingMiscBind;
    }

    // 自动封锁：把装备从栏位卸下交给伴生物，但不消耗英雄的回合。
    // 自动封锁发生在英雄行动流程中，若这里调用会 spend 的普通 doUnequip，
    // 每次封锁都会白送敌人一回合，极端情况下会被连续攻击。
    public static void unequipSilently(Hero hero, EquipableItem item) {
        if (item == null) return;

        float timeBefore = hero.cooldown();
        boolean wasCursed = item.cursed;
        item.cursed = false;
        try {
            item.doUnequip(hero, false, false);
        } finally {
            item.cursed = wasCursed;
            // doUnequip(..., single=false) 只调用 hero.spend()，把这段时间补回来即可。
            hero.spendConstant(timeBefore - hero.cooldown());
        }
    }

    // 玩家点“卸下以解除束缚”：本体收回背包；背包满了则掉在地上
    public static void releaseBind(Hero hero, Item bind) {
        Item real = takeBound(hero, bind);
        if (real == null) return;

        if (!real.collect()) {
            Dungeon.level.drop(real, hero.pos).sprite.drop();
        }
    }

    // 血量恢复自动解除：不耗回合，直接放回栏位并恢复效果
    public static void releaseBindSilent(Hero hero, Item bind) {
        Item real = takeBound(hero, bind);
        if (real == null) return;

        if (real instanceof Armor) {
            hero.belongings.armor = (Armor) real;
        } else if (real instanceof Artifact) {
            hero.belongings.artifact = (Artifact) real;
        } else if (real instanceof Ring) {
            hero.belongings.ring = (Ring) real;
        } else if (real instanceof KindofMisc) {
            hero.belongings.misc = (KindofMisc) real;
        }

        // 恢复效果：戒指挂回 RingBuff、神器挂回被动、护甲挂回护甲 buff（通用装备是空实现）
        ((EquipableItem) real).activate(hero);
        if (real instanceof Armor) {
            ((HeroSprite) hero.sprite).updateArmor();
        }
    }

    // 嬗变时解封：破碎之环要被嬗变掉之前，把仍处于封锁状态的装备全部还回去。
    // 注意要按“伴生物所在的栏位”还原，而不是按“本体类型”还原：
    // 通用栏位里的本体可能是一只戒指/神器，按类型塞回戒指栏会覆盖那个栏位上原本的装备。
    // 本体意外为空时把伴生物原样留下，宁可继续被束缚也不能把物品弄丢。
    public static void releaseAll(Hero hero) {
        if (hero == null || hero.belongings == null) return;

        if (hero.belongings.misc instanceof BrokenRingMiscBind) {
            BrokenRingMiscBind bind = (BrokenRingMiscBind) hero.belongings.misc;
            hero.belongings.misc = null;
            if (bind.bound != null) {
                hero.belongings.misc = bind.bound;
                bind.bound.activate(hero);
            } else {
                hero.belongings.misc = bind;
            }
        }

        if (hero.belongings.artifact instanceof BrokenRingArtifactBind) {
            BrokenRingArtifactBind bind = (BrokenRingArtifactBind) hero.belongings.artifact;
            hero.belongings.artifact = null;
            if (bind.bound != null) {
                hero.belongings.artifact = bind.bound;
                bind.bound.activate(hero);
            } else {
                hero.belongings.artifact = bind;
            }
        }

        if (hero.belongings.ring instanceof BrokenRingRingBind) {
            BrokenRingRingBind bind = (BrokenRingRingBind) hero.belongings.ring;
            hero.belongings.ring = null;
            if (bind.bound != null) {
                hero.belongings.ring = bind.bound;
                bind.bound.activate(hero);
            } else {
                hero.belongings.ring = bind;
            }
        }

        if (hero.belongings.armor instanceof BrokenRingArmorBind) {
            BrokenRingArmorBind bind = (BrokenRingArmorBind) hero.belongings.armor;
            hero.belongings.armor = null;
            if (bind.bound != null) {
                hero.belongings.armor = bind.bound;
                bind.bound.activate(hero);
                if (hero.sprite instanceof HeroSprite) {
                    ((HeroSprite) hero.sprite).updateArmor();
                }
            } else {
                hero.belongings.armor = bind;
            }
        }
    }

    // 从伴生物取出本体，并把伴生物从栏位移除
    private static Item takeBound(Hero hero, Item bind) {
        Item real;
        if (bind instanceof BrokenRingArmorBind) {
            real = ((BrokenRingArmorBind) bind).bound;
            if (hero.belongings.armor == bind) hero.belongings.armor = null;
        } else if (bind instanceof BrokenRingArtifactBind) {
            real = ((BrokenRingArtifactBind) bind).bound;
            if (hero.belongings.artifact == bind) hero.belongings.artifact = null;
        } else if (bind instanceof BrokenRingRingBind) {
            real = ((BrokenRingRingBind) bind).bound;
            if (hero.belongings.ring == bind) hero.belongings.ring = null;
        } else if (bind instanceof BrokenRingMiscBind) {
            real = ((BrokenRingMiscBind) bind).bound;
            if (hero.belongings.misc == bind) hero.belongings.misc = null;
        } else {
            return null;
        }
        return real;
    }

}

