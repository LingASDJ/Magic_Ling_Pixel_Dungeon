package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.tomb;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.hollow.CustomLuaRoom;
import com.watabou.utils.Point;

/**
 * 古墓 · 教堂隐藏房（9×9）。
 *
 * <p>内容规则：
 * <ul>
 *   <li>左上：75% 一张卷轴，25% 两张卷轴；</li>
 *   <li>左下：一瓶药水 + 一座炼金炉；</li>
 *   <li>右上：两片炖肉，另有 1% 概率出现丰收号角；若本局号角已经出现过，
 *       则整个右上区域不生成任何东西；</li>
 *   <li>右下：高草，随机 1~3 个敌人；处于本房间内的敌人受到伤害降低 15%。</li>
 * </ul>
 */
public class TombHiddenRoom extends CustomLuaRoom.FullLuaCustomRoom {

    {
        width = 11;
        height = 11;
        map_lua_file = Assets.Map_Luas.Tomb_DIY_PLAYER_ONE;
    }

    @Override
    public int maxConnections(int direction) {
        return 1;
    }

    @Override
    public boolean canConnect(Point p) {
        int midX = left + 5;
        int midY = top + 5;
        if (p.x == midX && p.y == top) return true;
        if (p.x == midX && p.y == bottom) return true;
        if (p.x == left && p.y == midY) return true;
        return p.x == right && p.y == midY;
    }

}