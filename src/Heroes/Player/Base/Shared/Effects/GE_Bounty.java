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
 * Bounty for kills
 */
public class GE_Bounty extends UGameplayEffect {
    public GE_Bounty(UContextHandle context) {
        super(context);
    }

    public GE_Bounty(UContextHandle context,
                     USetByCallerMagnitudeSpec spec) {
        super(context, spec);
    }

    @Override
    protected UGameplayEffectData MakeEffectData() {
        return new UGameplayEffectData(EGameplayEffectDurationType.INSTANT, 0, 0);
    }

    @Override
    protected void MakeModifiers() {
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.ADD, 5f, new FScalableFloat(0, UDataContainer.ATTRIBUTE_Gold), null, null, true, new FGameplayTag()));
    }
}
