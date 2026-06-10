/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Player.Classes.Fighter.Effects;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.*;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.UDataContainer;

/**
 * GE used to temporarily buff power
 */
public class GE_atkgrowing extends UGameplayEffect {
    public GE_atkgrowing(UContextHandle context) {
        super(context);
    }

    public GE_atkgrowing(UContextHandle context,
                         USetByCallerMagnitudeSpec spec) {
        super(context, spec);
    }

    @Override
    protected UGameplayEffectData MakeEffectData() {
        return new UGameplayEffectData(EGameplayEffectDurationType.DURATION, 0, 7f);
    }

    @Override
    protected void MakeModifiers() {
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.MULTIPLY, 1.05f, new FScalableFloat(0f, UDataContainer.ATTRIBUTE_Power),
                                                        null, null, true, new FGameplayTag()));
    }
}
