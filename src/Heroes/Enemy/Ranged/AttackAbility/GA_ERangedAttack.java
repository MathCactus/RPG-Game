/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Enemy.Ranged.AttackAbility;

import CoreSystems.AbilitySystem.Ability.UGameplayAbility;
import CoreSystems.AbilitySystem.Ability.Utils.EGameplayAbilityExecutionPolicy;
import CoreSystems.AbilitySystem.Ability.Utils.UGameplayAbilityPayload;
import CoreSystems.AbilitySystem.BaseActor.AASBaseActor;
import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.FTriplet;
import CoreUtils.FVector2;
import CoreUtils.UDataContainer;
import CoreUtils.UMasterFunctionLibrary;
import GameBase.Core.GameModes.ADungeonOrLevelInstance;
import GameBase.Core.GameModes.AGameInstance;
import GraFX.USpriteSheet;
import Heroes.Enemy.Ranged.ARangedEnemy;
import Heroes.Player.Classes.Tank.Effects.Abilities.GE_BaseAttackCooldown;
import PhysiX.EMovement;
import PhysiX.UCollisionHandler;
import PhysiX.UProjectile;

import java.awt.image.BufferedImage;

/**
 * Gameplay Ability for ranged enemy units
 * <p>
 * This GA can be interrupted by the player's attacks
 * This GA makes the IA Aim, shoot and reload its gun
 */
public class GA_ERangedAttack extends UGameplayAbility {
    private static BufferedImage[] ProjectileImage = null;

    static {
        ProjectileImage = new USpriteSheet("/Boss/projectile.png", 640, 640, true).GetSpriteSequence(0);
    }
    //Cleave damage
    /**
     * Animation delay in ms per frame
     */
    private final int                     delay          = 83;
    /**
     * Ths is the cleave damage
     * <p>
     * 20% of base dmg by default
     */
    private final float                   CleaveDamage   = 0.2f;
    /**
     * Combo counter
     */
    private final int                     MaxComboIndex  = 4;
    /**
     * Knock back in X axis
     */
    private final float                   AttackImpulseX = 100f;
    /**
     * Knock back in Y axis
     */
    private final float                   AttackImpulseY = 100f;
    /**
     * The caster reference
     */
    private       ARangedEnemy            Caster         = null;
    /**
     * Combo counter
     */
    private       int                     ComboIndex     = 0;
    /**
     * The attack hit box
     */
    private       UCollisionHandler       AttackRange    = null;
    /**
     * Current world reference
     */
    private       ADungeonOrLevelInstance world;
    private       int                     attackIndex;

    /**
     * Initialize the ability with a context
     *
     * @param context The ability Context
     */
    public GA_ERangedAttack(UContextHandle context) {
        super(context);
    }

    @Override
    protected Class<? extends UGameplayEffect> MakeCooldown() {
        return GE_BaseAttackCooldown.class;
    }

    @Override
    protected Class<? extends UGameplayEffect> MakeCostEffect() {
        return null;
    }

    @Override
    protected FGameplayTag AbilityTag() {
        return new FGameplayTag(UDataContainer.GA_BaseAttack);
    }

    @Override
    protected void OnAbilityEnd() {

    }

    @Override
    protected FTriplet<EGameplayAbilityExecutionPolicy, FGameplayTag, Boolean> AbilityExecutionPolicy() {
        return new FTriplet<>(EGameplayAbilityExecutionPolicy.EXEC_TRIGGERED_ON_EVENT, new FGameplayTag("Shoot"), true);
    }

    //This event is triggered when the damage notify has been reached
    @Override
    protected void OnAbilityBegin(UGameplayAbilityPayload Payload) {
        if (Payload.Magnitude == Caster.AIMING) {
            DoUnfinishedJob(Payload);
        } else if (Payload.Magnitude == Caster.SHOOTING_FIRST_BULLET || Payload.Magnitude == Caster.SHOOTING_SECOND_BULLET) {
            FinishJob(Payload);
        } else if (Payload.Magnitude == Caster.RELOAD_START || Payload.Magnitude == Caster.RELOAD_END) {
            Reload(Payload);
            //            EndAbility();
        } else EndAbility();
    }

    //this event is triggered upon ability Execution AKA Attack input
    @Override
    protected void OnAbilityBegin() {
        //Get the ability caster
        Caster = (ARangedEnemy) GetOwner();

        if (!(AGameInstance.GetWorld() instanceof ADungeonOrLevelInstance)) {
            EndAbility();
            return;
        }
        //World instance
        world = (ADungeonOrLevelInstance) AGameInstance.GetWorld();

        //if the caster is not the tank class then we don't care and end the ability
        //we don't commit any cost nor cooldown
        if (Caster == null) {
            EndAbility();
            return;
        }

        //the index animation to play the attack
        attackIndex = DeterminatePreShotMontage();

        //the animation montage sequence
        BufferedImage[] montageSequence = Caster.getActorVisual().GetSpriteSequence(attackIndex);

        //commit the cooldown (set the cooldown to the length of the animation + 1 frame)
        //        CommitCooldownOnly((delay * (UMasterFunctionLibrary.CountValidArrayElements(montageSequence) + 1)) / 1000f);
        CommitCooldownOnly(5f);

        //play the attack montage (83 is default anim delay
        Caster.PlayAnimationMontage(montageSequence, montageSequence.length, delay, attackIndex);

        //We don't need to do anything else here, this ability will be notified back when the Caster animation has reached the Damage notify
    }

    /**
     * Get the attack index from the current direction
     * *
     *
     * @return the animation index for the current attack based the direction
     */
    private int DeterminatePreShotMontage() {

        return Caster.getMovementComponent().getLastXAxisDirection() == EMovement.LEFT
               ? Caster.ShootFaceLeftAnimationIndex
               : Caster.ShootFaceRightAnimationIndex;
    }

    /**
     * Make the AI aim
     *
     * @param payload the payload
     */
    private void DoUnfinishedJob(UGameplayAbilityPayload payload) {
        if (!(payload.Payload instanceof UCollisionHandler)) return;
        //get the new montage
        attackIndex = GetShootMontage((UCollisionHandler) payload.Payload);
        //the animation montage sequence
        BufferedImage[] montageSequence = Caster.getActorVisual().GetSpriteSequence(attackIndex);
        //play the shooting montage
        Caster.PlayAnimationMontage(montageSequence, montageSequence.length, delay, attackIndex);
    }

    /**
     * Called when the event has been received
     *
     * @param payload the payload
     */
    protected void FinishJob(UGameplayAbilityPayload payload) {
        if (!(payload.Payload instanceof UCollisionHandler)) {
            EndAbility();
            return;
        }

        float[] Offsets = new float[]{0, -25};

        UCollisionHandler Player = (UCollisionHandler) payload.Payload;

        float    CasterX           = Caster.getWorldPosition().X + Caster.getActorSize() * 0.2f;
        float    CasterY           = Caster.getWorldPosition().Y + Caster.getActorSize() * 0.8f + Offsets[UMasterFunctionLibrary.IClamp((int) (payload.Magnitude - 1), 0, Offsets.length - 1)];
        float    TargetX           = Player.getPosition().X + Player.getCollisionXOffset();
        float    TargetY           = Player.getPosition().Y + Player.getCollisionYOffset();
        FVector2 DirectionalVector = new FVector2(TargetX - CasterX, TargetY - CasterY);
        DirectionalVector.Normalize();
        world.SpawnActorOfClass(UProjectile.class, new Class[]{FVector2.class,
                                                               BufferedImage[].class,
                                                               FVector2.class,
                                                               AASBaseActor.class}, new Object[]{new FVector2(CasterX, CasterY),
                                                                                                 ProjectileImage,
                                                                                                 DirectionalVector,
                                                                                                 GetOwner()});
    }

    /**
     * Reload animation
     *
     * @param payload the payload
     */
    private void Reload(UGameplayAbilityPayload payload) {
        if (!(payload.Payload instanceof UCollisionHandler)) return;
        //get the new montage
        int Index = payload.Magnitude == Caster.RELOAD_START
                    ? GetShootMontage((UCollisionHandler) payload.Payload) == Caster.ShootBulletFaceRightAnimationIndex
                      ? Caster.ReloadFaceRightAnimationIndex
                      : Caster.ReloadFaceLeftAnimationIndex
                    : GetShootMontage((UCollisionHandler) payload.Payload) == Caster.ShootBulletFaceRightAnimationIndex
                      ? Caster.ReloadEndFaceRightAnimationIndex : Caster.ReloadEndFaceLeftAnimationIndex;

        //the animation montage sequence
        BufferedImage[] montageSequence = Caster.getActorVisual().GetSpriteSequence(Index);
        //play the shooting montage
        Caster.PlayAnimationMontage(montageSequence, montageSequence.length, delay, Index);
    }

    /**
     * get the shoot montage
     *
     * @return the shoot montage index
     */
    private int GetShootMontage(UCollisionHandler player) {
        float PlayerCenterX = player.getPosition().X + player.getCollisionSize() / 2f;
        float CasterCenterX = Caster.getWorldPosition().X + Caster.getActorSize() / 2f;
        if (PlayerCenterX > CasterCenterX) {
            return Caster.ShootBulletFaceRightAnimationIndex;
        } else {
            return Caster.ShootBulletFaceLeftAnimationIndex;
        }
    }
}
