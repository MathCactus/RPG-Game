/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Player.Classes.Tank.Effects.Abilities;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.EGameplayEffectOperationType;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.UGameplayEffectData;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.UGameplayEffectModifier;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.USetByCallerMagnitudeSpec;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import Heroes.Global.CustomEffectExecutionCalculation.UCEEC_Damage;

/**
 * Attack ability Damage
 */
public class GE_BaseAttackDamage extends UGameplayEffect {
    /**
     * constructor
     *
     * @param context ability context
     */
    public GE_BaseAttackDamage(UContextHandle context) {
        super(context);
    }

    /**
     * constructor
     *
     * @param context ability context
     * @param spec    effect SetByCallerSpec
     */
    public GE_BaseAttackDamage(UContextHandle context,
                               USetByCallerMagnitudeSpec spec) {
        super(context, spec);
    }

    @Override
    protected UGameplayEffectData MakeEffectData() {
        return null;
    }

    @Override
    protected void MakeModifiers() {

        //this modifier means:
        //  1) use a custom calculation class (here is the UCEEC_Damage )
        //  2) give this modifier the tag "BasicAttackDamage"
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.CUSTOM_EXECUTION_CALCULATION, UCEEC_Damage.class, new FGameplayTag("BasicAttackDamage")));
    }
}
