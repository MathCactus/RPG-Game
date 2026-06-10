/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.Ability.Gameplay;

import CoreUtils.FVector2;
import InputHandler.InputMouseHandler;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * World reticules
 * <p>
 * Used to display reticules in the world
 */
public class UWoldReticule {
    /**
     * Reticule image
     */
    protected final BufferedImage Reticule;
    /**
     * Reticule position
     */
    public          FVector2      Position;
    /**
     * Reticule dimensions
     */
    public          int           Width, Height;

    /**
     * Constructor
     */
    private UWoldReticule() {
        Reticule = null;
    }

    /**
     * constructor
     *
     * @param reticule reticule image
     * @param position reticule initial position
     * @param width    reticule width
     * @param height   reticule height
     */
    public UWoldReticule(BufferedImage reticule,
                         FVector2 position,
                         int width,
                         int height) {
        Reticule = reticule;
        Position = position;
        Width    = width;
        Height   = height;
    }

    /**
     * Renders this reticle
     *
     * @param g the graphics to render on
     */
    public final void render(Graphics2D g) {
        Position = FVector2.getWorldProjection(new FVector2(InputMouseHandler.x, InputMouseHandler.y));
        g.drawImage(Reticule, (int) Position.GetScreenPosition().X - Width / 2, (int) Position.GetScreenPosition().Y - Height / 2, Width, Height, null);
    }
}
