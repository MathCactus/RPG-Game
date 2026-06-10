/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.Ability.Utils;

import CoreSystems.AbilitySystem.Ability.UGameplayAbility;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;

/**
 * Task that waits for a tag to be removed
 */
public class UWaitForTagRemoval extends UAbilityTask {
    private final Object           Lock;
    private final UGameplayAbility Ability;
    private final FGameplayTag     Tag;

    public UWaitForTagRemoval(IAbilityCallback Lambda,
                              Object lock,
                              UGameplayAbility ability,
                              FGameplayTag tag) {
        super(Lambda);
        if (lock == null)
            throw new IllegalArgumentException("Attempt to wait for tag removal with null lock! The lock could not be acquired");
        Lock    = lock;
        Ability = ability;
        Tag     = tag;
    }

    @Override
    public void run() {
        boolean WasCancelled = false;
        while (Ability.getContextCopy().Owner.GetAbilitySystemComponent().HasTag(Tag)) {
            synchronized (Lock) {
                try {
                    //release the lock
                    Lock.wait();
                } catch (InterruptedException e) {
                    WasCancelled = true;
                    logger.warn("Task Externally Cancelled");
                    //Ignore, This Thread has been cancelled by the owner
                }
            }
        }
        if (!WasCancelled) {
            Callback.OnJobDone();
        }
    }
}
