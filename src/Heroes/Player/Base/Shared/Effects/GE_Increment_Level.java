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
 * GE to increment the level by one
 */
public class GE_Increment_Level extends UGameplayEffect {
    public GE_Increment_Level(UContextHandle context) {
        super(context);
    }

    public GE_Increment_Level(UContextHandle context,
                              USetByCallerMagnitudeSpec spec) {
        super(context, spec);
    }

    @Override
    protected UGameplayEffectData MakeEffectData() {
        return new UGameplayEffectData(EGameplayEffectDurationType.INSTANT, 0, 0);
    }

    @Override
    protected void MakeModifiers() {
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 1f, new FScalableFloat(0, UDataContainer.ATTRIBUTE_Level), null, null, false, new FGameplayTag(UDataContainer.ATTRIBUTE_Level)));
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.ADD, 50f, new FScalableFloat(0, UDataContainer.ATTRIBUTE_Gold), null, null, true, new FGameplayTag()));
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.MULTIPLY, 1.02f, new FScalableFloat(0, UDataContainer.ATTRIBUTE_Power), null, null, true, new FGameplayTag()));
    }
}
