/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Global.CustomEffectExecutionCalculation;

import CoreSystems.AbilitySystem.GameplayEffects.Utils.EGameplayEffectOperationType;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.UCustomEffectExecutionCalculation;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.FTriplet;
import CoreUtils.UDataContainer;
import CoreUtils.UMasterFunctionLibrary;

/**
 * Custom damage calculation class
 */
public class UCEEC_Damage extends UCustomEffectExecutionCalculation {
    /**
     * Construct with context
     *
     * @param context the effect context
     */
    public UCEEC_Damage(UContextHandle context) {
        super(context);
    }

    @Override
    public void Execute() {

        // if the attribute sets are invalid we cannot proceed to the damage calculation
        if (getContext().TargetAttributeSet == null || getContext().OwnerAttributeSet == null) return;

        //capture all data needed to do the calculation
        FScalableFloat EnemyArmor          = getContext().TargetAttributeSet.GetAttribute(UDataContainer.ATTRIBUTE_Armor);
        FScalableFloat OwnerPower          = getContext().OwnerAttributeSet.GetAttribute(UDataContainer.ATTRIBUTE_Power);
        FScalableFloat OwnerCriticalRating = getContext().OwnerAttributeSet.GetAttribute(UDataContainer.ATTRIBUTE_CriticalRating);
        FScalableFloat OwnerCriticalDamage = getContext().OwnerAttributeSet.GetAttribute(UDataContainer.ATTRIBUTE_CriticalDamage);

        //Did we score a critical hit ?
        boolean IsCriticalHit = UMasterFunctionLibrary.RandInt(0, 100) < (OwnerCriticalRating.getCurrentValue() * 100);

        // 150% critical chance means that we have 100% chance of doing AT LEAST 1 critical hit and 50% chance to do a second one
        //How many times did we score the critical hit?
        int Accumulator = (int) (OwnerCriticalRating.getCurrentValue() * 100);

        //Current power
        float Power = OwnerPower.getCurrentValue();

        //Apply critical hit damage
        for (; Accumulator >= 100; Accumulator -= 100) {
            Power *= OwnerCriticalDamage.getCurrentValue();
        }

        //Apply critical damage on the remaining chances
        if (Accumulator > 0) {
            int Critical = UMasterFunctionLibrary.RandInt(0, 100);
            if (Accumulator > Critical) {
                Power *= OwnerCriticalDamage.getCurrentValue();
            }
        }

        //Damage with not critical hit
        float Damage = Power * (100 / (100 + EnemyArmor.getCurrentValue()));
        //        if (Damage > getContext().TargetAttributeSet.GetAttribute(UDataContainer.ATTRIBUTE_Health).getCurrentValue()) {
        //
        //        }

        //Output the damage calculated to the effect
        SetModifierOutput(new FTriplet<>(new FScalableFloat(0, UDataContainer.ATTRIBUTE_Health), EGameplayEffectOperationType.ADD, -Damage));
    }
}
