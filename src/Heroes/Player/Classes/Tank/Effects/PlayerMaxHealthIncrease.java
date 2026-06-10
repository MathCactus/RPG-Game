/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Player.Classes.Tank.Effects;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.EGameplayEffectDurationType;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.EGameplayEffectOperationType;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.UGameplayEffectData;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.UGameplayEffectModifier;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.FQuadruplet;

/**
 * basic regeneration overtime example effect
 */
public class PlayerMaxHealthIncrease extends UGameplayEffect {
    public PlayerMaxHealthIncrease(UContextHandle context) {
        super(context);
    }

    @Override
    public UGameplayEffectData MakeEffectData() {
        return new UGameplayEffectData(EGameplayEffectDurationType.INFINITE, 0, 5);
    }

    @Override
    protected void MakeModifiers() {
        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.ADD, 5, new FScalableFloat(0, "MaxHealth"), null, new FQuadruplet<>(1.0f, 0.0f, 0.0f, new FScalableFloat(0, "MaxHealth")), true, null));

        AddDynamicModifiers(new UGameplayEffectModifier(EGameplayEffectOperationType.ADD, 5, new FScalableFloat(0, "Mana"), null, new FQuadruplet<>(1.0f, 0.0f, 0.0f, new FScalableFloat(0, "Mana")), true, null));
    }
}
