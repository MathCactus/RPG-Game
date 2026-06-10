/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package World.Tiles;

import CoreUtils.FTuple;
import CoreUtils.FVector2;
import GameBase.Items.UWorldItem;
import GraFX.USpriteSheet;
import PhysiX.UCollisionHandler;
import World.Tiles.Blocks.UItemBlock;
import World.Tiles.Blocks.UMapBlock;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;

/**
 * Represents the items layer
 */
public final class UItemLayer extends UMapTileLayer {
    /**
     * our new optimized way of handling a layer
     */
    public static  UMapBlock[] ItemLayer;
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

    private UItemLayer() {
        ItemLayer = null;
    }

    /**
     * Default constructor
     *
     * @param Data        The Tileset
     * @param InBoundData The XML Data read To build our layer
     * @param W           The Width of the tileset
     * @param H           The Height of the tileset
     * @param Tilew       The Width of each tile
     * @param Tileh       The Height of each tile
     */
    public UItemLayer(TreeMap<Integer, FTuple<USpriteSheet, Integer>> Data,
                      String InBoundData,
                      int W,
                      int H,
                      int Tilew,
                      int Tileh) {
        ItemLayer = new UMapBlock[W * H];

        TileWidth  = Tilew;
        TileHeight = Tileh;
        Height     = H;
        Width      = W;

        String[] BlockData = InBoundData.split(",");

        for (int BlockDataIndex = 0; BlockDataIndex < (W * H); BlockDataIndex++) {
            // \s are white spaces
            int CurrentBlockValue = Integer.parseInt(BlockData[BlockDataIndex].replaceAll("\\s+", ""));

            //if the current data on the array is 0 it means there is no block at this position
            if (CurrentBlockValue != 0) {
                FVector2      blockPosition = new FVector2((BlockDataIndex % W) * Tilew, (BlockDataIndex / H) * Tileh);
                BufferedImage BlockImage    = new BufferedImage(64, 64, 1);
                int           Columns       = 1;
                for (Map.Entry<Integer, FTuple<USpriteSheet, Integer>> CurrentBlockData : Data.entrySet()) {
                    if (CurrentBlockValue >= CurrentBlockData.getKey()) {
                        Columns = CurrentBlockData.getValue().SecondPair;

                        BlockImage = CurrentBlockData.getValue().FirstPair.GetSubImage(((CurrentBlockValue - CurrentBlockData.getKey()) % Columns), ((CurrentBlockValue - CurrentBlockData.getKey()) / Columns));
                        break;
                    }
                }

                ItemLayer[BlockDataIndex] = new UItemBlock(Tilew, Tileh, BlockImage, blockPosition, BlockDataIndex);
            }
        }
    }

    /**
     * Gets items within a radius
     *
     * @param Shape the shape to trace from
     *
     * @return the items inside the trace volume
     */
    public static ArrayList<UWorldItem> GetItems(UCollisionHandler Shape) {
        ArrayList<UWorldItem> Items = new ArrayList<>();

        //        UWorldItem CurrentItem = null;
        //        int XStartPoint = (int) ((Shape.getPosition().GetScreenPosition().XPos + FVector2.AbsoluteX) / TileWidth);
        //        int YStartPoint = (int) ((Shape.getPosition().GetScreenPosition().YPos + FVector2.AbsoluteY) / TileHeight);
        ////        System.out.println(Shape);
        //        for (int X = XStartPoint; X < XStartPoint + (Shape.getCollisionWidth() / TileWidth + 1); X++) {
        //            for (int Y = YStartPoint; Y < YStartPoint + (Shape.getCollisionHeight() / TileHeight + 1); Y++) {
        //                if (X + (Y * Height) < Height * Width) {
        //                    if (ItemLayer[X + (Y * Height)] != null) {
        //                        CurrentItem = (UWorldItem) ((UItemBlock) ItemLayer[X + (Y * Height)]).getItem();
        ////                        CurrentItem.setBlockIndex(X + (Y * Height));
        //                        Items.add(CurrentItem);
        //                    }
        //                }
        //            }
        //        }
        return Items;
    }

    @Override
    public void RenderTile(Graphics2D g,
                           UCollisionHandler CameraViewPort) {
        //deprecated
        //        for (UMapBlock tileBlock : CollisionLayer.values()) {
        //            tileBlock.Render(g);
        //        }

        /*
         * Define the X and Y coordinate of where to start drawing
         * for optimization purposes!
         *
         * We want to ignore all blocks outside the camera view!
         */
        int XStartPoint = (int) ((CameraViewPort.getPosition().X + FVector2.AbsoluteX) / TileWidth);
        int YStartPoint = (int) ((CameraViewPort.getPosition().Y + FVector2.AbsoluteY) / TileHeight);

        for (int X = XStartPoint; X < XStartPoint + (CameraViewPort.getCollisionWidth() / TileWidth + 1); X++) {
            for (int Y = YStartPoint; Y < YStartPoint + (CameraViewPort.getCollisionHeight() / TileHeight + 1); Y++) {
                if (X + (Y * Height) < Height * Width) {
                    if (ItemLayer[X + (Y * Height)] != null) ItemLayer[X + (Y * Height)].Render(g);
                }
            }
        }
    }
}
