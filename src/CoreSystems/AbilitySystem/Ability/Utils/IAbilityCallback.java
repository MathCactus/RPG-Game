/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.Ability.Utils;

/**
 * used on ability Threads so they can call back the ability owner when the job has been done
 */
public interface IAbilityCallback {
    /**
     * Called when the job is done
     */
    void OnJobDone();
}
