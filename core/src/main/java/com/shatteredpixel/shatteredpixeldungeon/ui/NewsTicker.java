package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.services.news.News;
import com.shatteredpixel.shatteredpixeldungeon.services.news.NewsArticle;
import com.watabou.noosa.Game;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

/**
 * GameScene 中的实时轮播新闻条。
 *
 * 在场景存续期间持续调用 News.checkForRunNews() 检测 news.xml 中 runNews=true 的新闻，
 * 新出现的新闻会自动进入轮播，显示在屏幕高度四分之一处，从右向左完整滚动一次。
 * 每条新闻只展示一次，标识存在设置中，跨场景、跨重启都会记住。
 */
public class NewsTicker extends Component {

	private static final float SCROLL_SPEED = 40f;   // 逻辑像素/秒
	private static final float CHECK_INTERVAL = 1f;  // 本地每秒尝试一次；实际请求频率由 News 内部节流（15 秒）
	private static final float POSITION_Y = 0.25f;   // 滚动条中心所在的屏幕高度比例
	private static final int TEXT_SIZE = 7;
	private static final int MAX_SEEN = 200;         // 最多记住多少条已展示新闻

	private final ArrayList<NewsArticle> queue = new ArrayList<>();
	private NewsArticle current;
	private float barTop;
	private float barHeight;
	private float checkTimer = CHECK_INTERVAL; // 第一帧立即检测一次
	private int syncedVersion = -1;

	private NinePatch bar;
	private RenderedTextBlock label;

	@Override
	protected void createChildren() {
		super.createChildren();

		bar = Chrome.get(Chrome.Type.TOAST_TR);
		bar.visible = false;
		add(bar);

		label = PixelScene.renderTextBlock(TEXT_SIZE);
		// 新闻文本按纯文本显示，不解析 _ { } 等颜色标记
		label.disableHighlightTags();
		label.hardlight(Window.WHITE);
		label.visible = false;
		add(label);
	}

	@Override
	public void update() {
		super.update();
		if (camera == null) return;

		if (!SPDSettings.news()) {
			hide();
			queue.clear();
			return;
		}

		checkTimer += Game.elapsed;
		if (checkTimer >= CHECK_INTERVAL) {
			checkTimer = 0f;
			News.checkForRunNews();
		}

		int version = News.runNewsVersion();
		if (version != syncedVersion) {
			syncedVersion = version;
			syncLatest();
		}

		if (current == null) {
			if (queue.isEmpty()) return;
			startNext();
			if (current == null) return;
		}

		// RenderedTextBlock 在自己的 layout() 里按组件位置重排文字，
		// 必须用 setPos 触发重排，直接改 x 会导致文字和背景条错位、不跟随滚动
		label.setPos(label.x - SCROLL_SPEED * Game.elapsed, label.y);
		if (label.x + label.width() < 0f) {
			startNext();
		}
	}

	/**
	 * 用最新的 runNews 列表重建待播放队列。
	 * 已经开始滚动的条目在开始时就会记为已展示，因此不会被重复加入；
	 * 被服务器撤销的未播放条目也会从队列中移除。
	 */
	private void syncLatest() {
		ArrayList<NewsArticle> latest = News.runNewsArticles();
		queue.clear();
		if (latest == null) return;
		for (NewsArticle article : latest) {
			if (article == null) continue;
			if (isSeen(tokenOf(article))) continue;
			if (cleanText(article.title).isEmpty() && cleanText(article.summary).isEmpty()) continue;
			queue.add(article);
		}
	}

	private void startNext() {
		current = null;
		while (!queue.isEmpty()) {
			NewsArticle next = queue.remove(0);
			String token = tokenOf(next);
			if (isSeen(token)) continue;

			// 标题和描述一起滚动，避免只看到标题
			String title = cleanText(next.title);
			String summary = cleanText(next.summary);
			String text;
			if (!title.isEmpty() && !summary.isEmpty()) {
				text = title + "：" + summary;
			} else if (!title.isEmpty()) {
				text = title;
			} else {
				text = summary;
			}
			if (text.isEmpty()) continue;

			// 开始滚动即记为已展示，避免重进场景时再次出现
			markSeen(token);
			current = next;
			show(text);
			return;
		}
		hide();
	}

	private void hide() {
		current = null;
		bar.visible = false;
		label.visible = false;
	}

	private void show(String text) {
		label.text(text);

		float screenW = camera.width;
		float screenH = camera.height;
		barHeight = label.height() + 6f;
		barTop = PixelScene.align(screenH * POSITION_Y - barHeight / 2f);

		bar.x = 0f;
		bar.y = barTop;
		bar.size(screenW, barHeight);
		bar.visible = true;

		label.setPos(screenW, PixelScene.align(barTop + (barHeight - label.height()) / 2f));
		label.visible = true;
	}

	private static String cleanText(String value) {
		if (value == null) return "";
		return value.replaceAll("[\\s\\u00A0\\u3000]+", " ").trim();
	}

	// 用发布日期 + 标题/摘要哈希作为这条新闻的唯一标识
	private static String tokenOf(NewsArticle article) {
		long time = article.date != null ? article.date.getTime() : 0L;
		String content = (article.title == null ? "" : article.title) + "\n"
				+ (article.summary == null ? "" : article.summary);
		return time + "-" + Integer.toHexString(content.hashCode());
	}

	private static boolean isSeen(String token) {
		return seenTokens().contains(token);
	}

	private static ArrayList<String> seenTokens() {
		ArrayList<String> seen = new ArrayList<>();
		String raw = SPDSettings.newsTickerSeen();
		if (raw != null && !raw.isEmpty()) {
			for (String token : raw.split(",")) {
				token = token.trim();
				if (!token.isEmpty()) seen.add(token);
			}
		}
		return seen;
	}

	private static void markSeen(String token) {
		ArrayList<String> seen = seenTokens();
		if (seen.contains(token)) return;
		seen.add(token);
		while (seen.size() > MAX_SEEN) seen.remove(0);

		StringBuilder joined = new StringBuilder();
		for (String item : seen) {
			if (joined.length() > 0) joined.append(',');
			joined.append(item);
		}
		SPDSettings.newsTickerSeen(joined.toString());
	}
}
