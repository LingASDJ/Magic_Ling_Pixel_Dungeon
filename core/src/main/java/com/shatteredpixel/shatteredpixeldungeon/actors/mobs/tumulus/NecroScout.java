package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tumulus;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.sprites.NecroScoutSprite;
import com.watabou.utils.Random;

public class NecroScout extends Mob {

    {
        HP = HT = 45;
        defenseSkill = 25;
        EXP = 9;
        maxLvl = 17;

        baseSpeed = 1.5f;

        spriteClass = NecroScoutSprite.class;
        properties.add(Property.NECRO);
        properties.add(Property.UNDEAD);
        properties.add(Property.TUMULUS);
        properties.add(Property.INORGANIC);

        loot = Random.Float() < 0.5f ? Generator.randomArmor() : Generator.randomWeapon();
        lootChance = 0.2f;
    }

    @Override
    public int attackProc(Char enemy, int damage) {
        damage = super.attackProc(enemy, damage);

        int bleedDmg = Random.NormalIntRange(2, 5);
        Buff.affect(enemy, Bleeding.class).set(bleedDmg);

        if (enemy != null && enemy.isAlive() && enemy == this.enemy) {
            int w = Dungeon.level.width();

            int x = pos % w;
            int y = pos / w;
            int ex = enemy.pos % w;
            int ey = enemy.pos / w;

            int stepX = Integer.compare(x, ex);
            int stepY = Integer.compare(y, ey);

            int nextPos = pos + stepX + stepY * w;

            if (Dungeon.level.insideMap(nextPos)
                    && Dungeon.level.passable[nextPos]
                    && Actor.findChar(nextPos) == null) {
                ScrollOfTeleportation.appear(this, nextPos);
                Dungeon.level.updateFieldOfView(this, fieldOfView);
            }
        }

        return damage;
    }

    @Override
    public float lootChance(){
        return super.lootChance() * ((3f - Dungeon.LimitedDrops.NSR.count) / 3f);
    }

    @Override
    public Item createLoot(){
        Dungeon.LimitedDrops.NSR.count++;
        return super.createLoot();
    }

    @Override
    public int attackSkill(Char target) {
        return 25;
    }

    @Override
    public int damageRoll() {
        return Random.NormalIntRange(9, 25);
    }

    @Override
    public int drRoll() {
        return Random.NormalIntRange(0, 3);
    }

}
