/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GameBase.Actors;

import CoreUtils.ULogger;
import CoreUtils.UMasterFunctionLibrary;
import GameBase.Core.GameModes.ADungeonOrLevelInstance;
import InputHandler.InputKeyHandler;
import InputHandler.InputMouseHandler;
import org.apache.log4j.Logger;

import java.awt.*;

/**
 * Our game base object
 */
public abstract class Actor implements IActorBase {
    /**
     * Actor logger
     */
    protected static Logger  log = ULogger.getLogger(Actor.class, "html");
    /**
     * Tells if this actor is pending kills
     */
    private          boolean IsPendingKill;

    @Override
    public abstract void Tick(double DeltaTime);

    @Override
    public abstract void Input(InputMouseHandler Mouse,
                               InputKeyHandler Key);

    @Override
    public abstract void PrepareSceneRender(Graphics2D g);

    public final void DestroyActor() {
        OnDestroy();
        ADungeonOrLevelInstance aDungeonOrLevelInstance = UMasterFunctionLibrary.GetDungeonInstance();
        if (aDungeonOrLevelInstance != null) aDungeonOrLevelInstance.DestroyActor(this);
        IsPendingKill = true;
    }

    /**
     * Event triggered when this actor is about the be pending kill
     */
    protected void OnDestroy() {

    }

    /**
     * Tells if this actor is waiting to be removed
     *
     * @return true if pending kill
     */
    public boolean isPendingKill() {
        return IsPendingKill;
    }
}
