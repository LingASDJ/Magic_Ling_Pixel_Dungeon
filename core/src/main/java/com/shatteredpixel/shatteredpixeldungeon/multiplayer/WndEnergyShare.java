/*
 * Magic Ling Pixel Dungeon multiplayer
 * Copyright (C) 2026 knox <knox_asuma@163.com>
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

package com.shatteredpixel.shatteredpixeldungeon.multiplayer;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;

import java.util.ArrayList;
import java.util.List;

/**
 * 炼金炉「分享炼金能量」窗口：选择队友并输入数量，把自己的炼金能量给对方。
 * 与商人汇款的流程一致：直接扣除本人、增加队友，不产生地面物品。
 */
public class WndEnergyShare extends WndOptions {

    public WndEnergyShare() {
        super(Messages.get(Mp.class, "energy_share_title"),
                Messages.get(Mp.class, "energy_share_body", Dungeon.energy),
                targetNames());
        if (targetNames().length == 0) {
            GameScene.show(new WndMessage(Messages.get(Mp.class, "energy_share_no_targets")));
        }
    }

    private static List<Mp.PlayerInfo> targets() {
        ArrayList<Mp.PlayerInfo> out = new ArrayList<>();
        for (Mp.PlayerInfo p : Mp.get().getPlayerList()) {
            if (p == null || p.isSelf) continue;
            if (p.name == null || p.name.trim().isEmpty()) continue;
            out.add(p);
        }
        return out;
    }

    private static String[] targetNames() {
        List<Mp.PlayerInfo> list = targets();
        String[] names = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            Mp.PlayerInfo p = list.get(i);
            names[i] = p.isHost ? Messages.get(Mp.class, "remit_host_name", p.name)
                    : p.name;
        }
        return names;
    }

    @Override
    protected void onSelect(int index) {
        super.onSelect(index);
        List<Mp.PlayerInfo> list = targets();
        if (index < 0 || index >= list.size()) return;
        final int targetId = list.get(index).id;
        final String targetName = list.get(index).name;
        GameScene.show(new WndTextInput(
                Messages.get(Mp.class, "energy_share_amount_title", targetName),
                Messages.get(Mp.class, "energy_share_amount_body", Dungeon.energy),
                "10", 9, false,
                Messages.get(Mp.class, "ok"),
                Messages.get(Mp.class, "cancel")) {
            @Override
            public void onSelect(boolean positive, String text) {
                if (!positive) return;
                int amount;
                try {
                    amount = Integer.parseInt(text.trim());
                } catch (Throwable t) {
                    GLog.w(Messages.get(Mp.class, "energy_share_invalid"));
                    return;
                }
                if (!Mp.get().shareEnergy(targetId, amount)) {
                    GLog.w(Messages.get(Mp.class, "energy_share_invalid"));
                }
            }
        });
    }
}
