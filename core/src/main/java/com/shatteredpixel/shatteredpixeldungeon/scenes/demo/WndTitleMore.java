package com.shatteredpixel.shatteredpixeldungeon.scenes.demo;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.BackupSaveScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CrashReportScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

/**
 * 标题界面的「更多」弹窗。
 *
 * <p>主要入口已经铺在标题界面的按钮行上，这里只保留少量不常用的功能，
 * 避免弹窗过长、也避免玩家在「更多」里翻找常用入口。</p>
 */
public class WndTitleMore extends WndOptions {

	public WndTitleMore() {
		super(Messages.get(TitleScene.class, "more"), "",
				Messages.get(TitleScene.class, "saves"),
				Messages.get(TitleScene.class, "errors"));
	}

	@Override
	protected void onSelect(int index) {
		switch (index) {
			case 0:
				ShatteredPixelDungeon.switchNoFade(BackupSaveScene.class);
				break;
			case 1:
				ShatteredPixelDungeon.switchNoFade(CrashReportScene.class);
				break;
		}
	}
}
