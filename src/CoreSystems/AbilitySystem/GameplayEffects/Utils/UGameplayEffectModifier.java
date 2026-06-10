/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.GameplayEffects.Utils;

import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreUtils.FQuadruplet;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * This class contains data about the affected attributes on the target, Such as:
 * which operation are we performing ? (addition/multiplication/...)
 * which attribute are we targeting?
 * For how much are we Striking?
 */
public class UGameplayEffectModifier implements Serializable {
    /**
     * A tag that represents this modifier
     */
    private final FGameplayTag                                       Tag;
    /**
     * The attribute we're targeting
     */
    private final FScalableFloat                                     AffectedAttribute;
    /**
     * The list of immunity tags, if the target contains any of these tags this modifier will not be applied
     */
    private final ArrayList<FGameplayTag>                            TargetImmuneTags;
    /**
     * The Data to capture from the source Actor
     * <p>
     * This quadruplet is of the form (a,b,c,d) where abc are coefficients and d is the attribute to capture
     */
    private final FQuadruplet<Float, Float, Float, FScalableFloat>   AttributeBasedData;
    /**
     * tells if the attribute to capture should be captured from the source, if this is false it will be captured from the target
     */
    private final boolean                                            CaptureFromSource;
    /**
     * The custom effect execution calculation class
     */
    private final Class<? extends UCustomEffectExecutionCalculation> ExecutionCalculationClass;
    /**
     * @see EGameplayEffectOperationType
     */
    private       EGameplayEffectOperationType                       OperationType;
    /**
     * The magnitude we're applying in the target's attribute
     */
    private       float                                              ModifierMagnitude;
    /**
     * Stores how much we've applied to the target's attribute so we can restore it later in case our Gameplay Effect is duration based
     */
    private       float                                              AppliedMagnitude = 0;

    /**
     * Default constructor
     */
    private UGameplayEffectModifier() {
        ModifierMagnitude         = 0;
        OperationType             = EGameplayEffectOperationType.ADD;
        TargetImmuneTags          = null;
        AffectedAttribute         = null;
        AttributeBasedData        = null;
        CaptureFromSource         = true;
        Tag                       = new FGameplayTag();
        ExecutionCalculationClass = null;
    }

    /**
     * Constructor
     *
     * @param operationType      the operation we're performing
     * @param modifierMagnitude  the amount we're applying
     * @param affectedAttribute  the attribute we're targeting
     * @param targetImmuneTags   the immunity tags
     * @param attributeBasedData the attribute to capture (Coefficient,PreMultiplyAdditiveValue, PostMultiplyAdditive, [captured attribute])
     * @param tag                the tag that represents this modifier
     */
    public UGameplayEffectModifier(EGameplayEffectOperationType operationType,
                                   float modifierMagnitude,
                                   FScalableFloat affectedAttribute,
                                   ArrayList<FGameplayTag> targetImmuneTags,
                                   FQuadruplet<Float, Float, Float, FScalableFloat> attributeBasedData,
                                   boolean captureFromSource,
                                   FGameplayTag tag) {

        OperationType             = operationType;
        ModifierMagnitude         = modifierMagnitude;
        AffectedAttribute         = affectedAttribute;
        TargetImmuneTags          = targetImmuneTags;
        AttributeBasedData        = attributeBasedData;
        CaptureFromSource         = captureFromSource;
        Tag                       = tag == null ? new FGameplayTag() : tag;
        ExecutionCalculationClass = null;
    }

    /**
     * Constructor
     *
     * @param operationType             the operation we're performing
     * @param executionCalculationClass The class that calculates the custom execution magnitude
     * @param tag                       the tag that represents this modifier
     */
    public UGameplayEffectModifier(EGameplayEffectOperationType operationType,
                                   Class<? extends UCustomEffectExecutionCalculation> executionCalculationClass,
                                   FGameplayTag tag) {

        OperationType             = operationType;
        ModifierMagnitude         = 0f;
        AffectedAttribute         = null;
        TargetImmuneTags          = null;
        AttributeBasedData        = null;
        CaptureFromSource         = false;
        Tag                       = tag == null ? new FGameplayTag() : tag;
        ExecutionCalculationClass = executionCalculationClass;
    }

    /**
     * this constructor is used to make a copy of this object
     *
     * @param Other the object to duplicate
     */
    public UGameplayEffectModifier(UGameplayEffectModifier Other) {
        OperationType             = Other.OperationType;
        ModifierMagnitude         = Other.ModifierMagnitude;
        AffectedAttribute         = Other.AffectedAttribute;
        TargetImmuneTags          = Other.TargetImmuneTags;
        AttributeBasedData        = Other.AttributeBasedData;
        CaptureFromSource         = Other.CaptureFromSource;
        AppliedMagnitude          = Other.getAppliedMagnitude();
        Tag                       = Other.Tag == null ? new FGameplayTag() : Other.Tag;
        ExecutionCalculationClass = Other.getExecutionCalculationClass();
    }

    public float getAppliedMagnitude() {
        return AppliedMagnitude;
    }

    public Class<? extends UCustomEffectExecutionCalculation> getExecutionCalculationClass() {
        return ExecutionCalculationClass;
    }

    public FQuadruplet<Float, Float, Float, FScalableFloat> getAttributeBasedData() {
        return AttributeBasedData;
    }

    public boolean isCaptureFromSource() {
        return CaptureFromSource;
    }

    public EGameplayEffectOperationType getOperationType() {
        return OperationType;
    }

    public void setOperationType(EGameplayEffectOperationType operationType) {
        OperationType = operationType;
    }

    public float getModifierMagnitude() {
        return ModifierMagnitude;
    }

    public void setModifierMagnitude(float modifierMagnitude) {
        ModifierMagnitude = modifierMagnitude;
    }

    public ArrayList<FGameplayTag> getTargetImmuneTags() {
        return TargetImmuneTags;
    }

    public FScalableFloat getAffectedAttribute() {
        return AffectedAttribute;
    }

    public FGameplayTag getTag() {
        return Tag;
    }

    /**
     * Adds up to the stored application to be restored afterwards
     *
     * @param appliedMagnitude the new application amount
     */
    public void AddAppliedMagnitude(float appliedMagnitude) {
        AppliedMagnitude += appliedMagnitude;
    }

    @Override
    public String toString() {

        return "UGameplayEffectModifier{" + "\n\tTag=" + Tag + ",\n\t OperationType=" + OperationType + ",\n\t AffectedAttribute=" + AffectedAttribute + ",\n\t ModifierMagnitude=" + ModifierMagnitude + ",\n\t TargetImmuneTags=" + TargetImmuneTags + ",\n\t AppliedMagnitude=" + AppliedMagnitude + ",\n\t AttributeBasedData=" + AttributeBasedData + ",\n\t CaptureFromSource=" + CaptureFromSource + "\n}";
    }
}
