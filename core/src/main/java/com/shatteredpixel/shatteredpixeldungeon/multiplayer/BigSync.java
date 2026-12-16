package com.shatteredpixel.shatteredpixeldungeon.multiplayer;

import com.badlogic.gdx.files.FileHandle;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

/**
 * 大同步线（bigsync）基础工具：
 *
 * <ul>
 *   <li>楼层快照：把已经存盘的层档清洗成可发给访客的只读世界快照；</li>
 *   <li>世界哈希：对“双方都应该知道”的静态世界内容计算稳定哈希，
 *       用于阶段 1 的同步验收与分叉检测。</li>
 * </ul>
 *
 * <p>本类只做纯数据转换，不持有网络/会话状态；传输与缓存由 {@link Mp} 负责。</p>
 */
public final class BigSync {

    /** 快照载荷格式版本（清洗规则变化时递增）。 */
    public static final int SNAPSHOT_VERSION = 1;

    /** 层档 bundle 中 Level 的键名（与 Dungeon.saveLevel 一致）。 */
    public static final String LEVEL_KEY = "level";

    private BigSync() {
    }

    /**
     * 从已存盘的层档生成快照字节。
     *
     * <p>仅清空房主的探图（visited/mapped），保留地形、机关、植物、地面物品、
     * 怪物与 Boss 状态。直接操作嵌套 Bundle，不反序列化 Level，避免在访客
     * 尚未进入世界时触发自定义怪物的 restore 副作用。</p>
     *
     * @param depthFilePath 层档路径（GamesInProgress.depthFile 的结果）
     * @return 清洗后的层档 bundle 字节
     * @throws IOException 读取/序列化失败
     */
    public static byte[] buildSnapshot(String depthFilePath) throws IOException {
        Bundle file = FileUtils.bundleFromFile(depthFilePath);
        if (file == null) {
            throw new IOException("level bundle missing: " + depthFilePath);
        }
        return cleanAndWrite(file, depthFilePath);
    }

    /**
     * 从内存中的层档字节生成快照（STATE 已携带房主当前层档，可直接清洗后缓存）。
     *
     * @param levelFileBytes 层档 bundle 字节
     * @return 清洗后的层档 bundle 字节
     * @throws IOException 解析/序列化失败
     */
    public static byte[] buildSnapshot(byte[] levelFileBytes) throws IOException {
        if (levelFileBytes == null) {
            throw new IOException("level bundle bytes missing");
        }
        Bundle file = Bundle.read(new ByteArrayInputStream(levelFileBytes));
        if (file == null) {
            throw new IOException("level bundle parse failed");
        }
        return cleanAndWrite(file, "<memory>");
    }

    /**
     * 从内存中的当前层生成快照字节（访客把本地生成、房主尚未生成的层上传给房主）。
     * 与文件快照一样清空探图，保留地形/物品/怪物。
     */
    public static byte[] buildSnapshotFromLevel(Level level) throws IOException {
        if (level == null) {
            throw new IOException("level is null");
        }
        Bundle file = new Bundle();
        file.put(LEVEL_KEY, level);
        return cleanAndWrite(file, "<live-level>");
    }

    /**
     * 接收楼层主控上传的层档时，保留房主自己在该层的探图。
     *
     * <p>楼层主控上传的层档由 {@link #buildSnapshotFromLevel(Level)} 生成，
     * visited/mapped 会被清空（避免把访客探图泄漏给别人）。如果房主已经探索过
     * 该层，直接覆盖层档会让房主回来时地图变黑；这里把旧层档的探图按位 OR
     * 回上传层档后再写给房主。</p>
     *
     * @param incoming    上传的层档字节
     * @param existingPath 房主原有的层档路径（不存在时直接返回 incoming）
     * @return 合并后的层档字节
     * @throws IOException 解析/序列化失败
     */
    public static byte[] mergeExplored(byte[] incoming, String existingPath) throws IOException {
        if (incoming == null || existingPath == null) return incoming;
        FileHandle f = FileUtils.getFileHandle(existingPath);
        if (!f.exists() || f.length() <= 2) return incoming;
        Bundle oldFile;
        try {
            oldFile = FileUtils.bundleFromFile(existingPath);
        } catch (Throwable t) {
            return incoming;
        }
        if (oldFile == null) return incoming;
        Bundle oldLevel = oldFile.getBundle(LEVEL_KEY);
        if (oldLevel == null || oldLevel.isNull()) return incoming;
        Bundle newFile = Bundle.read(new ByteArrayInputStream(incoming));
        if (newFile == null) return incoming;
        Bundle newLevel = newFile.getBundle(LEVEL_KEY);
        if (newLevel == null || newLevel.isNull()) return incoming;

        mergeBoolArray(newLevel, oldLevel, "visited");
        mergeBoolArray(newLevel, oldLevel, "mapped");

        ByteArrayOutputStream bos = new ByteArrayOutputStream(incoming.length);
        if (!Bundle.write(newFile, bos)) {
            throw new IOException("merge explored write failed");
        }
        return bos.toByteArray();
    }

    private static void mergeBoolArray(Bundle target, Bundle source, String key) {
        boolean[] a = target.getBooleanArray(key);
        boolean[] b = source.getBooleanArray(key);
        if (a == null || b == null || a.length != b.length) return;
        boolean changed = false;
        for (int i = 0; i < a.length; i++) {
            if (!a[i] && b[i]) {
                a[i] = true;
                changed = true;
            }
        }
        if (changed) target.put(key, a);
    }

    private static byte[] cleanAndWrite(Bundle file, String label) throws IOException {
        Bundle level = file.getBundle(LEVEL_KEY);
        if (level == null || level.isNull()) {
            throw new IOException("level key missing: " + label);
        }

        boolean[] visited = level.getBooleanArray("visited");
        boolean[] mapped = level.getBooleanArray("mapped");
        if (visited != null) {
            Arrays.fill(visited, false);
            level.put("visited", visited);   // getBooleanArray 返回副本，必须显式写回
        }
        if (mapped != null) {
            Arrays.fill(mapped, false);
            level.put("mapped", mapped);
        }

        ByteArrayOutputStream bos = new ByteArrayOutputStream(8192);
        if (!Bundle.write(file, bos)) {
            throw new IOException("level bundle write failed: " + label);
        }
        return bos.toByteArray();
    }

    /**
     * 计算当前层的世界哈希。
     *
     * <p>阶段 1 只比较静态世界：地形、门/层间通道、地面物品、植物、陷阱、
     * 自定义贴图与层感觉。怪物、blob、英雄与双方各自的探图不参与比较
     * （怪物同步属于阶段 2）。</p>
     *
     * @param level 当前层
     * @return [0]=地形/结构，[1]=地面物品，[2]=机关/植物/自定义贴图
     */
    public static long[] hashLevel(Level level) {
        if (level == null) {
            return new long[]{0L, 0L, 0L};
        }
        return new long[]{
                hashTerrain(level),
                hashHeaps(level),
                hashObjects(level)
        };
    }

    /** 地形与层间结构。 */
    private static long hashTerrain(Level level) {
        StringBuilder sb = new StringBuilder(8192);
        sb.append("terrain:v1:").append(level.width()).append('x').append(level.height()).append('|');
        int[] map = level.map;
        if (map != null) {
            for (int tile : map) {
                sb.append(tile).append(',');
            }
        }
        sb.append("|locked:").append(level.locked ? 1 : 0);

        List<String> transitions = new ArrayList<>();
        if (level.transitions != null) {
            for (LevelTransition t : level.transitions) {
                if (t == null) {
                    continue;
                }
                transitions.add(t.getClass().getName()
                        + ':' + t.type
                        + ':' + t.destDepth
                        + ':' + t.destBranch
                        + ':' + t.destType
                        + ':' + t.centerCell
                        + ':' + t.left + ',' + t.top + ',' + t.right + ',' + t.bottom);
            }
        }
        Collections.sort(transitions);
        sb.append("|trans:");
        for (String s : transitions) {
            sb.append(s).append(';');
        }
        return digest(sb);
    }

    /** 地面物品（Heap 类型 + 物品类别/数量/等级）。 */
    private static long hashHeaps(Level level) {
        StringBuilder sb = new StringBuilder(4096);
        sb.append("heaps:v1|");
        if (level.heaps != null) {
            int[] keys = level.heaps.keyArray();
            Arrays.sort(keys);
            for (int pos : keys) {
                Heap heap = level.heaps.get(pos);
                if (heap == null) {
                    continue;
                }
                List<String> items = new ArrayList<>();
                if (heap.items != null) {
                    for (Item item : heap.items) {
                        if (item == null) {
                            continue;
                        }
                        items.add(item.getClass().getName()
                                + '#' + item.quantity
                                + '@' + item.level);
                    }
                }
                Collections.sort(items);
                sb.append(pos).append(':')
                        .append(heap.type).append(':')
                        .append(heap.hidden ? 1 : 0).append(':')
                        .append(String.join("+", items)).append(';');
            }
        }
        return digest(sb);
    }

    /** 植物、陷阱、自定义贴图与层感觉。 */
    private static long hashObjects(Level level) {
        StringBuilder sb = new StringBuilder(4096);
        sb.append("objects:v1|plants:");

        if (level.plants != null) {
            int[] keys = level.plants.keyArray();
            Arrays.sort(keys);
            for (int pos : keys) {
                Plant plant = level.plants.get(pos);
                if (plant != null) {
                    sb.append(pos).append(':').append(plant.getClass().getName()).append(';');
                }
            }
        }

        sb.append("|traps:");
        if (level.traps != null) {
            int[] keys = level.traps.keyArray();
            Arrays.sort(keys);
            for (int pos : keys) {
                Trap trap = level.traps.get(pos);
                if (trap != null) {
                    sb.append(pos).append(':').append(trap.getClass().getName()).append(';');
                }
            }
        }

        sb.append("|tiles:");
        List<String> tiles = new ArrayList<>();
        appendCustomTiles(tiles, level.customTiles);
        appendCustomTiles(tiles, level.customWalls);
        Collections.sort(tiles);
        for (String s : tiles) {
            sb.append(s).append(';');
        }

        sb.append("|feeling:").append(level.feeling);
        return digest(sb);
    }

    private static void appendCustomTiles(List<String> out, HashSet<CustomTilemap> set) {
        if (set == null) {
            return;
        }
        for (CustomTilemap tile : set) {
            if (tile == null) {
                continue;
            }
            out.add(tile.getClass().getName()
                    + ':' + tile.tileX + ',' + tile.tileY
                    + ',' + tile.tileW + ',' + tile.tileH);
        }
    }

    /** 对文本做 SHA-256，取前 8 字节作为 64 位稳定哈希。 */
    private static long digest(CharSequence text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(text.toString().getBytes(StandardCharsets.UTF_8));
            long value = 0L;
            for (int i = 0; i < 8; i++) {
                value = (value << 8) | (bytes[i] & 0xFFL);
            }
            return value;
        } catch (Exception e) {
            // SHA-256 在所有 JRE 上都存在；失败时返回 0 让调用方看到显式的不一致。
            return 0L;
        }
    }

    /** 16 进制格式化，日志用。 */
    public static String hex(long value) {
        return String.format("%016x", value);
    }

    // ---------------------------------------------------------------- 物品同步

    /**
     * 序列化单个物品（用于拾取授权/丢弃请求）。
     *
     * @param item 物品
     * @return bundle 字节
     * @throws IOException 序列化失败
     */
    public static byte[] serializeItem(Item item) throws IOException {
        if (item == null) {
            throw new IOException("item is null");
        }
        Bundle bundle = new Bundle();
        bundle.put("item", item);
        ByteArrayOutputStream bos = new ByteArrayOutputStream(256);
        if (!Bundle.write(bundle, bos)) {
            throw new IOException("item bundle write failed");
        }
        return bos.toByteArray();
    }

    /**
     * 反序列化物品。
     *
     * @param data bundle 字节
     * @return 物品；失败返回 null
     */
    public static Item deserializeItem(byte[] data) {
        try {
            Bundle bundle = Bundle.read(new ByteArrayInputStream(data));
            if (bundle == null) {
                return null;
            }
            Item item = (Item) bundle.get("item");
            rearmLitBomb(item);
            return item;
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * 序列化一个地面物品堆（用于 HEAP_EVENT）。
     * 发送前把 seen 清空，让每个访客按自己的视野重新判定可见性。
     *
     * @param heap 地面物品堆
     * @return bundle 字节
     * @throws IOException 序列化失败
     */
    public static byte[] serializeHeap(Heap heap) throws IOException {
        if (heap == null) {
            throw new IOException("heap is null");
        }
        Bundle bundle = new Bundle();
        heap.storeInBundle(bundle);
        bundle.put("seen", false);
        ByteArrayOutputStream bos = new ByteArrayOutputStream(512);
        if (!Bundle.write(bundle, bos)) {
            throw new IOException("heap bundle write failed");
        }
        return bos.toByteArray();
    }

    /**
     * 反序列化地面物品堆。
     *
     * @param data bundle 字节
     * @return 物品堆；失败返回 null
     */
    public static Heap deserializeHeap(byte[] data) {
        try {
            Bundle bundle = Bundle.read(new ByteArrayInputStream(data));
            if (bundle == null) {
                return null;
            }
            Heap heap = new Heap();
            heap.restoreFromBundle(bundle);
            if (heap.items != null) {
                for (Item item : heap.items) {
                    rearmLitBomb(item);
                }
            }
            return heap;
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * 炸弹改为“各客户端本地计时”：
     *
     * <p>燃烧中的炸弹在 bundle 里带有 {@link Bomb.Fuse}，它保存的是发送方
     * Actor 时间线上的绝对时间；直接 restore 会被接收方再加一次 {@code Actor.now}，
     * 导致引信被推迟到很久之后（表现为只有扔出者本地爆炸）。这里丢弃该时间，
     * 以接收方本机时间重新点燃 2 回合引信。未点燃的炸弹（fuse == null）保持不变。</p>
     */
    private static void rearmLitBomb(Item item) {
        if (!(item instanceof Bomb)) {
            return;
        }
        Bomb bomb = (Bomb) item;
        if (bomb.fuse == null) {
            return;
        }
        bomb.fuse.snuff();
        bomb.fuse = null;
        Actor.addDelayed(bomb.fuse = bomb.createFuse().ignite(bomb), 2);
        Mp.syncLog("bomb fuse re-armed locally: %s", bomb.getClass().getSimpleName());
    }

    // ---------------------------------------------------------------- 范围效果（Blob）同步

    /**
     * 序列化一个范围效果（火焰/毒气/冰霜等 Blob）的完整状态。
     *
     * <p>Blob 的 {@code storeInBundle} 会包含类特有字段（例如腐蚀气体的强度）和
     * 每格强度数组，因此比只传格子更完整。发送方必须确保当前处于 Actor 空闲窗口。</p>
     *
     * @param blob 范围效果
     * @return bundle 字节
     * @throws IOException 序列化失败
     */
    public static byte[] serializeBlob(Blob blob) throws IOException {
        if (blob == null) {
            throw new IOException("blob is null");
        }
        Bundle bundle = new Bundle();
        blob.storeInBundle(bundle);
        ByteArrayOutputStream bos = new ByteArrayOutputStream(2048);
        if (!Bundle.write(bundle, bos)) {
            throw new IOException("blob bundle write failed");
        }
        return bos.toByteArray();
    }

    /**
     * 拷贝 Blob 的每格强度，供同步窗口内做变化检测。
     *
     * @param blob 范围效果（可为 null）
     * @param length 当前层格子数
     * @return 长度为 length 的副本（无数据时为全 0）
     */
    public static int[] blobCells(Blob blob, int length) {
        int[] result = new int[Math.max(length, 0)];
        if (blob != null && blob.cur != null && length > 0) {
            System.arraycopy(blob.cur, 0, result, 0, Math.min(length, blob.cur.length));
        }
        return result;
    }

    /** {@link #applyBlobState} 的结果。 */
    public static final class BlobApplyResult {
        /** 应用后的 Blob 实例。 */
        public Blob blob;
        /** 是否是本次新建的 Blob（调用方需要补挂渲染/Actors）。 */
        public boolean created;
        /** 是否是“清空”状态（未携带任何格子）。 */
        public boolean cleared;
    }

    /**
     * 把收到的 Blob 状态应用到当前层。
     *
     * <p>已有同类 Blob 时原地恢复（保留 Actor 身份与 emitter），新类则创建实例并
     * 通过 {@link GameScene#add(Blob)} 加入 Actor 队列与渲染层。空的 bundle 表示
     * 清空该类范围效果。</p>
     *
     * @param className Blob 类名
     * @param data 序列化 bundle；null/空数组表示清空
     * @param level 目标层（必须是当前层）
     * @return 应用结果；类名非法/数据损坏返回 null
     */
    public static BlobApplyResult applyBlobState(String className, byte[] data, Level level) {
        if (className == null || level == null || level.blobs == null) {
            return null;
        }

        Class<?> raw;
        try {
            raw = Class.forName(className);
        } catch (Throwable t) {
            return null;
        }
        if (!Blob.class.isAssignableFrom(raw)) {
            return null;
        }
        @SuppressWarnings("unchecked")
        Class<? extends Blob> cls = (Class<? extends Blob>) raw;

        Bundle bundle = null;
        if (data != null && data.length > 0) {
            try {
                bundle = Bundle.read(new ByteArrayInputStream(data));
            } catch (Throwable t) {
                return null;
            }
            if (bundle == null) {
                return null;
            }
        }

        int length = level.length();
        Blob blob = level.blobs.get(cls);
        boolean created = false;
        if (blob == null) {
            if (bundle == null) {
                return null;    // 没有旧对象也没有新状态：无需创建
            }
            try {
                blob = cls.newInstance();
            } catch (Throwable t) {
                return null;
            }
            created = true;
        }
        resetBlob(blob, length);

        if (bundle != null) {
            try {
                blob.restoreFromBundle(bundle);
            } catch (Throwable t) {
                return null;
            }
            blob.area.setEmpty();
            blob.setupArea();
        }

        if (created) {
            level.blobs.put(cls, blob);
            GameScene.add(blob);
        }

        // 新建 Blob 的 timeToNow 必须放在 Actor.add 之后：
        // Actor.add 会把 now 再加一次，提前设置会让它被推迟整整一个“当前时间”。
        // 已有 Blob 也统一从本机当前时刻继续，避免带入发送方的时间线。
        if (bundle != null) {
            blob.timeToNow();
        }

        // 重建地形标志位：EternalFire 等 Blob 通过 onBuildFlagMaps 控制 passable，
        // 只恢复 cur/volume 而不重建标志位会导致魔法火墙已清除但其他玩家仍然过不去。
        try {
            level.buildFlagMaps();
        } catch (Throwable ignored) {
        }

        BlobApplyResult result = new BlobApplyResult();
        result.blob = blob;
        result.created = created;
        result.cleared = (bundle == null);
        return result;
    }

    /** 清空 Blob 的格子数据，保留实例/emitter（恢复前先重置，避免 volume 叠加）。 */
    private static void resetBlob(Blob blob, int length) {
        blob.resetForSync(length);
    }
}
