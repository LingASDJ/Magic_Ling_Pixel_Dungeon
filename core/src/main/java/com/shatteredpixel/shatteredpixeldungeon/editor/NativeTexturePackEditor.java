package com.shatteredpixel.shatteredpixeldungeon.editor;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TexturePackScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.Image;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.RectF;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * 原生 Swing 材质包编辑器。
 *
 * 不依赖 libGDX 的 GUI：独立的 JFrame + 像素画布 + 原生文件对话框。
 * 支持：
 *  - 打开/保存 .mlpack，编辑 manifest.json 任意字段与 icons.png
 *  - 直接编辑游戏图集；保存时按改动区域自动生成局部补丁（保留现有局部替换机制），
 *    改动过大时退化为整图替换
 *  - 参考原图、缩放、网格、画笔/橡皮/油漆桶/取色/直线/矩形、撤销重做
 *
 * 没有图标时，游戏内材质包列表回退到 Icons.WARNING.get()（见 TexturePackScene）。
 */
public class NativeTexturePackEditor extends JFrame {

    private static final int TOOL_PENCIL = 0;
    private static final int TOOL_ERASER = 1;
    private static final int TOOL_FILL = 2;
    private static final int TOOL_PICK = 3;
    private static final int TOOL_LINE = 4;
    private static final int TOOL_RECT = 5;

    private static NativeTexturePackEditor instance;

    public static void open() {
        if (!DeviceCompat.isDesktop()) {
            return;
        }
        SwingUtilities.invokeLater(() -> {
            if (instance != null && instance.isDisplayable()) {
                instance.setState(JFrame.NORMAL);
                instance.toFront();
                instance.requestFocus();
                return;
            }
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            instance = new NativeTexturePackEditor();
            instance.setLocationRelativeTo(null);
            instance.setVisible(true);
        });
    }

    private final PackData pack = new PackData();
    private final PixelCanvas canvas = new PixelCanvas();
    private final ReferencePanel reference = new ReferencePanel();

    private final DefaultListModel<String> textureModel = new DefaultListModel<>();
    private final JList<String> textureList = new JList<>(textureModel);
    private final JTextField searchField = new JTextField();
    private final JLabel iconPreview = new JLabel();
    private final JLabel statusLabel = new JLabel(" ");
    private final JLabel packLabel = new JLabel("未打开材质包");

    private final JSpinner cellSpinner = new JSpinner(new SpinnerNumberModel(16, 1, 128, 1));
    private final JLabel zoomLabel = new JLabel("2x");

    private String currentPath;
    private List<String> existingAssetPaths;

    private NativeTexturePackEditor() {
        super("材质包编辑器");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1280, 760);
        setMinimumSize(new Dimension(960, 600));

        setLayout(new BorderLayout());
        add(buildToolbar(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        statusLabel.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));

        cellSpinner.addChangeListener(e -> {
            canvas.setCell((Integer) cellSpinner.getValue());
            updateStatus();
        });
        canvas.setStatusListener(this::updateStatus);

        refreshTextureList();
        refreshIconPreview();
        updatePackLabel();
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout());

        JPanel rowOne = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton btnOpen = new JButton("打开材质包");
        btnOpen.addActionListener(e -> openPackDialog());
        rowOne.add(btnOpen);

        JButton btnSave = new JButton("保存");
        btnSave.addActionListener(e -> savePack(pack.file));
        rowOne.add(btnSave);

        JButton btnSaveAs = new JButton("另存为");
        btnSaveAs.addActionListener(e -> savePack(null));
        rowOne.add(btnSaveAs);

        rowOne.add(new JLabel("|"));
        rowOne.add(packLabel);
        JButton btnInfo = new JButton("包信息");
        btnInfo.addActionListener(e -> editPackInfo());
        rowOne.add(btnInfo);
        JButton btnJson = new JButton("编辑 manifest.json");
        btnJson.addActionListener(e -> editManifestJson());
        rowOne.add(btnJson);

        rowOne.add(new JLabel("| 图标:"));
        iconPreview.setPreferredSize(new Dimension(32, 32));
        iconPreview.setBorder(BorderFactory.createLineBorder(new Color(120, 120, 120)));
        rowOne.add(iconPreview);
        JButton btnIcon = new JButton("更换图标");
        btnIcon.addActionListener(e -> chooseIcon());
        rowOne.add(btnIcon);
        JButton btnRemoveIcon = new JButton("移除图标");
        btnRemoveIcon.addActionListener(e -> {
            pack.icon = null;
            refreshIconPreview();
            updatePackLabel();
        });
        rowOne.add(btnRemoveIcon);

        JPanel rowTwo = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        ButtonGroup tools = new ButtonGroup();
        rowTwo.add(new JLabel("工具:"));
        addToolButton(rowTwo, tools, "画笔", TOOL_PENCIL, true);
        addToolButton(rowTwo, tools, "橡皮", TOOL_ERASER, false);
        addToolButton(rowTwo, tools, "油漆桶", TOOL_FILL, false);
        addToolButton(rowTwo, tools, "取色", TOOL_PICK, false);
        addToolButton(rowTwo, tools, "直线", TOOL_LINE, false);
        addToolButton(rowTwo, tools, "矩形", TOOL_RECT, false);

        rowTwo.add(new JLabel("|"));
        JButton btnUndo = new JButton("撤销");
        btnUndo.addActionListener(e -> canvas.undo());
        rowTwo.add(btnUndo);
        JButton btnRedo = new JButton("重做");
        btnRedo.addActionListener(e -> canvas.redo());
        rowTwo.add(btnRedo);

        rowTwo.add(new JLabel("| 颜色:"));
        JButton colorButton = new JButton("      ");
        colorButton.setBackground(canvas.getColor());
        colorButton.setOpaque(true);
        colorButton.addActionListener(e -> {
            Color chosen = JColorChooser.showDialog(this, "选择颜色", canvas.getColor());
            if (chosen != null) {
                canvas.setColor(chosen);
                colorButton.setBackground(chosen);
            }
        });
        rowTwo.add(colorButton);

        rowTwo.add(new JLabel("| 网格:"));
        cellSpinner.setPreferredSize(new Dimension(60, 24));
        rowTwo.add(cellSpinner);

        rowTwo.add(new JLabel("| 缩放:"));
        JButton zoomOut = new JButton("-");
        zoomOut.addActionListener(e -> {
            canvas.zoomOut();
            zoomLabel.setText(canvas.getZoom() + "x");
        });
        rowTwo.add(zoomOut);
        rowTwo.add(zoomLabel);
        JButton zoomIn = new JButton("+");
        zoomIn.addActionListener(e -> {
            canvas.zoomIn();
            zoomLabel.setText(canvas.getZoom() + "x");
        });
        rowTwo.add(zoomIn);

        JCheckBox referenceToggle = new JCheckBox("参考图窗口", true);
        referenceToggle.addActionListener(e -> {
            reference.setVisible(referenceToggle.isSelected());
            revalidate();
            repaint();
        });
        rowTwo.add(referenceToggle);

        JButton btnPixelize = new JButton("图片转像素");
        btnPixelize.addActionListener(e -> pixelizeImage());
        rowTwo.add(btnPixelize);

        toolbar.add(rowOne, BorderLayout.NORTH);
        toolbar.add(rowTwo, BorderLayout.SOUTH);
        return toolbar;
    }

    private void addToolButton(JPanel parent, ButtonGroup group, String text, int tool, boolean selected) {
        JToggleButton button = new JToggleButton(text, selected);
        button.addActionListener(e -> canvas.setTool(tool));
        group.add(button);
        parent.add(button);
    }

    private JSplitPane buildCenter() {
        JPanel left = new JPanel(new BorderLayout());
        left.setPreferredSize(new Dimension(250, 0));
        JPanel searchPanel = new JPanel(new BorderLayout(4, 0));
        searchPanel.add(new JLabel("筛选:"), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchField.addActionListener(e -> refreshTextureList());
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshTextureList(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshTextureList(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshTextureList(); }
        });
        left.add(searchPanel, BorderLayout.NORTH);

        textureList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        textureList.setCellRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                                  boolean isSelected, boolean cellHasFocus) {
                String path = String.valueOf(value);
                String label = path;
                if (pack.atlasDirty.contains(path)) {
                    label = "* " + label;
                } else if (pack.images.containsKey(path) || hasPatches(path)) {
                    label = "[包] " + label;
                }
                return super.getListCellRendererComponent(list, label, index, isSelected, cellHasFocus);
            }
        });
        textureList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String path = textureList.getSelectedValue();
                if (path != null) {
                    selectAtlas(path);
                }
            }
        });
        left.add(new JScrollPane(textureList), BorderLayout.CENTER);

        JScrollPane canvasScroll = new JScrollPane(canvas);
        canvasScroll.getVerticalScrollBar().setUnitIncrement(16);
        canvasScroll.getHorizontalScrollBar().setUnitIncrement(16);

        JPanel right = new JPanel(new BorderLayout(0, 6));
        right.setPreferredSize(new Dimension(260, 0));
        right.add(reference, BorderLayout.CENTER);

        JPanel rightButtons = new JPanel(new java.awt.GridLayout(0, 1, 4, 4));
        JButton btnReset = new JButton("从原图");
        btnReset.addActionListener(e -> canvas.resetToOriginal());
        rightButtons.add(btnReset);
        JButton btnBlank = new JButton("空白");
        btnBlank.addActionListener(e -> canvas.clearToBlank());
        rightButtons.add(btnBlank);
        JButton btnApply = new JButton("应用回图集");
        btnApply.addActionListener(e -> applyToAtlas());
        rightButtons.add(btnApply);
        JButton btnExport = new JButton("导出材质包");
        btnExport.addActionListener(e -> savePack(null));
        rightButtons.add(btnExport);
        right.add(rightButtons, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, canvasScroll);
        split.setResizeWeight(0.0);
        split.setDividerLocation(250);

        JSplitPane outer = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, split, right);
        outer.setResizeWeight(1.0);
        return outer;
    }

    // ---------------------------------------------------------------- pack io

    private void openPackDialog() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("打开材质包");
        chooser.setFileFilter(new FileNameExtensionFilter("材质包 (*.mlpack, *.zip)", "mlpack", "zip"));
        File home = new File(System.getProperty("user.home", "."));
        if (home.isDirectory()) chooser.setCurrentDirectory(home);

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        try {
            loadPack(file);
        } catch (Exception e) {
            showError("打开材质包失败: " + e.getMessage());
        }
    }

    private void loadPack(File file) throws IOException {
        pack.reset();
        try (ZipFile zip = new ZipFile(file)) {
            JsonValue manifest = null;
            String manifestText = null;

            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (entry.isDirectory()) {
                    continue;
                }
                String name = normalizeEntry(entry.getName());
                byte[] bytes = readBytes(zip.getInputStream(entry));

                if (name.equals("manifest.json")) {
                    manifestText = new String(bytes, StandardCharsets.UTF_8);
                    manifest = new JsonReader().parse(manifestText);
                } else if (name.equals("icons.png")) {
                    pack.icon = cropIcon(decodePng(bytes));
                } else if (name.toLowerCase().endsWith(".png")) {
                    BufferedImage image = decodePng(bytes);
                    if (image != null) {
                        pack.images.put(name, image);
                    }
                } else {
                    pack.otherEntries.put(name, bytes);
                }
            }

            if (manifest == null) {
                manifest = defaultManifest(file.getName());
                manifestText = manifest.toJson(JsonWriter.OutputType.json);
            }

            pack.file = file;
            pack.manifest = manifest;
            pack.manifestText = manifestText;
        }

        currentPath = null;
        canvas.setImage(null, null);
        reference.setImage(null);
        textureList.clearSelection();
        refreshIconPreview();
        refreshTextureList();
        updatePackLabel();
        updateStatus();
    }

    private JsonValue defaultManifest(String fileName) {
        String base = fileName;
        int dot = base.lastIndexOf('.');
        if (dot > 0) base = base.substring(0, dot);

        JsonValue manifest = new JsonValue(JsonValue.ValueType.object);
        manifest.addChild("name", new JsonValue(base));
        manifest.addChild("version", new JsonValue("1.0"));
        manifest.addChild("author", new JsonValue("匿名"));
        manifest.addChild("description", new JsonValue("使用材质包编辑器创建"));
        return manifest;
    }

    private void savePack(File target) {
        File dest = target;
        if (dest == null) {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("导出材质包");
            chooser.setFileFilter(new FileNameExtensionFilter("材质包 (*.mlpack)", "mlpack"));
            if (pack.file != null) {
                chooser.setSelectedFile(pack.file);
            } else {
                chooser.setSelectedFile(new File(defaultFileName() + ".mlpack"));
            }
            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            dest = chooser.getSelectedFile();
            if (!dest.getName().toLowerCase().endsWith(".mlpack")) {
                dest = new File(dest.getParentFile(), dest.getName() + ".mlpack");
            }
        }

        try {
            applyDirtyAtlases(pack);
            writePack(dest);
            pack.file = dest;
            updatePackLabel();
            statusLabel.setText("已保存: " + dest.getAbsolutePath());
            refreshGamePackList();
        } catch (Exception e) {
            showError("保存失败: " + e.getMessage());
        }
    }

    private void refreshGamePackList() {
        try {
            if (ShatteredPixelDungeon.scene() instanceof TexturePackScene) {
                Gdx.app.postRunnable(ShatteredPixelDungeon::seamlessResetScene);
            }
        } catch (Throwable ignored) {
        }
    }

    private String defaultFileName() {
        String name = pack.manifest != null ? pack.manifest.getString("name", "custom_pack") : "custom_pack";
        name = name == null ? "" : name.trim();
        name = name.replaceAll("[\\\\/:*?\"<>|\\x00-\\x1F]", "_");
        return name.isEmpty() ? "custom_pack" : name;
    }

    private void writePack(File dest) throws IOException {
        JsonValue manifest = pack.manifest;
        if (manifest == null) {
            manifest = defaultManifest(dest.getName());
            pack.manifest = manifest;
        }

        try (FileOutputStream fileOutput = new FileOutputStream(dest);
             ZipOutputStream zipOutput = new ZipOutputStream(fileOutput)) {

            zipOutput.putNextEntry(new ZipEntry("manifest.json"));
            zipOutput.write(manifest.toJson(JsonWriter.OutputType.json).getBytes(StandardCharsets.UTF_8));
            zipOutput.closeEntry();

            if (pack.icon != null) {
                pack.icon = cropIcon(pack.icon);
                zipOutput.putNextEntry(new ZipEntry("icons.png"));
                zipOutput.write(encodePng(pack.icon));
                zipOutput.closeEntry();
            }

            for (Map.Entry<String, BufferedImage> entry : pack.images.entrySet()) {
                zipOutput.putNextEntry(new ZipEntry(entry.getKey()));
                zipOutput.write(encodePng(entry.getValue()));
                zipOutput.closeEntry();
            }

            for (Map.Entry<String, byte[]> entry : pack.otherEntries.entrySet()) {
                zipOutput.putNextEntry(new ZipEntry(entry.getKey()));
                zipOutput.write(entry.getValue());
                zipOutput.closeEntry();
            }
        }
    }

    /**
     * 把本次编辑过的图集写回 pack 模型：
     *  - 改动区域较小 → 生成局部补丁（patches），保留局部替换机制
     *  - 改动过大 → 整图替换
     *  - 改回原样 → 移除该图集的补丁/整图
     */
    private static void applyDirtyAtlases(PackData pack) {
        if (pack.manifest == null) {
            return;
        }
        for (String path : new ArrayList<>(pack.atlasDirty)) {
            BufferedImage original = pack.atlasOriginal.get(path);
            BufferedImage working = pack.atlasWorking.get(path);
            if (original == null || working == null) {
                continue;
            }

            removePatchesFor(pack, path);

            if (working.getWidth() != original.getWidth() || working.getHeight() != original.getHeight()) {
                // 尺寸变化时只能整图替换
                pack.images.put(path, copyImage(working));
                continue;
            }

            Diff diff = diff(original, working);

            if (diff == null || diff.pixels == 0) {
                pack.images.remove(path);
                continue;
            }

            long area = (long) diff.width * diff.height;
            long total = (long) original.getWidth() * original.getHeight();

            if (area <= total / 2) {
                String imageName = uniquePatchName(pack, path);
                BufferedImage patch = working.getSubimage(diff.x, diff.y, diff.width, diff.height);
                pack.images.put(imageName, copyImage(patch));
                addPatch(pack, path, diff.x, diff.y, diff.width, diff.height, imageName);
                pack.images.remove(path);
            } else {
                pack.images.put(path, copyImage(working));
            }
        }
        pack.atlasDirty.clear();
        pruneOrphanPatchImages(pack);
    }

    private static void removePatchesFor(PackData pack, String atlas) {
        JsonValue old = pack.manifest.get("patches");
        if (old == null || !old.isArray()) {
            return;
        }
        JsonValue fresh = new JsonValue(JsonValue.ValueType.array);
        for (JsonValue patch = old.child; patch != null; patch = patch.next) {
            String patchAtlas = patch.getString("atlas", "");
            if (!atlas.equals(patchAtlas)) {
                fresh.addChild(new JsonValue(patch));
            }
        }
        pack.manifest.remove("patches");
        if (fresh.size > 0) {
            pack.manifest.addChild("patches", fresh);
        }
    }

    private static void addPatch(PackData pack, String atlas, int x, int y, int w, int h, String image) {
        JsonValue patches = pack.manifest.get("patches");
        if (patches == null || !patches.isArray()) {
            patches = new JsonValue(JsonValue.ValueType.array);
            pack.manifest.remove("patches");
            pack.manifest.addChild("patches", patches);
        }
        JsonValue patch = new JsonValue(JsonValue.ValueType.object);
        patch.addChild("atlas", new JsonValue(atlas));
        patch.addChild("x", new JsonValue(x));
        patch.addChild("y", new JsonValue(y));
        patch.addChild("w", new JsonValue(w));
        patch.addChild("h", new JsonValue(h));
        patch.addChild("image", new JsonValue(image));
        patches.addChild(patch);
    }

    private static void pruneOrphanPatchImages(PackData pack) {
        JsonValue patches = pack.manifest.get("patches");
        Set<String> referenced = new HashSet<>();
        if (patches != null && patches.isArray()) {
            for (JsonValue patch = patches.child; patch != null; patch = patch.next) {
                String image = patch.getString("image", "");
                if (image != null && !image.isEmpty()) {
                    referenced.add(image);
                }
            }
        }
        pack.images.keySet().removeIf(name -> name.startsWith("patches/") && !referenced.contains(name));
    }

    private static String uniquePatchName(PackData pack, String atlas) {
        String base = atlas;
        int slash = base.lastIndexOf('/');
        if (slash >= 0) base = base.substring(slash + 1);
        int dot = base.lastIndexOf('.');
        if (dot > 0) base = base.substring(0, dot);
        base = base.replaceAll("[^a-zA-Z0-9_-]", "_");

        int index = 0;
        String name;
        do {
            name = "patches/" + base + "_" + index + ".png";
            index++;
        } while (pack.images.containsKey(name));
        return name;
    }

    private boolean hasPatches(String atlas) {
        JsonValue patches = pack.manifest != null ? pack.manifest.get("patches") : null;
        if (patches == null || !patches.isArray()) {
            return false;
        }
        for (JsonValue patch = patches.child; patch != null; patch = patch.next) {
            if (atlas.equals(patch.getString("atlas", ""))) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------ pack metadata

    private void editPackInfo() {
        if (pack.manifest == null) {
            showError("请先打开一个材质包");
            return;
        }
        JTextField name = new JTextField(pack.manifest.getString("name", ""));
        JTextField version = new JTextField(pack.manifest.getString("version", "1.0"));
        JTextField author = new JTextField(pack.manifest.getString("author", ""));
        JTextArea description = new JTextArea(pack.manifest.getString("description", ""), 4, 30);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);

        JPanel panel = new JPanel();
        panel.setLayout(new java.awt.GridLayout(0, 1, 4, 4));
        panel.add(new JLabel("名称:"));
        panel.add(name);
        panel.add(new JLabel("版本:"));
        panel.add(version);
        panel.add(new JLabel("作者:"));
        panel.add(author);
        panel.add(new JLabel("描述:"));
        panel.add(new JScrollPane(description));

        if (JOptionPane.showConfirmDialog(this, panel, "包信息", JOptionPane.OK_CANCEL_OPTION)
                == JOptionPane.OK_OPTION) {
            pack.manifest.remove("name");
            pack.manifest.addChild("name", new JsonValue(name.getText().trim()));
            pack.manifest.remove("version");
            pack.manifest.addChild("version", new JsonValue(version.getText().trim()));
            pack.manifest.remove("author");
            pack.manifest.addChild("author", new JsonValue(author.getText().trim()));
            pack.manifest.remove("description");
            pack.manifest.addChild("description", new JsonValue(description.getText().trim()));
            updatePackLabel();
        }
    }

    private void editManifestJson() {
        if (pack.manifest == null) {
            showError("请先打开一个材质包");
            return;
        }
        JTextArea area = new JTextArea(pack.manifest.toJson(JsonWriter.OutputType.json), 24, 60);
        area.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.PLAIN, 12));
        JDialog dialog = new JDialog(this, "编辑 manifest.json", true);
        dialog.setLayout(new BorderLayout(4, 4));
        dialog.add(new JScrollPane(area), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton ok = new JButton("确定");
        JButton cancel = new JButton("取消");
        ok.addActionListener(e -> {
            try {
                JsonValue parsed = new JsonReader().parse(area.getText());
                pack.manifest = parsed;
                pack.manifestText = area.getText();
                dialog.dispose();
                updatePackLabel();
                pack.atlasWorking.keySet().removeIf(path -> !pack.atlasDirty.contains(path));
                currentPath = null;
                canvas.setImage(null, null);
                reference.setImage(null);
                textureList.clearSelection();
                refreshTextureList();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "JSON 格式错误: " + ex.getMessage(),
                        "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        cancel.addActionListener(e -> dialog.dispose());
        buttons.add(ok);
        buttons.add(cancel);
        dialog.add(buttons, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void chooseIcon() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("选择材质包图标");
        chooser.setFileFilter(new FileNameExtensionFilter("图片 (*.png, *.jpg)", "png", "jpg", "jpeg"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            BufferedImage image = ImageIO.read(chooser.getSelectedFile());
            if (image != null) {
                pack.icon = cropIcon(toArgb(image));
                refreshIconPreview();
                updatePackLabel();
            }
        } catch (Exception e) {
            showError("读取图标失败: " + e.getMessage());
        }
    }

    private void refreshIconPreview() {
        BufferedImage icon = pack.icon != null ? pack.icon : warningIcon();
        if (icon != null) {
            BufferedImage preview = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = preview.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            float scale = Math.min(32f / icon.getWidth(), 32f / icon.getHeight());
            int drawW = Math.max(1, Math.round(icon.getWidth() * scale));
            int drawH = Math.max(1, Math.round(icon.getHeight() * scale));
            int drawX = (32 - drawW) / 2;
            int drawY = (32 - drawH) / 2;
            g2.drawImage(icon, drawX, drawY, drawW, drawH, null);
            g2.dispose();
            iconPreview.setIcon(new javax.swing.ImageIcon(preview));
            iconPreview.setToolTipText(pack.icon == null ? "未提供图标，游戏内将显示警告图标" : "icons.png");
        } else {
            iconPreview.setIcon(null);
            iconPreview.setText("?");
        }
    }

    private void updatePackLabel() {
        if (pack.file == null && pack.manifest == null) {
            packLabel.setText("未打开材质包");
            return;
        }
        String name = pack.manifest != null ? pack.manifest.getString("name", "") : "";
        String file = pack.file != null ? pack.file.getName() : "(未保存)";
        packLabel.setText(name + "  [" + file + "]");
    }

    // ------------------------------------------------------------- atlas access

    private void refreshTextureList() {
        String filter = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        List<String> paths = existingAssetPaths();

        textureModel.clear();
        for (String path : paths) {
            if (filter.isEmpty() || path.toLowerCase().contains(filter)) {
                textureModel.addElement(path);
            }
        }
    }

    /**
     * Assets 里有些常量并没有对应的 png 文件（例如 effects/shockwave.png），
     * 编辑器只列出真实存在的资源，避免选了之后报“无法读取”。
     */
    private List<String> existingAssetPaths() {
        if (existingAssetPaths == null) {
            List<String> list = new ArrayList<>();
            for (String path : TexturePackScene.textureAssetPaths()) {
                try {
                    if (Gdx.files.internal(path).exists()) {
                        list.add(path);
                    }
                } catch (Exception ignored) {
                }
            }
            Collections.sort(list);
            existingAssetPaths = list;
        }
        return existingAssetPaths;
    }

    private void selectAtlas(String path) {
        if (path.equals(currentPath) && canvas.getImage() != null) {
            return;
        }
        currentPath = path;

        BufferedImage original = pack.atlasOriginal.get(path);
        if (original == null) {
            original = loadGameAsset(path);
            if (original != null) {
                pack.atlasOriginal.put(path, original);
            }
        }
        if (original == null) {
            if (existingAssetPaths != null) {
                existingAssetPaths.remove(path);
            }
            currentPath = null;
            textureList.clearSelection();
            refreshTextureList();
            statusLabel.setText("无法读取游戏贴图（已从列表移除）: " + path);
            return;
        }

        BufferedImage working = pack.atlasWorking.get(path);
        if (working == null) {
            working = buildWorkingAtlas(path, original);
            pack.atlasWorking.put(path, working);
        }

        canvas.setImage(working, original);
        reference.setImage(original);
        textureList.repaint();
        updateStatus();
    }

    private BufferedImage buildWorkingAtlas(String path, BufferedImage original) {
        BufferedImage working;
        if (pack.images.containsKey(path)) {
            working = copyImage(pack.images.get(path));
        } else {
            working = copyImage(original);
            applyPatches(working, path);
        }
        return working;
    }

    private void applyPatches(BufferedImage target, String atlas) {
        JsonValue patches = pack.manifest != null ? pack.manifest.get("patches") : null;
        if (patches == null || !patches.isArray()) {
            return;
        }
        for (JsonValue patch = patches.child; patch != null; patch = patch.next) {
            if (!atlas.equals(patch.getString("atlas", ""))) {
                continue;
            }
            String imageName = patch.getString("image", "");
            BufferedImage image = pack.images.get(imageName);
            if (image == null) {
                continue;
            }
            int x = patch.getInt("x", 0);
            int y = patch.getInt("y", 0);
            int w = Math.min(image.getWidth(), patch.getInt("w", image.getWidth()));
            int h = Math.min(image.getHeight(), patch.getInt("h", image.getHeight()));
            for (int py = 0; py < h; py++) {
                int ty = y + py;
                if (ty < 0 || ty >= target.getHeight()) continue;
                for (int px = 0; px < w; px++) {
                    int tx = x + px;
                    if (tx < 0 || tx >= target.getWidth()) continue;
                    target.setRGB(tx, ty, image.getRGB(px, py));
                }
            }
        }
    }

    private BufferedImage loadGameAsset(String path) {
        try (InputStream stream = Gdx.files.internal(path).read()) {
            BufferedImage image = ImageIO.read(stream);
            return image != null ? toArgb(image) : null;
        } catch (Exception e) {
            return null;
        }
    }

    private void applyToAtlas() {
        if (currentPath == null || canvas.getImage() == null) {
            showError("请先选择一个游戏贴图");
            return;
        }
        pack.atlasWorking.put(currentPath, canvas.getImage());
        pack.atlasDirty.add(currentPath);
        textureList.repaint();
        statusLabel.setText("已应用到图集（保存时会生成局部补丁）: " + currentPath);
    }

    private void pixelizeImage() {
        if (canvas.getImage() == null) {
            showError("请先选择一个游戏贴图");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("选择要转成像素图的图片");
        chooser.setFileFilter(new FileNameExtensionFilter("图片 (*.png, *.jpg)", "png", "jpg", "jpeg"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            BufferedImage source = ImageIO.read(chooser.getSelectedFile());
            if (source == null) {
                showError("无法读取图片");
                return;
            }
            BufferedImage current = canvas.getImage();
            BufferedImage converted = new BufferedImage(current.getWidth(), current.getHeight(),
                    BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = converted.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.drawImage(source, 0, 0, current.getWidth(), current.getHeight(), null);
            g2.dispose();
            canvas.replaceImage(converted);
            markDirty();
        } catch (Exception e) {
            showError("转换失败: " + e.getMessage());
        }
    }

    private void markDirty() {
        if (currentPath == null) {
            return;
        }
        pack.atlasWorking.put(currentPath, canvas.getImage());
        pack.atlasDirty.add(currentPath);
        textureList.repaint();
        updateStatus();
    }

    private void updateStatus() {
        if (currentPath == null || canvas.getImage() == null) {
            statusLabel.setText("未选择贴图");
            return;
        }
        Point pixel = canvas.getHoverPixel();
        int cell = canvas.getCell();
        String pixelText = pixel == null ? "-" : (pixel.x + "," + pixel.y);
        String cellText = pixel == null ? "-" : (pixel.x / cell + "," + pixel.y / cell);
        BufferedImage image = canvas.getImage();
        statusLabel.setText(currentPath
                + "    格子(" + cellText + ")"
                + "    像素(" + pixelText + ")"
                + "    " + image.getWidth() + "x" + image.getHeight()
                + (pack.atlasDirty.contains(currentPath) ? "    [已修改]" : ""));
    }

    // ------------------------------------------------------------------ helpers

    private static String normalizeEntry(String name) {
        String normalized = name.replace('\\', '/');
        while (normalized.startsWith("./")) {
            normalized = normalized.substring(2);
        }
        return normalized;
    }

    private static byte[] readBytes(InputStream input) throws IOException {
        try (InputStream in = input) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            return out.toByteArray();
        }
    }

    private static BufferedImage decodePng(byte[] bytes) {
        try (InputStream in = new ByteArrayInputStream(bytes)) {
            BufferedImage image = ImageIO.read(in);
            return image != null ? toArgb(image) : null;
        } catch (Exception e) {
            return null;
        }
    }

    private static BufferedImage toArgb(BufferedImage image) {
        if (image.getType() == BufferedImage.TYPE_INT_ARGB) {
            return image;
        }
        BufferedImage argb = new BufferedImage(image.getWidth(), image.getHeight(),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = argb.createGraphics();
        g2.drawImage(image, 0, 0, null);
        g2.dispose();
        return argb;
    }

    /**
     * 材质包图标超过 16x16 时居中裁剪，保持与游戏内列表按钮一致。
     */
    private static BufferedImage cropIcon(BufferedImage image) {
        if (image == null) {
            return null;
        }
        int width = image.getWidth();
        int height = image.getHeight();
        if (width <= 16 && height <= 16) {
            return image;
        }

        int cropWidth = Math.min(16, width);
        int cropHeight = Math.min(16, height);
        int sourceX = (width - cropWidth) / 2;
        int sourceY = (height - cropHeight) / 2;

        BufferedImage cropped = new BufferedImage(cropWidth, cropHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = cropped.createGraphics();
        g2.drawImage(image, 0, 0, cropWidth, cropHeight,
                sourceX, sourceY, sourceX + cropWidth, sourceY + cropHeight, null);
        g2.dispose();
        return cropped;
    }

    private static BufferedImage copyImage(BufferedImage image) {
        BufferedImage copy = new BufferedImage(image.getWidth(), image.getHeight(),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = copy.createGraphics();
        g2.drawImage(image, 0, 0, null);
        g2.dispose();
        return copy;
    }

    private static byte[] encodePng(BufferedImage image) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "png", out);
        return out.toByteArray();
    }

    private static Diff diff(BufferedImage a, BufferedImage b) {
        int width = Math.min(a.getWidth(), b.getWidth());
        int height = Math.min(a.getHeight(), b.getHeight());
        int minX = width;
        int minY = height;
        int maxX = -1;
        int maxY = -1;
        int pixels = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (a.getRGB(x, y) != b.getRGB(x, y)) {
                    pixels++;
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }
        if (pixels == 0) {
            return null;
        }
        Diff diff = new Diff();
        diff.pixels = pixels;
        diff.x = minX;
        diff.y = minY;
        diff.width = maxX - minX + 1;
        diff.height = maxY - minY + 1;
        return diff;
    }

    private static BufferedImage warningIconCache;
    private static boolean warningIconTried;

    private static BufferedImage warningIcon() {
        if (warningIconTried) {
            return warningIconCache;
        }
        warningIconTried = true;
        try {
            Image icon = Icons.get(Icons.WARNING);
            SmartTexture texture = icon.texture;
            Pixmap pixmap = texture.bitmap;
            if (pixmap == null) {
                return null;
            }
            RectF frame = icon.frame();
            int x = Math.round(frame.left * texture.width);
            int y = Math.round(frame.top * texture.height);
            int w = Math.max(1, Math.round(frame.width() * texture.width));
            int h = Math.max(1, Math.round(frame.height() * texture.height));

            BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            for (int py = 0; py < h; py++) {
                for (int px = 0; px < w; px++) {
                    int rgba = pixmap.getPixel(x + px, y + py);
                    int a = rgba & 0xFF;
                    int b = (rgba >>> 8) & 0xFF;
                    int g = (rgba >>> 16) & 0xFF;
                    int r = (rgba >>> 24) & 0xFF;
                    image.setRGB(px, py, (a << 24) | (r << 16) | (g << 8) | b);
                }
            }
            warningIconCache = image;
            return image;
        } catch (Throwable t) {
            warningIconCache = null;
            return null;
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "材质包编辑器", JOptionPane.ERROR_MESSAGE);
    }

    private static class PackData {
        File file;
        JsonValue manifest;
        String manifestText;
        BufferedImage icon;
        final Map<String, BufferedImage> images = new LinkedHashMap<>();
        final Map<String, byte[]> otherEntries = new LinkedHashMap<>();
        final Map<String, BufferedImage> atlasOriginal = new HashMap<>();
        final Map<String, BufferedImage> atlasWorking = new HashMap<>();
        final Set<String> atlasDirty = new HashSet<>();

        void reset() {
            file = null;
            manifest = null;
            manifestText = null;
            icon = null;
            images.clear();
            otherEntries.clear();
            atlasOriginal.clear();
            atlasWorking.clear();
            atlasDirty.clear();
        }
    }

    private static class Diff {
        int pixels;
        int x;
        int y;
        int width;
        int height;
    }

    // ------------------------------------------------------------- pixel canvas

    private interface StatusListener {
        void onStatus();
    }

    private class PixelCanvas extends JPanel {
        private BufferedImage image;
        private BufferedImage original;
        private BufferedImage shapeSnapshot;
        private int zoom = 2;
        private int cell = 16;
        private int tool = TOOL_PENCIL;
        private Color color = Color.WHITE;
        private Point hoverPixel;
        private Point dragStart;
        private boolean painting;

        private final Deque<BufferedImage> undoStack = new ArrayDeque<>();
        private final Deque<BufferedImage> redoStack = new ArrayDeque<>();
        private static final int MAX_UNDO = 8;

        private StatusListener statusListener;

        PixelCanvas() {
            setBackground(new Color(48, 48, 48));
            setOpaque(true);
            MouseAdapter mouse = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    handlePress(e);
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    handleDrag(e);
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    handleRelease(e);
                }

                @Override
                public void mouseMoved(MouseEvent e) {
                    updateHover(e);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hoverPixel = null;
                    repaint();
                    fireStatus();
                }
            };
            addMouseListener(mouse);
            addMouseMotionListener(mouse);
        }

        void setStatusListener(StatusListener listener) {
            this.statusListener = listener;
        }

        private void fireStatus() {
            if (statusListener != null) {
                statusListener.onStatus();
            }
        }

        BufferedImage getImage() {
            return image;
        }

        int getZoom() {
            return zoom;
        }

        int getCell() {
            return cell;
        }

        Color getColor() {
            return color;
        }

        Point getHoverPixel() {
            return hoverPixel;
        }

        void setImage(BufferedImage image, BufferedImage original) {
            this.image = image;
            this.original = original != null ? original : (image != null ? copyImage(image) : null);
            undoStack.clear();
            redoStack.clear();
            updatePreferredSize();
            repaint();
            fireStatus();
        }

        void setColor(Color color) {
            this.color = color;
        }

        void setCell(int cell) {
            this.cell = Math.max(1, cell);
            repaint();
        }

        void setTool(int tool) {
            this.tool = tool;
        }

        void zoomIn() {
            setZoom(zoom + 1);
        }

        void zoomOut() {
            setZoom(zoom - 1);
        }

        private void setZoom(int zoom) {
            this.zoom = Math.max(1, Math.min(32, zoom));
            updatePreferredSize();
            revalidate();
            repaint();
        }

        private void updatePreferredSize() {
            if (image == null) {
                setPreferredSize(new Dimension(100, 100));
                return;
            }
            setPreferredSize(new Dimension(image.getWidth() * zoom + 2, image.getHeight() * zoom + 2));
        }

        void resetToOriginal() {
            if (original == null) {
                return;
            }
            pushUndo();
            image = copyImage(original);
            pack.atlasWorking.put(currentPath, image);
            pack.atlasDirty.add(currentPath);
            markDirty();
            repaint();
        }

        void clearToBlank() {
            if (image == null) {
                return;
            }
            pushUndo();
            BufferedImage blank = new BufferedImage(image.getWidth(), image.getHeight(),
                    BufferedImage.TYPE_INT_ARGB);
            image = blank;
            pack.atlasWorking.put(currentPath, image);
            pack.atlasDirty.add(currentPath);
            markDirty();
            repaint();
        }

        void replaceImage(BufferedImage replacement) {
            if (image == null) {
                return;
            }
            pushUndo();
            image = replacement;
            pack.atlasWorking.put(currentPath, image);
            pack.atlasDirty.add(currentPath);
            markDirty();
            repaint();
        }

        void undo() {
            if (undoStack.isEmpty()) {
                return;
            }
            redoStack.push(copyImage(image));
            image = undoStack.pop();
            pack.atlasWorking.put(currentPath, image);
            pack.atlasDirty.add(currentPath);
            markDirty();
            repaint();
        }

        void redo() {
            if (redoStack.isEmpty()) {
                return;
            }
            undoStack.push(copyImage(image));
            image = redoStack.pop();
            pack.atlasWorking.put(currentPath, image);
            pack.atlasDirty.add(currentPath);
            markDirty();
            repaint();
        }

        private void pushUndo() {
            if (image == null) {
                return;
            }
            undoStack.push(copyImage(image));
            while (undoStack.size() > MAX_UNDO) {
                undoStack.removeLast();
            }
            redoStack.clear();
        }

        private Point toPixel(MouseEvent e) {
            if (image == null) {
                return null;
            }
            int x = e.getX() / zoom;
            int y = e.getY() / zoom;
            if (x < 0 || y < 0 || x >= image.getWidth() || y >= image.getHeight()) {
                return null;
            }
            return new Point(x, y);
        }

        private void updateHover(MouseEvent e) {
            Point pixel = toPixel(e);
            if (pixel == null ? hoverPixel != null : !pixel.equals(hoverPixel)) {
                hoverPixel = pixel;
                repaint();
                fireStatus();
            }
        }

        private void handlePress(MouseEvent e) {
            if (image == null || e.getButton() != MouseEvent.BUTTON1) {
                return;
            }
            Point pixel = toPixel(e);
            if (pixel == null) {
                return;
            }
            if (tool == TOOL_PICK) {
                int argb = image.getRGB(pixel.x, pixel.y);
                if ((argb >>> 24) != 0) {
                    setColor(new Color(argb, true));
                }
                return;
            }

            pushUndo();
            painting = true;
            dragStart = pixel;
            shapeSnapshot = copyImage(image);

            switch (tool) {
                case TOOL_PENCIL:
                    image.setRGB(pixel.x, pixel.y, color.getRGB());
                    repaint();
                    markDirty();
                    break;
                case TOOL_ERASER:
                    image.setRGB(pixel.x, pixel.y, 0);
                    repaint();
                    markDirty();
                    break;
                case TOOL_FILL:
                    floodFill(image, pixel.x, pixel.y, color.getRGB());
                    repaint();
                    markDirty();
                    break;
                default:
                    break;
            }
            if (tool == TOOL_LINE || tool == TOOL_RECT) {
                repaint();
            }
        }

        private void handleDrag(MouseEvent e) {
            if (!painting || image == null) {
                return;
            }
            Point pixel = toPixel(e);
            if (pixel == null) {
                return;
            }
            switch (tool) {
                case TOOL_PENCIL:
                    drawLine(image, dragStart.x, dragStart.y, pixel.x, pixel.y, color.getRGB());
                    dragStart = pixel;
                    repaint();
                    markDirty();
                    break;
                case TOOL_ERASER:
                    drawLine(image, dragStart.x, dragStart.y, pixel.x, pixel.y, 0);
                    dragStart = pixel;
                    repaint();
                    markDirty();
                    break;
                case TOOL_LINE:
                case TOOL_RECT:
                    image = copyImage(shapeSnapshot);
                    if (tool == TOOL_LINE) {
                        drawLine(image, dragStart.x, dragStart.y, pixel.x, pixel.y, color.getRGB());
                    } else {
                        drawRect(image, dragStart.x, dragStart.y, pixel.x, pixel.y, color.getRGB());
                    }
                    repaint();
                    break;
                default:
                    break;
            }
        }

        private void handleRelease(MouseEvent e) {
            if (!painting) {
                return;
            }
            if ((tool == TOOL_LINE || tool == TOOL_RECT) && image != null) {
                markDirty();
            }
            painting = false;
            shapeSnapshot = null;
            dragStart = null;
            pack.atlasWorking.put(currentPath, image);
            pack.atlasDirty.add(currentPath);
            textureList.repaint();
            fireStatus();
        }

        private void floodFill(BufferedImage target, int x, int y, int replacement) {
            int targetColor = target.getRGB(x, y);
            if (targetColor == replacement) {
                return;
            }
            int width = target.getWidth();
            int height = target.getHeight();
            Deque<Point> stack = new ArrayDeque<>();
            stack.push(new Point(x, y));
            while (!stack.isEmpty()) {
                Point p = stack.pop();
                if (p.x < 0 || p.y < 0 || p.x >= width || p.y >= height) {
                    continue;
                }
                if (target.getRGB(p.x, p.y) != targetColor) {
                    continue;
                }
                target.setRGB(p.x, p.y, replacement);
                stack.push(new Point(p.x + 1, p.y));
                stack.push(new Point(p.x - 1, p.y));
                stack.push(new Point(p.x, p.y + 1));
                stack.push(new Point(p.x, p.y - 1));
            }
        }

        private void drawLine(BufferedImage target, int x0, int y0, int x1, int y1, int color) {
            int dx = Math.abs(x1 - x0);
            int dy = Math.abs(y1 - y0);
            int sx = x0 < x1 ? 1 : -1;
            int sy = y0 < y1 ? 1 : -1;
            int err = dx - dy;
            while (true) {
                if (x0 >= 0 && y0 >= 0 && x0 < target.getWidth() && y0 < target.getHeight()) {
                    target.setRGB(x0, y0, color);
                }
                if (x0 == x1 && y0 == y1) {
                    break;
                }
                int e2 = 2 * err;
                if (e2 > -dy) {
                    err -= dy;
                    x0 += sx;
                }
                if (e2 < dx) {
                    err += dx;
                    y0 += sy;
                }
            }
        }

        private void drawRect(BufferedImage target, int x0, int y0, int x1, int y1, int color) {
            int left = Math.min(x0, x1);
            int right = Math.max(x0, x1);
            int top = Math.min(y0, y1);
            int bottom = Math.max(y0, y1);
            drawLine(target, left, top, right, top, color);
            drawLine(target, left, bottom, right, bottom, color);
            drawLine(target, left, top, left, bottom, color);
            drawLine(target, right, top, right, bottom, color);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            if (image == null) {
                g2.setColor(Color.LIGHT_GRAY);
                g2.drawString("从左侧选择一张游戏贴图", 20, 30);
                g2.dispose();
                return;
            }

            int width = image.getWidth() * zoom;
            int height = image.getHeight() * zoom;

            drawCheckerboard(g2, width, height);

            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.drawImage(image, 0, 0, width, height, null);

            if (cell * zoom >= 6) {
                g2.setColor(new Color(80, 80, 80, 180));
                for (int x = cell; x < image.getWidth(); x += cell) {
                    g2.drawLine(x * zoom, 0, x * zoom, height);
                }
                for (int y = cell; y < image.getHeight(); y += cell) {
                    g2.drawLine(0, y * zoom, width, y * zoom);
                }
            }

            if (zoom >= 6) {
                g2.setColor(new Color(120, 120, 120, 80));
                for (int x = 1; x < image.getWidth(); x++) {
                    g2.drawLine(x * zoom, 0, x * zoom, height);
                }
                for (int y = 1; y < image.getHeight(); y++) {
                    g2.drawLine(0, y * zoom, width, y * zoom);
                }
            }

            if (hoverPixel != null) {
                g2.setColor(new Color(255, 220, 0, 220));
                g2.drawRect(hoverPixel.x * zoom, hoverPixel.y * zoom, zoom - 1, zoom - 1);
                int cellX = hoverPixel.x / cell * cell;
                int cellY = hoverPixel.y / cell * cell;
                g2.setColor(new Color(255, 220, 0, 120));
                g2.drawRect(cellX * zoom, cellY * zoom, cell * zoom - 1, cell * zoom - 1);
            }

            g2.dispose();
        }

        private void drawCheckerboard(Graphics2D g2, int width, int height) {
            int square = 8;
            java.awt.Rectangle clip = g2.getClipBounds();
            int startX = 0;
            int startY = 0;
            int endX = width;
            int endY = height;
            if (clip != null) {
                startX = Math.max(0, (clip.x / square) * square);
                startY = Math.max(0, (clip.y / square) * square);
                endX = Math.min(width, clip.x + clip.width);
                endY = Math.min(height, clip.y + clip.height);
            }
            for (int y = startY; y < endY; y += square) {
                for (int x = startX; x < endX; x += square) {
                    g2.setColor(((x / square + y / square) % 2 == 0)
                            ? new Color(70, 70, 70) : new Color(90, 90, 90));
                    g2.fillRect(x, y, Math.min(square, width - x), Math.min(square, height - y));
                }
            }
        }
    }

    // --------------------------------------------------------------- reference

    private class ReferencePanel extends JPanel {
        private BufferedImage image;
        private final JLabel label = new JLabel("参考图（游戏原图）");

        ReferencePanel() {
            setLayout(new BorderLayout());
            setBackground(new Color(40, 40, 40));
            label.setForeground(Color.LIGHT_GRAY);
            add(label, BorderLayout.NORTH);
            setPreferredSize(new Dimension(250, 220));
        }

        void setImage(BufferedImage image) {
            this.image = image;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (image == null) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            int availableW = Math.max(1, getWidth() - 8);
            int availableH = Math.max(1, getHeight() - label.getHeight() - 8);
            float scale = Math.min(availableW / (float) image.getWidth(),
                    availableH / (float) image.getHeight());
            scale = Math.max(0.05f, scale);
            int drawW = Math.max(1, Math.round(image.getWidth() * scale));
            int drawH = Math.max(1, Math.round(image.getHeight() * scale));
            int drawX = (getWidth() - drawW) / 2;
            int drawY = label.getHeight() + (availableH - drawH) / 2 + 4;

            for (int y = drawY; y < drawY + drawH; y += 8) {
                for (int x = drawX; x < drawX + drawW; x += 8) {
                    g2.setColor(((x / 8 + y / 8) % 2 == 0)
                            ? new Color(60, 60, 60) : new Color(80, 80, 80));
                    g2.fillRect(x, y, Math.min(8, drawX + drawW - x), Math.min(8, drawY + drawH - y));
                }
            }

            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.drawImage(image, drawX, drawY, drawW, drawH, null);
            g2.dispose();
        }
    }
}
