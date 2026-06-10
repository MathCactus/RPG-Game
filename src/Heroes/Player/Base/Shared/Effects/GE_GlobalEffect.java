/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Player.Base.Shared.Effects;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.*;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.FQuadruplet;
import CoreUtils.UDataContainer;

/**
 * Global Regeneration
 */
public class GE_GlobalEffect extends UGameplayEffect {
    /**
     * Instantiate GE with context
     *
     * @param context the GE context
     */
    public GE_GlobalEffect(UContextHandle context) {
        super(context);
    }

    /**
     * Instantiate GE with context and user dynamic values
     *
     * @param context the GE context
     * @param spec    the GE SetByCaller Spec
     */
    public GE_GlobalEffect(UContextHandle context,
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
        return new UGameplayEffectData(EGameplayEffectDurationType.INFINITE, 1, 0);
    }

    /**
     * Allow children to override this method and add modifiers here
     */
    @Override
    protected void MakeModifiers() {
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.ATTRIBUTE_BASED, 0, new FScalableFloat(0, UDataContainer.ATTRIBUTE_Health), null, new FQuadruplet<>(1f, 0f, 0f, new FScalableFloat(0, UDataContainer.ATTRIBUTE_HealthRegen)), true, new FGameplayTag()));
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.ATTRIBUTE_BASED, 0, new FScalableFloat(0, UDataContainer.ATTRIBUTE_Mana), null, new FQuadruplet<>(1f, 0f, 0f, new FScalableFloat(0, UDataContainer.ATTRIBUTE_ManaRegen)), true, new FGameplayTag()));
    }
}
