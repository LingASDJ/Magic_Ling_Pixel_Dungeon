package com.shatteredpixel.shatteredpixeldungeon.items.props;

import com.shatteredpixel.shatteredpixeldungeon.Conducts;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Prop extends Item {

    {
        levelKnown = true;
        unique = true;
    }

    public int rareness = 0;
    public int kind = 0; // 0积极 1消极 2混沌

    @Override
    public ArrayList<String> actions(Hero hero) {
        if (Dungeon.isDLC(Conducts.Conduct.DEV) ||
                (Statistics.deepestFloor > 10 &&
                        (Dungeon.isDLC(Conducts.Conduct.EASY) ||
                                Dungeon.isDLC(Conducts.Conduct.NORMAL) ||
                                Dungeon.isDLC(Conducts.Conduct.NULL)))) {
            return super.actions(hero);
        }
        return new ArrayList<>();
    }

    public String kindRules() {
        String string;
        switch (kind) {
            case 2:
                string = Messages.get(this, "chaos");
                break;
            case 1:
                string = Messages.get(this, "bad");
                break;
            default:
                string = Messages.get(this, "good");
                break;
        }
        return string;
    }

    @Override
    public String desc() {
        String c = Messages.get(this, "rareness", rareness + 1, kindRules());
        c += "\n\n" + super.desc();
        return c;
    }

    @Override
    public boolean isUpgradable() {
        return false;
    }

    @Override
    public boolean isIdentified() {
        return true;
    }

    // 嬗变：在同稀有度、同倾向的池子里换一件藏品（仅开发者模式下的嬗变卷轴路径使用）
    // 池子已经抽空时返回 null，由调用方决定“卷轴照常消耗但不发生嬗变”
    public static Prop randomPropLike( Prop source ) {
        if (source == null) {
            return null;
        }

        int rare = Math.max(0, Math.min(2, source.rareness));
        Prop result;
        switch (source.kind) {
            case 0:  // 积极
                result = randomPropA(rare, true);
                break;
            case 2: { // 混沌：两侧池子随机，一侧抽空时换另一侧
                boolean useA = Random.Float() < 0.5f;
                result = useA ? randomPropA(rare, false) : randomPropB(rare, false);
                if (result instanceof Trash) {
                    result = useA ? randomPropB(rare, false) : randomPropA(rare, false);
                }
                break;
            }
            default: // 消极
                result = randomPropB(rare, true);
                break;
        }
        return (result == null || result instanceof Trash) ? null : result;
    }

    // 与 randomPropLike 的抽取范围保持一致：判定是否还有可能抽到藏品（不会消耗池子）
    public static boolean hasPropLike( Prop source ) {
        if (source == null) {
            return false;
        }
        boolean positive = !Statistics.propPositive0.isEmpty()
                || !Statistics.propPositive1.isEmpty()
                || !Statistics.propPositive2.isEmpty();
        boolean negative = !Statistics.propNegative0.isEmpty()
                || !Statistics.propNegative1.isEmpty()
                || !Statistics.propNegative2.isEmpty();
        boolean chaotic = !Statistics.propChaotic0.isEmpty()
                || !Statistics.propChaotic1.isEmpty()
                || !Statistics.propChaotic2.isEmpty();

        switch (source.kind) {
            case 0:  // 积极：只从积极池抽取
                return positive;
            case 2:  // 混沌：积极/消极/混沌池都可能被抽到
                return positive || negative || chaotic;
            default: // 消极：只从消极池抽取
                return negative;
        }
    }

    // 抽积极+混沌藏品（A类）
    public static Prop randomPropA(boolean noChaotic) {
        return randomPropA(0, noChaotic);
    }

    public static Prop randomPropA(int rare, boolean noChaotic) {
        // 1. 限制稀有度范围（0-2）
        rare = Math.max(0, Math.min(2, rare));

        // 2. 全局判定：该稀有度积极藏品已拿完 → 降级/返回垃圾
        if (Statistics.hasAllRarenessProp(rare, 0)) {
            return rare != 0 ? randomPropA(rare - 1, noChaotic) : new Trash();
        }

        Prop prop = null;
        int positiveSize = 0;
        int chaoticSize = 0;

        // 3. 根据稀有度获取对应池子长度（排除混沌池如果noChaotic=true）
        switch (rare) {
            case 1:
                positiveSize = Statistics.propPositive1.size();
                chaoticSize = noChaotic ? 0 : Statistics.propChaotic1.size();
                break;
            case 2:
                positiveSize = Statistics.propPositive2.size();
                chaoticSize = noChaotic ? 0 : Statistics.propChaotic2.size();
                break;
            case 0:
            default:
                positiveSize = Statistics.propPositive0.size();
                chaoticSize = noChaotic ? 0 : Statistics.propChaotic0.size();
                break;
        }

        // 4. 兜底：总长度为0 → 返回垃圾（避免越界）
        int totalSize = positiveSize + chaoticSize;
        if (totalSize == 0) {
            return rare != 0 ? randomPropA(rare - 1, noChaotic) : new Trash();
        }

        // 5. 修正随机数范围：[0, totalSize) 左闭右开，不会越界
        int index = Random.Int(totalSize);

        // 6. 根据索引选择藏品（先积极池，后混沌池）
        switch (rare) {
            case 1:
                if (index < positiveSize) {
                    prop = Statistics.propPositive1.get(index);
                    Statistics.propPositive1.remove(index);
                } else {
                    index -= positiveSize;
                    prop = Statistics.propChaotic1.get(index);
                    Statistics.propChaotic1.remove(index);
                }
                break;
            case 2:
                if (index < positiveSize) {
                    prop = Statistics.propPositive2.get(index);
                    Statistics.propPositive2.remove(index);
                } else {
                    index -= positiveSize;
                    prop = Statistics.propChaotic2.get(index);
                    Statistics.propChaotic2.remove(index);
                }
                break;
            case 0:
            default:
                if (index < positiveSize) {
                    prop = Statistics.propPositive0.get(index);
                    Statistics.propPositive0.remove(index);
                } else {
                    index -= positiveSize;
                    prop = Statistics.propChaotic0.get(index);
                    Statistics.propChaotic0.remove(index);
                }
                break;
        }

        // 7. 兜底：如果prop仍为null（极端情况）→ 降级/返回垃圾
        return prop != null ? prop : (rare != 0 ? randomPropA(rare - 1, noChaotic) : new Trash());
    }

    // 抽消极+混沌藏品（B类）
    public static Prop randomPropB(boolean noChaotic) {
        return randomPropB(0, noChaotic);
    }

    public static Prop randomPropB(int rare, boolean noChaotic) {
        // 1. 限制稀有度范围（0-2）
        rare = Math.max(0, Math.min(2, rare));

        // 2. 全局判定：该稀有度消极藏品已拿完 → 降级/返回垃圾
        if (Statistics.hasAllRarenessProp(rare, 1)) {
            return rare != 0 ? randomPropB(rare - 1, noChaotic) : new Trash();
        }

        Prop prop = null;
        int negativeSize = 0;
        int chaoticSize = 0;

        // 3. 根据稀有度获取对应池子长度（排除混沌池如果noChaotic=true）
        switch (rare) {
            case 1:
                negativeSize = Statistics.propNegative1.size();
                chaoticSize = noChaotic ? 0 : Statistics.propChaotic1.size();
                break;
            case 2:
                negativeSize = Statistics.propNegative2.size();
                chaoticSize = noChaotic ? 0 : Statistics.propChaotic2.size();
                break;
            case 0:
            default:
                negativeSize = Statistics.propNegative0.size();
                chaoticSize = noChaotic ? 0 : Statistics.propChaotic0.size();
                break;
        }

        // 4. 兜底：总长度为0 → 返回垃圾（避免越界）
        int totalSize = negativeSize + chaoticSize;
        if (totalSize == 0) {
            return rare != 0 ? randomPropB(rare - 1, noChaotic) : new Trash();
        }

        // 5. 修正随机数范围：[0, totalSize) 左闭右开，不会越界
        int index = Random.Int(totalSize);

        // 6. 根据索引选择藏品（先消极池，后混沌池）
        switch (rare) {
            case 1:
                if (index < negativeSize) {
                    prop = Statistics.propNegative1.get(index);
                    Statistics.propNegative1.remove(index);
                } else {
                    index -= negativeSize;
                    prop = Statistics.propChaotic1.get(index);
                    Statistics.propChaotic1.remove(index);
                }
                break;
            case 2:
                if (index < negativeSize) {
                    prop = Statistics.propNegative2.get(index); // 原报错行171修复
                    Statistics.propNegative2.remove(index);
                } else {
                    index -= negativeSize;
                    prop = Statistics.propChaotic2.get(index);
                    Statistics.propChaotic2.remove(index);
                }
                break;
            case 0:
            default:
                if (index < negativeSize) {
                    prop = Statistics.propNegative0.get(index);
                    Statistics.propNegative0.remove(index);
                } else {
                    index -= negativeSize;
                    prop = Statistics.propChaotic0.get(index);
                    Statistics.propChaotic0.remove(index);
                }
                break;
        }

        // 7. TerrorDoll 特殊处理（保留原有逻辑）
        if (prop instanceof TerrorDoll && Random.Float() > 0.75f) {
            prop = new TerrorDollB();
        }

        // 8. 兜底：如果prop仍为null → 降级/返回垃圾
        return prop != null ? prop : (rare != 0 ? randomPropB(rare - 1, noChaotic) : new Trash());
    }
}