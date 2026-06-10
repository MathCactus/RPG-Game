/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package World.Tiles.Blocks;

import CoreUtils.FVector2;
import CoreUtils.UDataContainer;
import CoreUtils.UMasterFunctionLibrary;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * ?????? Easter EGGY BLOCCY xD
 * <p>
 * This bloCC goes ***Y E S***
 */
public class UYESBlock extends UCollisionBlock {
    private static final String[] YES = new String[]{"This is my no-no square.",
                                                     "Ayo where da pizza.",
                                                     "Zzz...",
                                                     "Stop annoying me.",
                                                     "Order guides you.",
                                                     "I will have order.",
                                                     "What's 9+10? 21? You stupid.",
                                                     "knock knock.",
                                                     "*Snores*",
                                                     "And then Stanley left.",
                                                     "I've seen and heard so much things...",
                                                     "Stop right there! You violated the law!",
                                                     "EL WIWI."
    };
    private              String   CurrentQuote;

    /**
     * constructor
     *
     * @param width         block width
     * @param height        block height
     * @param blockDisplay  block image
     * @param blockPosition block world position
     */
    public UYESBlock(int width,
                     int height,
                     BufferedImage blockDisplay,
                     FVector2 blockPosition) {
        super(width, height, blockDisplay, blockPosition);
    }

    /**
     * interacts with this ???? being xD
     */
    public void Interact() {
        CurrentQuote = YES[UMasterFunctionLibrary.RandInt(0, YES.length)];
    }

    @Override
    public void Render(Graphics2D g) {
        super.Render(g);
        if (CurrentQuote != null) {

            g.setFont(UDataContainer.GameFont.deriveFont(14f));

            int       W         = (int) (g.getFontMetrics().stringWidth(CurrentQuote) * 1.3f);
            Rectangle Rectangle = new Rectangle((int) BlockPosition.GetScreenPosition().X - (W / 3), (int) BlockPosition.GetScreenPosition().Y - Height, W, Height / 2);

            g.setColor(Color.black);
            g.fillRect(Rectangle.x, Rectangle.y, Rectangle.width, Rectangle.height);

            g.setColor(new Color(255, 170, 0));
            FontMetrics metrics = g.getFontMetrics();
            int         x       = Rectangle.x + (Rectangle.width - metrics.stringWidth(CurrentQuote)) / 2;
            int         y       = Rectangle.y + ((Rectangle.height - metrics.getHeight()) / 2) + metrics.getAscent();
            g.drawString(CurrentQuote, x, y);
        }
    }
}
