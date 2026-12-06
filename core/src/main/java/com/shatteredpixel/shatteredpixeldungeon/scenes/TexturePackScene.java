package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.scenes.demo.TitleDemoScene;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.editor.NativeTexturePackEditor;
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
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.DeviceCompat;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;

public class TexturePackScene extends PixelScene {

    private static final String TEXTURE_PACKS_DIR = "texture_packs";
    private static final String ASSET_PACKS_DIR = "texture_load";

    private static final ArrayList<String> PRESET_PACKS = new ArrayList<>();
    static {
        PRESET_PACKS.add("shpd.mlpack");
        PRESET_PACKS.add("classic.mlpack");
        PRESET_PACKS.add("alpha.mlpack");
        PRESET_PACKS.add("mlpd.mlpack");
        PRESET_PACKS.add("ancity.mlpack");
        PRESET_PACKS.add("tomb.mlpack");
    }

    private static final String[] ALLOWED_EXTENSIONS = {".zip", ".mlpack"};

    private static final String MANIFEST_FILE = "manifest.json";
    private static final String PACK_ICON_FILE = "icons.png";

    private static final int BTN_HEIGHT = 22;
    private static final int GAP = 2;
    private static final int SCROLL_MARGIN = 20;
    private static final int MAX_LISTED_ENTRIES = 6;

    private Component content;

    private boolean isImporting = false;
    private StyledButton btnImport;

    private static Map<String, String> assetPaths = new HashMap<>();
    private static final Set<String> assetPathValues = new HashSet<>();
    // 记录本场景替换过的贴图，切换材质包时据此还原，避免上一套材质残留
    private static final Map<String, SmartTexture> appliedTextures = new LinkedHashMap<>();

    static {
        scanAssetPaths();
    }

    private static void scanAssetPaths() {
        try {
            Class<?>[] innerClasses = Assets.class.getDeclaredClasses();

            for (Class<?> innerClass : innerClasses) {
                Field[] fields = innerClass.getDeclaredFields();

                for (Field field : fields) {
                    try {
                        if (!Modifier.isStatic(field.getModifiers())) {
                            continue;
                        }

                        if (field.getType().isArray()) {
                            continue;
                        }

                        Object value = field.get(null);

                        if (value instanceof String) {
                            String path = (String) value;

                            if (path.endsWith(".png")) {
                                String key = innerClass.getSimpleName() + "." + field.getName();
                                assetPaths.put(key, path);
                                assetPathValues.add(path);
                            }
                        }
                    } catch (IllegalAccessException ignored) {}
                }
            }
        } catch (Exception e) {
            ShatteredPixelDungeon.reportException(e);
        }
    }

    public static void loadCustomTexture() {
        String path = SPDSettings.customTexturePack();

        if (path != null && !path.isEmpty()) {
            Object source;

            if (path.contains(ASSET_PACKS_DIR)) {
                String fileName = new File(path).getName();
                source = Gdx.files.internal(ASSET_PACKS_DIR + "/" + fileName);
            } else {
                source = new File(path);
            }

            if (source != null) {
                replaceAssets(source);
            }
        }
    }

    /**
     * 本地材质包目录（导入与生成器共用）。
     */
    public static File localPackDir() {
        File dir = new File(Gdx.files.getLocalStoragePath() + TEXTURE_PACKS_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    /**
     * Assets 中登记的全部 PNG 贴图路径，供材质包生成器匹配目标。
     */
    public static Set<String> textureAssetPaths() {
        return Collections.unmodifiableSet(assetPathValues);
    }

    public static void cleanOldTempFiles() {
        //The Android Used,Desktop Not used
    }

    @Override
    public void create() {
        super.create();

        PixelScene.uiCamera.visible = false;

        int w = Camera.main.width;
        int h = Camera.main.height;
        boolean landscape = PixelScene.landscape();

        Archs archs = new Archs();
        archs.setSize(w, h);
        addToBack(archs);

        IconTitle title = new IconTitle(Icons.DATA.get(), Messages.get(this, "title"));
        title.setSize(200, 0);
        title.setPos(
                (w - title.reqWidth()) / 2f,
                (20 - title.reqWidth()) / 2f
        );
        align(title);
        add(title);

        ExitButton btnExit = new ExitButton();
        btnExit.setPos(w - btnExit.width(), 0);
        add(btnExit);

        NinePatch panel = Chrome.get(Chrome.Type.BLANK);
        int pw = w - SCROLL_MARGIN * 2;
        int ph = h - 36 - BTN_HEIGHT - GAP;

        panel.size(pw, ph);
        panel.x = (w - pw) / 2f;
        panel.y = title.bottom() + 5;
        align(panel);
        add(panel);

        ScrollPane list = new ScrollPane(new Component());
        add(list);

        content = list.content();
        content.clear();

        float posY = 0;
        float nextPosY;
        boolean second;
        int columns = landscape ? 2 : 1;

        Component packInfo = new PackInfo();
        packInfo.setRect(0, posY, panel.innerWidth(), 0);
        content.add(packInfo);
        posY = nextPosY = packInfo.bottom() + GAP;
        second = false;

        File dir = localPackDir();

        File[] localFiles = dir.listFiles((d, name) -> {
            for (String ext : ALLOWED_EXTENSIONS) {
                if (name.toLowerCase().endsWith(ext)) {
                    return true;
                }
            }
            return false;
        });

        List<FileHandle> assetFiles = new ArrayList<>();
        for (String fileName : PRESET_PACKS) {
            FileHandle handle = Gdx.files.internal(ASSET_PACKS_DIR + "/" + fileName);
            if (handle.exists()) {
                assetFiles.add(handle);
            }
        }

        // --- 修改开始：获取当前启用的材质包路径 ---
        String activePath = SPDSettings.customTexturePack();
        // --- 修改结束 ---

        boolean hasPacks = false;

        if (localFiles != null && localFiles.length > 0) {
            hasPacks = true;
            for (File file : localFiles) {
                // 传递 activePath 以便判断
                TexturePackItem item = new TexturePackItem(file, activePath);
                addItemToContent(item, columns, panel, posY, second);
                if (columns == 1) {
                    posY = nextPosY = item.bottom() + GAP;
                } else {
                    second = !second;
                    if (!second) posY = nextPosY;
                    nextPosY = Math.max(item.bottom(), nextPosY);
                }
            }
        }

        if (!assetFiles.isEmpty()) {
            hasPacks = true;
            for (FileHandle handle : assetFiles) {
                // 传递 activePath 以便判断
                TexturePackItem item = new TexturePackItem(handle, activePath);
                addItemToContent(item, columns, panel, posY, second);
                if (columns == 1) {
                    posY = nextPosY = item.bottom() + GAP;
                } else {
                    second = !second;
                    if (!second) posY = nextPosY;
                    nextPosY = Math.max(item.bottom(), nextPosY);
                }
            }
        }

        if (!hasPacks) {
            RenderedTextBlock emptyText = PixelScene.renderTextBlock(Messages.get(this, "no_packs"), 8);
            emptyText.hardlight(Window.TITLE_COLOR);
            emptyText.setPos((panel.innerWidth() - emptyText.width()) / 2f, posY);
            align(emptyText);
            content.add(emptyText);
            posY = emptyText.bottom() + GAP;
        }

        content.setSize(panel.innerWidth(), (int) Math.ceil(posY));
        list.setRect(
                panel.x,
                panel.y,
                panel.width(),
                panel.height()
        );

        boolean desktop = DeviceCompat.isDesktop();
        float btnWidth = desktop ? (panel.width() - GAP * 2) / 3f : panel.width();
        float btnY = Camera.main.height - 35;

        btnImport = new StyledButton(Chrome.Type.GREY_BUTTON_TR, Messages.get(this, "import"), 6) {
            @Override
            protected void onClick() {
                if (isImporting) return;
                importTexturePack();
            }
        };
        btnImport.textColor(Window.TITLE_COLOR);
        btnImport.setRect(panel.x, btnY, btnWidth, BTN_HEIGHT);
        add(btnImport);

        // 生成器和原生编辑器都依赖桌面端文件对话框 / Swing，仅电脑端显示
        if (desktop) {
            StyledButton btnBuilder = new StyledButton(Chrome.Type.GREY_BUTTON_TR, Messages.get(this, "builder"), 6) {
                @Override
                protected void onClick() {
                    ShatteredPixelDungeon.switchNoFade(PackBuilderScene.class);
                }
            };
            btnBuilder.textColor(Window.TITLE_COLOR);
            btnBuilder.setRect(panel.x + btnWidth + GAP, btnY, btnWidth, BTN_HEIGHT);
            add(btnBuilder);

            StyledButton btnEditor = new StyledButton(Chrome.Type.GREY_BUTTON_TR, Messages.get(this, "editor"), 6) {
                @Override
                protected void onClick() {
                    NativeTexturePackEditor.open();
                }
            };
            btnEditor.textColor(Window.TITLE_COLOR);
            btnEditor.setRect(panel.x + (btnWidth + GAP) * 2, btnY, btnWidth, BTN_HEIGHT);
            add(btnEditor);
        }

        fadeIn();
    }

    private void addItemToContent(TexturePackItem item, int columns, NinePatch panel, float posY, boolean second) {
        item.multiline = true;
        if (columns == 1) {
            item.setRect(0, posY, panel.innerWidth(), BTN_HEIGHT);
        } else {
            if (!second) {
                item.setRect(0, posY, panel.innerWidth() / 2f - GAP / 2f, BTN_HEIGHT);
            } else {
                item.setRect(panel.innerWidth() / 2f + GAP / 2f, posY, panel.innerWidth() / 2f - GAP / 2f, BTN_HEIGHT);
            }
        }
        content.add(item);
    }

    @Override
    protected void onBackPressed() {
        ShatteredPixelDungeon.switchNoFade(TitleDemoScene.class);
    }

    @Override
    public void update() {
        super.update();
        if (btnImport != null) {
            btnImport.active = !isImporting;
        }
    }

    private void importTexturePack() {
        if (DeviceCompat.isDesktop()) {
            importTexturePackDesktop();
        } else if (DeviceCompat.isAndroid()) {
            //importTexturePackAndroid();
        } else {
            add(new WndError(Messages.get(this, "unsupported_platform")));
        }
    }

    private void importTexturePackDesktop() {
        if (isImporting) {
            return;
        }
        isImporting = true;

        DesktopFilePicker.chooseFiles(
                Messages.get(this, "import_texture_pack"),
                false,
                "(*.zip, *.mlpack)",
                new String[]{"zip", "mlpack"},
                files -> {
                    isImporting = false;
                    if (!alive || files.isEmpty()) {
                        return;
                    }

                    final File selectedFile = files.get(0);
                    try {
                        if (!isValidTexturePack(selectedFile)) {
                            add(new WndError(Messages.get(this, "invalid_pack")));
                            return;
                        }

                        File destFile = new File(localPackDir(), selectedFile.getName());

                        try (FileInputStream fis = new FileInputStream(selectedFile);
                             FileOutputStream fos = new FileOutputStream(destFile);
                             FileChannel sourceChannel = fis.getChannel();
                             FileChannel destChannel = fos.getChannel()) {
                            destChannel.transferFrom(sourceChannel, 0, sourceChannel.size());
                        }

                        ShatteredPixelDungeon.seamlessResetScene();
                    } catch (Exception e) {
                        add(new WndError(Messages.get(this, "import_failed") + "\n" + e.getMessage()));
                    }
                });
    }

    private boolean isValidTexturePack(File file) {
        try (ZipFile zipFile = new ZipFile(file)) {
            boolean hasManifest = zipFile.getEntry("manifest.json") != null;
            boolean hasTextures = false;

            for (ZipEntry entry : Collections.list(zipFile.entries())) {
                if (!entry.isDirectory() && entry.getName().endsWith(".png")) {
                    hasTextures = true;
                    break;
                }
            }

            return hasManifest && hasTextures;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * 应用一个材质包，返回实际生效的替换数量。
     *
     * 支持两种替换：
     * 1. 整图替换：zip 内图片路径与 Assets 中的资源路径完全一致时，整张贴图被替换（旧行为，保持兼容）。
     * 2. 局部替换：manifest.json 的 patches 字段声明“目标图集 + 坐标/格子 + 图片”，
     *    只把图片贴进图集的对应区域，图集其余部分保持原样。
     */
    public static int replaceAssets(Object source) {
        PackCheck check = processPack(source, true);
        for (String problem : check.problems) {
            Gdx.app.log("TexturePack", problem);
        }
        if (check.applied > 0) {
            TextureCache.reload();
        }
        return check.applied;
    }

    /**
     * 扫描材质包内容并校验图片匹配关系。apply 为 false 时只做检查，不修改任何贴图。
     */
    private static PackCheck processPack(Object source, boolean apply) {
        PackCheck check = new PackCheck();
        check.manifest = readManifest(source, check.problems);

        List<RegionPatch> patches = parsePatches(check.manifest, check.problems);

        Set<String> patchImages = new HashSet<>();
        Set<String> patchAtlases = new HashSet<>();
        for (RegionPatch patch : patches) {
            patchImages.add(patch.image);
            patchAtlases.add(patch.atlas);
        }

        Map<String, byte[]> imageBytes = new HashMap<>();
        Map<String, byte[]> targetAtlasBytes = new HashMap<>();
        Set<String> newKeys = new LinkedHashSet<>();

        try (ZipInputStream zipInputStream = openZip(source)) {
            ZipEntry entry;
            while ((entry = zipInputStream.getNextEntry()) != null) {
                String name = normalizeEntryName(entry.getName());
                if (entry.isDirectory() || !name.toLowerCase(Locale.ROOT).endsWith(".png")) {
                    continue;
                }

                byte[] data = readEntryBytes(zipInputStream);

                if (patchImages.contains(name)) {
                    // 作为局部替换素材，不能当作整图替换
                    imageBytes.put(name, data);
                } else if (assetPathValues.contains(name) || internalTextureExists(name)) {
                    check.wholeFiles.add(name);
                    if (patchAtlases.contains(name)) {
                        // 该图集同时被局部替换，先留作底图
                        targetAtlasBytes.put(name, data);
                    } else if (apply && uploadWholeTexture(name, data)) {
                        newKeys.add(name);
                        check.applied++;
                    }
                } else if (!PACK_ICON_FILE.equals(name)) {
                    check.ignoredImages.add(name);
                }
            }
        } catch (Exception e) {
            check.problems.add(Messages.get(TexturePackScene.class, "pack_read_failed"));
            Gdx.app.log("TexturePack", "材质包读取失败", e);
        }

        // 校验每个局部替换：图片存在、尺寸匹配、区域不越界
        Map<String, int[]> atlasSizes = new HashMap<>();
        for (RegionPatch patch : patches) {
            byte[] data = imageBytes.get(patch.image);
            if (data == null) {
                check.problems.add(Messages.get(TexturePackScene.class, "patch_missing_image", patch.image));
                continue;
            }

            int[] imageSize = pngSize(data);
            if (imageSize == null) {
                check.problems.add(Messages.get(TexturePackScene.class, "patch_invalid_image", patch.image));
                continue;
            }

            int width = patch.width > 0 ? patch.width : imageSize[0];
            int height = patch.height > 0 ? patch.height : imageSize[1];
            if (width <= 0 || height <= 0 || width != imageSize[0] || height != imageSize[1]) {
                check.problems.add(Messages.get(TexturePackScene.class, "patch_size_mismatch",
                        patch.image, imageSize[0], imageSize[1], width, height));
                continue;
            }

            if (!atlasSizes.containsKey(patch.atlas)) {
                int[] size = readAtlasSize(patch.atlas, targetAtlasBytes.get(patch.atlas));
                atlasSizes.put(patch.atlas, size != null ? size : new int[]{-1, -1});
            }
            int[] atlasSize = atlasSizes.get(patch.atlas);
            if (atlasSize[0] < 0) {
                check.problems.add(Messages.get(TexturePackScene.class, "patch_atlas_unreadable", patch.atlas));
                continue;
            }

            if (patch.x < 0 || patch.y < 0
                    || patch.x + width > atlasSize[0] || patch.y + height > atlasSize[1]) {
                check.problems.add(Messages.get(TexturePackScene.class, "patch_out_of_bounds",
                        patch.image, patch.x, patch.y, width, height, patch.atlas, atlasSize[0], atlasSize[1]));
                continue;
            }

            patch.width = width;
            patch.height = height;
            check.patches.add(patch);
        }

        if (!apply) {
            return check;
        }

        // 按目标图集分组，一次性把同图集的局部替换都贴好再上传
        Map<String, List<RegionPatch>> patchesByAtlas = new LinkedHashMap<>();
        for (RegionPatch patch : check.patches) {
            patchesByAtlas.computeIfAbsent(patch.atlas, key -> new ArrayList<>()).add(patch);
        }

        Set<String> patchedAtlases = new HashSet<>();
        for (Map.Entry<String, List<RegionPatch>> entry : patchesByAtlas.entrySet()) {
            String atlas = entry.getKey();
            Pixmap base;
            try {
                byte[] packed = targetAtlasBytes.get(atlas);
                base = packed != null
                        ? new Pixmap(packed, 0, packed.length)
                        : new Pixmap(Gdx.files.internal(atlas));
            } catch (Exception e) {
                check.problems.add(Messages.get(TexturePackScene.class, "patch_atlas_unreadable", atlas));
                Gdx.app.log("TexturePack", "无法读取目标图集: " + atlas, e);
                continue;
            }

            boolean patched = false;
            for (RegionPatch patch : entry.getValue()) {
                byte[] data = imageBytes.get(patch.image);
                Pixmap patchPixmap = null;
                try {
                    patchPixmap = new Pixmap(data, 0, data.length);
                    Pixmap.Blending previousBlending = base.getBlending();
                    // 直接覆盖像素（包括透明像素），而不是做半透明混合
                    base.setBlending(Pixmap.Blending.None);
                    try {
                        base.drawPixmap(patchPixmap, 0, 0, patch.width, patch.height,
                                patch.x, patch.y, patch.width, patch.height);
                    } finally {
                        base.setBlending(previousBlending);
                    }
                    patched = true;
                    check.applied++;
                } catch (Exception e) {
                    Gdx.app.log("TexturePack", "局部替换失败: " + patch.image, e);
                } finally {
                    if (patchPixmap != null) {
                        patchPixmap.dispose();
                    }
                }
            }

            if (patched) {
                SmartTexture texture = new SmartTexture(base);
                TextureCache.add(atlas, texture);
                appliedTextures.put(atlas, texture);
                patchedAtlases.add(atlas);
                newKeys.add(atlas);
                base = null; // Pixmap 所有权移交给 SmartTexture
            }
            if (base != null) {
                base.dispose();
            }
        }

        // 包内提供了整图、但局部替换全部失败时，仍然回退为整图替换
        for (Map.Entry<String, byte[]> entry : targetAtlasBytes.entrySet()) {
            if (patchedAtlases.contains(entry.getKey())) {
                continue;
            }
            if (uploadWholeTexture(entry.getKey(), entry.getValue())) {
                newKeys.add(entry.getKey());
                check.applied++;
            }
        }

        if (!newKeys.isEmpty()) {
            restoreStaleTextures(newKeys);
        }

        return check;
    }

    private static boolean uploadWholeTexture(String path, byte[] data) {
        try {
            SmartTexture texture = new SmartTexture(new Pixmap(data, 0, data.length));
            TextureCache.add(path, texture);
            appliedTextures.put(path, texture);
            return true;
        } catch (Exception e) {
            Gdx.app.log("TexturePack", "整图替换失败: " + path, e);
            return false;
        }
    }

    /**
     * 把上一个材质包替换过、但当前材质包没有涉及的贴图还原成游戏原始素材。
     */
    private static void restoreStaleTextures(Set<String> newKeys) {
        Iterator<Map.Entry<String, SmartTexture>> iterator = appliedTextures.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, SmartTexture> entry = iterator.next();
            String key = entry.getKey();
            if (newKeys.contains(key)) {
                continue;
            }
            iterator.remove();

            try {
                // 若缓存已被清空或被别处重新加载，则无需还原
                if (TextureCache.contains(key) && TextureCache.get(key) == entry.getValue()) {
                    TextureCache.add(key, new SmartTexture(new Pixmap(Gdx.files.internal(key))));
                }
            } catch (Exception e) {
                Gdx.app.log("TexturePack", "还原贴图失败: " + key, e);
            }
        }
    }

    private static JsonValue readManifest(Object source, List<String> problems) {
        try (ZipInputStream zipInputStream = openZip(source)) {
            ZipEntry entry;
            while ((entry = zipInputStream.getNextEntry()) != null) {
                if (entry.isDirectory() || !MANIFEST_FILE.equals(normalizeEntryName(entry.getName()))) {
                    continue;
                }
                byte[] data = readEntryBytes(zipInputStream);
                if (data.length == 0) {
                    return null;
                }
                try {
                    return new JsonReader().parse(new String(data, StandardCharsets.UTF_8));
                } catch (Exception e) {
                    problems.add(Messages.get(TexturePackScene.class, "patch_invalid_manifest"));
                    Gdx.app.log("TexturePack", "manifest.json 解析失败", e);
                    return null;
                }
            }
        } catch (Exception e) {
            problems.add(Messages.get(TexturePackScene.class, "patch_invalid_manifest"));
            Gdx.app.log("TexturePack", "无法读取 manifest.json", e);
        }
        return null;
    }

    private static ZipInputStream openZip(Object source) throws IOException {
        if (source instanceof FileHandle) {
            return new ZipInputStream(((FileHandle) source).read());
        } else if (source instanceof File) {
            return new ZipInputStream(new FileInputStream((File) source));
        }
        throw new IOException("Unknown texture pack source");
    }

    private static byte[] readEntryBytes(ZipInputStream zipInputStream) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int len;
        while ((len = zipInputStream.read(buffer)) != -1) {
            if (len > 0) {
                baos.write(buffer, 0, len);
            }
        }
        return baos.toByteArray();
    }

    private static String normalizeEntryName(String name) {
        if (name == null) {
            return "";
        }
        String normalized = name.replace('\\', '/');
        while (normalized.startsWith("./")) {
            normalized = normalized.substring(2);
        }
        return normalized;
    }

    /**
     * 材质包图标统一裁剪到 16x16（超出部分居中裁掉），避免大图标把列表按钮撑破。
     */
    private static Pixmap cropPackIcon(Pixmap source) {
        int width = source.getWidth();
        int height = source.getHeight();
        if (width <= 16 && height <= 16) {
            return source;
        }

        int cropWidth = Math.min(16, width);
        int cropHeight = Math.min(16, height);
        int sourceX = (width - cropWidth) / 2;
        int sourceY = (height - cropHeight) / 2;

        Pixmap cropped = new Pixmap(cropWidth, cropHeight, Pixmap.Format.RGBA8888);
        cropped.setBlending(Pixmap.Blending.None);
        cropped.drawPixmap(source, sourceX, sourceY, cropWidth, cropHeight,
                0, 0, cropWidth, cropHeight);
        source.dispose();
        return cropped;
    }

    /**
     * 贴图路径是否真实存在于游戏资源中（用于支持 Assets 常量之外的贴图，例如英雄皮肤）。
     */
    private static boolean internalTextureExists(String path) {
        try {
            return Gdx.files.internal(path).exists();
        } catch (Exception e) {
            return false;
        }
    }

    private static List<RegionPatch> parsePatches(JsonValue manifest, List<String> problems) {
        List<RegionPatch> patches = new ArrayList<>();
        if (manifest == null || !manifest.has("patches")) {
            return patches;
        }

        JsonValue array = manifest.get("patches");
        if (array == null || !array.isArray()) {
            problems.add(Messages.get(TexturePackScene.class, "patch_invalid_list"));
            return patches;
        }

        int index = 0;
        for (JsonValue node = array.child; node != null; node = node.next) {
            index++;
            if (!node.isObject()) {
                problems.add(Messages.get(TexturePackScene.class, "patch_invalid_entry", index));
                continue;
            }

            String image = stringValue(node, "image", "file");
            String target = stringValue(node, "atlas", "target");
            if (image == null || target == null) {
                problems.add(Messages.get(TexturePackScene.class, "patch_missing_fields", index));
                continue;
            }

            String atlas = resolveAtlasPath(target);
            if (atlas == null) {
                problems.add(Messages.get(TexturePackScene.class, "patch_unknown_atlas", index, target));
                continue;
            }

            Integer cell = intValue(node, "cell");
            Integer cellW = intValue(node, "cellW");
            Integer cellH = intValue(node, "cellH");
            if (cell != null) {
                if (cellW == null) cellW = cell;
                if (cellH == null) cellH = cell;
            }

            Integer x = intValue(node, "x");
            Integer y = intValue(node, "y");
            Integer col = intValue(node, "col");
            Integer row = intValue(node, "row");
            if (x == null && col != null && cellW != null) {
                x = col * cellW;
            }
            if (y == null && row != null && cellH != null) {
                y = row * cellH;
            }

            RegionPatch patch = new RegionPatch();
            patch.image = normalizeEntryName(image);
            patch.atlas = atlas;
            patch.x = x != null ? x : 0;
            patch.y = y != null ? y : 0;
            patch.width = intValueOrDefault(node, "w", cellW);
            patch.height = intValueOrDefault(node, "h", cellH);
            patches.add(patch);
        }

        return patches;
    }

    private static String resolveAtlasPath(String target) {
        if (target == null) {
            return null;
        }
        // 支持 "interfaces/icons.png" 这样的路径，也支持 "Interfaces.ICONS" 这样的常量名
        String mapped = assetPaths.get(target);
        if (mapped != null) {
            return mapped;
        }
        if (assetPathValues.contains(target)) {
            return target;
        }
        if (Gdx.files.internal(target).exists()) {
            return target;
        }
        return null;
    }

    private static String stringValue(JsonValue node, String... keys) {
        for (String key : keys) {
            if (!node.has(key)) {
                continue;
            }
            String value = node.getString(key, null);
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
        }
        return null;
    }

    private static Integer intValue(JsonValue node, String key) {
        if (!node.has(key)) {
            return null;
        }
        JsonValue value = node.get(key);
        if (value == null || value.isNull()) {
            return null;
        }
        try {
            return value.asInt();
        } catch (Exception e) {
            return null;
        }
    }

    private static int intValueOrDefault(JsonValue node, String key, Integer fallback) {
        Integer value = intValue(node, key);
        if (value != null) {
            return value;
        }
        return fallback != null ? fallback : 0;
    }

    /**
     * 直接从 PNG 的 IHDR 块读取尺寸，避免为了检查而完整解码整张图集。
     */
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

    private static int[] readAtlasSize(String atlasPath, byte[] packedBytes) {
        if (packedBytes != null) {
            return pngSize(packedBytes);
        }
        FileHandle file = Gdx.files.internal(atlasPath);
        if (!file.exists()) {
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

    private static int readInt(byte[] data, int offset) {
        return ((data[offset] & 0xFF) << 24)
                | ((data[offset + 1] & 0xFF) << 16)
                | ((data[offset + 2] & 0xFF) << 8)
                | (data[offset + 3] & 0xFF);
    }

    private static String packSummary(PackCheck check) {
        StringBuilder summary = new StringBuilder();
        summary.append("\n\n").append(Messages.get(TexturePackScene.class, "will_replace"));

        int total = check.wholeFiles.size() + check.patches.size();
        if (total == 0) {
            summary.append("\n- ").append(Messages.get(TexturePackScene.class, "nothing_matched"));
        } else {
            int shown = 0;
            for (String file : check.wholeFiles) {
                if (shown >= MAX_LISTED_ENTRIES) break;
                summary.append("\n- ").append(file).append("  ")
                        .append(Messages.get(TexturePackScene.class, "whole_file"));
                shown++;
            }
            for (RegionPatch patch : check.patches) {
                if (shown >= MAX_LISTED_ENTRIES) break;
                summary.append("\n- ").append(patch.atlas).append("  ")
                        .append(Messages.get(TexturePackScene.class, "region_file")).append(" ")
                        .append(patch.x).append(", ").append(patch.y).append(" ")
                        .append(patch.width).append("×").append(patch.height);
                shown++;
            }
            if (total > shown) {
                summary.append("\n- ").append(Messages.get(TexturePackScene.class, "more_items", total - shown));
            }
        }

        if (!check.problems.isEmpty()) {
            summary.append("\n\n").append(Messages.get(TexturePackScene.class, "pack_problems"));
            int shown = 0;
            for (String problem : check.problems) {
                if (shown >= MAX_LISTED_ENTRIES) break;
                summary.append("\n- ").append(problem);
                shown++;
            }
            if (check.problems.size() > shown) {
                summary.append("\n- ").append(Messages.get(TexturePackScene.class, "more_items",
                        check.problems.size() - shown));
            }
        }

        if (!check.ignoredImages.isEmpty()) {
            summary.append("\n\n").append(Messages.get(TexturePackScene.class, "pack_ignored"));
            int shown = 0;
            for (String image : check.ignoredImages) {
                if (shown >= MAX_LISTED_ENTRIES) break;
                summary.append("\n- ").append(image);
                shown++;
            }
            if (check.ignoredImages.size() > shown) {
                summary.append("\n- ").append(Messages.get(TexturePackScene.class, "more_items",
                        check.ignoredImages.size() - shown));
            }
        }

        return summary.toString();
    }

    private static class RegionPatch {
        String image;
        String atlas;
        int x;
        int y;
        int width;
        int height;
    }

    private static class PackCheck {
        JsonValue manifest;
        final Set<String> wholeFiles = new LinkedHashSet<>();
        final Set<String> ignoredImages = new LinkedHashSet<>();
        final List<RegionPatch> patches = new ArrayList<>();
        final List<String> problems = new ArrayList<>();
        int applied = 0;
    }

    private static class PackInfo extends Component {

        NinePatch bg;
        RenderedTextBlock text;
        RedButton button;

        @Override
        protected void createChildren() {
            bg = Chrome.get(Chrome.Type.BLANK);
            add(bg);

            String message = "";
            message += Messages.get(TexturePackScene.class, "title");

            text = PixelScene.renderTextBlock(message, 9);
            text.align(RenderedTextBlock.CENTER_ALIGN);
            add(text);
        }

        @Override
        protected void layout() {
            bg.x = x;
            bg.y = y;

            text.maxWidth((int) width - bg.marginHor());
            text.setPos(x + (width - text.width()) / 2f, y + 8);

            height = (text.bottom()) - y;

            if (button != null) {
                height += 4;
                button.multiline = true;
                button.setSize(width - bg.marginHor(), 16);
                button.setSize(width - bg.marginHor(), Math.max(button.reqHeight(), 16));
                button.setPos(x + (width - button.width()) / 2, y + height);
                height = button.bottom() - y;
            }

            height += bg.marginBottom() + 1;

            bg.size(width, height);
        }
    }

    private static class TexturePackItem extends StyledButton {
        private final File file;
        private final FileHandle assetHandle;
        private Image cachedIcon;

        // 构造函数1：用于本地文件
        public TexturePackItem(File file, String activePath) {
            super(Chrome.Type.GREY_BUTTON_TR, getPackDisplayName(file, activePath), 6);
            this.file = file;
            this.assetHandle = null;
            cachedIcon = getPackIcon();
            icon(cachedIcon);
        }

        // 构造函数2：用于 Assets 文件
        public TexturePackItem(FileHandle assetHandle, String activePath) {
            super(Chrome.Type.GREY_BUTTON_TR, getPackDisplayName(assetHandle, activePath), 6);
            this.file = null;
            this.assetHandle = assetHandle;
            cachedIcon = getPackIcon();
            icon(cachedIcon);
        }

        // 新增辅助方法：获取显示名称（包含“已启用”标记）
        private static String getPackDisplayName(Object source, String activePath) {
            String name = getPackName(source);

            // 判断是否是当前启用的包
            boolean isActive = false;
            if (activePath != null && !activePath.isEmpty()) {
                String currentPath;
                if (source instanceof File) {
                    currentPath = ((File) source).getAbsolutePath();
                } else if (source instanceof FileHandle) {
                    currentPath = ASSET_PACKS_DIR + "/" + ((FileHandle) source).name();
                } else {
                    currentPath = "";
                }

                // 比较路径是否一致
                if (activePath.equals(currentPath)) {
                    isActive = true;
                }
            }

            return isActive ? (name + " " + Messages.get(TexturePackScene.class, "enabled")) : name;
        }

        private static String getPackName(Object source) {
            try (ZipInputStream zis = new ZipInputStream(getInputStream(source))) {
                ZipEntry entry;
                while ((entry = zis.getNextEntry()) != null) {
                    if (MANIFEST_FILE.equals(normalizeEntryName(entry.getName()))) {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        byte[] buffer = new byte[1024];
                        int len;
                        while ((len = zis.read(buffer)) > 0) {
                            baos.write(buffer, 0, len);
                        }
                        String manifestJson = baos.toString("UTF-8");
                        JsonReader jsonReader = new JsonReader();
                        JsonValue manifest = jsonReader.parse(manifestJson);
                        if (manifest.has("name")) {
                            return manifest.getString("name");
                        }
                        break;
                    }
                }
            } catch (Exception e) {
                System.out.println("Failed to read manifest for name: " + getFileName(source));
            }
            return getFileName(source);
        }

        private static String getFileName(Object source) {
            if (source instanceof File) {
                return ((File) source).getName();
            } else if (source instanceof FileHandle) {
                return ((FileHandle) source).name();
            }
            return "Unknown";
        }

        private static InputStream getInputStream(Object source) throws IOException {
            if (source instanceof File) {
                return Files.newInputStream(((File) source).toPath());
            } else if (source instanceof FileHandle) {
                return ((FileHandle) source).read();
            }
            throw new IOException("Unknown source type");
        }

        private Image getPackIcon() {
            try {
                ZipInputStream zis = new ZipInputStream(getInputStream(getSource()));
                ZipEntry entry;
                while ((entry = zis.getNextEntry()) != null) {
                    if (PACK_ICON_FILE.equals(normalizeEntryName(entry.getName()))) {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        byte[] buffer = new byte[1024];
                        int len;
                        while ((len = zis.read(buffer)) > 0) {
                            baos.write(buffer, 0, len);
                        }
                        Pixmap pixmap = new Pixmap(baos.toByteArray(), 0, baos.size());
                        return new Image(new SmartTexture(cropPackIcon(pixmap)));
                    }
                }
            } catch (Exception ignored) {}
            // 没有 icons.png 时，游戏内统一显示警告图标
            return Icons.get(Icons.WARNING);
        }

        private Object getSource() {
            return file != null ? file : assetHandle;
        }

        @Override
        protected void onClick() {
            try {
                Object source = getSource();
                PackCheck check = processPack(source, false);
                JsonValue manifest = check.manifest;

                String name = manifest != null && manifest.has("name")
                        ? manifest.getString("name") : getFileName(source);
                String version = manifest != null && manifest.has("version")
                        ? manifest.getString("version") : Messages.get(TexturePackScene.class, "unknown");
                String author = manifest != null && manifest.has("author")
                        ? manifest.getString("author") : Messages.get(TexturePackScene.class, "unknown");
                String description = manifest != null && manifest.has("description")
                        ? manifest.getString("description") : Messages.get(TexturePackScene.class, "no_description");

                String infoText = Messages.get(TexturePackScene.class, "version") + ": " + version + "\n" +
                        Messages.get(TexturePackScene.class, "author") + ": " + author + "\n\n" +
                        description + packSummary(check);

                Image iconToShow = getPackIcon();
                ShatteredPixelDungeon.scene().add(new WndPackInfo(iconToShow, source, name, infoText));
            } catch (Exception e) {
                ShatteredPixelDungeon.reportException(e);
                applyTexturePack();
            }
        }

        private void applyTexturePack() {
            if (replaceAssets(getSource()) <= 0) {
                ShatteredPixelDungeon.scene().add(new WndError(Messages.get(TexturePackScene.class, "nothing_applied")));
                return;
            }

            String pathToSave = "";
            if (getSource() instanceof File) {
                pathToSave = ((File) getSource()).getAbsolutePath();
            } else if (getSource() != null) {
                pathToSave = ASSET_PACKS_DIR + "/" + ((FileHandle) getSource()).name();
            }
            SPDSettings.customTexturePack(pathToSave);

            ShatteredPixelDungeon.seamlessResetScene();
        }
    }

    private static class WndPackInfo extends WndOptions {

        private final Object source;

        public WndPackInfo(Image icon, Object source, String title, String message) {
            super(icon, title, message, Messages.get(TexturePackScene.class, "apply"), Messages.get(TexturePackScene.class, "cancel"));
            this.source = source;
        }

        @Override
        protected void customizeMessage(RenderedTextBlock text) {
            // 材质包信息按原样显示，不解析 _ { } * [ ] | 这类颜色标记
            text.disableHighlightTags();
        }

        @Override
        protected void onSelect(int index) {
            if (index == 0) {
                WndMessage applying = new WndMessage(Messages.get(TexturePackScene.class, "applying_pack"));
                ShatteredPixelDungeon.scene().add(applying);

                Gdx.app.postRunnable(() -> {
                    int applied = TexturePackScene.replaceAssets(source);
                    if (applied <= 0) {
                        applying.hide();
                        ShatteredPixelDungeon.scene().add(
                                new WndError(Messages.get(TexturePackScene.class, "nothing_applied")));
                        return;
                    }

                    String pathToSave = "";
                    if (source instanceof File) {
                        pathToSave = ((File) source).getAbsolutePath();
                    } else if (source instanceof FileHandle) {
                        pathToSave = ASSET_PACKS_DIR + "/" + ((FileHandle) source).name();
                    }
                    SPDSettings.customTexturePack(pathToSave);

                    hide();
                    ShatteredPixelDungeon.seamlessResetScene();
                });
            } else if(index == 1){
                SPDSettings.customTexturePack("");
                TextureCache.clear();
                TexturePackScene.appliedTextures.clear();
                hide();
                ShatteredPixelDungeon.seamlessResetScene();
            }
        }
    }
}
