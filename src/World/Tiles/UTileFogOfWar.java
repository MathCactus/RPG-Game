/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package World.Tiles;

import CoreUtils.FVector2;
import PhysiX.UCollisionHandler;
import World.Tiles.Blocks.UFogBlock;
import World.Tiles.Blocks.UMapBlock;

import java.awt.*;

/**
 * Fog of war layer
 */
public class UTileFogOfWar extends UMapTileLayer {
    /**
     * our new optimized way of handling a layer
     */
    public static  UMapBlock[] FogOfWarLayer;
    /**
     * The Image tileset Height
     */
    public static  int         Height;
    /**
     * The Width of each tile
     */
    private static int         TileWidth;
    /**
     * The Height of each tile
     */
    private static int         TileHeight;
    private static int         Width;

    private UTileFogOfWar() {
    }

    /**
     * Default constructor
     *
     * @param TilesetWidth  The Width of the tileset
     * @param TilesetHeight The Height of the tileset
     * @param Tilew         The Width of each tile
     * @param Tileh         The Height of each tile
     */
    public UTileFogOfWar(int TilesetWidth,
                         int TilesetHeight,
                         int Tilew,
                         int Tileh) {

        TileWidth  = Tilew;
        TileHeight = Tileh;
        Height     = TilesetHeight;
        Width      = TilesetWidth;

        FogOfWarLayer = new UMapBlock[TilesetWidth * TilesetHeight];

        for (int BlockDataIndex = 0; BlockDataIndex < (TilesetWidth * TilesetHeight); BlockDataIndex++) {
            FVector2 blockPosition = new FVector2((BlockDataIndex % TilesetWidth) * Tilew, (float) (BlockDataIndex / TilesetHeight) * Tileh);
            FogOfWarLayer[BlockDataIndex] = new UFogBlock(Tilew, Tileh, null, blockPosition);
        }
    }

    /**
     * Allows to remove fog within a shape
     *
     * @param Shape the shape to trace within
     */
    public static void ClearFog(UCollisionHandler Shape) {
        int XStartPoint = (int) ((Shape.getPosition().GetScreenPosition().X + Shape.getCollisionXOffset() + FVector2.AbsoluteX) / TileWidth);
        int YStartPoint = (int) ((Shape.getPosition().GetScreenPosition().Y + Shape.getCollisionYOffset() + FVector2.AbsoluteY) / TileHeight);
        for (int X = XStartPoint; X < XStartPoint + (Shape.getCollisionWidth() / TileWidth + 1); X++) {
            for (int Y = YStartPoint; Y < YStartPoint + (Shape.getCollisionHeight() / TileHeight + 1); Y++) {
                if (X + (Y * Height) < Height * Width && X + (Y * Height) < FogOfWarLayer.length) {
                    try {
                        FogOfWarLayer[X + (Y * Height)] = null;
                    } catch (Exception ignored) {

                    }
                }
            }
        }
    }

    /**
     * Tells if a shape is within a fog
     *
     * @param Shape the shape to trace for
     *
     * @return true if the collision shape collides with at least one fog block
     */
    public static boolean IsWithinFog(UCollisionHandler Shape) {
        int XStartPoint = (int) ((Shape.getPosition().GetScreenPosition().X + Shape.getCollisionXOffset() + FVector2.AbsoluteX) / TileWidth);
        int YStartPoint = (int) ((Shape.getPosition().GetScreenPosition().Y + Shape.getCollisionYOffset() + FVector2.AbsoluteY) / TileHeight);
        for (int X = XStartPoint; X < XStartPoint + (Shape.getCollisionWidth() / TileWidth + 1); X++) {
            for (int Y = YStartPoint; Y < YStartPoint + (Shape.getCollisionHeight() / TileHeight + 1); Y++) {
                if (X + (Y * Height) < Height * Width && X + (Y * Height) < FogOfWarLayer.length) {
                    if (FogOfWarLayer[X + (Y * Height)] != null) return true;
                }
            }
        }
        return false;
    }

    @Override
    public void RenderTile(Graphics2D g,
                           UCollisionHandler CameraViewPort) {
        int XStartPoint = (int) ((CameraViewPort.getPosition().X + FVector2.AbsoluteX) / TileWidth);
        int YStartPoint = (int) ((CameraViewPort.getPosition().Y + FVector2.AbsoluteY) / TileHeight);
        for (int X = XStartPoint; X < XStartPoint + (CameraViewPort.getCollisionWidth() / TileWidth + 1); X++) {
            for (int Y = YStartPoint; Y < YStartPoint + (CameraViewPort.getCollisionHeight() / TileHeight + 1); Y++) {
                if (X + (Y * Height) < Height * Width) {
                    if (FogOfWarLayer[X + (Y * Height)] != null) FogOfWarLayer[X + (Y * Height)].Render(g);
                }
            }
        }
    }
}
