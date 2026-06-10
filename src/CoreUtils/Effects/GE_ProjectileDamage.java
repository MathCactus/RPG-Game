/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreUtils.Effects;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.*;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.FQuadruplet;
import CoreUtils.UDataContainer;

/**
 * Effect used on projectiles that deals 20% of max HP as damage
 */
public class GE_ProjectileDamage extends UGameplayEffect {
    public GE_ProjectileDamage(UContextHandle context) {
        super(context);
    }

    public GE_ProjectileDamage(UContextHandle context,
                               USetByCallerMagnitudeSpec spec) {
        super(context, spec);
    }

    @Override
    protected UGameplayEffectData MakeEffectData() {
        return new UGameplayEffectData(EGameplayEffectDurationType.INSTANT, 0, 0);
    }

    @Override
    protected void MakeModifiers() {
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.ATTRIBUTE_BASED, 0, new FScalableFloat(0f, UDataContainer.ATTRIBUTE_Health), null, new FQuadruplet<>(-0.2f, 0f, 0f, new FScalableFloat(0, UDataContainer.ATTRIBUTE_HealthMax)), true, new FGameplayTag()));
    }
}
