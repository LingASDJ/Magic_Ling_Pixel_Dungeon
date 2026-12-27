package com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.SeedFinderScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Archs;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndError;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SeedFindLogScene extends PixelScene {

    public ScrollPane list;
    public static String s;
    public static CreditsBlock txt;
    public static RenderedTextBlock r;
    public static Thread thread;
    public static Component content;
    public WndTextInput wndTextInput;

    public static boolean powerMode = false;
    public static SeedResult lastResult = null;
    /** 上一次成功查种结果的种子码，供复制按钮使用 */
    public static String lastSeedCode = "";
    private RedButton btnCopy;
    public static int searchedFloors = 15;
    /** 当前运行中的协调器（统一新版查种实现），供停止与进度轮询 */
    private static SeedFinderCoordinator legacyCoordinator = null;

    private static final long UI_UPDATE_INTERVAL_MS = 100L;
    private long lastUiUpdate = 0;
    private String lastUiText = "";

    public static int safeParseInt(String str, int defaultValue) {
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /** 从完整物品清单首行提取数字种子（"Seed: xxx (123456) Items:" → "123456"）；找不到返回 null */
    private static String extractSeed(String log) {
        if (log == null || log.isEmpty()) return null;
        int nl = log.indexOf('\n');
        String firstLine = nl < 0 ? log : log.substring(0, nl);
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\((\\d{1,})\\)").matcher(firstLine);
        return m.find() ? m.group(1) : null;
    }

    /**
     * 安全校验：当前场景是否仍为SeedFindLogScene，避免操作已销毁的UI
     */
    public static boolean isSceneActive() {
        return ShatteredPixelDungeon.scene() instanceof SeedFindLogScene;
    }

    @Override
    public void create() {
        super.create();

        final float colWidth = 120;
        final float fullWidth = colWidth * (landscape() ? 2 : 1);

        int w = Camera.main.width;
        int h = Camera.main.height;

        Archs archs = new Archs();
        archs.setSize(w, h);
        add(archs);

        add(new ColorBlock(w, h, 0x88000000));

        list = new ScrollPane(new Component());
        add(list);
        content = list.content();
        addCopySeedButton();

        // 查找进行中：恢复显示状态
        if (thread != null && thread.isAlive()) {
            content.clear();
            if (s != null) {
                txt = new CreditsBlock(true, Window.TITLE_COLOR, s);
                txt.setRect((Camera.main.width - colWidth) / 2f, 12, colWidth, 0);
                content.add(txt);
                content.setSize(fullWidth, txt.bottom() + 10);
            }
            list.setRect(0, 0, w, h);
            list.scrollTo(0, 0);

            // 上一次结果仍可复制时启用复制按钮（按钮常驻，仅按可用性变暗）
            if (lastSeedCode != null && !lastSeedCode.isEmpty()) {
                btnCopy.enable(true);
            }

            // 重建进度文本，避免静态引用失效
            if (r == null) {
                r = PixelScene.renderTextBlock(Messages.get(SeedFinder.class, "seedfinder"), 9);
                r.maxWidth(w - 40);
                r.setPos(20, 20);
            }
            addToFront(r);
            return;
        }

        s = null;
        r = null;
        txt = null;
        lastSeedCode = "";

        ShatteredPixelDungeon.scene().addToFront(wndTextInput = new WndTextInput(
                Messages.get(this, "title"),
                Messages.get(this, "body"),
                SPDSettings.seeditemsText(),
                1000,
                true,
                Messages.get(this, "find"),
                Messages.get(this, "format")
        ) {
            @Override
            public void onSelect(boolean positive, String text) {
                int floor = SPDSettings.seedfinderFloors();
                boolean floorOption = false;
                String up_to_floor = "floor end";
                String strFloor = "floor";

                SPDSettings.seeditemsText(text);

                if (text.contains(up_to_floor)) {
                    floorOption = true;
                    String fl = text.split(strFloor)[0].trim();
                    floor = Math.min(safeParseInt(fl, 15), 30);
                }

                if (positive && !text.isEmpty() && floorOption) {
                    String[] itemList = floorOption
                            ? Arrays.copyOfRange(text.split("\n"), 1, text.split("\n").length)
                            : text.split("\n");

                    // 格式校验：每行只能有一个查询条件，不能包含中文/英文逗号
                    for (String line : itemList) {
                        if (line == null || line.trim().isEmpty()) continue;
                        if (line.contains("，") || line.contains(",")) {
                            String msg = Messages.get(SeedFindLogScene.class,"error_format");
                            ShatteredPixelDungeon.scene().add(new WndError(msg){
                                @Override
                                public void hide() {
                                    super.hide();
                                    ShatteredPixelDungeon.switchNoFade(SeedFindLogScene.class);
                                }
                            });
                            return;
                        }
                    }

                    content.clear();
                    lastSeedCode = "";

                    // 初始化进度文本，杜绝abc残留
                    r = PixelScene.renderTextBlock(Messages.get(SeedFinder.class, "seedfinder"), 7);
                    r.maxWidth(w - 40);
                    r.setPos(20, 20);
                    ShatteredPixelDungeon.scene().addToFront(r);

                    list.setRect(0, 0, w, h);
                    list.scrollTo(0, 0);

                    final int finalFloor = floor;
                    searchedFloors = finalFloor;

                    // 启动新线程前先终止旧线程
                    stopSearchThread();

                    thread = new Thread(() -> {
                        SeedResult res;
                        try {
                            // 统一使用新版查种实现：文本行 → WantedTarget → 协调器（多进程/单进程线程查找）
                            final ArrayList<WantedTarget> targets = SeedFinder.parseWanted(itemList);
                            final int workers = SeedFinderCoordinator.resolveWorkers(
                                    SPDSettings.PlusSearch() ? SPDSettings.PlusThread() : 1);
                            if (SeedFinderCoordinator.launcher == null) {
                                res = new SeedResult(Messages.get(SeedFindLogScene.class, "not_supported"),
                                        "", new ArrayList<>(), false);
                            } else {
                                legacyCoordinator = new SeedFinderCoordinator(
                                        targets, finalFloor, HeroClass.WARRIOR, workers);
                                legacyCoordinator.run();
                                String log = legacyCoordinator.lastResult;
                                String fullLog = log;
                                String seedStr = extractSeed(log);
                                ArrayList<String> matchedInfo = new ArrayList<>();
                                // 解析清单尾部的“匹配楼层”区块（reportHit 追加），填回弹窗楼层列表
                                String marker = "\n" + Messages.get(SeedFinder.class, "matched_floors");
                                int markerIdx = log.indexOf(marker);
                                if (markerIdx >= 0) {
                                    String block = log.substring(markerIdx + marker.length());
                                    for (String line : block.split("\n")) {
                                        String t = line.trim();
                                        if (!t.isEmpty()) matchedInfo.add(t);
                                    }
                                }
                                res = new SeedResult(fullLog, seedStr, matchedInfo, seedStr != null);
                            }
                        } catch (Exception e) {
                            Gdx.app.error("SeedFinder", "Search failed", e);
                            // 异常构造失败结果
                            res = new SeedResult("Search Error: " + e.getMessage(), "", new ArrayList<>(), false);
                        }

                        SeedResult finalRes = res;
                        Gdx.app.postRunnable(() -> {
                            // 核心修复：UI操作前先校验场景是否存活
                            if (!isSceneActive()) return;

                            // 组件销毁则跳过操作
                            if (r != null) {
                                r.destroy();
                                r = null;
                            }

                            if (content == null) return;

                            // 将完整日志赋值给全局字符串s
                            s = finalRes.fullLog;

                            txt = new CreditsBlock(true, Window.TITLE_COLOR, s);
                            txt.setRect((Camera.main.width - colWidth) / 2f, 12, colWidth, 0);

                            // 二次校验：防止content已被销毁导致members空指针
                            try {
                                content.add(txt);
                                content.setSize(fullWidth, txt.bottom() + 10);
                            } catch (NullPointerException e) {
                                Gdx.app.debug("SeedFinder", "UI already destroyed, skip update");
                                return;
                            }

                            if (list != null && list.isActive()) {
                                list.setRect(0, 0, w, h);
                                list.scrollTo(0, 0);
                            }

                            if (finalRes.success) {
                                StringBuilder msg = new StringBuilder();

                                String resCode;
                                try {
                                    resCode = DungeonSeed.convertToCode(Long.parseLong(finalRes.seedStr));
                                } catch (Exception e) {
                                    resCode = finalRes.seedStr;
                                }
                                lastSeedCode = resCode;
                                if (btnCopy != null) btnCopy.enable(true);
                                msg.append(Messages.get(SeedFindLogScene.class, "found_seed"))
                                        .append(resCode).append(" (").append(finalRes.seedStr).append(")\n");
                                msg.append(Messages.get(SeedFindLogScene.class, "code"))
                                        .append(SPDSettings.challenges()).append("\n\n");

                                msg.append(Messages.get(SeedFindLogScene.class, "match_floor_list")).append("\n");
                                if (finalRes.matchedInfo == null || finalRes.matchedInfo.isEmpty()) {
                                    // 未启用目标匹配或全部未命中：无楼层明细（完整清单见上方滚动区）
                                    msg.append("-\n");
                                } else {
                                    for (String info : finalRes.matchedInfo) {
                                        msg.append("- ").append(info).append("\n");
                                    }
                                }

                                msg.append("\n").append(Messages.get(SeedFindLogScene.class, "scroll_full_log"));

                                String winTitle = Messages.get(SeedFindLogScene.class, "window_title");
                                WndError resultWindow = new WndError(Icons.CATALOG, winTitle, msg.toString());
                                // 结果窗口自带一个“复制”按钮，避免结果窗口的遮罩挡住场景左上角按钮
                                RedButton copyBtn = new RedButton(Messages.get(SeedFindScene.class, "copy_yes"), 8) {
                                    @Override
                                    protected void onClick() {
                                        if (lastSeedCode != null && !lastSeedCode.isEmpty()) {
                                            SPDSettings.customSeed(lastSeedCode);
                                            if (parent instanceof Window) {
                                                ((Window) parent).hide();
                                            }
                                        }
                                    }
                                };
                                copyBtn.setRect(0, 0, 0, 18);
                                resultWindow.addToBottom(copyBtn, 2, 2);
                                ShatteredPixelDungeon.scene().addToFront(resultWindow);
                                // 不自动写入自定义种子栏：查种只是查询，是否使用应由玩家决定。
                                // 保存记录提示（旧版功能：成功查种后询问是否保存，最多 5 条）
                                // promptSaveRecord(finalRes);
                            } else {
                                lastSeedCode = "";
                            }
                        });
                    });
                    thread.setName("SeedFinder-Worker");
                    thread.setDaemon(true);
                    thread.start();
                } else {
                    SPDSettings.seeditemsText(Messages.get(SeedFindLogScene.class, "initial_value"));
                    ShatteredPixelDungeon.switchScene(SeedFinderScene.class);
                }
            }
        });

        ExitButton btnExit = new ExitButton() {
            @Override
            protected void onClick() {
                stopSearchAndCleanup();
                ShatteredPixelDungeon.switchNoFade(SeedFinderScene.class);
                System.gc();
            }
        };
        btnExit.setPos(Camera.main.width - btnExit.width(), 0);
        addToFront(btnExit);

        fadeIn();
    }

    @Override
    public void update() {
        super.update();

        Thread t = thread;
        if (t == null || !t.isAlive() || r == null) return;

        long now = System.currentTimeMillis();
        if (now - lastUiUpdate < UI_UPDATE_INTERVAL_MS) return;
        lastUiUpdate = now;

        StringBuilder sb = new StringBuilder();
        sb.append(Messages.get(SeedFinder.class, "seedfinder")).append("\n\n")
                .append(Messages.get(SeedFinder.class, "challenges_code"))
                .append(SPDSettings.challenges()).append("\n\n");

        long[] ws = SeedFinderCoordinator.workerSeeds;
        if (ws != null) {
            sb.append(Messages.get(SeedFinder.class, "threads", ws.length)).append("\n\n");
            for (int ts = 0; ts < ws.length; ts++) {
                long s = ws[ts];
                if (s >= 0) {
                    String seedCode;
                    try {
                        seedCode = DungeonSeed.convertToCode(s);
                    } catch (Exception e) {
                        seedCode = Long.toString(s);
                    }
                    sb.append(Messages.get(SeedFinder.class, "thread_seed", ts + 1, seedCode)).append("\n");
                }
            }
        }

        String text = sb.toString();
        if (text.equals(lastUiText)) return;
        lastUiText = text;

        r.text(text);
        r.setPos(uiCamera.width / 3f, uiCamera.height / 3f);
    }

    /** 老查种界面的“复制种子码”按钮：只有玩家显式点击后才写入自定义种子栏 */
    private void addCopySeedButton() {
        btnCopy = new RedButton(Messages.get(SeedFindScene.class, "copy_yes"), 8) {
            @Override
            protected void onClick() {
                if (lastSeedCode == null || lastSeedCode.isEmpty()) return;

                addToFront(new WndOptions(Icons.get(Icons.RENAME_ON),
                        Messages.get(SeedFindScene.class, "copy_title"),
                        Messages.get(SeedFindScene.class, "copy_body"),
                        Messages.get(SeedFindScene.class, "copy_yes"),
                        Messages.get(SeedFindScene.class, "copy_no")) {
                    @Override
                    protected void onSelect(int index) {
                        if (index == 0) {
                            SPDSettings.customSeed(lastSeedCode);
                        }
                    }
                });
            }
        };
        addToFront(btnCopy);
        btnCopy.setRect(0, 0, 44, 18);
        btnCopy.enable(true);
    }

    /**
     * 停止查找线程并清理UI静态引用
     */
    private void stopSearchAndCleanup() {
        stopSearchThread();
        if (r != null) {
            r.destroy();
            r = null;
        }
        txt = null;
        content = null;
        s = null;
    }

    private static void stopSearchThread() {
        SeedFinderCoordinator c = legacyCoordinator;
        if (c != null) c.stop();
        legacyCoordinator = null;
        if (thread != null && thread.isAlive()) thread.interrupt();
        thread = null;
        // 复位内存态种子，避免中断后残留覆盖正常游戏种子
        Dungeon.overrideSeed = -1;
    }

    @Override
    public void destroy() {
        // 场景销毁时必须清理所有静态UI引用，杜绝回调空指针
        stopSearchAndCleanup();
        super.destroy();
    }

    @Override
    protected void onBackPressed() {
        stopSearchAndCleanup();
        ShatteredPixelDungeon.switchNoFade(SeedFinderScene.class);
        System.gc();
    }

    public static class CreditsBlock extends Component {

        boolean large;
        public RenderedTextBlock body;

        public CreditsBlock(boolean large, int highlight, String body) {
            super();
            this.large = large;
            this.body = PixelScene.renderTextBlock(body, 6);
            if (highlight != -1)
                this.body.setHightlighting(true, highlight);
            if (large)
                this.body.align(RenderedTextBlock.CENTER_ALIGN);
            add(this.body);
        }

        @Override
        protected void layout() {
            super.layout();
            float topY = top();
            if (large) {
                body.maxWidth((int) width());
                body.setPos(x + (width() - body.width()) / 2f, topY);
            } else {
                topY += 1;
                body.maxWidth((int) width());
                body.setPos(x, topY);
            }
            topY += body.height();
            height = Math.max(height, topY - top());
        }
    }

    /** 查种成功后询问是否保存记录 */
    private static void promptSaveRecord(final SeedResult res) {
        ShatteredPixelDungeon.scene().addToFront(new WndOptions(
                Messages.get(SeedFindLogScene.class, "save_title"),
                Messages.get(SeedFindLogScene.class, "save_body"),
                Messages.get(SeedFindLogScene.class, "save_yes"),
                Messages.get(SeedFindLogScene.class, "save_no")) {
            @Override protected void onSelect(int index) {
                if (index == 0) {
                    SeedRecord rec = new SeedRecord();
                    rec.seed = res.seedStr;
                    try {
                        rec.seedCode = DungeonSeed.convertToCode(Long.parseLong(res.seedStr));
                    } catch (Exception e) {
                        rec.seedCode = res.seedStr;
                    }
                    rec.challenges = SPDSettings.challenges();
                    rec.floors = searchedFloors;
                    rec.condition = "";
                    rec.time = System.currentTimeMillis();
                    rec.matchedInfo = new ArrayList<>(res.matchedInfo);
                    rec.floorItems = res.floorItems != null ? res.floorItems : new java.util.HashMap<>();
                    SeedRecordManager.saveRecord(rec);
                    ShatteredPixelDungeon.scene().addToFront(new WndError(Icons.CATALOG,
                            Messages.get(SeedFindLogScene.class, "saved_title"),
                            Messages.get(SeedFindLogScene.class, "saved_body")));
                }
            }
        });
    }

    /** 打开记录管理 */
    private static void showRecords() {
        final List<SeedRecord> records = SeedRecordManager.loadAll();
        if (records.isEmpty()) {
            ShatteredPixelDungeon.scene().addToFront(new WndOptions(Icons.get(Icons.CATALOG),
                    Messages.get(SeedFindLogScene.class, "records_title"),
                    Messages.get(SeedFindLogScene.class, "records_empty")));
            return;
        }
        String[] titles = new String[records.size()];
        for (int i = 0; i < records.size(); i++) titles[i] = records.get(i).getDisplayTitle();

        ShatteredPixelDungeon.scene().addToFront(new WndOptions(
                Messages.get(SeedFindLogScene.class, "records_count", records.size()),"",
                titles) {
            @Override protected void onSelect(int index) {
                showRecordActions(records, index);
            }
        });
    }

    private static void showRecordActions(final List<SeedRecord> records, final int index) {
        final SeedRecord rec = records.get(index);
        List<String> opts = new ArrayList<>();
        opts.add(Messages.get(SeedFindLogScene.class, "action_detail"));
        if (lastResult != null) opts.add(Messages.get(SeedFindLogScene.class, "action_compare_last"));
        for (int i = 0; i < records.size(); i++) {
            if (i != index) opts.add(Messages.get(SeedFindLogScene.class, "action_compare_with",
                    records.get(i).getDisplayTitle()));
        }
        opts.add(Messages.get(SeedFindLogScene.class, "action_delete"));

        ShatteredPixelDungeon.scene().addToFront(new WndOptions(rec.getDisplayTitle(),"",
                opts.toArray(new String[0])) {
            @Override protected void onSelect(int sel) {
                if (sel == 0) {
                    StringBuilder sb = new StringBuilder();
                    sb.append(Messages.get(SeedFindLogScene.class, "detail_seed", rec.seedCode)).append("\n");
                    sb.append(Messages.get(SeedFindLogScene.class, "detail_range", rec.floors)).append("\n");
                    sb.append(Messages.get(SeedFindLogScene.class, "detail_matched")).append("\n");
                    if (rec.matchedInfo != null)
                        for (String m : rec.matchedInfo)
                            sb.append(" - ").append(m).append("\n");
                    ShatteredPixelDungeon.scene().addToFront(new WndError(Icons.CATALOG,
                            Messages.get(SeedFindLogScene.class, "detail_title"), sb.toString()));
                    return;
                }
                int compareBase = 1;
                boolean hasLast = lastResult != null;
                if (hasLast && sel == compareBase) {
                    SeedRecord cur = new SeedRecord();
                    cur.seedCode = Messages.get(SeedFindLogScene.class, "current_result");
                    cur.floorItems = lastResult.floorItems != null ? lastResult.floorItems : new java.util.HashMap<>();
                    String cmp = SeedRecordManager.compare(cur, rec);
                    ShatteredPixelDungeon.scene().addToFront(new WndError(Icons.CATALOG,
                            Messages.get(SeedFindLogScene.class, "compare_result_title"), cmp));
                    return;
                }
                int compareIdx = hasLast ? (sel - compareBase - 1) : (sel - compareBase);
                int otherCount = 0;
                int otherRecordIndex = -1;
                for (int i = 0; i < records.size(); i++) {
                    if (i == index) continue;
                    if (otherCount == compareIdx) { otherRecordIndex = i; break; }
                    otherCount++;
                }
                if (otherRecordIndex >= 0) {
                    String cmp = SeedRecordManager.compare(records.get(otherRecordIndex), rec);
                    ShatteredPixelDungeon.scene().addToFront(new WndError(Icons.CATALOG,
                            Messages.get(SeedFindLogScene.class, "compare_result_title"), cmp));
                } else {
                    SeedRecordManager.deleteRecord(index);
                    ShatteredPixelDungeon.scene().addToFront(new WndError(Icons.CATALOG,
                            Messages.get(SeedFindLogScene.class, "deleted_title"),
                            Messages.get(SeedFindLogScene.class, "deleted_body")));
                }
            }
        });
    }


}
