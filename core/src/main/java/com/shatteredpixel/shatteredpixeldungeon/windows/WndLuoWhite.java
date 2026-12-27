package com.shatteredpixel.shatteredpixeldungeon.windows;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Conducts;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ReloadShop;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.zero.LuoWhite;
import com.shatteredpixel.shatteredpixeldungeon.custom.Gift;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RedBloodMoon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.legend.ClearSword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.legend.DiedCrossBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.legend.ForestBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.legend.GoldLongGun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.legend.MoonDao;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.legend.RiceSword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.legend.SaiPlus;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.LuoWhiteSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemSlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Callback;

public class WndLuoWhite extends Window {
    private static final int WIDTH		= 120;
    private static final int BTN_SIZE	= 24;
    private static final int BTN_GAP	= 4;
    private static final int GAP		= 6;

    public WndLuoWhite() {
        switch (Statistics.luoWhitePageCollected) {
            case 0:
                LuoWhite.shop3 = new MoonDao();
                LuoWhite.shop2 = new DiedCrossBow();
                LuoWhite.shop1 = new SaiPlus();

                LuoWhite.shop4 = new RiceSword();
                LuoWhite.shop5 = new RedBloodMoon();
                LuoWhite.shop6 = new GoldLongGun();
                break;
            case 1:
                LuoWhite.shop1 = new ClearSword();
                LuoWhite.shop2 = new ForestBow();
                LuoWhite.shop3 = null;
                LuoWhite.shop4 = null;
                LuoWhite.shop5 = null;
                LuoWhite.shop6 = null;
                break;
        }


        StyledButton btnSite = new StyledButton(Chrome.Type.TOAST_TR, Messages.get(this,"talk_red")){
            @Override
            protected void onClick() {
                super.onClick();
                Game.runOnRenderThread(new Callback() {
                    @Override
                    public void call() {


                        if((Dungeon.isDLC(Conducts.Conduct.DEV))) {
                            ShatteredPixelDungeon.scene().addToFront(new WndError(Messages.get(WndLuoWhite.class, "key_not_rmode")) {
                                public void onBackPressed() {
                                    super.onBackPressed();
                                }
                            });
                        } else if (Statistics.RandMode){
                            ShatteredPixelDungeon.scene().addToFront(new WndError(Messages.get(WndLuoWhite.class, "key_not_rmode")) {
                                public void onBackPressed() {
                                    super.onBackPressed();
                                }
                            });
                        } else if (Statistics.bossRushMode){
                            ShatteredPixelDungeon.scene().addToFront(new WndError(Messages.get(WndLuoWhite.class, "key_not_rmode")) {
                                public void onBackPressed() {
                                    super.onBackPressed();
                                }
                            });
                        } else if (Dungeon.daily || Dungeon.dailyReplay){
                            ShatteredPixelDungeon.scene().addToFront(new WndError(Messages.get(WndLuoWhite.class, "key_not_rmode")) {
                                public void onBackPressed() {
                                    super.onBackPressed();
                                }
                            });
                        } else {
                            GameScene.show( new WndTextInput( Messages.get( WndLuoWhite.class, "key_title" ),
                                    Messages.get( WndLuoWhite.class, "key_desc" ),
                                    "",
                                    99,
                                    false,
                                    Messages.get( WndLuoWhite.class, "key_confirm" ),
                                    Messages.get( WndLuoWhite.class, "key_cancel" ) ){
                                @Override
                                public void onSelect(boolean positive, String text) {
                                    if ( positive){
                                        int result = Gift.ActivateGift( text );
                                        switch ( result ){
                                            case 0:
                                                ShatteredPixelDungeon.scene().addToFront( new WndError( Messages.get( WndLuoWhite.class, "no_internet" ) ) {
                                                    public void onBackPressed() {
                                                        super.onBackPressed();
                                                    }
                                                } );
                                                break;
                                            case 1:
                                                ShatteredPixelDungeon.scene().addToFront( new WndTitledMessage( Icons.INFO.get(), Messages.get( WndLuoWhite.class,"success" ), Messages.get( WndLuoWhite.class, "key_activation" ) ) {
                                                    public void onBackPressed() {
                                                        super.onBackPressed();
                                                    }
                                                } );
                                                break;
                                            case 2:
                                                ShatteredPixelDungeon.scene().addToFront( new WndError( Messages.get( WndLuoWhite.class, "key_expired" ) ) {
                                                    public void onBackPressed() {
                                                        super.onBackPressed();
                                                    }
                                                } );
                                                break;
                                            case 3:
                                                ShatteredPixelDungeon.scene().addToFront( new WndError( Messages.get( WndLuoWhite.class, "key_used" ) ) {
                                                    public void onBackPressed() {
                                                        super.onBackPressed();
                                                    }
                                                } );
                                                break;
                                            case 4:
                                                ShatteredPixelDungeon.scene().addToFront( new WndError( Messages.get( WndLuoWhite.class, "key_not_null" ) ) {
                                                    public void onBackPressed() {
                                                        super.onBackPressed();
                                                    }
                                                } );
                                                break;
                                            case 5:
                                                ShatteredPixelDungeon.scene().addToFront( new WndError( Messages.get( WndLuoWhite.class, "key_not_found" ) ) {
                                                    public void onBackPressed() {
                                                        super.onBackPressed();
                                                    }
                                                } );
                                                break;
                                            case 6:
                                                ShatteredPixelDungeon.scene().addToFront( new WndError( Messages.get( WndLuoWhite.class, "key_new_version" ) ) {
                                                    public void onBackPressed() {
                                                        super.onBackPressed();
                                                    }
                                                } );
                                                break;
                                        }
                                    }
                                }
                            });
                        }

                    }
                });
            }
        };
        btnSite.icon(new ItemSprite(ItemSpriteSheet.ICEGOLD));
        btnSite.textColor(Window.TITLE_COLOR);
        btnSite.setRect(56,-2, 65, 20 );
        add(btnSite);

        IconTitle titlebar = new IconTitle();
        titlebar.setRect(0, 0, WIDTH, 0);
        titlebar.icon(new LuoWhiteSprite());
        titlebar.label(Messages.get(LuoWhite.class,"name"));
        add( titlebar );
        RenderedTextBlock message =
                PixelScene.renderTextBlock( (Messages.get(LuoWhite.class,"descx",hero.name())), 6 );
        message.maxWidth(WIDTH);
        message.setPos(0, titlebar.bottom() + GAP);
        add( message );

        RewardButton shop1 = new RewardButton( LuoWhite.shop1 );
        shop1.setRect( (WIDTH - BTN_GAP) / 2.7f - BTN_SIZE, message.top() + message.height() + BTN_GAP, BTN_SIZE,
                BTN_SIZE );
        add( shop1 );

        RewardButton shop2 = new RewardButton( LuoWhite.shop2 );
        shop2.setRect( shop1.right() + BTN_GAP, shop1.top(), BTN_SIZE, BTN_SIZE );
        add(shop2);

        RewardButton shop3 = new RewardButton( LuoWhite.shop3 );
        shop3.setRect( shop2.right() + BTN_GAP, shop2.top(), BTN_SIZE, BTN_SIZE );
        add(shop3);

        RewardButton bomb1 = new RewardButton( LuoWhite.shop4 );
        bomb1.setRect( shop1.left() , shop1.bottom(), BTN_SIZE, BTN_SIZE );
        add(bomb1);

        RewardButton bomb2 = new RewardButton( LuoWhite.shop5);
        bomb2.setRect( bomb1.right()+ BTN_GAP , bomb1.top(), BTN_SIZE, BTN_SIZE );
        add(bomb2);

        RewardButton bomb3 = new RewardButton( LuoWhite.shop6 );
        bomb3.setRect( bomb2.right()+ BTN_GAP , bomb2.top(), BTN_SIZE, BTN_SIZE );
        add(bomb3);

        IconButton AiconButton = new IconButton(Icons.get(Icons.LEFTBUTTON)){
            @Override
            protected void onClick() {
                super.onClick();
                Statistics.luoWhitePageCollected--;
                ShatteredPixelDungeon.seamlessResetScene();
            }
        };
        AiconButton.setRect(shop1.left()-20, 70, 20, 20);
        if(Statistics.luoWhitePageCollected == 0){
            AiconButton.active = false;
            AiconButton.visible = false;
        }  else {
            add(AiconButton);
        }

        IconButton BiconButton = new IconButton(Icons.get(Icons.RIGHTBUTTON)){
            @Override
            protected void onClick() {
                super.onClick();
                Statistics.luoWhitePageCollected++;
                ShatteredPixelDungeon.seamlessResetScene();
            }
        };
        BiconButton.setRect(shop3.right()+1, 70, 20, 20);
        if(Statistics.luoWhitePageCollected == 1){
            BiconButton.active = false;
            BiconButton.visible = false;
        }  else {
            add(BiconButton);
        }
        resize(WIDTH, (int) bomb3.bottom());
    }

    public static WndBag sell() {
        return GameScene.selectItem( itemSelector );
    }

    public static boolean canSell(Item item){
        if (item.value() <= 0)                                              return false;
        if (item.unique && !item.stackable)                                 return false;
        if (item instanceof Armor && ((Armor) item).checkSeal() != null)    return false;
        if (item.isEquipped(Dungeon.hero) && item.cursed)                   return false;
        return true;
    }

    private static WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {
        @Override
        public String textPrompt() {
            return Messages.get(Shopkeeper.class, "sell");
        }

        @Override
        public boolean itemSelectable(Item item) {
            return Shopkeeper.canSell(item);
        }

        @Override
        public void onSelect( Item item ) {
            if (item != null) {
                WndBag parentWnd = sell();
                GameScene.show( new WndTradeItem( item, parentWnd ) );
            }
        }
    };

    private void tell(String text) {
        Game.runOnRenderThread(new Callback() {
                                   @Override
                                   public void call() {
                                       GameScene.show(new WndQuest(new LuoWhite(), text));
                                   }
                               }
        );
    }
    private void selectReward( Item reward ) {

        hide();

        reward.identify();
        if (reward.doPickUp( hero )) {
            GLog.i( Messages.get(hero, "you_now_have", reward.name()) );
        }



        //Ghost.Quest.complete();
    }

    public void itemUnlock(Item item){
        if( (item instanceof DiedCrossBow|| item instanceof MoonDao
                || item instanceof SaiPlus || item instanceof RiceSword
                || item instanceof RedBloodMoon || item instanceof GoldLongGun ||
                  item instanceof ClearSword || item instanceof ForestBow)  && !SPDSettings.isItemUnlock( item.name() ) ){
            if( item instanceof DiedCrossBow )
                Generator.setProbs( item, Generator.Category.WEP_T5, 1.5f );
            if( item instanceof MoonDao )
                Generator.setProbs( item,Generator.Category.WEP_T3, 1.5f );
            if( item instanceof GoldLongGun)
                Generator.setProbs( item,Generator.Category.WEP_T4, 1.3f );
            if( item instanceof SaiPlus )
                Generator.setProbs( item, Generator.Category.WEP_T5, 1 );
            if( item instanceof RiceSword )
                Generator.setProbs( item, Generator.Category.WEP_T5, 1.4f );
            if( item instanceof RedBloodMoon)
                Generator.setProbs( item,Generator.Category.WEP_T4, 1.2f );
            if( item instanceof ClearSword)
                Generator.setProbs( item,Generator.Category.WEP_T5, 1.55f );
            if( item instanceof ForestBow)
                Generator.setProbs( item,Generator.Category.WEP_T3, 1.65f );

            SPDSettings.unlockItem( item.getClass().getSimpleName() );
        }
    }

    private class RewardWindow extends WndInfoItem {

        public RewardWindow( Item item ) {
            super(item);

            boolean locked = SPDSettings.isItemUnlock(item.getClass().getSimpleName());

            StyledButton btnConfirm = new StyledButton(SPDSettings.isItemUnlock(item.getClass().getSimpleName())?Chrome.Type.SCROLL : Chrome.Type.RED_BUTTON,Messages.get(WndIceTradeItem.class, (locked) ? "unlocked":"buy",item.iceCoinValue())){
                @Override
                protected void onClick() {
                    if(SPDSettings.iceCoin() >= item.iceCoinValue()) {
                        SPDSettings.iceDownCoin(item.iceCoinValue());
                        WndLuoWhite.this.selectReward( item );
                        itemUnlock(item);
                        item.cursed = true;
                        Buff.prolong( hero, ReloadShop.class, 1f);
                        RewardWindow.this.hide();
                    } else {
                        tell(Messages.get(WndLuoWhite.class,"nomoney"));
                        RewardWindow.this.hide();
                    }
                }
            };
            btnConfirm.setRect(0, height+2, width, 16);
            if(SPDSettings.isItemUnlock(item.getClass().getSimpleName())){
                btnConfirm.active = false;
                btnConfirm.setRect(0, height+2, width, 31);
            }
            add(btnConfirm);

            resize(width, (int)btnConfirm.bottom());
        }
    }

    public class RewardButton extends Component {

        protected NinePatch bg;
        protected ItemSlot slot;

        public RewardButton( Item item ){
            bg = Chrome.get( Chrome.Type.RED_BUTTON);
            add( bg );

            slot = new ItemSlot( item ){
                @Override
                protected void onPointerDown() {
                    bg.brightness( 1.2f );
                    Sample.INSTANCE.play( Assets.Sounds.CLICK );
                }
                @Override
                protected void onPointerUp() {
                    bg.resetColor();
                }
                @Override
                protected void onClick() {
                    ShatteredPixelDungeon.scene().addToFront(new RewardWindow(item));
                }
            };
            add(slot);
        }

        @Override
        protected void layout() {
            super.layout();

            bg.x = x;
            bg.y = y;
            bg.size( width, height );

            slot.setRect( x + 2, y + 2, width - 4, height - 4 );
        }
    }
}

