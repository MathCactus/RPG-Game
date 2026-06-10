/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package World.Tiles;

import CoreUtils.FTuple;
import CoreUtils.FVector2;
import GraFX.USpriteSheet;
import PhysiX.UCollisionHandler;
import World.Tiles.Blocks.UMapBlock;
import World.Tiles.Blocks.UPropsBlock;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;

/**
 * Represents our decoration layer
 */
public final class UTileLayerPropsLayer extends UMapTileLayer {
    private int                  TileWidth;
    private int                  TileHeight;
    private int                  Width;
    private int                  Height;
    /**
     * @deprecated old method
     */
    private ArrayList<UMapBlock> TileBlocks;
    /**
     * Our block
     */
    private UMapBlock[]          TileBlocksOptimized;

    private UTileLayerPropsLayer() {
    }

    /**
     * Default constructor
     *
     * @param Data        The Tileset Data
     * @param InBoundData The XML Data read To build our layer
     * @param W           The Width of the tileset
     * @param H           The Height of the tileset
     * @param Tilew       The Width of each tile
     * @param Tileh       The Height of each tile
     */
    public UTileLayerPropsLayer(TreeMap<Integer, FTuple<USpriteSheet, Integer>> Data,
                                String InBoundData,
                                int W,
                                int H,
                                int Tilew,
                                int Tileh) {

        TileWidth  = Tilew;
        TileHeight = Tileh;
        Height     = H;
        Width      = W;

        TileBlocksOptimized = new UMapBlock[W * H];

        AddTiles(Data, InBoundData);
    }

    public void AddTiles(TreeMap<Integer, FTuple<USpriteSheet, Integer>> Data,
                         String InBoundData) {
        //TileBlocks = new ArrayList<UMapBlock>();

        String[] BlockDataStringArray = InBoundData.split(",");

        for (int CurrentBlockIndex = 0; CurrentBlockIndex < (Width * Height); CurrentBlockIndex++) {
            /*
             * here we replace all \s by nothing, \s is a whitespace character,
             * we're basically removing all whitespaces.
             * @see https://www.javatpoint.com/java-regex
             */

            int CurrentBlockValue = 705;
            try {
                CurrentBlockValue = Integer.parseInt(BlockDataStringArray[CurrentBlockIndex].replaceAll("\\s", ""));
            } catch (NumberFormatException e) {
                System.out.printf("Error reading tile indexation at tile (%d,%d)\n", CurrentBlockIndex % Width, CurrentBlockIndex / Height);
            }

            /*
             * 0 means that there is no block in at this index on this current layer
             *
             * anything else corresponds to the index on the image of our sprite tilemap
             *
             * the position (0,0) has an index of 0, (0,2) has an index of 2 and so on...
             */
            if (CurrentBlockValue != 0) {
                FVector2      blockPosition = new FVector2((CurrentBlockIndex % Width) * TileWidth, (CurrentBlockIndex / Height) * TileHeight);
                BufferedImage BlockImage    = new BufferedImage(64, 64, 1);
                int           Columns       = 1;
                for (Map.Entry<Integer, FTuple<USpriteSheet, Integer>> CurrentBlockDataIndex : Data.entrySet()) {
                    if (CurrentBlockValue >= CurrentBlockDataIndex.getKey()) {
                        Columns    = CurrentBlockDataIndex.getValue().SecondPair;
                        BlockImage = CurrentBlockDataIndex.getValue().FirstPair.GetSubImage(((CurrentBlockValue - CurrentBlockDataIndex.getKey()) % Columns), ((CurrentBlockValue - CurrentBlockDataIndex.getKey()) / Columns));
                        break;
                    }
                }
                TileBlocksOptimized[CurrentBlockIndex] = new UPropsBlock(TileWidth, TileHeight, BlockImage, blockPosition);
            }
        }
    }

    @Override
    public void RenderTile(Graphics2D g,
                           UCollisionHandler CameraViewPort) {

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
                    if (TileBlocksOptimized[X + (Y * Height)] != null) {
                        TileBlocksOptimized[X + (Y * Height)].Render(g);
                    }
                }
            }
        }
    }
}
