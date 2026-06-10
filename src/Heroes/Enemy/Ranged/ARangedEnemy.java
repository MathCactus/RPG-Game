/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Enemy.Ranged;

import CoreSystems.AbilitySystem.Ability.Utils.UGameplayAbilityPayload;
import CoreSystems.AbilitySystem.Component.UAbilitySystemComponent;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreUtils.FTuple;
import CoreUtils.FVector2;
import GraFX.USpriteSheet;
import Heroes.Enemy.ANormalEnemy;
import Heroes.Enemy.Ranged.AttackAbility.GA_ERangedAttack;
import PhysiX.EMovement;
import PhysiX.UCollisionHandler;

import static GameBase.Core.GameModes.ADungeonOrLevelInstance.GetPlayerCharacter;

/**
 * Ranged enemy
 */
public class ARangedEnemy extends ANormalEnemy {
    /**
     * Animation related
     */
    public final int ShootFaceRightAnimationIndex       = 4;
    public final int ShootFaceLeftAnimationIndex        = ShootFaceRightAnimationIndex + 1;
    public final int ShootBulletFaceRightAnimationIndex = 12;
    public final int ShootBulletFaceLeftAnimationIndex  = ShootBulletFaceRightAnimationIndex + 1;
    public final int ReloadFaceRightAnimationIndex      = 6;
    public final int ReloadFaceLeftAnimationIndex       = ReloadFaceRightAnimationIndex + 1;
    public final int ReloadEndFaceRightAnimationIndex   = 8;
    public final int ReloadEndFaceLeftAnimationIndex    = ReloadEndFaceRightAnimationIndex + 1;
    public final int AIMING                             = 0;
    public final int SHOOTING_FIRST_BULLET              = 1;
    public final int SHOOTING_SECOND_BULLET             = 2;
    public final int RELOAD_START                       = 3;
    public final int RELOAD_END                         = 4;

    /**
     * Initialize the player
     *
     * @param Sheet       the player sprite sheet
     * @param SpawnOrigin where to spawn
     * @param ActorSize   the size of this actor
     * @param Level       the enemy level
     */
    public ARangedEnemy(USpriteSheet Sheet,
                        FVector2 SpawnOrigin,
                        int ActorSize,
                        float Level) {
        super(Sheet, SpawnOrigin, ActorSize, Level);
        HitFrontAnimIndex = 0;
        HitRightAnimIndex = 0;
        HitBackAnimIndex  = 0;
        HitLeftAnimIndex  = HitRightAnimIndex + 1;

        GetAbilitySystemComponent().GrantAbility(GA_ERangedAttack.class);

        //Aiming
        getActorAnimationSequence().AddDynamicNotify("AIM_L", new FTuple<>(ShootFaceLeftAnimationIndex, 7));
        getActorAnimationSequence().AddDynamicNotify("AIM_R", new FTuple<>(ShootFaceRightAnimationIndex, 7));

        //shooting
        getActorAnimationSequence().AddDynamicNotify("LShoot", new FTuple<>(ShootBulletFaceLeftAnimationIndex, 5));
        getActorAnimationSequence().AddDynamicNotify("RShoot", new FTuple<>(ShootBulletFaceRightAnimationIndex, 5));
        getActorAnimationSequence().AddDynamicNotify("LShoot2", new FTuple<>(ShootBulletFaceLeftAnimationIndex, 5));
        getActorAnimationSequence().AddDynamicNotify("RShoot2", new FTuple<>(ShootBulletFaceRightAnimationIndex, 5));
        getActorAnimationSequence().AddDynamicNotify("LShoot_E", new FTuple<>(ShootBulletFaceLeftAnimationIndex, 14));
        getActorAnimationSequence().AddDynamicNotify("RShoot_E", new FTuple<>(ShootBulletFaceRightAnimationIndex, 14));

        //reloading
        getActorAnimationSequence().AddDynamicNotify("REL_R", new FTuple<>(ReloadFaceRightAnimationIndex, 6));
        getActorAnimationSequence().AddDynamicNotify("REL_L", new FTuple<>(ReloadFaceLeftAnimationIndex, 6));
        getActorAnimationSequence().AddDynamicNotify("EREL_R", new FTuple<>(ReloadEndFaceRightAnimationIndex, 11));
        getActorAnimationSequence().AddDynamicNotify("EREL_L", new FTuple<>(ReloadEndFaceLeftAnimationIndex, 11));

        getMovementComponent().setSpeed(135f);
    }

    @Override
    protected void PreConstruct() {

        MoveRightAnimIndex         = 10;
        MoveLeftAnimIndex          = MoveRightAnimIndex + 1;
        MoveDownFaceRightAnimIndex = MoveRightAnimIndex;
        MoveUpFaceRightAnimIndex   = MoveRightAnimIndex;
        MoveDownFaceLeftAnimIndex  = MoveLeftAnimIndex;
        MoveUpFaceLeftAnimIndex    = MoveLeftAnimIndex;
        IdleRight                  = 2;
        IdleLeft                   = IdleRight + 1;
        SpawnMontageIndex          = 0;
        PlaySpawnMontage           = false;
        SightRadius                = 700f;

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
        if (SightSense.IsCircleColliding(PlayerCollision)) {
            GetAbilitySystemComponent().TryActivateAbilityByClass(GA_ERangedAttack.class);
        }
    }

    @Override
    protected void ProcessMovement(Double DeltaTime,
                                   UCollisionHandler PlayerCollision) {
        getMovementComponent().tick(DeltaTime, PlayerCollision, this, 1.3f);
    }

    @Override
    public void OnAnimationNotify(int AnimationIndex,
                                  String NotifyName) {
        super.OnAnimationNotify(AnimationIndex, NotifyName);
        if (NotifyName.startsWith("AIM_")) {
            UAbilitySystemComponent.SendGameplayEventToActor(this, new FGameplayTag("Shoot"), new UGameplayAbilityPayload(AIMING, new FGameplayTag(), GetPlayerCharacter().getActorCollision()));
        }
        if (NotifyName.endsWith("Shoot")) {
            UAbilitySystemComponent.SendGameplayEventToActor(this, new FGameplayTag("Shoot"), new UGameplayAbilityPayload(SHOOTING_FIRST_BULLET, new FGameplayTag(), GetPlayerCharacter().getActorCollision()));
        }
        if (NotifyName.endsWith("2")) {
            UAbilitySystemComponent.SendGameplayEventToActor(this, new FGameplayTag("Shoot"), new UGameplayAbilityPayload(SHOOTING_SECOND_BULLET, new FGameplayTag(), GetPlayerCharacter().getActorCollision()));
        }
        if (NotifyName.endsWith("_E")) {
            UAbilitySystemComponent.SendGameplayEventToActor(this, new FGameplayTag("Shoot"), new UGameplayAbilityPayload(RELOAD_START, new FGameplayTag(), GetPlayerCharacter().getActorCollision()));
        }
        if (NotifyName.startsWith("REL")) {
            UAbilitySystemComponent.SendGameplayEventToActor(this, new FGameplayTag("Shoot"), new UGameplayAbilityPayload(RELOAD_END, new FGameplayTag(), GetPlayerCharacter().getActorCollision()));
        }
        if (NotifyName.startsWith("EREL")) {
            UAbilitySystemComponent.SendGameplayEventToActor(this, new FGameplayTag("Shoot"), new UGameplayAbilityPayload(-1, new FGameplayTag(), GetPlayerCharacter().getActorCollision()));
        }
    }
}
