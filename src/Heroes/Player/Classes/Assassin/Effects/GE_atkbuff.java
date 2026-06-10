/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Player.Classes.Assassin.Effects;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.*;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.UDataContainer;

/**
 * Attack buff effect
 */
public class GE_atkbuff extends UGameplayEffect {
    public GE_atkbuff(UContextHandle context) {
        super(context);
    }

    public GE_atkbuff(UContextHandle context,
                      USetByCallerMagnitudeSpec spec) {
        super(context, spec);
    }

    @Override
    protected UGameplayEffectData MakeEffectData() {
        return new UGameplayEffectData(EGameplayEffectDurationType.INFINITE, 0, 0);
    }

    @Override
    protected void MakeModifiers() {
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.MULTIPLY, 1.3f, new FScalableFloat(0f, UDataContainer.ATTRIBUTE_Power), null, null, true, new FGameplayTag()));
    }
}
