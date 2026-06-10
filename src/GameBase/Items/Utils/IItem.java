/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GameBase.Items.Utils;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.USetByCallerMagnitudeSpec;

import java.util.HashMap;

/**
 * IItem interface
 */
public interface IItem extends IITemConsumer {
    /**
     * Randomize item
     */
    HashMap<Class<? extends UGameplayEffect>, USetByCallerMagnitudeSpec> GenerateItem();
}
