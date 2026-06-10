/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GameBase.Core;

import Core.URPGPanel;
import CoreSystems.AbilitySystem.BaseActor.AASBaseActor;
import CoreUtils.FVector2;
import GameBase.Actors.Actor;
import GameBase.Core.GameModes.Dungeon1;
import InputHandler.InputKeyHandler;
import InputHandler.InputMouseHandler;
import PhysiX.UCollisionHandler;

import java.awt.*;

/**
 * A component that defines a camera
 * Mainly used to render optimizations
 * <p>
 * This camera is a regular actor but without physical representation
 * Its only purpose is to serve as sight for the human controller
 */
public class ACameraComponent extends Actor {
    private final float             dx           = 2.0f;
    private final float             dy           = 0.0f;
    private final float             MaxWalkSpeed = 3f;
    private final float             Acceleration = 1f;
    private final float             Deceleration = 0.2f;
    /**
     * The Camera view bounds
     * <p>
     * This position is static
     */
    private final UCollisionHandler CameraCollision;
    /**
     * The camera world viewport
     * <p>
     * This collision moves on the world
     */
    private final UCollisionHandler CameraWorldViewport;
    /**
     * Movement Related!
     * <p>
     * All these below are here for testing, they shall be handled by another class!
     */
    private       boolean           IsGoingUp;
    private       boolean           IsGoingRight;
    private       boolean           IsGoingDown;
    private       boolean           IsGoingLeft;
    private       int               ViewWidth;
    private       int               ViewHeight;
    private       AASBaseActor      AttachedActor;

    /**
     * Constructor
     *
     * @param cameraCollision the camera bounds
     */
    public ACameraComponent(UCollisionHandler cameraCollision) {
        CameraCollision     = cameraCollision;
        CameraWorldViewport = new UCollisionHandler(new FVector2(CameraCollision.getPosition().X, cameraCollision.getPosition().Y), CameraCollision.getCollisionWidth(), cameraCollision.getCollisionHeight());
    }

    public void Tick(double DeltaTime) {

        MoveCamera(DeltaTime);

        //if we're attached to an actor
        if (AttachedActor != null) {
            //check if Camera X position is not going out of bounds of the map
            //            System.out.println(AttachedActor.getActorCollision().getPosition().XPos > ((URPGPanel.WIDTH / 2 - AttachedActor.getActorSize()/2) - FVector2.AbsoluteX));
            if (AttachedActor.getActorCollision().getPosition().GetScreenPosition().X < ((ViewWidth - (float) URPGPanel.WIDTH / 2) - FVector2.AbsoluteX) - (float) AttachedActor.getActorSize() / 2 && AttachedActor.getActorCollision().getPosition().X > ((float) (URPGPanel.WIDTH / 2 - AttachedActor.getActorSize() / 2) - FVector2.AbsoluteX)) {

                //Set the map position
                //make it so the player is centered on the screen
                Dungeon1.MapPosition.X              = AttachedActor.getWorldPosition().X - (float) URPGPanel.WIDTH / 2 + (float) AttachedActor.getActorSize() / 2;
                CameraWorldViewport.getPosition().X = AttachedActor.getWorldPosition().X - (float) URPGPanel.WIDTH / 2 + (float) AttachedActor.getActorSize() / 2;
            }
            //check if Camera Y position is not going out of bounds of the map
            if (AttachedActor.getActorCollision().getPosition().GetScreenPosition().Y < ((ViewHeight - (float) URPGPanel.HEIGHT / 2) - FVector2.AbsoluteY) - (float) AttachedActor.getActorSize() / 2 && AttachedActor.getActorCollision().getPosition().Y > ((float) (URPGPanel.HEIGHT / 2 - AttachedActor.getActorSize() / 2) - FVector2.AbsoluteY)) {

                //Set the map position
                //make it so the player is centered on the screen
                Dungeon1.MapPosition.Y              = AttachedActor.getWorldPosition().Y - (float) URPGPanel.HEIGHT / 2 + (float) AttachedActor.getActorSize() / 2;
                CameraWorldViewport.getPosition().Y = AttachedActor.getWorldPosition().Y - (float) URPGPanel.HEIGHT / 2 + (float) AttachedActor.getActorSize() / 2;
            }
        } else {
            //Allow spectator mode
            Dungeon1.MapPosition.X += dx;
            Dungeon1.MapPosition.Y += dy;
            CameraWorldViewport.getPosition().X += dx;
            CameraWorldViewport.getPosition().Y += dy;
        }
    }

    @Override
    public void Input(InputMouseHandler Mouse,
                      InputKeyHandler Key) {

    }

    @Override
    public void PrepareSceneRender(Graphics2D g) {
        DebugCameraBounds(g);
    }

    public void DebugCameraBounds(Graphics2D g) {
        //        g.setColor(new Color(0, 64, 255));
        //        g.drawRect((int) CameraCollision.getPosition().XPos, (int) CameraCollision.getPosition().YPos, (int) CameraCollision.getCollisionWidth(), (int) CameraCollision.getCollisionHeight());
    }

    public void MoveCamera(double DeltaTime) {

    }

    /**
     * Attach this camera to an actor
     *
     * @param target the target to attach to
     */
    public void AttachCameraToActor(AASBaseActor target) {
        if (target != null) {
            AttachedActor = target;
        } else {
            if (URPGPanel.DEBUG) System.out.println("Attempt to attach camera to null actor!");
        }
    }

    public void setCameraLimits(int viewWidth,
                                int viewHeight) {
        ViewWidth  = viewWidth;
        ViewHeight = viewHeight;
    }

    public UCollisionHandler getCameraCollision() {
        return CameraCollision;
    }

    public UCollisionHandler getCameraWorldViewport() {
        return CameraWorldViewport;
    }
}
