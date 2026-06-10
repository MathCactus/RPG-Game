/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package World.Tiles.Blocks;

import CoreUtils.FVector2;
import PhysiX.UCollisionHandler;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * A block on the map that blocks entities movement
 */
public class UCollisionBlock extends UMapBlock {
    /**
     * constructor
     *
     * @param width         block width
     * @param height        block height
     * @param blockDisplay  block image
     * @param blockPosition block world position
     */
    public UCollisionBlock(int width,
                           int height,
                           BufferedImage blockDisplay,
                           FVector2 blockPosition) {
        super(width, height, blockDisplay, blockPosition);
    }

    @Override
    public boolean IsCollisionBlock(UCollisionHandler Other) {
        return true;
    }

    @Override
    public void Render(Graphics2D g) {
        super.Render(g);
    }
}
