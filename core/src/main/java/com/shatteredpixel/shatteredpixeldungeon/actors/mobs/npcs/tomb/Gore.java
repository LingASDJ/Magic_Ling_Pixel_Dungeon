package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.tomb;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NTNPC;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.GoldIronHammer;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GoreSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

public class Gore extends NTNPC {

    {
        spriteClass = GoreSprite.class;
        properties.add(Property.IMMOVABLE);
        properties.add(Property.TUMULUS);
        properties.add(Property.DEMONIC);
    }

    /**
     * 恶魔铁匠处第二次学习「辉耀锻造术」：
     * 需先在巨魔铁匠处完成第一次学习，消耗铁匠人情后解锁进修效果。
     */
    @Override
    public boolean interact(Char c) {
        sprite.turnTo(pos, Dungeon.hero.pos);
        if (c != Dungeon.hero) {
            return true;
        }

        if (!Statistics.shiningForgeLearned) {
            say(Messages.get(this, "learn_need_first"));
        } else if (Statistics.shiningForgeAdvanced) {
            say(Messages.get(this, "learn_already"));
        } else if (Blacksmith.Quest.favor < GoldIronHammer.DEMON_LEARN_COST) {
            say(Messages.get(this, "learn_not_enough", GoldIronHammer.DEMON_LEARN_COST));
        } else {
            GameScene.show(new WndOptions(
                    sprite,
                    Messages.titleCase(name()),
                    Messages.get(this, "learn_confirm", GoldIronHammer.DEMON_LEARN_COST),
                    Messages.get(this, "learn_yes"),
                    Messages.get(this, "learn_no")
            ) {
                @Override
                protected void onSelect(int index) {
                    if (index == 0
                            && Statistics.shiningForgeLearned
                            && !Statistics.shiningForgeAdvanced
                            && Blacksmith.Quest.favor >= GoldIronHammer.DEMON_LEARN_COST) {
                        Blacksmith.Quest.favor -= GoldIronHammer.DEMON_LEARN_COST;
                        Statistics.shiningForgeAdvanced = true;
                        GLog.p(Messages.get(Gore.class, "learn_done"));
                    }
                }
            });
        }
        return true;
    }

    private void say(String msg) {
        GameScene.show(new WndOptions(
                sprite,
                Messages.titleCase(name()),
                msg,
                Messages.get(this, "ok")
        ));
    }
}
