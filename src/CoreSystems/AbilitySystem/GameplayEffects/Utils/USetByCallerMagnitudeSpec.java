/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.GameplayEffects.Utils;

import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreUtils.FTriplet;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Handles changes within gameplay effects and dynamically change an effect's
 * modifier magnitude {@link UGameplayEffectModifier}.
 */
public final class USetByCallerMagnitudeSpec implements Serializable {
    /**
     * Represents the new modifications
     * the tag will represent the modifier to target and the
     * float is the new magnitude of that modifier
     */
    private final ArrayList<FTriplet<EGameplayEffectOperationType, FGameplayTag, Float>> Data = new ArrayList<>();

    public USetByCallerMagnitudeSpec() {

    }

    @SafeVarargs
    public USetByCallerMagnitudeSpec(FTriplet<EGameplayEffectOperationType, FGameplayTag, Float>... InboundData) {
        AddAll(InboundData);
    }

    /**
     * Add all the SetByCaller at once
     *
     * @param InboundData the list of all data
     */
    @SafeVarargs
    public final void AddAll(FTriplet<EGameplayEffectOperationType, FGameplayTag, Float>... InboundData) {
        Data.addAll(Arrays.asList(InboundData));
    }

    /**
     * Add a single SetByCaller
     *
     * @param InboundData the new data
     */
    public void AddSingle(FTriplet<EGameplayEffectOperationType, FGameplayTag, Float> InboundData) {
        Data.add(InboundData);
    }

    /**
     * Returns a copy this GameplayData
     *
     * @return the data stored
     */
    public ArrayList<FTriplet<EGameplayEffectOperationType, FGameplayTag, Float>> getDataCopy() {
        return new ArrayList<>(Data);
    }

    /**
     * Returns a copy this GameplayData
     *
     * @return the data stored
     */
    public ArrayList<FTriplet<EGameplayEffectOperationType, FGameplayTag, Float>> getDataReference() {
        return Data;
    }
}
