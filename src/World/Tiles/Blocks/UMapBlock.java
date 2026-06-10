/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package World.Tiles.Blocks;

import CoreUtils.FVector2;
import PhysiX.UCollisionHandler;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Represents a block on our map
 */
public abstract class UMapBlock {
    /**
     * block wifth
     */
    protected int           Width;
    /**
     * block height
     */
    protected int           Height;
    /**
     * block image
     */
    protected BufferedImage BlockDisplay;
    /**
     * block world position
     */
    protected FVector2      BlockPosition;

    /**
     * constructor
     *
     * @param width         block width
     * @param height        block height
     * @param blockDisplay  block image
     * @param blockPosition block world position
     */
    public UMapBlock(int width,
                     int height,
                     BufferedImage blockDisplay,
                     FVector2 blockPosition) {
        Width         = width;
        Height        = height;
        BlockDisplay  = blockDisplay;
        BlockPosition = blockPosition;
    }

    /**
     * tells if its a collision block
     *
     * @param Other the other collision to check against
     *
     * @return true if its a collision block
     */
    public abstract boolean IsCollisionBlock(UCollisionHandler Other);

    /**
     * Render this block
     *
     * @param g the graphics to render on
     */
    public void Render(Graphics2D g) {
        g.drawImage(BlockDisplay, (int) BlockPosition.GetScreenPosition().X, (int) BlockPosition.GetScreenPosition().Y, Width, Height, null);
    }
}
