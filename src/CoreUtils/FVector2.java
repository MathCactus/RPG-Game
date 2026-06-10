/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreUtils;

/**
 * Custom Vector2 for our game
 */
public final class FVector2 {
    //This represents the world origin
    public static float AbsoluteX;
    public static float AbsoluteY;
    //This position is relative to the World
    public        float X;
    public        float Y;

    public FVector2() {
        X = 0;
        Y = 0;
    }

    public FVector2(float X,
                    float Y) {
        this.X = X;
        this.Y = Y;
    }

    public static void SetAbsolutePosition(float x,
                                           float y) {
        AbsoluteX = x;
        AbsoluteY = y;
    }

    /**
     * Project any screen position into the world
     *
     * @param ScreenPosition the position on the screen
     *
     * @return the world position
     */
    public static FVector2 getWorldProjection(FVector2 ScreenPosition) {
        return new FVector2(ScreenPosition.X + AbsoluteX, ScreenPosition.Y + AbsoluteY);
    }

    /**
     * Calculate the dot product between 2 vectors
     *
     * @param V1 the first vector
     * @param V2 the second vector
     *
     * @return the dot product
     */
    public static double DotProduct(FVector2 V1,
                                    FVector2 V2) {
        return (V1.X * V2.X) + (V1.Y * V2.Y);
    }

    public void SetXPos(float XPos) {
        this.X = XPos;
    }

    public void SetYPos(float YPos) {
        this.Y = YPos;
    }

    public void Add(float dx,
                    float dy) {
        X += dx;
        Y += dy;
    }

    /**
     * Projects our world position onto screen coordinates
     *
     * @return the screen coordinates
     */
    public FVector2 GetScreenPosition() {
        return new FVector2(X - AbsoluteX, Y - AbsoluteY);
    }

    /**
     * Normalize this vector
     */
    public final void Normalize() {
        float Magnitude = (float) Math.sqrt((X * X) + (Y * Y));
        if (Magnitude == 0) {
            X = 0;
            Y = 0;
        } else {
            X /= Magnitude;
            Y /= Magnitude;
        }
    }

    @Override
    public String toString() {
        return "FVector2{" + "XPos=" + X + ", YPos=" + Y + '}';
    }
}
