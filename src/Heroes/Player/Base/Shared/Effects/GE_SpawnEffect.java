/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Player.Base.Shared.Effects;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.*;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.UDataContainer;

/**
 * GE to initialize health and mana on spawn
 */
public class GE_SpawnEffect extends UGameplayEffect {
    public GE_SpawnEffect(UContextHandle context) {
        super(context);
    }

    public GE_SpawnEffect(UContextHandle context,
                          USetByCallerMagnitudeSpec spec) {
        super(context, spec);
    }

    @Override
    protected UGameplayEffectData MakeEffectData() {
        return new UGameplayEffectData(EGameplayEffectDurationType.INSTANT, 0, 0);
    }

    @Override
    protected void MakeModifiers() {
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0, new FScalableFloat(0f, UDataContainer.ATTRIBUTE_Health), null, null, true, new FGameplayTag(UDataContainer.ATTRIBUTE_Health)));
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0, new FScalableFloat(0f, UDataContainer.ATTRIBUTE_Mana), null, null, true, new FGameplayTag(UDataContainer.ATTRIBUTE_Mana)));
    }
}
