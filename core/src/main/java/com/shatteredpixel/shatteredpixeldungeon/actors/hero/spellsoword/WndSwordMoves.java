package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

/**
 * 奥法剑圣的剑招选择窗口（剑招太多，ActionIndicator 单按钮放不下）。
 */
public class WndSwordMoves extends Window {

    private static final int WIDTH = 132;
    private static final int BTN_HEIGHT = 17;
    private static final int GAP = 2;

    public WndSwordMoves(MagicPower mp) {
        this();
    }

    public WndSwordMoves() {
        super();

        final Hero hero = Dungeon.hero;
        final MagicPower mp = hero.buff(MagicPower.class);
        final SwordCooldowns cds = hero.buff(SwordCooldowns.class);
        final SwordWill will = hero.buff(SwordWill.class);

        int count = 6;
        resize(WIDTH, count * BTN_HEIGHT + (count + 1) * GAP + 2);

        for (int i = 0; i < 5; i++) {
            final int idx = i;
            RedButton b = new RedButton(label(hero, mp, cds, idx), 7) {
                @Override
                protected void onClick() {
                    hide();
                    SwordMoves.use(hero, idx);
                }
            };
            int cd = cds == null ? 0 : cds.get(idx);
            int cost = SwordMoves.manaCost(idx);
            b.enable(cd <= 0 && mp != null && (mp.getMagic() >= cost
                    || (idx == SwordMoves.MIO && SwordMoves.isUltimate(hero))));
            b.setRect(GAP, GAP + idx * (BTN_HEIGHT + GAP), WIDTH - 2 * GAP, BTN_HEIGHT);
            add(b);
        }

        final int idx = SwordMoves.ULTIMATE;
        RedButton ult = new RedButton(ultimateLabel(hero, will, cds), 7) {
            @Override
            protected void onClick() {
                hide();
                SwordMoves.use(hero, idx);
            }
        };
        boolean ready = will != null && will.getWill() >= will.maxWill()
                && hero.buff(ArcaneSwordSaintUltimate.class) == null;
        ult.enable(ready);
        ult.setRect(GAP, GAP + 5 * (BTN_HEIGHT + GAP), WIDTH - 2 * GAP, BTN_HEIGHT);
        add(ult);
    }

    private static String label(Hero hero, MagicPower mp, SwordCooldowns cds, int idx) {
        String name = Messages.get(SwordMoves.class, "name_" + idx);
        int cd = cds == null ? 0 : cds.get(idx);
        if (cd > 0) {
            return name + Messages.get(SwordMoves.class, "btn_cooling", cd);
        }
        int cost = SwordMoves.manaCost(idx);
        if (cost <= 0) {
            return name + Messages.get(SwordMoves.class, "btn_free");
        }
        return name + Messages.get(SwordMoves.class, "btn_cost", cost);
    }

    private static String ultimateLabel(Hero hero, SwordWill will, SwordCooldowns cds) {
        String name = Messages.get(SwordMoves.class, "name_5");
        if (hero.buff(ArcaneSwordSaintUltimate.class) != null) {
            return name + Messages.get(SwordMoves.class, "btn_active");
        }
        int cd = cds == null ? 0 : cds.get(SwordMoves.ULTIMATE);
        if (cd > 0) {
            return name + Messages.get(SwordMoves.class, "btn_cooling", cd);
        }
        int cur = will == null ? 0 : (int) will.getWill();
        int max = will == null ? 10 : will.maxWill();
        return name + Messages.get(SwordMoves.class, "btn_will", cur, max);
    }

    @Override
    public void onBackPressed() {
        hide();
    }
}
