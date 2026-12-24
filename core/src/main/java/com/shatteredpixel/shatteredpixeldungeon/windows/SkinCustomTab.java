package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSkins;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

/**
 * 皮肤自定义选项卡内容：仅女猎双形态皮肤（群星契约 / 雪夜猎礼）可用。
 * 三模式：弓检测 / 近战远程 / 逐动作自定义。所有文本均走 Messages 多语言。
 */
public class SkinCustomTab extends Component {

    private final Hero hero;

    private final String[] ACTION_KEYS = {"idle", "run", "attack", "operate", "fly", "read"};

    private final StyledButton title;
    private final StyledButton bowBtn;
    private final StyledButton combatBtn;
    private final StyledButton customBtn;
    private final StyledButton descBtn;
    private final StyledButton restBtn;
    private final StyledButton noteBtn;
    private final StyledButton[] actionBtns = new StyledButton[6];

    private final Image skinIcon;

    public SkinCustomTab(Hero hero) {
        super();
        this.hero = hero;

        skinIcon = hero == null ? null : HeroSkins.listAvatar(hero.heroClass, hero.skinIndex());
        if (skinIcon != null) {
            add(skinIcon);
        }

        title = blank();
        add(title);

        bowBtn = new StyledButton(Chrome.Type.GREY_BUTTON, "",7) {
            @Override protected void onClick() { setMode(HeroSkins.FORM_MODE_BOW); }
        };
        add(bowBtn);

        combatBtn = new StyledButton(Chrome.Type.GREY_BUTTON, "",7) {
            @Override protected void onClick() { setMode(HeroSkins.FORM_MODE_COMBAT); }
        };
        add(combatBtn);

        customBtn = new StyledButton(Chrome.Type.GREY_BUTTON, "",7) {
            @Override protected void onClick() { setMode(HeroSkins.FORM_MODE_CUSTOM); }
        };
        add(customBtn);

        descBtn = blank();
        add(descBtn);

        restBtn = new StyledButton(Chrome.Type.GREY_BUTTON, "",7) {
            @Override protected void onClick() {
                HeroSkins.formRest(!HeroSkins.formRest());
                apply();
            }
        };
        add(restBtn);

        noteBtn = blank();
        add(noteBtn);

        for (int i = 0; i < 6; i++) {
            final int action = i;
            actionBtns[i] = new StyledButton(Chrome.Type.GREY_BUTTON, "",7) {
                @Override protected void onClick() {
                    HeroSkins.customForm(action, !HeroSkins.customForm(action));
                    apply();
                }
            };
            add(actionBtns[i]);
        }

        updateUI();
    }

    private StyledButton blank() {
        StyledButton b = new StyledButton(Chrome.Type.BLANK, "", 7) {
            @Override protected void onClick() {
            }
        };
        b.enable(false);
        return b;
    }

    private boolean editable() {
        return hero != null && hero == Dungeon.hero;
    }

    private boolean supported() {
        return hero != null && HeroSkins.supportsFormModes(hero.heroClass, hero.skinIndex());
    }

    private void setMode(int mode) {
        if (!editable() || !supported()) return;
        HeroSkins.formMode(mode);
        apply();
    }

    private void apply() {
        if (editable()) {
            HeroSkins.refreshForm(hero);
        }
        updateUI();
        layout();
    }

    private void updateUI() {
        boolean support = supported();
        boolean edit = editable() && support;
        int mode = HeroSkins.formMode();

        title.text(Messages.get(WndHero.class, support ? "skin_custom_title" : "skin_custom_unsupported"));

        bowBtn.visible = support;
        combatBtn.visible = support;
        customBtn.visible = support;
        bowBtn.enable(edit);
        combatBtn.enable(edit);
        customBtn.enable(edit);

        bowBtn.text((mode == HeroSkins.FORM_MODE_BOW ? "> " : "") + Messages.get(WndHero.class, "skin_custom_mode_bow"));
        combatBtn.text((mode == HeroSkins.FORM_MODE_COMBAT ? "> " : "") + Messages.get(WndHero.class, "skin_custom_mode_combat"));
        customBtn.text((mode == HeroSkins.FORM_MODE_CUSTOM ? "> " : "") + Messages.get(WndHero.class, "skin_custom_mode_custom"));

        descBtn.visible = support;
        descBtn.text(Messages.get(WndHero.class,
                mode == HeroSkins.FORM_MODE_BOW ? "skin_custom_desc_bow"
                        : mode == HeroSkins.FORM_MODE_COMBAT ? "skin_custom_desc_combat" : "skin_custom_desc_custom"));

        restBtn.visible = support && mode == HeroSkins.FORM_MODE_COMBAT;
        restBtn.enable(edit);
        String restName = Messages.get(WndHero.class, HeroSkins.formRest() ? "skin_custom_has_bow" : "skin_custom_no_bow");
        restBtn.text(Messages.get(WndHero.class, "skin_custom_rest", restName));

        for (int i = 0; i < 6; i++) {
            actionBtns[i].visible = support && mode == HeroSkins.FORM_MODE_CUSTOM;
            actionBtns[i].enable(edit);
            String actionName = Messages.get(WndHero.class, "skin_custom_action_" + ACTION_KEYS[i]);
            String formName = Messages.get(WndHero.class, HeroSkins.customForm(i) ? "skin_custom_has_bow" : "skin_custom_no_bow");
            actionBtns[i].text(Messages.get(WndHero.class, "skin_custom_action_fmt", actionName, formName));
        }

        noteBtn.text(Messages.get(WndHero.class, "skin_custom_note"));
    }

    @Override
    protected void layout() {
        super.layout();

        // 左上角皮肤小人图标
        if (skinIcon != null) {
            float max = 26f;
            float s = Math.min(max / skinIcon.width(), max / skinIcon.height());
            skinIcon.scale.set(s);
            skinIcon.x = x + 6;
            skinIcon.y = y + 4;
        }

        title.setRect(x + 38, y + 6, width() - 44, 18);

        float bw = (width() - 10) / 3f;
        bowBtn.setRect(x + 4, y + 36, bw, 16);
        combatBtn.setRect(x + 4 + bw + 1, y + 36, bw, 16);
        customBtn.setRect(x + 4 + (bw + 1) * 2, y + 36, bw, 16);

        descBtn.setRect(x + 4, y + 56, width() - 8, 16);

        restBtn.setRect(x + 4, y + 76, width() - 8, 16);

        for (int i = 0; i < 6; i++) {
            int col = i % 3;
            int row = i / 3;
            actionBtns[i].setRect(x + 4 + col * (bw + 1), y + 76 + row * 18, bw, 16);
        }

        noteBtn.setRect(x + 4, y + height() - 18, width() - 8, 16);
    }
}
