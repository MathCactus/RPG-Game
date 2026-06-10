/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package PhysiX;

import CoreUtils.FVector2;
import CoreUtils.UDataContainer;

/**
 * Component that moves a projectile in a straight line
 */
public class UProjectileMovementComponent {
    private final FVector2 SpawnTransform;
    private       float    Speed = 150f;
    private       float    DeltaMovementX;
    private       float    DeltaMovementY;

    /**
     * Constructor
     *
     * @param speed          the projectile speed
     * @param spawnTransform direction vector
     */
    public UProjectileMovementComponent(float speed,
                                        FVector2 spawnTransform) {
        Speed          = speed;
        SpawnTransform = spawnTransform;
    }

    /**
     * Constructor
     *
     * @param spawnTransform direction vector
     */
    public UProjectileMovementComponent(FVector2 spawnTransform) {
        SpawnTransform = spawnTransform;
    }

    public void Tick(double DeltaTime) {
        float Delta = (float) (DeltaTime / UDataContainer.BILLION);
        DeltaMovementX = (Speed * Delta) * SpawnTransform.X;
        DeltaMovementY = (Speed * Delta) * SpawnTransform.Y;
    }

    public float getDeltaMovementX() {
        return DeltaMovementX;
    }

    public float getDeltaMovementY() {
        return DeltaMovementY;
    }
}
