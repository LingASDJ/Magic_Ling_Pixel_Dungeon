/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2024 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.services.news;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

public class News {

	public static NewsService service;

	public static boolean supportsNews(){
		return service != null;
	}

	private static Date lastCheck = null;
	private static final long CHECK_DELAY = 1000*60*60; //1 hour

	public static void checkForNews(){
		if (!supportsNews()) return;
		if (lastCheck != null && (new Date().getTime() - lastCheck.getTime()) < CHECK_DELAY) return;

		boolean useHTTPS = true;
		if (Gdx.app.getType() == Application.ApplicationType.Android && Gdx.app.getVersion() < 20){
			useHTTPS = false; //android versions below 5.0 don't support TLSv1.2 by default
		}
		service.checkForArticles(!SPDSettings.WiFi(), useHTTPS, new NewsService.NewsResultCallback() {
			@Override
			public void onArticlesFound(ArrayList<NewsArticle> articles) {
				lastCheck = new Date();
				//runNews 新闻只用于 GameScene 轮播，不进入新闻卡片列表
				ArrayList<NewsArticle> cards = new ArrayList<>();
				ArrayList<NewsArticle> tickers = new ArrayList<>();
				for (NewsArticle article : articles) {
					if (article == null) continue;
					if (article.runNews) {
						tickers.add(article);
					} else {
						cards.add(article);
					}
				}
				News.articles = cards;
				synchronized (News.class) {
					News.runNewsArticles = tickers;
					News.runNewsVersion++;
				}
			}

			@Override
			public void onConnectionFailed() {
				lastCheck = null;
				News.articles = null;
			}
		});

	}

	private static long runNewsLastCheck = 0;
	private static boolean runNewsChecking = false;
	private static final long RUN_NEWS_CHECK_DELAY = 1000 * 15; //15 seconds

	/**
	 * 轮播新闻的实时检测：独立于普通新闻的 1 小时缓存，每 15 秒最多请求一次。
	 * 成功时只更新 runNewsArticles，不影响新闻卡片列表；失败时保留上次的数据。
	 */
	public static void checkForRunNews(){
		if (!supportsNews() || !SPDSettings.news()) return;
		long now = System.currentTimeMillis();
		synchronized (News.class) {
			if (runNewsChecking) return;
			if (runNewsLastCheck != 0 && now - runNewsLastCheck < RUN_NEWS_CHECK_DELAY) return;
			runNewsChecking = true;
			runNewsLastCheck = now;
		}

		boolean useHTTPS = true;
		if (Gdx.app.getType() == Application.ApplicationType.Android && Gdx.app.getVersion() < 20){
			useHTTPS = false; //android versions below 5.0 don't support TLSv1.2 by default
		}
		service.checkForArticles(!SPDSettings.WiFi(), useHTTPS, new NewsService.NewsResultCallback() {
			@Override
			public void onArticlesFound(ArrayList<NewsArticle> articles) {
				ArrayList<NewsArticle> tickers = new ArrayList<>();
				for (NewsArticle article : articles) {
					if (article != null && article.runNews) {
						tickers.add(article);
					}
				}
				synchronized (News.class) {
					runNewsArticles = tickers;
					runNewsVersion++;
					runNewsChecking = false;
				}
			}

			@Override
			public void onConnectionFailed() {
				synchronized (News.class) {
					runNewsChecking = false;
				}
			}
		});
	}

	private static ArrayList<NewsArticle> articles;
	private static ArrayList<NewsArticle> runNewsArticles;
	private static int runNewsVersion = 0;

	public static synchronized boolean articlesAvailable(){
		return articles != null && !articles.isEmpty();
	}

	public static synchronized ArrayList<NewsArticle> articles(){
		return new ArrayList<>(articles);
	}

	/** runNews=true 的新闻只用于 GameScene 轮播；null 表示尚未加载或加载失败。 */
	public static synchronized ArrayList<NewsArticle> runNewsArticles(){
		return runNewsArticles == null ? null : new ArrayList<>(runNewsArticles);
	}

	/** 每次 runNews 列表变化时递增，供轮播组件判断是否需要重新同步。 */
	public static synchronized int runNewsVersion(){
		return runNewsVersion;
	}

	public static synchronized int unreadArticles(Date lastRead) {
		int unread = 0;
		if (articles != null) {
			for (NewsArticle article : articles) {
				if (article.date.after(lastRead)) unread++;
			}
		}
		return unread;
	}

	public static synchronized void clearArticles(){
		articles = null;
		runNewsArticles = null;
		runNewsVersion++;
		lastCheck = null;
	}

	public static Image parseArticleIcon(NewsArticle article, boolean showNewsIconForLargeIcons){
		try {
			//recognized formats are:
			//"ICON: <name of enum constant in Icons.java>"
			if (article.icon.startsWith("ICON: ")){
				return Icons.get(Icons.valueOf(article.icon.replace("ICON: ", "")));
				//"ITEM: <integer constant corresponding to values in ItemSpriteSheet.java>"
			} else if (article.icon.startsWith("ITEM: ")){
				return new ItemSprite(Integer.parseInt(article.icon.replace("ITEM: ", "")));
				//"<asset filename>, <tx left>, <tx top>, <width>, <height>"
			} else {
				String[] split = article.icon.split(", ");
				int width = Integer.parseInt(split[3]);
				int height = Integer.parseInt(split[4]);

				if (showNewsIconForLargeIcons && (width > 32 || height > 32)) {
					return Icons.get(Icons.NEWS);
				}

				return new Image(split[0], Integer.parseInt(split[1]), Integer.parseInt(split[2]), width, height);
			}

			//if we run into any formatting errors (or icon is null), default to the news icon
		} catch (Exception e){
			if (article.icon != null) ShatteredPixelDungeon.reportException(e);
			return Icons.get(Icons.NEWS);
		}
	}


	public static String parseArticleDate(NewsArticle article){
		Calendar cal = GregorianCalendar.getInstance();
		cal.setTime(article.date);
		return cal.get(Calendar.YEAR)
				+ "-" + String.format("%02d", cal.get(Calendar.MONTH)+1)
				+ "-" + String.format("%02d", cal.get(Calendar.DAY_OF_MONTH));
	}

}
