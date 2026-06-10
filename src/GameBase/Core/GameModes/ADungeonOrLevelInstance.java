/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GameBase.Core.GameModes;

import Core.URPGPanel;
import CoreSystems.AbilitySystem.BaseActor.AASBaseActor;
import CoreUtils.FVector2;
import GameBase.Actors.Actor;
import GameBase.Core.ACameraComponent;
import GameBase.Items.UWorldItem;
import GraFX.PlayerUI.GameUIClass;
import GraFX.USpriteSheet;
import Heroes.Player.Base.APlayerParentDummy;
import Heroes.Player.Classes.Assassin.AssassinClass.AssassinClass;
import Heroes.Player.Classes.Fighter.FighterClass.FighterClass;
import Heroes.Player.Classes.Tank.TankClass.TankClass;
import InputHandler.InputKeyHandler;
import InputHandler.InputMouseHandler;
import PhysiX.UCollisionHandler;
import World.Tiles.Blocks.UMapBlock;
import World.Tiles.UTileBlockingLayer;
import World.Tiles.UTileFogOfWar;
import World.UMapTileManager;

import java.awt.*;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;

/**
 * Dungeon or level
 */
public abstract class ADungeonOrLevelInstance extends AGameInstance {
    /**
     * Map position controller
     */
    public static    FVector2         MapPosition;
    /**
     * The human controllable entity
     */
    protected static AASBaseActor     Player;
    /**
     * Stores all living entities in a list
     */
    protected static ArrayList<Actor> GameActors            = new ArrayList<>();
    /**
     * Our World camera
     * <p>
     * we only have one camera
     */
    private static   ACameraComponent WorldCamera;
    /**
     * Actors that are pending kill
     */
    private final    ArrayList<Actor> PendingKill           = new ArrayList<>();
    /**
     * Actors that are pending to be added
     */
    private final    ArrayList<Actor> PendingADD            = new ArrayList<>();
    /**
     * The map manager in charge of handling the display
     */
    protected        UMapTileManager  MapManager;
    /**
     * map initial X position
     */
    protected        float            InitialMapXPosition   = 0.0f;
    /**
     * Map initial Y position
     */
    protected        float            InitialMapYPosition   = 0.0f;
    /**
     * Player initial X position
     */
    protected        float            InitialPlayerSpawnX   = 0.0f;
    /**
     * Player initial Y position
     */
    protected        float            InitialPlayerSpawnY   = 0.0f;
    /**
     * Tile displaySize
     */
    protected        int              GameTileWidthDisplay  = 64;
    /**
     * Tile displaySize
     */
    protected        int              GameTileHeightDisplay = 64;

    public ADungeonOrLevelInstance(AGameManager mngr) {
        super(mngr);
        PreConstruct();
        GameActors.clear();
        WorldCamera = new ACameraComponent(new UCollisionHandler(new FVector2(0, 0), URPGPanel.WIDTH, URPGPanel.HEIGHT));
        //Our player sprite sheet
        USpriteSheet                  sheet            = null;
        Class<? extends AASBaseActor> humanPlayerClass = UDataRepository.getGameData().getHumanPlayerClass();
        if (humanPlayerClass.equals(TankClass.class)) {
            sheet = new USpriteSheet("/Sprite/character/PlayerSheet.png", 89, 76, false);
        } else if (humanPlayerClass.equals(AssassinClass.class)) {
            sheet = new USpriteSheet("/Sprite/character/PlayerSheetAssassin.png", 50, 37, false);
        } else if (humanPlayerClass.equals(FighterClass.class)) {
            sheet = new USpriteSheet("/Sprite/character/fighterClass.png", 100, 55, false);
        }
        try {
            Player = UDataRepository.getGameData().getHumanPlayerClass().getConstructor(USpriteSheet.class, FVector2.class, int.class).newInstance(sheet, new FVector2(InitialPlayerSpawnX, InitialPlayerSpawnY), 128);
            Player.GetAbilitySystemComponent().MarkDirty();
            if (UDataRepository.getGameData().getPlayerInventory() == null && Player instanceof APlayerParentDummy) {
                UDataRepository.getGameData().setPlayerInventory(((APlayerParentDummy) Player).getPlayerInventory());
            }
            UDataRepository.getGameData().setPlayerASC(Player.GetAbilitySystemComponent());
            getWorldCamera().AttachCameraToActor(Player);
            GameActors.add(Player);
            if (Player instanceof APlayerParentDummy) {
                ((APlayerParentDummy) Player).InitInventory();
            }
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            e.printStackTrace();
        }

        /*
         * init map position
         */
        MapPosition = new FVector2(InitialMapXPosition, InitialMapYPosition);
        FVector2.SetAbsolutePosition(MapPosition.X, MapPosition.Y);
    }

    /**
     * Override this method in order to override this parent's properties before it runs the constructor
     */
    protected void PreConstruct() {

    }

    public static ACameraComponent getWorldCamera() {
        return WorldCamera;
    }

    public static AASBaseActor GetPlayerCharacter() {
        return Player;
    }

    protected abstract Class<? extends GameUIClass> MakeUIClass();

    @Override
    public synchronized void Tick(double DeltaTime) {

        if (PendingADD.size() > 0) {
            GameActors.addAll(PendingADD);
            PendingADD.clear();
        }
        if (PendingKill.size() > 0) {
            GameActors.removeAll(PendingKill);
            PendingKill.clear();
        }
    }

    @Override
    public synchronized void Input(InputMouseHandler Mouse,
                                   InputKeyHandler Key) {

        if (PendingADD.size() > 0) {
            GameActors.addAll(PendingADD);
            PendingADD.clear();
        }
        if (PendingKill.size() > 0) {
            GameActors.removeAll(PendingKill);
            PendingKill.clear();
        }
    }

    @Override
    public synchronized void PrepareSceneRender(Graphics2D g) {

        if (PendingADD.size() > 0) {
            GameActors.addAll(PendingADD);
            PendingADD.clear();
        }
        if (PendingKill.size() > 0) {
            GameActors.removeAll(PendingKill);
            PendingKill.clear();
        }
    }

    public int getGameTileWidthDisplay() {
        return GameTileWidthDisplay;
    }

    public int getGameTileHeightDisplay() {
        return GameTileHeightDisplay;
    }

    /**
     * perform a trace and return all actors inside a shape
     *
     * @param Shape the shape to test against
     *
     * @return the actors within the shape
     */
    public ArrayList<AASBaseActor> PerformTraceForActors(UCollisionHandler Shape,
                                                         ArrayList<AASBaseActor> Ignored) {
        //safety
        AASBaseActor CurrentActor = null;
        if (Ignored == null) Ignored = new ArrayList<>();
        ArrayList<AASBaseActor> actors = new ArrayList<>();
        for (Actor CurrentActors : GameActors) {
            if (CurrentActors instanceof AASBaseActor) {
                CurrentActor = (AASBaseActor) CurrentActors;
            }
            if (CurrentActor != null) {
                if (Shape.getCircleCollisionRadius() > 0) {
                    if (Shape.IsCircleColliding(CurrentActor.getActorCollision()) && !Ignored.contains(CurrentActor)) actors.add(CurrentActor);
                } else {
                    if (Shape.IsColliding(CurrentActor.getActorCollision()) && !Ignored.contains(CurrentActor)) actors.add(CurrentActor);
                }
            }
        }
        return actors;
    }

    /**
     * Tell that the game is over
     *
     * @param SuccessState tells if the game was successful
     */
    public abstract void OnGameEnd(boolean SuccessState);

    /**
     * Get all actors of class
     *
     * @param FilterClass the class to filter
     *
     * @return the actors of the given class
     */
    public <T> ArrayList<T> GetAllActorsOfClass(Class<T> FilterClass) {
        ArrayList<T> actors = new ArrayList<>();
        for (Actor CurrentActor : GameActors) {
            if (CurrentActor.getClass() == FilterClass) {
                actors.add(FilterClass.cast(CurrentActor));
            }
        }
        return actors;
    }

    /**
     * Remove Actor
     *
     * @param Actor the actor to destroy
     */
    public void DestroyActor(Actor Actor) {
        PendingKill.add(Actor);
    }

    /**
     * Gets items within a radius
     *
     * @param Shape the shape to trace from
     *
     * @return the items inside the trace volume
     */
    public ArrayList<UWorldItem> PerformTraceForItems(UCollisionHandler Shape) {
        return UTileBlockingLayer.GetItems(Shape);
    }

    /**
     * Gets items within a radius
     *
     * @param Shape the shape to trace from
     *
     * @return the items inside the trace volume
     */
    public ArrayList<UMapBlock> PerformTraceForObjects(UCollisionHandler Shape,
                                                       Class<? extends UMapBlock> Filter) {
        return UTileBlockingLayer.GetAllBlocksOfType(Shape, Filter);
    }

    /**
     * Clears the fog within a shape
     *
     * @param Shape the shape to trace from
     */
    public void ClearFog(UCollisionHandler Shape) {
        UTileFogOfWar.ClearFog(Shape);
    }

    /**
     * Clears the fog within a shape
     *
     * @param Shape the shape to trace from
     */
    public boolean IsWithinFog(UCollisionHandler Shape) {
        return UTileFogOfWar.IsWithinFog(Shape);
    }

    /**
     * Spawn an object of a given class in this world
     *
     * @param Class the class to be spawned
     *
     * @return the spawned actor
     */
    public Actor SpawnActorOfClass(Class<? extends Actor> Class) {
        return SpawnActorOfClass(Class, null, null);
    }

    /**
     * Spawn an object of a given class in this world
     *
     * @param Class            the class to be spawned
     * @param constructorTypes the constructor types of the constructor
     * @param InitArgs         the arguments to be passed into the constructor
     *
     * @return the spawned actor
     */
    public Actor SpawnActorOfClass(Class<? extends Actor> Class,
                                   Class<?>[] constructorTypes,
                                   Object[] InitArgs) {
        Actor actor = null;
        try {
            if (constructorTypes == null || InitArgs == null) {
                actor = Class.getConstructor().newInstance();
            } else {
                if (constructorTypes.length != InitArgs.length) {
                    log.fatal("Fatal instantiation. Illegal Arguments");
                    throw new RuntimeException("Illegal Actor construction. The number of parameter types and init args do not correspond");
                }
                actor = Class.getConstructor(constructorTypes).newInstance(InitArgs);
            }
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            log.fatal(e.getMessage());
            e.printStackTrace();
        }

        PendingADD.add(actor);
        return actor;
    }
}
