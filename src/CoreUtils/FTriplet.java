/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreUtils;

import java.io.Serializable;

/**
 * Holds a triplet of data (A,B,C)
 *
 * @param <T> Data Type
 * @param <E> Data Type
 * @param <S> Data Type
 */
public class FTriplet<T, E, S> implements Serializable {
    /**
     * Data type
     */
    public final T FirstValue;
    /**
     * Data type
     */
    public final E SecondValue;
    /**
     * Data type
     */
    public final S ThirdValue;

    /**
     * Constructor
     */
    private FTriplet() {
        FirstValue  = null;
        SecondValue = null;
        ThirdValue  = null;
    }

    /**
     * Constructor
     *
     * @param firstValue  value
     * @param secondValue value
     * @param thirdValue  value
     */
    public FTriplet(T firstValue,
                    E secondValue,
                    S thirdValue) {
        FirstValue  = firstValue;
        SecondValue = secondValue;
        ThirdValue  = thirdValue;
    }

    @Override
    public String toString() {
        return "FTriplet{" + "FirstValue=" + FirstValue + ", SecondValue=" + SecondValue + ", ThirdValue=" + ThirdValue + '}';
    }
}
