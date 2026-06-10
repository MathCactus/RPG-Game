/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GameBase.Core.GameModes;

import InputHandler.InputKeyHandler;
import InputHandler.InputMouseHandler;

import java.awt.*;

/**
 * Pause World
 */
public class APauseInstance extends AGameInstance {
    public APauseInstance(AGameManager aGameManager) {
        super(aGameManager);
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
