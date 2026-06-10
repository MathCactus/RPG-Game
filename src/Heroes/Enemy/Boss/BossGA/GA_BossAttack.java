/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Enemy.Boss.BossGA;

import CoreSystems.AbilitySystem.Ability.UGameplayAbility;
import CoreSystems.AbilitySystem.BaseActor.AASBaseActor;
import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.Utils.UContextHandle;
import CoreUtils.FVector2;
import CoreUtils.UMasterFunctionLibrary;
import GameBase.Core.GameModes.ADungeonOrLevelInstance;
import GraFX.USpriteSheet;
import Heroes.Enemy.Boss.ABoss;
import PhysiX.UProjectile;

import java.awt.image.BufferedImage;

/**
 * GA for the boss attacks
 * <p>
 * Spawns massive amounts of projectiles in a circular path
 */
public class GA_BossAttack extends UGameplayAbility {
    private static BufferedImage[] ProjectileImage = null;

    static {
        ProjectileImage = new USpriteSheet("/Boss/projectile.png", 640, 640, true).GetSpriteSequence(0);
    }

    private int NumberOfProjectiles = 20;
    private int radius              = 50;

    /**
     * Initialize the ability with a context
     *
     * @param context The ability Context
     */
    public GA_BossAttack(UContextHandle context) {
        super(context);
    }

    @Override
    protected Class<? extends UGameplayEffect> MakeCooldown() {
        return GE_BossAttackCooldown.class;
    }

    @Override
    protected Class<? extends UGameplayEffect> MakeCostEffect() {
        return null;
    }

    @Override
    protected void OnAbilityEnd() {

    }

    @Override
    protected void OnAbilityBegin() {
        if (!(GetOwner() instanceof ABoss)) {
            EndAbility();
            return;
        }

        for (int projectileIndex = 0; projectileIndex < NumberOfProjectiles; projectileIndex++) {
            double theta = projectileIndex * 2 * Math.PI / NumberOfProjectiles;
            float  x     = (float) (Math.sin(theta) * radius);
            float  y     = (float) (Math.cos(theta) * radius);

            ADungeonOrLevelInstance aDungeonOrLevelInstance = UMasterFunctionLibrary.GetDungeonInstance();
            if (aDungeonOrLevelInstance != null) {
                aDungeonOrLevelInstance.SpawnActorOfClass(UProjectile.class, new Class[]{FVector2.class,
                                                                                         BufferedImage[].class,
                                                                                         FVector2.class,
                                                                                         AASBaseActor.class}, new Object[]{
                        new FVector2(x + ((ABoss) GetOwner()).getWorldPosition().X, y + ((ABoss) GetOwner()).getWorldPosition().Y),
                        ProjectileImage,
                        new FVector2((float) Math.sin(theta), (float) Math.cos(theta)),
                        GetOwner()});
            }
        }
        CommitCooldownOnly(3f);
        EndAbility();
    }
}
