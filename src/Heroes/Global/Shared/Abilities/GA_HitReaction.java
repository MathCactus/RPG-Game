/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Global.Shared.Abilities;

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
import Heroes.Global.Shared.Abilities.Utils.UHitReactionPayload;

import java.awt.image.BufferedImage;
import java.util.ArrayList;

/**
 * Gameplay ability triggered by event payload
 * <p>
 * This GA causes entities to be staggered and be pushed away if moving when the event was triggered
 */
public class GA_HitReaction extends UGameplayAbility {
    /**
     * Hit Directions
     */
    private static final int                 Front              = 1;
    private static final int                 Right              = 2;
    private static final int                 Back               = 3;
    private static final int                 Left               = 4;
    private final        int                 Delay              = 83;
    private              UHitReactionPayload HitReactionPayload = null;
    private              AASBaseActor        Owner              = null;

    /**
     * Initialize the ability with a context
     *
     * @param context The ability Context
     */
    public GA_HitReaction(UContextHandle context) {
        super(context);
    }

    @Override
    protected Class<? extends UGameplayEffect> MakeCooldown() {
        return null;
    }

    @Override
    protected Class<? extends UGameplayEffect> MakeCostEffect() {
        return null;
    }

    @Override
    protected ArrayList<FGameplayTag> CancelAbilitiesWithTag() {
        return new ArrayList<>() {
            {
                add(new FGameplayTag(UDataContainer.GA_BaseAttack));
            }
        };
    }

    @Override
    protected void OnAbilityEnd() {

    }

    @Override
    protected FTriplet<EGameplayAbilityExecutionPolicy, FGameplayTag, Boolean> AbilityExecutionPolicy() {
        return new FTriplet<>(EGameplayAbilityExecutionPolicy.EXEC_TRIGGERED_ON_EVENT, new FGameplayTag(UDataContainer.GA_HIT_REACTION), false);
    }

    @Override
    protected void OnAbilityBegin(UGameplayAbilityPayload Payload) {

        if (!(GetOwner() instanceof AASBaseActor)) EndAbility();

        Owner = (AASBaseActor) GetOwner();

        //check if the received payload contains the UHitReactionPayload within it
        if (Payload.Payload instanceof UHitReactionPayload) {
            HitReactionPayload = (UHitReactionPayload) Payload.Payload;
        } else {
            EndAbility();
        }

        //determinate which sequence index to play
        int SequencePlaying = DeterminateSequenceToPlay();

        //get the sequence
        BufferedImage[] sequence = Owner.getActorVisual().GetSpriteSequence(SequencePlaying);

        //play the montage
        Owner.PlayAnimationMontage(sequence, sequence.length, Delay, SequencePlaying);

        //calculate the impulse knock back vector
        FVector2 Impulse = CalculateImpulseVector();

        //Apply the root motion
        Owner.getMovementComponent().ApplyRootMotion((UMasterFunctionLibrary.CountValidArrayElements(sequence) * Delay) / 1000f, Impulse.X * HitReactionPayload.ImpulseMagnitude.X, Impulse.Y * HitReactionPayload.ImpulseMagnitude.Y);
        EndAbility();
    }

    /**
     * Determinate which direction the hit should be played
     *
     * @return the animation index to play
     */
    private int DeterminateSequenceToPlay() {
        float SourceX = HitReactionPayload.SourcePosition.X + ((float) HitReactionPayload.SourceActorSize / 2);
        float SourceY = HitReactionPayload.SourcePosition.X + ((float) HitReactionPayload.SourceActorSize / 2);
        float TargetX = Owner.getWorldPosition().X + ((float) Owner.getActorSize() / 2);
        float TargetY = Owner.getWorldPosition().X + ((float) Owner.getActorSize() / 2);

        if (SourceX < TargetX) return Owner.getHitLeftAnimIndex();
        else return Owner.getHitRightAnimIndex();
    }

    /**
     * Calculate the impulse vector direction
     *
     * @return the impulse vector
     */
    private FVector2 CalculateImpulseVector() {
        FVector2 ForwardVector = Owner.GetForwardVector();
        return new FVector2(-ForwardVector.X, -ForwardVector.Y);
    }

    /**
     * Returns from where the Damaged Actor has been attacked from
     * <p>
     * 0-> invalid actors
     * 1-> Front
     * 2-> Right
     * 3-> Back
     * 4-> Left
     *
     * @return the hit direction
     */
    private int CalculateHitDirection() {

        if (GetOwner() == null || HitReactionPayload.AttackerForwardVector == null) return 0;

        double ForwardVectorComparison = FVector2.DotProduct(Owner.GetForwardVector(), HitReactionPayload.AttackerForwardVector);
        double RightVectorComparison   = FVector2.DotProduct(Owner.GetRightVector(), HitReactionPayload.AttackerForwardVector);

        if (Math.abs(ForwardVectorComparison) > Math.abs(RightVectorComparison)) {
            if (ForwardVectorComparison > 0) {    // Back
                return Back;
            } else {    // Front
                return Front;
            }
        } else {    // Right/Left
            if (RightVectorComparison > 0) {    // Left
                return Left;
            } else {    // Right
                return Right;
            }
        }
    }
}
