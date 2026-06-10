/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Enemy.specialEnemy;

import CoreSystems.AbilitySystem.Ability.Utils.UGameplayAbilityPayload;
import CoreSystems.AbilitySystem.Component.UAbilitySystemComponent;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreUtils.FTuple;
import CoreUtils.FVector2;
import CoreUtils.UMasterFunctionLibrary;
import GraFX.USpriteSheet;
import Heroes.Enemy.ANormalEnemy;
import Heroes.Enemy.specialEnemy.AttackAbility.GA_WizardAttack;
import PhysiX.EMovement;
import PhysiX.UCollisionHandler;

import static GameBase.Core.GameModes.ADungeonOrLevelInstance.GetPlayerCharacter;

/**
 * Wizard enemy
 */
public class AWizard extends ANormalEnemy {
    /**
     * Attack montage for a combo system
     */
    public final int Attack01MontageIndexFaceRight = 0;
    public final int Attack02MontageIndexFaceRight = 2;

    /**
     * Initialize the player
     *
     * @param Sheet       the player sprite sheet
     * @param SpawnOrigin where to spawn
     * @param ActorSize   the size of this actor
     * @param Level       the enemy level
     */
    public AWizard(USpriteSheet Sheet,
                   FVector2 SpawnOrigin,
                   int ActorSize,
                   float Level) {
        super(Sheet, SpawnOrigin, ActorSize, Level);

        GetAbilitySystemComponent().GrantAbility(GA_WizardAttack.class);

        getActorAnimationSequence().AddDynamicNotify("Damage_" + Attack01MontageIndexFaceRight, new FTuple<>(Attack01MontageIndexFaceRight, 4));
        getActorAnimationSequence().AddDynamicNotify("Damage_" + Attack01MontageIndexFaceRight + 1, new FTuple<>(Attack01MontageIndexFaceRight + 1, 4));

        getActorAnimationSequence().AddDynamicNotify("Damage_" + Attack02MontageIndexFaceRight, new FTuple<>(Attack02MontageIndexFaceRight, 4));
        getActorAnimationSequence().AddDynamicNotify("Damage_" + Attack02MontageIndexFaceRight + 1, new FTuple<>(Attack02MontageIndexFaceRight + 1, 4));

        HitFrontAnimIndex     = 14;
        HitRightAnimIndex     = 14;
        HitBackAnimIndex      = 15;
        HitLeftAnimIndex      = HitRightAnimIndex + 1;
        CurrentAnimationIndex = 0;
    }

    @Override
    protected void PreConstruct() {
        super.PreConstruct();
        MoveRightAnimIndex         = 12;
        MoveLeftAnimIndex          = MoveRightAnimIndex + 1;
        MoveDownFaceRightAnimIndex = MoveRightAnimIndex;
        MoveUpFaceRightAnimIndex   = MoveRightAnimIndex;
        MoveDownFaceLeftAnimIndex  = MoveLeftAnimIndex;
        MoveUpFaceLeftAnimIndex    = MoveLeftAnimIndex;
        IdleRight                  = 8;
        IdleLeft                   = IdleRight + 1;
        SpawnMontageIndex          = 5;
        PlaySpawnMontage           = false;

        getMovementComponent().setAI(true);
    }

    @Override
    public void OnMovementChanged(EMovement OldMovement,
                                  EMovement NewMovement,
                                  EMovement AxisComponent) {

    }

    @Override
    public void Tick(Double DeltaTime,
                     UCollisionHandler PlayerCollision) {
        super.Tick(DeltaTime, PlayerCollision);
        if (UMasterFunctionLibrary.DistanceTo(getWorldPosition(), PlayerCollision.getPosition()) < getActorSize() * 0.8f) {
            GetAbilitySystemComponent().TryActivateAbilityByClass(GA_WizardAttack.class);
        }
    }

    @Override
    public void OnAnimationNotify(int AnimationIndex,
                                  String NotifyName) {
        if (NotifyName.startsWith("Damage_")) UAbilitySystemComponent.SendGameplayEventToActor(this, new FGameplayTag("Damage"), new UGameplayAbilityPayload(0, new FGameplayTag(), GetPlayerCharacter().getActorCollision()));
    }
}
