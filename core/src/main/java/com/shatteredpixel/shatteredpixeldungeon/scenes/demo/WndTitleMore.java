package com.shatteredpixel.shatteredpixeldungeon.scenes.demo;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.AboutSelectScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.BackupSaveScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.ChangesScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CrashReportScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.NewsScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.SeedFinderScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TexturePackScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.ThanksScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndSettings;

/**
 * 标题界面的「更多」弹窗。
 *
 * <p>把以前铺满屏幕的次要入口（设置、材质包、新闻、查种、致谢、改动、关于、
 * 存档、错误日志）收进一个窗口，让标题界面只留下最常用的几个按钮。</p>
 */
public class WndTitleMore extends WndOptions {

	public WndTitleMore() {
		super(Messages.get(TitleScene.class, "more"), "",
				Messages.get(TitleScene.class, "settings"),
				Messages.get(TitleScene.class, "texture"),
				Messages.get(TitleScene.class, "news2"),
				Messages.get(TitleScene.class, "seed"),
				Messages.get(TitleScene.class, "support"),
				Messages.get(TitleScene.class, "changes"),
				Messages.get(TitleScene.class, "about"),
				Messages.get(TitleScene.class, "saves"),
				Messages.get(TitleScene.class, "errors"));
	}

	@Override
	protected void onSelect(int index) {
		switch (index) {
			case 0:
				ShatteredPixelDungeon.scene().add(new WndSettings());
				break;
			case 1:
				ShatteredPixelDungeon.switchNoFade(TexturePackScene.class);
				break;
			case 2:
				ShatteredPixelDungeon.switchNoFade(NewsScene.class);
				break;
			case 3:
				ShatteredPixelDungeon.switchNoFade(SeedFinderScene.class);
				break;
			case 4:
				ShatteredPixelDungeon.switchNoFade(ThanksScene.class);
				break;
			case 5:
				ShatteredPixelDungeon.switchNoFade(ChangesScene.class);
				break;
			case 6:
				ShatteredPixelDungeon.switchNoFade(AboutSelectScene.class);
				break;
			case 7:
				ShatteredPixelDungeon.switchNoFade(BackupSaveScene.class);
				break;
			case 8:
				ShatteredPixelDungeon.switchNoFade(CrashReportScene.class);
				break;
		}
	}
}
