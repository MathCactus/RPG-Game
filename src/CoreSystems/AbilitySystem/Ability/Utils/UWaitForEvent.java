/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.Ability.Utils;

import CoreSystems.AbilitySystem.Ability.UGameplayAbility;

/**
 * Thread that waits for an even to be added
 */
public class UWaitForEvent extends UAbilityTask {
    private final UGameplayAbility Owner;
    private final Object           Lock;
    private       int              TimesToTrigger;

    public UWaitForEvent(UGameplayAbility Owner,
                         Object lock,
                         IAbilityCallback callback) {
        super(callback);

        this.Owner     = Owner;
        Lock           = lock;
        TimesToTrigger = 1;
    }

    public UWaitForEvent(UGameplayAbility Owner,
                         Object lock,
                         IAbilityCallback callback,
                         int triggerOnce) {
        super(callback);
        this.Owner     = Owner;
        Lock           = lock;
        TimesToTrigger = triggerOnce;
    }

    @Override
    public void run() {
        if (TimesToTrigger > 0) {
            while (TimesToTrigger > 0) {
                synchronized (Lock) {
                    try {
                        Lock.wait();
                        Callback.OnJobDone();
                        TimesToTrigger--;
                    } catch (InterruptedException ignored) {
                        TimesToTrigger = 0;
                    }
                }
            }
        } else {
            synchronized (Lock) {
                try {
                    Lock.wait();
                    Callback.OnJobDone();
                } catch (InterruptedException ignored) {

                }
            }
        }
    }

    public int isTriggerOnce() {
        return TimesToTrigger;
    }
}
