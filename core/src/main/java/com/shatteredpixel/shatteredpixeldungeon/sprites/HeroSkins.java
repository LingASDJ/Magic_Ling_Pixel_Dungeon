package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.QuickSlot;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.ui.TextEffect;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.function.Supplier;

/**
 * 皮肤配置注册中心——所有皮肤相关信息的唯一来源。
 *
 * 每个皮肤可以配置：
 * <ul>
 *   <li><b>splashPath</b> + <b>splashFrameW/H</b>：皮肤选择界面的大立绘预览图</li>
 *   <li><b>spriteFactory</b>：游戏内精灵类（帧布局不同于默认 HeroSprite 时）</li>
 *   <li><b>avatarFactory</b>：小头像（StatusPane、WndHero 等）</li>
 *   <li><b>formRule</b>：双形态判定（默认形态 / 备用形态），由 {@link FormRule} 决定</li>
 * </ul>
 *
 * 新增皮肤只需在 static 块里 register 一行，无需修改 GameScene、WndSelectSkin、
 * SurfaceScene、HeroSelectScene 或 HeroSprite。
 */
public final class HeroSkins {

    private HeroSkins() {}

    /**
     * 皮肤形态判定：返回 true 表示当前应使用备用（第二）形态。
     *
     * <p>判定只允许读取战斗状态，不能修改任何数据：它会被逐帧调用。
     * 目前可用的判定来源包括任意快捷栏物品检查（{@link #quickslotHas}）、
     * 武技 duelistAbility 与英雄 Action 造成的装备/快捷栏变化。</p>
     */
    public interface FormRule {

        boolean useAltForm(Hero hero);

        /**
         * 任意快捷栏槽位里存在指定类型的物品时使用备用形态。
         *
         * <p>数量为 0 的占位符不计入，避免道具用完后形态卡住。
         * 需要和其它条件组合时直接用 lambda 拼装即可。</p>
         *
         * @param itemClass 要检查的物品类型。
         * @return 形态判定规则。
         */
        static FormRule quickslotHas(Class<? extends Item> itemClass) {
            return hero -> quickslotContains(itemClass);
        }

        /**
         * 任意快捷栏槽位里都不存在指定类型的物品时使用备用形态。
         *
         * <p>与 {@link #quickslotHas} 相反，用于“有道具是默认形态、没道具才是备用形态”
         * 的皮肤，例如群星契约（有 SpiritBow 时保持带弓形态）。</p>
         *
         * @param itemClass 要检查的物品类型。
         * @return 形态判定规则。
         */
        static FormRule quickslotMissing(Class<? extends Item> itemClass) {
            return hero -> !quickslotContains(itemClass);
        }
    }

    /**
     * 任意快捷栏槽位里是否存在指定类型的可用物品。
     *
     * <p>供形态判定直接使用；数量为 0 的占位符不计入。
     * 武技（duelistAbility）或其它动作想在触发前预判时也可以直接调用。</p>
     *
     * @param itemClass 物品类型；null 返回 false。
     * @return 存在返回 true。
     */
    public static boolean quickslotContains(Class<? extends Item> itemClass) {
        if (itemClass == null) return false;
        for (int i = 0; i < QuickSlot.SIZE; i++) {
            Item item = Dungeon.quickslot.getItem(i);
            if (item != null && item.quantity() > 0 && itemClass.isInstance(item)) {
                return true;
            }
        }
        return false;
    }

    /** 支持多形态切换的英雄精灵。 */
    public interface FormAwareSprite {
        /** 重新计算形态并换帧；形态没有变化时必须直接返回，不要重建动画。 */
        void refreshForm();
    }

    /** 单个皮肤的全部配置。所有字段可为 null，表示使用默认行为。 */
    public static final class SkinDef {
        /** 大立绘资源路径，如 "splashes/skin/giftskin_warrior.png" */
        public final String splashPath;
        /** 大立绘帧宽，默认 80 */
        public final int splashFrameW;
        /** 大立绘帧高，默认 112 */
        public final int splashFrameH;
        /** 游戏内精灵工厂；null 表示用默认 HeroSprite */
        public final Supplier<HeroSprite> spriteFactory;
        /** 小头像工厂；null 表示用默认 tier-based 头像 */
        public final Supplier<Image> avatarFactory;

        /**
         * 皮肤选择界面标题文字的艺术字效果，默认 NORMAL。
         * 只有特殊皮肤才按需设置（例如群星契约用 GALAXY）。
         */
        public TextEffect titleEffect = TextEffect.NORMAL;

        /**
         * 形态判定规则；null 表示单形态皮肤（永远使用默认形态）。
         * 通过 {@link #form(FormRule)} 链式注册。
         */
        private FormRule formRule;

        /**
         * 是否启用 SpiritBow 星空特效：物品图标常驻动态帧 + 箭矢幻蓝星空 shader 拖尾。
         * 目前由群星契约使用。
         */
        private boolean spiritBowFx;

        /**
         * 是否启用雪夜猎礼 SpiritBow 箭矢的雪夜拖尾（松绿金雪）。
         * 目前由雪夜猎礼（女猎手 6 号皮肤）使用。
         */
        private boolean snowTrailFx;

        /**
         * 是否禁用角色自带的漂浮粒子（Speck.JET）。
         * 某些皮肤飞行动画本身带动态（如圣诞皮的浮空循环），可关闭以免重复。
         */
        private boolean disableLevitationFx;

        // ---- 自定义 sprite 纹理与帧布局（供 MirrorSprite/PrismaticSprite 等克隆体使用） ----
        /** 游戏内精灵纹理路径；null 表示用默认职业 spritesheet */
        public final String texturePath;
        /** 自定义帧宽；<=0 表示用默认 12 */
        public final int frameW;
        /** 自定义帧高；<=0 表示用默认 15 */
        public final int frameH;
        /** idle 动画帧索引；null 表示用默认 */
        public final int[] idleFrames;
        /** run 动画帧索引；null 表示用默认 */
        public final int[] runFrames;
        /** die 动画帧索引；null 表示用默认 */
        public final int[] dieFrames;
        /** attack 动画帧索引；null 表示用默认 */
        public final int[] attackFrames;

        // ---- 自定义动画帧率（fps），供 MirrorSprite/PrismaticSprite 等克隆体复用 ----
        /** idle 帧率，默认 1 */
        public final int idleFps;
        /** run 帧率，默认 20 */
        public final int runFps;
        /** die 帧率，默认 8 */
        public final int dieFps;
        /** attack 帧率，默认 15 */
        public final int attackFps;

        public SkinDef(String splashPath, int splashFrameW, int splashFrameH,
                       Supplier<HeroSprite> spriteFactory,
                       Supplier<Image> avatarFactory,
                       String texturePath, int frameW, int frameH,
                       int[] idleFrames, int[] runFrames, int[] dieFrames, int[] attackFrames,
                       int idleFps, int runFps, int dieFps, int attackFps) {
            this.splashPath = splashPath;
            this.splashFrameW = splashFrameW;
            this.splashFrameH = splashFrameH;
            this.spriteFactory = spriteFactory;
            this.avatarFactory = avatarFactory;
            this.texturePath = texturePath;
            this.frameW = frameW;
            this.frameH = frameH;
            this.idleFrames = idleFrames;
            this.runFrames = runFrames;
            this.dieFrames = dieFrames;
            this.attackFrames = attackFrames;
            this.idleFps = idleFps;
            this.runFps = runFps;
            this.dieFps = dieFps;
            this.attackFps = attackFps;
        }

        /** 只注册大立绘的便捷构造器。 */
        public static SkinDef splash(String path, int w, int h) {
            return new SkinDef(path, w, h, null, null, null, 0, 0, null, null, null, null,
                    1, 20, 8, 15);
        }

        /** 链式配置标题艺术字效果，例如 SkinDef.splash(...).titleEffect(TextEffect.GALAXY)。 */
        public SkinDef titleEffect(TextEffect effect) {
            this.titleEffect = effect == null ? TextEffect.NORMAL : effect;
            return this;
        }

        /**
         * 链式配置形态判定，例如
         * {@code SkinDef.full(...).form(FormRule.quickslotMissing(SpiritBow.class))}，
         * 表示快捷栏里没有 SpiritBow 时使用备用形态。
         *
         * @param rule 形态判定；null 表示单形态。
         * @return 当前配置，便于继续链式调用。
         */
        public SkinDef form(FormRule rule) {
            this.formRule = rule;
            return this;
        }

        /** 该皮肤是否配置了备用形态。 */
        public boolean hasAltForm() {
            return formRule != null;
        }

        /** 当前是否应使用备用形态；单形态皮肤恒为 false。 */
        public boolean useAltForm(Hero hero) {
            return formRule != null && formRule.useAltForm(hero);
        }

        /**
         * 链式开启 SpiritBow 星空特效：快捷栏/背包里的 SpiritBow 图标常驻动态，
         * 射出的箭矢带有幻蓝星空 shader 拖尾。
         *
         * @return 当前配置，便于继续链式调用。
         */
        public SkinDef spiritBowFx() {
            this.spiritBowFx = true;
            return this;
        }

        /** 该皮肤是否启用 SpiritBow 星空特效。 */
        public boolean hasSpiritBowFx() {
            return spiritBowFx;
        }

        /** 该皮肤是否启用雪夜猎礼 SpiritBow 拖尾。 */
        public boolean hasSnowTrailFx() {
            return snowTrailFx;
        }

        /**
         * 链式开启雪夜猎礼 SpiritBow 拖尾：箭矢射出后带上松绿金雪的雪夜光迹。
         * 目前由雪夜猎礼使用。
         *
         * @return 当前配置，便于继续链式调用。
         */
        public SkinDef snowTrailFx() {
            this.snowTrailFx = true;
            return this;
        }

        /**
         * 链式关闭角色自带的漂浮粒子（Speck.JET）。
         * 适用于飞行动画自带动态的皮肤，例如圣诞皮。
         *
         * @return 当前配置，便于继续链式调用。
         */
        public SkinDef disableLevitationFx() {
            this.disableLevitationFx = true;
            return this;
        }

        /** 该皮肤是否仍然显示角色自带的漂浮粒子（默认显示）。 */
        public boolean hasLevitationFx() {
            return !disableLevitationFx;
        }

        /** 注册大立绘 + 特殊 sprite + 头像的完整构造器。 */
        public static SkinDef full(String path, int w, int h,
                                   Supplier<HeroSprite> spriteFactory,
                                   Supplier<Image> avatarFactory) {
            return new SkinDef(path, w, h, spriteFactory, avatarFactory, null, 0, 0, null, null, null, null,
                    1, 20, 8, 15);
        }

        /** 注册带游戏内纹理与帧布局的完整 sprite 皮肤（fps 取默认值 1/20/8/15）。 */
        public static SkinDef full(String path, int w, int h,
                                   Supplier<HeroSprite> spriteFactory,
                                   Supplier<Image> avatarFactory,
                                   String texturePath, int frameW, int frameH,
                                   int[] idleFrames, int[] runFrames, int[] dieFrames, int[] attackFrames) {
            return new SkinDef(path, w, h, spriteFactory, avatarFactory,
                    texturePath, frameW, frameH, idleFrames, runFrames, dieFrames, attackFrames,
                    1, 20, 8, 15);
        }

        /** 注册带游戏内纹理、帧布局与自定义帧率的完整 sprite 皮肤。 */
        public static SkinDef full(String path, int w, int h,
                                   Supplier<HeroSprite> spriteFactory,
                                   Supplier<Image> avatarFactory,
                                   String texturePath, int frameW, int frameH,
                                   int[] idleFrames, int[] runFrames, int[] dieFrames, int[] attackFrames,
                                   int idleFps, int runFps, int dieFps, int attackFps) {
            return new SkinDef(path, w, h, spriteFactory, avatarFactory,
                    texturePath, frameW, frameH, idleFrames, runFrames, dieFrames, attackFrames,
                    idleFps, runFps, dieFps, attackFps);
        }
    }

    private static final HashMap<String, SkinDef> REGISTRY = new HashMap<>();

    private static String key(HeroClass cls, int skinIndex) {
        return cls.ordinal() + ":" + skinIndex;
    }

    /** 注册皮肤配置。 */
    public static void register(HeroClass cls, int skinIndex, SkinDef def) {
        REGISTRY.put(key(cls, skinIndex), def);
    }

    // ===================== 查询 API =====================

    /** 获取皮肤配置；未注册返回 null。 */
    public static SkinDef get(HeroClass cls, int skinIndex) {
        return REGISTRY.get(key(cls, skinIndex));
    }

    /** 该皮肤是否有特殊配置（大立绘或特殊 sprite）。 */
    public static boolean hasConfig(HeroClass cls, int skinIndex) {
        return REGISTRY.containsKey(key(cls, skinIndex));
    }

    /** 当前英雄是否使用了注册的特殊 sprite 皮肤。 */
    public static boolean isCustomSkin(Hero hero) {
        SkinDef def = get(hero.heroClass, hero.skinIndex());
        return def != null && def.spriteFactory != null;
    }

    /**
     * 该英雄当前皮肤是否启用 SpiritBow 星空特效（群星契约）。
     *
     * @param hero 目标英雄；null 返回 false。
     * @return 启用返回 true。
     */
    public static boolean hasSpiritBowFx(Hero hero) {
        if (hero == null) return false;
        SkinDef def = get(hero.heroClass, hero.skinIndex());
        return def != null && def.hasSpiritBowFx();
    }

    /**
     * 该英雄当前皮肤是否启用雪夜猎礼 SpiritBow 拖尾（箭矢松绿金雪光迹）。
     *
     * @param hero 目标英雄；null 返回 false。
     * @return 启用返回 true。
     */
    public static boolean hasSnowTrailFx(Hero hero) {
        if (hero == null) return false;
        SkinDef def = get(hero.heroClass, hero.skinIndex());
        return def != null && def.hasSnowTrailFx();
    }

    // ===================== 双形态模式（仅女猎手的双形态皮肤） =====================

    /** 模式 1：按快捷栏里有没有 SpiritBow 决定形态（默认）。 */
    public static final int FORM_MODE_BOW = 0;
    /** 模式 2：近战用无弓帧、远程用持弓帧，其余动作用“常驻”形态。 */
    public static final int FORM_MODE_COMBAT = 1;
    /** 模式 3：每个动作由玩家自行指定用无弓帧还是持弓帧。 */
    public static final int FORM_MODE_CUSTOM = 2;

    public static final int ACTION_IDLE = 0;
    public static final int ACTION_RUN = 1;
    public static final int ACTION_ATTACK = 2;
    public static final int ACTION_OPERATE = 3;
    public static final int ACTION_FLY = 4;
    public static final int ACTION_READ = 5;
    public static final int ACTION_COUNT = 6;

    private static final String KEY_FORM_MODE = "skin_form_mode";
    private static final String KEY_FORM_REST = "skin_form_rest";
    private static final String KEY_FORM_CUSTOM = "skin_form_custom";

    /**
     * 该皮肤是否支持三种形态模式。
     * 目前只有女猎手的双形态皮肤（群星契约、雪夜猎礼）支持，其它角色/皮肤不提供三模式设置。
     */
    public static boolean supportsFormModes(HeroClass cls, int skinIndex) {
        if (cls != HeroClass.HUNTRESS) return false;
        SkinDef def = get(cls, skinIndex);
        return def != null && def.hasAltForm();
    }

    public static int formMode() {
        return SPDSettings.getInt(KEY_FORM_MODE, FORM_MODE_BOW);
    }

    public static void formMode(int mode) {
        SPDSettings.put(KEY_FORM_MODE, Math.max(0, Math.min(2, mode)));
    }

    /** 模式 2 的常驻形态：true = 持弓，false = 无弓。 */
    public static boolean formRest() {
        return SPDSettings.getInt(KEY_FORM_REST, 0) != 0;
    }

    public static void formRest(boolean value) {
        SPDSettings.put(KEY_FORM_REST, value ? 1 : 0);
    }

    /** 模式 3：某一动作是否指定为持弓形态。 */
    public static boolean customForm(int action) {
        return (SPDSettings.getInt(KEY_FORM_CUSTOM, 0) & (1 << action)) != 0;
    }

    public static void customForm(int action, boolean value) {
        int mask = SPDSettings.getInt(KEY_FORM_CUSTOM, 0);
        mask = value ? (mask | (1 << action)) : (mask & ~(1 << action));
        SPDSettings.put(KEY_FORM_CUSTOM, mask);
    }

    /**
     * 按当前形态模式计算某一动作应当使用的形态序号。
     *
     * @param hero         目标英雄
     * @param action       {@link #ACTION_IDLE} 等动作常量
     * @param attackRanged 本次攻击是否为远程（只在攻击动作、模式 2 下使用）
     * @return 0 = 默认/无弓，1 = 备用/持弓
     */
    public static int formFor(Hero hero, int action, boolean attackRanged) {
        int mode = formMode();
        if (mode == FORM_MODE_COMBAT) {
            if (action == ACTION_ATTACK) {
                return attackRanged ? 1 : 0;
            }
            return formRest() ? 1 : 0;
        }
        if (mode == FORM_MODE_CUSTOM) {
            return customForm(action) ? 1 : 0;
        }
        return formIndex(hero);
    }

    /**
     * 当前英雄的皮肤是否显示角色自带的漂浮粒子（默认显示）。
     *
     * @param hero 目标英雄；null 时按默认皮肤处理，返回 true。
     * @return 显示返回 true。
     */
    public static boolean hasLevitationFx(Hero hero) {
        if (hero == null) return true;
        SkinDef def = get(hero.heroClass, hero.skinIndex());
        return def == null || def.hasLevitationFx();
    }

    /**
     * 当前英雄应使用的形态序号：0 = 默认形态，1 = 备用形态。
     * 未配置形态判定的皮肤始终返回 0。
     *
     * @param hero 目标英雄；null 返回 0。
     * @return 形态序号。
     */
    public static int formIndex(Hero hero) {
        if (hero == null) return 0;
        SkinDef def = get(hero.heroClass, hero.skinIndex());
        return def != null && def.useAltForm(hero) ? 1 : 0;
    }

    /**
     * 立即重新计算并应用英雄的皮肤形态。
     *
     * <p>适用于形态依赖的状态在“动作之外”发生变化的情况，例如快捷栏改动、
     * 武技（duelistAbility）临时切换武器后需要立刻换帧。形态没有变化时不会
     * 重建动画，可以安全地高频调用。真正支持换帧的精灵实现
     * {@link FormAwareSprite}，镜像/虹卫等克隆体不在此列。</p>
     *
     * <p>内部会改动精灵纹理与动画，请在渲染线程调用；战斗线程里的状态变化
     * 由精灵自己逐帧同步，不需要在这里补调用。</p>
     *
     * @param hero 目标英雄；null 或没有形态配置时什么也不做。
     */
    public static void refreshForm(Hero hero) {
        if (hero == null || !(hero.sprite instanceof FormAwareSprite)) return;
        SkinDef def = get(hero.heroClass, hero.skinIndex());
        if (def == null || !def.hasAltForm()) return;
        ((FormAwareSprite) hero.sprite).refreshForm();
    }

    /** 返回某职业所有已注册的皮肤序号（升序）。 */
    public static List<Integer> registeredSkins(HeroClass cls) {
        List<Integer> result = new ArrayList<>();
        String prefix = cls.ordinal() + ":";
        for (String k : REGISTRY.keySet()) {
            if (k.startsWith(prefix)) {
                result.add(Integer.parseInt(k.substring(prefix.length())));
            }
        }
        Collections.sort(result);
        return result;
    }

    // ===================== 工厂 API =====================

    /** 为当前英雄创建游戏内 sprite。未注册特殊 sprite 时返回默认 HeroSprite。 */
    public static HeroSprite createSprite(Hero hero) {
        SkinDef def = get(hero.heroClass, hero.skinIndex());
        if (def != null && def.spriteFactory != null) {
            return def.spriteFactory.get();
        }
        return new HeroSprite(hero);
    }

    /**
     * 为远端幽灵/克隆体创建 sprite：按该英雄自己的 skinIndex 映射，
     * 自定义皮肤使用注册的纹理与帧布局，普通皮肤交给 HeroSprite（tier 已按皮肤映射）。
     *
     * @param hero 远端或预览英雄。
     * @return 对应皮肤的精灵。
     */
    public static HeroSprite createRemoteSprite(Hero hero) {
        SkinDef def = get(hero.heroClass, hero.skinIndex());
        if (def != null && def.texturePath != null && def.frameW > 0 && def.frameH > 0) {
            return new RemoteHeroSprite(hero, def);
        }
        return new HeroSprite(hero);
    }

    /** 当前英雄的小头像；非特殊头像返回 null。 */
    public static Image customAvatar(Hero hero) {
        return avatarFor(hero.heroClass, hero.skinIndex());
    }

    /** 按 (职业, skinIndex) 获取小头像；无特殊头像返回 null。 */
    public static Image avatarFor(HeroClass cls, int skinIndex) {
        SkinDef def = get(cls, skinIndex);
        if (def != null && def.avatarFactory != null) {
            return def.avatarFactory.get();
        }
        return null;
    }

    /**
     * 界面中头像占用的统一槽位尺寸。默认头像为 12×15，居中放在该槽位内；
     * 自定义头像等比缩放到槽位内，避免因尺寸差异撑乱布局，也避免压得过小。
     */
    public static final float AVATAR_SLOT_SIZE = 16f;

    /** 职业护甲（ClassArmor）在英雄精灵图中的外观 tier。 */
    public static final int CLASS_ARMOR_TIER = 7;

    /**
     * 每日挑战 / 每日排行榜使用的英雄头像。
     *
     * <p>结算时带有皮肤则优先显示皮肤（自定义立绘或皮肤外观），
     * 其次显示结算时的护甲外观；两者都没有时回退到职业的 ClassArmor 外观，
     * 避免出现未穿护甲的光身英雄。</p>
     *
     * @param cls       英雄职业；null 时按战士处理。
     * @param armorTier 结算时的护甲外观 tier；0 表示无数据。
     * @param skin      结算时的皮肤索引；0 表示默认皮肤。
     * @return 对应的英雄头像。
     */
    public static Image dailyAvatar(HeroClass cls, int armorTier, int skin) {
        if (cls == null) cls = HeroClass.WARRIOR;
        if (skin > 0) {
            Image custom = avatarFor(cls, skin);
            if (custom != null) return custom;
            int skinTier = listSkinTier(skin);
            if (skinTier > 0) return HeroSprite.avatar(cls, skinTier);
        }
        if (armorTier > 0) return HeroSprite.avatar(cls, armorTier);
        return HeroSprite.avatar(cls, CLASS_ARMOR_TIER);
    }

    /**
     * 将头像等比缩放到指定尺寸范围内。
     *
     * <p>自定义皮肤的小头像原始尺寸各不相同（如 20×22、28×19、26×17），
     * 而界面布局默认按统一的头像槽位预留空间。所有需要对齐头像占位的界面
     * 都应先调用本方法，避免自定义头像撑乱标题、名字和行内元素的位置。</p>
     *
     * @param avatar 要缩放的头像；null 时直接返回 null。
     * @param maxW   允许的最大宽度。
     * @param maxH   允许的最大高度。
     * @return 传入的同一个 Image，便于链式调用。
     */
    public static Image fitAvatar(Image avatar, float maxW, float maxH) {
        if (avatar == null) return null;
        float width = avatar.width();
        float height = avatar.height();
        if (width <= 0 || height <= 0) return avatar;
        avatar.scale.set(Math.min(maxW / width, maxH / height));
        return avatar;
    }

    /**
     * 联机房间/玩家列表行用的小头像：特殊皮肤优先用注册头像，
     * 普通皮肤按 skinIndex 映射到职业精灵的对应 tier 帧。
     *
     * @param cls 职业；null 时返回 null。
     * @param skinIndex 皮肤索引（-1=未知，按默认皮肤处理）。
     * @return 头像图片；调用方负责缩放。
     */
    public static Image listAvatar(HeroClass cls, int skinIndex) {
        return listAvatar(cls, skinIndex, -1);
    }

    /**
     * 带护甲外观的联机头像：tier>=0 时直接使用对端同步的精灵 tier（默认皮肤也能显示护甲），
     * 否则退回按皮肤映射的 tier。
     *
     * @param cls 职业。
     * @param skinIndex 皮肤索引。
     * @param tier 对端精灵 tier；-1=未知。
     * @return 头像图片；调用方负责缩放。
     */
    public static Image listAvatar(HeroClass cls, int skinIndex, int tier) {
        if (cls == null) return null;
        Image custom = avatarFor(cls, skinIndex);
        if (custom != null) return custom;
        return HeroSprite.avatar(cls, tier >= 0 ? tier : listSkinTier(skinIndex));
    }

    /** 皮肤索引对应的精灵 tier（与皮肤选择界面的缩略图映射保持一致）。 */
    private static int listSkinTier(int skinIndex) {
        switch (skinIndex) {
            case 1:  return 9;
            case 2:  return 11;
            case 3:  return 10;
            case 4:  return 13;
            case 5:  return 14;
            case 6:  return 15;
            default: return 0;
        }
    }

    // ===================== 已注册的皮肤 =====================

    /**
     * 按 {@link SkinDef} 的纹理/帧布局渲染的 HeroSprite，用于远端幽灵与克隆体。
     * 构造时先走默认 HeroSprite 初始化，再套用自定义皮肤纹理/帧；普通皮肤不受影响。
     */
    public static class RemoteHeroSprite extends HeroSprite {

        private final Hero owner;
        private final SkinDef def;

        public RemoteHeroSprite(Hero owner, SkinDef def) {
            super(owner);   // 此时 def 尚未赋值，父类 updateArmor 会先走默认逻辑
            this.owner = owner;
            this.def = def;
            updateArmor();
        }

        @Override
        public void updateArmor() {
            if (def == null || def.texturePath == null
                    || def.frameW <= 0 || def.frameH <= 0
                    || def.idleFrames == null || def.idleFrames.length == 0
                    || def.runFrames == null || def.runFrames.length == 0
                    || def.dieFrames == null || def.dieFrames.length == 0
                    || def.attackFrames == null || def.attackFrames.length == 0) {
                super.updateArmor();
                return;
            }

            texture(def.texturePath);
            TextureFilm film = new TextureFilm(def.texturePath, def.frameW, def.frameH);

            idle = new Animation(def.idleFps, true);
            idle.frames(film, box(def.idleFrames));

            run = new Animation(def.runFps, true);
            run.frames(film, box(def.runFrames));

            die = new Animation(def.dieFps, false);
            die.frames(film, box(def.dieFrames));

            attack = new Animation(def.attackFps, false);
            attack.frames(film, box(def.attackFrames));

            zap = attack.clone();
            operate = attack.clone();
            read = attack.clone();
            fly = new Animation(1, true);
            fly.frames(film, def.idleFrames[0]);

            if (owner.isAlive()) {
                idle();
            } else {
                die();
            }
        }

        /** 将 int[] 装箱为 Object[]，供 Animation.frames(TextureFilm, Object...) 使用。 */
        private static Object[] box(int[] arr) {
            Object[] result = new Object[arr.length];
            for (int i = 0; i < arr.length; i++) result[i] = arr[i];
            return result;
        }
    }

    static {
        // ---- 大立绘皮肤（普通 sprite，仅预览图不同） ----
        register(HeroClass.WARRIOR,  4, SkinDef.splash("splashes/skin/giftskin_warrior.png",  80, 112));
        register(HeroClass.ROGUE,    4, SkinDef.splash("splashes/skin/giftskin_rogue.png",    80, 112));
        register(HeroClass.MAGE,     4, SkinDef.splash("splashes/skin/mage_collagedays.png",  80, 112));
        register(HeroClass.DUELIST,  4, SkinDef.splash("splashes/skin/duelist_kitsunemimi.png",80, 112));
        register(HeroClass.DUELIST,  5, SkinDef.splash("splashes/skin/duelist_desertspirit.png",80,112));


        register(HeroClass.WARRIOR, 6, SkinDef.full(
            "splashes/skin/warrior_bunny.png", 80, 112,
            BunnySprite::new,
            () -> {
                Image img = new Image(Assets.Sprites.BUNNY);
                img.frame(0, 0, 20, 22);
                return img;
            },
            Assets.Sprites.BUNNY, 20, 22,
            new int[]{0, 1},
            new int[]{2, 3, 4, 5, 6, 7},
            new int[]{8, 9, 10, 11, 12, 13, 14},
            new int[]{15, 16, 17, 18}
        ));

        register(HeroClass.DUELIST, 6, SkinDef.full(
                "splashes/skin/duelist_crimson_fatebound.png", 80, 112,
                CrimsonSprite::new,
                () -> {
                    Image img = new Image(Assets.Sprites.CRIMSON);
                    img.frame(0, 0, 28, 19);
                    return img;
                },
                Assets.Sprites.CRIMSON, 28, 19,
                new int[]{0, 1, 2, 3, 4, 5},
                new int[]{6, 7, 8, 9 ,10,11},
                new int[]{12, 13, 14, 15, 16},
                new int[]{17, 18, 19, 20, 21},
                6, 20, 8, 15
        ).titleEffect(TextEffect.FIRE));

        register(HeroClass.HUNTRESS, 4, SkinDef.full(
                "splashes/skin/huntress_stellar_covenant.png", 80, 112,
                GalaxyLinkSprite::new,
                () -> {
                    Image img = new Image(Assets.Sprites.GALAXYLINK);
                    img.frame(0, 0, 26, 17);
                    return img;
                },
                Assets.Sprites.GALAXYLINK, 26, 17,
                new int[]{0,1,2,3,4,0,1,2,3,4,0,1,2,3,4,0,1,2,3,4,5,5,6,7,7,7},
                new int[]{8,9,10,11,12,13},
                new int[]{14,15,16,17,18,19},
                new int[]{20,21,22,23,24},
                4, 20, 8, 15
        ).form(FormRule.quickslotMissing(SpiritBow.class)).spiritBowFx().titleEffect(TextEffect.GALAXY));

        // 女猎手 6 号皮肤「雪夜猎礼」：xmas 精灵表（26x21，帧 0-48 无弓 / 49-97 持弓）
        register(HeroClass.HUNTRESS, 6, SkinDef.full(
                "splashes/skin/huntress_xmas.png", 80, 112,
                XmasHuntressSprite::new,
                () -> {
                    Image img = new Image(Assets.Sprites.XMAS);
                    img.frame(0, 0, 26, 21);
                    return img;
                },
                Assets.Sprites.XMAS, 26, 21,
                new int[]{0, 1, 2, 3, 4, 5, 0, 1, 2, 3, 4, 5, 0, 1, 2, 3, 4, 5, 0, 1, 2, 3, 4, 5,
                        6, 7, 8, 9, 10, 11, 8, 9, 10, 11, 12},
                new int[]{13, 14, 15, 16, 17, 18, 19, 20},
                new int[]{21, 22, 23, 24, 25, 26, 27},
                new int[]{28, 29, 30, 31, 32, 33, 34},
                6, 20, 10, 24
        ).form(FormRule.quickslotHas(SpiritBow.class)).disableLevitationFx().snowTrailFx().titleEffect(TextEffect.FIRE));
    }
}
