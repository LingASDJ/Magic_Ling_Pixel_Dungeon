/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2022 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.hollow.TowerParalysis;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Door;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.BArray;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndCombo;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Image;
import com.watabou.noosa.Visual;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

public class Combo extends Buff implements ActionIndicator.Action {

	{
		type = buffType.POSITIVE;
	}

	private int count = 0;//连击数
	private float comboTime = 0f;//消退时间
	public boolean isFinish=false;//是否是终结技
	public int couldUseTime=0;//允许使用次数

	@Override
	public int icon() {
		return BuffIndicator.COMBO;
	}
	//buff图标颜色
	@Override
	public void tintIcon(Image icon) {
			if (count >= 9)    icon.hardlight(1f, 0f, 0f);
		else if (count >= 7)icon.hardlight(1f, 0.8f, 0f);
		else if (count >= 5)icon.hardlight(1f, 1f, 0f);
		else if (count >= 3)icon.hardlight(0.8f, 1f, 0f);
		else if (count >= 1)icon.hardlight(0f, 1f, 0f);
		else                icon.resetColor();
	}

	@Override
	public float iconFadePercent() {
		float time;
		int point= hero.pointsInTalent(Talent.CLEAVE);
		switch (point){
			case 1:
				time=6;
				break;
			case 2:
				time=15;
				break;
			case 3:
				time=999;
				break;
			default:
				time=4;
				break;
		}
		return Math.max(0, (time- comboTime)/time);
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString((int)comboTime);
	}

	public void hit(Char enemy) {
		// 未成功附着到英雄的连击 buff（例如时停期间 Hero.add 拒绝新 buff，attachTo 失败后 target 被置空）
		// 不在英雄的 buff 列表里：不计连击，也不挂到行动指示器上，避免留下 target 为 null 的僵尸按钮
		if (target == null) return;
		if(count <50) count++;
		if(count%2==1)couldUseTime++;

		comboTime = 5;

		if(enemy != null){
			if (!enemy.isAlive() || (enemy.buff(Corruption.class) != null && enemy.HP == enemy.HT)){
				comboTime = Math.max(comboTime, 15*((Hero)target).pointsInTalent(Talent.CLEAVE));
			}
		}


		if (count >0&&couldUseTime>0) {

			ActionIndicator.setAction( this );
			Badges.validateMasteryCombo( count );

			GLog.p( Messages.get(this, "combo", count) );

		}

		BuffIndicator.refreshHero(); //击中时刷新可视buff。 refresh the buff visually on-hit

	}

	public void addTime( float time ){
		comboTime += time;
	}

	@Override
	public void detach() {
		if (target == null) {
			ActionIndicator.clearAction(this);
			return;
		}
		applyFinalStrikeEffects();
		super.detach();
		ActionIndicator.clearAction(this);
	}

	@Override
	public boolean attachTo(Char target) {
		if (super.attachTo(target)) {
			// 读档恢复：restoreFromBundle 先于 attachTo 执行（count 已还原），只有成功附着到英雄之后
			// 才把连击按钮挂到行动指示器上。不能在 restoreFromBundle 里挂：联机 keepSafeBuffs 等
			// 只解析英雄 bundle、从不 attachTo 的路径也会触发 restoreFromBundle，会留下 target 为 null
			// 的僵尸按钮，点选目标时 hero.isCharmedBy 空指针崩溃。
			if (count >= 2) {
				ActionIndicator.setAction(this);
			}
			return true;
		}
		return false;
	}

	@Override
	public boolean act() {
		comboTime-=TICK;
		spend(TICK);
		if (comboTime <= 0) {
			detach();
		}
		return true;
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", count, dispTurns(comboTime));
	}

	private boolean crushUsed = false;
	private boolean parryUsed = false;
	private boolean cleaveUsed = false;
	private boolean furyUsed = false;
	private boolean spurtUsed = false;
	private boolean finalStrikeEffectsApplied = false;
	private boolean lethalDefenseActionPending = false;
	private boolean lethalDefenseActionWasFinisher;
	private Char lethalDefenseActionTarget;


	private static final String CRUSH_USED = "slap_used";
	private static final String PARRY_USED   = "parry_used";
	private static final String CLEAVE_USED   = "cleave_used";
	private static final String FURY_USED   = "fury_used";
	private static final String SPURT_USED = "spurt_used";
	private static final String COUNT = "count";
	private static final String TIME  = "combotime";
	private static final String ISFINISH  = "isfinish";
	private static final String COULDUSETIME  = "couldusetime";


	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(COUNT, count);
		bundle.put(TIME, comboTime);
		bundle.put(ISFINISH, isFinish);
		bundle.put(COULDUSETIME, couldUseTime);

		bundle.put(CRUSH_USED, crushUsed);
		bundle.put(PARRY_USED, parryUsed);
		bundle.put(CLEAVE_USED, cleaveUsed);
		bundle.put(FURY_USED, furyUsed);
		bundle.put(SPURT_USED, spurtUsed);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		count = bundle.getInt( COUNT );
		comboTime = bundle.getFloat( TIME );
		isFinish = bundle.getBoolean( ISFINISH );
		couldUseTime = bundle.getInt( COULDUSETIME );

		crushUsed = bundle.getBoolean(CRUSH_USED);
		parryUsed = bundle.getBoolean(PARRY_USED);
		cleaveUsed= bundle.getBoolean(CLEAVE_USED);
		furyUsed = bundle.getBoolean(FURY_USED);
		spurtUsed = bundle.getBoolean(SPURT_USED);
		// 行动指示器按钮改在 attachTo() 成功附着后设置（见 attachTo），这里不能设置：
		// 只读解析 bundle 的路径不会 attachTo，会留下 target 为 null 的僵尸按钮。
	}

	@Override
	public String actionName() {
		return Messages.get(this, "action_name");
	}

	@Override
	public int actionIcon() {
		return HeroIcon.COMBO;
	}
	@Override
	public Visual secondaryVisual() {
		BitmapText txt = new BitmapText(PixelScene.pixelFont);
		txt.text( Integer.toString(count) );
		txt.hardlight(CharSprite.POSITIVE);
		txt.measure();
		return txt;
	}

	@Override
	public int indicatorColor() {

		if (count >= 9)    return 0xFF0000;
		else if (count >= 7)return 0xFFCC00;
		else if (count >= 5)return 0xFFFF00;
		else if (count >= 3)return 0xCCFF00;
		else if (count >= 1)return 0x00FF00;
		else return 0xDFDFDF;
	}

	@Override
	public void doAction() {
		if (target == null) {
			// 已脱离英雄的僵尸连击 buff：清掉按钮，不打开连击窗口
			ActionIndicator.clearAction(this);
			return;
		}
		GameScene.show(new WndCombo(this));
	}

	public enum ComboMove {
		CRUSH, PARRY,  CLEAVE,FURY, SPURT,FINISH,CALM;
		public String desc(int count,boolean isFinish){
			String key=isFinish?".finish_desc":".desc";
			switch (this){
				case CRUSH:
					return Messages.get(this, name()+key, count*15);
				case PARRY:
					return Messages.get(this, name()+key, count*20);
				case CLEAVE:
					return Messages.get(this, name()+key, count*25);
				case FURY:
					return Messages.get(this, name()+key, count);
				case SPURT:
					return Messages.get(this, name()+key, count/2,count/2);
				case FINISH:
					return Messages.get(this, name()+key);
				case CALM:
					return Messages.get(this, name()+key,count*2);
				default:
					return Messages.get(this, name()+key);
			}
		}
		public String title(){
			return Messages.get(this, name() + ".name");
		}
	}

	public int getComboCount(){
		return count;
	}
	public boolean canUseMove(ComboMove move){
		if (move == ComboMove.CRUSH && crushUsed)   return false;
		if (move == ComboMove.PARRY && parryUsed)  return false;
		if (move == ComboMove.CLEAVE && cleaveUsed)  return false;
		if (move == ComboMove.FURY && furyUsed)  return false;
		if (move == ComboMove.SPURT && spurtUsed)  return false;
		if (move == ComboMove.FINISH) {
				int points = hero.pointsInTalent(
						Talent.FINAL_STRIKE
				);

				int requiredCombo = points > 0 ? 5 : 7;

				if (count < requiredCombo) {
					return false;
				}
			}
		return true;
	}
	public void useMove(ComboMove move , Char enemy){
		if (target == null) {
			// 已脱离英雄的僵尸连击 buff：清掉按钮，不进入选目标
			ActionIndicator.clearAction(this);
			return;
		}
		Hero hero = (Hero) target;
		boolean usedFinisher = isFinish;
		if (move == ComboMove.PARRY){
			parryUsed = true;
			comboTime = 5f;
			Invisibility.dispel();
			Buff.affect(target, ParryTracker.class, Actor.TICK).SetFinish(isFinish);
			((Hero)target).spendAndNext(TICK);
			hero.busy();
			hero.onOperateComplete();
			LethalDefense.onComboAction(hero, usedFinisher, enemy);
		} else if (move == ComboMove.FINISH) {
			isFinish = true;
			int points = hero.pointsInTalent(Talent.FINAL_STRIKE);
			for (int i = 0; i < points; i++) {hit(enemy);}
			finalStrikeEffectsApplied = false;
			GameScene.show(new WndCombo(this));
		}else if (move==ComboMove.CALM){
			int heal =Math.round(count*0.02f* (target.HT-target.HP));
			PotionOfHealing.cure(target);
			Buff.affect(target, Healing.class).setHeal(heal, 0, 1);
			hero.sprite.operate(hero.pos);
			detach();
			ActionIndicator.clearAction(Combo.this);
			((Hero)target).spendAndNext(TICK);
			LethalDefense.onComboAction(hero, usedFinisher, enemy);
		}else {
			moveBeingUsed = move;
			GameScene.selectCell(listener);
		}
	}
	private void beginLethalDefenseAction(
			boolean isFinisher,
			Char enemy
	) {
		Hero hero = (Hero) target;
		if (!hero.hasTalent(Talent.LETHAL_DEFENSE)) {
			return;
		}

		lethalDefenseActionPending = true;
		lethalDefenseActionWasFinisher = isFinisher;
		lethalDefenseActionTarget = enemy;
	}

	private void completeLethalDefenseAction() {
		if (!lethalDefenseActionPending) {
			return;
		}

		boolean isFinisher = lethalDefenseActionWasFinisher;
		Char enemy = lethalDefenseActionTarget;
		lethalDefenseActionPending = false;
		lethalDefenseActionTarget = null;

		LethalDefense.onComboAction(
				(Hero) target,
				isFinisher,
				enemy
		);
	}

	public void resetCombo(){
		crushUsed = false;
		parryUsed = false;
		cleaveUsed = false;
		furyUsed = false;
		spurtUsed = false;
		isFinish=false;
		couldUseTime=0;
	}
	public static class ParryTracker extends FlavourBuff{
		{ actPriority = HERO_PRIO+1;}

		boolean isFinish;
		public void SetFinish( boolean finish){
			isFinish=finish;
		}
		public void parry(){
			if(!isFinish){
				detach();
			}
		}
		@Override
		public void detach() {
			if (isFinish) {
				Combo comboBuff = target.buff(Combo.class);
				if (comboBuff != null) {
					comboBuff.detach();
				}
			}
			super.detach();
		}
	}
	public static class RiposteTracker extends Buff{
		{ actPriority = VFX_PRIO;}
		public Char enemy;
		@Override
		public boolean act() {
			if (target.buff(Combo.class) != null) {
				moveBeingUsed = ComboMove.PARRY;
				target.sprite.attack(enemy.pos, new Callback() {
					@Override
					public void call() {
						target.buff(Combo.class).doAttack(enemy);
						next();
					}
				});
				detach();
				return false;
			} else {
				detach();
				return true;
			}
		}
	}
	private static ComboMove moveBeingUsed;
	private void doAttack(final Char enemy) {
		AttackIndicator.target(enemy);

		boolean wasAlly = enemy.alignment == target.alignment;
		Hero hero = (Hero) target;

		float dmgMulti = 1f;
		int dmgBonus = 0;
		float accMulti=1f;


		//variance in damage dealt
		switch (moveBeingUsed) {
			case CRUSH:
				dmgMulti =isFinish?count*0.15f:0.6f;
				dmgBonus+=enemy.drRoll();
				accMulti=Char.INFINITE_ACCURACY;
				break;
			case PARRY:
				dmgMulti = isFinish?count*0.2f:1f;
				if (isFinish)accMulti=Char.INFINITE_ACCURACY;
				break;
			case CLEAVE:
				dmgMulti = isFinish?0.25f*count:1f;
				accMulti=Char.INFINITE_ACCURACY;
				break;
			case FURY:
				dmgMulti = 0.75f;
				accMulti=0.85f;
				break;
			case SPURT:

				break;
		}
		if (hero.attack(enemy, dmgMulti, dmgBonus,accMulti)){
			//special on-hit effects
			switch (moveBeingUsed) {
				case CRUSH:
						WandOfBlastWave.BlastWave.blast(enemy.pos);
						PathFinder.buildDistanceMap(enemy.pos, BArray.not(Dungeon.level.solid, null), isFinish?3:1);
						for (Char ch : Actor.chars()) {
							if (ch != enemy && ch.alignment == Char.Alignment.ENEMY
									&& PathFinder.distance[ch.pos] < Integer.MAX_VALUE) {
								int aoeHit = Math.round(target.damageRoll() * 0.15f * count);
								if (ch.buff(Vulnerable.class) != null) aoeHit *= 1.33f;

								if (ch.buff(TowerParalysis.class) != null) aoeHit *= 1.25f;

								if (ch instanceof DwarfKing){
									//change damage type for DK so that crush AOE doesn't count for DK's challenge badge
									ch.damage(aoeHit, this);
								} else {
									ch.damage(aoeHit, target);
								}
								ch.sprite.bloodBurstA(enemy.sprite.center(), aoeHit);
								ch.sprite.flash();

							}
						}
				case FURY:
					if (!isFinish)hit(enemy);
					break;
				default:
					hit(enemy);
					break;
			}
		}
		Invisibility.dispel();
		//Post-attack behaviour
		if(isFinish){
			switch(moveBeingUsed) {
				case CLEAVE:
					applyFinalStrikeEffects();
					if (!enemy.isAlive() || (!wasAlly && enemy.alignment == target.alignment)) {
						Combo.this.resetCombo();
						count = count / 2 - 1;
						hit(enemy);
						couldUseTime = (count + 1) / 2;
					} else {
						cleaveUsed=true;
					}
					hero.spendAndNext(hero.attackDelay());
					completeLethalDefenseAction();
					break;
				case PARRY:
					break;
				case FURY:
					count--;
					// 连斩已经开始后，白鹭新召唤的怨灵等占位不应把后续连斩卡断；只按距离/地形判断可达
					if (count > 0 && enemy.isAlive() && hero.canAttack(enemy, true) &&
							(wasAlly || enemy.alignment != target.alignment)){
						target.sprite.attack(enemy.pos, new Callback() {
							@Override
							public void call() {
								doAttack(enemy);
							}
						});
					} else {
						detach();
						Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
						ActionIndicator.clearAction(Combo.this);
						hero.spendAndNext(hero.attackDelay());
						completeLethalDefenseAction();
					}
					break;
				default:
					detach();
					ActionIndicator.clearAction(Combo.this);
					hero.spendAndNext(hero.attackDelay());
					completeLethalDefenseAction();
					break;
			}
		}else {
			switch(moveBeingUsed){
				case CRUSH:
					crushUsed = true;
					hero.spendAndNext(hero.attackDelay());
					completeLethalDefenseAction();
					break;
				case CLEAVE:
					cleaveUsed=true;
					if(!enemy.isAlive() || (!wasAlly && enemy.alignment == target.alignment)){
						hit(enemy);
					}
					hero.spendAndNext(hero.attackDelay());
					completeLethalDefenseAction();
					break;
				case FURY:
					furyUsed=true;
					if (enemy.isAlive() && hero.canAttack(enemy)
							&& (wasAlly || enemy.alignment != target.alignment)) {
						target.sprite.attack(enemy.pos, new Callback() {
							@Override
							public void call() {
								if (hero.attack(enemy, 0.75f, 0, 0.85f)){
									hit(enemy);
								}
								hero.spendAndNext(hero.attackDelay());
								completeLethalDefenseAction();
							}
						});
					}else {
						hero.spendAndNext(hero.attackDelay());
						completeLethalDefenseAction();
					}
					break;
				default:
					break;
			}
			couldUseTime--;
			if (couldUseTime<=0)ActionIndicator.clearAction(Combo.this);
		}
	}
	private CellSelector.Listener listener = new CellSelector.Listener() {

		@Override
		public void onSelect(Integer cell) {
			if (cell == null||cell==-1) return;
			// 防御：target 为 null 的僵尸连击 buff（联机 keepSafeBuffs 解析 bundle、或时停期间
			// Buff.affect 被拒绝后残留）不能响应目标选择，否则 hero.isCharmedBy 会空指针崩溃
			if (!(target instanceof Hero)) {
				ActionIndicator.clearAction(Combo.this);
				return;
			}
			final Hero hero=(Hero) target;
			if (hero.buff(Combo.class) != Combo.this) {
				// 连击已经结束/被移除：丢弃过期的目标选择，不要用已脱离的连击 buff 继续结算
				ActionIndicator.clearAction(Combo.this);
				return;
			}
			final Char enemy = Actor.findChar( cell );
			boolean usedFinisher = isFinish;
			boolean couldAttak=(enemy != null && enemy != hero
					&&Dungeon.level.heroFOV[cell] &&!hero.isCharmedBy( enemy ));

			if (moveBeingUsed==ComboMove.SPURT){
				int range = 4;
				if (isFinish)range=count/2;
				if (hero.rooted){
					Camera.main.shake(1, 1f);
					return;
				}

				if (Dungeon.level.distance(hero.pos, cell) > range){
					GLog.w(Messages.get(Combo.class, "bad_target"));
					return;
				}

				Ballistica dash = new Ballistica(hero.pos, cell, Ballistica.PROJECTILE);

				if (!dash.collisionPos.equals(cell)
						|| Actor.findChar(cell) != null
						|| (Dungeon.level.solid[cell] && !Dungeon.level.passable[cell])){
					GLog.w(Messages.get(Combo.class, "bad_target"));
					return;
				}

				beginLethalDefenseAction(isFinish, null);
				hero.busy();
				Sample.INSTANCE.play(Assets.Sounds.MISS);
				float distance = Math.max( 1f, Dungeon.level.trueDistance( hero.pos, cell ));
				hero.sprite.emitter().start(Speck.factory(Speck.JET), 0.01f, Math.round(1 +distance));
				hero.sprite.jump(hero.pos, cell, 2f*distance, 0.07f*distance, new Callback() {
					@Override
					public void call() {
						if (Dungeon.level.map[hero.pos] == Terrain.OPEN_DOOR) {
							Door.leave( hero.pos );
						}
						hero.pos = cell;
						Dungeon.level.occupyCell(hero);
						hero.spendAndNext(TICK);
						completeLethalDefenseAction();
					}
				});
				if (isFinish){
					Buff.affect(hero, Adrenaline.class,count/2);
					detach();
					ActionIndicator.clearAction(Combo.this);
				}else {
					spurtUsed =true;
					couldUseTime--;
					if (couldUseTime<=0)ActionIndicator.clearAction(Combo.this);
				}
			}else {
				if(couldAttak&&hero.canAttack(enemy)){
					beginLethalDefenseAction(usedFinisher, enemy);
					hero.busy();
					hero.sprite.attack(cell, new Callback() {
						@Override
						public void call() {
							doAttack(enemy);
						}
					});
				}else {
					GLog.w(Messages.get(Combo.class, "bad_target"));
				}
			}
		}

		@Override
		public String prompt() {
			return Messages.get(Combo.class, "prompt");
		}
	};
	//终极一击终结技结算后的额外效果
	private void applyFinalStrikeEffects() {
		if (!isFinish || finalStrikeEffectsApplied) {
			return;
		}

		finalStrikeEffectsApplied = true;

		Hero hero = (Hero) target;
		int points = hero.pointsInTalent(
				Talent.FINAL_STRIKE
		);

		if (points >= 2) {
			BrokenSeal.WarriorShield shield =
					hero.buff(BrokenSeal.WarriorShield.class);

			if (shield != null && shield.maxShield() > 0) {
				shield.supercharge(shield.maxShield());
				hero.sprite.showStatusWithIcon(
						CharSprite.POSITIVE,
						Integer.toString(shield.maxShield()),
						FloatingText.SHIELDING
				);
			}
		}

		if (points >= 3) {
			Buff.prolong(
					hero,
					Talent.MightyStrength.class,
					10f
			);
		}
	}
}
	/*
	private void doVolley(final Char enemy){

		Hero hero = (Hero) target;
		ArrayList<MissileWeapon> missiles = hero.belongings.getAllItems(MissileWeapon.class);
		ArrayList<MissileWeapon> list = new ArrayList<>(missiles);
		for(MissileWeapon m :list){
			for (int i=1;i<m.quantity();i++){
				missiles.add(m);
			}
		}
		hero.busy();
		Random.shuffle(missiles);
		Buff.affect(hero, VolleyTracker.class, 0f);
		castMissile(missiles,hero,enemy);
		if (hero.hasTalent(Talent.LETHAL_DEFENSE) && hero.buff(BrokenSeal.WarriorShield.class) != null) {
			BrokenSeal.WarriorShield shield = hero.buff(BrokenSeal.WarriorShield.class);
			shield.recoverShield(Math.round(shield.maxShield() * hero.pointsInTalent(Talent.LETHAL_DEFENSE) / 3f));
		}
	}
	public static class VolleyTracker extends FlavourBuff{};
	Actor volleyActor = null;
	private void castMissile( ArrayList<MissileWeapon> missiles, Hero hero, Char enemy){
		MissileWeapon cur = missiles.remove(0);
		hero.sprite.zap(enemy.pos);
		hero.busy();
		float startTime = Game.timeTotal;
		((MissileSprite) hero.sprite.parent.recycle(MissileSprite.class)).
				reset(hero.sprite,
						enemy.sprite,
						cur,
						new Callback() {
							@Override
							public void call() {
								cur.throwSound();
								Item i = cur.detach(hero.belongings.backpack);
								boolean wasAlly = enemy.alignment == target.alignment;
								if (i != null) i.Throw(hero,enemy.pos);
								if (Game.timeTotal - startTime < 0.33f){
									hero.sprite.parent.add(new Delayer(0.33f - (Game.timeTotal - startTime)) {
										@Override
										protected void onComplete() {
											afterCast( missiles, hero, enemy,wasAlly);
										}
									});
								} else {
									afterCast(missiles, hero, enemy,wasAlly);
								}
							}
						});
	}
	private void afterCast(  ArrayList<MissileWeapon> missiles, Hero hero, Char enemy,boolean wasAlly){
		if (volleyActor != null){
			volleyActor.next();
			volleyActor = null;
		}
		count--;
		boolean enemyDie=!enemy.isAlive() || (!wasAlly && enemy.alignment == target.alignment);
		if (!missiles.isEmpty() &&!enemyDie&&hero.isAlive()&&count!=0) {
			Actor.add(new Actor() {
				{
					actPriority = VFX_PRIO-1;
				}

				@Override
				protected boolean act() {
					volleyActor = this;
					castMissile(missiles, hero, enemy);
					Actor.remove(this);
					return false;
				}
			});
			hero.next();
		} else {
			if (hero.buff(WildMagic.WildMagicTracker.class) != null) {
				hero.buff(WildMagic.WildMagicTracker.class).detach();
			}
			detach();
			ActionIndicator.clearAction(Combo.this);
			hero.spendAndNext(1f/ RingOfFuror.attackSpeedMultiplier(hero));
			Item.updateQuickslot();
		}
	}

	 */
