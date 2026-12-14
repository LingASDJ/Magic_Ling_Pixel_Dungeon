/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2024 Evan Debenham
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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.tumulus.LichKing;
import com.shatteredpixel.shatteredpixeldungeon.items.props.StarDust;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.HashSet;

public class Buff extends Actor {
	
	public Char target;

	{
		actPriority = BUFF_PRIO; //low priority, towards the end of a turn
	}

	// ========== 净化相关配置 ==========
	public int BuffLevel = 999999;
	// 能够被净化，默认不能，魔绫地牢近600个buff至少五分之四是不可净化的，当净化等级（ClearLevel大于buff等级时可被净化）
	public boolean CanClear(int ClearLevel) {
		return ClearLevel >= BuffLevel;
	}

	// 决定该buff显示时其公告的方式，现在也被用作净化的依据
	public enum buffType {POSITIVE, NEGATIVE, NEUTRAL}
	public buffType type = buffType.NEUTRAL;

	/**
	 * 苦难：巫妖在场时，携带失魂的单位身上的负面效果不会随时间结束（仍可被净化）。
	 * 持续时间型状态（{@link FlavourBuff}）在 act() 中据此续期。
	 */
	public boolean agonyFrozen() {
		if (type != buffType.NEGATIVE) return false;
		if (target == null || !target.isAlive()) return false;
		if (this instanceof LostSoul) return false;
		if (target.buff(LostSoul.class) == null) return false;
		return LichKing.isLichAlive();
	}

	// 该buff是否公告其名称
	public boolean announced = false;
	public boolean skills = false;

	// 该buff在英雄复活后是否依然保留。
	public boolean revivePersists = false;
	
	protected HashSet<Class> resistances = new HashSet<>();
	
	public HashSet<Class> resistances() {
		return new HashSet<>(resistances);
	}
	
	protected HashSet<Class> immunities = new HashSet<>();
	
	public HashSet<Class> immunities() {
		return new HashSet<>(immunities);
	}
	
	public boolean attachTo( Char target ) {

		// 标题演示：AI 操控期间英雄免疫负面 Buff；正面 buff 正常保留，
		// 避免依赖 buff 存在的武器/天赋逻辑在演示中空指针（如 TreeList 的护盾层数）。
		if (GameScene.demoBuffImmune
				&& target instanceof Hero
				&& this.type == buffType.NEGATIVE) {
			// 免疫时也保留 target 引用：调用方经常直接使用 Buff.affect(...) 的返回值，
			// 若这里保持 null，后续方法调用会空指针。
			this.target = target;
			return false;
		}

		if (target.isImmune( getClass() )) {
			// 免疫时也保留 target 引用：调用方经常直接使用 Buff.affect(...) 的返回值，
			// 若这里保持 null，后续方法调用（如 Momentum.gainStack 里的 target.cooldown()）会空指针。
			this.target = target;
			return false;
		}
		
		this.target = target;

		if (target.add( this )){
			if (target.sprite != null) fx( true );
			return true;
		} else {
			this.target = null;
			return false;
		}
	}
	
	public void detach() {
		if (target.remove( this ) && target.sprite != null) fx( false );
	}

	// diactivate函数使得buff不被actor处理器处理，也就是作为一个常驻的状态标记存在
	@Override
	public boolean act() {
		diactivate();
		return true;
	}
	
	public int icon() {
		return BuffIndicator.NONE;
	}

	//some buffs may want to tint the base texture color of their icon
	public void tintIcon( Image icon ){
		//do nothing by default
	}

	//percent (0-1) to fade out out the buff icon, usually if buff is expiring
	public float iconFadePercent(){
		return 0;
	}

	//text to display on large buff icons in the desktop UI
	public String iconTextDisplay(){
		return "";
	}

	//visual effect usually attached to the sprite of the character the buff is attacked to
	public void fx(boolean on) {
		//do nothing by default
	}

	public String heroMessage(){
		return null;
	}

	public String name() {
		return Messages.get(this, "name");
	}

	public String desc(){
		return Messages.get(this, "desc");
	}

	//to handle the common case of showing how many turns are remaining in a buff description.
	protected String dispTurns(float input){
		return Messages.decimalFormat("#.##", input);
	}

	//buffs act after the hero, so it is often useful to use cooldown+1 when display buff time remaining
	public float visualcooldown(){
		return cooldown()+1f;
	}

	//creates a fresh instance of the buff and attaches that, this allows duplication.
	public static<T extends Buff> T append( Char target, Class<T> buffClass ) {
		T buff = Reflection.newInstance(buffClass);
		buff.attachTo( target );
		return buff;
	}

	public static<T extends FlavourBuff> T append( Char target, Class<T> buffClass, float duration ) {
		T buff = append( target, buffClass );
		buff.spend( duration * target.resist(buffClass) );
		return buff;
	}

	//same as append, but prevents duplication.
	public static<T extends Buff> T affect( Char target, Class<T> buffClass ) {
		T buff = target.buff( buffClass );
		if (buff != null) {
			return buff;
		} else {
			return append( target, buffClass );
		}
	}

	public static<T extends FlavourBuff> T affect(Char target, Class<T> buffClass, float duration) {
		T existing = target.buff(buffClass);
		if (coldHardyBlocks(target, buffClass)) {
			if (existing != null) {
				return existing;
			}

			T blocked = append(target, buffClass);
			blocked.detach();
			return blocked;
		}

		T buff = existing != null ? existing : append(target, buffClass);
		StarDust starDust = Dungeon.hero == null ? null : Dungeon.hero.belongings.getItem(StarDust.class);
		if (starDust != null && buff instanceof Levitation) {
			duration /= 2;
		}
		buff.spend(duration * target.resist(buffClass));
		return buff;
	}

	public static<T extends FlavourBuff> T prolong(Char target, Class<T> buffClass, float duration) {
		T existing = target.buff(buffClass);
		if (coldHardyBlocks(target, buffClass)) {
			if (existing != null) {
				return existing;
			}

			T blocked = append(target, buffClass);
			blocked.detach();
			return blocked;
		}
		T buff = existing != null ? existing : append(target, buffClass);
		buff.postpone(duration * target.resist(buffClass));
		return buff;
	}

	private static boolean coldHardyBlocks(Char target, Class<?> buffClass) {
		return buffClass == Chill.class
				&& target instanceof Hero
				&& ((Hero) target).pointsInTalent(Talent.COLD_HARDY_CONSTITUTION) == 1 && Random.Float() < 0.5f;
	}

	public static<T extends CounterBuff> T count( Char target, Class<T> buffclass, float count ) {
		T buff = affect( target, buffclass );
		buff.countUp( count );
		return buff;
	}
	
	public static void detach( Char target, Class<? extends Buff> cl ) {
		for ( Buff b : target.buffs( cl )){
			b.detach();
		}
	}
}
