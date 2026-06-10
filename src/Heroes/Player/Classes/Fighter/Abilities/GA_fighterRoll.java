/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Player.Classes.Fighter.Abilities;

import CoreSystems.AbilitySystem.Ability.UGameplayAbility;
import CoreSystems.AbilitySystem.Ability.Utils.EGameplayAbilityExecutionPolicy;
import CoreSystems.AbilitySystem.Ability.Utils.UGameplayAbilityPayload;
import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.FTriplet;
import CoreUtils.UDataContainer;
import GameBase.Core.GameModes.ADungeonOrLevelInstance;
import GameBase.Core.GameModes.AGameInstance;
import GraFX.PlayerUI.UserDefinedUI.UPlayerGameUIClass;
import Heroes.Player.Base.APlayerParentDummy;
import Heroes.Player.Classes.Fighter.Effects.Abilities.GE_fighterRollCooldown;
import Heroes.Player.Classes.Fighter.FighterClass.FighterClass;
import Heroes.Player.Classes.Tank.Effects.Abilities.GE_RollCost;

import java.awt.image.BufferedImage;
import java.util.ArrayList;

/**
 * Fighter roll Ability
 */
public class GA_fighterRoll extends UGameplayAbility {
    private FighterClass Caster;

    /**
     * Initialize the ability with a context
     *
     * @param context The ability Context
     */
    public GA_fighterRoll(UContextHandle context) {
        super(context);
    }

    @Override
    protected Class<? extends UGameplayEffect> MakeCooldown() {
        return GE_fighterRollCooldown.class;
    }

    @Override
    protected Class<? extends UGameplayEffect> MakeCostEffect() {
        return GE_RollCost.class;
    }

    @Override
    protected ArrayList<FGameplayTag> CancelAbilitiesWithTag() {
        return new ArrayList<>() {
            {
                add(new FGameplayTag(UDataContainer.GA_BaseAttack));
            }
        };
    }

    @Override
    protected ArrayList<FGameplayTag> BlockAbilitiesWithTag() {
        return new ArrayList<>() {
            {
                add(new FGameplayTag(UDataContainer.GA_BaseAttack));
            }
        };
    }

    @Override
    protected void OnAbilityEnd() {

    }

    @Override
    protected FTriplet<EGameplayAbilityExecutionPolicy, FGameplayTag, Boolean> AbilityExecutionPolicy() {
        return new FTriplet<>(EGameplayAbilityExecutionPolicy.EXEC_TRIGGERED_ON_EVENT, new FGameplayTag("Roll"), true);
    }

    @Override
    protected void OnAbilityBegin(UGameplayAbilityPayload Payload) {
        EndAbility();
    }

    @Override
    protected void LackOfResources() {
        if (GetOwner() != null && GetOwner() instanceof APlayerParentDummy) {
            ((UPlayerGameUIClass) ((APlayerParentDummy) GetOwner()).getUIReference()).getPrimary().InsufficientResources();
        }
    }

    @Override
    protected void OnAbilityBegin() {
        Caster = (FighterClass) GetOwner();

        if (!(AGameInstance.GetWorld() instanceof ADungeonOrLevelInstance)) {
            EndAbility();
            return;
        }
        //World instance
        ADungeonOrLevelInstance World = (ADungeonOrLevelInstance) AGameInstance.GetWorld();

        //if the caster is not the tank class then we don't care and end the ability
        //we don't commit any cost nor cooldown
        if (Caster == null) {
            EndAbility();
            return;
        }

        int             Index        = GetRollDirection();
        BufferedImage[] rollSequence = Caster.getActorVisual().GetSpriteSequence(Index);
        Caster.PlayAnimationMontage(rollSequence, rollSequence.length, 32, Index);
        Caster.getMovementComponent().ApplyRootMotion(0.4f, 200 * (Index == Caster.RollIndexFaceRight ? 1 : -1), 0);

        CommitCooldownOnly(Caster.getUIReference() == null
                           ? null
                           : ((UPlayerGameUIClass) Caster.getUIReference()).getPrimary());
        CommitCostOnly();
    }

    private int GetRollDirection() {
        return switch (Caster.getMovementComponent().getLastXAxisDirection()) {
            case RIGHT -> Caster.RollIndexFaceRight;
            case LEFT -> Caster.RollIndexFaceLeft;
            default -> 0;
        };
    }
}


