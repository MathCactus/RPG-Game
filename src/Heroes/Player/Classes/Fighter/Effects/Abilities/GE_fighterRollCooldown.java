/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Player.Classes.Fighter.Effects.Abilities;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.EGameplayEffectDurationType;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.UGameplayEffectData;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.USetByCallerMagnitudeSpec;
import CoreSystems.AbilitySystem.Utils.UContextHandle;

/**
 * Fighter roll cooldown effect
 */
public class GE_fighterRollCooldown extends UGameplayEffect {
    public GE_fighterRollCooldown(UContextHandle context) {
        super(context);
    }

    public GE_fighterRollCooldown(UContextHandle context,
                                  USetByCallerMagnitudeSpec spec) {
        super(context, spec);
    }

    @Override
    protected UGameplayEffectData MakeEffectData() {
        return new UGameplayEffectData(EGameplayEffectDurationType.DURATION, 0, 3);
    }

    @Override
    protected void MakeModifiers() {

    }
}
