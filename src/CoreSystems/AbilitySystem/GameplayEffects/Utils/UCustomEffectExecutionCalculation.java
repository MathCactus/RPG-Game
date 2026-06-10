/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.GameplayEffects.Utils;

import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.FTriplet;

/**
 * This class is used to calculate custom magnitudes for attributes
 * It can be used to calculate damage for example as it is always the same formula
 * <p>
 * CEEC - Custom Effect Execution Calculation
 */
public abstract class UCustomEffectExecutionCalculation {
    /**
     * The effect context
     */
    private final UContextHandle  Context;
    /**
     * The data to output
     */
    private       UOutputModifier OutputData = null;

    /**
     * Default constructor
     */
    private UCustomEffectExecutionCalculation() {
        Context = null;
    }

    /**
     * Construct with context
     *
     * @param context the effect context
     */
    public UCustomEffectExecutionCalculation(UContextHandle context) {
        Context = context;
    }

    /**
     * Perform custom calculations here
     */
    public abstract void Execute();

    public UOutputModifier getOutputData() {
        return OutputData;
    }

    public UContextHandle getContext() {
        return Context;
    }

    /**
     * Output the calculation result
     *
     * @param Data the data to output (attribute,OP_Type,Magnitude)
     *
     * @see UOutputModifier
     */
    public final void SetModifierOutput(FTriplet<FScalableFloat, EGameplayEffectOperationType, Float> Data) {
        OutputData = new UOutputModifier(Data);
    }
}
