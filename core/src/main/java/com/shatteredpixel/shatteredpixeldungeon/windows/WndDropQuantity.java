package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

/**
 * 物品“放下”二级菜单：选择要放下的数量（默认为 1，可加减或选全部）。
 */
public class WndDropQuantity extends Window {

    private static final int WIDTH_P = 120;
    private static final int WIDTH_L = 144;
    private static final int MARGIN = 2;
    private static final int ROW_H = 18;
    private static final int CONFIRM_H = 18;

    private final Hero hero;
    private final Item item;
    private final int max;
    private int qty = 1;

    private RenderedTextBlock amountText;
    private float amountCenterX;
    private float amountY;

    public WndDropQuantity(Hero hero, Item item) {
        super();
        this.hero = hero;
        this.item = item;
        this.max = Math.max(1, item.quantity());
        this.qty = 1;

        int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
        float y = MARGIN;

        RenderedTextBlock title = PixelScene.renderTextBlock(
                Messages.get(this, "title", item.name()), 9);
        title.hardlight(TITLE_COLOR);
        title.maxWidth(width - 2 * MARGIN);
        title.setPos(MARGIN, y);
        add(title);
        y = title.bottom() + 2 * MARGIN;

        RenderedTextBlock msg = PixelScene.renderTextBlock(
                Messages.get(this, "message", max), 6);
        msg.maxWidth(width - 2 * MARGIN);
        msg.setPos(MARGIN, y);
        add(msg);
        y = msg.bottom() + 2 * MARGIN;

        float minusW = 22;
        float plusW = 22;
        float allW = 36;
        float plusX = width - MARGIN - plusW;
        float allX = plusX - MARGIN - allW;

        RedButton minus = new RedButton("-", 9) {
            @Override
            protected void onClick() {
                adjust(-1);
            }
        };
        minus.setRect(MARGIN, y, minusW, ROW_H);
        add(minus);

        amountText = PixelScene.renderTextBlock("", 9);
        amountText.hardlight(0xFFFF88);
        amountCenterX = (MARGIN + minusW + allX) / 2f;
        amountY = y;
        add(amountText);

        RedButton plus = new RedButton("+", 9) {
            @Override
            protected void onClick() {
                adjust(1);
            }
        };
        plus.setRect(plusX, y, plusW, ROW_H);
        add(plus);

        RedButton all = new RedButton(Messages.get(WndDropQuantity.this, "all"), 6) {
            @Override
            protected void onClick() {
                qty = max;
                refresh();
            }
        };
        all.setRect(allX, y, allW, ROW_H);
        add(all);

        y += ROW_H + 2 * MARGIN;

        float half = (width - 3 * MARGIN) / 2f;
        RedButton confirm = new RedButton(Messages.get(WndDropQuantity.this, "confirm"), 9) {
            @Override
            protected void onClick() {
                if (qty <= 0 || hero == null || item == null) {
                    hide();
                    return;
                }
                hide();
                if (hero.belongings == null) return;
                if (hero.belongings.backpack.contains(item) || item.isEquipped(hero)) {
                    item.doDrop(hero, qty);
                }
            }
        };
        confirm.setRect(MARGIN, y, half, CONFIRM_H);
        add(confirm);

        RedButton cancel = new RedButton(Messages.get(WndDropQuantity.this, "cancel"), 9) {
            @Override
            protected void onClick() {
                hide();
            }
        };
        cancel.setRect(MARGIN * 2 + half, y, half, CONFIRM_H);
        add(cancel);

        y += CONFIRM_H + MARGIN;
        refresh();
        resize(width, Math.round(y));
    }

    private void adjust(int delta) {
        qty = Math.max(1, Math.min(max, qty + delta));
        refresh();
    }

    private void refresh() {
        if (amountText == null) return;
        amountText.text("× " + qty);
        amountText.setPos(amountCenterX - amountText.width() / 2f,
                amountY + (ROW_H - amountText.height()) / 2f);
    }
}
