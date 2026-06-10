/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Player.Classes.Tank.Effects.Abilities;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.*;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.UContextHandle;

/**
 * attack ability cooldown
 */
public class GE_BaseAttackCooldown extends UGameplayEffect {
    /**
     * Instantiate GE with context
     *
     * @param context the GE context
     */
    public GE_BaseAttackCooldown(UContextHandle context) {
        super(context);
    }

    /**
     * Instantiate GE with context and user dynamic values
     *
     * @param context the GE context
     * @param spec    the GE SetByCaller Spec
     */
    public GE_BaseAttackCooldown(UContextHandle context,
                                 USetByCallerMagnitudeSpec spec) {
        super(context, spec);
    }

    /**
     * Allow children to manipulate the GE data
     *
     * @return the new effect Data
     *
     * @see UGameplayEffectData
     */
    @Override
    protected UGameplayEffectData MakeEffectData() {
        return new UGameplayEffectData(EGameplayEffectDurationType.DURATION, 0, 0.2f);
    }

    /**
     * Allow children to override this method and add modifiers here
     */
    @Override
    protected void MakeModifiers() {

        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.SET_BY_CALLER, 1.5f, null, null, null, true, new FGameplayTag("BaseAttackCooldown")));
    }
}
