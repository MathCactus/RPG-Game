/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.Ability.Utils;

import CoreSystems.AbilitySystem.Component.UAbilitySystemComponent;

/**
 * Waits until the player has pressed the confirm button
 */
public class UWaitForConfirm extends UAbilityTask {
    private final IAbilityCallback OnCancel;
    private final Object           Lock;
    private       int              Input = -5;

    public UWaitForConfirm(IAbilityCallback callback,
                           IAbilityCallback Cancelled,
                           Object lock) {
        super(callback);
        OnCancel = Cancelled;
        if (lock == null)
            throw new IllegalArgumentException("Attempt to wait for input with null lock! The lock could not be acquired");
        Lock = lock;
    }

    @Override
    public void run() {
        while (Input == -5) {
            synchronized (Lock) {
                try {
                    //release the lock
                    Lock.wait();
                } catch (InterruptedException e) {
                    logger.warn("Task Externally Cancelled");

                    //AbilityEnded unexpectedly
                }
            }
        }

        if (Input == UAbilitySystemComponent.MouseConfirmInput) Callback.OnJobDone();
        else if (Input == UAbilitySystemComponent.MouseCancelInput) OnCancel.OnJobDone();
        else logger.warn("Input Was Invalid");
    }

    public void setInput(int input) {
        Input = input;
    }
}
