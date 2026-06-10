/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Enemy.Boss.BossGA;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.EGameplayEffectDurationType;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.UGameplayEffectData;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.USetByCallerMagnitudeSpec;
import CoreSystems.AbilitySystem.Utils.UContextHandle;

/**
 * GE for boss attacks cooldown
 */
public class GE_BossAttackCooldown extends UGameplayEffect {
    public GE_BossAttackCooldown(UContextHandle context) {
        super(context);
    }

    public GE_BossAttackCooldown(UContextHandle context,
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
