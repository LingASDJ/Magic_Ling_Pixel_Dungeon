package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tumulus;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.level;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.NecroPioneerSprite;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

public class NecroPioneer extends Mob {

    {
        HT = 55;
        HP = HT;
        defenseSkill = 22;
        EXP = 12;
        maxLvl = 25;
        spriteClass = NecroPioneerSprite.class;
        alignment = Alignment.ENEMY;
        baseSpeed = 2f; // 基础移速2
        properties.add(Property.TUMULUS);
        properties.add(Property.UNDEAD);
        properties.add(Property.NECRO);
        properties.add(Property.INORGANIC);
    }

    @Override
    public int attackSkill(Char target) {
        return 22;
    }

    @Override
    public int damageRoll() {
        return Random.NormalIntRange(10, 26);
    }

    @Override
    public int drRoll() {
        return super.drRoll() + Random.NormalIntRange(0, 5);
    }

    @Override
    public int attackProc(Char enemy, int damage) {
        damage = super.attackProc(enemy, damage);

        if (enemy != null && enemy.isAlive() && enemy == this.enemy) {
            int x = pos % level.width();
            int y = pos / level.width();
            int ex = enemy.pos % level.width();
            int ey = enemy.pos / level.width();

            int stepX = Integer.compare(x, ex);
            int stepY = Integer.compare(y, ey);

            int newPos = pos;
            for (int i = 0; i < 2; i++) {
                int nextPos = newPos + stepX + stepY * level.width();
                if (level.passable[nextPos] && Actor.findChar(nextPos) == null) {
                    newPos = nextPos;
                } else {
                    break;
                }
            }

            if (newPos != pos) {
                ScrollOfTeleportation.appear(this, newPos);
                level.updateFieldOfView(this, fieldOfView);
            }

            if (sprite != null) {
                sprite.zap(enemy.pos);
                final BoneKnife knife = new BoneKnife();
                final int throwDamage = Math.max(0, damage / 2);
                final Char attacker = this;
                final Char defender = enemy;

                ((MissileSprite) ((NecroPioneerSprite) sprite).parent.recycle(MissileSprite.class))
                        .reset(sprite, enemy.pos, knife, new Callback() {
                            @Override
                            public void call() {
                                if (defender != null && defender.isAlive()) {
                                    // 闪击：削骨飞刀造成本次攻击50%的伤害，命中施加7点流血
                                    defender.damage(throwDamage, attacker);
                                    Buff.affect(defender, Bleeding.class).set(7);
                                }
                            }
                        });
            }
        }
        return damage;
    }

    @Override
    public void die(Object cause) {
        super.die(cause);
        level.drop(new BoneKnife(), pos).sprite.drop();
    }


    public static class BoneKnife extends MissileWeapon {


        int MAX;
        int MIN;


        {
            image = ItemSpriteSheet.BONE_KNIFE;
            hitSound = Assets.Sounds.HIT_SLASH;
            hitSoundPitch = 1.2f;
            tier = 2;
            ACC = 2f; // 双倍精准修正

            MIN = 4;
            MAX = 8;
        }

        @Override
        public int STRReq(int lvl) {
            return 16; // 需要16点力量才能正常使用
        }

        @Override
        public float durabilityPerUse() {
            // 耐久5/5，每1等级提供1点耐久上限（最大耐久 = 5 + 等级）
            return MAX_DURABILITY / Math.max(1, 5 + level());
        }

        @Override
        public int damageRoll(Char owner) {
            return Random.NormalIntRange(MIN, MAX);
        }

        @Override
        public int proc(Char attacker, Char defender, int damage) {
            int bleedAmt = Random.NormalIntRange(8, 20);
            int crippleTurns = 4;
            int lvl = Math.max(0, level());
            bleedAmt += Random.Int(lvl * 6 + 1);
            crippleTurns += lvl / 2;

            Buff.affect(defender, Bleeding.class).set(bleedAmt);
            Buff.affect(defender, Cripple.class, crippleTurns);

            return super.proc(attacker, defender, damage);
        }
    }
}
