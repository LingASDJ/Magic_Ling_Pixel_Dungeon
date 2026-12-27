package com.shatteredpixel.shatteredpixeldungeon.ui.changelist.mlpd;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.PaswordBadges;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.gold.MayFlySprite;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.gold.TribemanOldSprite;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.lb.RivalSprite;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.PinkLingSprite;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.NetIcons;
import com.shatteredpixel.shatteredpixeldungeon.effects.PasswordBadgeBanner;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.KingBag;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.MolotovCocktail;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfDragonKing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.GhostLingElixir;
import com.shatteredpixel.shatteredpixeldungeon.items.props.ArmorScalesOfBzmdr;
import com.shatteredpixel.shatteredpixeldungeon.items.props.BottleWraith;
import com.shatteredpixel.shatteredpixeldungeon.items.props.BrokenBone;
import com.shatteredpixel.shatteredpixeldungeon.items.props.BrokenRing;
import com.shatteredpixel.shatteredpixeldungeon.items.props.CatGirlCosplay;
import com.shatteredpixel.shatteredpixeldungeon.items.props.DeadOrAlive;
import com.shatteredpixel.shatteredpixeldungeon.items.props.DeliciousRecipe;
import com.shatteredpixel.shatteredpixeldungeon.items.props.Dirt_KnifeStand;
import com.shatteredpixel.shatteredpixeldungeon.items.props.DreamSeed;
import com.shatteredpixel.shatteredpixeldungeon.items.props.FaintGlimmer;
import com.shatteredpixel.shatteredpixeldungeon.items.props.FreeCrack;
import com.shatteredpixel.shatteredpixeldungeon.items.props.HeartOfCrystalFractal;
import com.shatteredpixel.shatteredpixeldungeon.items.props.HellButterfly;
import com.shatteredpixel.shatteredpixeldungeon.items.props.KillEye;
import com.shatteredpixel.shatteredpixeldungeon.items.props.KnightStabbingSword;
import com.shatteredpixel.shatteredpixeldungeon.items.props.Monocular;
import com.shatteredpixel.shatteredpixeldungeon.items.props.NoteOfBzmdr;
import com.shatteredpixel.shatteredpixeldungeon.items.props.PortableWhetstone;
import com.shatteredpixel.shatteredpixeldungeon.items.props.PureRouge;
import com.shatteredpixel.shatteredpixeldungeon.items.props.RapidEarthRoot;
import com.shatteredpixel.shatteredpixeldungeon.items.props.StarDust;
import com.shatteredpixel.shatteredpixeldungeon.items.props.WenStudyingPaperOne;
import com.shatteredpixel.shatteredpixeldungeon.items.props.YanStudyingPaperOne;
import com.shatteredpixel.shatteredpixeldungeon.items.props.YanStudyingPaperTwo;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAggression;
import com.shatteredpixel.shatteredpixeldungeon.items.thanks.CelestialBrush;
import com.shatteredpixel.shatteredpixeldungeon.items.thanks.DistressSignalNesting;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfAnmy;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfGodIce;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WashCrime;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.AikeLaier;
import com.shatteredpixel.shatteredpixeldungeon.scenes.ChangesScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ATRISprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.AoReadyDragonSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ArchettoSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BloodsSwarmSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ButcherSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ChocoSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ClearElemtGuardGirlSprites;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CrabSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CrivusStarFruitsSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DM111Sprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DeadEyeSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DogDogMusicSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DwarfSoliderSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ElementalSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.FireCrystalSprites;
import com.shatteredpixel.shatteredpixeldungeon.sprites.FodderSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GhoulPlusSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GiantFlowerSlimeSprites;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GuardCapitalSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.KusumiMagicGirlSprites;
import com.shatteredpixel.shatteredpixeldungeon.sprites.KusumiSprites;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MageHandSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MiniSakaFishBossSprites;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MoonCatSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MorpheusSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MyCoreHeartSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.NyarlathotepSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.PeachGodStateSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.PumkingBomberSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RedNecromancerSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SRPDHBLRTT;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ShopkKingSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ShopkeeperSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ShubNiggurathSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SliceGirlSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SpawnereEvilSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.TowerMachineSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.VeryColdRatSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WarlockHeadSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WhiteGirlSprites;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WispSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.YogSoulSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.ui.changelist.ChangeButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.changelist.ChangeInfo;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class vm0_9_X_Changes {

    public static void addAllChanges(ArrayList<ChangeInfo> changeInfos) {
        add_V0996_Changes(changeInfos);
        add_V0990_Changes(changeInfos);
        add_V0980_Changes(changeInfos);
        add_V0970_Changes(changeInfos);
        add_V0961_Changes(changeInfos);
        add_V0960_Changes(changeInfos);
        add_V0950_Changes(changeInfos);
        add_V0948_Changes(changeInfos);
        add_V0945_Changes(changeInfos);
        add_V0942_Changes(changeInfos);
        add_V0940_Changes(changeInfos);
        add_V0931_Changes(changeInfos);
        add_V0925_Changes(changeInfos);
        add_V0920_Changes(changeInfos);
        add_V0915_Changes(changeInfos);
        add_V0910_Changes(changeInfos);
        add_V0900_Changes(changeInfos);
    }

    public static void add_V0996_Changes(ArrayList<ChangeInfo> changeInfos ) {

        ChangeInfo changes = new ChangeInfo("敬请期待-失落古墓-V1.0.0", true,"");
        changes.hardlight(0xCCCCCC);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(Icons.get(Icons.SHPX), "开篇寄语",
                "由衷感谢大家一路陪伴、支持魔绫像素地牢！\n" +
                        "在前作古堡外传沉淀开发经验后，全新外传篇章企划正式启动——失落古墓。\n\n" +
                        "这座宏伟的哥特式陵寝曾矗立地表，却因一场浩劫深埋地底。永恒无光的死寂圣堂、布满裂痕的石廊间，亡魂与畸变怪物四处游荡，深埋地下的真相等待冒险者前来发掘。\n\n该内容即将在1.0正式上线"));

        changes.addButton(new ChangeButton(HeroSprite.avatar(HeroClass.SPELLSWORD, 8), "新登场英雄：魔剑士",
                "全新可玩英雄，将随同冒险者一同深入危机四伏的失落古墓，并肩对抗地底亡灵。"));

        changes.addButton(new ChangeButton(new Image(Assets.Environment.TILES_PLACE, 48, 80, 16
                , 16), "场景美术",
                "为本篇外传量身打造全套古墓像素美术资源：\n" +
                        "整体采用冷灰幽蓝的哥特像素画风，极致渲染永不见天日的地底陵寝压抑氛围，敬请期待古墓外传章节。"));

        changes.addButton(new ChangeButton( new WispSprite(), "古墓章节专属怪物",
                "失落古墓区域将实装若干区域独有的死灵敌人，以及多个新Boss\n" +
                        "敬请期待古墓外传章节，更多未知敌人后续逐步披露。"));

        changes.addButton(new ChangeButton(Icons.get(Icons.AUDIO), "全新配乐",
                "整个失落古墓篇章拥有全新音乐，烘托地底古墓孤寂阴森的探索氛围。"));

        changes = new ChangeInfo("v0.9.9.6", true, "");
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "new"), false, null);
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(Icons.get(Icons.LANGS), ("语言更新：英文"),
                ("英文翻译更新，目前覆盖率为95%，感谢英文翻译组团队。")));

        changes.addButton(new ChangeButton(Icons.get(Icons.NEWS), ("轮播新闻"),
                ("现在MLPD支持轮播新闻，轮播为实时检测，有合适的轮播将出现在游戏界面上。")));

        changes.addButton(new ChangeButton(new Image(new PinkLingSprite()), ("每日狩猎v0.2"),
                ("每日挑战调整优化，鉴于近期挂哥在每日挑战上满天飞，经过评估，对每日挑战进行以下调整。\n\n" +
                        "1.每日挑战现在实时追查玩家的各种行为\n" +
                        "2.每日挑战现在新增举报按钮\n" +
                        "3.每日挑战新增封禁效果，举报板")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.CHALLANEESICON_17), ("挑战改进:孤城迷境"),
                ("现在孤城也可返程，拒绝奈亚的返程邀请即可。")));

        Image img = new Image(Assets.Sprites.XMAS);
        img.frame(0, 0, 26, 21);
        img.scale.set(0.8f);
        changes.addButton(new ChangeButton(img, "新皮肤：雪夜猎礼",
                "圣诞夜的密林落了雪，松枝间亮着暖灯，远处有铃音轻轻响。精灵女猎手换上绯红冬装，戴上鹿角头饰，金发蓝眸映着雪光与灯火。今晚她收起猎手的警觉，只在星光和雪色里，安静地过自己的圣诞夜。\n\n" +
                        "获得方式：完成Choco的特定任务，限时活动，活动结束后将在下个版本以_1225_钴币常驻"));

        changes.addButton(new ChangeButton(new ChocoSprite(), "Choco 限时委托",
                "完成Choco的限时任务，获得特殊服装。"));

        MorpheusSprite mp = new MorpheusSprite();
        mp.scale.set(PixelScene.align(0.6f));
        changes.addButton(new ChangeButton(mp, "墨菲斯登场演出",
                "重做古堡二结局墨菲斯登场,台本与标题演出。\n\n" +
                        "优化 Boss 战开场与流程的稳定性。"));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "changes"), false, null);
        changes.hardlight(CharSprite.WARNING);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(Icons.get(Icons.DISPLAY), "对话与界面优化",
                "_-_ 多分支对话统一接口：选择项直接在对话框内显示，选择期间不会误关对话\n" +
                        "_-_ 查种器退出按钮与返回逻辑修复\n" +
                        "_-_ 新增双形态皮肤控制器\n" +
                        "_-_ 部分界面迭代优化"));

        changes.addButton(new ChangeButton(new ButcherSprite(), "古堡怪物数据优化",
                "之前的古堡怪物闪避和命中数值有点异常，现在全部修正：\n" +
                        "- 见习魔女-命中： 40，闪避： 20\n" +
                        "- 电锯狂人-命中： 35，闪避： 25\n" +
                        "- 姜饼人-命中： 30，闪避： 30\n" +
                        "- 残梦魔偶-命中： 32，闪避： 28\n" +
                        "- 南瓜姜饼人-命中： 35，闪避： 35\n" +
                        "- 吸血鬼-命中： 29，闪避： 36"));

        changes.addButton(new ChangeButton(new Image(Assets.Sprites.SPINNER, 144, 0, 16, 16), Messages.get(ChangesScene.class, "bugfixes"),
                "V0.9.9.6：\n\n" +
                        "_-_ 修复背包循环引用导致的无限卡死问题\n" +
                        "_-_ 修复拟态王被牧笛重击等高额伤害跳过阶段直接击杀的问题\n" +
                        "_-_ 修复污泥浸染 效果 叠加后图标过长的问题\n" +
                        "_-_ 修复查种器退出按钮被上层窗口遮挡及种子分析弹窗关闭后的空指针崩溃\n" +
                        "_-_ 修复墨菲厄斯 Boss 战斗/开场/NPC 交互的多处空指针与状态防护缺失\n" +
                        "_-_ 修复墨菲厄斯 开场在场景切换后可能结束的异常\n" +
                        "_-_ 修复终焉燃烧回合减半的异常 之前实际是7.5回合 现在是15回合了\n" +
                        "_-_ 修复悲情法典，晨星的文本错误\n" +
                        "_-_ 修复流逝附魔生效异常的问题\n" +
                        "_-_ 修正掣君无刃图标显示异常\n" +
                        "_-_ 修复连击选择目标时空指针崩溃\n" +
                        "_-_ 修复回合盘退出重进被清零"));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "buffs"), false, null);
        changes.hardlight(Window.G_COLOR);
        changeInfos.add(changes);

        Image s =new Image(new DwarfSoliderSprite());
        s.scale.set(PixelScene.align(0.8f));
        changes.addButton(new ChangeButton(s, ("矮人将军调整"),
                "矮人将军的无用之盾 改为 破甲"));
    }

    public static void add_V0990_Changes(ArrayList<ChangeInfo> changeInfos ) {
        ChangeInfo changes = new ChangeInfo("v0.9.9.0-5", true, "");
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "new"), false, null);
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(Icons.get(Icons.LANGS), ("语言更新：英文"),
                ("英文翻译更新，目前覆盖率为99.08%，感谢英文翻译组团队。")));

        changes.addButton(new ChangeButton(Icons.get(Icons.LANGS), ("语言更新：繁体中文"),
                ("来自Sotis的繁体中文已经更新\n\n当前繁体中文语言包版本：2026/12/13")));

        changes.addButton(new ChangeButton(Icons.get(Icons.DISPLAY_PORT), ("主界面大迭代"),
                ("_-_ 主界面变为可实时试玩的演示世界：AI 自动演示，长按屏幕即可接管\n\n" +
                        "_-_ 试玩中可上下楼、跳楼，死亡自动换新地图，全程不写入真实存档\n\n" +
                        "_-_ 演示英雄随楼层成长，装备与资源逐层增加，第 10 层固定挑战天狗\n\n" +
                        "_-_ 各职业拥有专属演示 AI：法师施法、女猎手远程、盗贼潜行伏击、决斗家武技\n\n" +
                        "_-_ 主界面按钮重新布局，适配手机横竖屏，并新增排行榜、徽章、存档、查种等入口")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.BLOOD_DAGGER), ("新武器：汲血短刀"),
                ("二阶，力量需求12\n" +
                        "初始2-15，成长1-3\n" +
                        "在造成伤害后，武器的攻击距离将增加，持续（5+等级）回合。在时长内再次造成伤害会刷新持续时间并且叠加1层，最多叠加3层。层数越多，攻击距离就越长。\n" +
                        "拥有将血液用于构筑于自身的独特特性。\n"),(
                "武技：献血。\n" +
                        "失去5点生命与1点充能，立刻使这把武器的攻击距离增长至满。")));

        changes.addButton(new ChangeButton(PasswordBadgeBanner.image(PaswordBadges.Badge.DEMO_CLEAR.image), ("新隐藏徽章：镜面虚影"),
                ("在主界面演示中亲手清空一整层地牢。")));

        changes.addButton(new ChangeButton(Icons.get(Icons.DISPLAY_LAND), ("材质包系统：V1.5"),
                ("_-_ 材质包界面新增「材质包生成器」：选择图片即可快速生成材质包，桌面版可使用\n\n" +
                        "_-_ 新增「材质包编辑器」：可修改材质包名称、版本、作者、描述，替换图标，添加、替换或删除纹理，桌面版可使用\n\n" +
                        "_-_ 材质包支持局部替换（patches）：只替换贴图中的指定区域，无需整张重画，桌面版可使用")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.TWO_STICK), ("新武器：双拐"),
                ("二阶，力量需求12\n" +
                        "初始2-10，成长1-2\n" +
                        "这是一把比较快的武器。\n" +
                        "挥舞起来的话会越来越顺手，受到其他改变攻击速度效果的影响翻倍。\n"),(
                "武技：重砸。\n" +
                        "消耗2点充能，使目标麻痹（4+等级）回合。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.MAGNETI_HAR), ("新武器：磁震锤"),
                ("三阶，力量需求14\n" +
                        "初始3-20，成长1-4\n" +
                        "在攻击命中时，额外触发（2+等级/3）次目标所拥有的伤害类负面效果，如果那些效果带有回合数，则回合数同样削减。\n" +
                        "你很确定这柄高速振动的锤子能给敌人造成某些更严重的影响。\n"),(
                "武技：共振。\n" +
                        "消耗3点充能，以自身为中心扩散出一圈巨大的冲击波，造成（1+0.2*等级）倍物理伤害并击退敌人1格。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.ELECT_FLAIL), ("新武器：电刑链枷"),
                ("三阶，力量需求14\n" +
                        "初始4-25，成长1-5\n" +
                        "这把武器较为不精准，且无法用来偷袭。可以切换到通电模式：攻击造成可在一格内传导的电击伤害，但不再接受影响物理伤害的效果。\n" +
                        "似乎可以通电……\n"),(
                "武技：召雷。\n" +
                        "开启（5+等级）回合的召雷状态。召雷状态下，每次魔杖射击都会附带一道电流，伤害如同武器伤害，并消耗1点充能。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SERRATEDRUNE_SWORD), ("新武器：锯齿符文剑"),
                ("四阶，力量需求16\n" +
                        "初始4-25，成长1-5\n" +
                        "这把武器的攻击会附带伤害值20%的流血，附魔强度会增幅流血值。\n" +
                        "这把剑上布满了危险的锋锐锯齿，可以想象到会给别人带来多么严重的撕裂创伤。\n"),(
                "武技：锯齿切割。\n" +
                        "消耗1点充能，使已经流血的目标失明、麻痹、残废、迟缓（5+等级）回合。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.LANCE), ("新武器：骑枪"),
                ("四阶，力量需求16\n" +
                        "初始4-24，成长1-4\n" +
                        "攻击距离2。每格移动都会获取1层蓄力，使此武器的伤害和精准增加1%（最多100层）。在非移动状态下每经过1回合后，层数减半。\n" +
                        "可以随移动来蓄力，给予敌人强力的突刺一击。\n"),(
                "武技：蓄势。\n" +
                        "消耗1点充能立刻获取33层蓄力，并且下一次攻击可以额外跳跃至多（1+0.2*等级）格。")));


        changes.addButton(new ChangeButton(Icons.get(Icons.LIBGDX), ("LibGDX Shader 着色器"),
                ("现在魔绫支持 Shader 渲染，这代表今后将会有更多的效果可以制作，例如画面扭曲，画面撕裂等高级渲染效果。")));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "changes"), false, null);
        changes.hardlight(CharSprite.WARNING);
        changeInfos.add(changes);

        Image img = new Image(Assets.Sprites.GALAXYLINK);
        img.frame(0, 0, 26, 17);
        img.scale.set(0.8f);
        changes.addButton(new ChangeButton(img, ("新皮肤：群星契约"),
                ("万千位面，时序分支无数。其中一线，她卜观群星。星宇间迷途之人茫茫，她以圣女祝福，引渡灵魂，指引归处。\n\n获得方式：在0层皮肤商人处购买，售价5000钴币，之前购买过 颐莲梅錵 三皮的，也会自动免费升级。")));

        changes.addButton(new ChangeButton(Icons.get(Icons.PREFS), ("杂项优化"),
                ("_-_ 物品界面现在在超出高度后可以滚动\n" +
                        "_-_ 部分UI迭代优化，部分素材迭代更新\n" +
                        "_-_ 左方侧边栏现在仅在0层显示\n" +
                        "_-_ 部分材质包迭代优化")));


        changes.addButton(new ChangeButton(new Image(new PinkLingSprite()), ("多人联机 & 每日挑战"),
                ("_-_ 客户端进入每日挑战前强制联网校验；个人主页/榜单详情展示可复制的 UUID\n" +
                        "_-_ 现在可以根据UUID封禁违规玩家，并携带封禁原因")));

        changes.addButton(new ChangeButton(new DogDogMusicSprite(), ("犬罗调整"),
                ("犬罗部分对话调整并新增10条对话。")));

        changes.addButton(new ChangeButton(new Image(Assets.Sprites.SPINNER, 144, 0, 16, 16), Messages.get(ChangesScene.class, "bugfixes"),
                ("V0.9.9.0：\n\n" +
                        "_-_ 修复了荆棘斗篷诅咒情况下的流血施加逻辑异常（任何非英雄来源的伤害都会造成英雄流血 但实际上应该是仅当英雄受到非英雄来源的伤害时会造成英雄流血）\n" +
                        "_-_ 修复了卡戎的船桨、轻音铃铛、铲子、商人佩剑、树痕的文本导致未鉴定的武器等级可以被推出的问题\n" +
                        "_-_ 修复了莫洛托夫鸡尾酒可被转化为炼金能量的问题\n" +
                        "_-_ 修复了狂暴铠甲天赋导致嗜血荆棘伤害归零的问题\n" +
                        "_-_ 修正药水癔症的文本错误\n" +
                        "_-_ 修复核子可乐错误的不给予磷火审判buff的bug"),
                (
                        "_-_ 修复了Bzmdr的“礼物”的加移速效果对玩家生效的异常\n" +
                        "_-_ 修复了烈阳法杖必定挂灵魂标记的异常\n" +
                        "_-_ 修复磷焰，霜殇，惧风法杖挂灵魂标记的低概率异常\n" +
                        "_-_ 现在在睡觉时玩家视野中出现怪物时也会自然醒来\n" +
                        "_-_ 修复了抢劫时的双魔女，突变烟雾体会隔着生物也能攻击玩家的异常\n" +
                        "_-_ 修复了巨型精英增益效果（英雄/敌人）均可以透过生物攻击敌人"),
                (
                "_-_ 修复了商店刷新戒指时发生的内部实例化某只戒指失败并触发空指针的崩溃\n" +
                "_-_ 修复矮人将军剧情完成标记与地图粒子视觉效果共用配置键导致的设置页面修改粒子效果后 20-A 层让后续对话尚未完成的异常\n" +
                "_-_ 修复“幽寂祝福-降神”存在时，玩家可以通过一些方式恢复生命值的异常\n" +
                "_-_ 修复丛林毒刺的普攻错误的不叠加而是刷新中毒层数的异常\n" +
                "_-_ 修复法师之手装备过的法杖卸下后在玩家背包不恢复充能的异常\n" +
                "_-_ 修复拳击架势可以异常获取武器特效的异常\n" +
                        "_-_ 修复索敌附魔铃铛最远攻击距离，不能触发铃铛特殊攻击")));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "buffs"), false, null);
        changes.hardlight(Window.G_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton( new Image(Assets.Interfaces.HERO_ICONS,48,0,16,16), ("噬魂少女-加强"),
                ("新增天赋：\n\n" +
                        "恶魔瘟疫：带有灵魂标记的单位死亡时，对3*3/5*5/7*7内的所有单位施加灵魂标记，并使你下一次触发标记时，效果变为原本的150/200/250%。这个效果至多存储两次。"), (
                "灵魂分食（增强）\n" +
                        "在原基础上，其他友军造成的伤害有（伤害值*0.33/0.66/1）%概率对受伤者施加灵魂标记。\n\n" +
                        "怨灵爪牙（增强）\n" +
                        "在原基础上，所有友军造成的伤害提高至原本的120/140/160%。")));

        changes.addButton(new ChangeButton( new TalentIcon(Talent.ARCANE_CORRECTION), ("战斗巫女-加强"),
                ("盈能屏障（增强）\n\n" +
                        "战斗巫女在使用满充能的法杖时，其上的每级升级都会为战斗巫女提供1/2/3点奥术护盾（原0.67/1.33/2），老魔杖也可以触发这个效果并且在触发时获得双倍护盾值。"), (
                "新增第3天赋：魔能矫正：\n\n" +
                        "魔能矫正：\n使用法杖后，战斗巫女接下来4/6/8回合内就会获得+10/20/30精准，重复触发时刷新持续时间并叠加效果数值，最高叠加到20/40/60点。通过老魔杖施法时，可以额外叠加1次效果。")));

        changes.addButton(new ChangeButton( new Image(Assets.Interfaces.HERO_ICONS,32,0,16,16), ("敕灵天女-加强"),
                ("法师之手现在在没有战斗时就会像虹卫那样随时待命，当发生战斗时法师之手就会自主出现进行协同战斗。\n\n" +
                        "协同施法由玩家指定目标改为本次施法命中的目标进行攻击。（如果一次施法命中多个目标，优先对最靠左且最靠上的目标进行施法，如果目标已死亡，则位置顺延一位）不消耗回合的施法行为和持续性法杖不会触发追加施法。\n\n" +
                        "法师之手的法力护盾由只有法师之手受伤时触发改为你或法师之手受伤时都会触发，如果充能降为0则法师之手消散，进入(消散时装备的法杖最大充能数)回合冷却。\n" +
                        "法师之手免疫来自敕灵天女自身的伤害。"), (
                "灵能步伐（加强）\n" +
                        "施加的极速回合由1/2/3提升至2/3/4，冷却由30/25/20降低至25/20/15\n\n"), (
                "循环往复（增强）\n" +
                        "法师之手每因施法或法力护盾消耗4点充能，为敕灵天女提供2/4/6回合法杖充能效果。\n\n" +
                        "双重存在(增强)\n" +
                        "+1:法师之手每次施法后你可以不消耗回合释放1次任意法杖。\n" +
                        "+2:法师之手进入冷却时，为你身上所有的法杖回复(0.15*冷却时间)点充能，并为你提供(6*冷却时间)奥术护盾。\n" +
                        "+3:法师之手免疫负面效果。\n\n" +
                        "灵能加速（增强）\n" +
                        "法师之手上的法杖获得额外50/100/150%充能速度。当法师之手对你进行掩护时，你的所有法杖视为拥有+0/1/2等级，直到你下一次施法结束。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SAD_MAGIC_BOOK), ("悲情法典"),
                ("基础鉴定概率上调至20%")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.MORNING_STAR), ("晨星"),
                ("晨星造成的debuff序列现在变为虚弱、易伤、失明、麻痹")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.VOID_SWORD), ("虚空剑/断生者"),
                ("断生者、虚空剑伤害成长增加0-1")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.DIEDCROSSBOW), ("传说武器大调整"),
                ("全局调整：\n\n" +
                        "_-_ 为所有传说武器增加全局击杀计数\n" +
                        "_-_ 小幅上调森林弩 2.8F提升至3.25F & 重型弩炮 1.5F提升至2.25F 的生成权重\n\n" +
                        "重型弩炮：\n" +
                        "_-_ 主动技能：战术扇形爆炸弩炮更名为战术爆破，效果改为对5*5内一次性造成与面板相符的必定伤害，随后击退爆炸范围内的目标lv格（上限8，最外圈的敌人距离减半)。战术爆破冷却时间固定为50,\n" +
                        "新增被动：\n" +
                        "_-_ 每次飞镖命中或落地时对3*3范围内的所有单位造成战术爆破20~40%的爆炸伤害。\n" +
                        "_-_ 重型弩炮射出的飞镖可以贯穿敌人，无视50%防御。"),
                ("红魔大剑：\n\n" +
                        "进入新一层时召唤红魔守卫和火把红魔守卫各1个（仅限本层)，不装备红魔大剑时会被红魔守卫无差别攻击（而不是卸下时死亡)。\n" +
                        "红魔大剑主动效果改为：回复场上红魔守卫所有生命值（如果数量不足则补齐缺的），并使自身获得魔幻效果持续10回合。\n" +
                        "魔幻：持续期间所有红魔守卫的攻击变为真实伤害且必定命中，自身免疫所有物理伤害，直接造成的最终魔法伤害增加lv~2*Lv。持续期间场上每有1个单位死亡，持续时间增加5回合，冷却时间增加10回合，冷却时间初始10回合，持续时间结束后开始进入冷却。\n" +
                        "红魔守卫调整：生命值23+（你的力量/2-16）+3*lv，攻击2+lv～10+2*lv（远程翻倍），防御1+0.5*lv～3+1.25*lv（远程减半），精准闪避均为13+2.25*lv（向上取整），近战守卫攻击会给予敌人1.2^（lv+1）回合狂乱（向上取整），远程守卫攻击会给予敌人相同时长的幻惑。"),
                ("_-_ 森林弩：飞镖在命中时为视野内的所有盟友（不包含英雄）回复3+Iv点生命。\n\n" +
                        "_-_ 肃杀：移除吸血，伏击修正改为85~115%。\n\n" +
                        "_-_ 月刃：攻击延迟调整为0.5，成长提升至1~3.5，月刃获得25~100%伏击修正，月刃的攻击对携带冻伤的敌人总是触发伏击修正。招架附魔改为在攻击后一定提供（无论是否命中）不可叠加的6+1v点护盾\n\n" +
                        "_-_ 清道夫：第二特效修改为生命值越高造成的伤害越高，最大33%，34%生命值及以下时失去该增幅。\n" +
                        "_-_ 第三特效修改为可同时命中攻击范围内的所有敌人，对主目标以外的敌人仅造成75%伤害。\n\n" +
                        "_-_ 糯米大剑：糯米大剑成长固定为 1-2，糯米大剑额外造成lv*当前饱腹值的1%（向下取整）伤害，拥有饱腹buff时变为lv*当前饱腹值的1.5%，轻度饥饿时变为lv*当前饱腹值的0.5%，极度饥饿时不生效。")));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "nerfs"), false, null);
        changes.hardlight(Window.R_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new Image(Assets.Interfaces.HERO_ICONS,32,16,16,16), ("片影惊鸿"),
                ("片影惊鸿的伤害加成buff改成最高叠加3层叠加，满层后再触发则刷新持续时间")));

        changes.addButton(new ChangeButton(new MayFlySprite(), ("蜉蝣移除"),
                ("由于该生物造成卡死，经验证后不太好修复，且在金蝶模式中没有太大威胁，现移除。")));
    }

    public static void add_V0980_Changes(ArrayList<ChangeInfo> changeInfos ) {

        ChangeInfo changes = new ChangeInfo("v0.9.8.0-1", true, "");
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "new"), false, null);
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(NetIcons.get(NetIcons.PLAYERS), ("多人联机 v0.2"),
                ("…地牢的门从来不止为一个人打开。\n\n" +
                        "当另一支火把在走廊尽头亮起，你会知道——这一次，深渊里还有同行者。\n\n" +
                        "愿你们的火把，在同一座地牢里能够照亮彼此。\n" +
                        "\n" +
                        "——联机功能开发者：knox"),
                        (
                        "一、在大厅相遇\n\n" +
                        "从标题界面点击「联机」，即可进入联机大厅。\n" +
                        "想当房主的人点击右上角「开房」，服务器会分配一个六位房间号；\n" +
                        "把房间号告诉同伴，他们点「加入房间」输入即可，也可以直接点击列表里的房间加入；\n房主还可以设置密码来上锁房间。\n" +
                        "一个房间最多容纳四人：一名房主，三名访客。"),
                ("二、出发之前\n\n" +
                 "「个人设置」里可以修改名字、查看自己的身份标识与历史最高分，并佩戴最多三枚徽章。徽章页会列出你已解锁的全部徽章，点击徽章可以查看说明。房间里的同伴也能看到你的徽章与最高分。\n\n" +
                 "房主在房间里选择存档：可以继续一段已有的冒险，也可以在原版新建界面里配置职业、种子与挑战，再回到房间。\n\n" +
                 "访客需要选择自己的英雄。若你在这个世界已有英雄，系统会直接沿用；如果没有，则需要先选一个职业。每位访客的英雄与背包完全独立。\n\n" +
                 "房主点下「开始游戏」或「继续对局」后，房间里的同伴会一起进入地牢。"),(
                        "三、在地牢里\n\n" +
                        "队友会以同行者的形象出现在同一层。只有当你与对方互相在视野内时，才能看见彼此的身影；走出视野，身影便隐入黑暗。\n\n" +
                        "位置、所在楼层与血量会实时同步。背包、装备、快捷栏和天赋则各归各人所有，互不影响。\n\n" +
                        "目前版本中，怪物、战斗与地面掉落由各自的世界独立结算；你们同步的是位置、血量、聊天与联机事件，以及按世界种子保存的个人进度。\n\n" +
                                "所以，队友不会替你打怪，也不会与你争抢同一件战利品——但你们可以互相报点、提醒危险，在同一座地牢里并肩前行。"),(
                                "四、指令技巧\n\n" +
                                "A.聊天\n" +
                                "按 T 键，或点击聊天按钮，可以打开聊天窗口。房间与对局共用同一个聊天窗，保留本次会话最近两百条消息；离开房间或断开连接后会清空。"+
                                "房间里有房间日志，对局中左上角会有联机日志，显示最近的聊天与联机事件；\n" +
                                "左下角则仍是原本的游戏事件栏。\n" +
                                "B.指令\n" +
                                "/list　查看当前队伍：职业、名字、血量、所在层与延迟。点击任意玩家，可以查看对方的英雄详情——天赋、装备、状态与物品。 用\n" +
                                "放大镜点击队友的身影，也能打开同样的详情。\n" +
                                "/kick 玩家名　房主可用，将一名玩家请离房间。\n" +
                                "/op 玩家名、/dop 玩家名　房主可用，授予或撤销管理员。管理员也可以使用 /kick。\n"),(
                                "五、轮回再战\n\n" +
                                "有玩家倒下时，所有人都会看到播报。\n\n" +
                                "房主倒下时，同伴会收到消息并等待。房主开启新一局后，同伴会跟随进入新的世界；若这是一个新的世界种子，就需要重新选择职业。\n\n" +
                                "从菜单里可以回到房间。房主点「返回房间」后，同伴也会一同回到房间；在房间里点「继续对局」，便可再次出发。若你已有这个世界的本地进度，也可以先在房间点「进入游戏」，自行出发。\n\n" +
                                "访客退出或重连时，自己的英雄与探索进度会按世界保存。回到同一个世界，就能从上次的位置继续。"),
                ("六、常见问题\n\n" +
                        "看不见队友时，先确认你们是否在同一层，以及是否进入了彼此的视野。\n\n" +
                        "队友暂时不动、不攻击，并不是掉线——当前版本的怪物与战斗由各自的世界结算，队友同步的是位置、血量与消息。\n\n" +
                        "重连后需要重新选择职业，通常是因为房主换了新的世界种子。\n\n" +
                        "手机放后台超过约十五秒可能会掉线，重新加入房间即可继续。")
        ));

        changes.addButton(new ChangeButton(new Image(new PinkLingSprite()), ("新系统：每日狩猎"),
                ("每日挑战正式开放。\n\n" +
                        "1.挑战内容将于北京时间 08:00（UTC 00:00）准时刷新。\n" +
                        "2.非当日完成的游戏同样可以记录成绩并正常上传，但你不能同时开启两次每日挑战。想开启新的挑战你必须先结算旧的每日挑战。\n" +
                        "3.每日挑战的挑战数与难度完全随机，同一日只有第一次挑战分数有效。可以重复进行挑战，但后续的分数不会参与排名。\n" +
                        "4.每日挑战进度达到15层/25层时将得到额外的钴币奖励。竞技榜单分为日榜和周榜。")));


        Image img = new Image(Assets.Sprites.CRIMSON);
        img.frame(0, 0, 28, 22);
        img.scale.set(0.8f);
        changes.addButton(new ChangeButton(img, ("新皮肤：缚命猩红"),
                ("混沌无序笼罩世界，教会计划落空之后，“世界” 把所有人标定为高危实体。她早已不在意这份定论。命运的桎梏锁不住她，她踏猩红而行，亲手撕碎这场缄默的审判。\n\n获得方式：使用 _艾诺琳娜_ 通关任意难度的BossRush(除开发者模式)")));

        changes.addButton(new ChangeButton( new Image(Assets.Interfaces.HERO_ICONS,32,16,16,16), ("极影铃虹-第三转职"),
                ("幽冥猎手：\n\n" +
                        "_-_ 幽冥之力将暗影斗篷强化为幽冥斗篷，其可以提供更强大持久的隐身能力。\n" +
                        "_-_ 相比暗影斗篷，幽冥斗篷每点充能最大持续回合提升至5，且受到神器充能效果时，每回合回复的充能提升至0.5。\n" +
                        "_-_ 幽冥斗篷的使用不再消耗时间。\n\n" +
                        "_-_ 幽冥漫步：\n"+
                        "_-_ +1：幽冥斗篷每点充能提供_6回合隐身_时长\n" +
                        "_-_ +2：幽冥斗篷在装备时提供_12点潜行值_\n" +
                        "_-_ +3：幽冥斗篷在连续消耗至少_2点充能_后，解除使用后_返还1点充能_\n"),(
                        "_-_ 片影惊鸿：\n"+
                        "_+1：_幽冥猎手击杀单位后获得_6%全伤害加成_，持续5回合。若使用近战和投掷武器击杀敌人，则额外获得_2回合隐身_。\n\n" +
                        "_+2：_幽冥猎手击杀单位后获得_9%全伤害加成_，持续5回合。若使用近战和投掷武器击杀敌人，则在+1基础上，额外获得_2回合极速_。\n\n" +
                        "_+3：_幽冥猎手击杀单位后获得_12%全伤害加成_，持续5回合。若使用近战和投掷武器击杀敌人，则在+2基础上，再额外获得_10回合净化屏障_。\n\n" +
                        "伤害加成与持续时间可以无限叠加。"),(
                        "_-_ 血雾掩身：\n"+
                        "_+1：_通过伏击击杀敌人时，将溢出伤害转化为永久护盾，至多累积_15点_。护盾存在时，获得_0~当前护盾值_的防御。\n\n" +
                        "_+2：_通过伏击击杀敌人时，将溢出伤害转化为永久护盾，至多累积_20点_。护盾存在时，获得_0~当前护盾值_的防御。\n\n" +
                        "_+3：_通过伏击击杀敌人时，将溢出伤害转化为永久护盾，至多累积_25点_。护盾存在时，获得_0~当前护盾值_的防御。"),(
                        "_-_ 厉鬼扼喉\n"+
                        "_+1：_伏击时，武器伏击修正提高_10%_。\n\n" +
                        "_+2：_伏击时，武器伏击修正提高_15%_。\n\n" +
                        "_+3：_伏击时，武器伏击修正提高_20%_。\n\n" +
                        "有关于伏击修正的机制，可到地牢探索指南中“伏击”条目查看。")));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "changes"), false, null);
        changes.hardlight(CharSprite.WARNING);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton( new Image(Assets.Interfaces.HERO_ICONS,0,0,16,16), ("狂战领主-天赋重做"),
                (       "_-_ 苦痛刻痕→盛怒反击（重做）\n" +
                        "_-_ 盛怒反击：狂战领主每受到当前区域数-1物理伤害，积累1/2/3%怒气。\n" +
                        "\n" +
                        "_-_ 狂热施法→暴走铠身（重做）\n" +
                        "_-_ 暴走铠身：狂战领主目前每拥有85/70/55%怒气，装备的武器和护甲便视为拥有+1虚拟等级。")));

        changes.addButton(new ChangeButton( new Image(Assets.Interfaces.HERO_ICONS,16,0,16,16), ("角斗之王-天赋优化"),
                (       "娴熟技艺→终极一击（增强）\n" +
                        "终极一击：\n" +
                        "角斗之王在释放终结技时可立刻获得+1/2/3连击数，该天赋还会根据等级提供额外效果。\n" +
                        "+1:释放终结技所需最低连击降低至5。\n" +
                        "+2:释放终结技后，破损纹章的护盾立刻回复至\n" +
                        "最大值。\n" +
                        "+3：释放终结技后，角斗之王获得10回合巨力。\n" +
                        "巨力：你的力量暂时变为原来的2倍。"),
                        ("以战养战（增强）\n" +
                        "若角斗之王在使用战技后的4回合内使用了终结技，角斗之王获得+1/2/3连击与0/1/2回合激素涌动。\n" +
                        "若角斗之王在使用终结技后的4回合内使用了战技，角斗之王获得+1/2/3连击与0/1/2回合激素涌动。\n" +
                        "\n" +
                        "连击预谋（新增）\n" +
                        "当角斗之王发起一次攻击时，如果此时没有连击，则本次攻击角斗之王的连击数额外+1/2/3。")));

        changes.addButton(new ChangeButton( new Image(Assets.Interfaces.HERO_ICONS,32,0,16,16), ("敕灵天女-重做"),
                ("一、废除\n\n" +
                        "_-_ 法师之手控制器的“瞬移”“攻击”\n" +
                        "_-_ 法师之手的近战与自主施法能力\n" +
                        "_-_ 法师之手攻击/受击为敕灵天女施加敌意效果\n" +
                        "_-_ 法师之手的全buff免疫\n"), (
                        "二、新增\n\n" +
                        "_-_ 如果条件允许，法师之手会在敕灵天女施法后对同一目标进行追加施法（不触发魔弹特效），法师之手不会主动索敌目标。\n" +
                        "_-_ 当你获得法杖充能效果时，法师之手上装备的法杖也可以享受效果带来的增益。\n"), (
                        "三、更改\n\n" +
                        "_-_ 法师之手的ai由近战ai更改为跟随ai。\n" +
                        "_-_ 法师之手不再受击传送，而是改为受到伤害时会扣除手上法杖1点充能，如果充能是0的话再次受到伤害则法师之手消散，进入10回合召唤冷却。\n"),(
                        "四、优化\n\n" +
                        "_-_ 法师之手的法杖使用逻辑\n" +
                        "_-_ 重新召唤限制更小，增加召唤失败提示\n" +
                        "_-_ 法师之手的法杖将存储在法师之手控制器中，现在即使法师之手消散后重进存档也不会丢失法杖了")));

        changes.addButton(new ChangeButton(new Image(Assets.Sprites.SPINNER, 144, 0, 16, 16), Messages.get(ChangesScene.class, "bugfixes"),
                ("V0.9.8.0：\n\n" +
                        "_-_ 修复电子烟在装备并卸下后，受影响的动物类敌人会永久的转化为友方单位\n" +
                        "_-_ 修复破碎之环封锁物品时需要花费一回合，这会导致在极端情况下会被一直连击\n" +
                        "_-_ 优化荆棘斗篷红色闪烁强度\n" +
                        "_-_ 修复万事通徽章无法完成战斗巫女\n" +
                        "_-_ 优化查询器查种的种子复制\n"+
                        "_-_ 修复在有人物光效的时候 ，局内切换皮肤会清理不干净光效，导致这些光效被留在原地\n"),(
                        "_-_ 修复艾诺琳娜在使用铲子武技在商人物品上挖出宝箱并打开后可以免费带走下面的商品\n" +
                        "_-_ 修复武道宗师在将轻音铃铛装备到副手再切换到主手时无法触发轻音\n" +
                        "_-_ 修复天界画笔在充能>2时，退出重新存档充能会降低到2\n" +
                        "_-_ 修复29层的与刻耳柏洛斯对话后出现的幽寂在对话完后实际并没有消失，原位置没有人但是可以继续对话，再次对话就会导致崩溃\n" +
                        "_-_ 修复异果无条件自爆\n"),(
                                "_-_ 修复了盗贼T2天赋“地形感知”不能检测魔绫新增隐藏房间的异常\n" +
                                        "_-_ 修复萨卡班甲鱼楼层在极端情况下的无法正常开始游戏\n" +
                                        "_-_ 修复手起刀落天赋部分情况下无效\n"+
                                        "_-_ 修复排行榜分数排序异常，并优化分数显示进行了优化。\n" +
                                        "_-_ 修复藏品总倍率显示与实际结算不一致的问题，每日/周榜同步修正。\n" +
                                        "_-_ 修复联机模式的各种问题\n" +
                                        "_-_ 修复一些罕见错误")));

        changes.addButton(new ChangeButton( new TalentIcon(Talent.PSIONIC_STRIDE), "敕灵天女-天赋重做",
                "多样打击——灵能步伐\n" +
                        "灵能步伐：敕灵天女或法师之手每次施法后，敕灵天女和法师之手均获得1/2/3回合极速。这个效果有30/25/20回合冷却时间。敕灵天女和法师之手可以分别触发一次，同时触发时时长叠加，两者触发的冷却时间独立计算\n" +
                        "\n" +
                        "魔力补偿——循环往复\n" +
                        "循环往复：法师之手每施法4次，为敕灵天女提供1/2/3回合法杖充能效果。\n" +
                        "\n" +
                        "有形之手——双重存在\n" +
                        "双重存在：法师之手每3/2/1次施法后敕灵天女可以不消耗回合释放1次任意法杖。触发该天赋时的施法不会使法师之手追加施法。\n" +
                        "\n" +
                        "魔力汲取——灵能加速\n" +
                        "灵能加速：法师之手上的法杖获得额外50/100/150%充能速度。"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.WAND_HAND_CONTROL), ("法师之手控制器-V2"),
                ("法师之手控制器界面大修，更加直观和好用。")));

        changes.addButton(new ChangeButton(Icons.get(Icons.PREFS), ("杂项优化"),
                ("_-_ 【药水癔症】：缚足药剂不再会在本层存在血色哨位时恢复极速药剂的效果\n" +
                 "_-_ 优化了莲娜与商人之主的部分文本\n" +
                 "_-_ 地牢探索指南中“伏击”条目新增对伏击修正属性的介绍\n" +
                 "_-_ 优化魔法火把的文本标蓝异常\n" +
                        "_-_ 部分UI迭代优化，部分素材迭代更新")));

        changes.addButton( new ChangeButton(new TalentIcon(Talent.BLOODLINE_BOON), "天赋调整",
                "一、排山倒海调整：\n" +
                        "_-_ 排山倒海移至狂战领主专属天赋\n\n" +
                        "二、其他调整\n" +
                        "_-_ 【新】血脉加护：\n" +
                        "蕾零安洁的纹章每回合额外回复1/2/3点护盾，纹章还会增加4/8/12点护盾上限。\n" +
                        "该天赋被其他人获得时，改为每回合获得1点护盾，最多累计6/8/10点。\n\n" +
                        "_-_ 生息之矢：\n" +
                        "现在射在普通的草上也会生出高草\n\n" +
                        "_-_ 隐蔽技巧：\n" +
                        "提供的潜行值由1/4→1/2降低至1/6→1/4" ));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.RING_TOPAZ), ("戒指调整"),
                ("奥术之戒升级成长回调到未削弱版本。")));
    }

    public static void add_V0970_Changes(ArrayList<ChangeInfo> changeInfos ) {

        ChangeInfo changes = new ChangeInfo("v0.9.7.0-2", true, "");
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "new"), false, null);
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(Icons.get(Icons.LANGS), ("语言更新：英文(EN)"),
                ("英文翻译更新，目前覆盖率为99.65%，感谢英文翻译组团队。")));

        changes.addButton(new ChangeButton(Icons.get(Icons.LANGS), ("语言更新：俄文(RU)"),
                ("俄文翻译更新，目前覆盖率为99.72%，感谢俄文翻译组团队。")));

        changes.addButton(new ChangeButton(Icons.get(Icons.LANGS), ("语言更新：葡萄牙语(PTBR)"),
                ("葡萄牙语翻译更新，但目前覆盖率较低，仅7%，但还是非常感谢葡萄牙翻译组团队。")));

        Image img = new Image(Assets.Sprites.BUNNY);
        img.frame(0, 0, 20, 22);
        img.scale.set(0.8f);
        changes.addButton (new ChangeButton (img, "新皮肤：霓虹兔姬",
                "售价-1000钴币\n\n原稿：白菜\n\n绘制：Noah-7385 & Daniel-Calan\n\n在另一个时间线上，并没有这些魔法与诅咒，取而代之的是现代科技与无限的可能。霓虹喧嚣之下，她不再披甲征战，细品这来之不易的人间烟火。"));

        changes.addButton( new ChangeButton(new Image(Assets.Environment.TERRAIN_FEATURES, 32, 128, 16, 16), "新植物：金菊花",
                "自重阳节版本开始，上线一种新的植物——金菊花，作为魔绫的第19种植物。\n" +
                        "\n" +
                        "——被踩踏时，长寿的祝福会庇佑踩踏者一段时间"));

        changes.addButton( new ChangeButton(new ItemSprite(ItemSpriteSheet.WHITE_BAST), "白浪刺剑重做",
                ("【主要技能】：\n\n空灵：被动技能，装备白浪刺剑时，所有敌人在漂浮时会被持续施加麻痹（麻痹消失时立刻再次施加，永控），攻击命中时使敌人漂浮1回合，冷却7回合。\n\n弑羽：被动技能，对处于空中的敌人造成物理伤害时无视其50%%防御力。攻击未命中或被格挡后立刻追加一次额外的攻击（不消耗回合），无法连续触发。\n\n判决：主动技能，使以自身为中心八格范围内所有不处于空中的敌人漂浮2回合，随后对这一范围内的敌人各进行3次必中攻击。\n这个技能需要30点充能来开启，每次攻击（无需命中）获得1点，处于空中的敌人死亡时获得4点。"),
                ("【武技：风袭】：\n\n" +
                        "艾诺琳娜可用白浪刺剑对1格内的敌人使出_风袭_。使得目标浮空一回合并对其进行两次必定命中的攻击。\n\n该技能会消耗 2 点充能。"
                )));



        changes.addButton( new ChangeButton(new ItemSprite(ItemSpriteSheet.SEED_MARIGOLD), "新种子：金菊花之种",
                "与金菊花配套上线的种子。"));

        changes.addButton( new ChangeButton(new ItemSprite(ItemSpriteSheet.MARIGOLD_POTION), "新药剂：瓶装菊酒",
                "与金菊花配套上线的药剂，此药剂无法自然生成，但可以通过炼金合成，详情可查阅炼金表。\n" +
                        "\n" +
                        "该物品可在商人处购买。"));

        changes.addButton( new ChangeButton(new ItemSprite(ItemSpriteSheet.MARIGOLD_EXC_POTION), "新合剂：酒精合剂",
                "与金菊花配套上线的合剂。\n" +
                        "\n" +
                        "该物品可在商人处购买。"));

        changes.addButton( new ChangeButton(new ItemSprite(ItemSpriteSheet.MARIGOLD_WORLD_POTION), "新特殊物品：传世佳酿",
                "与金菊花配套上线的活动物品，仅在重阳节和部分活动期间可使用相应的炼金配方制作。\n" +
                        "\n" +
                        "商人会以极高的价格收购此物品。"));

        changes.addButton( new ChangeButton(new ItemSprite(ItemSpriteSheet.MARGOLD_TR), "新飞镖：金菊飞镖",
                "与金菊花配套上线的新飞镖。\n" +
                        "\n" +
                        "这些飞镖上涂着一种用金菊花制成的药物，命中友方会产生短暂的寿菊庇佑，对敌方掷出则会造成一段时间的眩晕。"));

        changes.addButton( new ChangeButton(new ItemSprite(ItemSpriteSheet.MOTO_FIRE), "新物品：莫洛托夫鸡尾酒",
                "与金菊花配套上线的新物品，投掷出会产生5x5范围的爆燃区域。\n" +
                        "\n" +
                        "更多细节可通过物品图鉴查看。"));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "changes"), false, null);
        changes.hardlight(CharSprite.WARNING);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.WASH_CRIME), ("涤罪调整"),
                ("修复涤罪的生成怨灵时选址的问题以及残废不生效的问题，且怨灵上限增至5，生成概率修正为（30+5*武器等级）%")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.CHALLANEESICON_12), ("药水癔症v0.5"),
                ("_-_ 挑衅药剂→显影药剂\n" +
                        "_-_ 效果更改：使5回合内全层敌怪获得英雄视野。（以新buff“显影”来实现）\n" +
                        "_-_ 断腿药剂→缚足药剂（仅文本修改）" )));


        changes.addButton(new ChangeButton(new ItemSprite(new DistressSignalNesting()), ("动态物品贴图：V0.2"),
                ("结合恶魔的像素地牢动画原理，进行了优化，现在不会出现整个item的图显示在地牢中的渲染异常。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SEED_AIKELAIER), ("查种器-V4.4"),
                ("_-_ 1.修复查戒和一些小的异常\n" +
                        "_-_ 2.修复分析器异常")));

        changes.addButton(new ChangeButton(Icons.get(Icons.PREFS), ("功能优化"),
                ("_-_ 新增功能优化：多物品快捷栏\n" +
                        "_-_ 部分页面的一些小问题修复\n" +
                        "_-_ 改动界面现在支持搜索关键词\n" +
                        "_-_ 莲娜抢劫战斗后对话文本新增双打与暴怒两种情况")));

        changes.addButton(new ChangeButton(new Image(Assets.Sprites.SPINNER, 144, 0, 16, 16), Messages.get(ChangesScene.class, "bugfixes"),
                ("V0.9.7.1：\n\n" +
                        "_-_ 修复镜像，虹卫的特殊皮肤兼容问题\n" +
                        "_-_ 修复莲娜试炼通过后索要商店物品仍然跑路的问题\n" +
                        "_-_ 修复查种无澪反而查种不一致的异常问题\n" +
                        "_-_ 修复天痕粘咕地图卡死问题\n" +
                        "_-_ 优化更新记录的搜索栏\n" +
                        "_-_ 修复鹰眼远视的视野问题"+
                        "_-_ 修复黄饿状态下自然生命恢复失效\n"),
                (
                        "_-_ 修复十字弩可能在部分怪物上概率掉落\n" +
                                "_-_ 修复“放入时选择”时，多技能装备在卸下后再装备会清理快捷栏的问题，老魔杖和提灯在“使用时选择”下不进行多技能快捷栏判定\n" +
                                "_-_ 修复了其他角色获取隐蔽技巧不生效的问题\n" +
                                "_-_ 修复了地形感知不正确发现隐藏房间的问题\n" +
                                "_-_ 优化了精英突变的生成文本，使其不在进入新楼层时刷屏影响其他文本消息\n" +
                                "_-_ 修复部分特殊卷轴可以参与嬗变导致部分天赋无限生效的问题\n" +
                                "_-_ 优化白浪刺剑施加麻痹的逻辑（修复了施加过久的麻痹的问题，但浮空后立即施加麻痹暂未实现(也就是说敌人浮空的一瞬间仍热会完成其本回合将要进行的行动)）")));

        changes.addButton(new ChangeButton(new Image(Assets.Sprites.SPINNER, 144, 0, 16, 16), Messages.get(ChangesScene.class, "bugfixes"),
                ("V0.9.7.0：\n\n" +
                        "_-_ 修正深海骑士的锚特效：全面净化合剂同款效果→魔皇草同款效果\n" +
                        "_-_ 法师之手部分逻辑处理优化\n" +
                        "_-_ 修复安卓粒子效果过多导致的LMKD异常\n" +
                        "_-_ 修复了树痕在无充能的情况下，艾诺琳娜不能将其放入快捷栏的问题\n" +
                        "_-_ 修复清道夫夺舍问题\n" +
                        "_-_ 修复鬼磷魔杖的战法效果召唤的亡魂残躯-鬼磷概率导致崩溃的问题\n" +
                        "_-_ 修复使用放大镜察看墨菲厄斯时崩溃的问题\n" +
                        "_-_ 修复墨菲厄斯战最后守护宇宙之心阶段跳过波次太快可能导致修复世界之柱次数丢失，进而导致卡关的问题"),
                (
                        "_-_ 修复久住npc偶现卡墙的问题\n" +
                        "_-_ 修复在楼层封锁时使用回溯之书会导致文本缺失的问题\n" +
                        "_-_ 修正：狗哨召唤的小狗现在会在玩家长久不移动时正确消失。\n" +
                        "_-_ 修正：给归返秘卷加上子层限制。\n" +
                        "_-_ 修复真结局使玩家进入遗物状态通关，导致藏品分丢失的问题。\n" +
                        "_-_ 修复猫娘cosplay藏品会异常主动激活boss的问题。\n" +
                        "_-_ 修复血月魔盾猎人能够踢掉诅咒物品的问题。\n" +
                        "_-_ 修复甲鱼层使用未祝福的重生十字架没有遗物生成的问题。\n" +
                        "_-_ 修复回溯之书在非抢劫层传送目标地点异常的问题。\n" +
                        "_-_ 修复抢劫后普通商人会离开，但不会带走商品的问题。"
                )));


        changes.addButton(new ChangeButton(new ItemSprite(new HellButterfly()), ("炼狱赤蝶"),
                (       "修正炼狱赤蝶错误地将小boss以常规单位计的问题。现在炼狱赤蝶对于小Boss怪物的效果等同对boss单位的效果。")));


        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.RING_TOPAZ), ("部分戒指调整"),
                ("改变了奥术之戒、能量之戒升级时的成长速度，现在他们的成长更加平滑。在低等级时他们的效果更好，相应地，高等级时它们的效果更弱了。")));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "nerfs"), false, null);
        changes.hardlight(Window.R_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new ItemSprite(new BottleWraith()), ("瓶装怨灵"),
                (       "现在在任意果子层将不再生成怨灵。")));

        changes.addButton(new ChangeButton(new ItemSprite(new MolotovCocktail()), ("莫托洛夫鸡尾酒"),
                (       "莫托洛夫鸡尾酒将不可分解为炼金能量。")));

        changes.addButton(new ChangeButton(new ItemSprite(new FreeCrack()), ("空间残片"),
                (       "优化空间残片，现在在传送前将会进行预警。")));

        changes.addButton(new ChangeButton(new Image(new MageHandSprite()), ("法师之手"),
                ("_-_ 现在无论是使用老法杖还是法杖，均会触发敌意符石的效果")));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "buffs"), false, null);
        changes.hardlight(Window.G_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(HeroSprite.avatar(HeroClass.HUNTRESS, 7), ("颐莲梅錵-自然仙子"),
                ("经组内评估，自然仙子当前版本较为弱势，为此重做该子职业。\n\n" +
                        "_-_ 自然仙子被动效果新增：\n" +
                        "_-_ 可以直接使用种子来获得增益 （点击种子新增按钮“联结”），如果联结的种子为腐莓，则不会消耗。 \n\n" +
                        "_-_ 抵近射击增强：\n" +
                        "_-_ 效果由原来的-30%/-10% +10%修改为-30%/0%/+30%。"),
                (       "_-_ 新天赋: 生息之矢 \n" +
                        "_-_ 当自然仙子射箭击中地面时，在原地生成高草， 这个效果有25/20/15回合冷却时间。" +
                        "\n若被动恢复效果被禁用或英雄长时间内没有获 得经验，此天赋只会长出枯草。"
                ),(
                "天赋调整：\n\n" +
                        "持久药液→萃药秘术 \n" +
                        "自然仙子的涂药飞镖拥有2/3/4倍耐久值，并且 必定命中。（不会被闪避，但仍然会被精神集中 格挡)\n\n" +
                        "露水护体→细叶裁剪 通过联结获得的增益效果时长变为原来的 1.3/1.5/1.7倍。 \n"
        )));

        changes.addButton(new ChangeButton(HeroSprite.avatar(HeroClass.ROGUE, 7), ("极影铃虹-T2天赋优化"),
                (       "_-_ 广域搜索→敏锐直觉：\n" +
                        "_-_ +1 极影铃虹自动发现隐藏门和隐藏陷阱的概率+50%\n" +
                        "_-_ +2 极影铃虹自动发现隐藏门和隐藏陷阱的概率+100% \n\n" +
                        "_-_ 无声步伐→隐蔽技巧：\n" +
                        "_-_ +1 极影铃虹获得等级/4的潜行 \n" +
                        "_-_ +2 极影铃虹获得等级/2的潜行 \n\n" +
                        "_-_ 行窃预知→地形感知：\n" +
                        "_-_ +1 极影铃虹有75%的概率知道有无隐藏房，如果知道了，有25%的概率直接揭示隐藏房的位置 \n" +
                        "_-_ +2 极影铃虹有100%的概率知道有无隐藏房，如果知道了，有50%概率直接揭示隐藏房的位置"
                )
        ));
    }

    public static void add_V0961_Changes(ArrayList<ChangeInfo> changeInfos ) {

        ChangeInfo changes = new ChangeInfo("v0.9.6.1-5", true, "");
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "new"), false, null);
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.BLESS_SCROLL), ("开发者模式v0.9"),
                ("1、投掷武器现在可以调用附魔/诅咒接口\n" +
                        "2、状态效应器正式上线")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SEED_AIKELAIER), ("查种器-V4.3"),
                ("1.新版查种器上线，特别感谢少前制作组的帮忙\n" +
                        "2.并发查种线程，进一步优化查种效率\n" +
                        "3.更加智能的查种，对+1仪式短剑不再只查+1，而是保底+1")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.FORESTCROSSBOW), ("新传说武器：森林弓"),
                ("修复了一些Bug，正式上线，欢迎使用！")));

        changes.addButton(new ChangeButton(new FireCrystalSprites(), ("暴怒莲娜"),
                ("暴怒状态下的莲娜有以下变化：\n" +
                        "_—_ 业火之路：\n"+
                        "莲娜周围盘旋磷火，可以蒸发水地块\n" +
                        "莲娜可以召唤 劫罪者 与 雪凛守卫\n\n" +
                        "_-_ 红莲业火：\n" +
                        "莲娜可以召唤红莲业火，该技能为全屏伤害。该技能需要在莲娜蓄力完成摧毁两个浊焰核心才能阻止。" +
                        "否则将直接扣减目标的血量到五分之一，如果目标低于五分之一血量，则直接斩杀\n\n" +
                        "_-_ 怒焰焚天：\n" +
                        "莲娜在三阶段将可以对一个大范围的三角区域释放磷火\n\n" +
                        "_-_ 生命链接：\n" +
                        "莲娜可以与召唤的怪物建立生命链接，分担受到的伤害\n\n" +
                        "_-_ 双面夹击：\n" +
                        "莲娜可以立刻召唤两个怪物在目标附近\n\n" +
                        "_-_ 火球术：\n" +
                        "莲娜可以远程发射磷火火球")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.ARTIFACT_ARMBAND), ("神偷腕套"),
                ("神偷袖章改名，并强势回归。" +
                        "\n\n以下为魔绫特殊调整：\n\n" +
                        "_-_ 如果偷窃物品失败，且是普通商人，首次将立刻传送到峡谷，并且莲娜将会直接变成暴怒状态。后续偷窃失败商人会直接跑路。\n\n" +
                        "_-_ 如果是其他商人，偷窃失败会直接跑路\n" +
                        "_-_ 奈亚子,卡戎,落白商店无法被偷取")));

        changes.addButton(new ChangeButton(new ShopkKingSprite(), ("抢劫事件-暴怒莲娜"),
                (
                        "双打近期大量玩家反馈较为困难，经评估决斗，加入暴怒莲娜，和双打是两个分支\n" +
                        "如果遭遇暴怒状态的莲娜，则必定不会触发双打。\n\n" +
                        "_-_ 本局偷窃过物品（神偷袖章&赌神手套）+30%概率\n" +
                        "_-_ 本局殴打商人+30%概率\n" +
                        "_-_ 本局击败过冬玲+40%概率\n" +
                        "如果遭遇了暴怒莲娜，将在战前看见警告文本：\n" +
                        "周围的空气越来越热……\n\n" +
                                "并且现在 双打/暴怒 打完后 必定掉落升级卷轴+1012个金币。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.ARMOR_CLOTH,new ItemSprite.Glowing(0x0)), ("磐岩调整"),
                ("磐岩刻印一直处于尴尬场景，经组内评估后，改为磐岩诅咒。\n\n" +
                        "磐岩诅咒沉重的魔法包裹了整个铠甲让穿戴者无法闪避，但是穿戴者的每点闪避会使其获得 0.75% 受伤减免，与其它减伤效果共同计算后的最终减伤至多不超过 75%")));

        changes.addButton(new ChangeButton(new ItemSprite(new ElixirOfDragonKing()), ("新药剂：龙王之怒"),
                (       "饮用后，这瓶秘药会使饮用者的血管里充斥着磷火的力量。这个效果能让引用者对全部火焰完全免疫，并且还能通过物理攻击使用磷火点燃敌人。\n\n" +
                        "合成方式：龙王吐息合剂 + 10炼金能量")));

        changes.addButton(new ChangeButton(new ItemSprite(new GhostLingElixir()), ("新药剂：鬼磷秘药"),
                ("结合了磷火的不稳定性质，和无序结晶与升级卷轴的强大力量。你可以使用鬼磷秘药来冲刷3x3范围内的投掷武器/近战武器/护甲。如果对英雄使用，在上述基础之上，英雄还会获得8回合无敌。\n\n" +
                        "合成方式：无序结晶 + 升级卷轴 + 磷火药剂 + 8炼金能量")));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "changes"), false, null);
        changes.hardlight(CharSprite.WARNING);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.EXOTIC_AZURE), ("龙王吐息合剂"),
                ("现在没有附魔效果了，是火龙吐息合剂的上位替代。")));

        changes.addButton(new ChangeButton(new ShopkeeperSprite(), ("普通商人"),
                ("普通商人现在会警告玩家一次，然后关店跑路。")));

        changes.addButton(new ChangeButton(new SliceGirlSprite(), "常规分数系统",
                "【矮人将军】\n" +
                        "- 崩山斩如果中心命中英雄：-200分\n" +
                        "- 吃到无用之盾：-100分\n" +
                        "- 击败Boss：+7500分\n\n" +
                        "【莲娜】\n" +
                        "- 击败Boss：从之前的1000*（当前楼层/5） 改为3000*（当前楼层/5）"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.KINGHTSTABBINGSWORD), "迅捷骑士刺剑",
                "优化骑士刺剑逻辑，修复该藏品会让镜像等单位一回合内无限攻击的问题。"));

        Image ss =new ShubNiggurathSprite();
        ss.scale.set(PixelScene.align(0.4f));
        changes.addButton(new ChangeButton(ss, ("莎布·尼古拉丝"),
                "由于本版本无敌，已回调到V0.9.5.1版本"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.FORCE_CUBE), ("投掷武器调整"),
                (       "_-_ 自然生成的投掷武器有概率获得等级升级、诅咒或附魔\n" +
                        "_-_ 等级升级会一次性提升一组投掷武器，而非仅单个\n" +
                        "_-_ 耐久升级收益下调：原每级+3倍耐久 → 修改为每级+1.5倍耐久\n" +
                        "_-_ 升级后将完全恢复耐久；投掷武器现在可被附魔与施加诅咒\n" +
                        "_-_ 自然生成概率（无残魔密卷加成）：\n" +
                        "等级加成：\n" +
                        "_-_ +0：80.00%\n" +
                        "_-_ +1：≈15.24%\n" +
                        "_-_ +2：≈4.44%\n" +
                        "_-_ +3：≈0.32%\n" +
                        "其他加成：\n" +
                        "_—_ 诅咒：15%，正向附魔：7%，白板：78%")));

        changes.addButton(new ChangeButton(Icons.get(Icons.PREFS), ("杂项优化"),
                ("_-_ 消息折叠功能进一步优化\n" +
                        "_-_ 部分UI迭代优化，部分素材迭代更新")));

        changes.addButton(new ChangeButton(new Image(Assets.Sprites.SPINNER, 144, 0, 16, 16), Messages.get(ChangesScene.class, "bugfixes"),
                ("V0.9.6.3：\n\n" +
                        "_-_ 修复森林弩与神射伤害不叠加\n" +
                        "_-_ 修复暴怒火魔女抢劫优先级问题\n" +
                        "_-_ 修复投掷武器相同属性可能无法成组\n" +
                        "_-_ 修复澪导致的种子异常\n" +
                        "_-_ 修复飞镖自带附魔或存在等级\n" +
                        "_-_ 修复宇宙之心可能出现负数的异常\n" +
                        "_-_ 修复动态物品贴图异常\n" +
                        "_-_ 未署名的邀请函现在不能丢弃\n" +
                        "_-_ 修复极端情况下萨卡班甲鱼楼层死锁"),
                ("V0.9.6.2：\n\n" +
                        "_-_ 修复一种载体的回合异常问题\n" +
                        "_-_ 修复全尺寸UI无响应问题\n" +
                        "_-_ 修复视野为null的崩溃\n" +
                        "_-_ 修复多线程查种的一些异常"),
                ("V0.9.6.1：\n\n" +
                        "_-_ 修复二代武器描述部分逻辑判定问题\n" +
                        "_-_ 修复高灯火包含诅咒的问题\n" +
                        "_-_ 修复动态素材渲染异常\n" +
                        "_-_ 修复孤城古神处使用未祝福的十字架时间加速依旧不会停止的问题\n" +
                        "_-_ 修复投掷武器有等级的不会自动补全在快捷栏的问题\n" +
                        "_-_ 修复投掷武器因为使用武器的附魔逻辑导致的诅咒频率过高")));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "buffs"), false, null);
        changes.hardlight(Window.G_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new ItemSprite(new DriedRose()), ("干枯玫瑰调整"),
                (       "经过测试评估，玫瑰现在从45回合改为150回合，对于正常玩家已可支持。")));

        changes.addButton(new ChangeButton(new ItemSprite(new WandOfAnmy()), ("共生法杖调整"),
                (       "祝福现在不止一区可用，前三区均可使用。\n\n" +
                        "但不能再嬗变，不能拆，不能放炼金炉，不能灌注")));

        changes.addButton(new ChangeButton(new ItemSprite(new YanStudyingPaperOne()), ("言的研究手稿 一"),
                (       "现在该藏品会让药水挎包无法被丢弃。")));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "nerfs"), false, null);
        changes.hardlight(Window.R_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new ItemSprite(new WandOfGodIce()), ("冬灵霜殇法杖"),
                ("大冰杖现在不会立刻直接冰冻水上的敌人，不过在水上的敌人冻伤效率会翻倍")));
    }

    public static void add_V0960_Changes(ArrayList<ChangeInfo> changeInfos ) {

        ChangeInfo changes = new ChangeInfo("v0.9.6.0", true, "");
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);
        changes.addButton(new ChangeButton(new Image("Ling.png", 0, 0, 16, 16), "开发者的话",
                "v0.9.6.0 — 完成于 2026-09-21 23:59\n\n" +
                        "距离上次更新已经过了一个月。目前对于古墓的开发仍在进行中，但不影响本次更新的内容之丰富！\n" +
                        "本次更新的重点是武器大迭代与投掷武器整体修改，与此同时，数目不少的优化等你发现。\n" +
                        "另外，不久后将会迎来中秋+绫的生日+国庆三重奏，部分限时活动将会返场，更多福利将会通过兑换码予以发放，祝大家玩得高兴！\n\n" +
                        "——MLPD主开发：JDSALing\n" +
                        "翻译：久住"));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "new"), false, null);
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.WATER_SWORD), ("破碎武器迭代-第二轮"),
                ("15个破碎武器将得到替换，老存档将自动同步。\n" +
                        "具体请参考下方列表：\n\n" +
                        "T2-武器组：\n" +
                        "_-_ 长匕首-->弑君\n" +
                        "_-_ 短柄镰-->尖刺轮盘"),
                (
                "T3-武器组：\n" +
                        "_-_ 弯刀-->滴落者\n" +
                        "_-_ 圆盾-->诅咒之刃\n" +
                        "_-_ 筝盾-->迅捷剑"
                ),
                (
                 "T4-武器组：\n" +
                        "_-_ 链枷-->驱魔重锤\n" +
                        "_-_ 长剑-->断生者\n" +
                        "_-_ 战斧-->万象之杖\n" +
                        "_-_ 武士刀-->晨星\n" +
                        "_-_ 暗杀之刃-->德诺尔镰刀\n" +
                        "_-_ 十字弩-->指南剑"
                ),(
                "T5-武器组：\n" +
                        "_-_ 巨剑-->门板\n" +
                        "_-_ 白檩剑-->深海骑士的锚\n" +
                        "_-_ 巨斧-->末日节杖\n" +
                        "_-_ 战镰-->钉入矛"
                )

        ));

        changes.addButton(new ChangeButton(Icons.get(Icons.AUDIO), ("新音乐：冥河惊魂"),
                ("作者：禊-misogi-\n\n为古堡-刻耳柏洛斯全新音乐，欢迎欣赏。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SEED_AIKELAIER), ("查种器-V4.0"),
                ("1.强力搜查模式重做，现在支持多线程查种\n" +
                        "2.优化查种线程，现在不会因为线程堵塞卡死渲染")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.DOGSTICK), ("新道具：狗哨"),
                ("获得-再摸亿下-隐藏徽章后在商店中有概率生成。\n" +
                        "可以召唤小刻耳柏洛斯，目前可以狗叫敌人，但无实质伤害。\n\n" +
                        "不过对于宠物系统已有一些制作思路，将在未来版本实装，敬请期待。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SHOVEL), ("新武器：铲子"),
                ("二阶，力量需求12\n" +
                        "初始2-15，成长1-3\n" +
                        "在使用此武器击杀敌人后，有（20+3*等级）%概率在那个位置生成一堆残骸，手持此武器时打开坟墓不会生成怨灵。\n" +
                        "挖掘生者的坟墓。\n"),(
                        "武技：寻宝。\n" +
                                "消耗2充能，在原地发掘一个普通宝箱。发掘时有5%概率发掘出可以直接打开的金宝箱！每一层至多被寻宝5次。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.VOID_SWORD), ("新武器：虚空剑"),
                ("四阶，力量需求15\n" +
                        "初始6-30，成长2-5\n" +
                        "在进行攻击后，立刻将视野内可达位置中的一名随机敌人吸引至身前。\n" +
                        "这把剑身中传来强大的吸引力，仿佛你正置身死寂的黑洞之中。"),
                (
                        "武技：奇点坍缩，消耗所有充能（至少3点），\n" +
                        "在指定位置放置1个奇点，奇点会持续定身5*5范围内的敌人，每多消耗3充能使生效范围扩大一圈，\n" +
                        "并且每回合会使范围内的所有敌人和物品向奇点方向强制位移一格。\n" +
                        "奇点每回合都会摧毁与他相邻或重叠的物品，接触奇点的非boss单位会直接死亡并且不提供经验，\n" +
                        "接触奇点的boss单位会受到（30+10*lv）真实伤害随后减少奇点30回合持续时间。\n" +
                        "释放时消耗的每点充能使奇点存在最大时间+6回合。")));

        changes.addButton(new ChangeButton(new ItemSprite(new DistressSignalNesting()), ("新系统：动态贴图"),
                ("潜伏三年，精心研究，好吧，就是物品动画终于横空出世了。\n\n本次实装有支援信号套组，炸弹剑\n\n非常得炫酷。")));

        changes.addButton(new ChangeButton(Icons.get(Icons.CATALOG), ("新系统：效果百科"),
                ("在图鉴中新增效果百科，可以查询目前已有的可见Buff，和魔绫地牢游戏中使用的Buff数量总统计。")));

        changes.addButton(new ChangeButton(Icons.get(Icons.WARNING), ("错误报告V3登场"),
                ("新增专门针对于安卓的ANR异常捕获，方便更快追踪无响应问题的产生缘由。\n\n注意：安卓ANR异常和桌面端无响应是两个东西，ANR无法追踪桌面端的问题，如你在电脑发生卡死，请联系制作组团队询问解决。")));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "changes"), false, null);
        changes.hardlight(CharSprite.WARNING);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new ItemSprite(new AikeLaier.Seed()), ("闪电花调整"),
                (       "_-_ 闪电花现在回复血量的恢复至调整为最大血量的10%向上取整\n" +
                        "_-_ 闪电花与辉耀飞镖现在对我方怪物造成精英化效果时该效果存在500回合的时间限制\n" +
                        "_-_ 闪电花现在在自然之履中充能从10%调整为35%后才可使用")));

        changes.addButton(new ChangeButton(new ShopkKingSprite(), ("抢劫事件调整优化"),
                ("_-_ 商人领主的商店现在售价为玩家当前最高探索深度\n" +
                        "_-_ 商人领主的商店现在刷新为 350 + 250 x 刷新次数，首次相当于0，然后后续依次+1\n" +
                        "_-_ 击败浊焰魔女莲娜后，后续抢劫事件将不再参与前线地图，将会直接到特殊场地，进行快捷选择与战斗\n" +
                        "_-_ 现在净化飞镖不能破除莲娜的护盾")));

        changes.addButton(new ChangeButton(new ItemSprite(new WashCrime()), ("涤罪调整"),
                ("击杀层数上限提升至 100，同层数攻速与附加伤害下调；亡魂属性上限提高，高击杀层数下召唤物的属性将更强。")));

        changes.addButton(new ChangeButton(Icons.get(Icons.BADGES), ("徽章优化"),
                ("13个原隐藏徽章经组内评判，认为可移除出隐藏徽章组。\n\n" +
                        "已在老版本获取的玩家，将在新版本自动迁移到常规徽章组。")));

        changes.addButton(new ChangeButton(Icons.get(Icons.PREFS), ("杂项优化"),
                ("_-_ 徽章现在可分页显示，不再像之前那样挤在一起\n" +
                        "_-_ 除低版本安卓，其他高版本安卓强制使用全屏模式\n" +
                        "_-_ 魔绫现在携带非密码TAG，可修复魅族无法截图录屏，和部分设备调出安全键盘的问题\n" +
                        "_-_ 翻译界面现在可查看当前语言翻译进度，以百分比显示\n" +
                        "_-_ 由于早期难度设计和现阶段设计冲突问题，经组内讨论后，简单模式已移除\n" +
                        "_-_ PC端全尺寸回归并修复了Bug，PC玩家将可以在游玩中得到更好的体验\n" +
                        "_-_ 部分UI迭代优化，部分素材迭代更新")));

        changes.addButton(new ChangeButton(new Image(Assets.Sprites.SPINNER, 144, 0, 16, 16), Messages.get(ChangesScene.class, "bugfixes"),
                ("V0.9.6.0：\n\n" +
                        "_-_ 修复部分界面的继承导致的严重游戏崩溃问题\n" +
                        "_-_ 修复破碎之环的一些优先级判定导致的严重游戏崩溃问题\n" +
                        "_-_ 修复Bzmdr的礼物在矮人将军处不重置的问题\n" +
                        "_-_ 修复孤城古神处使用未祝福的十字架时间加速依旧不会停止的问题\n" +
                        "_-_ 修复全尺寸显示模式背包上方界面可以穿透的问题\n" +
                        "_-_ 修复奥术附魔无法对鬼磷附魔生效的问题\n" +
                        "_-_ 修复久住NPC会导致的严重游戏崩溃问题"),
                (
                        "_-_ 修复子层Boss重置问题\n" +
                                "_-_ 修复6选3房间重置后错误保留的问题\n" +
                                "_-_ 优化拟态之王浮空buff清除的时序，现在会延后\n" +
                                "_-_ 修复拟态王极端情况下死亡的遗物背包坐标错误问题\n" +
                                "_-_ 修复护甲生成器部分ID不一致的问题\n" +
                                "_-_ 修复网络兑换码加载时间过长导致游戏卡住的问题\n" +
                                "_-_ 修复支援信号套组刷弹药的问题\n" +
                                "_-_ 修复棱光，灵壤，冲击波成长bug，修复电子烟阵营问题\n" +
                                "_-_ 修复在还未准备好游戏界面时渲染子控件导致崩溃"),

                (       "_-_ 修复了天界画笔吞噬已装备物品时物品删除异常的问题\n" +
                        "_-_ 现在金蝶升级机制在嬗变\"嬗变后仍是自身\"的物品时不再是删除原有物品返回相同物品了\n" +
                        "_-_ 修复了支援信号套组金币电表倒转的问题\n" +
                        "_-_ 修复了种子检索日志场景静态成员引用与退出时线程未中断导致的卡死/崩溃问题\n" +
                        "_-_ 修复了日志界面关闭故事弹窗因场景强转崩溃的问题（WndStory越界强转修复）\n" +
                        "_-_ 修复了魔能透视下怪物坐标越界导致游戏崩溃的问题（视野计算越界保护，仅作弊/调试开关开启时提示）\n" +
                        "_-_ 修复敌法精英没有额外法伤减免的问题"

                )));


        changes = new ChangeInfo(Messages.get(ChangesScene.class, "nerfs"), false, null);
        changes.hardlight(Window.R_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new ItemSprite(new CelestialBrush()),("天界画笔"),(
                "_-_ 全等级最大充能上限减少 1 点，可储存作画次数降低\n" +
                        "_-_ Lv2 升级献祭所需牺牲生命上限由 15 上调至 20\n" +
                        "_-_ 古焰之色的伤害上限下调，降低火焰锥形 AOE 爆发；伤害下限随等级提升小幅增加" +
                        "_-_ 被动充能公式改动：画笔在接近满充能时回充速度提升；空充能状态下充能速度相比旧版变慢")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.WHITE_BAST), ("白浪刺剑"),
                ("成长梯度从3-7 降至 2-6。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.THEDIED), ("肃杀"),
                ("武技的闪现距离从5格下调至4格")));

        changes.addButton(new ChangeButton(new MiniSakaFishBossSprites(), ("盟友系统优化"),
                ("鉴于部分玩家利用此机制对怪物（特别是财富）进行卡位，现添加如下限制：\n" +
                        "盟友持续全自动行动满 45 回合时会立刻死亡。\n" +
                        "\n\n" +
                        "备注：若你在第 44 回合执行任意一次行动，该回合计数将重置。请记得主动操作，相关信息可参考盟友图鉴。")));

        changes.addButton(new ChangeButton(new ItemSprite(new StoneOfAggression()), ("敌意符石"),
                ("现在敌意符石对于Boss单位的效果减半。")));

        changes.addButton(new ChangeButton(new ItemSprite(new YanStudyingPaperOne()), (new YanStudyingPaperOne().name()),
                ("重写该藏品的实现，之前的逻辑有点问题。")));

        changes.addButton(new ChangeButton(new ItemSprite(new KingBag()), ("背包调整"),
                (       "_-_ 牛皮书袋移除，书籍现在纳入卷轴筒一同管理\n" +
                        "_-_ 武甲背包移除，武甲现在纳入魔法筒一同管理\n" +
                        "_-_ 所有背包容量都已统一为49格")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.LONGSWORD), "部分系统优化",
                  "_-_ 现在会计算英雄精英化（各类祝福）带来的增伤效果\n" +
                            "_-_ 现在会在护甲结算前计算上述增伤效果\n" +
                            "_-_ 现在玩家心魔损伤大于50时不会使得怪物的伤害也变成0.65倍\n" +
                            "_-_ 现在奇怪的档案袋施加英雄祝福buff的回合数是200回合\n" +
                            "_-_ 现在英雄祝福固定增伤至200%，固定减伤至50%\n" +
                            "_-_ 现在敌人装备狂怒之戒不会使得攻速随狂怒之戒等级增加而降低，而是正常升高\n" +
                            "_-_ 现在与精英化对应的祝福类buff作为攻击方增伤时在护甲结算前生效\n" +
                            "_-_ 现在攻击方的魔女的低语-审判、纯洁的祝福-安息的伤害修正效果在护甲结算前生效"));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "buffs"), false, null);
        changes.hardlight(Window.G_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new ItemSprite(new CelestialBrush()),("天界画笔"),(
                "严冬之色的减速持续时间大幅提升，控场能力增强")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.FORCE_CUBE), ("投掷武器升级"),
                (       "_-_ 自然生成投武会概率携带升级，诅咒和附魔\n" +
                        "_-_ 升级会升级一组而不是现在的只升级一个\n" +
                        "_-_ 升级耐久收益降低由_现在的升一级提升3倍耐久_降低至_升一级提升1.5倍耐久_\n" +
                        "_-_ 现在升级将恢复全部耐久，投武现在可以被附魔和诅咒")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.GOLDLANGGUN), ("黄金长枪"),
                ("黄金长枪现在拥有祝福，用黄金长枪命中非相邻敌人时将会触发祝福buff")));

        changes.addButton(new ChangeButton(new ItemSprite(new DistressSignalNesting()), ("支援信号套组"),(
                "_-_ 现在套组使用后获得12/24/36/48层狙击手援护（对应套组等级0/1/2/3）\n" +
                "_-_ 现在套组充能上限由固定1点改为初始1点，每升级额外提高1点（满级4点），升级时自动补满充能\n" +
                "_-_ 现在信号弹每次装填恢复至当前充能上限，最终充能不超过上限\n" +
                "_-_ 现在狩猎狂欢改为消耗剩余所有充能，每1点充能提供40回合效果（不再固定消耗3充能90回合）\n" +
                "_-_ 现在狙击手的援护触发冷却由8回合缩短至4回合\n" +
                "_-_ 现在狩猎狂欢每回合朝本层随机敌人发射霜冻/穿甲燃烧/电磁震荡箭，每个敌人每回合只会被1种箭选为目标，三种箭冷却同时进行且独立计算，优先级为霜冻>穿甲燃烧>电磁震荡，buff栏可查看三位狙击手具体冷却\n"),
                (
                "_-_ 现在霜冻箭的冻伤时长调整为5回合\n" +
                "_-_ 现在穿甲燃烧箭的点燃时长调整为2+套组等级回合\n" +
                "_-_ 现在电磁震荡箭的电场持续3+套组等级回合，电场持续伤害系数为20/30/40/50%\n" +
                "_-_ 现在信号弹配方不再消耗炼金能量\n" +
                "_-_ 现在套组每次使用消耗500金币（信号弹与狩猎狂欢均消耗）\n" +
                "_-_ 现在套组初始售价调整为500金币\n" +
                "_-_ 现在套组无法在古堡区域(大于26层)使用，进入古堡区域或脱下/嬗变/被吞噬时提前结束狙击手的援护与狩猎狂欢buff")));

    }

    public static void add_V0950_Changes(ArrayList<ChangeInfo> changeInfos ) {

        ChangeInfo changes = new ChangeInfo("v0.9.5.0", true, "");
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);
        changes.addButton(new ChangeButton(new Image("Ling.png", 0, 0, 16, 16), "开发者的话",
                "v0.9.5.0 — 完成于 2026-08-14 13:45\n\n" +
                        "没想到上次更新魔绫已经是两个月前的事了。近期，开发组一直在全力进行古墓内容的制作。\n" +
                        "不过在路途中，我们结识了新的伙伴，同时，作为一次补充更新，这个版本我们将早期惊鸿杯的优胜创作全部实装，并完成了诸多bug修复与游戏优化。祝大家玩的愉快！\n\n" +
                        "——MLPD主开发：JDSALing\n" +
                        "翻译：久住"));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "new"), false, null);
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new KusumiSprites(), ("新NPC"),
                ("神秘的少女，来历不详，履历不详……")));

        changes.addButton(new ChangeButton(new KusumiMagicGirlSprites(), ("新NPC"),
                ("神秘的少女，来历不详，履历不详……")));

        changes.addButton(new ChangeButton(new ArchettoSprite(), "弦事件推进",
                "弦近期似乎换上了新衣服……？"));

        changes.addButton(new ChangeButton(Icons.get(Icons.AUDIO), ("新音乐：Ice Ruins"),
                ("作者：禊-misogi-\n\n为三区全新音乐，欢迎欣赏。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SOS_3), "新道具：支援信号套组",
                ("一支由三位传奇狙击手组成的狙击小队在这一带兜售这些装备。当你点亮其中的水晶并向天燃放可用的信号弹时，她们便会在暗处助你一臂之力。出场费就是这个小盒的售价。\n" +
                        "\n" +
                        "+0时：一个装有一颗魔法水晶的橡木盒。燃放信号弹之前记得先点亮水晶，不然不作数。\n" +
                        "+1 等同于 +3 时：与标准版相比，除了木盒里的水晶变得更加透亮，木盒的边上还镶上了金色花纹。\n" +
                        "+2 等同于 +7 时：精雕细琢的红木盒子，里面是躺在天鹅绒中的蓝色魔法水晶。\n" +
                        "+3 等同于 +10 时：精雕细琢的水晶盒子，里面是躺在天鹅绒中的红色魔法水晶。盒盖的背面写着她们提供的白金典藏版特供隐藏套餐。\n" +
                        "\n" +
                        "这件道具仅能在商店以1500金币买到。在商店中与老板对话时可花500/1000/1500金币升级到+1/+2/+3。\n" +
                        "\n" +
                        "使用液火药剂+浮空药剂+炼金催化剂+5炼金能量可以合成信号弹，信号弹有填装按钮，可以填装进求救信号套组中。\n" +
                        "\n"),
                (
                        "求救信号套组仅有1充能，需要填装信号弹来充能。初始购买时带有1充能，每次购买升级获得一颗额外的信号弹。\n" +
                        "\n" +
                        "使用后，获得6次/11次/17次/17次（0/+1/+2/+3）\"狙击手援护\"buff。\n" +
                        "\n" +
                        "狙击手援护：每15回合，你视野内的一名随机敌人将受到一次狙击伤害，伤害类型在三种中随机，伤害随所在层数成长。如果冷却结束后视野内没有敌人，则在下一次视野内出现敌人瞬间触发。\n" +
                        "\n"),(
                        "霜冻阻滞箭：造成（层数~10+层数/2）伤害与10回合霜冻效果。层数达到21时，翻转其上下限。\n" +
                        "\n" +
                        "穿甲燃烧箭：造成（5+层数~10+层数）的伤害，无视护甲，并以磷火点燃敌人。\n" +
                        "\n" +
                        "电磁震荡箭：造成（层数~10+层数/2）伤害与落点5回合的电场。层数到达21时，翻转其上下限。\n" +
                        "\n" +
                        "求救信号套组升级到+3时，充能数提升到3点，装满以后可以同时燃放3颗信号弹，获得75回合\"狩猎狂欢\"buff。\n" +
                        "\n" +
                        "狩猎狂欢：每4/7/10回合，朝本层随机敌人发射霜冻阻滞箭/电磁震荡箭/穿甲燃烧箭，三者冷却同时进行并独立计算。你可以在buff栏详情中查看三位狙击手的具体冷却时间。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SKY_PEN_PLUS), "新神器：天界画笔",
                ("这支画笔散发着已然消逝的颜色，据说唯有它能画出失落的神明：因为神明死亡后，它身上的颜色也将无处可觅。\n" +
                        "\n" +
                        "未满级：运用这支画笔本身的魔力能够创造一些\"画作\"，不过它目前的魔力尚未完全恢复。或许你应当献上你对过往的敬意……\n" +
                        "满级：运用这支画笔本身的魔力能够创造一些\"画作\"，它目前的魔力已完全恢复。你已献上你的所有敬意，现在一切失落的颜色已再次出现于笔端。\n" +
                        "\n" +
                        "诅咒效果：鉴定物品速度减半，陷阱被动感知减半，正常视野下降1格。\n"),(
                        "\n" +
                        "作画：\n" +
                        "古焰之色——画笔释放出其中已逝的烈焰，释放火焰浪潮燃烧周围敌人。范围为同等级焰浪法杖，伤害为8~16*（1+神器实际等级），附加 1+神器实际等级/2 回合残废。\n" +
                        "\n" +
                        "严冬之色——画笔释放出其中已逝的严冬，释放冰霜气息使敌人止步。在指定点释放暴风雪，使目标地点3*3范围内敌人陷入2+神器实际等级 回合迟缓；以射弹形式瞄准。\n" +
                        "\n" +
                        "天际之色——画笔释放出其中已逝的梦境，释放梦境之影隐蔽自身。在自身周围产生暗夜迷雾，气体量为100+神器实际等级*25。\n" +
                        "\n" +
                        "使用：\n" +
                        "画笔以充能方式储存能量，上限为3+实际等级，每（120-该神器实际等级*5-已损失充能*8）回合获得一层充能。每次作画固定消耗一点充能。\n" +
                        "\n"),
                (
                        "实际等级上限为4，显示为+2/+5/+7/+10。\n" +
                        "\n" +
                        "升级：\n" +
                        "画笔需要依次投入以下类型的物品以献上你的追忆——\n" +
                        "1.一瓶冰爆魔药（画笔正在索取寒冷的回忆，请献上冰爆魔药）\n" +
                        "2.一把带有至少+2升级的，被鉴定的，不低于2阶的非诅咒武器（画笔正在索取可怖的回忆，请献上精良的武器）\n" +
                        "3.15点生命上限（画笔正在索取诞生前的回忆，请献上自己的一部分）\n" +
                        "4.一件带有至少+2升级的，被鉴定的非诅咒戒指（画笔正在索取骄盛的回忆，请献上精良的戒指）\n" +
                        "\n" +
                        "该神器每次升级会使玩家幻惑50回合，幻惑时再试图升级神器会显示\"你正陷入回忆中无法自拔，恐怕不能这样做了。\"\n" +
                        "\n" +
                        "神器充能：每回合充能0.1。")));

        changes.addButton (new ChangeButton (HeroSprite.avatar (HeroClass.MAGE, 13), "新皮肤：学院时光",
                "售价1500钴币\n\n原稿：Priestess\n\n绘制：Noah-7385 & Daniel-Calan\n\n茉莉就读于法师学院时的制服，在校时，她是数一数二的魔法尖子生。传闻她常独自待在图书馆最深处，研读那些失传已久的古老法术……"));

        changes.addButton( new ChangeButton( new TalentIcon(Talent.TESTED_HYPOTHESIS), Talent.TESTED_HYPOTHESIS.title(),
                "法师T1天赋，实验假设天赋更换为 灵光一闪"));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "changes"), false, null);
        changes.hardlight(CharSprite.WARNING);
        changeInfos.add(changes);

        changes.addButton (new ChangeButton (new ItemSprite(ItemSpriteSheet.BEACON), "皮肤下架说明",
                "由于 晚宴邀请 and 虔圣书徒 两款皮肤的画师单方面发狂，现制作组已与其永久解除合作，并永久移除所有与其有关的内容。\n" +
                        "对喜爱这两款皮肤的玩家深表歉意，但这也是不可抗力的因素，对于此前已拥有晚宴邀请的玩家，将在版本更新后免费赠送新皮肤：学院时光。\n" +
                        "对于此前已拥有虔圣书徒的玩家，将在更新后启动游戏后，自动发放500钴币。"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SCROLL_GOLD), ("金蝶模式V2.5"),
                (
                        "金蝶模式-V2.5\n\n" +
                                "_-_ 优化金蝶神器嬗变，现在只能嬗变未装备的神器\n" +
                                "_-_ 金蝶中与狐狸对话有概率获得全新特殊武器，开启特殊模式！")));

        changes.addButton(new ChangeButton(new Image(Assets.Sprites.SPINNER, 144, 0, 16, 16), Messages.get(ChangesScene.class, "bugfixes"),
                ("V0.9.5.0：\n\n" +
                        "_-_ 修复白浪刺剑武技先前可以以墙体为目标使用，无限距离且不消耗充能的严重问题\n" +
                        "_-_ 优化苍白花环新增特判：不会被拟态之王与浊焰魔女收走，防止利用该特性逃课成就\n" +
                        "_-_ 修复携带bzm的礼物会导致开灯不增加视野的问题\n" +
                        "_-_ 修复钻石大剑与轻音铃铛在乾坤宗师的\"伴生强化\"天赋下获取假升级的问题，虚拟等级仅显示，不再错误影响面板与实际效果\n" +
                        "_-_ 修复魔女的印记——浊燃祝福效果异常的问题，描述为20%全伤减免，此前错误实现了免疫法术伤害，现已修正为正确的20%全伤减免\n" +
                        "_-_ 修复灵魂卷轴部分设计问题 & 钻石大剑武技的异常问题\n"),
                (
                        "_-_ 修复莲娜Boss部分技能有可能卡死玩家的问题\n" +
                        "_-_ 修复部分极端情况下寻路发生了存档永久崩溃问题，更新该版本进入存档将恢复正常\n" +
                        "_-_ 修复在古堡全面搜查传送卡死在房间的问题，与0层一样，可以点击卡死固定传送回搜查入口点\n" +
                        "_-_ 修复空间残片在古堡三大小游戏中生效导致的各种问题\n" +
                        "_-_ 修复大冰杖在高等级因为移速减至100%卡死的严重问题\n" +
                        "_-_ 修复艾诺琳娜部分技能可能导致游戏闪退的严重问题\n" +
                        "_-_ 修复牧笛贴图尺寸对齐不一致的问题\n" +
                                "_-_ 修复天赋-戒指强化-对部分神器无加成的异常")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.BROKEN_RING), "破碎之环-T3-加强",
                Messages.get(BrokenRing.class,"desc")));


        changes = new ChangeInfo(Messages.get(ChangesScene.class, "nerfs"), false, null);
        changes.hardlight(Window.R_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.ARTIFACT_CAPE), "荆棘斗篷",
                "_-_ 物理直伤由等级削弱至等级/2\n" +
                          "_-_ 荆棘力场范围由半径等级/2削弱至半径等级/4 _向上取整_\n" +
                          "_-_ 隐身状态下开启荆棘力场会破除隐身状态"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.FAINT_GLIMMER), "无暇微光-T3-削弱",
                Messages.get(FaintGlimmer.class,"desc")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.HELL_BUTTERFLY), "炼狱赤蝶-T3-削弱",
                Messages.get(HellButterfly.class,"desc")));
    }

    public static void add_V0948_Changes(ArrayList<ChangeInfo> changeInfos ) {
        ChangeInfo changes = new ChangeInfo("v0.9.4.8-9", true, "");
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);
        changes.addButton(new ChangeButton(new Image("Ling.png", 0, 0, 16, 16), "开发者的话",
                "v0.9.4.8 — 完成于 2026-06-18 23:45\n\n" +
                        "距离上次写下这段心里话，已经是2023年10月6日，一晃近三年时光匆匆而过。\n" +
                        "曾经懵懂的大学生，如今也走过了许多路途——踏过祖国边疆，也穿梭于繁华都市。\n" +
                        "沿途见识百态，尝过挫折与坎坷，但始终不愿停下脚步，像一株百折不挠的野草稳步前行。\n\n" +
                        "回首望去，魔绫像素地牢早已从当初不起眼的小型模组，在地牢玩家圈子里拥有了属于自己的一席之地，这份成果让我由衷欣喜。\n" +
                        "更让我倍感温暖的是，制作组的伙伴们不断汇聚，队伍愈发壮大：\n" +
                        "Bzmdr、Kuzumi、Sotis、索托斯、手电\n" +
                        "Daniel Calan、寄神、犬罗、小叶、Archetto等制作组的成员\n\n" +
                        "还有每一位一路相伴的群友与玩家，你们是支撑魔绫持续走下去的全部动力。若无诸位，便没有如今的魔绫。\n\n" +
                        "我今年即将年满23岁，或许再过数年，生活琐事会让我无法再像现在这样高频更新、活跃在社区。\n" +
                        "但那一天尚且遥远，当下仍有无限值得珍惜的时光，愿我们都认真活好每一天。\n\n" +
                        "本次更新周期偏长，在此向大家致歉，近期现实生活繁杂，挤占了大量开发时间。\n" +
                        "本次更新内容体量虽不算庞大，但足够各位细细游玩。更新结束后，项目将正式转入「失落古墓」DLC的集中开发周期。\n" +
                        "期待下次相见时，我们能在古墓版本再度畅谈。最后祝愿所有冒险者游玩愉快！\n\n" +
                        "—— MLPD 主开发：JDSALing"));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "new"), false, null);
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new ArchettoSprite(), "弦事件调整",
                "现在给予弦珍贵的东西，将可以获得 _灵魂卷轴_。"));

        changes.addButton (new ChangeButton (new ItemSprite(ItemSpriteSheet.BEACON), "新道具：梦想通讯器",
                "完全隐藏道具，只能在异度时空获得（兑换码），可以在这里兑换任意一套时装皮肤。"));

        changes.addButton (new ChangeButton (new ItemSprite(ItemSpriteSheet.SKIN_14), "新皮肤：女仆红狐",
                "售价1500钴币\n\n作者：Priestess & 索托斯 & Daniel Calan\n\n炉边煮好了咖啡，主人，要不要来一杯歇歇？"));

        changes.addButton (new ChangeButton (HeroSprite.avatar (HeroClass.DUELIST, 14), "新皮肤：埃及艳后",
                "售价1500钴币\n\n作者：过街的白菜——人人喊吃 & 索托斯 & Daniel Calan\n\n大漠热风裹挟着金饰微光，绿洲的女王在此等候你的到来。"));

        changes.addButton (new ChangeButton (HeroSprite.avatar (HeroClass.DUELIST, 7), "武技实装・第二轮更新",
                "以下新增武技武器：\n" +
                        "国王大剑、倒悬的生命树、钻石大剑、丛林毒刺、白浪刺剑、烤鲱鱼、糯米大剑、五仁月饼、\n" +
                        "红魔巨剑、尚方宝剑、煮熟的尚方宝剑、嗜血荆棘、炸弹匕首、肃杀、重型弩炮、涤罪、卡戎的船桨、寻觅长枪、龙鳞 \n\n" +
                        "欢迎体验！"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.HHBlade), "新Boss专武：钻石大剑",
                "在未击败拟态之王时，首次击杀必定获得。之后武器加入生成池，拟态之王也有小概率掉落。\n\n" +
                        "武器数据：\n\n" +
                        "拟态之王的佩剑，由钻石制成的大剑，漂亮而致命。\n" +
                        "上面附带了一丝拟态之王的魔力，虽然在一定程度上限制了它，但似乎也带来了不错的效果\n" +
                        "4阶，5-25，1-6成长，1.5延迟，2距，17力\n" +
                        "对1距目标造成物理伤害并施加1/5伤害量回合数的中毒\n" +
                        "对2距目标造成法术伤害并施加1/5伤害量回合数的流血\n" +
                        "\n" +
                        "无法增加攻击距离"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.KING_SWORD), "新Boss专武：国王大剑",
                "在矮人国王处未获得‘掣君无刃’成就时，首次完成该成就必定获得。之后武器加入生成池，矮人国王也有小概率掉落。\n\n" +
                        "武器数据：\n\n" +
                        "矮人国王的仪式用剑，对于矮人来说是一把十足的重剑，就算如此你挥舞它也需要费一番力气\n" +
                        "对恶魔和精英敌人伤害增加50%\n" +
                        "有40%+等级x5的概率对敌人造成5+等级/2回合易伤状态\n" +
                        " 4阶17力，1-7成长，1.5延迟基础，10-35基础伤害\n" +
                        "注：该武器为贤者之剑迭代，老存档将会自动同步！"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.JUNGLE_SWORD), "新Boss专武：丛林毒刺",
                "在未击败克璃诺斯-森林意志时，首次击杀必定获得。之后武器加入生成池，克璃诺斯-森林意志也有小概率掉落。\n\n" +
                        "武器数据：\n\n" +
                        "从克璃诺斯之果身上拆下的一根强壮枝条，蕴含了极强的毒性以及那些触手的力量。挥舞起来很顺手，不过却不怎么锋利\n" +
                        "3阶，6-12，1-2成长，0.5延迟\n" +
                        "1距，14力\n" +
                        "每次攻击叠加(2LV+3)层中毒\n" +
                        "当中毒层数叠加至目标最大生命值/3层时，对目标施加缠绕与失明，持续回合数与中毒层数相等\n" +
                        "注：生命树也进行了重做"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.ARTIFACT_CAPE), ("神器重做：荆棘斗篷"),
                ("升级同暗影斗篷(10%充能对应斗篷1充能)，主动使用，可主动关闭，充能百分比式\n" +
                        "自然充能4t/1%，受到伤害额外加(本次伤害/2)%，神器充能1t/5%\n" +
                        "\n" +
                        "使用时1t/5%的消耗\n" +
                        "\n" +
                        "使用时(20+2LV)%~(30+4LV)%免伤\n" +
                        "使用时对半径为(LV/2)的圆形(向下取整)的敌人每回合造成LV点物理伤害并施加1.5LV回合数的流血(不可叠加，重复获取取最高)\n" +
                        "\n" +
                        "挨打使攻击目标受到本次原始伤害的反伤，并叠加LV回合数的流血")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.MAGNETIC_CROWN), ("新神器：引力王冠"),
                ("戴上这顶王冠时，你感受到了空间中微弱的磁力，这种力量也许能把你和其他生物拖向某一地点……\n" +
                        "\n" +
                        "使用消耗1点充能，点击任意视野内的地格，将距离那个地格最近的单位拖拽至此处，在一次使用中最多因此法位移3+等级*0.5格。\n" +
                        "（如果有相同距离判定则优先拉敌人）\n" +
                        "\n" +
                        "当视野内的一次性陷阱被触发时获得10经验，每获得50+7*等级点经验神器升一级。\n" +
                        "初始充能3，最大充能10，每升级一级获得一点最大充能。每50-等级回合恢复一点充能。\n" +
                        "\n" +
                        "神器充能效果为每回合恢复0.3点充能。\n" +
                        "诅咒效果为无法使用。")));

        changes.addButton( new ChangeButton( new TalentIcon(Talent.RUNIC_TRANSFERENCE), Talent.RUNIC_TRANSFERENCE.title(),
                "现在该天赋新增了其他英雄的嬗变策略，详情可参考该英雄的蜕变描述。"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.FLOWERY), "新书籍：元素编年史",
                        "大概率提供魔能透视，小概率提供元素祝福。\n" +
                        "在那些回忆商店有概率出现，出现时，绿林圣境守则书籍将不再该商店生成"));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "changes"), false, null);
        changes.hardlight(CharSprite.WARNING);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SEED_AIKELAIER), ("查种器V3.1"),
                ("1.移除强力搜查模式\n" +
                        "2.修复搜索过程中可能卡住的问题\n" +
                        "3.使用多线程提升查询速度（也是移除强力搜查模式的原因）\n" +
                        "4.查种结束后显示对应的物品楼层位置")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.ARTIFACT_HORN4), "丰饶之角",
                "现在贮存食物时，将自动跳转到食物袋！"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.RANDOM_CHEST), "存档提取系统",
                "鉴于0.9.4.8旧存档崩溃过多，但是存档克隆问题太多，所以加了这个，如果你真的需要老存档，欢迎自行提取并联系我们人工恢复。"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.LONGSWORD), "伤害系统v0.3",
                "现在真实伤害将会破盾，请万般小心！"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.LANTERNB), "灯火前路：v3.3",
                "现在灯火25以下后，常规怪物不再掉落物品。"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.RING_DIAMOND), "戒指重构",
                "原有韧性、元素、精准、闪避四枚戒指实战强度偏弱，本次更新将其整合重构，替换为两枚全新戒指：\n\n" +
                        "_-_ 庇护之戒：同时提供韧性与元素抗性加成\n" +
                        "_-_ 集中之戒：同时提升命中精准与闪避能力\n\n" +
                        "注：旧存档内的对应戒指会自动转换，若出现效果失效问题，取下戒指重新装备即可恢复正常。"));

        changes.addButton(new ChangeButton(Icons.get(Icons.DISPLAY), ("UI优化"),
                ("_-_ 现在Buff显示进行了优化，特别感谢Shower-沐沐的帮忙\n" +
                        "_-_ 现在Boss血条同步了破碎3.3.8，并且追加了血条动画，小血条也同步加入\n" +
                        "_-_ 部分UI界面进行了优化迭代")));

        changes.addButton(new ChangeButton(new Image(Assets.Sprites.SPINNER, 144, 0, 16, 16), Messages.get(ChangesScene.class, "bugfixes"),
                ("V0.9.4.9：\n\n" +
                        "_-_ 修复旧存档兼容性问题导致的各种异常\n" +
                        "_-_ 修复引力王冠的一些崩溃问题\n" +
                        "_-_ 修复怪物不掉落东西的异常问题\n" +
                        "_-_ 修复女猎三皮伤害异常的问题\n" +
                        "_-_ 修复Bzmdr礼物英雄视野异常的问题\n" +
                        "_-_ 修复蓄血圣杯可以在荆棘激活时献祭的异常\n" +
                        "_-_ 修复部分戒指的数值显示异常\n" +
                        "_-_ 修复英雄小人素材缺少1px的问题，来自watabou的特性（2014-07-27）在4349天后被处理\n" +
                        "_-_ 修复部分徽章无法显示的异常\n" +
                        "_-_ 修复变形天赋文本不显示的问题\n"+
                        "_-_ 粽子的生成概率下调至0.85f，比肉馅饼稍微低了一些，而不是之前的3权重"),
                (	    "V0.9.4.8：\n\n" +
                        "_-_ 修复异果层自爆会摧毁物品的异常\n" +
                        "_-_ 修复在br1层触发传送类陷阱/空间残片会导致地上跟着一起传送(3*3范围)的物品消失\n" +
                        "_-_ 多Boss血条移除，因为这导致了很多崩溃\n" +
                        "_-_ 修复石油大井部分文案异常\n" +
                        "_-_ 修复星尘藏品会导致主动效果回合全部减半的异常\n" +
                        "_-_ 修复商人佩剑倒卖也要打折的异常\n" +
                        "_-_ 修复新0层可使用返回晶柱的异常\n" +
                        "_-_ 创世神之心现在不会再被祝福\n" +
                        "_-_ 修复近期的工单，游戏崩溃等相关问题")));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "nerfs"), false, null);
        changes.hardlight(Window.R_COLOR);
        changeInfos.add(changes);

        Image s =new CrivusStarFruitsSprite();
        s.scale.set(PixelScene.align(0.8f));
        changes.addButton(new ChangeButton(s, ("异果调整"),
                ("_-_ 现在异果二阶段的触手可以被攻击，攻击会提供给英雄少量灵视，在异果战斗结束后会去除灵视效果（无论你有多少回合）\n" +
                        "_-_ 异果新增 丛林毒刺 Boss专武")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.GREENBOOKS), "绿林圣境守则书籍调整",
                "绿林圣境守则普通效果更改，改成给予0-20树肤。"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.WAND_HAND_CONTROL), "法师之手调整",
                "鉴于目前法师之手轻微超模，将法师之手英雄可见视野移除。"));

        changes.addButton(new ChangeButton(new PumkingBomberSprite(), "南瓜姜饼人调整",
                "鉴于目前与时间气泡有严重卡死冲突且短时间无法解决，在困难模式下将自动死亡，但无经验提供。"));

    }

    public static void add_V0945_Changes(ArrayList<ChangeInfo> changeInfos ) {
        ChangeInfo changes = new ChangeInfo("v0.9.4.5", true, "");
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "new"), false, null);
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(Icons.get(Icons.AUDIO), ("新原创音乐：王宫议事-将军"),
                ("矮人将军专属音乐，现已正式到来。\n\nBy Tatsro")));

        changes.addButton( new ChangeButton(HeroSprite.avatar(HeroClass.MAGE, 1), "大立绘更新",
                "原皮大立绘进行迭代更新"));

        changes.addButton(new ChangeButton(new ShopkKingSprite(), ("抢劫商店优化"),
                ("如果拾取回溯之书，则不能前往抢劫。")));

        Image s =new CrivusStarFruitsSprite();
        s.scale.set(PixelScene.align(0.8f));
        changes.addButton(new ChangeButton(s, ("异果优化"),
                ("死亡时将产生延时爆炸。")));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "changes"), false, null);
        changes.hardlight(CharSprite.WARNING);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new Image(Assets.Sprites.SPINNER, 144, 0, 16, 16), Messages.get(ChangesScene.class, "bugfixes"),
                (	    "V0.9.4.5：\n\n" +
                        "_-_ 修复大雷霆法杖ARC效果可能空指针导致的闪退游戏异常\n" +
                        "_-_ 修复解离法杖不能穿透免伤的异常\n" +
                        "_-_ 修复地狱赤蝶在以下情况的异常\n" +
                        "_-_ ①磷火飞镖扎幻想结界水晶现在可以上地狱火\n" +
                        "_-_ ②地狱火现在可以清除异果三阶段的护盾\n" +
                        "_-_ 修复藏品望远镜导致投掷物打开面板异常\n" +
                        "_-_ 修复近期的闪退崩溃相关问题")));
    }

    public static void add_V0942_Changes(ArrayList<ChangeInfo> changeInfos ) {
        ChangeInfo changes = new ChangeInfo("v0.9.4.2", true, "");
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "new"), false, null);
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(Icons.get(Icons.LANGS), ("语言更新：繁体中文"),
                ("来自Sotis的繁体中文已经更新\n\n当前繁体中文语言包版本：2026/4/16")));

        changes.addButton( new ChangeButton(new BuffIcon(BuffIndicator.ANCIENT_SURVEY, true), "远古遗迹Buff",
                "现在游玩远古遗迹，可以实时查看自己的调查点数。"));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "changes"), false, null);
        changes.hardlight(CharSprite.WARNING);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(Icons.get(Icons.INFO), ("伤害系统v0.2"),
                ("修复伤害系统默认为魔法伤害图标的显示，伤害实际来源是没有问题的。\n\n并且现在真实伤害拥有独特图标：绿剑")));

        changes.addButton(new ChangeButton(new Image(Assets.Sprites.SPINNER, 144, 0, 16, 16), Messages.get(ChangesScene.class, "bugfixes"),
                (	    "V0.9.4.2：\n\n" +
                        "_-_ 修复雷霆法杖ARC效果可能空指针导致的闪退游戏异常\n" +
                        "_-_ 修复英雄护甲一个潜在的可能导致空指针的问题闪退游戏异常\n" +
                        "_-_ 修复Boss多血条渲染潜在的一些问题\n" +
                        "_-_ 修复部分远古存档徽章更新后的闪退，但部分过于老旧版本的徽章可能会直接作废\n" +
                        "_-_ 修复糯米大剑的一些潜在游戏崩溃问题\n" +
                        "_-_ 修复因伤害系统改变，远古遗迹怪物部分技能异常\n" +
                        "_-_ 优化法师之手图鉴显示需求\n" +
                        "_-_ 优化传送方法底层代码")));


        changes = new ChangeInfo(Messages.get(ChangesScene.class, "nerfs"), false, null);
        changes.hardlight(Window.R_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new NyarlathotepSprite(), ("古堡奈亚调整"),
                ("奈亚子生成陷阱现在不包含缴械陷阱")));
    }

    public static void add_V0940_Changes(ArrayList<ChangeInfo> changeInfos ) {
        ChangeInfo changes = new ChangeInfo("v0.9.4.0-1", true, "");
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "new"), false, null);
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(Icons.get(Icons.LANGS), ("语言更新：英文"),
                ("英文翻译更新，本次使用PDTR和英文翻译组初审通过，也许还有诸多问题，不过翻译完善率已达到95%")));

        changes.addButton(new ChangeButton(Icons.get(Icons.AUDIO), ("音乐调整"),
                ("魔绫像素地牢音乐正在进行原创迭代，因此部分音乐已有调整。")));

        changes.addButton(new ChangeButton(Icons.get(Icons.BADGES), ("新-隐藏徽章"),
                ("新的隐藏徽章现已上线，游玩游戏获得！\n\n" +
                        "隐藏徽章：与子偕行")));

        changes.addButton(new ChangeButton(Icons.get(Icons.NEWS), "在线兑换码系统",
                "全新在线兑换码系统实装，可通过落白商店或游戏菜单兑换奖励。\n\n" +
                        "从0.9.4.0开始，兑换码将在游戏新闻，官方群动态更新。"));

        changes.addButton(new ChangeButton(Icons.get(Icons.CATALOG), "排行榜收藏夹系统",
                "排行榜收藏夹功能上线，可收藏关注心仪的排行榜记录。\n\n至多可记录20份"));

        changes.addButton(new ChangeButton(new DogDogMusicSprite(),"0层内容更新",
                "常规0层完善推进，新增大量NPC与交互内容。\n" +
                        "- 新增0层NPC：犬、A神、幽寂\n" +
                        "- 薄绿每局30%概率在旅馆出现\n" +
                        "- 犬罗固定在旅馆出现\n" +
                        "- 旅馆四组桌子随机NPC组合实装"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.CICRE_MUSIC), "新武器：轻音铃铛",
                "身形移动，便会打断鸣响的连击。\n攻击奏响「轻音」，连续攻击引动「回音」"));

        changes.addButton(new ChangeButton(new KusumiSprites(), "久住事件推进",
                "久住相关剧情持续更新，全新相关事件等待探索。"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.HELL_BUTTERFLY), "新藏品：炼狱赤蝶",
                "你获得<#E5579A>磷火和地狱火<RGB>免疫，在怪物被施加_磷火_时替换为<#E94134>地狱火<RGB>。携带地狱火的怪物每回合受到<#E94134>20%最大生命值<RGB>的魔法伤害，对于没有<#E94134>任何精英或突变词条的怪物，伤害类型变为真实<RGB>。\n\nBoss单位携带地狱火时，效果改为每回合受到<#E94134>20点魔法伤害<RGB>，并清空身上的任何护盾。地狱火可以像磷火一样传播。\n\n“扣1送地狱火”\n\n“骗你的，不扣也送。嘻嘻。”"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SPACE_DEBRIS), "新藏品：空间残片",
                "某处被强行撕裂开的空间崩裂出的碎片，似乎并不能借助它的力量…\n\n每<#52B9D8>50回合进行一次本层的随机传送（不会传送到被钥匙门封锁的房间里）<RGB>， 如果主动跨层传送将会在原传送位偏移3层(不会进入新楼层)。\n\n持有时，每次使用被残片传送，或使用传送卷轴，或触发传送/虫洞/扭曲陷阱都会<#52B9D8>损失10%当前生命值<RGB>（生命值为1时可致死），如果是残片传送，还能获得<#52B9D8>2回合眩晕<RGB>"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.EASTER_EGG), "清明+复活-双节活动",
                "清明限定复活活动正式开启，参与可获得对应活动奖励。"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SHOP_SWORD), "新武器：商人佩剑",
                "商人佩剑正式加入，将自动替换旧版存档中的手斧。\n\n它通常作为商人之间用来互相证明身份的道具，但在应急情况下你也可以把它当做武器。\n\n这把武器目前可以使商人降价 10% ，最高降价90%%。"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.UNLESSFLOWER), "新物品：不朽花环",
                "看上去是用不知名的花朵与坚韧的藤条编织而成的花环。戴在头上时，你几乎感受不到它的重量。\n\n全新十字架类物品，当死亡时，该优先级最高"));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "changes"), false, null);
        changes.hardlight(CharSprite.WARNING);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new MoonCatSprite(), "0层NPC规则",
                "老板娘：完成13挑以上后，给予额外净化药剂\n\n" +
                        "以下为常规，无需13挑：\n"+
                        "一号桌子（随机2人）：雨夜、小骑士、晓梦\n" +
                        "二号桌子（随机2人）：月华、狐狸、魔法绵羊、喵音·椛\n" +
                        "三号桌子（随机2人）：紫澪、小蓝、深海、浅月深白\n" +
                        "四号桌子（斗地主常驻）：小叶、琴里、Choco"));

        changes.addButton(new ChangeButton(new ATRISprite(), "2楼NPC刷新",
                "澪：概率出没，无限制\n" +
                        "2号房间：萝卜子默认常驻，可兑换口粮换皮\n" +
                        "1号房间：30%概率出现莲娜（完成抢劫事件），奖励烈焰药剂\n" +
                        "3号房间：30%概率出现冬铃（击败冰雪魔女），奖励冰霜药剂"));

        changes.addButton(new ChangeButton(new SliceGirlSprite(), "古堡分数系统",
                "【刻耳柏洛斯】\n" +
                        "- 恶狗扑食每击中玩家：-200分\n" +
                        "- 凝血晶体每吸收一次：-100分\n" +
                        "- 击败Boss：+6000分\n\n" +
                        "【墨菲厄斯】\n" +
                        "- 小游戏结束后：获得总分×0.25\n" +
                        "- 机械之柱抛射体中心命中：-300分\n" +
                        "- 时间之柱激光命中：-400分\n" +
                        "- 放逐Boss：+10000分"));

        changes.addButton(new ChangeButton(new Image(Assets.Sprites.SPINNER, 144, 0, 16, 16), Messages.get(ChangesScene.class, "bugfixes"),
                (	    "V0.9.4.1：\n\n" +
                        "_-_ 修复空间残片在1血时传送不致死\n" +
                        "_-_ 修复0层法伊娜未生成\n" +
                        "_-_ 修复空间残片传送会触发很多次扣血，导致血量迅速降低\n" +
                        "_-_ 修复指南书未在0层生成\n" +
                        "_-_ 修复在商人处回购不消耗金币\n" +
                        "_-_ 修复炼金指南中部分炼金能量不一致\n" +
                        "_-_ 修复轻音铃铛武器效果异常问题\n" +
                        "_-_ 修复0层时装自选凭证未生成的问题\n" +
                        "_-_ 修复幽寂未在孤城生成的问题\n" +
                        "_-_ 修复矮人将军处小叶错误生成的问题")));

        changes.addButton(new ChangeButton(new Image(Assets.Sprites.SPINNER, 144, 0, 16, 16), Messages.get(ChangesScene.class, "bugfixes"),
                ("_-_ 修复幸运手套回购Bug\n" +
                        "_-_ 修复微光向导在Boss层逃课问题\n" +
                        "_-_ 修复无用之盾未生效问题\n" +
                        "_-_ 部分地牢底层代码优化\n" +
                        "_-_ 开发者模式状态查看器新增常规/综合掉落率\n" +
                        "_-_ 优化异果层判定，未锁定楼层可召唤盟友\n" +
                        "_-_ 绝对失明效果正式启用\n" +
                        "_-_ 新战法重命名：敕灵天女\n" +
                        "_-_ 修复吃豆人地图无法拾取有形之手法杖\n" +
                        "_-_ 修复创世神之心活死人问题\n" +
                        "_-_ 修复共生、胭脂物品掉落异常\n" +
                        "_-_ 修复古堡非彩蛋结局无法获得挑战徽章\n" +
                        "_-_ 修复磷焰飞镖部分问题\n" +
                        "_-_ 修复小叶跨存档阻止下楼问题")));

        changes.addButton( new ChangeButton(new Image(Assets.Environment.TILES_SEWERS, 48, 80, 16
                , 16), "房间/事件改动",
                        "优化慧眼墓碑房间、黑魂事件\n\n" +
                                "现在在触发这两个事件后，将在重生十字架（未祝福）里面有相应的提示"));

        changes.addButton(new ChangeButton(Icons.get(Icons.CHALLENGE_ON), ("药水癔症v0.4"),
                ("现在全肉大饼可显示激活力量的概率区间。")));

        changes.addButton(new ChangeButton(new RivalSprite(), ("黑魂事件"),
                ("在灯火低于40+未祝福的十字架会出现黑魂，现在黑魂你可以看见，并且黑魂的描述也有所优化")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SKELETONGOLD), ("染血金币控制终端"),
                ("现在里面的选中可以常驻，无需每局重新勾选Boss。")));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "nerfs"), false, null);
        changes.hardlight(Window.R_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(Icons.get(Icons.WARNING), "内容延期",
                "螃蟹王Boss更新延期，具体上线时间日后再议。"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SPACE_DEBRIS), "空间残片",
                "现在只有主动传送扣血了，且变为区间8~15%"));

        changes.addButton(new ChangeButton(new FodderSprite(), "恶魔盛宴",
                "因为其AI逻辑特殊性，现在胭脂触发沉沦恶魔盛宴时，恶魔盛宴立刻死亡。"));

        changes.addButton( new ChangeButton(new TalentIcon(Talent.STRONGMAN), "天赋调整",
                        "排山倒海调整：\n" +
                        "修复排山倒海加成异常，现在不会+1因为Bug就吃到全部精准了。"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.CATGIRL_COSPLAY), "猫娘cosPlay",
                "触发概率从12%→3.25%"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.BROKENBONE), "折断之骨",
                "幸运掉落从降至30%-->降至70%"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.BROKEN_RING), "破碎之环",
                "正在优化该藏品的手感，本版本暂时移除生成"));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "buffs"), false, null);
        changes.hardlight(Window.GREEN_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.BOMB), "炸弹加强",
                "电击炸弹改为雷霆炸弹，奥术改为奥磷炸弹"));

        changes.addButton(new ChangeButton(Icons.get(Icons.UP_DICT), "破碎间接同步",
                "_-_ 涌流附魔特效同步\n" +
                        "_-_ 焰浪、冲击波、雷霆、战法技能同步\n" +
                        "_-_ 大雷、磷火战法技能与雷霆、焰浪一致迭代\n" +
                        "_-_ 同步破碎新饰品：雪貂绒束、幻象裂镜\n" +
                        "_-_ 全面同步破碎炸弹\n" +
                        "_-_ 全面同步破碎闪避图标，新增鱼甲闪避图标"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.HIGHTWAND_3), "磷焰法杖加强",
                "现在施法与焰浪法杖范围一致，但磷焰的火焰持续比焰浪久。并且可穿透。"));
    }

    public static void add_V0931_Changes(ArrayList<ChangeInfo> changeInfos ) {
        ChangeInfo changes = new ChangeInfo("v0.9.3.1", true, "");
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "new"), false, null);
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new Image(Assets.Interfaces.HAICONS, 32, 0, 16, 16), "困难模式-2026",
                "困难模式重磅回归！欢迎前来测试！\n" +
                        "详情请参考难度描述中的介绍。"));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.KILL_EYES), "猎杀者之眼-T3-正面",
                Messages.get(KillEye.class,"desc")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.PURE_ROUGE), "珍贵的胭脂-T3-正面",
                Messages.get(PureRouge.class,"desc")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.FAINT_GLIMMER), "无暇微光-T3-正面",
                Messages.get(FaintGlimmer.class,"desc")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.DIRT_KNIFE_STAND), "土刀架-T2-负面",
                Messages.get(Dirt_KnifeStand.class,"desc")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.CATGIRL_COSPLAY), "猫娘cosply手册-UNDEF",
                Messages.get(CatGirlCosplay.class,"desc")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.RESOLVE_DIE), "去往死的决意-UNDEF",
                Messages.get(DeadOrAlive.class,"desc")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.DREAM_SEED), "梦之种-UNDEF",
                Messages.get(DreamSeed.class,"desc")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.NOTEOFBZMDR), "Bzmdr的笔记-T3-负面",
                Messages.get(NoteOfBzmdr.class,"desc")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.BROKEN_RING), "破碎之环-T3-负面",
                Messages.get(BrokenRing.class,"desc")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.STAR_DUST), "星尘-T3-负面",
                Messages.get(StarDust.class,"desc")));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "changes"), false, null);
        changes.hardlight(CharSprite.WARNING);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SEED_FADELEAF), "种子系统优化",
                "同一个种子，不同的生成问题由来已久。\n\n" +
                        "我已经在新版进行了优化，可保证主楼层95%吻合度，子楼层暂时还在思考解决方法。"));

        changes.addButton(new ChangeButton(Icons.get(Icons.PREFS), ("杂项改动"),
                ("1.素材优化迭代\n" +
                        "2.墓志铭文案修改\n" +
                        "3.骸骨房间英雄遗骸改为箱子")));

        changes.addButton(new ChangeButton(new Image(Assets.Sprites.SPINNER, 144, 0, 16, 16), Messages.get(ChangesScene.class, "bugfixes"),
                ("_-_ 修复盗贼角色皮肤未生效的问题\n" +
                        "_-_ 修复金蝶0分倍率异常\n" +
                        "_-_ 修复藏品高SDK的异常\n" +
                        "_-_ 修复土刀架造成的黄饿不回血的异常\n" +
                        "_-_ 修复古神Boss极端情况下的无敌异常\n" +
                        "_-_ 修复跳楼房在子层生成异常\n" +
                        "_-_ 修复猎杀者的独眼的穿甲对猎杀者自身的必定伏击不生效的异常\n" +
                        "_-_ 修复在小叶处选择获取三阶藏品时有概率获得垃圾(藏品池未空)的异常\n" +
                        "_-_ 修复部分楼层无视小叶直接下楼的卡死")
        ));

        changes.addButton(new ChangeButton(Icons.get(Icons.DISPLAY), ("显示调整"),
                ("_-_ 现在支持多Boss血条\n" +
                        "_-_ 现在特殊皮肤不再显示草")));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "nerfs"), false, null);
        changes.hardlight(Window.R_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.TREELIST), ("调整"),
                ("每下攻击攒2+等级/5 生命护盾量，上限20+等级*2\n" +
                        "储存盾量只可吸收奥术护盾，不吸收生命护盾")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.ARMORSCALESOFBZMDR), "Bzmdr的盔甲鳞片-降级到T1",
                Messages.get(ArmorScalesOfBzmdr.class,"desc")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.HEARTOFCRYSTALFRACTAL), "水晶之心的噩梦-T1-负面",
                Messages.get(HeartOfCrystalFractal.class,"desc")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.PORTABLEWHETSTONE), "携带型砥石-T1-正面",
                Messages.get(PortableWhetstone.class,"desc")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.BROKENBONE), "折断之骨-T1-负面",
                Messages.get(BrokenBone.class,"desc")));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "buffs"), false, null);
        changes.hardlight(Window.GREEN_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.DELICIOUSRECIPE), "惠民食谱-T1-正面",
                Messages.get(DeliciousRecipe.class,"desc")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.MONOCULAR), "单筒望远镜-T2-正面",
                Messages.get(Monocular.class,"desc")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.YANSTUDYINGPAPERTWO), "言的研究手稿<其二>-T2-正面",
                Messages.get(YanStudyingPaperTwo.class,"desc")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.WENSTUDYINGPAPERONE), "文的研究手稿<其一>-T2-正面",
                Messages.get(WenStudyingPaperOne.class,"desc")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.YANSTUDYINGPAPERONE), "言的研究手稿<其一>-T2-负面",
                Messages.get(YanStudyingPaperOne.class,"desc")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.KINGHTSTABBINGSWORD), "迅捷骑士刺剑-T2-正面",
                Messages.get(KnightStabbingSword.class,"desc")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.RAPIDEARTHROOT), "速生地缚根-提升到T2",
                Messages.get(RapidEarthRoot.class,"desc")));

    }

    public static void add_V0925_Changes(ArrayList<ChangeInfo> changeInfos ) {
        ChangeInfo changes = new ChangeInfo("v0.9.2.5-6", true, "");
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "new"), false, null);
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new WhiteGirlSprites(), ("魔绫5岁啦！"),
                ("2021-2-12---2026-2-12\n\n五载同行，共赴新程\n" +
                        "祝所有魔绫地牢玩家心想事成，鸿运当头，马到成功。")));

        changes.addButton(new ChangeButton(Icons.get(Icons.WARNING), ("新系统：突发事件"),
                ("新系统：突发事件 开始投入测试，它会让你的冒险增加更多随机性。\n\n" +
                        "_-_ No.1---突发事件-冰与火之歌\n" +
                        "_-_ 触发说明：与莲娜战斗时，有20% + 挑战数量 x 5%的概率出现。\n" +
                        "_-_ 事件说明：冰雪魔女-冬铃加入本场战斗，且冬铃的行为发生改变。")));

        changes.addButton(new ChangeButton(new ElementalSprite.HaloFire(), ("新怪物：磷焰精英"),
                ("火元素生成时有10%的概率变成该怪物，击败必定掉落一瓶龙王祝福合剂。")));

        changes.addButton(new ChangeButton(Icons.get(Icons.NEWS), ("新兑换码：FiveYearsOld"),
                ("进入游戏通过落白商店 或者 游戏菜单 获取奖励！\n\n有效期：2026-3-4 00:00前")));

        changes.addButton(new ChangeButton(Icons.get(Icons.DISPLAY), ("新系统：周年庆UI"),
                ("现在可以自选周年庆了，默认五周年，从2周年-5周年均可选择。")));

        changes.addButton(new ChangeButton(Icons.get(Icons.LANGS), ("语言更新：繁体中文"),
                ("来自Sotis提供的繁体中文已经更新。")));

        changes.addButton(new ChangeButton(Icons.get(Icons.UP_DICT), ("0层翻新"),
                ("0层再次翻新，接近30个NPC加入，还要各种各样的新年赠送，欢迎各位游玩！")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.BZMDR_GIFT), ("新物品：Bzmdr的新年礼物"),
                ("想要挑战极限？那就战！！！")));

        changes.addButton(new ChangeButton(Icons.get(Icons.CATALOG), ("上下楼文本更新"),
                ("五周年更新了全新38个文本，来自众多的玩家投稿。\n\n让你上下楼也会有新的体验！")));

        changes.addButton(new ChangeButton(new ClearElemtGuardGirlSprites(), ("法伊娜后续剧情"),
                ("火龙事件之后，新年即将到来之际，法伊娜突然离开了小镇，她去了哪里？\n\n前往火龙曾经的巢穴，或许会有情报。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.MOTO_BREW), ("新物品：莫洛托夫烈焰特调"),
                ("一瓶冒着火星的琥珀色烈酒，瓶塞缠裹着浸油火绒。\n\n饮用后可获得治疗、激素涌动、极速与火焰之力加持，但酒性刚烈，饮用后会短暂头晕目眩。")));

        changes.addButton(new ChangeButton(Icons.get(Icons.BADGES), ("新-普通徽章 & 隐藏徽章"),
                ("新的一批普通 & 隐藏徽章现已上线，游玩游戏获得！\n\n" +
                        "普通徽章：尽竭\n\n" +
                        "隐藏徽章：勇敢者的印记")));

        changes.addButton(new ChangeButton(new KusumiSprites(), ("久住新年特别版"),
                ("新年到来之际，她却只能在无尽轮回中默默等待毁灭降临，如果你能去看看她，说不定会感谢你呢。\n\n" +
                        "在9层下楼携带一种特殊的信物将有概率前往。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.Flower_Cake), ("新食物：桃花饼"),
                ("与新年小镇的白宴交谈可获得。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.BLESS_SCROLL), ("新物品：赐福卷轴"),
                ("与新年小镇的小叶交谈可获得。")));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "changes"), false, null);
        changes.hardlight(CharSprite.WARNING);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new Image(Assets.Sprites.SPINNER, 144, 0, 16, 16), Messages.get(ChangesScene.class, "bugfixes"),
                            ("_-_ 修复拟态之王的无敌异常\n" +
                             "_-_ 修复白浪刺剑的部分判定导致的游戏崩溃问题\n" +
                             "_-_ 修复法师之手极端情况下的卡死问题"),

                            ("_-_ 修复部分素材的渲染异常崩溃\n" +
                            "_-_ 修复低安卓系统，部分新API无法调用导致的崩溃异常\n" +
                            "_-_ 修复FireBase上面提到的一系列崩溃异常\n" +
                            "_-_ 修复烈阳&暗金护符在魔法免疫下仍可使用的问题\n" +
                            "_-_ 修复藏品重复问题")

        ));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.TREELIST), ("调整"),
                ("二阶，力量需求13\n" +
                        "\n" +
                        "初始3-14，成长1-1\n" +
                        "\n" +
                        "初始护甲0-3，成长0-1\n" +
                        "\n" +
                        "这把武器可以积蓄生命能量以释放生命护盾，上限为30+5*武器等级\n" +
                        "\n" +
                        "攻击将积攒2+0.2*等级点护盾。可以花费1回合将这些护盾释放出来。\n" +
                        "\n" +
                        "能够吸收空气中魔力生长的植物。")));

        changes.addButton(new ChangeButton(Icons.get(Icons.PREFS), ("杂项改动"),
                ("1.素材优化迭代\n" +
                        "2.部分文案优化迭代\n" +
                        "3.V3对话框已重构，可直接跳过（除部分关键剧情无法跳过）\n" +
                        "4.火龙剧情优化，撒谎分支路线移除\n" +
                        "5.游戏新闻界面滑动区域优化，请在右侧区域滑动")));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "nerfs"), false, null);
        changes.hardlight(Window.R_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(Icons.get(Icons.BADGES), ("徽章移除"),
                ("药水研究员，道具专家，卷轴研究员因无法获取现已移除。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.HIGHTWAND_7), ("法杖调整"),
                ("_-_ 大冰杖每级额外减速5%\n" +
                        "_-_ 烈阳每五级可以多召唤一个太阳，初始只能召唤一个太阳，每点充能只能续2回合命\n" +
                        "_-_ 老魔杖在转职战斗巫女(旧版)的时候大幅度提升基础数值，小幅度调整成长\n" +
                        "_-_ 共生法杖将无法受到任何形式的充能，只能在每获得半级经验的时候充能一次")));

        changes.addButton(new ChangeButton(new AoReadyDragonSprite(), ("奥尔祖龙"),
                ("由于剧情编写组上有一个错误的乌龙，导致此怪诞生。此怪与现有新剧情框架冲突，故而移除。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.LINGPEA), ("棱晶调整"),
                ("每75回合生成20回合的丛林守护之盾。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.WEAPON_HOLDER), ("寒冰神扇"),
                ("此武器正式移除。")));
        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.WEAPON_HOLDER), ("终焉"),
                ("此武器正式移除。")));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "buffs"), false, null);
        changes.hardlight(Window.GREEN_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.FIVEREN), ("五仁月饼"),
                ("完成中秋节事件且获得真结局后，该武器可在游戏内生成。")));


    }

    public static void add_V0920_Changes(ArrayList<ChangeInfo> changeInfos ) {
        ChangeInfo changes = new ChangeInfo("v0.9.2.0", true, "");
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "new"), false, null);
        changes.hardlight(Window.GREEN_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(Icons.get(Icons.NEWS), ("新兑换码：Pre-5YearsOld"),
                ("进入游戏通过落白商店 或者 游戏菜单 获取奖励！\n\n有效期：2026-2-12 22:00前")));

        changes.addButton(new ChangeButton(Icons.get(Icons.CATALOG), ("新系统：效果百科"),
                ("在图鉴中新增效果百科，目前尚不完善，后续版本会陆续完善。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SKIN_11), ("新皮肤：晚宴邀请"),
                ("已可在时装商人处购买，售价1500钴币")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.OLDSUNSHADOW), ("新道具:往日投影"),
                ("水晶上面映射出各种可能性，你能否找到属于你的位面？")));

        changes.addButton(new ChangeButton(Icons.get(Icons.DISPLAY), ("材质包系统1.0"),
                ("材质包系统正式登场，目前预置了5个材质包，你也可以自行定制材质包。\n\n" +
                        "如要定制材质包，请查阅游戏新闻材质包置顶使用说明。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.BOMB_SWORD), ("新武器：炸弹匕首"),
                ("炸弹匕首重做归来，并实装了动画效果！\n\n这件武器会在击杀敌人时有概率获取一枚弹药，通过升级该武器可以提高概率，和解锁更加强大的炸弹。" )));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.WAND_HAND_CONTROL), ("新战法相关调整"),
                ("新增以下功能\n\n" +
                        "1.针对于部分特殊地图（异果，小游戏地图）将自动死亡并掉落物品在英雄脚下\n" +
                        "2.现在装配法杖的充能数看得见了\n" +
                        "3.装配法杖现在有右侧快捷键了\n" +
                        "4.当老魔杖耗尽时，将自动转为近战攻击，每次攻击都会给予英雄1回合敌意效果\n" +
                        "5.现在法师之手控制器检测到法师之手不存在时，贴图持续闪红光且快捷键直接变成【召唤】\n" +
                        "6.现在法师之手不会再寻找不存在的敌人\n" +
                        "7.现在法师之手装配老法杖时，近远智能使用，而不是冷却期间发呆\n" +
                        "8.魔力补偿天赋废弃\n" +
                        "9.魔力汲取天赋实装\n" +
                        "10.实现哨位适配，法师之手巡查AI，视野共享\n" +
                        "11.多样打击现在只需要英雄背包有老魔杖或法师之手有老魔杖即可触发")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.STORYBOOKS), ("新开发者工具:思维之书"),
                ("进入各种领袖的思维，去回忆那些和它们的决战。")));


        changes = new ChangeInfo(Messages.get(ChangesScene.class, "changes"), false, null);
        changes.hardlight(CharSprite.WARNING);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SEAL), ("精巧纹章天赋调整"),
                ("精巧纹章天赋生效时，可对纹章使用祛邪卷轴；诅咒菱晶现在也可以对诅咒纹章提供一次永久升级。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SCROLL_GOLD), ("金蝶模式调整"),
                ("1.金蝶任务2：每大层至多因为猎杀金蝶怪物获得额外1次嬗变，五区累计总计5次嬗变\n" +
                        "2.修复抢劫可上楼导致的严重bug")));

        changes.addButton(new ChangeButton(new NyarlathotepSprite(), ("古堡奈亚调整"),
                ("奈亚子生成陷阱现在不包含塌方陷阱")));

        Image sss =new MyCoreHeartSprite();
        sss.scale.set(PixelScene.align(0.4f));
        changes.addButton(new ChangeButton(sss, ("古堡宇宙之心调整"),
                ("_往昔的幻影_若转化为友方阵营将会被宇宙之心处决")));


        changes.addButton(new ChangeButton(new Image(Assets.Sprites.SPINNER, 144, 0, 16, 16), Messages.get(ChangesScene.class, "bugfixes"),
                ("1.修复部分素材的渲染异常崩溃\n" +
                        "2.修复英雄存活读取的优先级异常崩溃\n" +
                        "3.修复风暴雷霆法杖的一些异常崩溃\n" +
                        "4.修复法师之手的传送异常崩溃，无限卡死修复\n" +
                        "5.修复法师之手瞬间指向异常"),
                ("6.修复法师之手无法充能\n" +
                        "7.修复属性查看器会导致英雄buff显示异常问题\n" +
                        "8.修复激流陷阱越界异常\n" +
                        "9.升降器现在至多降到5子层\n" +
                        "10.修复解离战法的攻击距离增加效果异常" ),

                ("11.修复老魔杖没有说明战法效果的文本\n" +
                        "12.少量文案错误修正\n" +
                        "13.血饮附魔异常修复，现在不能对中立与友方生物生效\n" +
                        "14.修复烟雾体索敌距离异常\n" +
                        "15.修复狱火附魔受奥术加成的一些异常"),

                ("16.修复拟态之王坠楼导致死档\n" +
                        "17.修复空间信标未判定锁定楼层的异常\n" +
                        "18.现在子层死亡的遗物背包均会在死亡地点生成\n" +
                        "19.修复龙血鳞片一般显示的文案数值异常\n" +
                        "20.修复夏渔雾溟对话时给予的饰品获取文本与实际获取的不相符"),

                ("21.修复破损纹章携带的部分附魔未正常生效的异常\n" +
                        "22.修复暗金宝石护符诅咒特效失效\n" +
                        "23.修复普通古神战中，孤城情况下，拳头在古神附近应有的无敌效果失效\n" +
                        "24.修复弩炮显示法伤的异常\n" +
                        "25.定身期间现在无敌 & 护盾为0时，快捷栏按钮不会生效")

        ));

        changes.addButton(new ChangeButton(Icons.get(Icons.PREFS), ("杂项调整"),
                ("1.Mob更安全的边界检查\n" +
                        "2.萨卡班甲鱼现在进入场地才会生成，且死亡时清除所有地图上的霜火粒子效果\n" +
                        "3.在子层系统中，陷阱房间将不再存在裂缝\n" +
                        "4.萨卡班甲鱼存活判定变得更加细致\n" +
                        "5.开发者模式状态查看器可查阅免疫状态\n" +
                        "6.DM720电塔激活时，将指向电塔\n" +
                        "7.三井层在探险笔记中会同时显示三个井，使用其中一个这三个都会在探险笔记中被移除\n" +
                        "8.特殊模式Boss不再掉落天狗面具，金蝶到11层，BR到10层的楼层入口自行领取\n" +
                        "9.钴币开发者模式可以获取，但无效果")));


        Image ss =new ShubNiggurathSprite();
        ss.scale.set(PixelScene.align(0.4f));
        changes.addButton(new ChangeButton(ss, ("莎布·尼古拉丝"),
                "1.如果与墨菲厄斯在同一个格子 直接死亡\n" +
                        "2.召唤上限调整至18"));

        Image st =new TowerMachineSprite();
        st.scale.set(PixelScene.align(0.4f));
        changes.addButton(new ChangeButton(st, ("古堡四柱调整"),
                "1.修复机械之柱范围伤害异常\n" +
                        "2.四柱近战伤害都为0\n" +
                        "3.思维模块相关Bug修复\n" +
                        "4.修复机械之柱的炮弹击杀会多次弹出死亡文本\n" +
                        "5.修复神明之柱的元素抗性异常，现在半血前50%，半血后75%"));
    }

    public static void add_V0915_Changes(ArrayList<ChangeInfo> changeInfos ) {
        ChangeInfo changes = new ChangeInfo("v0.9.1.5", true, "");
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "changes"), false, null);
        changes.hardlight(CharSprite.WARNING);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.WAND_HAND_CONTROL), ("法师之手控制器"),
                ("新增以下功能\n\n" +
                        "1.可以指定敌人，法师之手将优先攻击此敌人\n\n" +
                        "2.如果在召唤过程中失败，可在这里进行再次召唤")));

        changes.addButton(new ChangeButton(new Image(Assets.Sprites.SPINNER, 144, 0, 16, 16), Messages.get(ChangesScene.class, "bugfixes"),
                ("1.修复有形之手天赋造成的崩溃\n" +
                        "2.隐藏控件暂时删除\n" +
                        "3.修复矮人尸群因为多线程导致的检查崩溃\n" +
                        "4.修复创世神之心的判定优先级问题导致的崩溃\n" +
                        "5.修复并发检查带来的崩溃\n" +
                        "6.修复苦痛刻痕判定优先级问题带来的崩溃异常\n" +
                        "7.修复熔岩火龙视野判定导致的崩溃异常\n" +
                        "8.修复绝命头目-拟态之王 流血公式计算异常\n"),
                ("9.修复思维之柱的判定优先级的崩溃异常\n" +
                        "10.修复哨位素材无法读取时，则直接摧毁素材实体\n" +
                        "11.修复矮人尸山的越界判定异常\n" +
                        "12.修复灵壤，雷霆，注魂，腐化的使用者始终为英雄，即便在法师之手上\n" +
                        "13.修复BossRush-绿野精灵国王 的伤害重复调用传送，可能导致栈溢出的异常\n" +
                        "14.修复因上次2.5破碎底层的迁移导致的各种异常残留\n" +
                        "15.修复机械之柱的敌人判定的一些异常\n" +
                        "16.修复法师之手没有贵重物品标签\n" ),

                ("17.修复幽寂错误的对话逻辑导致的崩溃\n" +
                        "18.修复了魔力补偿的相关异常崩溃\n" +
                        "19.修复了纯晶护卫长火墙描述文本缺失\n" +
                        "20.部分文案优化和错误修正")));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "nerfs"), false, null);
        changes.hardlight(Window.R_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new DeadEyeSprite(), ("毁灭魔眼"),
                ("现在可解离背包内的物品，增大了解离的物品池子（包括容器内的物品，但仍会排除贵重物品、露水、国王袋等特殊物品）")));

        changes.addButton(new ChangeButton(Icons.get(Icons.PREFS), ("熔岩洞穴"),
                ("现在只会固定生成随机2卷轴，1符石，1食物，1药剂")));

        Image ss =new ShubNiggurathSprite();
        ss.scale.set(PixelScene.align(0.4f));
        changes.addButton(new ChangeButton(ss, ("莎布·尼古拉丝"),
                "_-_ 分身分裂上限：最多分裂9个黑山羊分身\n" +
                        "_-_ 血量恢复机制：本体在分身存在时可恢复1000点生命值，但仅限5次\n" +
                        "_-_ 死亡条件：第6次尝试恢复生命值时，本体与所有分身将直接死亡 或 黑山羊无任何分身时可直接死亡"));

        changes = new ChangeInfo("预载", false, null);
        changes.hardlight(Window.CBLACK);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(Icons.get(Icons.NEWS), ("1.0.0-MLPD"),
                ("1.0.0相关资源预载")));
    }


    public static void add_V0910_Changes(ArrayList<ChangeInfo> changeInfos ) {
        ChangeInfo changes = new ChangeInfo("v0.9.1.0-1", true, "");
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "new"), false, null);
        changes.hardlight(Window.CYELLOW);
        changeInfos.add(changes);



        changes.addButton( new ChangeButton(HeroSprite.avatar(HeroClass.MAGE, 13), "新皮肤：晚宴邀请",
                "2025.12.25-2026.1.1 0点前，完成特别委托任务，获得此皮肤。\n\n" +
                        "未在活动期间完成委托的，将在0.9.2更新后以 _1500_钴币在时装商人处购买\n\n" +
                        "             --Art Design By:戈壁滩-Seagull"));

        changes.addButton(new ChangeButton(Icons.get(Icons.NEWS), ("新兑换码：MerryChristmas"),
                ("进入游戏通过落白商店 或者 游戏菜单 获取奖励！\n\n有效期至：2026年1月1日0：00前。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.STAR_CRYSTAL), ("新物品：星空水晶"),
                ("完成古堡真结局后，卡戎商店将会有此商品，进入猩红剧院线的31层，将立刻前往最终决战。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.MAGNETIC_CROWN), ("新神器：引力王冠"),
                ("戴上这顶王冠时，你感受到了空间中微弱的磁力，这种力量也许能把你和其他生物拖向某一地点……\n" +
                        "\n" +
                        "使用消耗1点充能，点击任意视野内的地格，将距离那个地格最近的单位拖拽至此处，在一次使用中最多因此法位移3+等级*0.5格。\n" +
                        "（如果有相同距离判定则优先拉敌人）\n" +
                        "\n" +
                        "当视野内的一次性陷阱被触发时获得10经验，每获得50+7*等级点经验神器升一级。\n" +
                        "初始充能3，最大充能10，每升级一级获得一点最大充能。每50-等级回合恢复一点充能。\n" +
                        "\n" +
                        "神器充能效果为每回合恢复0.3点充能。\n" +
                        "诅咒效果为无法使用。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.RITUAL_SWORD_M), ("新武器：仪式短剑"),
                ("二阶，力量需求12\n" +
                        "\n" +
                        "初始3-15，成长1-3\n" +
                        "\n" +
                        "这把武器不会被诅咒，并且使献祭仪式更加高效（只需要杀一个怪）。\n" +
                        "\n" +
                        "曾被主教用于主持多场宗教仪式。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.TREELIST), ("新武器：树痕"),
                ("二阶，力量需求13\n" +
                        "\n" +
                        "初始3-14，成长1-3\n" +
                        "\n" +
                        "初始护甲0-3，成长0-1\n" +
                        "\n" +
                        "这把武器会吸收自然损失的护盾值，上限为25+15*区域数\n" +
                        "\n" +
                        "10*等级，攻击也会积攒2+0.2*等级点护盾。可以花费1回合将这些护盾释放出来。\n" +
                        "\n" +
                        "能够吸收空气中魔力生长的植物。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SAD_MAGIC_BOOK), ("新武器：悲情法典"),
                ("三阶，力量需求14\n" +
                        "\n" +
                        "初始2-20，成长2-2\n" +
                        "\n" +
                        "使用这把武器击杀敌人后，有（10+3*等级）%的概率鉴定背包内的一件随机物品。\n" +
                        "\n" +
                        "这本书上记载着一些称得上悲惨的内容，包括无饭可吃而被迫食用简单处理的怪物肉、被逐渐石化致死，甚至包括变形为非知性体，金属制品的过程。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SHEPHERD_FLUTE), ("新武器：牧笛"),
                ("三阶，力量需求14\n" +
                        "\n" +
                        "初始2-9，成长1-2，攻击距离10\n" +
                        "\n" +
                        "目标距离你每有1距离，对其造成的攻击伤害减少10%，攻击无视物理防御并造成法术伤害。\n" +
                        "\n" +
                        "城郊牧笛声落在那座野村，缘分落地生根是我们。")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.WEAPON_HOLDER), ("新武器：破军"),
                ("五阶，力量需求18\n" +
                        "\n" +
                        "初始6-28，成长1-6\n" +
                        "\n" +
                        "当你装备着这把武器时，对生命值低于50%的敌人造成的伤害提升（30+3*等级）%，若使用这把武器攻击，则效果提升至（100+10*等级）%\n" +
                        "\n" +
                        "孩子们，等我……")));

        Image gf = new Image(new GiantFlowerSlimeSprites());
        gf.scale.set(PixelScene.align(0.8f));
        changes.addButton(new ChangeButton(gf, ("新怪物：巨型繁花史莱姆"),
                ("相对来说比较稀有的繁花史莱姆，因为体型更大导致粘上了更多的植物和种子，并因此导致攻击可能会产生植物的效果\n" +
                        "14血，2闪，1速，8命中，2经验，最高5等级获取经验\n" +
                        "攻击时有1/3的概率施加2回合火焰，1/3概率施加3回合冻伤，1/3概率施加5回合缠绕，1/5概率5回合植物疗养或者2回合时空气泡\n" +
                        "掉落俩种子。")));

        changes.addButton(new ChangeButton(new Image(new CrabSprite.NewBornCrabSprite()), ("新怪物：新生螃蟹"),
                ("丛林螃蟹的青年体，甲壳还未发育成熟，因此防御会更脆弱，但是速度会更快，动作会更灵活\n" +
                        "12血，1-7攻击，0-3防御，移动速度为2.5闪避为6，命中为12，掉落等级和螃蟹一样\n" +
                        "掉落奇怪的肉一块")));

        changes.addButton(new ChangeButton(new Image(new DM111Sprite()), ("新怪物：DM-111"),
                ("dm100的加强版本，其实是第一版加强，但是第二版已经叫dm200了，拥有更强的火力，更厚重的装甲，并且可以蓄力放电制服犯人，但是引擎没有跟上，所以移动速度会更慢\n" +
                        "35血，4-10攻击，远程5-13，防御为0-6，可以蓄力俩回合造成5-15伤害的远程攻击，并施加3回合麻痹，蓄力攻击会被水传导，不传导麻痹效果，只传导伤害，移动速度0.5蓄力攻击后2-8回合不能攻击\n" +
                        "掉落一张充能卷轴，7经验，最高13等级")));

        changes.addButton(new ChangeButton(new Image(new GuardCapitalSprite()), ("新怪物：狱卒小队长"),
                ("作为狱卒的小头领，相比其他狱卒更加强壮，但不使用锁链将犯人拉近而是更习惯将犯人击退或配合其他狱卒远程攻击\n" +
                        "50血 6-16攻击 防御0-7 闪避12 命中12，远程攻击伤害6-12\n" +
                        "玩家靠近时将玩家击退3格，不会掉入悬崖，优先寻找其他狱卒一起行动，单独行动时遇到玩家会保持距离，在其他狱卒附近会保持攻击玩家，击退玩家有20回合冷却，7经验14等级\n" +
                        "掉落随机护甲武器")));

        changes.addButton(new ChangeButton(new Image(new VeryColdRatSprite()), ("新怪物：极寒冰鼠"),
                ("长期的寒冷环境与冰系魔力导致其体内魔力狂暴而又非常不稳定\n" +
                        "70血，攻击15-25，5闪避，20精准，1.5速，0-3防\n" +
                        "周身一直散发冰寒气体(类似腐鼠)，\n" +
                        "攻击有25%概率造成冻结\n" +
                        "战斗状态下每回合损失5%最大生命值，没有目标时每回合回复5%最大生命值\n" +
                        "死亡前必定掉落一个冰霜炸弹，并且自身_4回合后_会产生一次爆炸，范围与效果等同寒霜炸弹\n" +
                        "8经验，最高16等级")));

        changes.addButton(new ChangeButton(new Image(new BloodsSwarmSprite()), ("新怪物：血红蝇群"),
                ("因为过于寒冷导致血红苍蝇依靠挤一起取暖，一起行动，攻击会导致他们分裂开，非常危险\n" +
                        "被攻击扣20%血当前血量分裂出一只火苍蝇，分裂出来的火苍蝇会和蝇群一起行动，和火苍蝇一样，会远程攻击\n" +
                        "80血，攻击5-10，防御0-2，闪避15，命中20，掉落等级和火苍蝇一样，必定掉落一瓶磷火")));

        Image js = new Image(new GhoulPlusSprite());
        js.scale.set(PixelScene.align(0.8f));
        changes.addButton(new ChangeButton(js, ("新怪物：矮人尸山"),
                ("矮人尸群拥有可以源源不断战斗的能力，但是魔法总是不那么可靠，所以他们在恢复的时候粘到一起了，并且在不停的吸收其他的尸群\n" +
                        "会主动和其他尸群一起行动，如果旁边有尸群存在则会削弱他们并加强自身\n" +
                        "生成时代替一组尸群，不再生成俩只尸群而是只生成一只尸山，尸山会优先向其他尸群移动并和其他尸群一起行动\n" +
                        "尸山5x5范围内每有一只尸群尸山获得15%减伤和15%的攻击加成，尸山附近的尸群受到的伤害增加30%，附近的尸群死亡会直接死亡，并让尸山回复50点血量并增加30血上限和10点攻击力和5点防御\n" +
                        "初始100血，15-20攻击，0-3防御，闪避10，命中25，必定掉落4倍矮人尸群的金币，经验，经验等级同尸群")));

        changes.addButton(new ChangeButton(new Image(new WarlockHeadSprite()), ("新怪物：矮人首席术士"),
                ("矮人术士是矮人中的掌权者，而这位更是术士的领导者，他对黑暗魔法的掌握远超其他术士，可以对目标造成更加严重的影响\n" +
                        "85血，18-23攻击\n" +
                        "防御为0-10，闪避为18，精准为28\n" +
                        "远程攻击有2/3的概率让目标降级40回合，1/3概率让目标流血5-8，1/3概率让目标幻惑30回合，1/5的概率让目标失明12回合，如果触发了，每一种buff，就额外施加5回合虚弱\n" +
                        "近战时，获得10-20的奥术护盾\n" +
                        "固定掉落一瓶经验，掉落11经验，最大经验等级为21级")));

        changes.addButton(new ChangeButton(new Image(new SpawnereEvilSprite()), ("新怪物：恶孽血巢"),
                ("这一团矮人血肉比其他血巢更加活跃，浓厚的血气和死气正是恶魔们最好的食粮。\n" +
                        "\n" +
                        "血量上限140，防御0-12\n" +
                        "每隔50/40/35/30回合召唤一只“恶魔盛宴”\n" +
                        "大幅减少超过14的伤害\n" +
                        "每受到1伤害减少1回合召唤cd\n" +
                        "必定掉落治疗药水*1，大饼*1\n" +
                        "掉落等级同血巢")));

        changes.addButton(new ChangeButton(new Image(new FodderSprite()), ("新怪物：'恶魔盛宴'"),
                ("恶魔世界中非原生的存在，天生比正常的恶魔弱小。通过被其他的恶魔蚕食，它会成为强大恶魔的一部分。\n" +
                        "同恶魔撕裂者，但只有一半移速。会成为其他任何一种敌怪的攻击目标，被其他敌怪击杀时，完全治疗那个敌怪后赋予其等于最大生命一半的奥术护盾，并赋予其随机精英/突变双词条。生命上限50，攻击为10-20，命中为30，防御为0，攻击延迟0.5，闪避为15，不会攻击其他怪物，被其他怪物攻击时必中，不掉落东西，不获得经验")));

        Image vs = new Image(new DeadEyeSprite());
        vs.scale.set(PixelScene.align(0.8f));
        changes.addButton(new ChangeButton(vs, ("新怪物：毁灭魔眼"),
                ("魔眼是一种邪眼的变体，拥有和邪眼一样的能力，但是比邪眼更容易发现敌人，其的死亡凝视比邪眼更具破坏性，也许你不应该和他硬碰硬\n" +
                        "110血，攻击为22-35，防御0-10，闪避20，命中30，视野距离8\n" +
                        "蓄力2回合射出死亡凝视，攻击30-50，蓄力期间免伤3/4，解离被死亡凝视命中的玩家背包中的除贵重物品和武甲背包以外的物品2-3件，掉落复仇一张，掉落13经验，26获取等级")));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "changes"), false, null);
        changes.hardlight(CharSprite.WARNING);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new Image(new MageHandSprite()), ("法师之手AI初步优化"),
                ("_-_ 添加如果英雄在弹道上，先到英雄的弹道不可抵达处来，但对于范围伤害法杖仍然可能误伤英雄\n\n" +
                        "_-_ 对于怪物威胁度，添加优先级：正在攻击英雄的怪物 > 精英Buff怪物  > (血量+伤害)(从高到低) 怪物 > 随机选择\n\n" +
                        "_-_ 智能评估自身站位，以更好的援助自己的主人")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.NEWSTEM), ("初生树枝"),
                ("一截发芽的枯枝，渴盼着再长出来的一天。\n\n在非严重饥饿状态下，自然回复时额外获得_+1生命值_")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.CONfUSEDMIEMIETALISMAN), ("咩咩护符"),
                ("也许制作者的本意是使用魔法绵羊来保护自己，但很显然，他手艺不精。\n\n你<#F00>每回合有2%<RGB>的概率触发绵羊符石效果\n触发后有<#F00>10回合<RGB>的预警时间\n效果触发后的_75回合_内不会再次触发。")));

        changes.addButton(new ChangeButton(Icons.get(Icons.CHALLENGE_ON), ("挑战调整"),
                ("变幻莫测：新增稀有怪全局生成概率提升10%")));

        changes.addButton(new ChangeButton(Icons.get(Icons.WARNING), ("错误报告历史记录"),
                ("现在游戏崩溃后，错误报告将会记录在本地存储中，方便给开发者提供更多数据，以追查问题。")));

        changes.addButton(new ChangeButton(Icons.get(Icons.PREFS), ("杂项调整"),
                ("_-_ 新闻界面调整，现在可滚动（手机端用户请用新闻卡片缝隙处进行滑动，此UI将会在092继续调整）\n" +
                        "_-_ 新闻界面现在可以读取置顶卡片，链接需求卡片\n" +
                        "_-_ 皮肤系统底层升级\n" +
                        "_-_ 部分素材优化迭代")));

        changes.addButton(new ChangeButton(new Image(Assets.Sprites.SPINNER, 144, 0, 16, 16), Messages.get(ChangesScene.class, "bugfixes"),
                "修复了上个版本的诸多问题。"));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "nerfs"), false, null);
        changes.hardlight(Window.R_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new RedNecromancerSprite(), ("豺狼祭司"),
                ("此怪物在生成中移除，但仍然保留在开发者模式和图鉴中。")));

        changes.addButton(new ChangeButton(new SRPDHBLRTT(), ("火把猎人"),
                ("此怪物在生成中移除，仅能在特殊房间中生成，但仍然保留在开发者模式和图鉴中。")));

        Image ss =new ShubNiggurathSprite();
        ss.scale.set(PixelScene.align(0.4f));
        changes.addButton(new ChangeButton(ss, ("莎布·尼古拉丝"),
                ("分裂个体至多为9个，超过这个后不再自动分裂，攻击也无法自动分裂")));
    }

    public static void add_V0900_Changes(ArrayList<ChangeInfo> changeInfos ) {
        ChangeInfo changes = new ChangeInfo("v0.9.0.3", true, "");
        changes.hardlight(Window.TITLE_COLOR);
        changeInfos.add(changes);

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "new"), false, null);
        changes.hardlight(Window.CYELLOW);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(Icons.get(Icons.CHANGES), ("重大更新"),
                ("魔绫现已进入0.9.0.0版本！感谢所有支持魔绫像素地牢的玩家们。\n\n全新古堡外传章节现已开启，欢迎尝鲜！")));

        changes.addButton(new ChangeButton(NetIcons.get(NetIcons.GLOBE), ("在线更新系统V2.1"),
                ("因协议调整，0.9.0.3起将使用新的更新接口。老版本的更新接口将陆续退场。")));

        changes.addButton(new ChangeButton(Icons.get(Icons.BADGES), ("新-普通徽章 & 隐藏徽章"),
                ("新的一批普通 & 隐藏徽章现已上线，游玩游戏获得！\n\n" +
                        "普通徽章：剧院新星->知名演员->金奖影帝，幽寂之梦\n\n" +
                        "隐藏徽章：我从地狱归来，神圣裁决，不给糖就捣蛋，再摸亿下，幽灵猎人")));

        changes.addButton(new ChangeButton(Icons.get(Icons.AUDIO), ("新原创音乐：决战星海"),
                ("作者：犬罗\n\n为古堡最终Boss的战斗BGM，欢迎欣赏！")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.SZJ_REBACK), ("新投掷武器：十字回旋镖"),
                ("武器设计：小叶\n\n在这枚投掷武器的命中敌人处会产生电墙，持续若干回合。墙范围内的敌人每回合受到若干点伤害。\n\n异端必被裁决，在此宣告审判！！！\n\n<#FFA500>渊落古堡外传 神圣裁决 徽章后解锁的限定武器，再次感谢你游玩魔绫的首个外传。<RGB>")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.DEATHRONG_BOAT), ("新武器：卡戎的船桨"),
                ("武器设计：小叶\n\n如果你的脚下是水面，则对此次攻击目标的攻击伤害将传导至水面上的所有敌人，每扩大一格，伤害就丢失若干。\n\n小船儿荡起双桨，让我们推开波浪~\n\n<#FFA500>渊落古堡外传击败刻耳柏洛斯限定武器，再次感谢你游玩魔绫的首个外传。<RGB>")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.IRON_KEY), ("新机制：赘余钥匙清理"),
                ("在小游戏全面搜查结束后，将移除全部多余的钥匙。")));

        Image mp = new MorpheusSprite();
        mp.scale.set(PixelScene.align(0.6f));
        changes.addButton(new ChangeButton(mp, ("新Boss：墨菲厄斯"),
                ("盛大的剧目即将开演，猩红的宴会现在开始！")));

        changes.addButton(new ChangeButton(Icons.get(Icons.LANGS), ("语言更新：繁体中文"),
                ("来自Sotis的繁体中文已经更新")));

        changes.addButton(new ChangeButton(Icons.get(Icons.DISPLAY_LAND), ("UI更新"),
                ("由 BrogField 制作的桌面端全尺寸已经实装，欢迎使用！")));

        changes.addButton(new ChangeButton(new ItemSprite(ItemSpriteSheet.CASTLE_AIRPORT), ("首个外传：渊落古堡"),
                (
                        "魔绫像素地牢-渊落古堡外传，于2023年10月立项，期间经过了太多问题和冲突，但最终，她在2025年11月01日圆满完成！\n\n" +
                                "制作名单：\n\n" +
                                "_-_ 总策划：JDSALing\n" +
                                "_-_ 编码支持：JDSALing 手电 潘多拉\n" +
                                "_-_ 剧情原案：JDSALing\n" +
                                "_-_ 美术设计：Daniel Calan\n" +
                                "_-_ 领袖设计：寄神\n" +
                                "_-_ 文案设计：久住 小叶\n" +
                                "_-_ 武器设计：小叶\n" +
                                "_-_ 音乐制作：犬罗 スタ-Tatsuro\n" +
                                "_-_ 领航测试：Archetto喵 大猫 太上忘情\n\n" +
                                "谨以此外传，献给所有热爱 魔绫像素地牢 的玩家！！！\n\n" +
                                "祝各位玩家玩的愉快，冒险之路永不停歇！")));

        changes.addButton(new ChangeButton(Icons.get(Icons.NEWS), ("新兑换码：NINENINEZEROONE"),
                ("进入游戏通过落白商店 或者 游戏菜单 获取奖励！\n\n有效期：永久")));

        changes.addButton(new ChangeButton(Icons.get(Icons.NEWS), ("新兑换码：HELLO-MLPD-V0.9"),
                ("进入游戏通过落白商店 或者 游戏菜单 获取奖励！\n\n有效期：永久")));

        changes.addButton( new ChangeButton(new BuffIcon(BuffIndicator.PACMAN_GAME, true), "三大小游戏登场",
                "吃豆人，推箱子，全面搜查小游戏登场，探索渊落古堡外传，游玩这些小游戏。"));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "changes"), false, null);
        changes.hardlight(CharSprite.WARNING);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(Icons.get(Icons.LIBGDX), ("LibGDX 1.11"),
                ("魔绫现在使用LibGDX1.11系统，此版本对于所有系统都有较好的兼容性。")));

        Image xs =new PeachGodStateSprite();
        xs.scale.set(PixelScene.align(0.8f));
        changes.addButton(new ChangeButton(xs, ("桃源祈愿-复刻"),
                ("【限时活动--桃源祈愿·十连必得】-复刻活动时间：2025.11.2-2025.11.30\n\n" +
                        "地牢深处将随机生成 「桃源祈愿间」55%概率 \n" +
                        "（13挑战以下触发【不包含13挑】）\n" +
                        "祈愿规则：\n" +
                        "单次投掷 50钴币\n" +
                        "保底机制 ：\n\n" +
                        "【小保底】\n" +
                        "每10次祈愿雕像必出 1 次罕见奖励 \n" +
                        "\n【大保底】--【可跨存档】" +
                        "累计40抽且未出现传说及以上，\n下次必出传说以上奖励\n"),
                ("奖励类型概率公示【以单抽标准】：\n\n"+
                        "常规【40%】 稀有【35%】 \n\n" +
                        "罕见【20%】 传说【4%】 神话【1%】\n\n" +
                        "10连概率规则：\n" +
                        "小保底必出概率：\n" +
                        "罕见70% 传说28% 神话2%\n" +
                        "则9+1【必出罕见以上】\n" +
                        "累计40抽还未出现传说的10抽：\n" +
                        "大保底10连必出概率：\n\n" +
                        "罕见70% 传说28% 神话2%\n" +
                        "传说95% 神话5%")));

        changes.addButton(new ChangeButton(new Image(Assets.Sprites.SPINNER, 144, 0, 16, 16), Messages.get(ChangesScene.class, "bugfixes"),
                "魔绫像素地牢-修复内容：\n\n" +
                        ("0.9.0.3-修复内容：\n" +
                                "_-_ 修复种子局下得分为0\n" +
                                "_-_ 修复查种崩溃\n" +
                                "_-_ 优化墨菲厄斯更好的背包赠送\n" +
                                "_-_ 优化吃豆人战前默认没有任何装备。避免携带部分被Ban物品直接被带入\n" +
                                "_-_ 种子局也显示古堡结局图标\n" +
                                "_-_ 修复吃豆人游戏卡死的严重异常\n" +
                                "_-_ 优化商店抢劫十字架处理\n" +
                                "_-_ 奈亚不再生成捕猎陷阱\n" +
                                "_-_ 黑山羊分身如果与本体重合将自动死亡"
                        )));

        changes.addButton(new ChangeButton(new Image(Assets.Sprites.SPINNER, 144, 0, 16, 16), Messages.get(ChangesScene.class, "bugfixes"),
                "魔绫像素地牢-修复内容：\n\n" +
                        ("0.9.0.2-修复内容：\n" +
                                "_-_ 修复三大小游戏流程问题，即便崩溃也不会再卡死游戏进程\n" +
                                "_-_ 修复查种器因为控件调用不一致导致的崩溃\n" +
                                "_-_ 修复角斗士连击技能的一些判定问题导致的游戏崩溃\n" +
                                "_-_ 修复撤离点效果的一些判定问题导致的游戏崩溃\n" +
                                "_-_ 修复推箱子错误的坐标算法导致的部分状态下的按钮错乱\n" +
                                "_-_ 任何类型十字架现在小游戏中无任何作用，但英雄也永远不会在小游戏中死亡\n" +
                                "_-_ 修复抢劫返还十字架异常"
                        )));

        changes.addButton(new ChangeButton(new Image(Assets.Sprites.SPINNER, 144, 0, 16, 16), Messages.get(ChangesScene.class, "bugfixes"),
                "魔绫像素地牢-修复内容：\n\n" +
                        ("0.9.0.1-修复内容：\n" +
                                "_-_ 修复传送晶柱可回到 0 层的异常问题\n" +
                                "_-_ 修复0层使用金蝶可以荆棘嬗变相关异常问题\n" +
                                "_-_ 修复墨菲厄斯三阶段四柱异常问题\n" +
                                "_-_ 修复部分古堡物品图鉴无法正常解锁异常问题\n" +
                                "_-_ 修复注魂法杖加盾失效问题\n" +
                                "_-_ 修复陷阱给予心魔损伤异常问题\n" +
                                "_-_ 修复全面搜查刷分异常问题\n" +
                                "_-_ 修复吃豆人可以使用虚空锁链的问题"
                        )));

        changes.addButton(new ChangeButton(new Image(Assets.Sprites.SPINNER, 144, 0, 16, 16), Messages.get(ChangesScene.class, "bugfixes"),
                "魔绫像素地牢-修复内容：\n\n" +
                        ("0.9.0.0-修复内容：\n" +
                                "中测相关反馈问题已经完全修复。\n" +
                                "中测协力领航人：Archetto喵 大猫 太上忘情"
                        )));

        changes.addButton(new ChangeButton(Icons.get(Icons.PREFS), ("杂项改动"),
                ("1.素材优化迭代\n" +
                        "2.古堡图块优化迭代")));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "buffs"), false, null);
        changes.hardlight(Window.GREEN_COLOR);
        changeInfos.add(changes);

        Image s =new ShubNiggurathSprite();
        s.scale.set(PixelScene.align(0.4f));
        changes.addButton(new ChangeButton(s, ("莎布·尼古拉丝"),
                ("灵爆秘卷对其的伤害降低60%。")));

        changes = new ChangeInfo(Messages.get(ChangesScene.class, "nerfs"), false, null);
        changes.hardlight(Window.R_COLOR);
        changeInfos.add(changes);

        changes.addButton(new ChangeButton(new TribemanOldSprite(), ("豺狼悍匪"),
                ("攻速改为2.0，而非之前的0.5。")));

        Image ss =new ShubNiggurathSprite();
        ss.scale.set(PixelScene.align(0.4f));
        changes.addButton(new ChangeButton(ss, ("莎布·尼古拉丝"),
                ("1.分裂个体至多为18个，超过这个后不再自动分裂，攻击也无法自动分裂\n" +
                        "2.现在本体有 突变爆炸体 的特殊标记\n" +
                        "3.现在可以吃到灵爆秘卷的伤害\n" +
                        "\n4.当场上只剩下黑山羊和它的分身时，攻击_黑山羊本体_将导致它的血量重置时，给予英雄50000回合灵视。\n同时，在_黑山羊本体_死亡时，将去除英雄的灵视效果。")));

        changes.addButton(new ChangeButton(new YogSoulSprite(), ("犹格·索托斯"),
                ("在 犹格·索托斯 周围时，犹格·索托斯将不再释放任何技能。")));
    }
}
