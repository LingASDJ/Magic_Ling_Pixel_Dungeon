package com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword.MagicPower;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword.OverlimitForm;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

public class MagicFlyBlade extends MissileWeapon {

    {
        tier = 1;
        baseUses = Float.MAX_VALUE;
        image = ItemSpriteSheet.MAGIC_FLY_BLADE;
        unique = true;
    }

    @Override
    public int STRReq(int lvl) {
        return 9;
    }

    /// 远程攻击获得额外命中，近战范围内使用也不降低精准度
    @Override
    protected float adjacentAccFactor(Char owner, Char target) {
        return Dungeon.level.adjacent(owner.pos, target.pos) ? 1.0f : 1.5f;
    }

    @Override
    public float accuracyFactor(Char owner, Char target) {
        int distance = owner.distance(target);
        //每远1格 +10% 精准
        distanceAccBonus = Math.max(0, distance - 1);
        return super.accuracyFactor(owner, target);
    }

    @Override
    protected void onThrow( int cell ) {

        // 用实际投掷者，而不是 Dungeon.hero：联机共享回合里投掷可能以
        // 访客代理/远端身份结算，用房主英雄会让飞刃飞回房主身上。
        Hero thrower = curUser instanceof Hero ? (Hero) curUser : null;
        MagicPower magicPower = thrower == null ? null : thrower.buff(MagicPower.class);
        if (magicPower != null) {
            if (magicPower.getMagic() >= 1) {
                Char enemy = Actor.findChar(cell);
                if (enemy == null || enemy == curUser) {
                    parent = null;
                    Splash.at(cell, 0xCC99FFFF, 1);
                } else {
                    if (!curUser.shoot(enemy, this)) {
                        Splash.at(cell, 0xCC99FFFF, 1);
                    }
                }
                // 记录被命中的单位，回收时对它结算没骨倒钩（用 id 而不是格子，避免目标移动后打空）
                MagicPowerReBack reBack = Buff.affect(thrower, MagicPowerReBack.class);
                reBack.setup(this, cell, thrower.pos, Dungeon.depth, Dungeon.branch,
                        enemy == null ? -1 : enemy.id());
                magicPower.usedMagic(1, false);

            } else {
                super.onThrow(cell);
            }
        } else {
            super.onThrow(cell);
        }
    }

    @Override
    public int level() {
        //成长：每4个玩家等级提升一级；强化等级仍然有效
        int heroLevel = Dungeon.hero == null ? 0 : Dungeon.hero.lvl / 4;
        return super.level() + heroLevel;
    }

    @Override
    public int buffedLvl() {
        //level isn't affected by buffs/debuffs
        return level();
    }

    @Override
    public float durabilityPerUse() {
        return 0f;
    }

    @Override
    protected void decrementDurability() {
        //铭刻了再生与坚韧铭文，永不磨损
        durability = MAX_DURABILITY;
    }


    @Override
    public String info() {

        String info = desc();

        info += "\n\n" + Messages.get( this, "stats",
                Math.round(augment.damageFactor(min())),
                Math.round(augment.damageFactor(max())),
                STRReq());

        if (enchantment != null && (cursedKnown || !enchantment.curse())){
            info += "\n\n" + Messages.get(Weapon.class, "enchanted", enchantment.name());
            info += " " + Messages.get(enchantment, "desc");
        }

        if (cursed && isEquipped( Dungeon.hero )) {
            info += "\n\n" + Messages.get(Weapon.class, "cursed_worn");
        } else if (cursedKnown && cursed) {
            info += "\n\n" + Messages.get(Weapon.class, "cursed");
        } else if (!isIdentified() && cursedKnown){
            info += "\n\n" + Messages.get(Weapon.class, "not_cursed");
        }

        info += "\n\n" + Messages.get(this, "distance") + "\n\n";

        if (Dungeon.hero != null) {
            if (STRReq() > Dungeon.hero.STR()) {
                info += Messages.get(Weapon.class, "too_heavy");
            } else if (Dungeon.hero.STR() > STRReq()) {
                info += Messages.get(Weapon.class, "excess_str", Dungeon.hero.STR() - STRReq());
            }
        }

        return info;
    }

    @Override
    public int min(int lvl) {
        return 1 + lvl;
    }

    @Override
    public int max(int lvl) {
        return 5 + lvl;
    }

    @Override
    public int throwPos(Hero user, int dst) {
        if (user != null
                && user.subClass == HeroSubClass.OVERLIMIT_MAGIC_WARRIOR
                && user.buff(OverlimitForm.class) != null
                && user.pointsInTalent(Talent.SPIRIT_TOUCH) >= 3) {
            // 忽略墙体与地形障碍，但仍会在遇到生物时停下
            return new Ballistica(
                    user.pos,
                    dst,
                    Ballistica.STOP_CHARS | Ballistica.STOP_TARGET
            ).collisionPos;
        }

        return super.throwPos(user, dst);
    }

    public static class MagicPowerReBack extends Buff {

        {
            revivePersists = true;
        }

        public MagicFlyBlade boomerang;
        private int thrownPos;
        private int returnPos;
        private int returnDepth;
        private int returnBranch;
        // 被命中的单位 id（-1 表示没有命中任何单位）
        private int targetId = -1;

        private int left;

        public void setup( MagicFlyBlade boomerang, int thrownPos, int returnPos, int returnDepth, int returnBranch, int targetId){
            this.boomerang = boomerang;
            this.thrownPos = thrownPos;
            this.returnPos = returnPos;
            this.returnDepth = returnDepth;
            this.returnBranch = returnBranch;
            this.targetId = targetId;
            left = 3;
        }

        public int returnPos(){
            return returnPos;
        }

        public MissileWeapon cancel(){
            detach();
            return boomerang;
        }

        @Override
        public boolean act() {
            // 回收目标是 buff 的持有者（实际投掷者），不是本机固定 Hero。
            Hero hero = target instanceof Hero ? (Hero) target : null;
            // 英雄已不存在（死亡后清场等），没有可交付的对象
            if (hero == null || hero.sprite == null || hero.sprite.parent == null) {
                detach();
                return false;
            }
            // 不在投掷时的那一层：暂停回收计时，既避免空转，也避免把飞刃丢到别的层
            if (returnDepth != Dungeon.depth || returnBranch != Dungeon.branch){
                spend(1f);
                return true;
            }
            left--;
            if (left > 0){
                spend(0f);
                return true;
            }

            // 没骨倒钩：从被命中的单位身上回收时额外造成物理伤害
            // 用 id 定位而不是投掷时的格子，目标移动后依然能结算
            int barb = hero.pointsInTalent(Talent.BONELESS_BARB);
            if (barb > 0 && targetId >= 0) {
                Actor found = Actor.findById(targetId);
                if (found instanceof Char) {
                    Char stuck = (Char) found;
                    if (stuck != hero && stuck.isAlive()
                            && stuck.alignment == Char.Alignment.ENEMY) {
                        stuck.damage(2 + 2 * barb, hero, Char.DamageType.PHYSICAL);
                    }
                }
            }

            final Char returnTarget = Actor.findChar(returnPos);
            final Char target = this.target;
            MissileSprite visual = ((MissileSprite) hero.sprite.parent.recycle(MissileSprite.class));
            visual.reset( thrownPos,
                    returnPos,
                    boomerang,
                    new Callback() {
                        @Override
                        public void call() {
                            if (returnTarget == target){
                                if (target instanceof Hero && boomerang.doPickUp((Hero) target)) {
                                    //grabbing the boomerang takes no time
                                    ((Hero) target).spend(-TIME_TO_PICK_UP);
                                } else {
                                    Dungeon.level.drop(boomerang, returnPos).sprite.drop();
                                }

                            } else if (returnTarget != null){
                                if (((Hero)target).shoot( returnTarget, boomerang )) {
                                    boomerang.decrementDurability();
                                }
                                if (boomerang.durability > 0) {
                                    Dungeon.level.drop(boomerang, returnPos).sprite.drop();
                                }

                            } else {
                                Dungeon.level.drop(boomerang, returnPos).sprite.drop();
                            }
                            MagicPowerReBack.this.next();
                        }
                    });
            visual.alpha(0f);
            float duration = Dungeon.level.trueDistance(thrownPos, returnPos) / 20f;
            target.sprite.parent.add(new AlphaTweener(visual, 1f, duration));
            detach();
            return false;
        }

        private static final String BOOMERANG = "boomerang";
        private static final String THROWN_POS = "thrown_pos";
        private static final String RETURN_POS = "return_pos";
        private static final String RETURN_DEPTH = "return_depth";
        private static final String RETURN_BRANCH = "return_branch";
        private static final String TARGET_ID = "target_id";

        @Override
        public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);
            bundle.put(BOOMERANG, boomerang);
            bundle.put(THROWN_POS, thrownPos);
            bundle.put(RETURN_POS, returnPos);
            bundle.put(RETURN_DEPTH, returnDepth);
            bundle.put(RETURN_BRANCH, returnBranch);
            bundle.put(TARGET_ID, targetId);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);
            boomerang = (MagicFlyBlade) bundle.get(BOOMERANG);
            thrownPos = bundle.getInt(THROWN_POS);
            returnPos = bundle.getInt(RETURN_POS);
            returnDepth = bundle.getInt(RETURN_DEPTH);
            returnBranch = bundle.contains(RETURN_BRANCH) ? bundle.getInt(RETURN_BRANCH) : 0;
            targetId = bundle.contains(TARGET_ID) ? bundle.getInt(TARGET_ID) : -1;
        }
    }

}
