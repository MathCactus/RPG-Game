/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Player.Classes.Tank.Effects;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.*;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.FQuadruplet;
import CoreUtils.UDataContainer;

import java.util.ArrayList;
import java.util.Collections;

/**
 * Heal effect test
 */
public class PlayerHeal extends UGameplayEffect {
    public PlayerHeal(UContextHandle context) {
        super(context);
    }

    public PlayerHeal(UContextHandle context,
                      USetByCallerMagnitudeSpec spec) {
        super(context, spec);
    }

    @Override
    public UGameplayEffectData MakeEffectData() {
        return new UGameplayEffectData(EGameplayEffectDurationType.INSTANT, 0f, 0f);
    }

    @Override
    protected void MakeModifiers() {
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 0f, new FScalableFloat(0f, UDataContainer.ATTRIBUTE_Health), new ArrayList<>(Collections.singleton(new FGameplayTag("Test"))), new FQuadruplet<>(1.0f, 0.0f, 0.0f, new FScalableFloat(0f, "HealthRegen")), true, new FGameplayTag("Heal")));
    }
}
