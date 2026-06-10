/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GameBase.Core.GameModes;

import Core.URPGPanel;
import CoreSystems.InventorySystem.UInventory;
import CoreUtils.EGameState;
import CoreUtils.FVector2;
import CoreUtils.UMasterFunctionLibrary;
import GameBase.Actors.Actor;
import GraFX.PlayerUI.GameUIClass;
import GraFX.PlayerUI.UserDefinedUI.UPlayerGameUIClass;
import Heroes.Enemy.ANormalEnemy;
import Heroes.Enemy.UEnemyBuilder;
import InputHandler.InputKeyHandler;
import InputHandler.InputMouseHandler;
import World.UMapTileManager;

import java.awt.*;

/**
 * Represents a dungeon in our game
 */
public class Dungeon1 extends ADungeonOrLevelInstance {
    /**
     * @param Manager the game manager
     */
    public Dungeon1(AGameManager Manager) {
        super(Manager);
        UInventory playerInventory = UDataRepository.getGameData().getPlayerInventory();
        if (playerInventory != null) {
            playerInventory.setREAD_ONLY(false);
        }

        MapManager = new UMapTileManager("/Map/map1.xml", GameTileWidthDisplay, GameTileHeightDisplay, getWorldCamera());

        for (int SpawnIndex = MapManager.getSpawnLocation().size() - 1; SpawnIndex >= 0; SpawnIndex--) {
            ANormalEnemy Enemy = UEnemyBuilder.GenerateNormalEnemy(MapManager.getSpawnLocation().get(SpawnIndex), UMasterFunctionLibrary.RandInt(40, 60));
            GameActors.add(Enemy);
        }
    }

    @Override
    protected void PreConstruct() {
        //adapt variables for this map
        GameTileWidthDisplay  = 64;
        GameTileHeightDisplay = 64;
        InitialMapXPosition   = 12f * GameTileWidthDisplay - (float) URPGPanel.WIDTH / 2;
        InitialMapYPosition   = 85.5f * GameTileHeightDisplay - (float) URPGPanel.HEIGHT / 2;
        InitialPlayerSpawnX   = InitialMapXPosition + (float) URPGPanel.WIDTH / 2 - GameTileWidthDisplay;
        InitialPlayerSpawnY   = InitialMapYPosition + (float) URPGPanel.HEIGHT / 2 - GameTileHeightDisplay;
    }

    @Override
    protected Class<? extends GameUIClass> MakeUIClass() {
        return UPlayerGameUIClass.class;
    }

    @Override
    public void Tick(double DeltaTime) {
        super.Tick(DeltaTime);
        /*
         * In our RPG game, to create a "camera effect" we will <MOSTLY> be moving The scene!
         * Most of the time our character will stay on the center of the screen except when we reach an edge
         */
        FVector2.SetAbsolutePosition(MapPosition.X, MapPosition.Y);

        for (Actor CurrentActor : GameActors) {
            if (CurrentActor != null) {
                if (CurrentActor instanceof ANormalEnemy && Player != null) ((ANormalEnemy) CurrentActor).Tick(DeltaTime, Player.getActorCollision());
                else {
                    CurrentActor.Tick(DeltaTime);
                }
            }
        }
        getWorldCamera().Tick(DeltaTime);
        //        projectile.Tick(DeltaTime);
    }

    @Override
    public void Input(InputMouseHandler Mouse,
                      InputKeyHandler Key) {

        super.Input(Mouse, Key);

        for (Actor CurrentActor : GameActors) {
            if (CurrentActor != null) {
                CurrentActor.Input(Mouse, Key);
            }
        }
        //        getWorldCamera().Input(Mouse, Key);
    }

    @Override
    public void PrepareSceneRender(Graphics2D g) {
        super.PrepareSceneRender(g);

        MapManager.PrepareDataForRender(g);
        for (Actor CurrentActor : GameActors) {
            if (CurrentActor != null) {
                CurrentActor.PrepareSceneRender(g);
            }
        }
        MapManager.RenderFog(g);
        //        projectile.PrepareSceneRender(g);
        if (URPGPanel.DEBUG) {
            g.setColor(new Color(0, 255, 148, 138));
            g.drawLine(URPGPanel.WIDTH / 2, 0, URPGPanel.WIDTH / 2, URPGPanel.HEIGHT);
            g.drawLine(0, URPGPanel.HEIGHT / 2, URPGPanel.WIDTH, URPGPanel.HEIGHT / 2);
        }
    }

    @Override
    public void OnGameEnd(boolean SuccessState) {
        UDataRepository.getGameData().setLastSuccessGameState(SuccessState);
        URPGPanel.getGameUI().removeAll();
        Player = null;
        GManager.WorldTravel(EGameState.EndGame, EGameState.Dungeon1);
    }
}
