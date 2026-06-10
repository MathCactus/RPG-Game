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
 * Initialize our entities attributes
 */
public class GE_InitValues extends UGameplayEffect {
    /**
     * Instantiate GE with context
     *
     * @param context the GE context
     */
    public GE_InitValues(UContextHandle context) {
        super(context);
    }

    /**
     * Instantiate GE with context and user dynamic values
     *
     * @param context the GE context
     * @param spec    the GE SetByCaller Spec
     */
    public GE_InitValues(UContextHandle context,
                         USetByCallerMagnitudeSpec spec) {
        super(context, spec);
    }

    /**
     * Allow children to manipulate the GE data
     *
     * @return the new effect Data
     *
     * @see UGameplayEffectData
     */
    @Override
    protected UGameplayEffectData MakeEffectData() {
        return new UGameplayEffectData(EGameplayEffectDurationType.INSTANT, 0, 0);
    }

    /**
     * Allow children to override this method and add modifiers here
     */
    @Override
    protected void MakeModifiers() {
        //        UDataContainer.ATTRIBUTE_Health
        //        UDataContainer.ATTRIBUTE_HealthMax
        //        UDataContainer.ATTRIBUTE_HealthRegen
        //        UDataContainer.ATTRIBUTE_Mana
        //        UDataContainer.ATTRIBUTE_ManaMax
        //        UDataContainer.ATTRIBUTE_ManaRegen
        //        UDataContainer.ATTRIBUTE_Armor
        //        UDataContainer.ATTRIBUTE_Power
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0, new FScalableFloat(0, UDataContainer.ATTRIBUTE_Health), null, null, true, new FGameplayTag(UDataContainer.ATTRIBUTE_Health)));

        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0, new FScalableFloat(0, UDataContainer.ATTRIBUTE_HealthMax), null, null, true, new FGameplayTag(UDataContainer.ATTRIBUTE_HealthMax)));

        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0, new FScalableFloat(0, UDataContainer.ATTRIBUTE_HealthRegen), null, null, true, new FGameplayTag(UDataContainer.ATTRIBUTE_HealthRegen)));

        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0, new FScalableFloat(0, UDataContainer.ATTRIBUTE_Mana), null, null, true, new FGameplayTag(UDataContainer.ATTRIBUTE_Mana)));

        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0, new FScalableFloat(0, UDataContainer.ATTRIBUTE_ManaMax), null, null, true, new FGameplayTag(UDataContainer.ATTRIBUTE_ManaMax)));

        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0, new FScalableFloat(0, UDataContainer.ATTRIBUTE_ManaRegen), null, null, true, new FGameplayTag(UDataContainer.ATTRIBUTE_ManaRegen)));

        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0, new FScalableFloat(0, UDataContainer.ATTRIBUTE_Armor), null, null, true, new FGameplayTag(UDataContainer.ATTRIBUTE_Armor)));

        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0, new FScalableFloat(0, UDataContainer.ATTRIBUTE_Power), null, null, true, new FGameplayTag(UDataContainer.ATTRIBUTE_Power)));

        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0, new FScalableFloat(0, UDataContainer.ATTRIBUTE_CriticalRating), null, null, true, new FGameplayTag(UDataContainer.ATTRIBUTE_CriticalRating)));

        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0, new FScalableFloat(0, UDataContainer.ATTRIBUTE_CriticalDamage), null, null, true, new FGameplayTag(UDataContainer.ATTRIBUTE_CriticalDamage)));
    }
}
