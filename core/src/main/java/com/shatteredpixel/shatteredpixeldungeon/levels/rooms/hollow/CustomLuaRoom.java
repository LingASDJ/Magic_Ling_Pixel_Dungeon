package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.hollow;

import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.EMPTY;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.EMPTY_DECO;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.WALL;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.ConnectionRoom;
import com.watabou.utils.Point;

import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.jse.JsePlatform;

import java.io.InputStream;

public abstract class CustomLuaRoom extends ConnectionRoom {

    public int width = 0;
    public int height = 0;
    public String map_lua_file;
    public int[] pre_map;

    @Override
    public int minWidth() {
        return width;
    }
    @Override
    public int minHeight() {
        return height;
    }
    @Override
    public int maxWidth() {
        return width;
    }
    @Override
    public int maxHeight() {
        return height;
    }

    // 从Lua文件加载地图数据
    public int[] loadMapFromLua(String t) {
        try {
            Globals globals = JsePlatform.standardGlobals();

            InputStream inputStream = Gdx.files.internal(map_lua_file).read();

            if (inputStream == null) {
                inputStream = CustomLuaRoom.class.getResourceAsStream("/" + t);

                if (inputStream == null) {
                    throw new RuntimeException("The file map_room.lua cannot be found. Try the following path:: " +
                            "assets/" + t + " and " +
                            "/" + t);
                }
            }

            LuaValue chunk = globals.load(inputStream, "map_room.lua", "t", globals);
            LuaValue result = chunk.call();

            LuaValue layers = result.get("layers");
            if (!layers.istable()) {
                throw new RuntimeException("The ‘layers’ table was not found in the Lua file. Your Lua file may be corrupted.");
            }

            LuaValue layer1 = layers.get(1);
            if (!layer1.istable()) {
                throw new RuntimeException("The first layer was not found in the Lua file. Your Lua file may be corrupted.");
            }

            LuaValue data = layer1.get("data");
            if (!data.istable()) {
                throw new RuntimeException("The ‘data’ array was not found in the Lua file. Your Lua file may be corrupted.");
            }

            int size = data.length();
            int[] mapData = new int[size];
            for (int i = 1; i <= size; i++) {
                mapData[i-1] = data.get(i).toint();
            }

            return mapData;
        } catch (Exception e) {
            return null;
        }
    }

    private static int codeToTerrain(int code){
        switch (code){
            case 0:
                return Terrain.WATER;
            case 1:
                return EMPTY;
            case 50:
                return Terrain.WALL_DECO;
            case 65:
                return Terrain.ALCHEMY;
            case 67:
                return Terrain.HIGH_GRASS;
            case 73:
                return Terrain.STATUE;
            case 74:
                return Terrain.STATUE_SP;
            case 5: case 11:
                return Terrain.EMPTY_SP;
            case 51:
                return Terrain.BOOKSHELF;
            case 57:
                return Terrain.DOOR;
            case 59:
                return Terrain.LOCKED_DOOR;
            case 72:
                return Terrain.GOLDEN_DOOR;
            case 84:
                return Terrain.CRYSTAL_DOOR;
            case 49:
                return Terrain.WALL;
            case 25:
                return Terrain.CHASM;
            case 88:
                return Terrain.GRASS;
            case 20:
                return Terrain.EMPTY_WELL;
            case 21:
                return Terrain.PEDESTAL;
            default:
                return EMPTY_DECO;
        }
    }

    private static void set(Level level, int x, int y, int value) {
        level.map[x + y * level.width()] = value;
    }

    @Override
    public boolean canPlaceTrap(Point p) {
        return false;
    }

    @Override
    public void paint(Level level) {
        if (pre_map == null) {
            pre_map = loadMapFromLua(map_lua_file);
        }
        Painter.fill(level, this, 0, WALL);

        for (int i = left + 1; i <= right-1; i++) {
            for (int j = top + 1; j <= bottom-1; j++) {
                int dx = i - (left + 1);
                int dy = j - (top + 1);
                int index = dy * (minWidth()-2) + dx;
                if (index >= 0) {
                    if (index < pre_map.length) {
                        set(level, i, j, codeToTerrain(pre_map[index]));
                    }
                }
            }
        }

        for (Door door : connected.values()) {
            door.set( Door.Type.REGULAR );
        }
    }

    public static abstract class FullLuaCustomRoom extends CustomLuaRoom {
        @Override
        public void paint(Level level) {
            if (pre_map == null) {
                pre_map = loadMapFromLua(map_lua_file);
            }
            if (pre_map == null) return;

            int roomW = width;
            int roomH = height;
            for (int dx = 0; dx < roomW; dx++) {
                for (int dy = 0; dy < roomH; dy++) {
                    int roomX = left + dx;
                    int roomY = top + dy;
                    int idx = dy * roomW + dx;
                    if (idx < pre_map.length) {
                        int terrainId = codeToTerrain(pre_map[idx]);
                        CustomLuaRoom.set(level, roomX, roomY, terrainId);
                    }
                }
            }

            // 自定义地图的外圈必须是实体墙，避免地图里的水/裂隙等边界地形
            // 覆盖相邻房间共享的墙体，或形成破坏其他区域的通道。
            // 连接门的位置会在 RegularPainter.paintDoors 中统一改写为门地形。
            for (int x = left; x <= right; x++) {
                sealBoundary(level, x + top * level.width());
                sealBoundary(level, x + bottom * level.width());
            }
            for (int y = top; y <= bottom; y++) {
                sealBoundary(level, left + y * level.width());
                sealBoundary(level, right + y * level.width());
            }

            for (Door door : connected.values()) {
                door.set(  Door.Type.REGULAR );
            }

        }

        private static void sealBoundary(Level level, int cell) {
            int terrain = level.map[cell];
            if ((Terrain.flags[terrain] & Terrain.SOLID) == 0) {
                level.map[cell] = WALL;
            }
        }
    }

}
