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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;

import java.util.List;

/**
 * 给 Boss / NPC / 特殊脚本使用的多人联机 API。
 *
 * <p>作者写新 Boss 时，把“唯一英雄”的写法替换成这里的方法即可：
 * <ul>
 *   <li>{@code Dungeon.hero} → {@link #nearestTarget(Char)}，或
 *       {@link #targets()} 遍历全部玩家；</li>
 *   <li>{@code ch == Dungeon.hero} → {@link #isPartyPlayer(Char)}；</li>
 *   <li>打断玩家 → {@link #interrupt(Char)}；</li>
 *   <li>全队安全传送 → {@link #teleportPartyTo(int)}。</li>
 * </ul>
 *
 * <p>注意：返回的是 {@link Char}（房主 Hero 或访客代理），不要强转 {@code Hero}；
 * 如果 Boss 必须使用 Hero 专属字段（背包/天赋/职业），需要先做完整的访客 Hero
 * 权威镜像，单靠目标 API 不够。</p>
 */
public final class MpPartyApi {

    private MpPartyApi() {
    }

    /** 当前是否是联合对抗/异界同战中的多人战斗环境。 */
    public static boolean isActive() {
        return Mp.get().isCoopMode() && Mp.get().isConnected();
    }

    /** 当前权威端的全部存活玩家目标（房主英雄 + 同层访客代理）。 */
    public static List<Char> targets() {
        return Mp.get().partyTargets();
    }

    /**
     * 最近的、当前可见的存活玩家；没有可见目标时返回 {@code null}。
     *
     * <p>等价于原来的 {@code Dungeon.hero} 目标选择，但会跳过隐身和不可见玩家。</p>
     */
    public static Char nearestTarget(Char source) {
        return Mp.get().nearestPartyTarget(source);
    }

    /** 最近的可见玩家所在格；没有可见目标时返回 {@code fallback}。 */
    public static int nearestTargetPos(Char source, int fallback) {
        return Mp.get().nearestPartyTargetPos(source, fallback);
    }

    /** 是否是玩家目标（房主英雄或访客代理）。 */
    public static boolean isPartyPlayer(Char c) {
        return Mp.get().isPartyPlayerTarget(c);
    }

    /** 打断玩家当前动作（只对真实 Hero 生效，代理会被安全忽略）。 */
    public static void interrupt(Char c) {
        Mp.get().interruptPartyTarget(c);
    }

    /** 把全队传送到指定格附近的安全空格（Boss 阶段切换/安全层使用）。 */
    public static void teleportPartyTo(int cell) {
        Mp.get().partyTeleportTo(cell);
    }
}
