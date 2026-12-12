/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2023 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.custom.Gift;
import com.shatteredpixel.shatteredpixeldungeon.scenes.demo.TitleDemoScene;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.CursedBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.DeepseaKnightAnchor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.DenorScythe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.DoomsdayScepter;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.DoorPlank;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.ExorcistMaul;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.KillKing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.LifeCutter;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.MorningStar;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.NailingSpear;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.QuickSword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.SouthPointSword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.SpikedChakram;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.StaffofMyriadThings;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.TheDrip;
import com.shatteredpixel.shatteredpixeldungeon.scenes.EulaScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GoScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TexturePackScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.PlatformSupport;

public class ShatteredPixelDungeon extends Game {

	private static String log = "";
	public static void appendLog(String string) {
		log += "\n\n" + string;
	}

	//variable constants for specific older versions of shattered, used for data conversion
	//versions older than v1.2.3 are no longer supported, and data from them is ignored
	public static final int v1_2_3  = 628;
	public static final int v1_4_3  = 668;

	public static final int v2_0_2  = 700;
	public static final int v2_4_2 = 782;
	public static final int v2_5_0 = 794;
	
	public ShatteredPixelDungeon( PlatformSupport platform ) {
		super( sceneClass == null ? (!SPDSettings.firebase()) ? EulaScene.class : GoScene.class : sceneClass, platform );

		if(SPDSettings.isItemUnlock("avatars_huntress_4")){
			if(!SPDSettings.isItemUnlock("skin_4_hr")){
				SPDSettings.iceCoin(500);
				SPDSettings.unlockItem("skin_4_hr");
			}
		}

		/** @parma-第二轮武器 */
		com.watabou.utils.Bundle.addAlias(
				KillKing.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dirk" );

		com.watabou.utils.Bundle.addAlias(
				SpikedChakram.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sickle" );

		com.watabou.utils.Bundle.addAlias(
				TheDrip.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Scimitar" );

		com.watabou.utils.Bundle.addAlias(
				QuickSword.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.SkyShield" );

		com.watabou.utils.Bundle.addAlias(
				CursedBlade.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RoundShield" );

		com.watabou.utils.Bundle.addAlias(
				ExorcistMaul.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Flail" );

		com.watabou.utils.Bundle.addAlias(
				LifeCutter.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Longsword" );

		com.watabou.utils.Bundle.addAlias(
				StaffofMyriadThings.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.BattleAxe" );

		com.watabou.utils.Bundle.addAlias(
				MorningStar.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Katana" );

		com.watabou.utils.Bundle.addAlias(
				DenorScythe.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.AssassinsBlade" );

		com.watabou.utils.Bundle.addAlias(
				SouthPointSword.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Crossbow" );

		com.watabou.utils.Bundle.addAlias(
				DoorPlank.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greatsword" );

		com.watabou.utils.Bundle.addAlias(
				DeepseaKnightAnchor.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WitheWoodSword" );

		com.watabou.utils.Bundle.addAlias(
				DoomsdayScepter.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greataxe" );

		com.watabou.utils.Bundle.addAlias(
				NailingSpear.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WarScythe" );

		/** @parma-第二轮武器迭代-END */

		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.items.armor.curses.Stone.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Stone" );

		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.KingSword.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RunicBlade" );

		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfAccEvasion.class,
				" com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfAccuracy" );

		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfAccEvasion.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEvasion" );

		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.items.rings.RingoOfReTenacity.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfElements" );

		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.items.rings.RingoOfReTenacity.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfTenacity" );

		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.RitualSword.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Shortsword" );

		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MerchantSword.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.HandAxe" );

		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.levels.UnlessEndFlowerLevel.class,
				"com.shatteredpixel.shatteredpixeldungeon.levels.HiroFlowerLevel" );

		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MageHand.MageHandControl.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff$MageHandControl" );

		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.TreeList.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Quarterstaff" );

		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.TragicCode.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sword" );

		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.ReedPipe.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Mace" );

		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.Break.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greatshield" );

		//pre-v2.5.0
		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner.class,
				"com.shatteredpixel.shatteredpixeldungeon.levels.Level$Respawner" );
		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability.class,
				"com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability" );

		//pre-v2.4.0
		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.UnstableBrew.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.potions.AlchemicalCatalyst" );
		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.items.spells.UnstableSpell.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.spells.ArcaneCatalyst" );
		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfFeatherFall.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.spells.FeatherFall" );
		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfFeatherFall.FeatherBuff.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.spells.FeatherFall$FeatherBuff" );
		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.AquaBrew.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.spells.AquaBlast" );

		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.EntranceRoom.class,
				"com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.EntranceRoom" );

		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.ExitRoom.class,
				"com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.ExitRoom" );

		//pre-v2.3.0
		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb.ConjuredBomb.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb$MagicalBomb" );

		//pre-v2.2.0

		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.StreamerKnife.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.RiverSlade" );

		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.IceLingSword.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Whip" );

		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WitheWoodSword.class,
				"com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WarHammer" );

		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.BlacksmithRoom.QuestEntrance.class,
				"com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.BlacksmithRoom$QuestEntrance" );
		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.BlacksmithRoom.class,
				"com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.BlacksmithRoom" );
		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.MassGraveRoom.class,
				"com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.MassGraveRoom" );
		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.MassGraveRoom.Bones.class,
				"com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.MassGraveRoom$Bones" );
		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.RitualSiteRoom.class,
				"com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.RitualSiteRoom" );
		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.RitualSiteRoom.RitualMarker.class,
				"com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.RitualSiteRoom$RitualMarker" );
		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.RotGardenRoom.class,
				"com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.RotGardenRoom" );

		//pre-v1.3.0
		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding.class,
				"com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm$FallBleed" );
		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.plants.Mageroyal.class,
				"com.shatteredpixel.shatteredpixeldungeon.plants.Dreamfoil" );
		com.watabou.utils.Bundle.addAlias(
				com.shatteredpixel.shatteredpixeldungeon.plants.Mageroyal.Seed.class,
				"com.shatteredpixel.shatteredpixeldungeon.plants.Dreamfoil$Seed" );
	}
	
	@Override
	public void create() {
		super.create();

		updateSystemUI();
		SPDAction.loadBindings();

		Gift.GiftTime();

		TexturePackScene.cleanOldTempFiles();

		Music.INSTANCE.enable( SPDSettings.music() );
		Music.INSTANCE.volume( SPDSettings.musicVol()*SPDSettings.musicVol()/100f );
		Sample.INSTANCE.enable( SPDSettings.soundFx() );
		Sample.INSTANCE.volume( SPDSettings.SFXVol()*SPDSettings.SFXVol()/100f );

		Sample.INSTANCE.load( Assets.Sounds.all );
		
	}

	@Override
	public void finish() {
		if (!DeviceCompat.isiOS()) {
			super.finish();
		} else {
			//can't exit on iOS (Apple guidelines), so just go to title screen
			switchScene(TitleDemoScene.class);
		}
	}

	public static void switchNoFade(Class<? extends PixelScene> c){
		switchNoFade(c, null);
	}

	public static void switchNoFade(Class<? extends PixelScene> c, SceneChangeCallback callback) {
		PixelScene.noFade = true;
		switchScene( c, callback );
	}
	
	public static void seamlessResetScene(SceneChangeCallback callback) {
		if (scene() instanceof PixelScene){
			((PixelScene) scene()).saveWindows();
			switchNoFade((Class<? extends PixelScene>) sceneClass, callback );
		} else {
			resetScene();
		}
	}
	
	public static void seamlessResetScene(){
		seamlessResetScene(null);
	}
	
	@Override
	protected void switchScene() {
		super.switchScene();
		if (scene instanceof PixelScene){
			((PixelScene) scene).restoreWindows();
		}
	}
	
	@Override
	public void resize( int width, int height ) {
		if (width == 0 || height == 0){
			return;
		}

		if (scene instanceof PixelScene &&
				(height != Game.height || width != Game.width)) {
			PixelScene.noFade = true;
			((PixelScene) scene).saveWindows();
		}

		super.resize( width, height );

		updateDisplaySize();

	}

	public static void switchForceFade(Class<? extends PixelScene> c){
		switchForceFade(c, null);
	}

	public static void switchForceFade(Class<? extends PixelScene> c, SceneChangeCallback callback) {
		PixelScene.noFade= true;
		switchScene( c, callback );
	}
	
	@Override
	public void destroy(){
		super.destroy();
		GameScene.endActorThread();
	}
	
	public void updateDisplaySize(){
		platform.updateDisplaySize();
	}

	public static void updateSystemUI() {
		platform.updateSystemUI();
	}
}