/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package World.Tiles;

import CoreUtils.FTuple;
import CoreUtils.FVector2;
import GraFX.USpriteSheet;
import PhysiX.UCollisionHandler;
import World.Tiles.Blocks.UCollisionBlock;
import World.Tiles.Blocks.UMapBlock;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.TreeMap;

/**
 * Represents out Collision layer
 */
public final class UTileCollisionLayer extends UMapTileLayer {
    /**
     * our new optimized way of handling a layer
     */
    public static UMapBlock[] CollisionLayerOptimized;
    /**
     * The Image tileset Height
     */
    public static int         Height;
    /**
     * The Width of each tile
     */
    private       int         TileWidth;
    /**
     * The Height of each tile
     */
    private       int         TileHeight;
    private       int         Width;

    private UTileCollisionLayer() {
    }

    /**
     * Default constructor
     *
     * @param Data          The Tileset
     * @param InBoundData   The XML Data read To build our layer
     * @param TilesetWidth  The Width of the tileset
     * @param TilesetHeight The Height of the tileset
     * @param Tilew         The Width of each tile
     * @param Tileh         The Height of each tile
     */
    public UTileCollisionLayer(TreeMap<Integer, FTuple<USpriteSheet, Integer>> Data,
                               String InBoundData,
                               int TilesetWidth,
                               int TilesetHeight,
                               int Tilew,
                               int Tileh) {

        TileWidth  = Tilew;
        TileHeight = Tileh;
        Height     = TilesetHeight;
        Width      = TilesetWidth;

        CollisionLayerOptimized = new UMapBlock[TilesetWidth * TilesetHeight];
        //        System.out.println();

        //CollisionLayer = new HashMap<String, UMapBlock>();

        String[] BlockData = InBoundData.split(",");

        for (int BlockDataIndex = 0; BlockDataIndex < (TilesetWidth * TilesetHeight); BlockDataIndex++) {
            // \s are white spaces
            int CurrentBlockValue = Integer.parseInt(BlockData[BlockDataIndex].replaceAll("\\s+", ""));

            //if the current data on the array is 0 it means there is no block at this position
            if (CurrentBlockValue != 0) {
                FVector2      blockPosition = new FVector2((BlockDataIndex % TilesetWidth) * Tilew, (BlockDataIndex / TilesetHeight) * Tileh);
                BufferedImage BlockImage    = new BufferedImage(64, 64, 1);
                int           Columns       = 1;
                for (Map.Entry<Integer, FTuple<USpriteSheet, Integer>> CurrentBlockData : Data.entrySet()) {
                    if (CurrentBlockValue >= CurrentBlockData.getKey()) {
                        Columns = CurrentBlockData.getValue().SecondPair;

                        BlockImage = CurrentBlockData.getValue().FirstPair.GetSubImage(((CurrentBlockValue - CurrentBlockData.getKey()) % Columns), ((CurrentBlockValue - CurrentBlockData.getKey()) / Columns));
                        break;
                    }
                }

                UMapBlock CurrentBlock = null;

                /*
                 * Deprecated Usage
                 */
                //CollisionLayer.put(String.valueOf((int) (BlockDataIndex % W) + "," + String.valueOf((int) (BlockDataIndex / H))), CurrentBlock);

                CollisionLayerOptimized[BlockDataIndex] = new UCollisionBlock(Tilew, Tileh, BlockImage, blockPosition);
            }
        }
    }

    @Override
    public void RenderTile(Graphics2D g,
                           UCollisionHandler CameraViewPort) {
        int XStartPoint = (int) ((CameraViewPort.getPosition().X + FVector2.AbsoluteX) / TileWidth);
        int YStartPoint = (int) ((CameraViewPort.getPosition().Y + FVector2.AbsoluteY) / TileHeight);
        for (int X = XStartPoint; X < XStartPoint + (CameraViewPort.getCollisionWidth() / TileWidth + 1); X++) {
            for (int Y = YStartPoint; Y < YStartPoint + (CameraViewPort.getCollisionHeight() / TileHeight + 1); Y++) {
                if (X + (Y * Height) < Height * Width) {
                    if (CollisionLayerOptimized[X + (Y * Height)] != null) CollisionLayerOptimized[X + (Y * Height)].Render(g);
                }
            }
        }
    }
}


