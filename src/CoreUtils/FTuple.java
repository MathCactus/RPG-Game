/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreUtils;

import java.io.Serializable;

/**
 * Simple Class To store a tuple
 *
 * @param <S> the first tuple type
 * @param <T> the second tuple type
 */
public class FTuple<S, T> implements Serializable {
    /**
     * Data type
     */
    public final S FirstPair;
    /**
     * Data type
     */
    public final T SecondPair;

    /**
     * Constructor
     */
    public FTuple() {
        this.FirstPair  = null;
        this.SecondPair = null;
    }

    /**
     * Constructor
     *
     * @param FirstPair  first pair
     * @param SecondPair second pair
     */
    public FTuple(S FirstPair,
                  T SecondPair) {
        this.FirstPair  = FirstPair;
        this.SecondPair = SecondPair;
    }

    @Override
    public String toString() {
        return "FTuple{" + "FirstPair=" + FirstPair + ", SecondPair=" + SecondPair + '}';
    }
}
