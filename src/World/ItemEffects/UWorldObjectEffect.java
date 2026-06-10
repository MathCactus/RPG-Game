/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package World.ItemEffects;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.*;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.FQuadruplet;
import CoreUtils.UDataContainer;

/**
 * World Object
 */
public class UWorldObjectEffect extends UGameplayEffect {
    public UWorldObjectEffect(UContextHandle context) {
        super(context);
    }

    public UWorldObjectEffect(UContextHandle context,
                              USetByCallerMagnitudeSpec spec) {
        super(context, spec);
    }

    @Override
    protected UGameplayEffectData MakeEffectData() {
        return new UGameplayEffectData(EGameplayEffectDurationType.INSTANT, 0f, 0f);
    }

    @Override
    protected void MakeModifiers() {
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0, new FScalableFloat(0, UDataContainer.ATTRIBUTE_Gold), null, null, true, new FGameplayTag(UDataContainer.ATTRIBUTE_Gold)));
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.ATTRIBUTE_BASED, 1.2f, new FScalableFloat(0, UDataContainer.ATTRIBUTE_Health), null, new FQuadruplet<>(0.1f, 0f, 0f, new FScalableFloat(0, UDataContainer.ATTRIBUTE_HealthMax)), true, new FGameplayTag(UDataContainer.ATTRIBUTE_Health)));
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.ATTRIBUTE_BASED, 1.2f, new FScalableFloat(0, UDataContainer.ATTRIBUTE_Mana), null, new FQuadruplet<>(0.1f, 0f, 0f, new FScalableFloat(0, UDataContainer.ATTRIBUTE_ManaMax)), true, new FGameplayTag(UDataContainer.ATTRIBUTE_Mana)));
    }
}
