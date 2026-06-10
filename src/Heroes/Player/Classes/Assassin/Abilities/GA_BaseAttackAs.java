/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Player.Classes.Assassin.Abilities;

import CoreSystems.AbilitySystem.Ability.UGameplayAbility;
import CoreSystems.AbilitySystem.Ability.Utils.EGameplayAbilityExecutionPolicy;
import CoreSystems.AbilitySystem.Ability.Utils.UGameplayAbilityPayload;
import CoreSystems.AbilitySystem.BaseActor.AASBaseActor;
import CoreSystems.AbilitySystem.Component.UAbilitySystemComponent;
import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.FTriplet;
import CoreUtils.FVector2;
import CoreUtils.UDataContainer;
import CoreUtils.UMasterFunctionLibrary;
import GameBase.Core.GameModes.ADungeonOrLevelInstance;
import GameBase.Core.GameModes.AGameInstance;
import GraFX.PlayerUI.UserDefinedUI.UPlayerGameUIClass;
import Heroes.Global.Shared.Abilities.Utils.UHitReactionPayload;
import Heroes.Player.Classes.Assassin.AssassinClass.AssassinClass;
import Heroes.Player.Classes.Assassin.Effects.GE_atkbuff;
import Heroes.Player.Classes.Assassin.Effects.GE_heal;
import Heroes.Player.Classes.Tank.Effects.Abilities.GE_BaseAttackCooldown;
import Heroes.Player.Classes.Tank.Effects.Abilities.GE_BaseAttackDamage;
import InputHandler.InputMouseHandler;
import PhysiX.EMovement;
import PhysiX.UCollisionHandler;
import PhysiX.UMovementComponent;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.TreeMap;

/**
 * Example of ability (base attack)
 * <p>
 * Goal of this ability:
 * Make the owner play an attack animation
 * Gather all enemies withing the attack range and damage them
 * Damage Calculation is based on target proximity
 * The nearest target to the owner receives 100% of the damage, the others will receive a small cleave damage percentage
 * <p>
 * We know that this ability is class specific therefore we can attempt to store the caster
 */
public class GA_BaseAttackAs extends UGameplayAbility {
    /**
     * Animation delay in ms per frame
     */
    private final int               delay          = 83;
    /**
     * Ths is the cleave damage
     * <p>
     * 20% of base dmg by default
     */
    private final float             CleaveDamage   = 0.2f;
    //Cleave damage
    /**
     * Combo counter
     */
    private final int               MaxComboIndex  = 3;
    /**
     * Knock back in X axis
     */
    private final float             AttackImpulseX = 100f;
    /**
     * Knock back in Y axis
     */
    private final float             AttackImpulseY = 100f;
    /**
     * The caster reference
     */
    private       AssassinClass     Caster         = null;
    /**
     * Combo counter
     */
    private       int               ComboIndex     = 0;
    /**
     * The attack hit box
     */
    private       UCollisionHandler AttackRange    = null;

    /**
     * Initialize the ability with a context
     *
     * @param context The ability Context
     */
    public GA_BaseAttackAs(UContextHandle context) {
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
        if (Caster != null) Caster.GetAbilitySystemComponent().RemoveGameplayEffect(GE_atkbuff.class);
    }

    @Override
    protected FTriplet<EGameplayAbilityExecutionPolicy, FGameplayTag, Boolean> AbilityExecutionPolicy() {
        return new FTriplet<>(EGameplayAbilityExecutionPolicy.EXEC_TRIGGERED_ON_EVENT, new FGameplayTag("Damage"), true);
    }

    //This event is triggered when the damage notify has been reached
    @Override
    protected void OnAbilityBegin(UGameplayAbilityPayload Payload) {
        FinishJob();
    }

    //this event is triggered upon ability Execution AKA Attack input
    @Override
    protected void OnAbilityBegin() {
        //Get the ability caster
        Caster = (AssassinClass) GetOwner();

        if (!(AGameInstance.GetWorld() instanceof ADungeonOrLevelInstance)) {
            EndAbility();
            return;
        }
        //World instance
        ADungeonOrLevelInstance World = (ADungeonOrLevelInstance) AGameInstance.GetWorld();

        //if the caster is not the tank class then we don't care and end the ability
        //we don't commit any cost nor cooldown
        if (Caster == null) {
            EndAbility();
            return;
        }

        //the index animation to play the attack
        int AttackIndex = DeterminateCombo(ComboIndex, true);

        //increment the combo counter
        ComboIndex++;
        if (ComboIndex >= MaxComboIndex) {
            Caster.GetAbilitySystemComponent().ApplyGameplayEffectToSelf(GE_atkbuff.class);
            ComboIndex = 0;
        }

        //the animation montage sequence
        BufferedImage[] montageSequence = Caster.getActorVisual().GetSpriteSequence(AttackIndex);

        //commit the cooldown (set the cooldown to the length of the animation + 1 frame)
        CommitCooldownOnly((delay * (UMasterFunctionLibrary.CountValidArrayElements(montageSequence) + 1)) / 1000f,
                           Caster.getUIReference() == null
                           ? null
                           : ((UPlayerGameUIClass) Caster.getUIReference()).getBasicAttack());

        //play the attack montage (83 is default anim delay
        Caster.PlayAnimationMontage(montageSequence, montageSequence.length, delay, AttackIndex);

        //We don't need to do anything else here, this ability will be notified back when the Caster animation has reached the Damage notify
    }

    //from here to the bottom all the functions made are custom events made for this specific ability
    //all the ability logic is defined above this point

    /**
     * Get the combo index from the current direction
     *
     * @param CurrentComboCounter the current combo counter
     *
     * @return the animation index for the current attack based on the counter and the direction
     */
    private int DeterminateCombo(int CurrentComboCounter,
                                 boolean UseMousePosition) {
        UMovementComponent MovementComponent = Caster.getMovementComponent();
        int                AttackIndex       = 0;
        if (!UseMousePosition) {
            if (MovementComponent.isGoingRight()) {
                AttackIndex = GetComboMontageIndex(CurrentComboCounter);
            } else if (MovementComponent.isGoingLeft()) {
                AttackIndex = GetComboMontageIndex(CurrentComboCounter) + 1;
            } else {
                AttackIndex = MovementComponent.getLastXAxisDirection() == EMovement.LEFT
                              ? GetComboMontageIndex(CurrentComboCounter) + 1
                              : GetComboMontageIndex(CurrentComboCounter);
            }
        } else {
            boolean IsLeft = Caster.getWorldPosition().GetScreenPosition().X + (Caster.getActorSize() / 2f) > InputMouseHandler.x;
            AttackIndex = IsLeft
                          ? GetComboMontageIndex(CurrentComboCounter) + 1
                          : GetComboMontageIndex(CurrentComboCounter);
        }

        return AttackIndex;
    }

    /**
     * Get combo from tank class
     *
     * @param comboIndex the index of the attack combo
     *
     * @return the index of the montage to play
     */
    private int GetComboMontageIndex(int comboIndex) {
        return switch (comboIndex) {
            case 0 -> Caster.Attack01MontageIndexFaceRight;
            case 1 -> Caster.Attack02MontageIndexFaceRight;
            case 2 -> Caster.Attack03MontageIndexFaceRight;
            case 3 -> Caster.Attack04MontageIndexFaceRight;
            default -> 0;
        };
    }

    /**
     * Called when the event has been received
     */
    protected void FinishJob() {
        //make the hit box at the good position
        AttackRange = MakeHitBox();

        //list of hit enemies
        ArrayList<AASBaseActor> EnemiesHit = PerformGroundTrace(AttackRange, null, true);

        //Map of enemies sorted from the nearest to the furthest
        TreeMap<Float, AASBaseActor> EnemiesSorted = SortEnemies(EnemiesHit);
        //counter for enemies

        //for each enemy
        for (AASBaseActor Enemy : EnemiesSorted.values()) {
            //set the effect magnitude the the BasicAttackDamage tag
            //we may change this later to a custom calculation class but lets stick to this temporary method
            Caster.GetAbilitySystemComponent().ApplyGameplayEffectToTarget(Enemy, null, GE_BaseAttackDamage.class);

            Caster.GetAbilitySystemComponent().ApplyGameplayEffectToSelf(GE_heal.class);

            //            Enemy.getMovementComponent().ApplyRootMotion();

            //trigger the enemy hit reaction
            UAbilitySystemComponent.SendGameplayEventToActor(Enemy, new FGameplayTag(UDataContainer.GA_HIT_REACTION), new UGameplayAbilityPayload(0, new FGameplayTag(UDataContainer.GA_HIT_REACTION), new UHitReactionPayload(Caster.GetForwardVector(), Caster.getWorldPosition(), new FVector2(AttackImpulseX, AttackImpulseY), Caster.getActorSize())));
        }

        //end the ability
        EndAbility();
    }

    /**
     * Make the hit box bounds
     */
    private UCollisionHandler MakeHitBox() {

        //box size
        float CollisionWidth  = 100f;
        float CollisionHeight = 100f;

        float Radius = 50f;

        //caster position
        FVector2 CharacterScreenPosition = Caster.getWorldPosition().GetScreenPosition();

        //mouse position
        float x = (InputMouseHandler.x - CollisionWidth / 2);
        float y = (InputMouseHandler.y - CollisionHeight / 2);

        //clamp the max range of the box
        FVector2 Clamp = new FVector2(UMasterFunctionLibrary.FClamp(x, CharacterScreenPosition.X - Radius, CharacterScreenPosition.X + Caster.getActorSize() + (Radius - CollisionWidth)), UMasterFunctionLibrary.FClamp(y, CharacterScreenPosition.Y - Radius, CharacterScreenPosition.Y + Caster.getActorSize() + (Radius - CollisionHeight)));

        return new UCollisionHandler(FVector2.getWorldProjection(Clamp), CollisionWidth, CollisionHeight);
    }

    //at this point we already know that the Caster is not null so no need to recheck

    /**
     * Sort the enemies
     *
     * @param enemies the list of enemies
     *
     * @return the list of sorted enemies by distance
     */
    private TreeMap<Float, AASBaseActor> SortEnemies(ArrayList<AASBaseActor> enemies) {

        TreeMap<Float, AASBaseActor> Sorted        = new TreeMap<>();
        FVector2                     OwnerPosition = new FVector2(Caster.getWorldPosition().X + (float) Caster.getActorSize() / 2, Caster.getWorldPosition().Y + (float) Caster.getActorSize() / 2);

        for (AASBaseActor Enemy : enemies) {
            FVector2 EnemyPosition = new FVector2(Enemy.getWorldPosition().X + (float) Caster.getActorSize() / 2, Enemy.getWorldPosition().Y + (float) Caster.getActorSize() / 2);
            Sorted.put(UMasterFunctionLibrary.DistanceTo(OwnerPosition, EnemyPosition), Enemy);
        }

        return Sorted;
    }
}
