/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GameBase.Core;

/**
 * Dynamic actors
 * <p>
 * implement this on objects that should tick over time each frame
 */
public interface IDynamic {
    /**
     * Event Tick, Called Every Frame
     *
     * @param DeltaTime Time Elapsed Since Last Tick in nanoseconds
     */
    void Tick(double DeltaTime);
}
