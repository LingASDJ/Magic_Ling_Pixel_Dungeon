package com.shatteredpixel.shatteredpixeldungeon.multiplayer;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Difficulty;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;

import java.util.ArrayList;
import java.util.List;

/**
 * 世界详情弹窗：存档、难度（正式调查/直面灾厄）、挑战、DLC/娱乐模式、
 * 自定义种子和种子码。
 */
public class WndWorldDetails extends WndTitledMessage {

    public WndWorldDetails(Mp.WorldInfo info) {
        super(Icons.get(Icons.INFO),
                Messages.get(WndWorldDetails.class, "title"),
                buildText(info));
    }

    private static String buildText(Mp.WorldInfo info) {
        if (info == null || !info.selected || info.seed == Long.MIN_VALUE) {
            return Messages.get(WndWorldDetails.class, "none");
        }
        StringBuilder sb = new StringBuilder();
        String saveText;
        if (info.isNew) {
            saveText = Messages.get(WndWorldDetails.class, "save_new");
        } else {
            saveText = Messages.get(WndWorldDetails.class, "save_existing",
                    info.slot, info.depth, heroClassTitle(info.hostClass));
        }
        sb.append(Messages.get(WndWorldDetails.class, "save", saveText)).append('\n');

        List<String> modes = new ArrayList<>();
        if (info.dlcs != null && info.dlcs.conducts != null) {
            for (com.shatteredpixel.shatteredpixeldungeon.Conducts.Conduct c
                    : info.dlcs.conducts) {
                if (c != null) modes.add(c.toString());
            }
        }
        if (modes.isEmpty()) {
            modes.add(Messages.get(com.shatteredpixel.shatteredpixeldungeon.Conducts.class,
                    "NORMAL"));
        }
        sb.append(Messages.get(WndWorldDetails.class, "mode",
                join(modes))).append('\n');

        List<String> diffs = new ArrayList<>();
        if (info.difficulty != null && info.difficulty.difficultyConducts != null) {
            for (Difficulty.DifficultyConduct d : info.difficulty.difficultyConducts) {
                if (d != null) diffs.add(d.toString());
            }
        }
        if (diffs.isEmpty()) diffs.add(Messages.get(Difficulty.class, "NORMAL"));
        sb.append(Messages.get(WndWorldDetails.class, "difficulty",
                join(diffs))).append('\n');

        List<String> challenges = new ArrayList<>();
        for (int i = 0; i < Challenges.MASKS.length && i < Challenges.NAME_IDS.length; i++) {
            if ((info.challenges & Challenges.MASKS[i]) != 0) {
                challenges.add(Messages.get(Challenges.class, Challenges.NAME_IDS[i]));
            }
        }
        sb.append(Messages.get(WndWorldDetails.class, "challenges",
                challenges.isEmpty()
                        ? Messages.get(WndWorldDetails.class, "none_value")
                        : join(challenges))).append('\n');

        if (info.customSeed != null && !info.customSeed.trim().isEmpty()) {
            sb.append(Messages.get(WndWorldDetails.class, "custom_seed",
                    info.customSeed.trim())).append('\n');
        }
        String seed;
        try {
            seed = DungeonSeed.convertToCode(info.seed);
        } catch (IllegalArgumentException e) {
            seed = String.valueOf(info.seed);
        }
        sb.append(Messages.get(WndWorldDetails.class, "seed", seed));
        return sb.toString();
    }

    private static String heroClassTitle(com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass cls) {
        return cls == null ? Messages.get(MpRoomScene.class, "no_hero")
                : Messages.titleCase(cls.title());
    }

    private static String join(List<String> values) {
        StringBuilder sb = new StringBuilder();
        for (String value : values) {
            if (value == null || value.isEmpty()) continue;
            if (sb.length() > 0) sb.append(Messages.get(WndWorldDetails.class, "sep"));
            sb.append(value);
        }
        return sb.toString();
    }
}
