/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.InventorySystem.Equipment.EquipmentEffect;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.*;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.UDataContainer;

/**
 * GE for helmet
 */
public class GE_Greaves extends UGameplayEffect {
    public GE_Greaves(UContextHandle context) {
        super(context);
    }

    public GE_Greaves(UContextHandle context,
                      USetByCallerMagnitudeSpec spec) {
        super(context, spec);
    }

    @Override
    protected UGameplayEffectData MakeEffectData() {
        return new UGameplayEffectData(EGameplayEffectDurationType.INFINITE, 0f, 0f);
    }

    @Override
    protected void MakeModifiers() {
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0, new FScalableFloat(0, UDataContainer.ATTRIBUTE_HealthMax), null, null, true, new FGameplayTag(UDataContainer.ATTRIBUTE_HealthMax)));
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0, new FScalableFloat(0, UDataContainer.ATTRIBUTE_Power), null, null, true, new FGameplayTag(UDataContainer.ATTRIBUTE_Power)));
    }
}
