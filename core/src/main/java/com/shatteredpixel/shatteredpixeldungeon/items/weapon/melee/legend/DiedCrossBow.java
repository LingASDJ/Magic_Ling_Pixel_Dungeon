package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.legend;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Crossbow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.TippedDart;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.BArray;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class DiedCrossBow extends LegendWeapon implements Item.LengedsItem {

    {
        image = ItemSpriteSheet.DIEDCROSSBOW;
        tier = 5;
        legend = 3;
        baseMin = 4;
        baseMax = 25;
        min = Lmin();
        max = Lmax();
        usesTargeting = cooldown == 0;
    }

    @Override
    public String statsInfo() {
        if (isEquipped(hero)) {
            if (isIdentified()) {
                return Messages.get(LegendWeapon.class, "stats_desc", legend, Messages.get(this, "ac_king"), Lmin(),
                        Lmax());
            } else {
                return Messages.get(LegendWeapon.class, "typical_stats_desc",legend, 9,Lmin(),
                        Lmax());
            }
        } else {
            return "";
        }

    }

    @Override
    public int Lmin(){
        return (int) (min() * 1.15f);
    }

    @Override
    public int Lmax(){
        return (int) (max() * 1.15f);
    }

    @Override
    public int iceCoinValue() {
        if (Badges.isUnlocked(Badges.Badge.NYZ_SHOP)){
            return (int) ((255 + tier*8) * 0.9f);
        }
        return 255 + tier*8;
    }

    @Override
    public String lengedsDesc() {
        int knockback = Math.min(8, buffedLvl());
        int outerKnockback = Math.round(knockback * 0.5f);
        // +0 飞镖自身等级下的重弩基础伤害区间
        int dartMin = 4 + buffedLvl();
        int dartMax = 12 + 3 * buffedLvl();

        return Messages.get(
                this,
                "xdesc",
                Lmin(),
                Lmax(),
                knockback,
                outerKnockback,
                dartMin,
                dartMax
        );
    }

    @Override
    protected LegendWeapon.LegendWeaponBuff passiveBuff() {
        return new DiedCrossBow.Recharge();
    }

    public class Recharge extends LegendWeapon.LegendWeaponBuff {
        @Override
        public boolean act() {
            if (cooldown < 0 ) {
                cooldown = 0;
            }
            if (cooldown > 0)
                cooldown--;
            updateQuickslot();
            spend(TICK);
            return true;
        }
    }

    @Override
    public String status() {

        //display the current cooldown
        if (cooldown != 0){
            return Messages.format("CD:%d", cooldown);
        } else {
            return super.status();
        }

    }


    @Override
    public void execute(Hero hero, String action ) {

        super.execute( hero, action );
        if (action.equals( AC_KING )) {

            if (!isEquipped(hero) || hero.belongings.secondWep() == this){
                GLog.i( Messages.get(this, "no_equip") );
            } else if(cooldown == 0) {
                GameScene.selectCell(bomb);
            } else {
                GLog.w(Messages.get(this, "no_cooldown"));
            }
        }

    }

    @Override

    public int targetingPos(Hero user, int dst) {
        return knockArrow().targetingPos(user, dst);
    }

    private CellSelector.Listener bomb = new CellSelector.Listener() {
        @Override
        public void onSelect( Integer target ) {
            if (target != null) {
                final Ballistica shot = new Ballistica( curUser.pos, target, target);
                int cell = shot.collisionPos;

                if (Actor.findChar(target) != null) {
                    QuickSlotButton.target(Actor.findChar(target));
                } else {
                    QuickSlotButton.target(Actor.findChar(cell));
                }
                cooldown = 50;
                knockArrow().cast(curUser, target);
                QuickSlotButton.target(Actor.findChar(target));

            }
        }
        @Override
        public String prompt() {
            return Messages.get(SpiritBow.class, "prompt");
        }
    };

    public int rollTacticalBlastDamage() {
        return Random.NormalIntRange(Lmin(), Lmax());
    }

    /**
     * 战术爆破：
     * 5×5 内每个单位只结算一次，并且共用同一个面板伤害。
     */
    public void tacticalBlast(int cell) {
        Sample.INSTANCE.play(Assets.Sounds.BLAST);

        if (Dungeon.level.heroFOV[cell]) {
            CellEmitter.center(cell).burst(BlastParticle.FACTORY, 30);
        }

        ArrayList<Char> affected = new ArrayList<>();
        boolean terrainAffected = false;

        for (int c = 0; c < Dungeon.level.length(); c++) {
            if (Dungeon.level.distance(cell, c) > 2) {
                continue;
            }

            if (Dungeon.level.heroFOV[c]) {
                CellEmitter.get(c).burst(SmokeParticle.FACTORY, 4);
            }

            if (Dungeon.level.flamable[c]) {
                Dungeon.level.destroy(c);
                GameScene.updateMap(c);
                terrainAffected = true;
            }

            Char ch = Actor.findChar(c);
            if (ch != null && ch.isAlive()) {
                affected.add(ch);
            }
        }

        int blastDamage = rollTacticalBlastDamage();

        for (Char ch : affected) {
            if (!ch.isAlive()) {
                continue;
            }

            ch.damage(blastDamage, this, Char.DamageType.PHYSICAL);

            if (ch == hero && !ch.isAlive()) {
                Dungeon.fail(DiedCrossBow.class);
                GLog.n(Messages.get(DiedCrossBow.class, "ondeath"));
            }
        }

        if (terrainAffected) {
            Dungeon.observe();
        }

        int power = Math.min(8, buffedLvl());
        if (power <= 0) {
            return;
        }

        for (Char ch : affected) {
            if (!ch.isAlive()) {
                continue;
            }

            int distance = Dungeon.level.distance(cell, ch.pos);
            int knockback = distance == 2
                    ? Math.round(power * 0.5f)
                    : power;

            if (knockback > 0) {
                knockbackFrom(cell, ch, knockback);
            }
        }
    }

    /**
     * 重型弩炮飞镖命中或落地时触发的3×3被动爆炸。
     */
    public void tacticalDartExplosion(int cell) {
        int tacticalDamage = rollTacticalBlastDamage();
        int explosionDamage = Math.max(1, Math.round(tacticalDamage * Random.Float(0.2f, 0.4f)));

        Sample.INSTANCE.play(Assets.Sounds.BLAST, 0.7f);
        if (Dungeon.level.heroFOV[cell]) {CellEmitter.center(cell).burst(BlastParticle.FACTORY, 12);}

        for (Char ch : charsInSquare(cell, 1)) {
            if (ch == hero) {
                continue;
            }
            ch.damage(explosionDamage, this, Char.DamageType.PHYSICAL);
            if (ch == hero && !ch.isAlive()) {Dungeon.fail(DiedCrossBow.class);GLog.n(Messages.get(DiedCrossBow.class, "ondeath"));}
        }
    }

    private ArrayList<Char> charsInSquare(int center, int radius) {
        ArrayList<Char> result = new ArrayList<>();

        for (int c = 0; c < Dungeon.level.length(); c++) {
            if (Dungeon.level.distance(center, c) <= radius) {
                Char ch = Actor.findChar(c);
                if (ch != null && ch.isAlive()) {result.add(ch);}
            }
        }

        return result;
    }

    private void knockbackFrom(int center, Char ch, int power) {
        int width = Dungeon.level.width();
        int centerX = center % width;
        int centerY = center / width;
        int chX = ch.pos % width;
        int chY = ch.pos / width;

        int dx = Integer.compare(chX, centerX);
        int dy = Integer.compare(chY, centerY);

        // 正中心单位没有天然的击退方向，改为沿施法方向击退。
        if (dx == 0 && dy == 0 && curUser != null) {
            dx = Integer.compare(centerX, curUser.pos % width);
            dy = Integer.compare(centerY, curUser.pos / width);
        }
        if (dx == 0 && dy == 0) {
            dx = -1;
        }

        int direction = dx + dy * 3;

        // 转换成 Ballistica.step() 使用的方向编码
        switch (direction) {
            case -4: direction = -1; break; // 左上
            case -3: direction = 3;  break; // 上
            case -2: direction = 2;  break; // 右上
            case -1: direction = 0;  break; // 左
            case 1:  direction = 1;  break; // 右
            case 2:  direction = -2; break; // 左下
            case 3:  direction = 4;  break; // 下
            case 4:  direction = 5;  break; // 右下
            default: return;
        }

        int target = ch.pos;

        for (int i = 0; i < 10; i++) {
            int next = Ballistica.step(target, direction);
            if (!Dungeon.level.insideMap(next)) {
                break;
            }
            target = next;
        }
        if (target == ch.pos) {
            return;
        }

        Ballistica trajectory = new Ballistica(ch.pos, target, Ballistica.STOP_SOLID);
        WandOfBlastWave.throwChar(ch, trajectory, power, false, false, this);
    }

    public DiedCrossBow.BombArrow knockArrow(){
        return new BombArrow();
    }

    public  class BombArrow extends TippedDart {

        @Override
        public Emitter emitter() {
            Emitter emitter = new Emitter();
            emitter.pos(12.5f, 3.5f);
            emitter.fillTarget = false;
            emitter.pour(SmokeParticle.SPEW, 0.05f);
            return emitter;
        }

        {
            image = ItemSpriteSheet.DISPLACING_DART;
        }

        @Override
        protected void onThrow(int cell) {
            parent = null;

            Splash.at(cell, Window.CBLACK, 12);
            DiedCrossBow.this.tacticalBlast(cell);
        }

        @Override
        public ItemSprite.Glowing glowing() {
            return new ItemSprite.Glowing(0x880000, 6f);
        }
    }

    @Override
    public int min(int lvl) {
        return 4 + lvl;   //scaling unchanged
    }


    @Override
    public int max(int lvl) {
        return 25 + lvl * 6;   //scaling unchanged
    }

    @Override
    protected void duelistAbility(Hero hero, Integer target) {
        if (hero.buff(ChargedShot.class) != null){
            GLog.w(Messages.get(this, "ability_cant_use"));
            return;
        }

        beforeAbilityUsed(hero, null);
        Buff.affect(hero, ChargedShot.class);
        hero.sprite.operate(hero.pos);
        hero.next();
        afterAbilityUsed(hero);
    }

    @Override
    public String abilityInfo() {
        if (levelKnown){
            return Messages.get(this, "ability_desc", 3+buffedLvl(), 3+buffedLvl());
        } else {
            return Messages.get(this, "typical_ability_desc", 3, 3);
        }
    }

    @Override
    public String upgradeAbilityStat(int level) {
        return Integer.toString(3 + level);
    }

    public static class ChargedShot extends Buff{

        {
            announced = true;
            type = buffType.POSITIVE;
        }


        @Override
        public int icon() {
            return BuffIndicator.DUEL_XBOW;
        }

    }

}