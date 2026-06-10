/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GameBase.Core.GameModes;

import Core.URPGPanel;
import GameBase.Actors.Actor;
import GraFX.PlayerUI.GameUIClass;
import InputHandler.InputKeyHandler;
import InputHandler.InputMouseHandler;

import java.awt.*;
import java.lang.reflect.InvocationTargetException;

/**
 * Abstract state of game AKA game mode
 */
public abstract class AGameInstance extends Actor {
    protected static AGameInstance                GameLevelInstance;
    protected final  AGameManager                 GManager;
    private final    Class<? extends GameUIClass> UIClass = MakeUIClass();
    private          GameUIClass                  UI      = null;

    public AGameInstance(AGameManager mngr) {
        GManager          = mngr;
        GameLevelInstance = this;
        if (UIClass != null) {
            try {
                UI = UIClass.getConstructor().newInstance();
                for (Container Widget : UI.ConstructUI()) {
                    URPGPanel.getGameUI().AddToViewport(Widget);
                }
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Get the current world instance
     *
     * @return the world instance
     */
    public static AGameInstance GetWorld() {
        return GameLevelInstance;
    }

    /**
     * UI Class to be instantiated
     *
     * @return the UI class
     */
    protected Class<? extends GameUIClass> MakeUIClass() {
        return null;
    }

    /**
     * Get a reference to the current displayed UI
     *
     * @return the UI reference
     */
    public GameUIClass getUI() {
        return UI;
    }

    @Override
    public abstract void Tick(double DeltaTime);

    @Override
    public abstract void Input(InputMouseHandler Mouse,
                               InputKeyHandler Key);

    @Override
    public abstract void PrepareSceneRender(Graphics2D g);
}
