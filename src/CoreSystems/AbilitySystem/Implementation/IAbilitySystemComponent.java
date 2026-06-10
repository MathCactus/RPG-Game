/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.Implementation;

import CoreSystems.AbilitySystem.Component.UAbilitySystemComponent;

/**
 * Implementation of the ASC
 *
 * @see UAbilitySystemComponent
 */
public interface IAbilitySystemComponent {
    /**
     * Implements the ability system
     *
     * @return the ASC attached to the object
     */
    UAbilitySystemComponent GetAbilitySystemComponent();
}
