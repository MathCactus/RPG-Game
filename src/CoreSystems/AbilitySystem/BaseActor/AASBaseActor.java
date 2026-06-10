/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.BaseActor;

import CoreSystems.AbilitySystem.Component.UAbilitySystemComponent;
import CoreSystems.AbilitySystem.Implementation.IAbilitySystemComponent;
import CoreSystems.AbilitySystem.Implementation.IAttributeSetCallable;
import CoreUtils.FVector2;
import CoreUtils.UMasterFunctionLibrary;
import GameBase.Actors.Actor;
import GraFX.Animation.UAnimationSequence;
import GraFX.USpriteSheet;
import InputHandler.InputKeyHandler;
import InputHandler.InputMouseHandler;
import PhysiX.EMovement;
import PhysiX.IMovementInterface;
import PhysiX.UCollisionHandler;
import PhysiX.UMovementComponent;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * The base Actor that implements the Ability System
 */
public abstract class AASBaseActor extends Actor implements IAbilitySystemComponent, IAttributeSetCallable, IMovementInterface {
    /**
     * Movement Related!
     */
    private final       UMovementComponent      MovementComponent          = new UMovementComponent(this);
    /**
     * The Sprite sheet has all the animations within it and we need to know in
     * advance which row in the 2D table corresponds to which direction!
     */
    protected           int                     MoveUpFaceRightAnimIndex   = 0;
    protected           int                     MoveUpFaceLeftAnimIndex    = 0;
    protected           int                     MoveDownFaceRightAnimIndex = 0;
    protected           int                     MoveDownFaceLeftAnimIndex  = 0;
    protected           int                     MoveRightAnimIndex         = 0;
    protected           int                     MoveLeftAnimIndex          = 0;
    protected           int                     IdleLeft                   = 0;
    protected           int                     IdleRight                  = 0;
    protected           int                     SpawnMontageIndex          = 0;
    protected           boolean                 PlaySpawnMontage           = true;
    protected           int                     HitBackAnimIndex           = 0;
    protected           int                     HitLeftAnimIndex           = 0;
    protected           int                     HitRightAnimIndex          = 0;
    protected           int                     HitFrontAnimIndex          = 0;
    /**
     * Tells which animation we're currently playing
     */
    protected           int                     CurrentAnimationIndex;
    /**
     * Basic Actor Implementation
     */
    protected transient FVector2                WorldPosition;
    protected transient int                     ActorSize;
    protected transient USpriteSheet            ActorVisual;
    protected transient UAnimationSequence      ActorAnimationSequence;
    /**
     * Collision handler
     */
    protected transient UCollisionHandler       ActorCollision;
    /**
     * Core Ability System Component
     */
    private             UAbilitySystemComponent ASC                        = new UAbilitySystemComponent(this, this);

    /**
     * Initialize the player
     *
     * @param Sheet       the player sprite sheet
     * @param SpawnOrigin where to spawn
     * @param ActorSize   the size of this actor
     */
    public AASBaseActor(USpriteSheet Sheet,
                        FVector2 SpawnOrigin,
                        int ActorSize) {

        PreConstruct();
        ActorVisual            = Sheet;
        WorldPosition          = SpawnOrigin;
        this.ActorSize         = ActorSize;
        ActorCollision         = new UCollisionHandler(SpawnOrigin, ActorSize, ActorSize);
        ActorAnimationSequence = new UAnimationSequence();

        if (PlaySpawnMontage) {
            BufferedImage[] SpawnSequence = ActorVisual.GetSpriteSequence(SpawnMontageIndex);
            ActorAnimationSequence.PlayAnimationMontage(SpawnSequence, UMasterFunctionLibrary.CountValidArrayElements(SpawnSequence), 5, SpawnMontageIndex);
        }
        SetCurrentAnimation(IdleRight, ActorVisual.GetSpriteSequence(IdleRight), 83);
    }

    /**
     * Allow children to run logic before the default construct is applied such has changing variables
     */
    protected void PreConstruct() {
    }

    /**
     * Change the animation sequence
     *
     * @param AnimationIndex    the new animation index
     * @param AnimationSequence the new animation sequence to play
     * @param AnimSequenceDelay the delay in ms to wait between each animation sequence
     */
    public void SetCurrentAnimation(int AnimationIndex,
                                    BufferedImage[] AnimationSequence,
                                    int AnimSequenceDelay) {
        CurrentAnimationIndex = AnimationIndex;
        ActorAnimationSequence.setAnimationSequence(AnimationSequence, CurrentAnimationIndex);
        ActorAnimationSequence.setAnimDelay(AnimSequenceDelay);
    }

    public int getHitBackAnimIndex() {
        return HitBackAnimIndex;
    }

    //Getters

    public int getHitLeftAnimIndex() {
        return HitLeftAnimIndex;
    }

    public int getHitRightAnimIndex() {
        return HitRightAnimIndex;
    }

    public int getHitFrontAnimIndex() {
        return HitFrontAnimIndex;
    }

    public UMovementComponent getMovementComponent() {
        return MovementComponent;
    }

    public int getActorSize() {
        return ActorSize;
    }

    public void setActorSize(int actorSize) {
        ActorSize = actorSize;
    }

    public USpriteSheet getActorVisual() {
        return ActorVisual;
    }

    public void setActorVisual(USpriteSheet actorVisual) {
        ActorVisual = actorVisual;
    }

    //Setters

    public void setASC(UAbilitySystemComponent Target) {
        if (Target != null) {
            if (this.ASC != null) {
                this.ASC.Finalize();
                //                this.ASC.TransferData(Target);
                //                this.ASC.setOwner(this);
                //                this.ASC.setCallBackObject(this);
            }
            Target.setOwner(this);
            Target.setCallBackObject(this);
            Target.ReInit();
            this.ASC = Target;
        }
    }

    public FVector2 getWorldPosition() {
        return WorldPosition;
    }

    public void setWorldPosition(FVector2 worldPosition) {
        WorldPosition = worldPosition;
    }

    public UCollisionHandler getActorCollision() {
        return ActorCollision;
    }

    /**
     * Allows to play a montage from an external source
     * This method should be called over the Actor sequence one because the actor sequence class does not set the current animation sequence
     *
     * @param sequence     the sequence to play
     * @param MaxFrames    the maximum frames to play
     * @param Delay        the delay in ms between each frame
     * @param IndexPlaying the index playing
     */
    public void PlayAnimationMontage(BufferedImage[] sequence,
                                     int MaxFrames,
                                     int Delay,
                                     int IndexPlaying) {
        CurrentAnimationIndex = IndexPlaying;
        getActorAnimationSequence().PlayAnimationMontage(sequence, MaxFrames, Delay, IndexPlaying);
    }

    public UAnimationSequence getActorAnimationSequence() {
        return ActorAnimationSequence;
    }

    /**
     * Allows to play a montage from an external source
     * This method should be called over the Actor sequence one because the actor sequence class does not set the current animation sequence
     *
     * @param sequence      the sequence to play
     * @param MaxFrames     the maximum frames to play
     * @param Delay         the delay in ms between each frame
     * @param IndexPlaying  the index playing
     * @param BlockMovement Tells if the movement should be blocked
     */
    public void PlayAnimationMontage(BufferedImage[] sequence,
                                     int MaxFrames,
                                     int Delay,
                                     int IndexPlaying,
                                     boolean BlockMovement) {
        CurrentAnimationIndex = IndexPlaying;
        getActorAnimationSequence().PlayAnimationMontage(sequence, MaxFrames, Delay, IndexPlaying, BlockMovement);
    }

    /**
     * Get the right vector
     *
     * @return the right vector
     */
    public final FVector2 GetRightVector() {

        FVector2 ForwardVector = GetForwardVector();
        double   RotationAngle = 90;

        RotationAngle *= (Math.PI / 180);

        double cos = Math.cos(RotationAngle);
        double sin = Math.sin(RotationAngle);

        FVector2 RightVector = new FVector2((float) (10000 * (ForwardVector.X * cos - ForwardVector.Y * sin) / 10000), (float) (10000 * (ForwardVector.X * sin + ForwardVector.Y * cos) / 10000));

        RightVector.Normalize();
        return RightVector;
    }

    //misc

    /**
     * Ge the forward vector
     *
     * @return the forward vector
     */
    public final FVector2 GetForwardVector() {
        FVector2 ForwardVector = new FVector2(getDx(), getDy());
        ForwardVector.Normalize();
        return ForwardVector;
    }

    public float getDx() {
        return MovementComponent.getDx();
    }

    public float getDy() {
        return MovementComponent.getDy();
    }

    @Override
    public void Tick(double DeltaTime) {
        PerformAnimation();
        ActorAnimationSequence.Tick(DeltaTime);
    }

    /**
     * Update the animation state
     */
    protected void PerformAnimation() {
        if (!getActorAnimationSequence().isPlayingMontage()) {
            if (MovementComponent.isGoingRight()) {
                if (CurrentAnimationIndex != MoveRightAnimIndex || ActorAnimationSequence.getAnimDelay() == 1) {
                    SetCurrentAnimation(MoveRightAnimIndex, ActorVisual.GetSpriteSequence(MoveRightAnimIndex), 83);
                }
            } else if (MovementComponent.isGoingLeft()) {
                if (CurrentAnimationIndex != MoveLeftAnimIndex || ActorAnimationSequence.getAnimDelay() == 1) {
                    SetCurrentAnimation(MoveLeftAnimIndex, ActorVisual.GetSpriteSequence(MoveLeftAnimIndex), 83);
                }
            } else if (MovementComponent.isGoingUp()) {
                if (CurrentAnimationIndex != MoveUpFaceRightAnimIndex || CurrentAnimationIndex != MoveUpFaceLeftAnimIndex || ActorAnimationSequence.getAnimDelay() == 1) {
                    int animationIndex = MovementComponent.getLastXAxisDirection() == EMovement.LEFT
                                         ? MoveUpFaceLeftAnimIndex
                                         : MoveUpFaceRightAnimIndex;
                    SetCurrentAnimation(animationIndex, ActorVisual.GetSpriteSequence(animationIndex), 83);
                }
            } else if (MovementComponent.isGoingDown()) {
                if (CurrentAnimationIndex != MoveDownFaceRightAnimIndex || CurrentAnimationIndex != MoveDownFaceLeftAnimIndex || ActorAnimationSequence.getAnimDelay() == 1) {
                    int animationIndex = MovementComponent.getLastXAxisDirection() == EMovement.LEFT
                                         ? MoveDownFaceLeftAnimIndex
                                         : MoveDownFaceRightAnimIndex;
                    SetCurrentAnimation(animationIndex, ActorVisual.GetSpriteSequence(animationIndex), 83);
                }
            } else {
                int IdleIndex = MovementComponent.getLastMovement() == EMovement.RIGHT
                                ? IdleRight
                                : MovementComponent.getLastMovement() == EMovement.UP_AND_RIGHT
                                  ? IdleRight
                                  : MovementComponent.getLastMovement() == EMovement.DOWN_AND_RIGHT
                                    ? IdleRight
                                    : (MovementComponent.getLastMovement() != EMovement.MOVEMENT_NONE && MovementComponent.getLastMovement() != EMovement.UP && MovementComponent.getLastMovement() != EMovement.DOWN)
                                      ? IdleLeft
                                      : MovementComponent.getLastXAxisDirection() == EMovement.RIGHT
                                        ? IdleRight
                                        : IdleLeft;

                SetCurrentAnimation(IdleIndex, ActorVisual.GetSpriteSequence(IdleIndex), 83);
            }
        } else {
            //            CurrentAnimationIndex = -1;
        }
    }

    @Override
    public void Input(InputMouseHandler Mouse,
                      InputKeyHandler Key) {
        MovementComponent.input(Key);
        GetAbilitySystemComponent().Input(Mouse, Key);
    }

    @Override
    public abstract void PrepareSceneRender(Graphics2D g);

    @Override
    public UAbilitySystemComponent GetAbilitySystemComponent() {
        return ASC;
    }

    @Override
    public void OnMovementChanged(EMovement OldMovement,
                                  EMovement NewMovement,
                                  EMovement LastXAxisDirection) {

    }

    @Override
    public String toString() {
        return "AASBaseActor{" + "MoveUpAnimIndex=" + MoveUpFaceRightAnimIndex + ", MoveRightAnimIndex=" + MoveRightAnimIndex + ", MoveDownAnimIndex=" + MoveDownFaceRightAnimIndex + ", MoveLeftAnimIndex=" + MoveLeftAnimIndex + ", Idle=" + IdleRight + ", SpawnMontageIndex=" + SpawnMontageIndex + ", PlaySpawnMontage=" + PlaySpawnMontage + ", CurrentAnimationIndex=" + CurrentAnimationIndex + ", WorldPosition=" + WorldPosition + ", ActorSize=" + ActorSize + ", ActorVisual=" + ActorVisual + ", ActorAnimationSequence=" + ActorAnimationSequence + ", MovementComponent=" + MovementComponent + ", ActorCollision=" + ActorCollision + '}';
    }
}
