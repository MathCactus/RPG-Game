/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GameBase.Core.GameModes;

import Core.URPGPanel;
import CoreSystems.AbilitySystem.Component.UAbilitySystemComponent;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreSystems.SaveSystem.UDataSaver;
import CoreSystems.SaveSystem.USaveSlot;
import CoreUtils.EGameState;
import CoreUtils.UDataContainer;
import CoreUtils.ULogger;
import GameBase.Actors.Actor;
import InputHandler.InputKeyHandler;
import InputHandler.InputMouseHandler;
import org.apache.log4j.Level;

import java.awt.*;

/**
 * Game manager
 */
public class AGameManager extends Actor {
    /**
     * All game Worlds
     */
    private final AGameInstance[] Worlds;

    /**
     * Instantiates a new A game manager.
     */
    public AGameManager() {

        Worlds = new AGameInstance[EGameState.values().length];

        if (URPGPanel.PlayStartup) {
            //handle starting animation
            AddNewWorld(EGameState.STARTUP);
        } else {
            LoadEnvironment();
        }
    }

    private void AddNewWorld(EGameState World) {
        switch (World) {
            case Dungeon1 -> Worlds[World.ordinal()] = new Dungeon1(this);
            case Dungeon0 -> Worlds[World.ordinal()] = new Dungeon0(this);
            case PAUSE -> Worlds[World.ordinal()] = new APauseInstance(this);
            case SelectionMenu -> Worlds[World.ordinal()] = new ASelectionScreen(this);
            case LOST -> Worlds[World.ordinal()] = new AGameOver(this);
            case DungeonSelection -> Worlds[World.ordinal()] = new ADungeonSelection(this);
            case STARTUP -> Worlds[World.ordinal()] = new Startup(this);
            case EndGame -> Worlds[World.ordinal()] = new AEndScreen(this);
            case Shop -> Worlds[World.ordinal()] = new AShop(this);
            case BossArena -> Worlds[World.ordinal()] = new BossArena(this);
            default -> {
                ULogger.getLogger(getClass(), "html").log(Level.FATAL, String.format("Something went bad while adding a new State\nUnknown World: %s\n", World.name()));
                System.exit(10);
            }
        }
    }

    /**
     * Load the game environment
     * <p>
     * It manages the {@link UDataRepository} and loads the game save data onto it
     * <p>
     * It automatically loads the {@link ADungeonSelection} or the {@link ADungeonSelection} depending on if the save file exists or not
     */
    public void LoadEnvironment() {
        USaveSlot saveGame = UDataSaver.getDataSaver().getSaveSlot();
        if (!UDataSaver.getDataSaver().SaveExists()) {
            AddNewWorld(EGameState.SelectionMenu);
        } else {
            UDataRepository.getGameData().setPlayerASC(saveGame.getPlayerASC());
            UDataRepository.getGameData().setHumanPlayerClass(saveGame.getPlayerClass());
            UDataRepository.getGameData().setPlayerInventory(saveGame.getInventory());
            UDataRepository.getGameData().setShop(saveGame.getShop());
            AddNewWorld(EGameState.DungeonSelection);
        }
    }

    /**
     * Removes the specified world
     *
     * @param World the world to remove
     */
    public void RemoveWorld(EGameState World) {
        Worlds[World.ordinal()] = null;
    }

    /**
     * Is world active boolean.
     *
     * @param World the world
     *
     * @return the boolean
     */
    public boolean IsWorldActive(EGameState World) {
        return Worlds[World.ordinal()] != null;
    }

    /**
     * travels to a new world and removes the old one
     *
     * @param NewWorld the new world to create
     * @param OldWorld the world to unload
     */
    public void WorldTravel(EGameState NewWorld,
                            EGameState OldWorld) {
        Worlds[OldWorld.ordinal()] = null;
        AddNewWorld(NewWorld);
        //Clear the memory used by the old world
        System.gc();
    }

    @Override
    public synchronized void Tick(double DeltaTime) {
        for (int WorldInstance = Worlds.length; --WorldInstance >= 0; ) {
            if (Worlds[WorldInstance] != null) {
                Worlds[WorldInstance].Tick(DeltaTime);
            }
        }
    }

    @Override
    public void Input(InputMouseHandler Mouse,
                      InputKeyHandler Key) {

        /////////////DEMONSTRATION PURPOSES ONLY////////////////
        if (Key.getGodMode().isClicked()) {
            UAbilitySystemComponent playerASC = UDataRepository.getGameData().getPlayerASC();
            //            System.out.println("god mode");
            assert playerASC != null : "FATAL\nUnable to enable GOD MODE because the ASC is null.";
            log.warn("God mode enabled");
            playerASC.TryToApplyDirtyAttributeChange(new FScalableFloat(50, UDataContainer.ATTRIBUTE_Level));
            //            for (FTriplet<String, String, String> Attributes : UDataContainer.GetAllAttributes()) {
            //            }
        }

        for (int WorldInstance = Worlds.length; --WorldInstance >= 0; ) {
            if (Worlds[WorldInstance] != null) {
                Worlds[WorldInstance].Input(Mouse, Key);
            }
        }
    }

    @Override
    public void PrepareSceneRender(Graphics2D g) {
        for (int WorldInstance = Worlds.length; --WorldInstance >= 0; ) {
            if (Worlds[WorldInstance] != null) {
                Worlds[WorldInstance].PrepareSceneRender(g);
            }
        }
    }
}
