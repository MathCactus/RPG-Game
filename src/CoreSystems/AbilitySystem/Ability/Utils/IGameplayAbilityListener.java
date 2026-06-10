/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.Ability.Utils;

/**
 * Listener interface, notifies an observer when an ability has gone into cooldown
 */
public interface IGameplayAbilityListener {
    /**
     * Callback
     *
     * @param Duration The duration of the entire cooldown in seconds
     */
    void OnAbilityCooldownStarted(float Duration);

    /**
     * Tells that the ability that we attempted to cast was unsuccessful due to lack of resources
     */
    void InsufficientResources();
}
