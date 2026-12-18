package com.shatteredpixel.shatteredpixeldungeon.custom.utils.plot;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.tomb.NimbleThiefNPC;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndDialog;
import com.watabou.noosa.Image;

/**
 * 玩家目击古墓当铺四柱激光防御后，飞贼的简短台词。
 * 这段台词只包含一页，点击后关闭。
 */
public class NimbleThiefDefensePlot extends Plot {

    private static final int maxprocess = 1;

    {
        process = 1;
    }

    @Override
    protected String getPlotName() {
        return SEWER_NAME;
    }

    @Override
    public void reachProcess(WndDialog wndDialog) {
        diagulewindow = wndDialog;
        if (process <= maxprocess) {
            process = maxprocess + 1;
            showLine();
        }
    }

    @Override
    public void process() {
        if (diagulewindow != null) {
            diagulewindow.update();
            process++;
        }
    }

    @Override
    public void initial(WndDialog wndDialog) {
        diagulewindow = wndDialog;
        process = maxprocess + 1;
        showLine();
    }

    @Override
    public boolean end() {
        return process > maxprocess;
    }

    @Override
    public void skip() {
        if (diagulewindow != null) {
            diagulewindow.skipWait();
        }
    }

    private void showLine() {
        diagulewindow.hideAll();
        diagulewindow.setMainAvatar(new Image(Assets.Splashes.NIMBLE_THIEF));
        diagulewindow.setLeftName(Messages.get(NimbleThiefNPC.class, "name"));
        diagulewindow.changeText(Messages.get(NimbleThiefDefensePlot.class, "message1"));
    }
}
