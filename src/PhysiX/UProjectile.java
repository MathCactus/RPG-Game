/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package PhysiX;

import Core.URPGPanel;
import CoreSystems.AbilitySystem.BaseActor.AASBaseActor;
import CoreUtils.FVector2;
import CoreUtils.UMasterFunctionLibrary;
import GameBase.Actors.Actor;
import GameBase.Core.GameModes.ADungeonOrLevelInstance;
import GraFX.Animation.UAnimationSequence;
import Heroes.Player.Classes.Tank.Effects.Abilities.GE_BaseAttackDamage;
import InputHandler.InputKeyHandler;
import InputHandler.InputMouseHandler;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Simple projectile that deals damage upon impact
 */
public class UProjectile extends Actor {
    private final UProjectileMovementComponent MovementComponent;
    private final FVector2                     SpawnPosition;
    private final UAnimationSequence           Animation;
    private final int                          ActorSize = 50;
    private final float                        circleCollisionRadius;
    private final AASBaseActor                 Owner;
    private       UCollisionHandler            CollisionRadius;
    private       UCollisionHandler            CollisionBox;

    public UProjectile(FVector2 spawnPosition,
                       BufferedImage[] image,
                       FVector2 spawnTransform,
                       AASBaseActor owner) {
        Animation             = new UAnimationSequence(image);
        SpawnPosition         = spawnPosition;
        Owner                 = owner;
        circleCollisionRadius = 50f;
        MovementComponent     = new UProjectileMovementComponent(150f, spawnTransform);
        CollisionRadius       = new UCollisionHandler(new FVector2(SpawnPosition.X - circleCollisionRadius * 5, SpawnPosition.Y - circleCollisionRadius * 5), circleCollisionRadius);
        CollisionBox          = new UCollisionHandler(SpawnPosition, 50, 50);
        CollisionRadius.setCircleCollisionRadius(circleCollisionRadius);
    }

    @Override
    public void Tick(double DeltaTime) {
        MovementComponent.Tick(DeltaTime);
        Animation.Tick(DeltaTime);
        ADungeonOrLevelInstance aDungeonOrLevelInstance = UMasterFunctionLibrary.GetDungeonInstance();
        if (aDungeonOrLevelInstance != null) {
            ArrayList<AASBaseActor> aasBaseActors = aDungeonOrLevelInstance.PerformTraceForActors(CollisionBox, new ArrayList<>(Collections.singletonList(Owner)));
            if (aasBaseActors.size() > 0) {
                aasBaseActors.forEach(A -> {
                    if (Owner != null)
                        Owner.GetAbilitySystemComponent().ApplyGameplayEffectToTarget(A, null, GE_BaseAttackDamage.class);
                    //                    A.GetAbilitySystemComponent().ApplyGameplayEffectToSelf(GE_ProjectileDamage.class);
                });
                DestroyActor();
            }
        }

        if (CollisionBox.IsCollidingWithWorld(0, MovementComponent.getDeltaMovementY()) || CollisionBox.IsCollidingWithWorld(MovementComponent.getDeltaMovementX(), 0)) {
            DestroyActor();
        } else {
            SpawnPosition.X += MovementComponent.getDeltaMovementX();
            SpawnPosition.Y += MovementComponent.getDeltaMovementY();
            CollisionRadius.getPosition().X = SpawnPosition.X;
            CollisionRadius.getPosition().Y = SpawnPosition.Y;
        }
    }

    @Override
    public void Input(InputMouseHandler Mouse,
                      InputKeyHandler Key) {

    }

    @Override
    public void PrepareSceneRender(Graphics2D g) {
        if (URPGPanel.DEBUG) {

            g.setColor(new Color(0, 236, 255));
            g.drawOval((int) (CollisionRadius.getPosition().GetScreenPosition().X), (int) (CollisionRadius.getPosition().GetScreenPosition().Y), (int) circleCollisionRadius, (int) circleCollisionRadius);
        }
        g.drawImage(Animation.getCurrentAnimationSequence(), (int) SpawnPosition.GetScreenPosition().X, (int) SpawnPosition.GetScreenPosition().Y, ActorSize, ActorSize, null);
    }
}
