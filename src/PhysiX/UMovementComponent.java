/**
 * @BarroisMathias
 */
package PhysiX;

import CoreSystems.AbilitySystem.BaseActor.AASBaseActor;
import CoreUtils.UDataContainer;
import InputHandler.InputKeyHandler;

/**
 * Component that allows entities to move
 * <p>
 * It does not move an entity literally speaking, however it calculates the movement vector based on some inputs for the entity to use at will
 */
public class UMovementComponent {

    //Movement Attributes We do not need more for now
    //Une fonction qui va appler toute les frames : tic, prend en para u n temps delta de type double, delta temps qui c'est ecouler depuis le dernier appel
    //Temps delta sert : mouvement constant malgré le fps
    //fonction tic update de temps réel les variables en dx et dy ( pos perso + delta )
    // en fonction de la direction changer les booléens
    //getteur bool et delta x et y, limité par une vitesse maximal
    //DIAGO priorité en haut a gauche
    /**
     * tells the current State of the movement
     */
    protected boolean            IsGoingUp;
    protected boolean            IsGoingRight;
    protected boolean            IsGoingDown;
    protected boolean            IsGoingLeft;
    /**
     * X and Y motion
     */
    protected float              dx;
    protected float              dy;
    /**
     * Acceleration physics
     */
    protected float              Speed              = 150f;
    private   boolean            IsAI;
    private   boolean            isMovementBlocked  = false;
    private   boolean            IsInRootMotion;
    private   float              rootMotionDx;
    private   float              rootMotionDy;
    private   EMovement          LastMovement       = EMovement.MOVEMENT_NONE;
    private   EMovement          CurrentMovement    = EMovement.MOVEMENT_NONE;
    //we consider we're facing the right on spawn
    private   EMovement          LastXAxisDirection = EMovement.RIGHT;
    private   float              rootMotionDuration = 0f;
    /**
     * The owner of this component
     */
    private   IMovementInterface Owner;

    private UMovementComponent() {

    }

    public UMovementComponent(IMovementInterface owner) {
        Owner = owner;
    }

    /**
     * Apply root motion to the owner
     * This motion blocks all the inputs
     *
     * @param duration
     * @param dx
     * @param dy
     */
    public void ApplyRootMotion(float duration,
                                float dx,
                                float dy) {
        //        LastXAxisDirection = dx < 0 ? EMovement.LEFT : EMovement.RIGHT;
        rootMotionDx       = dx / duration;
        rootMotionDy       = dy / duration;
        rootMotionDuration = duration;
        IsInRootMotion     = true;
    }

    /**
     * Simple AI Movement logic
     * <p>
     * Move in a straight line into our target
     *
     * @param DeltaTime       the time since last tick
     * @param PlayerCollision the player to track when in sight
     * @param AI              The AI we're attached to
     * @param ratio           The acceptance ratio
     */
    public void tick(double DeltaTime,
                     UCollisionHandler PlayerCollision,
                     AASBaseActor AI,
                     float ratio) {
        float Delta = (float) (DeltaTime / UDataContainer.BILLION);

        if (IsInRootMotion) {
            isMovementBlocked = true;
            dx                = Delta * rootMotionDx;
            dy                = Delta * rootMotionDy;
            rootMotionDuration -= Delta;
            if (rootMotionDuration <= 0) {
                IsInRootMotion = false;
            }
        } else if (isMovementBlocked) {
            dx = 0;
            dy = 0;
        } else {
            //we are underneath the player
            if (PlayerCollision.getPosition().Y + PlayerCollision.getCollisionSize() * ratio < AI.getWorldPosition().Y) {

                dy          = -Speed * Delta;
                IsGoingUp   = true;
                IsGoingDown = false;
                //we are above the player
            } else if (PlayerCollision.getPosition().Y - PlayerCollision.getCollisionSize() * ratio > AI.getWorldPosition().Y) {
                dy          = Speed * Delta;
                IsGoingUp   = false;
                IsGoingDown = true;
            } else {
                dy          = 0;
                IsGoingUp   = false;
                IsGoingDown = false;
            }
            //we are to the left of the player
            if (PlayerCollision.getPosition().X - PlayerCollision.getCollisionSize() * ratio > AI.getWorldPosition().X) {
                dx = Speed * Delta;
                if (IsGoingLeft) {
                } else {
                    IsGoingRight = true;
                    IsGoingLeft  = false;
                }
                //we are to the right of the player
            } else if (PlayerCollision.getPosition().X + PlayerCollision.getCollisionSize() * ratio < AI.getWorldPosition().X) {
                dx = -Speed * Delta;
                if (IsGoingRight) {
                } else {
                    IsGoingLeft  = true;
                    IsGoingRight = false;
                }
            } else {
                dx           = 0;
                IsGoingLeft  = false;
                IsGoingRight = false;
            }
        }

        CurrentMovement = SetMovement();
    }

    /**
     * Set the last movement
     *
     * @return the last movement direction
     */
    private EMovement SetMovement() {

        //NON-User friendly long line
        return (IsGoingLeft || IsGoingUp) ? ((IsGoingLeft && IsGoingUp) ? (EMovement.UP_AND_LEFT) :

                                             (IsGoingLeft)
                                             ? (IsGoingDown ? EMovement.DOWN_AND_LEFT : EMovement.LEFT)
                                             : (IsGoingRight ? EMovement.UP_AND_RIGHT : EMovement.UP)) :

               (IsGoingRight)
               ? (IsGoingDown ? EMovement.DOWN_AND_RIGHT : EMovement.RIGHT)
               : IsGoingDown ? EMovement.DOWN : EMovement.MOVEMENT_NONE;
    }

    /**
     * @param DeltaTime
     */
    public void tick(double DeltaTime) {
        //D=V*T, transformer T en seconde
        if (!isMovementBlocked) {
            float Delta;
            /*
             * Delta Conversion
             *
             */
            Delta = (float) (DeltaTime / UDataContainer.BILLION);


            /*
             *  See ApplyRootMotion
             */
            if (IsInRootMotion) {
                dx = Delta * rootMotionDx;
                dy = Delta * rootMotionDy;
                rootMotionDuration -= Delta;
                if (rootMotionDuration <= 0) {
                    IsInRootMotion = false;
                }
            } else {

                if (IsGoingUp) {
                    dy = -(Speed * Delta);
                }

                if (IsGoingDown) {
                    dy = (Speed * Delta);
                }

                if (!(IsGoingDown || IsGoingUp)) dy = 0;

                if (IsGoingLeft) {
                    dx = -(Speed * Delta);
                }

                if (IsGoingRight) {
                    dx = (Speed * Delta);
                }

                if (!(IsGoingLeft || IsGoingRight)) dx = 0;
            }

            /*
             *      D      V         *    T
             */

        }
    }

    /**
     * Demander Erwan pour le input
     */
    public void input(InputKeyHandler key) {

        if (LastMovement != CurrentMovement) {
            if (Owner != null) {
                Owner.OnMovementChanged(LastMovement, CurrentMovement, LastXAxisDirection);
            }
        }

        if (LastXAxisDirection != SetLastXAxisMovement()) {
            LastXAxisDirection = SetLastXAxisMovement();
        }

        LastMovement = SetMovement();

        if (!IsAI) {
            IsGoingUp    = key.getGoUp().isPressed();
            IsGoingLeft  = key.getGoLeft().isPressed();
            IsGoingRight = key.getGoRight().isPressed();
            IsGoingDown  = key.getGoDown().isPressed();
        }

        CurrentMovement = SetMovement();
    }

    private EMovement SetLastXAxisMovement() {

        return (IsGoingLeft || IsGoingRight) ? IsGoingLeft ? EMovement.LEFT : EMovement.RIGHT : LastXAxisDirection;
    }

    public void setAI(boolean AI) {
        IsAI = AI;
    }

    /**
     * Get dx
     *
     * @return IsGoing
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

    /**
     * Get IsGoingUp
     *
     * @return IsGoingUp
     */
    public boolean isGoingUp() {
        return IsGoingUp;
    }

    /**
     * Get IsGoingRight
     *
     * @return IsGoingRight
     */
    public boolean isGoingRight() {
        return IsGoingRight;
    }

    /**
     * Get IsGoingDown
     *
     * @return IsGoingDown
     */
    public boolean isGoingDown() {
        return IsGoingDown;
    }

    /**
     * Get Is IsGoingLeft
     *
     * @return IsGoingLeft
     */
    public boolean isGoingLeft() {
        return IsGoingLeft;
    }

    /**
     * Set IsGoingUp
     *
     * @param bol
     */
    public void setIsGoingUp(boolean bol) {
        IsGoingUp = bol;
    }

    /**
     * Set IsGoingDown
     *
     * @param bol
     */
    public void setIsGoingDown(boolean bol) {
        IsGoingDown = bol;
    }

    /**
     * Set IsGoingLeft
     *
     * @param bol
     */
    public void setIsGoingLeft(boolean bol) {
        IsGoingLeft = bol;
    }

    /**
     * Set IsGoingRight
     *
     * @param bol
     */
    public void setIsGoingRight(boolean bol) {
        IsGoingRight = bol;
    }

    public void setMovementBlocked(boolean movementBlocked) {
        isMovementBlocked = movementBlocked;
        //        dx = 0;
        //        dy = 0;
        CurrentMovement = EMovement.MOVEMENT_NONE;
        IsGoingUp       = false;
        IsGoingRight    = false;
        IsGoingDown     = false;
        IsGoingLeft     = false;
    }

    public void setSpeed(float speed) {
        Speed = speed;
    }

    public EMovement getLastMovement() {
        return LastMovement;
    }

    public EMovement getLastXAxisDirection() {
        return LastXAxisDirection;
    }

    public boolean isInRootMotion() {
        return IsInRootMotion;
    }

    @Override
    public String toString() {
        return "UMovementComponent{" + "LastMovement=" + LastMovement + ", CurrentMovement=" + CurrentMovement + '}';
    }
}
