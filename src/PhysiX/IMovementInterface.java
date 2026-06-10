/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package PhysiX;

/**
 * On movement changed callback
 */
public interface IMovementInterface {
    /**
     * Notifies when a movement has changed
     *
     * @param OldMovement        the old movement direction
     * @param NewMovement        the new movement direction
     * @param LastXAxisDirection The Last X Axis Direction
     */
    void OnMovementChanged(EMovement OldMovement,
                           EMovement NewMovement,
                           EMovement LastXAxisDirection);
}
