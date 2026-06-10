/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package World;

import CoreUtils.FTuple;
import CoreUtils.FVector2;
import CoreUtils.ULogger;
import GameBase.Core.ACameraComponent;
import GraFX.USpriteSheet;
import World.Tiles.Blocks.UExitBlock;
import World.Tiles.Blocks.UItemBlock;
import World.Tiles.Blocks.UYESBlock;
import World.Tiles.*;
import org.apache.log4j.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeMap;

/**
 * Tile manager
 * <p>
 * In charge of handling all the layers of our game!
 */
public final class UMapTileManager {
    /**
     * collision layer index
     */
    private static final int                             MAX_LAYERS         = 20;
    /**
     * Spawn Layer name
     */
    private final static String                          EnemySpawnName     = "EnemySpawn";
    /**
     * Spawn Layer name
     */
    private final static String                          ExitsLayerName     = "Exits";
    /**
     * Collision Layer name
     */
    private final static String                          CollisionLayerName = "PlayerCollision";
    /**
     * Items Layer name
     */
    private final static String                          ItemsLayerName     = "Items";
    /**
     * Ground Layer name
     */
    private final static String                          GroundLayerName    = "Ground";
    /**
     * ???????
     */
    private final static String                          Yes                = "Interact";
    /**
     * Map manager Logger
     */
    private final static Logger                          log                = ULogger.getLogger(UMapTileManager.class, "html");
    /**
     * Stores the different layers
     */
    public static        TreeMap<Integer, UMapTileLayer> TileManager;
    /**
     * A list of spawn positions to store to spawn the enemies later
     */
    private final        ArrayList<FVector2>             SpawnLocation      = new ArrayList<>();
    /**
     * Stores the different layers
     */
    public               UTileFogOfWar                   fogOfWar;
    /**
     * The World Camera
     * <p>
     * see one of the fallowing to understand why the camera is needed
     *
     * @see UTileCollisionLayer
     * @see UTileLayerPropsLayer
     */
    private              ACameraComponent                CameraActor;

    /**
     * Default constructor
     */
    private UMapTileManager() {
        TileManager = new TreeMap<>();
    }

    /**
     * Constructor
     *
     * @param MapXMLPath  The Map XML file to build from
     * @param tileWidth   The Width of each tile
     * @param tileHeight  The Height of each tile
     * @param WorldCamera the Wold camera
     */
    public UMapTileManager(String MapXMLPath,
                           int tileWidth,
                           int tileHeight,
                           ACameraComponent WorldCamera) {
        TileManager =

                new TreeMap<>();
        CameraActor = WorldCamera;
        AddTileToMap(MapXMLPath, tileWidth, tileHeight, WorldCamera);
    }

    //    /** BACKUP
    //     * Builds the map
    //     *
    //     * @param XMLMap      The Map XML file to build from
    //     * @param TileWidth   The Width of each tile
    //     * @param TileHeight  The Height of each tile
    //     * @param WorldCamera the Wold camera
    //     */
    //    protected final void AddTileToMap(String XMLMap, int TileWidth, int TileHeight, ACameraComponent WorldCamera) {
    //        String MapPath = null;
    //
    //        int width = 0;
    //        int height = 0;
    //        int MapTileW;
    //        int MapTileH;
    //        int AmountOfTiles;
    //        int TileColumns;
    //        USpriteSheet Sprite;
    //
    //        /**
    //         * We consider that our map does not have more than 10 layers!
    //         */
    //        String[] UMapLayerData = new String[10];
    //
    //        try {
    //            //load our xml file
    //            DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
    //            DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
    //            System.out.printf("Loading MAP: %s \n", XMLMap);
    //
    //            File XMLMAPFILE = new File(XMLMap);
    //            Document document = documentBuilder.parse(XMLMAPFILE);
    //            document.getDocumentElement().normalize();
    //
    //            //get our tileset tag
    //            NodeList Elements = document.getElementsByTagName("tileset");
    //
    //
    //            Node node = Elements.item(0);
    //
    //            Element element = (Element) node;
    //
    //            //Find the tileset document to extract data from
    //            Document TileSetXML = documentBuilder.parse(new File(XMLMAPFILE.getParentFile() + "/" + element.getAttribute("source").replace(".tsx", ".xml")));
    //
    //            Elements = TileSetXML.getElementsByTagName("tileset");
    //            node = Elements.item(0);
    //            element = (Element) node;
    //
    //            if (element != null) {
    //                //MapPath = ((Element)node.getChildNodes().item(0)).getElementsByTagName("image").item(0).
    //
    //                //pull data from the tileset XML file xml
    //                MapPath = XMLMAPFILE.getParentFile() + "/" + ((Element) element.getElementsByTagName("image").item(0)).getAttribute("source");
    //                MapTileW = Integer.parseInt(element.getAttribute("tilewidth"));
    //                MapTileH = Integer.parseInt(element.getAttribute("tileheight"));
    //                TileColumns = Integer.parseInt(element.getAttribute("columns"));
    //
    //                //Load the tileset Sheet
    //                Sprite = new USpriteSheet(MapPath, MapTileW, MapTileH, true);
    //
    //                //get the layer data from the original XML
    //                Elements = document.getElementsByTagName("layer");
    //
    //                AmountOfTiles = Elements.getLength();
    //
    //                for (int LayerIndex = 0; LayerIndex < AmountOfTiles; LayerIndex++) {
    //
    //                    node = Elements.item(LayerIndex);
    //                    element = (Element) node;
    //
    //                    //get the map size, we only need to do this once as all layers belong to the same map !
    //                    if (LayerIndex <= 0) {
    //                        width = Integer.parseInt(element.getAttribute("width"));
    //                        height = Integer.parseInt(element.getAttribute("height"));
    //                    }
    //
    //                    //store the current layer data
    //                    UMapLayerData[LayerIndex] = element.getElementsByTagName("data").item(0).getTextContent();
    //
    //                    //if its a collisionlayer
    //                    if (element.getAttribute("name").equals(CollisionLayerName)) {
    //                        TileManager.add(new UTileCollisionLayer(Sprite, UMapLayerData[LayerIndex], width, height, TileWidth, TileHeight, TileColumns));
    //                    } else {
    //                        TileManager.add(new UTileLayerPropsLayer(Sprite, UMapLayerData[LayerIndex], width, height, TileWidth, TileHeight, TileColumns));
    //                    }
    //
    //                    //set the camera viewport world bounds
    //                    WorldCamera.setCameraLimits(TileWidth * width, TileHeight * height);
    //
    //                }
    //
    //            }
    //        } catch (ParserConfigurationException | SAXException | IOException e) {
    //            e.printStackTrace();
    //        }
    //
    //    }

    /**
     * Builds the map
     *
     * @param XMLMap      The Map XML file to build from
     * @param TileWidth   The Width of each tile
     * @param TileHeight  The Height of each tile
     * @param WorldCamera the Wold camera
     */
    protected final void AddTileToMap(String XMLMap,
                                      int TileWidth,
                                      int TileHeight,
                                      ACameraComponent WorldCamera) {
        UTileBlockingLayer   blockingLayer = null;
        UTileLayerPropsLayer propsLayer    = null;

        String MapPath;

        int          width  = 0;
        int          height = 0;
        int          MapTileW;
        int          MapTileH;
        int          AmountOfTiles;
        int          TileColumns;
        USpriteSheet Sprite;

        //reverse order tree
        //FORMAT : {  firstgid -> (Sprite : Columns)  }
        TreeMap<Integer, FTuple<USpriteSheet, Integer>> MapData = new TreeMap<>(Collections.reverseOrder());


        /*
         * We consider that our map does not have more than 10 layers!
         */
        String[] UMapLayerData = new String[MAX_LAYERS];

        //        load our xml file
        try {
            DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder        documentBuilder        = documentBuilderFactory.newDocumentBuilder();
            log.info(String.format("Loading MAP: %s", XMLMap));

            File XMLMAPFILE = null;
            XMLMAPFILE = new File(XMLMap);
            Document document = documentBuilder.parse(getClass().getResourceAsStream(XMLMap));
            document.getDocumentElement().normalize();

            //get the layer data from the original XML
            NodeList Elements        = document.getElementsByTagName("layer");
            NodeList TileSetElements = document.getElementsByTagName("tileset");

            AmountOfTiles = Elements.getLength();

            //for each tileset
            for (int TileSetIndex = TileSetElements.getLength(); TileSetIndex >= 0; TileSetIndex--) {
                Node    node    = TileSetElements.item(TileSetIndex);
                Element element = (Element) node;

                if (element != null) {
                    //                    System.out.println(element.getAttribute("source"));
                    //                    System.exit(0);

                    //Data for the tileset
                    //                    System.out.println(XMLMAPFILE.toURI().normalize());
                    //                    File TileSetFile = new File(getClass().getResource(XMLMap.replace(XMLMAPFILE.getName(), "") + element.getAttribute("source").replace(".tsx", ".xml")).getFile());

                    Document TileSetXML      = documentBuilder.parse(getClass().getResourceAsStream(XMLMap.replace(XMLMAPFILE.getName(), "") + element.getAttribute("source").replace(".tsx", ".xml")));
                    NodeList TilesetNodeList = TileSetXML.getElementsByTagName("tileset");
                    Node     TilesetNode     = TilesetNodeList.item(0);
                    Element  TilesetData     = (Element) TilesetNode;

                    //pull data from the tileset XML file xml
                    MapPath = XMLMap.replace(XMLMAPFILE.getName(), "") + ((Element) TilesetData.getElementsByTagName("image").item(0)).getAttribute("source").replace("//", "/").replace("\\", "/");

                    MapTileW    = Integer.parseInt(TilesetData.getAttribute("tilewidth"));
                    MapTileH    = Integer.parseInt(TilesetData.getAttribute("tileheight"));
                    TileColumns = Integer.parseInt(TilesetData.getAttribute("columns"));

                    //Load the tileset Sheet
                    Sprite = new USpriteSheet(MapPath, MapTileW, MapTileH, true);
                    MapData.putIfAbsent(Integer.parseInt(element.getAttribute("firstgid")), new FTuple<>(Sprite, TileColumns));
                }
            }
            for (int LayerIndex = 0; LayerIndex < AmountOfTiles; LayerIndex++) {

                Node    node    = Elements.item(LayerIndex);
                Element element = (Element) node;

                //get the map size, we only need to do this once as all layers belong to the same map !
                if (LayerIndex <= 0) {
                    width  = Integer.parseInt(element.getAttribute("width"));
                    height = Integer.parseInt(element.getAttribute("height"));
                }

                //store the current layer data
                UMapLayerData[LayerIndex] = element.getElementsByTagName("data").item(0).getTextContent();

                switch (element.getAttribute("name")) {
                    case CollisionLayerName -> {

                        if (blockingLayer == null) {
                            blockingLayer = new UTileBlockingLayer(MapData, UMapLayerData[LayerIndex], width, height, TileWidth, TileHeight);
                            TileManager.put(MAX_LAYERS, blockingLayer);
                        } else {
                            blockingLayer.AddTiles(MapData, UMapLayerData[LayerIndex]);
                        }
                    }

                    case ExitsLayerName -> {
                        if (blockingLayer == null) {
                            blockingLayer = new UTileBlockingLayer(MapData, UMapLayerData[LayerIndex], width, height, TileWidth, TileHeight, UExitBlock.class);
                            TileManager.put(MAX_LAYERS + 1, blockingLayer);
                        } else {
                            blockingLayer.AddTiles(MapData, UMapLayerData[LayerIndex], UExitBlock.class);
                        }
                    }
                    case ItemsLayerName -> {

                        if (blockingLayer == null) {
                            blockingLayer = new UTileBlockingLayer(MapData, UMapLayerData[LayerIndex], width, height, TileWidth, TileHeight, UItemBlock.class);
                            TileManager.put(MAX_LAYERS, blockingLayer);
                        } else {
                            blockingLayer.AddTiles(MapData, UMapLayerData[LayerIndex], UItemBlock.class);
                        }
                    }

                    case GroundLayerName -> {
                        if (propsLayer == null) {
                            propsLayer = new UTileLayerPropsLayer(MapData, UMapLayerData[LayerIndex], width, height, TileWidth, TileHeight);
                            TileManager.put(-MAX_LAYERS, propsLayer);
                        }
                    }
                    case EnemySpawnName -> {
                        SpawnLocation.addAll(GetAllSpawnsFromLayer(UMapLayerData[LayerIndex], width, height, TileWidth, TileHeight));
                    }
                    case Yes -> {
                        if (blockingLayer == null) {
                            blockingLayer = new UTileBlockingLayer(MapData, UMapLayerData[LayerIndex], width, height, TileWidth, TileHeight, UYESBlock.class);
                            TileManager.put(MAX_LAYERS, blockingLayer);
                        } else {
                            blockingLayer.AddTiles(MapData, UMapLayerData[LayerIndex], UYESBlock.class);
                        }
                    }
                    default -> {

                        propsLayer = new UTileLayerPropsLayer(MapData, UMapLayerData[LayerIndex], width, height, TileWidth, TileHeight);

                        TileManager.put(MAX_LAYERS + (TileManager.size()), propsLayer);
                    }
                }

                //set the camera viewport world bounds
                WorldCamera.setCameraLimits(TileWidth * width, TileHeight * height);
            }
        } catch (ParserConfigurationException | SAXException | IOException e) {
            e.printStackTrace();
        } finally {
            fogOfWar = new UTileFogOfWar(width, height, TileWidth, TileHeight);
        }

        //        try {
        //            //load our xml file
        //            DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
        //            DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
        //            System.out.printf("Loading MAP: %s \n", XMLMap);
        //
        //            File XMLMAPFILE = new File(XMLMap);
        //            Document document = documentBuilder.parse(XMLMAPFILE);
        //            document.getDocumentElement().normalize();
        //
        //            //get our tileset tag
        //            NodeList Elements = document.getElementsByTagName("tileset");
        //
        //
        //            Node node = Elements.item(0);
        //
        //            Element element = (Element) node;
        //
        //            //Find the tileset document to extract data from
        //            Document TileSetXML = documentBuilder.parse(new File(XMLMAPFILE.getParentFile() + "/" + element.getAttribute("source").replace(".tsx", ".xml")));
        //
        //            Elements = TileSetXML.getElementsByTagName("tileset");
        //            node = Elements.item(0);
        //            element = (Element) node;
        //
        //            if (element != null) {
        //                //MapPath = ((Element)node.getChildNodes().item(0)).getElementsByTagName("image").item(0).
        //
        //                //pull data from the tileset XML file xml
        //                MapPath = XMLMAPFILE.getParentFile() + "/" + ((Element) element.getElementsByTagName("image").item(0)).getAttribute("source");
        //                MapTileW = Integer.parseInt(element.getAttribute("tilewidth"));
        //                MapTileH = Integer.parseInt(element.getAttribute("tileheight"));
        //                TileColumns = Integer.parseInt(element.getAttribute("columns"));
        //
        //                //Load the tileset Sheet
        //                Sprite = new USpriteSheet(MapPath, MapTileW, MapTileH, true);
        //
        //                //get the layer data from the original XML
        //                Elements = document.getElementsByTagName("layer");
        //
        //                AmountOfTiles = Elements.getLength();
        //
        //                for (int LayerIndex = 0; LayerIndex < AmountOfTiles; LayerIndex++) {
        //
        //                    node = Elements.item(LayerIndex);
        //                    element = (Element) node;
        //
        //                    //get the map size, we only need to do this once as all layers belong to the same map !
        //                    if (LayerIndex <= 0) {
        //                        width = Integer.parseInt(element.getAttribute("width"));
        //                        height = Integer.parseInt(element.getAttribute("height"));
        //                    }
        //
        //                    //store the current layer data
        //                    UMapLayerData[LayerIndex] = element.getElementsByTagName("data").item(0).getTextContent();
        //
        //                    //if its a collisionlayer
        //                    if (element.getAttribute("name").equals(CollisionLayerName)) {
        //                        TileManager.add(new UTileCollisionLayer(Sprite, UMapLayerData[LayerIndex], width, height, TileWidth, TileHeight, TileColumns));
        //                    } else {
        //                        TileManager.add(new UTileLayerPropsLayer(Sprite, UMapLayerData[LayerIndex], width, height, TileWidth, TileHeight, TileColumns));
        //                    }
        //
        //                    //set the camera viewport world bounds
        //                    WorldCamera.setCameraLimits(TileWidth * width, TileHeight * height);
        //
        //                }
        //
        //            }
        //        } catch (ParserConfigurationException | SAXException | IOException e) {
        //            e.printStackTrace();
        //        }

    }

    /**
     * Searches for all the spawns within this layer
     *
     * @param InBoundData the string representing the array of values of the layer
     * @param Width       the width of the map
     * @param Height      the height of the map
     * @param TileWidth   the width of each tile
     * @param TileHeight  the height of each tile
     *
     * @return the list of spawn locations found within this layer
     */
    private List<FVector2> GetAllSpawnsFromLayer(String InBoundData,
                                                 int Width,
                                                 int Height,
                                                 int TileWidth,
                                                 int TileHeight) {

        List<FVector2> Spawns               = new ArrayList<>();
        String[]       BlockDataStringArray = InBoundData.split(",");

        for (int CurrentBlockIndex = 0; CurrentBlockIndex < (Width * Height); CurrentBlockIndex++) {
            int CurrentBlockValue = 0;
            try {
                CurrentBlockValue = Integer.parseInt(BlockDataStringArray[CurrentBlockIndex].replaceAll("\\s", ""));
            } catch (NumberFormatException e) {
                log.fatal(String.format("Error reading tile indexation at tile (%d,%d)", CurrentBlockIndex % Width, CurrentBlockIndex / Height));
            }
            if (CurrentBlockValue != 0) {
                Spawns.add(new FVector2((CurrentBlockIndex % Width) * TileWidth, (float) (CurrentBlockIndex / Height) * TileHeight));
            }
        }
        return Spawns;
    }

    public ArrayList<FVector2> getSpawnLocation() {
        return SpawnLocation;
    }

    /**
     * Tells each layer to render
     *
     * @param g The graphics to render on
     */
    public void PrepareDataForRender(Graphics2D g) {

        if (CameraActor == null) return;
        //        System.out.println(TileManager);
        for (UMapTileLayer uMapTileLayer : TileManager.values()) {

            uMapTileLayer.RenderTile(g, CameraActor.getCameraCollision());
        }
    }

    /**
     * Tells each layer to render
     *
     * @param g The graphics to render on
     */
    public void RenderFog(Graphics2D g) {

        if (CameraActor == null) return;
        fogOfWar.RenderTile(g, CameraActor.getCameraCollision());
    }
}
