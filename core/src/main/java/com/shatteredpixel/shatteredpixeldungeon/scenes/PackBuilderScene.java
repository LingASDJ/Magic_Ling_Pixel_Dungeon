package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.Archs;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.DesktopFilePicker;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndError;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.DeviceCompat;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 图形化的材质包生成器场景：
 * 左侧列表以缩略图展示导入的贴图及自动匹配结果，点击卡片可放大预览并更换目标，
 * 底部填写包名后一键生成 .mlpack。
 */
public class PackBuilderScene extends PixelScene {

    private static final int BTN_HEIGHT = 18;
    private static final int GAP = 2;
    private static final int SCROLL_MARGIN = 20;
    private static final int CARD_MIN_HEIGHT = 34;
    private static final int CARD_ICON = 32;
    private static final int PICKER_ICON = 24;
    private static final float WHOLE_REGION_LIMIT = 0.5f;

    private static final int STATUS_MATCHED = 0;
    private static final int STATUS_UNCHANGED = 1;
    private static final int STATUS_AMBIGUOUS = 2;
    private static final int STATUS_NO_SIZE = 3;
    private static final int STATUS_UNREADABLE = 4;
    private static final int STATUS_ANALYZING = 5;
    private static final int STATUS_SIZE_MISMATCH = 6;

    private static Map<String, int[]> assetSizes;

    private final List<Entry> entries = new ArrayList<>();

    private boolean busy = false;
    private boolean fileDialogOpen = false;
    private String packName;

    private Component content;
    private ScrollPane list;
    private NinePatch panel;

    private StyledButton btnName;
    private StyledButton btnAdd;
    private StyledButton btnClear;
    private StyledButton btnGenerate;

    @Override
    public void create() {
        super.create();

        PixelScene.uiCamera.visible = false;

        packName = Messages.get(this, "default_name");

        int w = Camera.main.width;
        int h = Camera.main.height;

        Archs archs = new Archs();
        archs.setSize(w, h);
        addToBack(archs);

        IconTitle title = new IconTitle(Icons.get(Icons.DATA), Messages.get(this, "title"));
        title.setSize(200, 0);
        title.setPos(
                (w - title.reqWidth()) / 2f,
                (20 - title.reqWidth()) / 2f
        );
        align(title);
        add(title);

        ExitButton btnExit = new ExitButton() {
            @Override
            protected void onClick() {
                // 返回材质包列表，而不是直接回标题
                PackBuilderScene.this.onBackPressed();
            }
        };
        btnExit.setPos(w - btnExit.width(), 0);
        add(btnExit);

        float actionY = h - BTN_HEIGHT - 2;
        float nameY = actionY - BTN_HEIGHT - GAP;
        float panelTop = title.bottom() + 4;

        panel = Chrome.get(Chrome.Type.BLANK);
        int pw = w - SCROLL_MARGIN * 2;
        int ph = Math.max(40, (int) (nameY - 4 - panelTop));
        panel.size(pw, ph);
        panel.x = (w - pw) / 2f;
        panel.y = panelTop;
        align(panel);
        add(panel);

        list = new ScrollPane(new Component());
        add(list);
        content = list.content();
        content.clear();
        list.setRect(panel.x, panel.y, panel.width(), panel.height());

        btnName = new StyledButton(Chrome.Type.GREY_BUTTON_TR, nameText(), 6) {
            @Override
            protected void onClick() {
                if (!busy) {
                    editPackName();
                }
            }
        };
        btnName.multiline = true;
        btnName.setRect(panel.x, nameY, panel.width(), BTN_HEIGHT);
        add(btnName);

        float bw = (panel.width() - GAP * 2) / 3f;

        btnAdd = new StyledButton(Chrome.Type.GREY_BUTTON_TR, Messages.get(this, "add_images"), 6) {
            @Override
            protected void onClick() {
                if (!busy) {
                    pickImages();
                }
            }
        };
        btnAdd.textColor(Window.TITLE_COLOR);
        btnAdd.setRect(panel.x, actionY, bw, BTN_HEIGHT);
        add(btnAdd);

        btnClear = new StyledButton(Chrome.Type.GREY_BUTTON_TR, Messages.get(this, "clear"), 6) {
            @Override
            protected void onClick() {
                if (busy) return;
                for (Entry entry : entries) {
                    disposeThumb(entry);
                }
                entries.clear();
                refreshList();
            }
        };
        btnClear.textColor(Window.TITLE_COLOR);
        btnClear.setRect(panel.x + bw + GAP, actionY, bw, BTN_HEIGHT);
        add(btnClear);

        btnGenerate = new StyledButton(Chrome.Type.GREY_BUTTON_TR, Messages.get(this, "generate"), 6) {
            @Override
            protected void onClick() {
                if (!busy) {
                    generatePack();
                }
            }
        };
        btnGenerate.textColor(Window.TITLE_COLOR);
        btnGenerate.setRect(panel.x + (bw + GAP) * 2, actionY, bw, BTN_HEIGHT);
        add(btnGenerate);

        refreshList();
        fadeIn();
    }

    @Override
    public void update() {
        super.update();
        boolean enabled = !busy;
        if (btnAdd != null) btnAdd.active = enabled;
        if (btnClear != null) btnClear.active = enabled;
        if (btnGenerate != null) btnGenerate.active = enabled;
        if (btnName != null) btnName.active = enabled;
    }

    @Override
    protected void onBackPressed() {
        if (busy) {
            return;
        }
        ShatteredPixelDungeon.switchNoFade(TexturePackScene.class);
    }

    @Override
    public void destroy() {
        for (Entry entry : entries) {
            disposeThumb(entry);
        }
        entries.clear();
        super.destroy();
    }

    private String nameText() {
        return Messages.get(this, "pack_name_label", packName);
    }

    private void editPackName() {
        add(new WndTextInput(
                Messages.get(this, "pack_name"),
                null,
                packName,
                24,
                false,
                Messages.get(this, "ok"),
                Messages.get(this, "cancel")) {
            @Override
            public void onSelect(boolean positive, String text) {
                if (positive && text != null && !text.trim().isEmpty()) {
                    packName = text.trim();
                    btnName.text(nameText());
                }
            }
        });
    }

    private void pickImages() {
        if (!DeviceCompat.isDesktop()) {
            add(new WndError(Messages.get(this, "unsupported")));
            return;
        }
        if (fileDialogOpen) {
            return;
        }
        fileDialogOpen = true;

        DesktopFilePicker.chooseFiles(
                Messages.get(this, "add_images"),
                true,
                "PNG (*.png)",
                new String[]{"png"},
                files -> {
                    fileDialogOpen = false;
                    if (!alive || files.isEmpty()) {
                        return;
                    }

                    List<File> pngFiles = new ArrayList<>();
                    for (File file : files) {
                        if (file.getName().toLowerCase(Locale.ROOT).endsWith(".png")) {
                            pngFiles.add(file);
                        }
                    }
                    if (pngFiles.isEmpty()) {
                        add(new WndError(Messages.get(this, "need_png")));
                        return;
                    }

                    startAnalysis(pngFiles);
                });
    }

    private void startAnalysis(List<File> files) {
        if (!alive) {
            return;
        }
        busy = true;
        for (File file : files) {
            Entry entry = new Entry();
            entry.file = file;
            entry.status = STATUS_ANALYZING;
            entries.add(entry);
        }
        refreshList();

        new Thread(() -> {
            try {
                for (File file : files) {
                    Entry result = analyzeSafe(file, null);
                    Gdx.app.postRunnable(() -> {
                        if (!alive) {
                            if (result.thumbPixmap != null) {
                                result.thumbPixmap.dispose();
                            }
                            return;
                        }
                        for (int i = 0; i < entries.size(); i++) {
                            Entry entry = entries.get(i);
                            if (entry.file == file && entry.status == STATUS_ANALYZING) {
                                attachThumb(result);
                                entries.set(i, result);
                                break;
                            }
                        }
                        refreshList();
                    });
                }
            } finally {
                Gdx.app.postRunnable(() -> {
                    busy = false;
                    if (alive) {
                        refreshList();
                    }
                });
            }
        }).start();
    }

    private static Entry analyzeSafe(File file, String forcedTarget) {
        try {
            return analyze(file, forcedTarget);
        } catch (Exception e) {
            Entry entry = new Entry();
            entry.file = file;
            entry.status = STATUS_UNREADABLE;
            return entry;
        }
    }

    private static Entry analyze(File file, String forcedTarget) {
        Entry entry = new Entry();
        entry.file = file;

        Pixmap image;
        try {
            image = new Pixmap(Gdx.files.absolute(file.getAbsolutePath()));
        } catch (Exception e) {
            entry.status = STATUS_UNREADABLE;
            return entry;
        }

        try {
            analyzeInto(entry, image, forcedTarget);
            entry.thumbPixmap = buildThumbnail(image, entry);
            return entry;
        } finally {
            image.dispose();
        }
    }

    private static void analyzeInto(Entry entry, Pixmap image, String forcedTarget) {
        int width = image.getWidth();
        int height = image.getHeight();
        entry.imageWidth = width;
        entry.imageHeight = height;

        List<String> sameSize = new ArrayList<>();
        for (Map.Entry<String, int[]> candidate : assetSizes().entrySet()) {
            if (candidate.getValue()[0] == width && candidate.getValue()[1] == height) {
                sameSize.add(candidate.getKey());
            }
        }
        Collections.sort(sameSize);

        if (sameSize.isEmpty()) {
            entry.status = STATUS_NO_SIZE;
            return;
        }

        String target = forcedTarget;
        if (target == null) {
            target = preferFileName(entry.file.getName(), sameSize);
        }

        if (target != null) {
            Diff diff = diffWith(image, target);
            if (diff == null) {
                entry.status = STATUS_SIZE_MISMATCH;
                return;
            }
            entry.targetPath = target;
            if (diff.diffPixels == 0) {
                entry.status = STATUS_UNCHANGED;
                return;
            }
            fillPatch(entry, diff, width, height);
            return;
        }

        Diff best = null;
        String bestPath = null;
        for (String candidate : sameSize) {
            Diff candidateDiff = diffWith(image, candidate);
            if (candidateDiff == null) {
                continue;
            }
            if (best == null || candidateDiff.diffPixels < best.diffPixels) {
                best = candidateDiff;
                bestPath = candidate;
            }
        }

        if (best == null || bestPath == null) {
            entry.status = STATUS_UNREADABLE;
            return;
        }

        long total = (long) width * height;
        boolean confident = best.diffPixels == 0
                || best.diffPixels * 100L <= total * 40L
                || sameSize.size() == 1;

        if (best.diffPixels == 0) {
            entry.targetPath = bestPath;
            entry.status = STATUS_UNCHANGED;
            return;
        }

        if (!confident) {
            entry.status = STATUS_AMBIGUOUS;
            return;
        }

        entry.targetPath = bestPath;
        fillPatch(entry, best, width, height);
    }

    private static String preferFileName(String fileName, List<String> candidates) {
        String match = null;
        for (String candidate : candidates) {
            String candidateName = candidate.substring(candidate.lastIndexOf('/') + 1);
            if (candidateName.equalsIgnoreCase(fileName)) {
                if (match != null) {
                    return null;
                }
                match = candidate;
            }
        }
        return match;
    }

    private static void fillPatch(Entry entry, Diff diff, int width, int height) {
        entry.status = STATUS_MATCHED;
        entry.x = diff.minX;
        entry.y = diff.minY;
        entry.width = diff.maxX - diff.minX + 1;
        entry.height = diff.maxY - diff.minY + 1;

        long regionArea = (long) entry.width * entry.height;
        long totalArea = (long) width * height;
        entry.whole = regionArea > totalArea * WHOLE_REGION_LIMIT;
    }

    private static Diff diffWith(Pixmap image, String atlasPath) {
        Pixmap atlas = null;
        try {
            FileHandle handle = Gdx.files.internal(atlasPath);
            if (!handle.exists()) {
                return null;
            }
            atlas = new Pixmap(handle);
            return diff(image, atlas);
        } catch (Exception e) {
            return null;
        } finally {
            if (atlas != null) {
                atlas.dispose();
            }
        }
    }

    private static Diff diff(Pixmap image, Pixmap atlas) {
        int width = image.getWidth();
        int height = image.getHeight();
        if (width != atlas.getWidth() || height != atlas.getHeight()) {
            return null;
        }

        Diff result = new Diff();
        result.minX = width;
        result.minY = height;
        result.maxX = -1;
        result.maxY = -1;

        boolean fast = image.getFormat() == Pixmap.Format.RGBA8888
                && atlas.getFormat() == Pixmap.Format.RGBA8888;

        if (fast) {
            ByteBuffer imageBuffer = image.getPixels().duplicate();
            ByteBuffer atlasBuffer = atlas.getPixels().duplicate();
            imageBuffer.rewind();
            atlasBuffer.rewind();

            int stride = width * 4;
            byte[] imageRow = new byte[stride];
            byte[] atlasRow = new byte[stride];

            for (int y = 0; y < height; y++) {
                imageBuffer.get(imageRow);
                atlasBuffer.get(atlasRow);
                for (int x = 0; x < width; x++) {
                    int offset = x * 4;
                    if (imageRow[offset] != atlasRow[offset]
                            || imageRow[offset + 1] != atlasRow[offset + 1]
                            || imageRow[offset + 2] != atlasRow[offset + 2]
                            || imageRow[offset + 3] != atlasRow[offset + 3]) {
                        result.mark(x, y);
                    }
                }
            }
        } else {
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    if (image.getPixel(x, y) != atlas.getPixel(x, y)) {
                        result.mark(x, y);
                    }
                }
            }
        }

        return result;
    }

    private static Pixmap buildThumbnail(Pixmap source, Entry entry) {
        int sx = 0;
        int sy = 0;
        int sw = source.getWidth();
        int sh = source.getHeight();
        if (entry.status == STATUS_MATCHED && !entry.whole) {
            sx = entry.x;
            sy = entry.y;
            sw = entry.width;
            sh = entry.height;
        }
        if (sw <= 0 || sh <= 0) {
            sx = 0;
            sy = 0;
            sw = source.getWidth();
            sh = source.getHeight();
        }

        float scale = Math.min(CARD_ICON / (float) sw, CARD_ICON / (float) sh);
        int dw = Math.max(1, Math.round(sw * scale));
        int dh = Math.max(1, Math.round(sh * scale));

        Pixmap thumb = new Pixmap(CARD_ICON, CARD_ICON, Pixmap.Format.RGBA8888);
        thumb.setBlending(Pixmap.Blending.None);
        thumb.setFilter(Pixmap.Filter.NearestNeighbour);
        thumb.drawPixmap(source, sx, sy, sw, sh,
                (CARD_ICON - dw) / 2, (CARD_ICON - dh) / 2, dw, dh);
        return thumb;
    }

    private void attachThumb(Entry entry) {
        if (entry.thumbPixmap != null) {
            entry.thumbTexture = new SmartTexture(entry.thumbPixmap);
            entry.thumbPixmap = null;
        }
    }

    private static void disposeThumb(Entry entry) {
        if (entry != null && entry.thumbTexture != null) {
            entry.thumbTexture.delete();
            entry.thumbTexture = null;
        }
        if (entry != null && entry.thumbPixmap != null) {
            entry.thumbPixmap.dispose();
            entry.thumbPixmap = null;
        }
    }

    private void refreshList() {
        if (content == null) {
            return;
        }
        content.clear();

        float cw = Math.max(40, panel.innerWidth() - 6);
        float y = 0;

        RenderedTextBlock hint = renderTextBlock(Messages.get(this, "hint"), 6);
        hint.maxWidth((int) cw);
        hint.setPos(2, 15);
        content.add(hint);
        y = hint.bottom() + 4;

        if (entries.isEmpty()) {
            RenderedTextBlock empty = renderTextBlock(
                    Messages.get(this, busy ? "analyzing" : "empty"), 6);
            empty.maxWidth((int) cw);
            empty.setPos(2, hint.bottom()+4);
            content.add(empty);
            y = empty.bottom() + 2;
        } else {
            for (Entry entry : entries) {
                StyledButton card = new StyledButton(Chrome.Type.GREY_BUTTON_TR, cardText(entry), 6) {
                    @Override
                    protected void onClick() {
                        openPreview(entry);
                    }
                };
                card.multiline = true;
                card.leftJustify = true;
                if (entry.thumbTexture != null) {
                    card.icon(new Image(entry.thumbTexture));
                }
                card.setRect(0, y, cw, 20);
                card.setRect(0, y, cw, Math.max(CARD_MIN_HEIGHT, (int) Math.ceil(card.reqHeight()) + 4));
                content.add(card);
                y += card.height() + GAP;
            }
        }

        content.setSize(cw, Math.max(list.height(), y));
        list.setRect(list.x, list.y, list.width(), list.height());
    }

    private String cardText(Entry entry) {
        String name = entry.file == null ? "" : entry.file.getName();
        return name + "\n" + statusText(entry);
    }

    private String statusText(Entry entry) {
        switch (entry.status) {
            case STATUS_MATCHED:
                if (entry.whole) {
                    return Messages.get(this, "status_whole", entry.targetPath);
                }
                return Messages.get(this, "status_region", entry.targetPath,
                        entry.x, entry.y, entry.width, entry.height);
            case STATUS_UNCHANGED:
                return Messages.get(this, "status_unchanged");
            case STATUS_AMBIGUOUS:
                return Messages.get(this, "status_ambiguous");
            case STATUS_NO_SIZE:
                return Messages.get(this, "status_no_size");
            case STATUS_UNREADABLE:
                return Messages.get(this, "status_unreadable");
            case STATUS_SIZE_MISMATCH:
                return Messages.get(this, "status_size_mismatch");
            default:
                return Messages.get(this, "status_analyzing");
        }
    }

    private void openPreview(Entry entry) {
        if (entry == null || entry.status == STATUS_ANALYZING) {
            return;
        }
        add(new WndPackPreview(this, entry));
    }

    private void openTargetPicker(Entry entry) {
        add(new WndPackTargetPicker(this, entry));
    }

    private void applyTarget(Entry entry, String target) {
        if (!entries.contains(entry)) {
            return;
        }
        entry.status = STATUS_ANALYZING;
        refreshList();

        new Thread(() -> {
            Entry result = analyzeSafe(entry.file, target);
            Gdx.app.postRunnable(() -> {
                if (!alive) {
                    disposeThumb(result);
                    return;
                }
                int index = entries.indexOf(entry);
                if (index < 0) {
                    disposeThumb(result);
                    return;
                }
                attachThumb(result);
                entries.set(index, result);
                refreshList();
                disposeThumb(entry);
            });
        }).start();
    }

    private void removeEntry(Entry entry) {
        if (entries.remove(entry)) {
            refreshList();
            disposeThumb(entry);
        }
    }

    private static List<String> candidatesFor(Entry entry) {
        List<String> result = new ArrayList<>();
        for (Map.Entry<String, int[]> candidate : assetSizes().entrySet()) {
            if (candidate.getValue()[0] == entry.imageWidth
                    && candidate.getValue()[1] == entry.imageHeight) {
                result.add(candidate.getKey());
            }
        }
        Collections.sort(result);
        if (entry.targetPath != null) {
            result.remove(entry.targetPath);
            result.add(0, entry.targetPath);
        }
        return result;
    }

    private void generatePack() {
        final List<Entry> matched = new ArrayList<>();
        for (Entry entry : entries) {
            if (entry.status == STATUS_MATCHED) {
                matched.add(entry);
            }
        }
        if (matched.isEmpty()) {
            add(new WndError(Messages.get(this, "no_entries")));
            return;
        }

        busy = true;
        final WndMessage generating = new WndMessage(Messages.get(this, "generating"));
        add(generating);

        final String author = Messages.get(this, "default_author");
        final String description = Messages.get(this, "default_description");

        new Thread(() -> {
            try {
                File dest = writePack(packName, author, description, matched);
                Gdx.app.postRunnable(() -> {
                    busy = false;
                    generating.hide();
                    showSuccess(dest);
                });
            } catch (Exception e) {
                Gdx.app.postRunnable(() -> {
                    busy = false;
                    generating.hide();
                    add(new WndError(Messages.get(PackBuilderScene.class, "failed",
                            String.valueOf(e.getMessage()))));
                });
            }
        }).start();
    }

    private void showSuccess(final File dest) {
        add(new WndOptions(
                Messages.get(this, "success_title"),
                Messages.get(this, "success", dest.getName()),
                Messages.get(this, "apply"),
                Messages.get(this, "later")) {
            @Override
            protected void onSelect(int index) {
                if (index == 0) {
                    int applied = TexturePackScene.replaceAssets(dest);
                    if (applied <= 0) {
                        ShatteredPixelDungeon.scene().add(new WndError(Messages.get(PackBuilderScene.class, "failed",
                                Messages.get(TexturePackScene.class, "nothing_applied"))));
                        return;
                    }
                    SPDSettings.customTexturePack(dest.getAbsolutePath());
                    ShatteredPixelDungeon.switchNoFade(TexturePackScene.class);
                }
                hide();
            }
        });
    }

    private static File writePack(String packName, String author, String description,
                                  List<Entry> matched) throws IOException {
        JsonValue manifest = new JsonValue(JsonValue.ValueType.object);
        manifest.addChild("name", new JsonValue(packName));
        manifest.addChild("author", new JsonValue(author));
        manifest.addChild("version", new JsonValue("1.0"));
        manifest.addChild("description", new JsonValue(description));

        JsonValue patches = new JsonValue(JsonValue.ValueType.array);

        List<Entry> patchEntries = new ArrayList<>();
        List<String> patchNames = new ArrayList<>();
        int patchIndex = 0;
        for (Entry entry : matched) {
            if (entry.whole) {
                continue;
            }
            String patchName = "patches/" + patchIndex + ".png";
            patchIndex++;

            JsonValue patch = new JsonValue(JsonValue.ValueType.object);
            patch.addChild("atlas", new JsonValue(entry.targetPath));
            patch.addChild("x", new JsonValue(entry.x));
            patch.addChild("y", new JsonValue(entry.y));
            patch.addChild("w", new JsonValue(entry.width));
            patch.addChild("h", new JsonValue(entry.height));
            patch.addChild("image", new JsonValue(patchName));
            patches.addChild(patch);

            patchEntries.add(entry);
            patchNames.add(patchName);
        }
        if (patches.size > 0) {
            manifest.addChild("patches", patches);
        }

        File dest = uniqueDest(TexturePackScene.localPackDir(), packName);

        boolean success = false;
        try (FileOutputStream fileOutput = new FileOutputStream(dest);
             ZipOutputStream zipOutput = new ZipOutputStream(fileOutput)) {

            zipOutput.putNextEntry(new ZipEntry("manifest.json"));
            zipOutput.write(manifest.toJson(JsonWriter.OutputType.json).getBytes(StandardCharsets.UTF_8));
            zipOutput.closeEntry();

            try {
                writePackIcon(zipOutput, matched.get(0));
            } catch (Exception ignored) {}

            for (int i = 0; i < patchNames.size(); i++) {
                String patchName = patchNames.get(i);
                Entry entry = patchEntries.get(i);

                Pixmap cropped = null;
                Pixmap source = null;
                try {
                    source = new Pixmap(Gdx.files.absolute(entry.file.getAbsolutePath()));
                    cropped = new Pixmap(entry.width, entry.height, source.getFormat());
                    cropped.setBlending(Pixmap.Blending.None);
                    cropped.drawPixmap(source, entry.x, entry.y, entry.width, entry.height,
                            0, 0, entry.width, entry.height);

                    zipOutput.putNextEntry(new ZipEntry(patchName));
                    zipOutput.write(encodePng(cropped));
                    zipOutput.closeEntry();
                } finally {
                    if (source != null) source.dispose();
                    if (cropped != null) cropped.dispose();
                }
            }

            Set<String> writtenWholeFiles = new java.util.HashSet<>();
            for (Entry entry : matched) {
                if (!entry.whole) {
                    continue;
                }
                if (entry.targetPath == null || entry.targetPath.startsWith("/")
                        || entry.targetPath.contains("..")) {
                    continue;
                }
                if (!writtenWholeFiles.add(entry.targetPath)) {
                    continue;
                }
                zipOutput.putNextEntry(new ZipEntry(entry.targetPath));
                zipOutput.write(Gdx.files.absolute(entry.file.getAbsolutePath()).readBytes());
                zipOutput.closeEntry();
            }
            success = true;
        } finally {
            if (!success) {
                //noinspection ResultOfMethodCallIgnored
                dest.delete();
            }
        }

        return dest;
    }

    private static void writePackIcon(ZipOutputStream zipOutput, Entry entry) throws IOException {
        Pixmap source = null;
        Pixmap icon = null;
        try {
            source = new Pixmap(Gdx.files.absolute(entry.file.getAbsolutePath()));
            icon = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
            icon.setBlending(Pixmap.Blending.None);
            icon.setFilter(Pixmap.Filter.NearestNeighbour);

            int sourceX = entry.whole ? 0 : entry.x;
            int sourceY = entry.whole ? 0 : entry.y;
            int sourceWidth = entry.whole ? source.getWidth() : entry.width;
            int sourceHeight = entry.whole ? source.getHeight() : entry.height;

            icon.drawPixmap(source, sourceX, sourceY, sourceWidth, sourceHeight, 0, 0, 16, 16);

            zipOutput.putNextEntry(new ZipEntry("icons.png"));
            zipOutput.write(encodePng(icon));
            zipOutput.closeEntry();
        } finally {
            if (source != null) source.dispose();
            if (icon != null) icon.dispose();
        }
    }

    private static byte[] encodePng(Pixmap pixmap) throws IOException {
        ByteArrayOutputStream pngBytes = new ByteArrayOutputStream();
        PixmapIO.PNG writer = new PixmapIO.PNG();
        writer.setFlipY(false);
        try {
            writer.write(pngBytes, pixmap);
        } finally {
            writer.dispose();
        }
        return pngBytes.toByteArray();
    }

    private static File uniqueDest(File dir, String name) {
        String base = name == null ? "" : name.trim();
        base = base.replaceAll("[\\\\/:*?\"<>|\\x00-\\x1F]", "_");
        if (base.isEmpty()) {
            base = "custom_pack";
        }
        File dest = new File(dir, base + ".mlpack");
        int index = 2;
        while (dest.exists()) {
            dest = new File(dir, base + "-" + index + ".mlpack");
            index++;
        }
        return dest;
    }

    private static synchronized Map<String, int[]> assetSizes() {
        if (assetSizes != null) {
            return assetSizes;
        }

        Map<String, int[]> sizes = new HashMap<>();
        for (String path : TexturePackScene.textureAssetPaths()) {
            int[] size = readPngSize(Gdx.files.internal(path));
            if (size != null) {
                sizes.put(path, size);
            }
        }
        assetSizes = sizes;
        return sizes;
    }

    private static int[] readPngSize(FileHandle file) {
        if (file == null || !file.exists()) {
            return null;
        }
        try (InputStream input = file.read()) {
            byte[] header = new byte[24];
            int offset = 0;
            while (offset < header.length) {
                int read = input.read(header, offset, header.length - offset);
                if (read < 0) {
                    break;
                }
                offset += read;
            }
            if (offset < header.length) {
                return null;
            }
            return pngSize(header);
        } catch (Exception e) {
            return null;
        }
    }

    private static int[] pngSize(byte[] data) {
        if (data == null || data.length < 24) {
            return null;
        }
        if ((data[0] & 0xFF) != 0x89 || (data[1] & 0xFF) != 'P'
                || (data[2] & 0xFF) != 'N' || (data[3] & 0xFF) != 'G') {
            return null;
        }
        if (data[12] != 'I' || data[13] != 'H' || data[14] != 'D' || data[15] != 'R') {
            return null;
        }
        int width = readInt(data, 16);
        int height = readInt(data, 20);
        if (width <= 0 || height <= 0) {
            return null;
        }
        return new int[]{width, height};
    }

    private static int readInt(byte[] data, int offset) {
        return ((data[offset] & 0xFF) << 24)
                | ((data[offset + 1] & 0xFF) << 16)
                | ((data[offset + 2] & 0xFF) << 8)
                | (data[offset + 3] & 0xFF);
    }

    private static class Entry {
        File file;
        int status = STATUS_ANALYZING;
        String targetPath;
        int imageWidth;
        int imageHeight;
        boolean whole;
        int x;
        int y;
        int width;
        int height;
        Pixmap thumbPixmap;
        SmartTexture thumbTexture;
    }

    private static class Diff {
        int diffPixels;
        int minX;
        int minY;
        int maxX;
        int maxY;

        void mark(int x, int y) {
            diffPixels++;
            if (x < minX) minX = x;
            if (y < minY) minY = y;
            if (x > maxX) maxX = x;
            if (y > maxY) maxY = y;
        }
    }

    // 生成提示窗口的持有者已不再需要

    private static class WndPackPreview extends Window {

        private final PackBuilderScene scene;
        private final Entry entry;
        private SmartTexture texture;

        public WndPackPreview(PackBuilderScene scene, Entry entry) {
            super();
            this.scene = scene;
            this.entry = entry;

            int width = PixelScene.landscape() ? 180 : 140;
            float y = 2;

            RenderedTextBlock title = PixelScene.renderTextBlock(entry.file.getName(), 9);
            title.hardlight(TITLE_COLOR);
            title.maxWidth(width - 4);
            title.setPos(2, y);
            add(title);
            y = title.bottom() + 2;

            texture = buildPreviewTexture(entry);
            if (texture != null) {
                Image image = new Image(texture);
                float maxW = width - 10;
                float maxH = PixelScene.landscape() ? 92 : 78;
                float scale = Math.min(maxW / texture.width, maxH / texture.height);
                if (scale > 1) {
                    scale = Math.max(1, (int) scale);
                } else if (scale < 0.1f) {
                    scale = 0.1f;
                }
                image.scale.set(scale);
                image.setPos((width - image.width()) / 2f, y);
                add(image);
                y = image.y + image.height() + 3;
            }

            RenderedTextBlock info = PixelScene.renderTextBlock(previewInfo(entry), 6);
            info.maxWidth(width - 8);
            info.setPos(4, y);
            add(info);
            y = info.bottom() + 2;

            float bw = (width - 8 - GAP * 2) / 3f;

            RedButton btnTarget = new RedButton(Messages.get(PackBuilderScene.class, "change_target"), 6) {
                @Override
                protected void onClick() {
                    hide();
                    scene.openTargetPicker(entry);
                }
            };
            btnTarget.setRect(4, y, bw, 16);
            add(btnTarget);

            RedButton btnRemove = new RedButton(Messages.get(PackBuilderScene.class, "remove"), 6) {
                @Override
                protected void onClick() {
                    hide();
                    scene.removeEntry(entry);
                }
            };
            btnRemove.setRect(4 + bw + GAP, y, bw, 16);
            add(btnRemove);

            RedButton btnBack = new RedButton(Messages.get(PackBuilderScene.class, "back"), 6) {
                @Override
                protected void onClick() {
                    hide();
                }
            };
            btnBack.setRect(4 + (bw + GAP) * 2, y, bw, 16);
            add(btnBack);

            y += 16;

            resize(width, (int) Math.ceil(y + 3));
        }

        private static SmartTexture buildPreviewTexture(Entry entry) {
            Pixmap source = null;
            try {
                source = new Pixmap(Gdx.files.absolute(entry.file.getAbsolutePath()));
                if (entry.status == STATUS_MATCHED && !entry.whole) {
                    Pixmap region = new Pixmap(entry.width, entry.height, source.getFormat());
                    region.setBlending(Pixmap.Blending.None);
                    region.drawPixmap(source, entry.x, entry.y, entry.width, entry.height,
                            0, 0, entry.width, entry.height);
                    source.dispose();
                    source = null;
                    return new SmartTexture(region);
                }
                SmartTexture result = new SmartTexture(source);
                source = null;
                return result;
            } catch (Exception e) {
                return null;
            } finally {
                if (source != null) {
                    source.dispose();
                }
            }
        }

        private static String previewInfo(Entry entry) {
            if (entry.status == STATUS_MATCHED) {
                if (entry.whole) {
                    return Messages.get(PackBuilderScene.class, "preview_whole", entry.targetPath);
                }
                return Messages.get(PackBuilderScene.class, "preview_region", entry.targetPath,
                        entry.x, entry.y, entry.width, entry.height);
            }
            return statusTextOf(entry);
        }

        private static String statusTextOf(Entry entry) {
            switch (entry.status) {
                case STATUS_UNCHANGED:
                    return Messages.get(PackBuilderScene.class, "status_unchanged");
                case STATUS_AMBIGUOUS:
                    return Messages.get(PackBuilderScene.class, "status_ambiguous");
                case STATUS_NO_SIZE:
                    return Messages.get(PackBuilderScene.class, "status_no_size");
                case STATUS_UNREADABLE:
                    return Messages.get(PackBuilderScene.class, "status_unreadable");
                case STATUS_SIZE_MISMATCH:
                    return Messages.get(PackBuilderScene.class, "status_size_mismatch");
                default:
                    return Messages.get(PackBuilderScene.class, "status_analyzing");
            }
        }

        @Override
        public void destroy() {
            super.destroy();
            if (texture != null) {
                texture.delete();
                texture = null;
            }
        }
    }

    private static class WndPackTargetPicker extends Window {

        private final PackBuilderScene scene;
        private final Entry entry;
        private final List<SmartTexture> thumbnails = new ArrayList<>();

        private ScrollPane pane;
        private Component content;
        private float paneTop;
        private float paneHeight;

        public WndPackTargetPicker(PackBuilderScene scene, Entry entry) {
            super();
            this.scene = scene;
            this.entry = entry;

            int width = PixelScene.landscape() ? 200 : 150;
            float y = 2;

            RenderedTextBlock title = PixelScene.renderTextBlock(
                    Messages.get(PackBuilderScene.class, "target_title"), 9);
            title.hardlight(TITLE_COLOR);
            title.maxWidth(width - 4);
            title.setPos(2, y);
            add(title);
            y = title.bottom() + 2;

            RenderedTextBlock hint = PixelScene.renderTextBlock(
                    Messages.get(PackBuilderScene.class, "target_hint"), 6);
            hint.maxWidth(width - 4);
            hint.setPos(2, y);
            add(hint);
            y = hint.bottom() + 2;

            paneTop = y;
            paneHeight = PixelScene.landscape() ? 105 : 90;
            pane = new ScrollPane(new Component());
            content = pane.content();
            add(pane);
            pane.setRect(2, paneTop, width - 4, paneHeight);
            y += paneHeight + 3;

            float bw = (width - 4 - GAP) / 2f;

            RedButton btnAuto = new RedButton(Messages.get(PackBuilderScene.class, "auto_match"), 6) {
                @Override
                protected void onClick() {
                    scene.applyTarget(entry, null);
                    hide();
                }
            };
            btnAuto.setRect(2, y, bw, 16);
            add(btnAuto);

            RedButton btnCancel = new RedButton(Messages.get(PackBuilderScene.class, "cancel"), 6) {
                @Override
                protected void onClick() {
                    hide();
                }
            };
            btnCancel.setRect(2 + bw + GAP, y, bw, 16);
            add(btnCancel);
            y += 16;

            resize(width, (int) Math.ceil(y + 3));
            pane.setRect(2, paneTop, width - 4, paneHeight);

            rebuild();
        }

        private void rebuild() {
            content.clear();

            List<String> candidates = candidatesFor(entry);
            float rowWidth = pane.width() - 4;
            float y = 0;

            if (candidates.isEmpty()) {
                RenderedTextBlock empty = PixelScene.renderTextBlock(
                        Messages.get(PackBuilderScene.class, "target_empty"), 6);
                empty.maxWidth((int) rowWidth);
                empty.setPos(2, 2);
                content.add(empty);
                y = empty.bottom() + 2;
            } else {
                for (String path : candidates) {
                    SmartTexture thumbnail = buildAtlasThumbnail(path);
                    StyledButton row = new StyledButton(Chrome.Type.GREY_BUTTON_TR, rowLabel(path), 6) {
                        @Override
                        protected void onClick() {
                            scene.applyTarget(entry, path);
                            hide();
                        }
                    };
                    row.multiline = true;
                    row.leftJustify = true;
                    if (thumbnail != null) {
                        thumbnails.add(thumbnail);
                        row.icon(new Image(thumbnail));
                    }
                    row.setRect(0, y, rowWidth, 20);
                    row.setRect(0, y, rowWidth, Math.max(26, (int) Math.ceil(row.reqHeight()) + 4));
                    content.add(row);
                    y += row.height() + 1;
                }
            }

            content.setSize(rowWidth, Math.max(pane.height(), y));
            pane.setRect(pane.x, pane.y, pane.width(), pane.height());
        }

        private String rowLabel(String path) {
            if (path.equals(entry.targetPath)) {
                return path + "  [" + Messages.get(PackBuilderScene.class, "target_current") + "]";
            }
            return path;
        }

        private static SmartTexture buildAtlasThumbnail(String path) {
            Pixmap atlas = null;
            try {
                atlas = new Pixmap(Gdx.files.internal(path));
                float scale = Math.min(PICKER_ICON / (float) atlas.getWidth(),
                        PICKER_ICON / (float) atlas.getHeight());
                int dw = Math.max(1, Math.round(atlas.getWidth() * scale));
                int dh = Math.max(1, Math.round(atlas.getHeight() * scale));

                Pixmap thumb = new Pixmap(PICKER_ICON, PICKER_ICON, Pixmap.Format.RGBA8888);
                thumb.setBlending(Pixmap.Blending.None);
                thumb.setFilter(Pixmap.Filter.NearestNeighbour);
                thumb.drawPixmap(atlas, 0, 0, atlas.getWidth(), atlas.getHeight(),
                        (PICKER_ICON - dw) / 2, (PICKER_ICON - dh) / 2, dw, dh);
                return new SmartTexture(thumb);
            } catch (Exception e) {
                return null;
            } finally {
                if (atlas != null) {
                    atlas.dispose();
                }
            }
        }

        @Override
        public void destroy() {
            super.destroy();
            for (SmartTexture thumbnail : thumbnails) {
                thumbnail.delete();
            }
            thumbnails.clear();
        }
    }
}
