/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.ShopSystem.Effects;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.*;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.UDataContainer;

/**
 * Effect used to manipulate gold
 */
public class GoldCost extends UGameplayEffect {
    public GoldCost(UContextHandle context) {
        super(context);
    }

    public GoldCost(UContextHandle context,
                    USetByCallerMagnitudeSpec spec) {
        super(context, spec);
    }

    @Override
    protected UGameplayEffectData MakeEffectData() {
        return new UGameplayEffectData(EGameplayEffectDurationType.INSTANT, 0, 0);
    }

    @Override
    protected void MakeModifiers() {
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0, new FScalableFloat(0, UDataContainer.ATTRIBUTE_Gold), null, null, true, new FGameplayTag(UDataContainer.ATTRIBUTE_Gold)));
    }
}
