package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tumulus;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DeathListener;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.RotGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.food.tomb.GraveMeat;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GraveRatSprite;
import com.watabou.utils.Random;

public class GraveRat extends Mob implements DeathListener {

    {
        HP = HT = 40;
        defenseSkill = 16;
        EXP = 8;
        maxLvl = 15;
        spriteClass = GraveRatSprite.class;
        properties.add(Property.TUMULUS);
        lootChance = 1/6f;

        loot = GraveMeat.class;

        immunities.add(RotGas.class);
    }

    /** 食腐：视野内其它怪物死亡时回复的生命值 */
    private static final int HEAL_ON_DEATH = 8;
    /** 死亡时释放的尸气量 */
    private static final int GAS_VOLUME = 350;
    private static final int GAS_STRENGTH = 4;

    /**
     * 食腐：视野内任意其它怪物死亡时回复 8 点生命。
     * 由 {@link Char#die(Object)} 广播，每次死亡独立触发，避免按回合扫描造成的漏判与误判。
     */
    @Override
    public void onCharDeath(Char dead) {
        if (dead == null || dead == this || !isAlive()) {
            return;
        }
        if (!(dead instanceof Mob)) {
            return;
        }
        if (!sees(dead.pos)) {
            return;
        }
        int healed = Math.min(HEAL_ON_DEATH, HT - HP);
        if (healed > 0) {
            HP += healed;
            if (sprite != null) {
                sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(healed), FloatingText.HEALING);
            }
        }
    }

    private boolean sees(int cell) {
        if (Dungeon.level == null || cell < 0 || cell >= Dungeon.level.length()) {
            return false;
        }
        if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()) {
            fieldOfView = new boolean[Dungeon.level.length()];
        }
        Dungeon.level.updateFieldOfView(this, fieldOfView);
        return fieldOfView[cell];
    }

    @Override
    public void die(Object cause) {
        super.die(cause);
        GameScene.add( Blob.seed( pos, GAS_VOLUME, RotGas.class ).setStrength( GAS_STRENGTH ));
    }

    @Override
    public int attackSkill(Char target) {
        return 16;
    }

    @Override
    public int damageRoll() {
        return Random.NormalIntRange(8, 19);
    }

    @Override
    public int drRoll() {
        return super.drRoll() + Random.NormalIntRange(0, 6);
    }
}
