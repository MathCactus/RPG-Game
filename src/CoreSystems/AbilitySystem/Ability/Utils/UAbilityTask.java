/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.Ability.Utils;

import CoreUtils.ULogger;
import org.apache.log4j.Logger;

/**
 * Parent task class
 */
public abstract class UAbilityTask extends Thread {
    protected static Logger           logger = ULogger.getLogger(UAbilityTask.class, "html");
    /**
     * The callback method to call once this job is done
     */
    protected        IAbilityCallback Callback;

    public UAbilityTask(IAbilityCallback callback) {
        Callback = callback;
        setPriority(Thread.MAX_PRIORITY);
    }

    protected Class<? extends UAbilityTask> ReturnClass() {
        return getClass();
    }
}
