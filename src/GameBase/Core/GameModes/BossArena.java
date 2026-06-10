/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GameBase.Core.GameModes;

import Core.URPGPanel;
import CoreSystems.InventorySystem.UInventory;
import CoreUtils.EGameState;
import CoreUtils.FVector2;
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
 * The boss World
 */
public class BossArena extends ADungeonOrLevelInstance {
    /**
     * @param Manager the game manager
     */
    public BossArena(AGameManager Manager) {
        super(Manager);
        UInventory playerInventory = UDataRepository.getGameData().getPlayerInventory();
        if (playerInventory != null) {
            playerInventory.setREAD_ONLY(false);
        }

        MapManager = new UMapTileManager("/Map/boss.xml", GameTileWidthDisplay, GameTileHeightDisplay, getWorldCamera());

        for (int SpawnIndex = MapManager.getSpawnLocation().size() - 1; SpawnIndex >= 0; SpawnIndex--) {
            ANormalEnemy Enemy = UEnemyBuilder.GenerateBoss1(MapManager.getSpawnLocation().get(SpawnIndex));
            GameActors.add(Enemy);
        }
    }

    @Override
    protected void PreConstruct() {
        //adapt variables for this map
        GameTileWidthDisplay  = 64;
        GameTileHeightDisplay = 64;
        InitialMapXPosition   = 14f * GameTileWidthDisplay - (float) URPGPanel.WIDTH / 2;
        InitialMapYPosition   = 22.5f * GameTileHeightDisplay - (float) URPGPanel.HEIGHT / 2;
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
                if (Player != null)
                    if (CurrentActor instanceof ANormalEnemy) ((ANormalEnemy) CurrentActor).Tick(DeltaTime, Player.getActorCollision());
                    else CurrentActor.Tick(DeltaTime);
            }
        }
        getWorldCamera().Tick(DeltaTime);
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
        //        MapManager.RenderFog(g);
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
        GManager.WorldTravel(EGameState.EndGame, EGameState.BossArena);
    }
}
