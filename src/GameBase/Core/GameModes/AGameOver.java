/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GameBase.Core.GameModes;

import GraFX.PlayerUI.GameUIClass;
import InputHandler.InputKeyHandler;
import InputHandler.InputMouseHandler;

import java.awt.*;

/**
 * Game over world
 */
public class AGameOver extends AGameInstance {
    public AGameOver(AGameManager aGameManager) {
        super(aGameManager);
    }

    @Override
    protected Class<? extends GameUIClass> MakeUIClass() {
        return null;
    }

    @Override
    public void Tick(double DeltaTime) {

    }

    @Override
    public void Input(InputMouseHandler Mouse,
                      InputKeyHandler Key) {

    }

    @Override
    public void PrepareSceneRender(Graphics2D g) {

    }
}
