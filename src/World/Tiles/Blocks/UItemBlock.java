/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package World.Tiles.Blocks;

import CoreUtils.FVector2;
import GameBase.Items.UItem;
import GameBase.Items.UWorldItem;
import PhysiX.UCollisionHandler;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * items on the world
 */
public class UItemBlock extends UCollisionBlock {
    /**
     * The item object this item block holds
     */
    private final UItem item;

    /**
     * constructor
     *
     * @param width         block width
     * @param height        block height
     * @param blockDisplay  block image
     * @param blockPosition block world position
     * @param BlockIndex    block index
     */
    public UItemBlock(int width,
                      int height,
                      BufferedImage blockDisplay,
                      FVector2 blockPosition,
                      int BlockIndex) {
        super(width, height, blockDisplay, blockPosition);
        item = new UWorldItem(1, BlockIndex);
    }

    /**
     * gets the item attached to this block
     *
     * @return the item attached to this block
     */
    public UItem getItem() {
        return item;
    }

    /**
     * tells if its a collision block
     *
     * @param Other the other collision to check against
     *
     * @return true if its a collision block
     */
    @Override
    public boolean IsCollisionBlock(UCollisionHandler Other) {
        return true;
    }

    @Override
    public void Render(Graphics2D g) {
        super.Render(g);
    }
}
