/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.GameplayEffects.Utils;

import CoreSystems.AbilitySystem.Tags.FGameplayTag;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Data container for each gameplay effect
 */
public class UGameplayEffectData implements Serializable {
    /**
     * @see EGameplayEffectOperationType
     */
    private final EGameplayEffectDurationType DurationType;
    /**
     * The period is used on effects based on duration
     * Reapplies the effect to the target every X seconds
     * where X is the period just like a "poison" effects
     * which would hurt the target every 1 second.
     * <p>
     * A value of X less than 0 means no period
     */
    private final float                       Period;
    private final ArrayList<FGameplayTag>     GrantedTags;
    /**
     * If this effect is duration based how long does it last?
     */
    private       float                       Duration;

    /**
     * Do not allow default instantiating
     */
    private UGameplayEffectData() {
        DurationType = EGameplayEffectDurationType.INSTANT;
        Period       = 0;
        Duration     = 0;
        GrantedTags  = new ArrayList<>();
    }

    /**
     * Instantiate a new Gameplay Effect Data container
     *
     * @param durationType the duration type
     * @param period       the period of this effect
     * @param duration     the duration of this effect in case its duration based
     */
    public UGameplayEffectData(EGameplayEffectDurationType durationType,
                               float period,
                               float duration,
                               FGameplayTag... tags) {
        DurationType = durationType;
        Period       = period;
        Duration     = duration;
        GrantedTags  = new ArrayList<>(Arrays.asList(tags));
    }

    //getters
    public EGameplayEffectDurationType getDurationType() {
        return DurationType;
    }

    public float getPeriod() {
        return Period;
    }

    public float getDuration() {
        return Duration;
    }

    public void setDuration(float duration) {
        Duration = duration;
    }

    public ArrayList<FGameplayTag> getGrantedTags() {
        return GrantedTags;
    }
}
