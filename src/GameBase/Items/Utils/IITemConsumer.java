/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GameBase.Items.Utils;

import CoreSystems.AbilitySystem.Implementation.IAbilitySystemComponent;

/**
 * Item consumer interface
 */
public interface IITemConsumer {
    /**
     * consume an item
     *
     * @param consumer the consumer
     */
    void ConsumeItem(IAbilitySystemComponent consumer);
}
