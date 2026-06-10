/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.Component;

import CoreSystems.AbilitySystem.Ability.UGameplayAbility;
import CoreSystems.AbilitySystem.Ability.Utils.UGameplayAbilityPayload;
import CoreSystems.AbilitySystem.AttributeSet.UMasterAttributeSet;
import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.USetByCallerMagnitudeSpec;
import CoreSystems.AbilitySystem.Implementation.IAbilitySystemComponent;
import CoreSystems.AbilitySystem.Implementation.IAttributeSetCallable;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Tags.UTagContainer;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.ULogger;
import InputHandler.InputKeyHandler;
import InputHandler.InputMouseHandler;
import org.apache.log4j.Logger;

import java.awt.*;
import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

/**
 * Ability system Component
 * <p>
 * This ASC is in charge of handling different aspects of this system of the object
 * its attached to.
 * <p>
 * This component is the core of the whole system, it handles the attribute sets,
 * gameplay effects and gameplay abilities.
 * <p>
 * For generic purposes this component handles effects, abilities and attribute
 * sets instantiation by class and executes them with a specific method,
 * this way the component can execute any user defined effect and/or ability.
 * <p>
 * ASC - Ability System Component
 * <p>
 * In order for an ability to be executed it must be granted first, else the ability
 * will never be instantiated.
 *
 * @see UMasterAttributeSet
 * @see UGameplayAbility
 * @see UGameplayEffect
 */
public class UAbilitySystemComponent implements Serializable {
    /**
     * Confirm input
     */
    public static final int                                                          MouseConfirmInput = 1;
    /**
     * Cancel input
     */
    public static final int                                                          MouseCancelInput  = 3;
    /**
     * ASC Logger
     */
    protected static    Logger                                                       log               = ULogger.getLogger(UAbilitySystemComponent.class, "html");
    /**
     * Tells if this ASC is dirty
     */
    private             boolean                                                      IsDirty;
    /**
     * Tag container
     */
    private             UTagContainer                                                TagContainer;
    /**
     * All Effects we're currently handling
     * <p>
     * We want to make a list of them so we can recycle
     * them instead of instantiating the same effects over and over
     */
    private transient   HashMap<Class<? extends UGameplayEffect>, UGameplayEffect>   AllEffects        = new HashMap<>();
    /**
     * All Abilities we're currently handling
     * <p>
     * The abilities should be granted before using them
     */
    private transient   HashMap<Class<? extends UGameplayAbility>, UGameplayAbility> Abilities         = new HashMap<>();
    /**
     * The owner of the ASC
     */
    private transient   IAbilitySystemComponent                                      Owner             = null;
    /**
     * The attribute set
     */
    private             UMasterAttributeSet                                          AttributeSet      = null;
    /**
     * CallBack object to be invoked when an attribute has changed
     */
    private transient   IAttributeSetCallable                                        CallBackObject    = null;

    /**
     * Default constructor
     */
    public UAbilitySystemComponent() {
        TagContainer = new UTagContainer();
    }

    /**
     * Constructs and assigns the ASC owner
     *
     * @param owner the new ASC owner
     */
    public UAbilitySystemComponent(IAbilitySystemComponent owner) {
        Owner        = owner;
        TagContainer = new UTagContainer();
    }

    /**
     * Initialises with new Owner and Callback object for attribute change listener
     *
     * @param owner          the new owner
     * @param CallbackObject the new object listening for attribute changes
     */
    public UAbilitySystemComponent(IAbilitySystemComponent owner,
                                   IAttributeSetCallable CallbackObject) {
        Owner               = owner;
        TagContainer        = new UTagContainer();
        this.CallBackObject = CallbackObject;
    }

    /**
     * Send an event to any actor
     *
     * @param target the target to send
     * @param Event  the event to notify
     */
    public static void SendGameplayEventToActor(IAbilitySystemComponent target,
                                                FGameplayTag Event) {
        Objects.requireNonNull(target);
        Objects.requireNonNull(target.GetAbilitySystemComponent());
        target.GetAbilitySystemComponent().SendGameplayEventToAbilities(Event, null);
    }

    /**
     * Notifies abilities that are waiting
     *
     * @param tag the tag to notify
     */
    private void SendGameplayEventToAbilities(FGameplayTag tag,
                                              UGameplayAbilityPayload payload) {
        for (UGameplayAbility Ability : Abilities.values()) {
            if (tag.IsValid()) {
                if (Ability != null) {
                    if (payload != null) Ability.OnEventTriggered(tag, payload);
                    else Ability.OnEventTriggered(tag);
                }
            }
        }
    }

    /**
     * Send an event to any actor
     *
     * @param target  the target to send
     * @param Event   the event to notify
     * @param payload the payload to send to the ability
     */
    public static void SendGameplayEventToActor(IAbilitySystemComponent target,
                                                FGameplayTag Event,
                                                UGameplayAbilityPayload payload) {
        Objects.requireNonNull(target);
        Objects.requireNonNull(target.GetAbilitySystemComponent());
        target.GetAbilitySystemComponent().SendGameplayEventToAbilities(Event, payload);
    }

    /**
     * Grants an ability to the owner
     * Abilities will never be triggered unless granted
     *
     * @param Ability the ability to be granted
     */
    public void GrantAbility(Class<? extends UGameplayAbility> Ability) {
        if (!Abilities.containsKey(Ability)) {
            try {
                Abilities.put(Ability, Ability.getConstructor(UContextHandle.class).newInstance(MakeContext(null)));
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Make context for abilities and effects
     *
     * @param Target the target to be added on the context
     *
     * @return return the context
     */
    public UContextHandle MakeContext(IAbilitySystemComponent Target) {
        UAbilitySystemComponent TargetASC          = Target == null ? null : Target.GetAbilitySystemComponent();
        UMasterAttributeSet     TargetAttributeSet = TargetASC == null ? null : TargetASC.getAttributeSet();
        return new UContextHandle(Owner, Target, getAttributeSet(), TargetAttributeSet);
    }

    private UMasterAttributeSet getAttributeSet() {
        return AttributeSet;
    }

    /**
     * Removes an ability from the system
     *
     * @param ability the ability to be removed
     */
    public void RemoveAbility(Class<? extends UGameplayAbility> ability) {
        Abilities.remove(ability);
    }

    /**
     * tries to activate an ability
     *
     * @param AbilityClass the ability class to attempt to activate
     *
     * @return true if the ability was successfully executed
     */
    public boolean TryActivateAbilityByClass(Class<? extends UGameplayAbility> AbilityClass) {
        if (Abilities.containsKey(AbilityClass)) {
            if (Abilities.get(AbilityClass) != null) {
                if (Abilities.get(AbilityClass).CanExecute()) {
                    Abilities.get(AbilityClass).InvokeAbility();
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Communicates to an ability if it is blocked by another ability
     *
     * @param AbilityTag the tag to check against
     *
     * @return true if the ability should no be executed
     */
    public boolean IsGameplayAbilityBlocked(FGameplayTag AbilityTag) {
        if (AbilityTag == null) return false;
        for (UGameplayAbility ability : Abilities.values()) {
            if (ability != null && ability.getBlockAbilitiesWithTag() != null) {
                if (!ability.isAbilityEnded()) {
                    for (FGameplayTag tag : ability.getBlockAbilitiesWithTag()) {
                        if (tag.getTagName().equals(AbilityTag.getTagName())) return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Cancel all abilities with one of the matching tags
     *
     * @param tags the abilities to be cancelled matching this tag
     */
    public void CancelAbilitiesWithTags(ArrayList<FGameplayTag> tags) {
        if (tags != null) {
            tags.forEach(T -> Abilities.forEach((k, v) -> {
                if (v != null && T != null && v.getAbilityTag() != null)
                    if (T.IsValid() && v.getAbilityTag().getTagName().equals(T.getTagName()) && !v.isAbilityEnded()) v.EndAbility();
            }));
        }
    }

    /**
     * Constructs new Attribute set based on a user defined class
     *
     * @param Attr the attribute set class
     */
    public void CreatedAttributeSet(Class<? extends UMasterAttributeSet> Attr) {

        if (AttributeSet != null) {
            return;
        }
        try {
            AttributeSet = Attr.getConstructor(IAttributeSetCallable.class).newInstance(CallBackObject);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    /**
     * Debug ability visual
     *
     * @param g the graphics to debug one
     */
    public void AbilityGraphicsDebug(Graphics2D g) {

        for (UGameplayAbility ability : Abilities.values()) {
            if (ability != null) {
                ability.Tick();
                ability.Render(g);
            }
        }
    }

    /**
     * Reinitialize this ASC
     */
    public void ReInit() {
        if (Abilities == null) Abilities = new HashMap<>();
        if (AllEffects == null) AllEffects = new HashMap<>();
        if (AttributeSet != null) AttributeSet.setCallable(CallBackObject);
    }

    /**
     * Applies a specific Gameplay effect to the owner of this ASC
     *
     * @param EffectClass the gameplay effect class to be instantiated
     */
    public void ApplyGameplayEffectToSelf(Class<? extends UGameplayEffect> EffectClass) {
        ApplyGameplayEffectToSelf(EffectClass, null);
    }

    /**
     * Applies a specific Gameplay effect to the owner of this ASC
     *
     * @param EffectClass the gameplay effect class to be instantiated
     * @param Spec        the modifiers to be set at runtime
     */
    public void ApplyGameplayEffectToSelf(Class<? extends UGameplayEffect> EffectClass,
                                          USetByCallerMagnitudeSpec Spec) {

        if (Owner != null) {
            UContextHandle Context = MakeContext(Owner);
            try {
                if (AllEffects.containsKey(EffectClass)) {
                    if (Spec != null) {
                        AllEffects.get(EffectClass).setSpec(Spec);
                    }
                    if (AllEffects.get(EffectClass).isDone()) AllEffects.get(EffectClass).ExecuteEffect();
                } else {

                    //instantiate an object from its class
                    UGameplayEffect effect = null;
                    if (Spec != null) {
                        effect = EffectClass.getConstructor(UContextHandle.class, USetByCallerMagnitudeSpec.class).newInstance(Context, Spec);
                    } else {
                        effect = EffectClass.getConstructor(UContextHandle.class).newInstance(Context);
                    }
                    AllEffects.put(EffectClass, effect);
                    effect.ExecuteEffect();
                }
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                e.printStackTrace();
            }
        } else {
            log.error("Somehow the owner of this ASC is null!");
        }
    }

    /**
     * Tries to apply a gameplay effect on this ASC regardless if the owner is set or not
     * <p>
     * We advise not using this function unless its really necessary
     *
     * @param Attribute the attribute to change
     */
    public void TryToApplyDirtyAttributeChange(FScalableFloat Attribute) {
        AttributeSet.ChangeAttribute(Attribute);
    }

    /**
     * Removes a specific Gameplay effect to the owner of this ASC
     *
     * @param EffectClass the gameplay effect class to be removed
     */
    public void RemoveGameplayEffect(Class<? extends UGameplayEffect> EffectClass) {
        if (AllEffects.containsKey(EffectClass)) {
            if (!AllEffects.get(EffectClass).isDone()) {
                //                System.out.println("ended ability");
                AllEffects.get(EffectClass).RemoveGameplayEffect();
            }
        }
    }

    /**
     * Applies a specific Gameplay effect to a target
     *
     * @param Target      the target to apply the effect
     * @param Context     the effect context
     * @param EffectClass the gameplay effect class to be instantiated
     */
    public void ApplyGameplayEffectToTarget(IAbilitySystemComponent Target,
                                            UContextHandle Context,
                                            Class<? extends UGameplayEffect> EffectClass) {
        ApplyGameplayEffectToTarget(Target, Context, EffectClass, null);
    }

    /**
     * Applies a specific Gameplay effect to a target
     *
     * @param Target      the target to apply the effect
     * @param Context     the effect context
     * @param EffectClass the gameplay effect class to be instantiated
     * @param Spec        the spec to modify dynamically modifiers
     */
    public void ApplyGameplayEffectToTarget(IAbilitySystemComponent Target,
                                            UContextHandle Context,
                                            Class<? extends UGameplayEffect> EffectClass,
                                            USetByCallerMagnitudeSpec Spec) {
        Objects.requireNonNull(EffectClass, "An Effect class must be specified in order to apply an effect");

        if (Target != null) {
            UAbilitySystemComponent TargetASC = Target.GetAbilitySystemComponent();
            if (Context == null) {
                Context = MakeContext(Target);
            }
            try {

                if (AllEffects.containsKey(EffectClass)) {
                    if (Spec != null) {
                        AllEffects.get(EffectClass).setSpec(Spec);
                    }
                    AllEffects.get(EffectClass).RemoveGameplayEffect();
                    AllEffects.get(EffectClass).setContext(Context);
                    AllEffects.get(EffectClass).ExecuteEffect();
                } else {
                    //instantiate an object from its class
                    UGameplayEffect effect = null;
                    if (Spec != null) {
                        effect = EffectClass.getConstructor(UContextHandle.class, USetByCallerMagnitudeSpec.class).newInstance(Context, Spec);
                    } else {
                        effect = EffectClass.getConstructor(UContextHandle.class).newInstance(Context);
                    }
                    AllEffects.put(EffectClass, effect);
                    effect.ExecuteEffect();
                }
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                e.printStackTrace();
            }
        } else {
            log.error("Target is null!");
        }
    }

    /**
     * Debug attribute set
     */
    public void DebugAttributeSet() {
        System.out.println(AttributeSet);
    }

    /**
     * Debug effects
     */
    public void DebugEffects() {
        for (UGameplayEffect Effect : AllEffects.values()) {
            System.out.println(Effect);
        }
    }

    /**
     * Debug tag container
     */
    public void DebugTagContainer() {
        System.out.println(TagContainer);
    }

    //getters
    public IAbilitySystemComponent getOwner() {
        return Owner;
    }

    /**
     * Sets this ASCs owner
     *
     * @param owner the new owner of this ASC
     */
    public void setOwner(IAbilitySystemComponent owner) {
        Owner = owner;
    }

    /**
     * Get the current value of a given attribute
     *
     * @param Attribute the attribute to check
     *
     * @return the current value of the attribute
     */
    public float GetAttributeValue(String Attribute) {
        if (AttributeSet == null) return 0;
        FScalableFloat F = AttributeSet.GetAttribute(Attribute);
        return F.getCurrentValue();
    }

    private UTagContainer getTagContainer() {
        return TagContainer;
    }

    /**
     * Set who's listening to attribute changes
     *
     * @param callBackObject the the listener
     */
    public final void setCallBackObject(IAttributeSetCallable callBackObject) {
        CallBackObject = callBackObject;
    }

    /**
     * Remove all tags
     *
     * @param tags the tags to remove
     *
     * @return if any tag was removed
     */
    public boolean RemoveAllTags(ArrayList<FGameplayTag> tags) {
        return TagContainer.RemoveAllTags(tags);
    }

    /**
     * tells if any of these tags are owned by the owner
     *
     * @param Tags the tags to check
     *
     * @return true if any tag is present
     */
    public boolean HasAnyTag(ArrayList<FGameplayTag> Tags) {
        return TagContainer.HasAnyTag(Tags);
    }

    /**
     * Adds a list of tags to the owner
     *
     * @param tags the list of tags to be added
     *
     * @return true if any tag was added
     */
    public boolean AddAllTags(ArrayList<FGameplayTag> tags) {
        boolean added = TagContainer.AddAllTags(tags);
        if (added) {
            for (FGameplayTag tag : tags) {
                SendGameplayEventToAbilities(tag, null);
            }
        }
        return added;
    }

    /**
     * Tells if an ability is still running
     *
     * @param Ability the ability the check if its still running
     *
     * @return true of the ability is still running
     */
    public boolean IsAbilityRunning(Class<? extends UGameplayAbility> Ability) {
        return Abilities.get(Ability) != null && !Abilities.get(Ability).isAbilityEnded();
    }

    /**
     * Checks if the owner has a tag
     *
     * @param tag the tag to check
     *
     * @return true if the tag is present
     */
    public boolean HasTag(FGameplayTag tag) {
        return TagContainer.HasTag(tag.getTagName());
    }

    /**
     * Adds a new Tag to the container
     *
     * @param tag the new tag to be added
     *
     * @return true if the tag was added, false if it was already present
     */
    public boolean AddTag(FGameplayTag tag) {
        return TagContainer.AddTag(tag);
    }

    /**
     * Removes a tag from the container
     *
     * @param tag the tag to be removed
     *
     * @return true if the tag was removed
     */
    public boolean RemoveTag(FGameplayTag tag) {
        SendGameplayEventToAbilities(tag, null);
        return TagContainer.RemoveTag(tag.getTagName());
    }

    /**
     * Listens for inputs an,d notifies abilities that are waiting for user inputs
     *
     * @param Mouse the mouse input
     * @param Key   the key input
     */
    public void Input(InputMouseHandler Mouse,
                      InputKeyHandler Key) {
        if (Mouse.getMouseButton() == MouseConfirmInput || Mouse.getMouseButton() == MouseCancelInput) {
            for (UGameplayAbility CurrentAbility : Abilities.values()) {
                if (CurrentAbility != null) {
                    if (!CurrentAbility.isAbilityEnded()) {
                        CurrentAbility.ExternalInput(Mouse.getMouseButton());
                    }
                }
            }
        }
    }

    /**
     * Transfers this ASC's data to another ASC
     *
     * @param Target the target ASC
     */
    public void TransferData(UAbilitySystemComponent Target) {
        Finalize();
        Abilities    = Target.Abilities == null ? new HashMap<>() : Target.Abilities;
        AllEffects   = Target.AllEffects == null ? new HashMap<>() : Target.AllEffects;
        TagContainer = Target.TagContainer == null ? new UTagContainer() : Target.TagContainer;
        AttributeSet = Target.AttributeSet;
    }

    /**
     * Kill the ASc
     */
    public void Finalize() {
        if (Abilities == null) Abilities = new HashMap<>();
        for (UGameplayAbility A : Abilities.values()) {
            A.Finalize();
        }
        Abilities = new HashMap<>();
        if (AllEffects == null) AllEffects = new HashMap<>();
        for (UGameplayEffect F : AllEffects.values()) {
            F.Finalize();
        }
        AllEffects = new HashMap<>();
    }

    /**
     * Get attributes data
     *
     * @param Full tells if the maximum info should be extracted or not (with attribute names or only values)
     *
     * @return a string containing all the data
     */
    public String GetAttributesData(boolean Full) {
        return AttributeSet.GetAttributesData(Full, true);
    }

    /**
     * Tells if the ASC is fully initialized
     *
     * @return tru if all components are initialized
     */
    public boolean ISASCReady() {
        return Abilities != null && AllEffects != null && AttributeSet != null;
    }

    public boolean isDirty() {
        return IsDirty;
    }

    /**
     * Mark this ASC as dirty
     */
    public void MarkDirty() {
        IsDirty = true;
    }

    @Override
    public String toString() {
        return "UAbilitySystemComponent{" + "TagContainer=" + TagContainer + ", AllEffects=" + AllEffects + ", Abilities=" + Abilities + ", Owner=" + Owner + ", AttributeSet=" + AttributeSet + ", CallBackObject=" + CallBackObject + '}';
    }
}
