/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Player.Classes.Tank.Effects.Abilities;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.*;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.UDataContainer;

/**
 * Passive ability for the tank class
 * <p>
 * This GA is triggered when a GameplayTag is added and is auto removed once the tag is gone
 */
public class GE_PassiveArmor extends UGameplayEffect {
    public GE_PassiveArmor(UContextHandle context) {
        super(context);
    }

    public GE_PassiveArmor(UContextHandle context,
                           USetByCallerMagnitudeSpec spec) {
        super(context, spec);
    }

    @Override
    protected UGameplayEffectData MakeEffectData() {
        return new UGameplayEffectData(EGameplayEffectDurationType.INFINITE, 0, 0);
    }

    @Override
    protected void MakeModifiers() {
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.MULTIPLY, 1.2f, new FScalableFloat(0f, UDataContainer.ATTRIBUTE_Armor), null, null, true, new FGameplayTag()));
    }
}
