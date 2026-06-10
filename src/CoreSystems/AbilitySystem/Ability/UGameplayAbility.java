/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.Ability;

import CoreSystems.AbilitySystem.Ability.Gameplay.UWoldReticule;
import CoreSystems.AbilitySystem.Ability.Utils.*;
import CoreSystems.AbilitySystem.BaseActor.AASBaseActor;
import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.EGameplayEffectDurationType;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.EGameplayEffectOperationType;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.UGameplayEffectModifier;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.USetByCallerMagnitudeSpec;
import CoreSystems.AbilitySystem.Implementation.IAbilitySystemComponent;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.FTriplet;
import CoreUtils.FVector2;
import CoreUtils.UDataContainer;
import CoreUtils.ULogger;
import GameBase.Core.GameModes.ADungeonOrLevelInstance;
import GameBase.Core.GameModes.AGameInstance;
import PhysiX.UCollisionHandler;
import org.apache.log4j.Logger;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.*;

/**
 * Gameplay Ability
 * <p>
 * Abilities are objects that contains the logic of an ability behavior
 * they should only be instantiated once and then run multiple checks before
 * executing it.
 * <p>
 * Abilities may have tags to identify them so that it may block or cancel
 * other abilities.
 * <p>
 * An ability can have an effect that represents a cost and/or have an effect
 * that represents a cooldown.
 * <p>
 * The cooldown reads the GE {@link UGameplayEffect} and checks for the effect's duration.
 * <p>
 * Any attempt of executing this ability while its in cooldown or the target has insufficient resources
 * will block the ability execution.
 * <p>
 * GA - Gameplay Ability
 */
public abstract class UGameplayAbility {
    /**
     * Reserved confirm name
     */
    public static final  String                                                           ReservedConfirmTagName = "__confirm__";
    /**
     * reserved cancel name
     */
    public static final  String                                                           ReservedCancelTagName  = "__cancel__";
    /**
     * INT that represents an infinite debug duration
     */
    private static final int                                                              INFINITE_DEBUG         = -69;
    /**
     * Logger for effects
     */
    protected static     Logger                                                           log                    = ULogger.getLogger(UGameplayAbility.class, "html");
    /**
     * World reticules
     */
    private final        List<UWoldReticule>                                              reticules              = new ArrayList<>();
    /**
     * Ability Lock
     * <p>
     * each tag will have an object associated to lock on
     */
    private final        HashMap<String, Object>                                          AbilityLocks           = new HashMap<>();
    /**
     * List of items to debug
     */
    private final        ArrayList<UCollisionHandler>                                     Debug                  = new ArrayList<>();
    /**
     * A list of working Threads on this ability
     */
    private final        List<Thread>                                                     WorkingThreads         = new ArrayList<>();
    /**
     * Define the ability execution policy
     * <p>
     * 1->Execution Policy
     * 2->The Event tag that Triggers The payload
     * 3->Tells if the ability should execute anyway regardless of the execution policy
     */
    private final        FTriplet<EGameplayAbilityExecutionPolicy, FGameplayTag, Boolean> ExecutionPolicy        = Objects.requireNonNull(AbilityExecutionPolicy());
    /**
     * This ability's tag
     */
    private final        FGameplayTag                                                     AbilityTag             = AbilityTag();
    /**
     * Cancel other abilities which one these tags
     */
    private final        ArrayList<FGameplayTag>                                          CancelAbilitiesWithTag = CancelAbilitiesWithTag();
    /**
     * Cancel other abilities which one these tags
     */
    private final        ArrayList<FGameplayTag>                                          BlockAbilitiesWithTag  = BlockAbilitiesWithTag();
    /**
     *
     */
    private              FGameplayTag                                                     WaitForEvent           = new FGameplayTag();
    /**
     * The ability context
     */
    private              UContextHandle                                                   Context;
    /**
     * tells if this ability has ended
     */
    private              boolean                                                          AbilityEnded           = true;
    /**
     * Cooldown GE
     */
    private              UGameplayEffect                                                  GE_Cooldown            = null;
    /**
     * Cost GE
     */
    private              UGameplayEffect                                                  GE_Cost                = null;
    /**
     * Last time we committed this ability
     */
    private              double                                                           CommitRegister         = 0;
    /**
     * DEBUG
     */
    private              float                                                            DebugLength            = 0f;
    /**
     * Time used to calculate debug duration of ground traces
     */
    private              double                                                           LastTime               = 0;
    /**
     * Tells if this ability should track down if the ability has fully finished and end it automatically
     * <p>
     * An ability is considered as finished if the ability logic has finished running and there are no Threads alive working on this ability
     */
    private              boolean                                                          AutoEndAbility         = false;

    /**
     * Hide default constructor
     */
    private UGameplayAbility() {

    }

    /**
     * Initialize the ability with a context
     *
     * @param context The ability Context
     */
    public UGameplayAbility(UContextHandle context) {
        if (context == null) {
            throw new IllegalArgumentException("Context of ability was null");
        } else Context = context;

        PreSetup();
    }

    /**
     * Set up the ability
     */
    private void PreSetup() {
        try {
            GE_Cooldown = MakeCooldown() != null
                          ? MakeCooldown().getConstructor(UContextHandle.class).newInstance(new UContextHandle(Context.Owner, Context.Owner, Context.OwnerAttributeSet, Context.OwnerAttributeSet))
                          : null;
            GE_Cost     = MakeCostEffect() != null
                          ? MakeCostEffect().getConstructor(UContextHandle.class).newInstance(new UContextHandle(Context.Owner, Context.Owner, Context.OwnerAttributeSet, Context.OwnerAttributeSet))
                          : null;
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            GE_Cooldown = null;
            GE_Cost     = null;
        }
    }

    /**
     * Makes the cooldown effect
     *
     * @return the cooldown Effect
     */
    protected abstract Class<? extends UGameplayEffect> MakeCooldown();

    /**
     * Makes the Cost Effect
     *
     * @return the CostEffect
     */
    protected abstract Class<? extends UGameplayEffect> MakeCostEffect();

    /**
     * Give this ability a tag
     *
     * @return the ability tag
     */
    protected FGameplayTag AbilityTag() {
        return null;
    }

    /**
     * Cancels Current Running abilities when this one is triggered
     *
     * @return the list of tags of abilities toç be cancelled
     */
    protected ArrayList<FGameplayTag> CancelAbilitiesWithTag() {
        return null;
    }

    /**
     * Tells which abilities are blocked while this ability is active
     * <p>
     * When the {@link CoreSystems.AbilitySystem.Component.UAbilitySystemComponent} attempts to invoke an ability it checks if currently active abilities allow it to execute
     * Thus this ability's execution does not only depend on its cooldown and end state
     *
     * @return the list of tags
     */
    protected ArrayList<FGameplayTag> BlockAbilitiesWithTag() {
        return null;
    }

    /**
     * Tells this ability to end itself automatically when it detects that all the logic has finished running
     *
     * @param autoEndAbility tells if the ability should auto end
     */
    public void setAutoEndAbility(boolean autoEndAbility) {
        AutoEndAbility = autoEndAbility;
    }

    /**
     * Check if the ability has fully ended
     */
    public final void Tick() {
        if (AutoEndAbility && !AbilityEnded) {
            for (Thread T : WorkingThreads) {
                if (T.isAlive()) {
                    return;
                }
            }
            EndAbility();
        } else if (!AbilityEnded && ExecutionPolicy.FirstValue == EGameplayAbilityExecutionPolicy.EXEC_WHILE_TAG_PRESENT && !GetOwner().GetAbilitySystemComponent().HasTag(ExecutionPolicy.SecondValue)) {
            //            System.out.println("AbilityEnded");
            EndAbility();
        }
    }

    /**
     * terminated an ability
     */
    public final void EndAbility() {
        AbilityEnded = true;
        //        if (GetOwner() instanceof ANormalEnemy)
        //            System.out.println("AbilityEnded");
        log.debug("Ability Ended");
        for (Thread T : WorkingThreads) {
            if (T.isAlive()) {
                log.warn(String.format("WARNING: Thread %s is still running", T.getName()));
            }
        }
        OnAbilityEnd();
        CleanUp();
    }

    /**
     * Gets the ability Caster
     *
     * @return the caster
     */
    protected final IAbilitySystemComponent GetOwner() {
        return Context.Owner;
    }

    /**
     * Called when ability has finished executing
     */
    protected abstract void OnAbilityEnd();

    /**
     * Cleans The abilityData
     */
    private void CleanUp() {
        WorkingThreads.clear();
        AbilityLocks.clear();
        WaitForEvent = new FGameplayTag();
    }

    /**
     * Tells how this abilityShould be executed
     *
     * @return the execution policy
     */
    protected FTriplet<EGameplayAbilityExecutionPolicy, FGameplayTag, Boolean> AbilityExecutionPolicy() {
        return new FTriplet<>(EGameplayAbilityExecutionPolicy.EXEC_INSTANCED_PER_ACTOR, new FGameplayTag(), false);
    }

    /**
     * Notify this ability when a tag has been added to the owner
     *
     * @param tag     the newly added tag
     * @param payload The ability payload
     */
    public void OnEventTriggered(FGameplayTag tag,
                                 UGameplayAbilityPayload payload) {
        //unpause waiting Thread
        if ((ExecutionPolicy.FirstValue == EGameplayAbilityExecutionPolicy.EXEC_TRIGGERED_ON_EVENT || ExecutionPolicy.FirstValue == EGameplayAbilityExecutionPolicy.EXEC_WHILE_TAG_PRESENT) && ExecutionPolicy.SecondValue.getTagName().equals(tag.getTagName())) {
            //            if (!AbilityEnded || ExecutionPolicy.FirstValue == EGameplayAbilityExecutionPolicy.EXEC_WHILE_TAG_PRESENT) {
            InternalExecute(payload);
            //            }
        }
        if (AbilityLocks.containsKey(tag.getTagName())) {
            synchronized (AbilityLocks.get(tag.getTagName())) {
                if (tag.getTagName().equals(WaitForEvent.getTagName())) setWaitForEvent(new FGameplayTag());
                AbilityLocks.get(tag.getTagName()).notify();
            }
        }
    }

    /**
     * Internal Execution when an event Has Been Triggered
     */
    private void InternalExecute(UGameplayAbilityPayload Payload) {
        log.debug("Ability Executed With Payload");
        AbilityEnded = false;
        GetOwner().GetAbilitySystemComponent().CancelAbilitiesWithTags(CancelAbilitiesWithTag);
        OnAbilityBegin(Payload);
    }

    /**
     * Contains the ability Logic for when this ability is triggered by an event
     */
    protected void OnAbilityBegin(UGameplayAbilityPayload Payload) {

    }

    /**
     * Call a confirm or cancel input from an external source
     *
     * @param Input the input to handle
     */
    public final void ExternalInput(int Input) {
        for (Thread T : WorkingThreads) {
            if (T instanceof UWaitForConfirm) {
                ((UWaitForConfirm) T).setInput(Input);
            }
        }
        OnEventTriggered(new FGameplayTag(ReservedConfirmTagName));
    }

    /**
     * Notify this ability when a tag has been added to the owner
     *
     * @param tag the newly added tag
     */
    public void OnEventTriggered(FGameplayTag tag) {
        //unpause waiting Thread
        if ((ExecutionPolicy.FirstValue == EGameplayAbilityExecutionPolicy.EXEC_TRIGGERED_ON_EVENT || ExecutionPolicy.FirstValue == EGameplayAbilityExecutionPolicy.EXEC_WHILE_TAG_PRESENT) && ExecutionPolicy.SecondValue.getTagName().equals(tag.getTagName())) {
            //            if (!AbilityEnded || ExecutionPolicy.FirstValue == EGameplayAbilityExecutionPolicy.EXEC_WHILE_TAG_PRESENT) {
            InternalExecute();
            //            }
        }
        if (AbilityLocks.containsKey(tag.getTagName())) {
            synchronized (AbilityLocks.get(tag.getTagName())) {
                if (tag.getTagName().equals(WaitForEvent.getTagName())) setWaitForEvent(new FGameplayTag());
                AbilityLocks.get(tag.getTagName()).notify();
            }
        }
    }

    /**
     * Internal Execution when an event Has Been Triggered
     */
    private void InternalExecute() {
        log.debug("Ability Executed With Payload");
        AbilityEnded = false;
        GetOwner().GetAbilitySystemComponent().CancelAbilitiesWithTags(CancelAbilitiesWithTag);
        OnAbilityBegin(new UGameplayAbilityPayload(0, new FGameplayTag(), new Object()));
    }

    /**
     * Allows the user to instantiate a Thread that waits until a tag is added
     *
     * @param tag              the tag to wait for
     * @param ability          the ability from where its being called
     * @param LambdaExpression the callback to invoke upon tag added
     */
    protected final void WaitForTag(FGameplayTag tag,
                                    UGameplayAbility ability,
                                    IAbilityCallback LambdaExpression) {
        if (ReservedConfirmTagName.equals(tag.getTagName()) || ReservedCancelTagName.equals(tag.getTagName()))
            throw new IllegalArgumentException("Illegal reserved Name");
        AbilityLocks.put(tag.getTagName(), new Object());
        UWaitForTagAdd T = new UWaitForTagAdd(LambdaExpression, AbilityLocks.get(tag.getTagName()), ability, tag);
        WorkingThreads.add(T);
        T.setName("WaitForTag");
        T.start();
    }

    /**
     * Allow user to spawn a new Thread that will wait for a certain amount of time and then continue the execution by invoking the callback
     *
     * @param Ms               the time in ms to wait
     * @param LambdaExpression the callback to be invoked once the timer is done
     */
    protected final void WaitDelay(long Ms,
                                   IAbilityCallback LambdaExpression) {
        UWaitDelay T = new UWaitDelay(Ms, LambdaExpression);
        WorkingThreads.add(T);
        T.setName("WaitDelay");
        T.start();
    }

    /**
     * Tells if this ability can be executed
     *
     * @return true if the ability can be executed
     */
    public final boolean CanExecute() {
        //        System.out.printf("%b %b %b %b%n", !IsInCooldown(), AbilityEnded, CheckCost(), !GetOwner().GetAbilitySystemComponent().IsGameplayAbilityBlocked(AbilityTag));
        return !IsInCooldown() && AbilityEnded && CheckCost() && !GetOwner().GetAbilitySystemComponent().IsGameplayAbilityBlocked(AbilityTag);
    }

    /**
     * Check the cooldown
     *
     * @return true if the ability is still in cooldown
     */
    private boolean IsInCooldown() {
        return ((GE_Cooldown == null
                 ? 0
                 : GE_Cooldown.getDataCopy().getDuration()) > (((System.nanoTime() - CommitRegister) / UDataContainer.BILLION)) && GE_Cooldown.getDataCopy().getDurationType() != EGameplayEffectDurationType.INSTANT);
    }

    /**
     * Checks if the owner has enough resources to execute this ability
     *
     * @return true if owner has enough resources
     */
    private boolean CheckCost() {
        if (GE_Cost == null) return true;
        for (UGameplayEffectModifier modifier : GE_Cost.getModifiers()) {
            if (Context.OwnerAttributeSet != null) {
                //it only makes sense on additive operation
                if (modifier.getOperationType() == EGameplayEffectOperationType.ADD) {
                    FScalableFloat AttributeToToCheck = Context.OwnerAttributeSet.GetAttribute(modifier.getAffectedAttribute().getName());
                    FScalableFloat AttributeWithCost  = new FScalableFloat(modifier.getModifierMagnitude(), AttributeToToCheck.getName());
                    if (AttributeToToCheck.getCurrentValue() + AttributeWithCost.getCurrentValue() < 0) {
                        LackOfResources();
                        return false;
                    }
                }
            }
        }
        return true;
    }

    protected void LackOfResources() {

    }

    /**
     * Commit this ability cost and cooldown
     */
    protected final void CommitAbility() {
        log.debug("Ability Commit");
        CommitRegister = System.nanoTime();
        if (GE_Cost != null) GE_Cost.ExecuteEffect();
    }

    /**
     * Commit this ability cost and cooldown
     * <p>
     * Allow to set the values at runtime
     */
    protected final void CommitAbility(USetByCallerMagnitudeSpec CostSpec,
                                       USetByCallerMagnitudeSpec CooldownSpec) {
        log.debug("Ability Commit");
        CommitRegister = System.nanoTime();

        if (GE_Cooldown != null) {
            GE_Cooldown.setSpecAndApply(CooldownSpec);
        }
        if (GE_Cost != null) {
            GE_Cost.setSpec(CostSpec);
            GE_Cost.ExecuteEffect();
        }
    }

    /**
     * Commit this ability cost
     * <p>
     * Allow to set the values at runtime
     */
    protected final void CommitCostOnly(USetByCallerMagnitudeSpec CostSpec) {
        log.debug("Ability Cost Commit");
        if (GE_Cost != null) {
            GE_Cost.setSpec(CostSpec);
            GE_Cost.ExecuteEffect();
        }
    }

    /**
     * Commit this ability cost
     */
    protected final void CommitCostOnly() {
        log.debug("Ability Cost Commit");
        if (GE_Cost != null) {
            GE_Cost.ExecuteEffect();
        }
    }

    /**
     * Commit this ability Cooldown
     * <p>
     * Allow to set the values at runtime
     */
    protected final void CommitCooldownOnly(float Cooldown) {
        CommitCooldownOnly(Cooldown, null);
    }

    /**
     * Commit this ability Cooldown
     * <p>
     * Allow to set the values at runtime
     */
    protected final void CommitCooldownOnly(float Cooldown,
                                            IGameplayAbilityListener observer) {
        log.debug("Ability Cooldown Commit");
        if (observer != null) {
            observer.OnAbilityCooldownStarted(Cooldown);
        }
        if (GE_Cooldown != null) {
            GE_Cooldown.SetDuration(Cooldown);
        }
        CommitRegister = System.nanoTime();
    }

    /**
     * Commit this ability Cooldown
     */
    protected final void CommitCooldownOnly() {
        CommitCooldownOnly(null);
    }

    /**
     * Commit this ability Cooldown
     */
    protected final void CommitCooldownOnly(IGameplayAbilityListener observer) {
        log.debug("Ability Cooldown Commit");
        if (observer != null) {
            if (GE_Cooldown != null) {
                observer.OnAbilityCooldownStarted(GE_Cooldown.getDataCopy().getDuration());
            }
        }
        CommitRegister = System.nanoTime();
    }

    /**
     * Starts the ability
     */
    public final void InvokeAbility() {
        if ((ExecutionPolicy.FirstValue != EGameplayAbilityExecutionPolicy.EXEC_TRIGGERED_ON_EVENT && ExecutionPolicy.FirstValue != EGameplayAbilityExecutionPolicy.EXEC_WHILE_TAG_PRESENT) || ExecutionPolicy.ThirdValue) {
            log.debug("Ability Executed");
            AbilityEnded = false;
            GetOwner().GetAbilitySystemComponent().CancelAbilitiesWithTags(CancelAbilitiesWithTag);
            OnAbilityBegin();
        } else {
            log.warn(String.format("Attempt to execute ability on Event Triggered Ability%nWaiting For Event %s", ExecutionPolicy.SecondValue.getTagName()));
        }
    }

    /**
     * Contains the ability Logic
     */
    protected void OnAbilityBegin() {

    }

    /**
     * Check if ability has ended
     *
     * @return true if the ability has stopped all the logic
     */
    public boolean isAbilityEnded() {
        return AbilityEnded;
    }

    /**
     * Applies an effect to the owner
     *
     * @param Effect the effect to apply
     */
    protected final void ApplyGameplayEffectToOwner(Class<? extends UGameplayEffect> Effect) {
        //The Owner should never be null else this ability could not have been instantiated
        //We assume the owner is not null. If that is the case something very bad has Happened
        GetOwner().GetAbilitySystemComponent().ApplyGameplayEffectToSelf(Effect);
    }

    /**
     * Gets a copy of the context
     *
     * @return the context copy
     */
    public final UContextHandle getContextCopy() {
        return new UContextHandle(GetOwner(), null, Context.OwnerAttributeSet, null);
    }

    /**
     * Retrieves all the actors within a collision range
     *
     * @param CollisionShape the collision to check against
     * @param Ignore         an array of actors to ignore while performing a trace
     * @param IgnoreOwner    tells if this ability owner should be ignored while tracing
     *
     * @return a list of actors that were colliding
     */
    protected final ArrayList<AASBaseActor> PerformGroundTrace(UCollisionHandler CollisionShape,
                                                               ArrayList<AASBaseActor> Ignore,
                                                               boolean IgnoreOwner) {
        if (IgnoreOwner) {
            if (Ignore == null) Ignore = new ArrayList<>(Collections.singleton((AASBaseActor) GetOwner()));
            else Ignore.add((AASBaseActor) GetOwner());
        }
        DebugLength = 0;
        Debug.add(CollisionShape);
        LastTime = System.nanoTime();
        return AGameInstance.GetWorld() instanceof ADungeonOrLevelInstance
               ? ((ADungeonOrLevelInstance) AGameInstance.GetWorld()).PerformTraceForActors(CollisionShape, Ignore)
               : new ArrayList<AASBaseActor>();
    }

    /**
     * Retrieves all the actors within a collision range
     *
     * @param CollisionShape the collision to check against
     * @param Ignore         an array of actors to ignore while performing a trace
     * @param IgnoreOwner    tells if this ability owner should be ignored while tracing
     * @param debugDuration  the duration of the debug drawing of this trace
     *
     * @return a list of actors that were colliding
     */
    protected final ArrayList<AASBaseActor> PerformGroundTrace(UCollisionHandler CollisionShape,
                                                               ArrayList<AASBaseActor> Ignore,
                                                               boolean IgnoreOwner,
                                                               float debugDuration) {
        if (IgnoreOwner) {
            if (Ignore == null) Ignore = new ArrayList<>(Collections.singleton((AASBaseActor) GetOwner()));
            else Ignore.add((AASBaseActor) GetOwner());
        }
        DebugLength = debugDuration;
        Debug.add(CollisionShape);
        LastTime = System.nanoTime();
        return AGameInstance.GetWorld() instanceof ADungeonOrLevelInstance
               ? ((ADungeonOrLevelInstance) AGameInstance.GetWorld()).PerformTraceForActors(CollisionShape, Ignore)
               : new ArrayList<AASBaseActor>();
    }

    //Untested
    protected final void SpawnWorldReticule(IAbilityCallback OnConfirm,
                                            IAbilityCallback OnCancelled,
                                            BufferedImage ReticuleImage) {
        UWoldReticule R = new UWoldReticule(ReticuleImage, new FVector2(0, 0), 100, 100);
        WaitForConfirm(() -> OnReticuleConfirm(R, OnConfirm), () -> OnReticuleCancel(R, OnCancelled));
        reticules.add(R);
    }

    /**
     * Waits for user to confirm or cancel
     *
     * @param Confirmed confirmed callback
     * @param Cancelled cancelled callback
     */
    protected final void WaitForConfirm(IAbilityCallback Confirmed,
                                        IAbilityCallback Cancelled) {
        AbilityLocks.put(ReservedConfirmTagName, new Object());
        UWaitForConfirm T = new UWaitForConfirm(Confirmed, Cancelled, AbilityLocks.get(ReservedConfirmTagName));
        WorkingThreads.add(T);
        T.setName("WaitForConfirm");
        T.start();
    }

    private void OnReticuleConfirm(UWoldReticule reticule,
                                   IAbilityCallback Confirm) {
        reticules.remove(reticule);
        Confirm.OnJobDone();
    }

    private void OnReticuleCancel(UWoldReticule reticule,
                                  IAbilityCallback Cancel) {
        reticules.remove(reticule);
        Cancel.OnJobDone();
    }

    /**
     * Add a new Collision the the debug list
     *
     * @param debugLength the enw debug length
     * @param Shape       the new collision to draw
     */
    public final void AddDebugCollision(float debugLength,
                                        UCollisionHandler Shape) {
        Debug.add(Shape);
        LastTime    = System.nanoTime();
        DebugLength = debugLength;
    }

    /**
     * Block this ability current execution and wait until an event has occurred
     * <p>
     * The Caller Thread will not be interrupted, instead a new one will be created and notify back once the requirements have been met
     *
     * @param Event the event to wait for
     * @param Done  Called once the job is done
     */
    public final void WaitForEvent(FGameplayTag Event,
                                   IAbilityCallback Done) {
        WaitForEvent = Event;
        if (WaitForEvent != null) {
            if (!WaitForEvent.IsValid()) throw new IllegalArgumentException("Cannot wait for invalid event");
        } else {
            throw new IllegalArgumentException("Cannot wait for invalid event");
        }
        if (NotExistingEventThread(Event)) {
            AbilityLocks.put(Event.getTagName(), new Object());
            UWaitForEvent T = new UWaitForEvent(this, AbilityLocks.get(Event.getTagName()), Done);
            WorkingThreads.add(T);
            T.setName("WaitForEvent");
            T.start();
        }
    }

    /**
     * Check if we already have a Thread waiting on that event
     *
     * @param Event the event to wait for
     *
     * @return true if an existing Thread is already listening on it
     */
    private boolean NotExistingEventThread(FGameplayTag Event) {
        return !AbilityLocks.containsKey(Event.getTagName());
    }

    /**
     * Block this ability current execution and wait until an event has occurred
     * <p>
     * The Caller Thread will not be interrupted, instead a new one will be created and notify back once the requirements have been met
     *
     * @param Event       the event to wait for
     * @param TriggerOnce tells if this Thread should stop after receiving an event
     * @param Done        callback to be triggered once the job is done
     */
    public final void WaitForEvent(FGameplayTag Event,
                                   IAbilityCallback Done,
                                   int TriggerOnce) {
        WaitForEvent = Event;
        if (WaitForEvent != null) {
            if (!WaitForEvent.IsValid()) throw new IllegalArgumentException("Cannot wait for invalid event");
        } else {
            throw new IllegalArgumentException("Cannot wait for invalid event");
        }
        if (NotExistingEventThread(Event)) {
            AbilityLocks.put(Event.getTagName(), new Object());
            UWaitForEvent T = new UWaitForEvent(this, AbilityLocks.get(Event.getTagName()), Done, TriggerOnce);
            WorkingThreads.add(T);
            T.setName("WaitForEvent");
            T.start();
        }
    }

    /**
     * Event to wait for
     *
     * @return the event this ability is waiting for
     */
    public FGameplayTag getWaitForEvent() {
        return WaitForEvent;
    }

    /**
     * Event to wait for
     *
     * @param waitForEvent the event this ability is waiting for
     */
    private void setWaitForEvent(FGameplayTag waitForEvent) {
        Objects.requireNonNull(WaitForEvent);
        WaitForEvent = waitForEvent;
    }

    public ArrayList<FGameplayTag> getBlockAbilitiesWithTag() {
        return BlockAbilitiesWithTag;
    }

    public FGameplayTag getAbilityTag() {
        return AbilityTag;
    }

    public ArrayList<FGameplayTag> getCancelAbilitiesWithTag() {
        return CancelAbilitiesWithTag;
    }

    /**
     * kill this ability
     */
    public final void Finalize() {
        for (Thread T : WorkingThreads) {
            T.interrupt();
        }
        AbilityEnded = true;
        EndAbility();
    }

    /**
     * Render this AbilityVisuals
     *
     * @param g the graphics to debug on
     */
    public final void Render(Graphics2D g) {
        //        Tick();
        //debug part
        if (DebugLength > 0 || DebugLength == INFINITE_DEBUG) {
            for (UCollisionHandler Handler : Debug) {
                if (Handler != null) {
                    if (Handler.getCircleCollisionRadius() > 0) {
                        g.setColor(new Color(255, 231, 0));
                        g.drawOval((int) (Handler.getPosition().GetScreenPosition().X), (int) (Handler.getPosition().GetScreenPosition().Y), (int) Handler.getCircleCollisionRadius(), (int) Handler.getCircleCollisionRadius());
                    } else {
                        //debug enemy collision
                        g.setColor(new Color(0, 220, 255));
                        g.drawRect((int) (Handler.getPosition().GetScreenPosition().X + Handler.getCollisionXOffset()), (int) (Handler.getPosition().GetScreenPosition().Y + Handler.getCollisionYOffset()), (int) Handler.getCollisionWidth(), (int) Handler.getCollisionHeight());
                    }
                }
            }
        }
        if (((System.nanoTime() - LastTime) / UDataContainer.BILLION) > DebugLength) Debug.clear();
        for (UWoldReticule reticule : reticules) {
            reticule.render(g);
        }
    }
}

