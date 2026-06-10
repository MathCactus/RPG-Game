/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Player.Classes.Tank.Abilities;

import CoreSystems.AbilitySystem.Ability.UGameplayAbility;
import CoreSystems.AbilitySystem.Ability.Utils.EGameplayAbilityExecutionPolicy;
import CoreSystems.AbilitySystem.Ability.Utils.UGameplayAbilityPayload;
import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.FTriplet;
import GraFX.PlayerUI.UserDefinedUI.UPlayerGameUIClass;
import Heroes.Player.Classes.Tank.Effects.Abilities.GE_PassiveArmor;
import Heroes.Player.Classes.Tank.TankClass.TankClass;

/**
 * Ability that grants passive armor while the player is critically wounded
 */
public class GA_PassiveArmor extends UGameplayAbility {
    /**
     * Initialize the ability with a context
     *
     * @param context The ability Context
     */
    public GA_PassiveArmor(UContextHandle context) {
        super(context);
    }

    @Override
    protected Class<? extends UGameplayEffect> MakeCooldown() {
        return null;
    }

    @Override
    protected Class<? extends UGameplayEffect> MakeCostEffect() {
        return null;
    }

    @Override
    protected void OnAbilityEnd() {
        if (GetOwner() instanceof TankClass) {
            ((UPlayerGameUIClass) ((TankClass) GetOwner()).getUIReference()).getSecondary().setEnabled(false);
            GetOwner().GetAbilitySystemComponent().RemoveGameplayEffect(GE_PassiveArmor.class);
        }
    }

    @Override
    protected FTriplet<EGameplayAbilityExecutionPolicy, FGameplayTag, Boolean> AbilityExecutionPolicy() {
        return new FTriplet<>(EGameplayAbilityExecutionPolicy.EXEC_WHILE_TAG_PRESENT, new FGameplayTag("Wounded"), false);
    }

    @Override
    protected void OnAbilityBegin(UGameplayAbilityPayload payload) {
        if (GetOwner() instanceof TankClass) {
            ((UPlayerGameUIClass) ((TankClass) GetOwner()).getUIReference()).getSecondary().setEnabled(true);
            GetOwner().GetAbilitySystemComponent().ApplyGameplayEffectToSelf(GE_PassiveArmor.class);
        }
    }
}
