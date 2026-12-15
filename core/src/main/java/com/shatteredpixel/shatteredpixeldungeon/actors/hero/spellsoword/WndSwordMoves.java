package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

/**
 * 奥法剑圣的剑招选择窗口（剑招太多，ActionIndicator 单按钮放不下）。
 */
public class WndSwordMoves extends Window {

    private static final int WIDTH_P = 120;
    private static final int WIDTH_L = 160;
    private static final int MARGIN = 2;

    public WndSwordMoves(MagicPower mp) {
        this();
    }

    public WndSwordMoves() {
        super();

        final Hero hero = Dungeon.hero;
        final MagicPower mp = hero == null ? null : hero.buff(MagicPower.class);
        final SwordCooldowns cds = hero == null ? null : hero.buff(SwordCooldowns.class);
        final SwordWill will = hero == null ? null : hero.buff(SwordWill.class);

        int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
        float pos = MARGIN;

        RenderedTextBlock title = PixelScene.renderTextBlock(
                Messages.titleCase(Messages.get(MagicPower.class, "swordmoves")), 9);
        title.hardlight(TITLE_COLOR);
        title.maxWidth(width - MARGIN * 2);
        title.setPos((width - title.width()) / 2, pos);
        add(title);

        pos = title.bottom() + MARGIN;

        if (mp != null) {
            int currentWill = will == null ? 0 : (int) will.getWill();
            int maxWill = will == null ? SwordWill.BASE_MAX : will.maxWill();
            RenderedTextBlock resource = PixelScene.renderTextBlock(
                    Messages.get(SwordMoves.class, "resource",
                            currentWill, maxWill, (int) mp.getMagic(), mp.maxMagic()), 6);
            resource.maxWidth(width - MARGIN * 2);
            resource.setPos((width - resource.width()) / 2, pos);
            add(resource);
            pos = resource.bottom() + 2 * MARGIN;
        }

        float iceDuration = mp == null ? MagicPower.ICE_DURATION : mp.iceDuration();
        String iceText = "_" + Messages.get(MagicPower.class, "icemagic") + Messages.get(SwordMoves.class, "cost_mana", MagicPower.ICE_COST)
                + "：_ " + Messages.get(MagicPower.class, "icemagic_desc", (int) iceDuration);
        RedButton iceEnchant = new RedButton(iceText, 6) {
            @Override
            protected void onClick() {
                super.onClick();
                hide();
                if (mp != null) {
                    mp.tryActivateIceMagic();
                }}
        };
        iceEnchant.leftJustify = true;
        iceEnchant.multiline = true;
        iceEnchant.setSize(width, iceEnchant.reqHeight());
        iceEnchant.setRect(0, pos, width, iceEnchant.reqHeight());
        iceEnchant.enable(mp != null
                && mp.getMagic() >= MagicPower.ICE_COST
                && hero.buff(MagicPower.MagicPowerIceMagicCooldown.class) == null);

        add(iceEnchant);
        pos = iceEnchant.bottom() + MARGIN;

        for (int i = 0; i < SwordCooldowns.COUNT; i++) {
            final int idx = i;
            RedButton move = new RedButton(moveText(hero, will, idx), 6) {
                @Override
                protected void onClick() {
                    super.onClick();
                    hide();
                    SwordMoves.use(hero, idx);
                }
            };
            move.leftJustify = true;
            move.multiline = true;
            move.setSize(width, move.reqHeight());
            move.setRect(0, pos, width, move.reqHeight());
            move.enable(canUse(hero, mp, cds, will, idx));
            add(move);
            pos = move.bottom() + MARGIN;
        }

        resize(width, (int) Math.ceil(pos));
    }

    private static String moveText(Hero hero, SwordWill will, int idx) {
        String name = moveName(hero, idx);
        String desc = SwordMoves.description(hero, will, idx);
        if (SwordMoves.isUltimate(hero)) {
            String ultimateDesc = SwordMoves.ultimateDescription(will, idx);
            if (!ultimateDesc.isEmpty()) {
                desc += "\n_奥义：_" + ultimateDesc;
            }
        }
        return "_" + name + "：_ " + desc;
    }

    private static String moveName(Hero hero, int idx) {
        String name = Messages.get(SwordMoves.class, "name_" + idx);
        if (idx == SwordMoves.ULTIMATE) {
            return name + Messages.get(SwordMoves.class, "cost_need_full_will");
        }
        if (idx == SwordMoves.FROST_ASH
                || (idx == SwordMoves.MIO && SwordMoves.isUltimate(hero))) {
            return name + Messages.get(SwordMoves.class, "cost_no_mana");
        }
        return name + Messages.get(SwordMoves.class, "cost_mana", SwordMoves.manaCost(idx));
    }

    private static boolean canUse(Hero hero, MagicPower mp, SwordCooldowns cds,
                                  SwordWill will, int idx) {
        if (hero == null || mp == null) {
            return false;
        }

        int cd = cds == null ? 0 : cds.get(idx);
        if (idx == SwordMoves.ULTIMATE) {
            return cd <= 0
                    && will != null
                    && will.getWill() >= will.maxWill()
                    && hero.buff(ArcaneSwordSaintUltimate.class) == null;
        }

        if (cd > 0) {
            return false;
        }

        if (idx == SwordMoves.MIO && SwordMoves.isUltimate(hero)) {
            ArcaneSwordSaintUltimate ult =
                    hero.buff(ArcaneSwordSaintUltimate.class);
            return ult != null && ult.mioUses() > 0;
        }

        return mp.getMagic() >= SwordMoves.manaCost(idx);
    }

    @Override
    public void onBackPressed() {
        hide();
    }
}
