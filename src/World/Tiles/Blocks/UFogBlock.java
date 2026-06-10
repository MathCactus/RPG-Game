/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package World.Tiles.Blocks;

import CoreUtils.FVector2;
import PhysiX.UCollisionHandler;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;

/**
 * Fog block used in the fog of war system
 */
public class UFogBlock extends UMapBlock {
    private static BufferedImage Fog;

    static {
        try {
            Fog = ImageIO.read(Objects.requireNonNull(UFogBlock.class.getResource("/Map/fog.png")));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * constructor
     *
     * @param width         block width
     * @param height        block height
     * @param blockDisplay  block image
     * @param blockPosition block world position
     */
    public UFogBlock(int width,
                     int height,
                     BufferedImage blockDisplay,
                     FVector2 blockPosition) {
        super(width, height, blockDisplay, blockPosition);
    }

    @Override
    public boolean IsCollisionBlock(UCollisionHandler Other) {
        return false;
    }

    @Override
    public void Render(Graphics2D g) {
        if (Fog != null) g.drawImage(Fog, (int) BlockPosition.GetScreenPosition().X, (int) BlockPosition.GetScreenPosition().Y, Width, Height, null);
        else {
            g.setColor(Color.black);
            g.fillRect((int) BlockPosition.GetScreenPosition().X, (int) BlockPosition.GetScreenPosition().Y, Width, Height);
        }
    }
}
