package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

/**
 * 祝福十字架复活后的短暂保护。
 *
 * <p>BZMDR 的“穿无敌”会穿透普通无敌、玫瑰结界等保护，但祝福十字架需要真正生效：
 * 复活后的这一小段保护只用于避免 BZMDR 同一轮连斩/多段伤害立刻把刚复活的英雄再次击杀，
 * 持续时间结束后 BZMDR 仍可继续穿透无敌攻击。</p>
 */
public class AnkhGrace extends FlavourBuff {

	{
		type = buffType.POSITIVE;
	}
}
