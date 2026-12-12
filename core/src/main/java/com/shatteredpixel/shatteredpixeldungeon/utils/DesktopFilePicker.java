package com.shatteredpixel.shatteredpixeldungeon.utils;

import com.badlogic.gdx.Gdx;

import java.awt.Dimension;
import java.awt.Frame;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * 桌面端文件选择器。
 *
 * 之前每次点击都在新线程里直接 new JFileChooser + showOpenDialog，Swing 不是在 EDT 上创建的，
 * 第一次能弹出来，第二次开始经常弹不出来（或弹到游戏窗口后面）。
 * 这里统一放到 EDT 上，并用一个置顶的 JDialog 承载选择器，保证每次点击都能正常显示。
 */
public final class DesktopFilePicker {

    private DesktopFilePicker() {}

    /**
     * 打开文件选择框。回调在主渲染线程执行，取消时回调收到空列表。
     *
     * @param title       对话框标题
     * @param multiSelect 是否多选
     * @param filterLabel 过滤器描述，例如 "PNG (*.png)"
     * @param extensions  允许的扩展名，例如 new String[]{"png"}
     * @param callback    选择结果回调（渲染线程）
     */
    public static void chooseFiles(final String title, final boolean multiSelect,
                                   final String filterLabel, final String[] extensions,
                                   final Consumer<List<File>> callback) {
        SwingUtilities.invokeLater(() -> {
            final List<File> result = new ArrayList<>();
            try {
                final JFileChooser chooser = new JFileChooser();
                chooser.setDialogTitle(title);
                chooser.setMultiSelectionEnabled(multiSelect);
                chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
                chooser.setAcceptAllFileFilterUsed(false);
                chooser.setFileFilter(new FileNameExtensionFilter(filterLabel, extensions));
                chooser.setPreferredSize(new Dimension(800, 600));

                File home = new File(System.getProperty("user.home", "."));
                if (home.isDirectory()) {
                    chooser.setCurrentDirectory(home);
                }

                final JDialog dialog = new JDialog((Frame) null, title, true);
                dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
                dialog.setAlwaysOnTop(true);
                dialog.setContentPane(chooser);
                dialog.setPreferredSize(new Dimension(800, 600));
                dialog.pack();
                dialog.setLocationRelativeTo(null);

                final boolean[] approved = {false};
                ActionListener listener = event -> {
                    String command = event.getActionCommand();
                    if (JFileChooser.APPROVE_SELECTION.equals(command)) {
                        approved[0] = true;
                        dialog.dispose();
                    } else if (JFileChooser.CANCEL_SELECTION.equals(command)) {
                        dialog.dispose();
                    }
                };
                chooser.addActionListener(listener);

                SwingUtilities.invokeLater(dialog::toFront);
                try {
                    dialog.setVisible(true);
                } finally {
                    chooser.removeActionListener(listener);
                }

                if (approved[0]) {
                    if (multiSelect) {
                        File[] selected = chooser.getSelectedFiles();
                        if (selected != null) {
                            Collections.addAll(result, selected);
                        }
                    } else if (chooser.getSelectedFile() != null) {
                        result.add(chooser.getSelectedFile());
                    }
                }
            } catch (Throwable t) {
                Gdx.app.error("DesktopFilePicker", "failed to open file chooser", t);
                result.clear();
            }

            final List<File> files = result;
            Gdx.app.postRunnable(() -> callback.accept(files));
        });
    }
}
