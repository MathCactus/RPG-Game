/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Player.Classes.Assassin.Effects;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.*;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.FQuadruplet;
import CoreUtils.UDataContainer;

/**
 * Heal effect
 */
public class GE_heal extends UGameplayEffect {
    public GE_heal(UContextHandle context) {
        super(context);
    }

    public GE_heal(UContextHandle context,
                   USetByCallerMagnitudeSpec spec) {
        super(context, spec);
    }

    @Override
    protected UGameplayEffectData MakeEffectData() {
        return new UGameplayEffectData(EGameplayEffectDurationType.INSTANT, 0f, 0f);
    }

    @Override
    protected void MakeModifiers() {
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.ATTRIBUTE_BASED, 0, new FScalableFloat(0f, UDataContainer.ATTRIBUTE_Health), null, new FQuadruplet<>(0.01f, 0f, 0f, new FScalableFloat(0, UDataContainer.ATTRIBUTE_HealthMax)), true, new FGameplayTag()));
    }
}
