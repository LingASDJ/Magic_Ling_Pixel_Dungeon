package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

/**
 * 魂火护送怪：持续追魂火。
 *
 * <p>魂火被携带时追携带者；被丢在地上时追魂火落点。
 * 只在生成这批怪的权威端运行（其他端是 MOB_STATE 镜像）。</p>
 */
public class SoulHunt extends Buff {

	public int deadPlayerId = -1;

	{
		type = buffType.NEUTRAL;
		announced = false;
	}

	@Override
	public boolean act() {
		if (!(target instanceof Mob) || Dungeon.level == null) {
			detach();
			return true;
		}
		Mob mob = (Mob) target;
		Mp.SoulHuntTarget t = Mp.get().soulHuntTarget(deadPlayerId);
		if (t != null) {
			if (t.carrier != null && t.carrier.isAlive()) {
				mob.aggro(t.carrier);
				mob.beckon(t.carrier.pos);
			} else if (t.pos >= 0 && t.pos < Dungeon.level.length()) {
				mob.beckon(t.pos);
			}
		}
		spend(TICK);
		return true;
	}

	@Override
	public int icon() {
		return BuffIndicator.NONE;
	}

	private static final String DEAD_ID = "dead_id";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(DEAD_ID, deadPlayerId);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		deadPlayerId = bundle.getInt(DEAD_ID);
	}
}
