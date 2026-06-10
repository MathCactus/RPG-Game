/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Player.Classes.Tank.Effects.Abilities;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.EGameplayEffectDurationType;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.UGameplayEffectData;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.USetByCallerMagnitudeSpec;
import CoreSystems.AbilitySystem.Utils.UContextHandle;

/**
 * Roll cooldown effects
 */
public class GE_RollCooldown extends UGameplayEffect {
    public GE_RollCooldown(UContextHandle context) {
        super(context);
    }

    public GE_RollCooldown(UContextHandle context,
                           USetByCallerMagnitudeSpec spec) {
        super(context, spec);
    }

    @Override
    protected UGameplayEffectData MakeEffectData() {
        return new UGameplayEffectData(EGameplayEffectDurationType.DURATION, 0, 5);
    }

    @Override
    protected void MakeModifiers() {

    }
}
