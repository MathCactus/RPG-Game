/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Global.CustomEffectExecutionCalculation;

import CoreSystems.AbilitySystem.GameplayEffects.Utils.EGameplayEffectOperationType;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.UCustomEffectExecutionCalculation;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.USetByCallerMagnitudeSpec;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.FTriplet;
import CoreUtils.UDataContainer;
import Heroes.Player.Base.Shared.Effects.GE_Bounty;
import Heroes.Player.Base.Shared.Effects.GE_Increment_Level;
import Heroes.Player.Base.Shared.Effects.GE_RaiseXP;

/**
 * Custom calculation class for XP gain
 */
public class UCEEC_XP_Gain extends UCustomEffectExecutionCalculation {
    /**
     * Construct with context
     *
     * @param context the effect context
     */
    public UCEEC_XP_Gain(UContextHandle context) {
        super(context);
    }

    @Override
    public void Execute() {
        //Do nothing if the effect has invalid data
        if (getContext().TargetAttributeSet == null || getContext().OwnerAttributeSet == null || getContext().TargetOwner == null || getContext().TargetOwner.GetAbilitySystemComponent() == null)
            return;

        int baseXP = 20;

        float PlayerXP    = getContext().TargetAttributeSet.GetAttribute(UDataContainer.ATTRIBUTE_XP).getCurrentValue();
        float PlayerXPMax = getContext().TargetAttributeSet.GetAttribute(UDataContainer.ATTRIBUTE_XP_Max).getCurrentValue();
        float EnemyLevel  = getContext().OwnerAttributeSet.GetAttribute(UDataContainer.ATTRIBUTE_Level).getCurrentValue();

        float FinalXP = baseXP + ((EnemyLevel / 10) * baseXP);

        if ((FinalXP + PlayerXP) > PlayerXPMax) {
            getContext().TargetOwner.GetAbilitySystemComponent().ApplyGameplayEffectToSelf(GE_Increment_Level.class, new USetByCallerMagnitudeSpec(
                    new FTriplet<>(EGameplayEffectOperationType.ADD, new FGameplayTag(UDataContainer.ATTRIBUTE_Level), (FinalXP + PlayerXP) / PlayerXPMax)
            ));
            getContext().TargetOwner.GetAbilitySystemComponent().ApplyGameplayEffectToSelf(GE_RaiseXP.class);
            SetModifierOutput(new FTriplet<>(new FScalableFloat(0, UDataContainer.ATTRIBUTE_XP), EGameplayEffectOperationType.OVERRIDE, 0f));
        } else {
            getContext().TargetOwner.GetAbilitySystemComponent().ApplyGameplayEffectToSelf(GE_Bounty.class);
            SetModifierOutput(new FTriplet<>(new FScalableFloat(0, UDataContainer.ATTRIBUTE_XP), EGameplayEffectOperationType.ADD, FinalXP));
        }
    }
}
