/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package World.Tiles.Blocks;

import CoreUtils.FVector2;
import PhysiX.UCollisionHandler;

import java.awt.image.BufferedImage;

/**
 * Block that allows player to complete dungeons
 */
public class UExitBlock extends UCollisionBlock {
    /**
     * constructor
     *
     * @param width         block width
     * @param height        block height
     * @param blockDisplay  block image
     * @param blockPosition block world position
     */
    public UExitBlock(int width,
                      int height,
                      BufferedImage blockDisplay,
                      FVector2 blockPosition) {
        super(width, height, blockDisplay, blockPosition);
    }

    @Override
    public boolean IsCollisionBlock(UCollisionHandler Other) {
        return true;
    }
}
