/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.GameplayEffects;

import Core.URPGPanel;
import CoreSystems.AbilitySystem.Ability.UGameplayAbility;
import CoreSystems.AbilitySystem.Component.UAbilitySystemComponent;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.*;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.FTriplet;
import CoreUtils.UDataContainer;
import CoreUtils.ULogger;
import org.apache.log4j.Logger;

import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;

/**
 * Gameplay Effect
 * <p>
 * This class is in charge of handling the modifications of attributes between ASCs
 * either through direct application or through a GA {@link UGameplayAbility}.
 * <p>
 * Subclasses of this class must have both constructors
 * <p>
 * GE - Gameplay Effect
 * GA - Gameplay Ability
 *
 * @see CoreSystems.AbilitySystem.AttributeSet.UMasterAttributeSet
 * @see UAbilitySystemComponent
 */
public abstract class UGameplayEffect implements Runnable, Serializable {
    /**
     * GE logger
     */
    private final static Logger                             log       = ULogger.getLogger(UGameplayEffect.class, "html");
    /**
     * The list of all modifiers of this effect
     */
    private final        ArrayList<UGameplayEffectModifier> Modifiers = new ArrayList<>();
    /**
     * Effect's context
     *
     * @see UContextHandle
     */
    private              UContextHandle                     Context;
    /**
     * This effects data
     *
     * @see UGameplayEffectData
     */
    private              UGameplayEffectData                Data      = null;
    /**
     * Tells if this gameplay Effects is done
     * Used on duration based effects
     */
    private              boolean                            IsDone    = false;
    /**
     * SetByCaller spec used to change modifiers values at run time
     */
    private              USetByCallerMagnitudeSpec          Spec      = null;

    /**
     * Default constructor
     */
    private UGameplayEffect() {
    }

    //We could use java reflection to know which object is calling one of the constructors
    //this way we could block any usage of gameplay effects outside the system

    /**
     * Instantiate GE with context
     *
     * @param context the GE context
     */
    public UGameplayEffect(UContextHandle context) {
        Context = context;
        Data    = MakeEffectData();
        MakeModifiers();
        SafetyCheck();
    }

    /**
     * Allow children to manipulate the GE data
     *
     * @return the new effect Data
     *
     * @see UGameplayEffectData
     */
    protected abstract UGameplayEffectData MakeEffectData();

    /**
     * Allow children to override this method and add modifiers here
     */
    protected abstract void MakeModifiers();

    /**
     * Safety Check of GE Data
     */
    private void SafetyCheck() {
        if (Data == null) {
            log.warn("Gameplay Effect Data was Invalid, falling back to defaults");
            Data = new UGameplayEffectData(EGameplayEffectDurationType.INSTANT, 0, 0);
        } else if (Data.getDurationType() == null) {
            log.warn("Gameplay Effect Duration Type was Invalid, falling back to defaults");
            Data = new UGameplayEffectData(EGameplayEffectDurationType.INSTANT, Data.getPeriod(), Data.getDuration());
        }
    }

    /**
     * Instantiate GE with context and user dynamic values
     *
     * @param context the GE context
     * @param spec    the GE SetByCaller Spec
     */
    public UGameplayEffect(UContextHandle context,
                           USetByCallerMagnitudeSpec spec) {
        Context = context;
        Data    = MakeEffectData();
        Spec    = spec;
        MakeModifiers();
        SafetyCheck();
    }

    /**
     * Dynamically adds a new modifier to this GE
     *
     * @param Modifier the new modifier
     *
     * @see UGameplayEffectModifier
     */
    public final void AddDynamicModifiers(UGameplayEffectModifier Modifier) {
        Modifiers.add(Modifier);
    }

    /**
     * Set this effect's duration at runtime
     *
     * @param duration the new duration
     */
    public void SetDuration(float duration) {
        Data.setDuration(duration);
    }

    /**
     * Remove temporary values from the applied effect
     */
    private void StopEffectExecution() {
        if (Data.getDurationType() == EGameplayEffectDurationType.DURATION) {
            if (Data.getPeriod() <= 0) {
                for (UGameplayEffectModifier modifier : Modifiers) {
                    RemoveModifier(modifier);
                    modifier.AddAppliedMagnitude(-modifier.getAppliedMagnitude());
                }
            }
            RemoveGrantedTags();
        }
    }

    /**
     * Get This Effect's Duration
     *
     * @return the duration
     */
    public UGameplayEffectData getDataCopy() {
        return new UGameplayEffectData(Data.getDurationType(), Data.getPeriod(), Data.getDuration());
    }

    /**
     * Get a copy of the modifiers
     *
     * @return a copy of the modifiers
     */
    public ArrayList<UGameplayEffectModifier> getModifiers() {
        ArrayList<UGameplayEffectModifier> Copy = new ArrayList<>();
        for (UGameplayEffectModifier mod : Modifiers) {
            Copy.add(new UGameplayEffectModifier(mod));
        }
        return Copy;
    }

    //Creates a Thread to run on duration based effects
    @Override
    public void run() {
        double StartTime = System.nanoTime();

        //Apply the effect Once
        for (UGameplayEffectModifier modifier : Modifiers) {
            DoInstantJob(modifier);
        }
        while (!IsDone) {
            if (!URPGPanel.isIsGamePaused()) {
                if (Data != null) {
                    /*
                     *this duration type is limitless therefore we only check if we should reapply this effect
                     *We could use this in a scenario where the player has an health regeneration effect
                     */
                    if (Data.getDurationType() == EGameplayEffectDurationType.INFINITE) {
                        //if we should apply this effect every X Seconds
                        if (Data.getPeriod() > 0) {
                            if (((System.nanoTime() - StartTime) / UDataContainer.BILLION) > Data.getPeriod()) {
                                for (UGameplayEffectModifier modifier : Modifiers) {
                                    DoInstantJob(modifier);
                                }
                                try {
                                    Thread.sleep((long) Data.getPeriod() * 1000);
                                } catch (InterruptedException e) {
                                    e.printStackTrace();
                                }
                            }
                        } else {
                            //we have applied our infinite effect, now we wait until its removed manually
                            break;
                        }
                        //we are duration based
                    } else {
                        //if we should apply this effect every X Seconds
                        if (Data.getPeriod() > 0 && ((System.nanoTime() - StartTime) / UDataContainer.BILLION) > Data.getPeriod()) {
                            for (UGameplayEffectModifier modifier : Modifiers) {
                                DoInstantJob(modifier);
                            }
                            try {
                                Thread.sleep((long) Data.getPeriod() * 1000);
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        }
                        //check if the effect time has expired
                        if (((System.nanoTime() - StartTime) / UDataContainer.BILLION) > Data.getDuration()) {
                            IsDone = true;
                        }
                    }
                } else {
                    IsDone = true;
                }
            }
        }
        //Since were duration based we want to remove all effects at the end of the execution
        StopEffectExecution();
    }

    /**
     * Change context
     *
     * @param context the new Context
     */
    public void setContext(UContextHandle context) {
        Context = context;
    }

    /**
     * Tells if this effect has finished
     *
     * @return true if the ability finished execution
     */
    public boolean isDone() {
        return IsDone;
    }

    /**
     * The function called to execute the effect
     */
    public final void ExecuteEffect() {
        IsDone = false;
        RunSetByCallerSetup();

        switch (Data.getDurationType()) {
            case INSTANT -> {
                log.debug("Instant Effect Triggered");
                for (UGameplayEffectModifier modifier : Modifiers) {
                    DoInstantJob(modifier);
                }
                IsDone = true;
            }
            case DURATION -> {
                log.debug("Duration Effect Triggered");
                DoDurationJob();
            }
            case INFINITE -> {
                log.debug("Infinite Effect Triggered");
                DoInfiniteJob();
            }
            default -> log.fatal("Invalid OperationType");
        }
    }

    /**
     * Check if target is immune
     *
     * @param modifier the modifier to check
     *
     * @return true if target is immune
     */
    private boolean IsTargetImmune(UGameplayEffectModifier modifier) {

        UAbilitySystemComponent TargetASC = Context.TargetOwner.GetAbilitySystemComponent();
        if (TargetASC != null) {
            return TargetASC.HasAnyTag(modifier.getTargetImmuneTags());
        }
        return false;
    }

    /**
     * Performs job of instant effects
     *
     * @param modifier the modifier to process
     */
    private void DoInstantJob(UGameplayEffectModifier modifier) {
        if (Check(modifier)) {
            if (!IsTargetImmune(modifier)) {
                if (DoesAttributeExist(modifier)) {
                    UAbilitySystemComponent TargetASC = Context.TargetOwner.GetAbilitySystemComponent();
                    UAbilitySystemComponent OwnerASC  = Context.Owner.GetAbilitySystemComponent();

                    //only apply the tags on duration based, it would be useless applying a tag during a frame
                    if (Data.getDurationType() != EGameplayEffectDurationType.INSTANT) OwnerASC.AddAllTags(Data.getGrantedTags());

                    switch (modifier.getOperationType()) {
                        case SET_BY_CALLER -> {
                            log.fatal("Attempt to SetValueByCaller but it was actually never set");
                            throw new IllegalArgumentException(String.format("The effect %s contains a SetByCallerMagnitude at %s but it was never actually set", getClass().getName(), modifier));
                        }
                        case ADD -> {
                            FScalableFloat AffectedAttribute = Context.TargetAttributeSet.GetAttribute(modifier.getAffectedAttribute().getName());

                            modifier.AddAppliedMagnitude(modifier.getModifierMagnitude());

                            if (Data.getDurationType() == EGameplayEffectDurationType.INSTANT) {
                                AffectedAttribute.AddPermanent(modifier.getModifierMagnitude());
                            } else {
                                AffectedAttribute.AddBonus(modifier.getModifierMagnitude());
                            }

                            Context.TargetAttributeSet.ChangeAttribute(AffectedAttribute);
                        }
                        case DIVIDE -> {
                            FScalableFloat AffectedAttribute = Context.TargetAttributeSet.GetAttribute(modifier.getAffectedAttribute().getName());
                            float          AppliedMagnitude  = (-1) * (AffectedAttribute.getCurrentValue() - AffectedAttribute.getBaseValue() / modifier.getModifierMagnitude());

                            modifier.AddAppliedMagnitude(AppliedMagnitude);

                            if (Data.getDurationType() == EGameplayEffectDurationType.INSTANT) {
                                AffectedAttribute.DividePermanent(modifier.getModifierMagnitude());
                            } else {
                                AffectedAttribute.DivideBonus(modifier.getModifierMagnitude());
                            }
                            //                            AffectedAttribute.setCurrentValue(AppliedMagnitude);
                            Context.TargetAttributeSet.ChangeAttribute(AffectedAttribute);
                        }
                        case MULTIPLY -> {
                            FScalableFloat AffectedAttribute = Context.TargetAttributeSet.GetAttribute(modifier.getAffectedAttribute().getName());
                            float          AppliedMagnitude  = AffectedAttribute.getCurrentValue() * (modifier.getModifierMagnitude() - 1);

                            modifier.AddAppliedMagnitude(AppliedMagnitude);
                            if (Data.getDurationType() == EGameplayEffectDurationType.INSTANT) {
                                AffectedAttribute.MultiplyPermanent(modifier.getModifierMagnitude());
                            } else {
                                AffectedAttribute.MultiplyBonus(modifier.getModifierMagnitude());
                            }
                            //                            AffectedAttribute.setCurrentValue(AppliedMagnitude);
                            Context.TargetAttributeSet.ChangeAttribute(AffectedAttribute);
                        }
                        case OVERRIDE -> {
                            FScalableFloat AffectedAttribute = Context.TargetAttributeSet.GetAttribute(modifier.getAffectedAttribute().getName());

                            modifier.AddAppliedMagnitude(modifier.getModifierMagnitude());
                            AffectedAttribute.setBaseValue(modifier.getModifierMagnitude());
                            AffectedAttribute.setCurrentValue(modifier.getModifierMagnitude());
                            Context.TargetAttributeSet.ChangeAttribute(AffectedAttribute);
                        }
                        case ATTRIBUTE_BASED -> {
                            if (modifier.getAttributeBasedData() != null) {
                                FScalableFloat AffectedAttribute = Context.TargetAttributeSet.GetAttribute(modifier.getAffectedAttribute().getName());

                                /*
                                 * Here we use a special formula
                                 *
                                 * (Coefficient * (PreMultiplyAdditiveValue + [Evaluated Magnitude of captured attribute]) + PostMultiplyAdditive )
                                 */
                                float          Coefficient              = modifier.getAttributeBasedData().FirstValue;
                                float          PreMultiplyAdditiveValue = modifier.getAttributeBasedData().SecondValue;
                                float          PostMultiplyAdditive     = modifier.getAttributeBasedData().ThirdValue;
                                FScalableFloat AttributeToCapture       = modifier.getAttributeBasedData().FourthValue;

                                if (modifier.isCaptureFromSource()) {
                                    if (Context.OwnerAttributeSet.GetAttribute(AttributeToCapture.getName()).IsValid()) {
                                        AttributeToCapture = Context.OwnerAttributeSet.GetAttribute(AttributeToCapture.getName());
                                    } else {
                                        log.error(String.format("Failed to apply gameplay effect : Attribute [%s] does not exist in [%s]\n", AttributeToCapture.getName(), Context.TargetAttributeSet.getClass().getName()));
                                        //                                        System.out.printf("Failed to apply gameplay effect : Attribute [%s] does not exist in [%s]\n", AttributeToCapture.getName(), Context.TargetAttributeSet.getClass().getName());
                                        return;
                                    }
                                } else {
                                    if (Context.TargetAttributeSet.GetAttribute(AttributeToCapture.getName()).IsValid()) {
                                        AttributeToCapture = Context.TargetAttributeSet.GetAttribute(AttributeToCapture.getName());
                                    } else {
                                        log.error(String.format("Failed to apply gameplay effect : Attribute [%s] does not exist in [%s]\n", AttributeToCapture.getName(), Context.TargetAttributeSet.getClass().getName()));
                                        //                                        System.out.printf("Failed to apply gameplay effect : Attribute [%s] does not exist in [%s]\n", AttributeToCapture.getName(), Context.TargetAttributeSet.getClass().getName());
                                        return;
                                    }
                                }

                                float base  = AffectedAttribute.getBaseValue();
                                float curr  = AffectedAttribute.getCurrentValue();
                                float value = (Coefficient * (PreMultiplyAdditiveValue + AttributeToCapture.getCurrentValue()) + PostMultiplyAdditive);

                                if (Data.getDurationType() == EGameplayEffectDurationType.INSTANT) {
                                    base += value;
                                }
                                curr += value;

                                modifier.AddAppliedMagnitude(value);

                                AffectedAttribute.setBaseValue(base);
                                AffectedAttribute.setCurrentValue(curr);
                                Context.TargetAttributeSet.ChangeAttribute(AffectedAttribute);
                            } else {
                                log.fatal("GE FATAL ERROR: Accessed NULL while reading Attribute to capture");
                            }
                        }
                        case CUSTOM_EXECUTION_CALCULATION -> {
                            Class<? extends UCustomEffectExecutionCalculation> CustomCalculation = modifier.getExecutionCalculationClass();
                            if (CustomCalculation == null) {
                                log.fatal("GE ERROR: Accessed NULL while trying to execute custom calculation");
                            } else {

                                try {
                                    UCustomEffectExecutionCalculation CalculationReference = CustomCalculation.getConstructor(UContextHandle.class).newInstance(Context);
                                    CalculationReference.Execute();
                                    UOutputModifier Output = CalculationReference.getOutputData();

                                    if (Output.Data == null) log.warn("GE WAR: Accessed NULL while trying to execute custom calculation, Skipping Calculation");
                                    else {
                                        FScalableFloat               AttributeCapture = Context.TargetAttributeSet.GetAttribute(Output.Data.FirstValue.getName());
                                        float                        Magnitude        = Output.Data.ThirdValue;
                                        EGameplayEffectOperationType OpType           = Output.Data.SecondValue;
                                        UGameplayEffectModifier      CustomModifier   = new UGameplayEffectModifier(OpType, Magnitude, AttributeCapture, modifier.getTargetImmuneTags(), modifier.getAttributeBasedData(), modifier.isCaptureFromSource(), modifier.getTag());

                                        DoInstantJob(CustomModifier);
                                    }
                                } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                        default -> log.fatal("Something Went wrong Applying the gameplayEffect! The operation Type is Unsupported");
                    }
                } else {
                    log.error(String.format("Failed to apply Gameplay Effect,Attribute [%s], Does not Exist in [%s]", modifier.getAffectedAttribute().getName(), Context.TargetAttributeSet.getClass()));
                }
            } else {
                log.debug("Target Was Immune To This Effect");
            }
        } else {
            log.error("Failed to apply Effect, Some data was invalid");
        }
    }

    /**
     * Process modifiers that are duration based
     */
    private void DoDurationJob() {
        Thread T = new Thread(this);
        T.setPriority(Thread.MAX_PRIORITY);
        T.setName(this.getClass().getName());
        T.start();
    }

    /**
     * Process modifiers that are infinite
     */
    private void DoInfiniteJob() {
        boolean test = IsDone;
        if (Data.getPeriod() > 0) {
            Thread T = new Thread(this);
            T.setPriority(Thread.MAX_PRIORITY);
            T.setName(this.getClass().getName());
            T.start();
        } else {
            for (UGameplayEffectModifier modifier : Modifiers) {
                DoInstantJob(modifier);
            }
        }
    }

    /**
     * Set Spec
     *
     * @param spec the new SetByCallerSpec
     */
    public void setSpec(USetByCallerMagnitudeSpec spec) {
        Spec = spec;
    }

    /**
     * Set Spec and apply it instantly
     *
     * @param spec the new SetByCallerSpec
     */
    public void setSpecAndApply(USetByCallerMagnitudeSpec spec) {
        Spec = spec;
        RunSetByCallerSetup();
    }

    /**
     * Sets all the modifiers with the user values
     */
    private void RunSetByCallerSetup() {
        if (Spec != null) {
            for (FTriplet<EGameplayEffectOperationType, FGameplayTag, Float> Data : Spec.getDataCopy()) {
                if (Data != null) {
                    for (UGameplayEffectModifier CurrentModifier : Modifiers) {
                        if (CurrentModifier.getTag().IsValid()) {
                            if (CurrentModifier.getTag().getTagName().equals(Data.SecondValue.getTagName())) {
                                CurrentModifier.setModifierMagnitude(Data.ThirdValue);
                                CurrentModifier.setOperationType(Data.FirstValue);
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * tells if this effect already has a set by caller
     *
     * @return true if it has a spec
     */
    public boolean HasSetByCaller() {
        return !(Spec == null);
    }

    /**
     * Force this effect to stop
     */
    public void Finalize() {
        IsDone = true;
        RemoveGameplayEffect();
    }

    /**
     * Completely removes this gameplay effect
     * <p>
     * Removing an effect implies removing all the previously applied magnitudes to each attribute,
     * at the exception of instant effects, instant effects apply changes permanently to attributes
     */
    public void RemoveGameplayEffect() {
        IsDone = true;
        if (Data.getDurationType() != EGameplayEffectDurationType.INSTANT && Data.getDurationType() != EGameplayEffectDurationType.DURATION) {
            if (Data.getPeriod() <= 0) {
                for (UGameplayEffectModifier modifier : Modifiers) {
                    RemoveModifier(modifier);
                    modifier.AddAppliedMagnitude(-modifier.getAppliedMagnitude());
                }
            }
            RemoveGrantedTags();
        }
    }

    /**
     * remove applied temporary effects
     *
     * @param modifier the modifier to remove
     */
    private void RemoveModifier(UGameplayEffectModifier modifier) {
        if (Check(modifier)) {
            if (DoesAttributeExist(modifier)) {
                UAbilitySystemComponent TargetASC = Context.TargetOwner.GetAbilitySystemComponent();
                FScalableFloat          F         = Context.TargetAttributeSet.GetAttribute(modifier.getAffectedAttribute().getName());

                F.AddBonus(-modifier.getAppliedMagnitude());
                Context.TargetAttributeSet.ChangeAttribute(F);
            } else {
                log.error(String.format("Failed to remove Gameplay Effect,Attribute [%s], Does not Exist in [%s]\n", modifier.getAffectedAttribute().getName(), Context.TargetAttributeSet.getClass()));
            }
        } else {
            log.error("ERROR: Failed to remove gameplay effect!");
        }
    }

    /**
     * Removes the granted tags by this effect
     */
    private void RemoveGrantedTags() {
        if (Context.Owner != null) {
            if (Context.Owner.GetAbilitySystemComponent() != null) {
                Context.Owner.GetAbilitySystemComponent().RemoveAllTags(Data.getGrantedTags());
            }
        }
    }

    /**
     * Checks if the Target has valid data
     *
     * @param modifier the modifier to check
     *
     * @return true if the target has valid data
     */
    private boolean Check(UGameplayEffectModifier modifier) {
        if (Context.TargetOwner != null && Context.Owner != null) {
            if (Context.TargetOwner.GetAbilitySystemComponent() != null && Context.Owner.GetAbilitySystemComponent() != null) {
                if (Context.TargetAttributeSet != null && Context.OwnerAttributeSet != null) {
                    return true;
                } else log.error("GE Failed, NULL AttributeSet");
            } else log.error("GE Failed, NULL ASC");
        } else log.error("GE Failed, NULL Target or Owner");
        return false;
    }

    /**
     * Checks if the targeting attribute exists on the target
     *
     * @param modifier the modifier
     *
     * @return true if the attribute exists
     */
    private boolean DoesAttributeExist(UGameplayEffectModifier modifier) {
        boolean                 AttributeExist = false;
        UAbilitySystemComponent TargetASC      = Context.TargetOwner.GetAbilitySystemComponent();
        if (TargetASC != null) {
            if (modifier.getAffectedAttribute() != null) {
                AttributeExist = (Context.TargetAttributeSet.GetAttribute(modifier.getAffectedAttribute().getName()).IsValid());
            } else {
                AttributeExist = modifier.getExecutionCalculationClass() != null;
            }
        }
        return AttributeExist;
    }

    @Override
    public String toString() {
        return "UGameplayEffect{" + ", Modifiers=" + Modifiers + '}';
    }
}
