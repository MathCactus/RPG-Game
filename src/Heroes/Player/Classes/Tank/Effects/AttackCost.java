/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Player.Classes.Tank.Effects;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.*;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.UDataContainer;

/**
 * example of cost effect
 */
public class AttackCost extends UGameplayEffect {
    /**
     * Instantiate GE with context
     *
     * @param context the GE context
     */
    public AttackCost(UContextHandle context) {
        super(context);
    }

    /**
     * Instantiate GE with context and user dynamic values
     *
     * @param context the GE context
     * @param spec    the GE SetByCaller Spec
     */
    public AttackCost(UContextHandle context,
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
        return new UGameplayEffectData(EGameplayEffectDurationType.INSTANT, 0, 0);
    }

    /**
     * Allow children to override this method and add modifiers here
     */
    @Override
    protected void MakeModifiers() {
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.ADD, -15, new FScalableFloat(0, UDataContainer.ATTRIBUTE_Mana), null, null, true, new FGameplayTag("AttackCost")));
    }
}
