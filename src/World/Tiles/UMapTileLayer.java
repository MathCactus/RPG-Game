/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package World.Tiles;

import CoreUtils.FTuple;
import GraFX.USpriteSheet;
import PhysiX.UCollisionHandler;

import java.awt.*;
import java.util.TreeMap;

/**
 * Abstract Layer
 */
public abstract class UMapTileLayer {
    /**
     * Adds tiles to the current layer
     * <p>
     * WARNING - this will override previous tiles if it is said so
     *
     * @param Data        the Tileset Info
     * @param InBoundData the Array containing the map data
     */
    public void AddTiles(TreeMap<Integer, FTuple<USpriteSheet, Integer>> Data,
                         String InBoundData) {

    }

    /**
     * Renders the whole layer
     *
     * @param g              the graphics to render on
     * @param CameraViewport the world camera viewport
     */
    public abstract void RenderTile(Graphics2D g,
                                    UCollisionHandler CameraViewport);
}
