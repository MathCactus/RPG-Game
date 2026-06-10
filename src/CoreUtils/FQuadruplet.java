/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreUtils;

import java.io.Serializable;

/**
 * Holds a Quadruplet of data (A,B,C,D)
 *
 * @param <T> quadruplet datatype
 * @param <E> quadruplet datatype
 * @param <S> quadruplet datatype
 * @param <V> quadruplet datatype
 */
public class FQuadruplet<T, E, S, V> implements Serializable {
    /**
     * Quadruplet Data Type
     */
    public final T FirstValue;
    /**
     * Quadruplet Data Type
     */
    public final E SecondValue;
    /**
     * Quadruplet Data Type
     */
    public final S ThirdValue;
    /**
     * Quadruplet Data Type
     */
    public final V FourthValue;

    /**
     * Constructor
     */
    private FQuadruplet() {
        FirstValue  = null;
        SecondValue = null;
        ThirdValue  = null;
        FourthValue = null;
    }

    /**
     * @param firstValue  first Value
     * @param secondValue second Value
     * @param thirdValue  third Value
     * @param fourthValue fourth Value
     */
    public FQuadruplet(T firstValue,
                       E secondValue,
                       S thirdValue,
                       V fourthValue) {
        FirstValue  = firstValue;
        SecondValue = secondValue;
        ThirdValue  = thirdValue;
        FourthValue = fourthValue;
    }

    @Override
    public String toString() {
        return "FQuadruplet{" + "FirstValue=" + FirstValue + ", SecondValue=" + SecondValue + ", ThirdValue=" + ThirdValue + ", FourthValue=" + FourthValue + '}';
    }
}