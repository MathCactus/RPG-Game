/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.Utils;

import CoreUtils.UDataContainer;

import java.io.Serializable;

/**
 * A flexible float used on the Ability System, Mostly to represent attributes.
 * It contains a base value and a current value,
 * <p>
 * The Base Value:
 * The base value is the permanently changed value of this float.
 * <p>
 * The CurrentValue:
 * The Current Value is the Current Value of this float (BaseValue + Bonuses)
 * <p>
 * Example:
 * <p>
 * Consider the attribute "Walk Speed" which default value is 150.
 * at this state BaseValue=150 and CurrentValue=150.
 * Consider the fallowing Effect "Speed" that grants a bonus of 50 speed for 5 seconds
 * <p>
 * During the 5 seconds BaseValue=150 and CurrentValue=200.
 * <p>
 * Once the effect has expired the CurrentValue will rollback to 150
 * <p>
 * INSTANT Effects:
 * <p>
 * Instant Effects manipulate directly the BaseValue of this float
 * <p>
 * DURATION or INFINITE Effects:
 * <p>
 * These effects manipulate the CurrentValue of this float
 *
 * @see CoreSystems.AbilitySystem.AttributeSet.UMasterAttributeSet
 * @see CoreSystems.AbilitySystem.Component.UAbilitySystemComponent
 */
public final class FScalableFloat implements Serializable {
    /**
     * void name
     */
    public static final String NAME_NONE = UDataContainer.NAME_NONE;
    /**
     * The name of this float
     */
    private             String Name;
    /**
     * This float's base value
     */
    private             float  BaseValue;
    /**
     * this floats current value
     */
    private             float  CurrentValue;

    /**
     * Default constructor
     */
    private FScalableFloat() {

    }

    /**
     * Construct with a base value and a name
     *
     * @param baseValue the base float value
     * @param Name      this float's name
     */
    public FScalableFloat(float baseValue,
                          String Name) {
        BaseValue    = baseValue;
        CurrentValue = baseValue;
        this.Name    = Name;
    }

    /**
     * Make a new float from another float
     *
     * @param Other the other float
     */
    public FScalableFloat(FScalableFloat Other) {
        if (Other != null) {
            BaseValue    = Other.getBaseValue();
            CurrentValue = Other.getCurrentValue();
            this.Name    = Other.getName();
        } else {
            BaseValue    = 0;
            CurrentValue = 0;
            this.Name    = NAME_NONE;
        }
    }

    public float getBaseValue() {
        return BaseValue;
    }

    public void setBaseValue(float baseValue) {
        BaseValue = baseValue;
    }

    public float getCurrentValue() {
        return CurrentValue;
    }

    public String getName() {
        return Name;
    }

    public void setCurrentValue(float currentValue) {
        CurrentValue = currentValue;
    }

    /**
     * Check if this float instance is valid
     *
     * @return true is valid
     */
    public boolean IsValid() {
        return !getName().equals(NAME_NONE);
    }

    public float getBonus() {
        return CurrentValue - BaseValue;
    }

    public void AddBonus(float newValue) {
        CurrentValue += newValue;
    }

    public void MultiplyBonus(float Factor) {
        CurrentValue *= Factor;
    }

    public void DivideBonus(float Factor) {
        CurrentValue /= Factor;
    }

    public void AddPermanent(float newValue) {
        BaseValue += newValue;
        CurrentValue += newValue;
    }

    public void MultiplyPermanent(float Factor) {
        BaseValue *= Factor;
        CurrentValue *= Factor;
    }

    public void DividePermanent(float Factor) {
        BaseValue /= Factor;
        CurrentValue /= Factor;
    }

    @Override
    public String toString() {
        return "FScalableFloat{" + "Name='" + Name + '\'' + ", BaseValue=" + BaseValue + ", CurrentValue=" + CurrentValue + '}';
    }
}
