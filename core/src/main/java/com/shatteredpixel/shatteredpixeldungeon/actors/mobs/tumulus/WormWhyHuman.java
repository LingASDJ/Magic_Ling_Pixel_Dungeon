package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tumulus;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WormWhyHumanSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class WormWhyHuman extends Mob {

    private int drRoll = 42;
    private int totalDr;

    {
        spriteClass = WormWhyHumanSprite.class;
        HP = HT = 40;
        defenseSkill = 0;

        EXP = 8;

        maxLvl = 17;
        properties.add(Property.TUMULUS);
        immunities.addAll(com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic.RESISTS);
    }

    @Override
    public void move(int step) {
        super.move(step);
        // 经过水地块或污泥地块（SALT_WATER）时，永久失去 0~7 点防御
        if(Dungeon.level.map[pos] == Terrain.WATER || Dungeon.level.map[pos] == Terrain.SALT_WATER){
            int s = Math.min(drRoll, Random.NormalIntRange(0,7));
            drRoll -= s;
            totalDr += s;
        }
    }

    @Override
    public int damageRoll() {
        return Random.NormalIntRange( 9, 19 );
    }

    @Override
    public int attackSkill( Char target ) {
        return 25;
    }

    @Override
    public int drRoll() {
        return Random.NormalIntRange(0, Math.max(drRoll,0));
    }

    private static final String DR = "drRoll";
    private static final String TR = "trRoll";

    @Override
    public String description() {
        return Messages.get(this, "desc", Math.max(drRoll, 0), totalDr);
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(DR,drRoll);
        bundle.put(TR,totalDr);
    }


    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        drRoll = bundle.getInt(DR);
        totalDr = bundle.getInt(TR);
    }
}
