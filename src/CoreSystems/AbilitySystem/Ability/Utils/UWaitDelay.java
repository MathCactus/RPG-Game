/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.Ability.Utils;

/**
 * Task used to pause an ability Execution Without interrupting its logic
 */
public class UWaitDelay extends UAbilityTask {
    private long Millis = 0;

    public UWaitDelay(long ms,
                      IAbilityCallback callback) {
        super(callback);
        Millis = ms;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(Millis);
            Callback.OnJobDone();
        } catch (InterruptedException e) {
            logger.warn("Task Externally Cancelled");
            //Ignore, This Thread has been cancelled by the owner
        }
    }
}
