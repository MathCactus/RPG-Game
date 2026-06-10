/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.Ability.Utils;

import CoreSystems.AbilitySystem.Tags.FGameplayTag;

/**
 * GA Payload
 * <p>
 * This payload is generally used to send information to an ability from an event
 */
public class UGameplayAbilityPayload {
    public final float        Magnitude;
    public final FGameplayTag Tag;
    public final Object       Payload;

    public UGameplayAbilityPayload(float magnitude,
                                   FGameplayTag tag,
                                   Object payload) {
        Magnitude = magnitude;
        Tag       = tag;
        Payload   = payload;
    }
}
