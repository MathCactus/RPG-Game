/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package World.Tiles;

import CoreUtils.FTuple;
import CoreUtils.FVector2;
import GameBase.Items.UWorldItem;
import GraFX.USpriteSheet;
import PhysiX.UCollisionHandler;
import World.Tiles.Blocks.UCollisionBlock;
import World.Tiles.Blocks.UItemBlock;
import World.Tiles.Blocks.UMapBlock;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;

/**
 * Represents out Collision layer
 */
public final class UTileBlockingLayer extends UMapTileLayer {
    /**
     * our new optimized way of handling a layer
     */
    public static  UMapBlock[] CollisionLayerOptimized = new UMapBlock[100];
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

    private UTileBlockingLayer() {
    }

    /**
     * Default constructor
     *
     * @param Data          The Tileset
     * @param MapArray      The XML Data read To build our layer
     * @param TilesetWidth  The Width of the tileset
     * @param TilesetHeight The Height of the tileset
     * @param Tilew         The Width of each tile
     * @param Tileh         The Height of each tile
     */
    public UTileBlockingLayer(TreeMap<Integer, FTuple<USpriteSheet, Integer>> Data,
                              String MapArray,
                              int TilesetWidth,
                              int TilesetHeight,
                              int Tilew,
                              int Tileh) {

        TileWidth  = Tilew;
        TileHeight = Tileh;
        Height     = TilesetHeight;
        Width      = TilesetWidth;

        CollisionLayerOptimized = new UMapBlock[TilesetWidth * TilesetHeight];
        AddTiles(Data, MapArray);
    }

    public void AddTiles(TreeMap<Integer, FTuple<USpriteSheet, Integer>> Data,
                         String InBoundData) {
        AddTiles(Data, InBoundData, UCollisionBlock.class);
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

    public void AddTiles(TreeMap<Integer, FTuple<USpriteSheet, Integer>> Data,
                         String InBoundData,
                         Class<? extends UMapBlock> BlockClass) {
        //CollisionLayer = new HashMap<String, UMapBlock>();

        String[] BlockData = InBoundData.split(",");

        for (int BlockDataIndex = 0; BlockDataIndex < (Width * Height); BlockDataIndex++) {
            // \s are white spaces
            int CurrentBlockValue = Integer.parseInt(BlockData[BlockDataIndex].replaceAll("\\s+", ""));

            //if the current data on the array is 0 it means there is no block at this position
            if (CurrentBlockValue != 0) {
                FVector2      blockPosition = new FVector2((BlockDataIndex % Width) * TileWidth, (BlockDataIndex / Height) * TileHeight);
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

                try {
                    CurrentBlock = BlockClass == null
                                   ? null
                                   : BlockClass.getConstructor(int.class, int.class, BufferedImage.class, FVector2.class).newInstance(TileWidth, TileHeight, BlockImage, blockPosition);
                } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException ignored) {
                    try {
                        CurrentBlock = BlockClass.getConstructor(int.class, int.class, BufferedImage.class, FVector2.class, int.class).newInstance(TileWidth, TileHeight, BlockImage, blockPosition, BlockDataIndex);
                    } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                        e.printStackTrace();
                    }
                }
                CollisionLayerOptimized[BlockDataIndex] = CurrentBlock;
            }
        }
    }

    /**
     * Default constructor
     *
     * @param Data          The Tileset
     * @param MapArray      The XML Data read To build our layer
     * @param TilesetWidth  The Width of the tileset
     * @param TilesetHeight The Height of the tileset
     * @param Tilew         The Width of each tile
     * @param Tileh         The Height of each tile
     * @param BlockClass    The block class
     */
    public UTileBlockingLayer(TreeMap<Integer, FTuple<USpriteSheet, Integer>> Data,
                              String MapArray,
                              int TilesetWidth,
                              int TilesetHeight,
                              int Tilew,
                              int Tileh,
                              Class<? extends UMapBlock> BlockClass) {

        TileWidth  = Tilew;
        TileHeight = Tileh;
        Height     = TilesetHeight;
        Width      = TilesetWidth;

        CollisionLayerOptimized = new UMapBlock[TilesetWidth * TilesetHeight];
        AddTiles(Data, MapArray, BlockClass);
    }

    /**
     * Retrieve all items from this layer, it retrieves the items within the blocks and not the blocks themselves
     *
     * @param Shape the shape to trace from
     *
     * @return a list of items found within the shape
     */
    public static ArrayList<UWorldItem> GetItems(UCollisionHandler Shape) {
        ArrayList<UWorldItem> Items = new ArrayList<>();

        UWorldItem CurrentItem;
        int        XStartPoint = (int) ((Shape.getPosition().GetScreenPosition().X + FVector2.AbsoluteX) / TileWidth);
        int        YStartPoint = (int) ((Shape.getPosition().GetScreenPosition().Y + FVector2.AbsoluteY) / TileHeight);
        for (int X = XStartPoint; X < XStartPoint + (Shape.getCollisionWidth() / TileWidth + 1); X++) {
            for (int Y = YStartPoint; Y < YStartPoint + (Shape.getCollisionHeight() / TileHeight + 1); Y++) {
                if (X + (Y * Height) < Height * Width && X + (Y * Height) < CollisionLayerOptimized.length) {
                    if (CollisionLayerOptimized[X + (Y * Height)] != null) {
                        if (CollisionLayerOptimized[X + (Y * Height)] instanceof UItemBlock) {
                            CurrentItem = (UWorldItem) ((UItemBlock) CollisionLayerOptimized[X + (Y * Height)]).getItem();
                            Items.add(CurrentItem);
                        }
                    }
                }
            }
        }
        return Items;
    }

    /**
     * Allows to retrieve all map blocks of a given type
     *
     * @param Shape  the shape to trace within
     * @param Filter the class to filter
     *
     * @return the list of blocks within the shape of the filter class
     */
    public static ArrayList<UMapBlock> GetAllBlocksOfType(UCollisionHandler Shape,
                                                          Class<? extends UMapBlock> Filter) {
        ArrayList<UMapBlock> Blocks = new ArrayList<>();

        int XStartPoint = (int) ((Shape.getPosition().GetScreenPosition().X + FVector2.AbsoluteX) / TileWidth);
        int YStartPoint = (int) ((Shape.getPosition().GetScreenPosition().Y + FVector2.AbsoluteY) / TileHeight);
        for (int X = XStartPoint; X < XStartPoint + (Shape.getCollisionWidth() / TileWidth + 1); X++) {
            for (int Y = YStartPoint; Y < YStartPoint + (Shape.getCollisionHeight() / TileHeight + 1); Y++) {
                if (X + (Y * Height) < Height * Width && X + (Y * Height) < CollisionLayerOptimized.length) {
                    if (CollisionLayerOptimized[X + (Y * Height)] != null) {
                        if (CollisionLayerOptimized[X + (Y * Height)].getClass() == Filter) {
                            Blocks.add(CollisionLayerOptimized[X + (Y * Height)]);
                        }
                    }
                }
            }
        }
        return Blocks;
    }
}


