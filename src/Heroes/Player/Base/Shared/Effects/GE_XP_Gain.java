/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Player.Base.Shared.Effects;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.EGameplayEffectOperationType;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.UGameplayEffectData;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.UGameplayEffectModifier;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.USetByCallerMagnitudeSpec;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import Heroes.Global.CustomEffectExecutionCalculation.UCEEC_XP_Gain;

/**
 * Effect to calculate gained XPs
 */
public class GE_XP_Gain extends UGameplayEffect {
    public GE_XP_Gain(UContextHandle context) {
        super(context);
    }

    public GE_XP_Gain(UContextHandle context,
                      USetByCallerMagnitudeSpec spec) {
        super(context, spec);
    }

    @Override
    protected UGameplayEffectData MakeEffectData() {
        return null;
    }

    @Override
    protected void MakeModifiers() {
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.CUSTOM_EXECUTION_CALCULATION, UCEEC_XP_Gain.class, new FGameplayTag("Xp_Gain")

        ));
    }
}
