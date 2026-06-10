/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.GameplayEffects.Utils;

import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreUtils.FTriplet;

/**
 * Data structure for output of CustomEffectExecutionCalculation
 * <p>
 * This class simply holds a Triplet of data
 * (Affected attribute, Operation of that attribute, The magnitude)
 */
public final class UOutputModifier {
    /**
     * Data structure for output of CustomEffectExecutionCalculation
     *
     * @see UCustomEffectExecutionCalculation
     */
    public final FTriplet<FScalableFloat, EGameplayEffectOperationType, Float> Data;

    public UOutputModifier(FTriplet<FScalableFloat, EGameplayEffectOperationType, Float> data) {
        if (data.SecondValue == EGameplayEffectOperationType.CUSTOM_EXECUTION_CALCULATION)
            throw new IllegalArgumentException("Cannot Set custom execution on a custom execution output");
        Data = data;
    }
}
