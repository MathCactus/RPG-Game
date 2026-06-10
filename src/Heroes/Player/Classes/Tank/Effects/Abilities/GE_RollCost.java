/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Player.Classes.Tank.Effects.Abilities;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.*;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.UDataContainer;

/**
 * Roll cost
 */
public class GE_RollCost extends UGameplayEffect {
    public GE_RollCost(UContextHandle context) {
        super(context);
    }

    public GE_RollCost(UContextHandle context,
                       USetByCallerMagnitudeSpec spec) {
        super(context, spec);
    }

    @Override
    protected UGameplayEffectData MakeEffectData() {
        return new UGameplayEffectData(EGameplayEffectDurationType.INSTANT, 0, 0);
    }

    @Override
    protected void MakeModifiers() {
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.ADD, -40, new FScalableFloat(0, UDataContainer.ATTRIBUTE_Mana), null, null, true, new FGameplayTag()));
    }
}
