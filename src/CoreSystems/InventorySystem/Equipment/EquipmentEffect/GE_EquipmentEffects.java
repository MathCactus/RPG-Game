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
 * World Object
 */
public class GE_EquipmentEffects extends UGameplayEffect {
    public GE_EquipmentEffects(UContextHandle context) {
        super(context);
    }

    public GE_EquipmentEffects(UContextHandle context,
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
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0, new FScalableFloat(0, UDataContainer.ATTRIBUTE_HealthRegen), null, null, true, new FGameplayTag(UDataContainer.ATTRIBUTE_HealthRegen)));
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0, new FScalableFloat(0, UDataContainer.ATTRIBUTE_ManaMax), null, null, true, new FGameplayTag(UDataContainer.ATTRIBUTE_ManaMax)));
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0, new FScalableFloat(0, UDataContainer.ATTRIBUTE_ManaRegen), null, null, true, new FGameplayTag(UDataContainer.ATTRIBUTE_ManaRegen)));
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0, new FScalableFloat(0, UDataContainer.ATTRIBUTE_Armor), null, null, true, new FGameplayTag(UDataContainer.ATTRIBUTE_Armor)));
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0, new FScalableFloat(0, UDataContainer.ATTRIBUTE_Power), null, null, true, new FGameplayTag(UDataContainer.ATTRIBUTE_Power)));
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0, new FScalableFloat(0, UDataContainer.ATTRIBUTE_CriticalDamage), null, null, true, new FGameplayTag(UDataContainer.ATTRIBUTE_CriticalDamage)));
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0, new FScalableFloat(0, UDataContainer.ATTRIBUTE_CriticalRating), null, null, true, new FGameplayTag(UDataContainer.ATTRIBUTE_CriticalRating)));
    }
}
