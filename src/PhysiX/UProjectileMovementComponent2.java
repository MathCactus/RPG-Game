/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package PhysiX;

import CoreSystems.AbilitySystem.BaseActor.AASBaseActor;
import CoreUtils.FVector2;
import CoreUtils.UDataContainer;

import java.util.Vector;

/**
 * Projectile movement
 *
 * @deprecated trashed
 */
public class UProjectileMovementComponent2 {
    /**
     * tells the current State of the movement
     */
    protected boolean      IsGoingUp;
    protected boolean      IsGoingRight;
    protected boolean      IsGoingDown;
    protected boolean      IsGoingLeft;
    /**
     * X and Y motion
     */
    protected float        dx;
    protected float        dy;
    /**
     * Physics Variable
     */
    protected float        Speed = 150f;
    protected AASBaseActor Player;
    protected boolean      Missile;
    protected float        Rotation;
    /**
     * Vector
     */
    protected FVector2     VectorPlayer;
    protected FVector2     PositionProjectile;
    protected FVector2     TargetPosition;
    protected FVector2     Direction;

    /**
     * Build Projectile
     * <p>
     * Initialise variable
     *
     * @param position Projectile's position
     * @param Celerity Projectile's speed
     * @param Dir      Projectile's direction
     * @param Target   Projectile's target
     */
    public UProjectileMovementComponent2(FVector2 position,
                                         float Celerity,
                                         FVector2 Dir,
                                         AASBaseActor Target) {
        PositionProjectile = position;
        Speed              = Celerity;
        Direction          = Dir;
        Player             = Target;
        //        TargetPosition = Target.getWorldPosition();
    }

    /**
     * Simple Movement logic
     * <p>
     * Projectile Move in a straight line
     *
     * @param DeltaTime the time since last tick
     */
    public void tick(double DeltaTime) {

        float Delta;
        /*
         * Delta Conversion, our time
         */
        Delta = (float) (DeltaTime / UDataContainer.BILLION);

        /*
         * Distance = time * speed
         */
        float Distance = Delta * Speed;

        /* Target Movement logic
         *  Projectile target in a straight line
         *  TargetPosition, x and y of the target
         */
        if (TargetPosition != null && !Missile) {
            /*
             * New Vector between a target and
             */
            float ddx = PositionProjectile.X - TargetPosition.X;
            float ddy = PositionProjectile.Y - TargetPosition.Y;

            dx = ddx * Distance;
            dy = ddy * Distance;

            /**
             * Missile Movement logic
             * Projectile target like a missile
             */
        } else if (TargetPosition == null && Missile) {
            float targetX  = TargetPosition.X;
            float targetY  = TargetPosition.Y;
            float ease     = 2;
            float rotation = (float) (Math.atan2(targetY, targetX) * 180 / Math.PI);
            if (Math.abs(rotation - Rotation) > 180) {
                if (rotation > 0 && Rotation < 0) Rotation -= (360 - rotation + Rotation) / ease;
                else if (Rotation > 0 && rotation < 0) rotation += (360 - Rotation + rotation) / ease;
            } else if (rotation < Rotation) Rotation -= Math.abs(Rotation - rotation) / ease;
            else Rotation += Math.abs(rotation - Rotation) / ease;

            var vx = Speed * (90 - Math.abs(Rotation)) / 90;
            var vy = 0;
            if (Rotation < 0) vy = (int) (-Speed + Math.abs(vx));
            else vy = (int) (Speed - Math.abs(vx));

            dx += vx;
            dy += vy;
        } else {

            dx = Direction.X * Distance;
            dy = Direction.Y * Distance;
        }
    }

    /**
     * Target Movement logic
     * <p>
     * Projectile target in a straight line
     *
     * @param DeltaTime      the time since last tick
     * @param TargetPosition x and y of the target
     */
    public void tick(double DeltaTime,
                     Vector<Float> TargetPosition) {

        float Delta;
        /*
         * Delta Conversion, our time
         */
        Delta = (float) (DeltaTime / UDataContainer.BILLION);

        /*
         * Distance = time * speed
         */
        float Distance = Delta * Speed;

        /*
         * New Vector between a target and
         */
        float ddx = VectorPlayer.X - TargetPosition.firstElement();
        float ddy = VectorPlayer.Y - TargetPosition.lastElement();

        dx = ddx * Distance;
        dy = ddy * Distance;
    }

    /**
     * Missile Movement logic
     * <p>
     * Projectile target like a missile
     *
     * @param DeltaTime      the time since last tick
     * @param TargetPosition x and y of the target
     */
    public void tick(double DeltaTime,
                     Vector<Float> TargetPosition,
                     boolean bool) {

        float Delta;
        /*
         * Delta Conversion, our time
         */
        Delta = (float) (DeltaTime / UDataContainer.BILLION);

        /*
         * Distance = time * speed
         */
        float Distance = Delta * Speed;

        /*
         * New Vector between a target and
         */
        float ddx = dx - TargetPosition.firstElement();
        float ddy = dy - TargetPosition.lastElement();

        dx = ddx * Distance;
        dy = ddy * Distance;
    }

    /**
     * Get dx
     *
     * @return dx
     */
    public float getDx() {
        return dx;
    }

    /**
     * Get dy
     *
     * @return dy
     */
    public float getDy() {
        return dy;
    }
}


