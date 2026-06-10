/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package PhysiX;

import CoreUtils.FVector2;
import GameBase.Core.GameModes.ADungeonOrLevelInstance;
import GameBase.Core.GameModes.AGameInstance;
import World.Tiles.UTileBlockingLayer;

/**
 * Collision Class
 * <p>
 * This Collision is of type AABB (Axis-aligned bounding box -> https://en.wikipedia.org/wiki/AABB)
 * <p>
 * This collision can behave as a simple box or a circle
 */
public class UCollisionHandler {
    /**
     * Where this Collision is located
     * <p>
     * This vector can be attached to another object's vector
     */
    private FVector2 Position;
    /**
     * Local Offset on the X Axis
     */
    private float    CollisionXOffset;
    /**
     * Local Offset on the Y Axis
     */
    private float    CollisionYOffset;
    /**
     * Collision Width
     */
    private float    CollisionWidth;
    /**
     * Collision height
     */
    private float    CollisionHeight;
    /**
     * Collision Size
     */
    private float    CollisionSize;
    /**
     * Circle collision Radius
     */
    private float    CircleCollisionRadius = 0;

    /**
     * Make Box Collision
     *
     * @param position        Collision Spawn Position
     * @param collisionWidth  Collision Width
     * @param collisionHeight Collision height
     */
    public UCollisionHandler(FVector2 position,
                             float collisionWidth,
                             float collisionHeight) {
        Position        = position;
        CollisionWidth  = collisionWidth;
        CollisionHeight = collisionHeight;

        CollisionSize = Math.max(collisionHeight, collisionWidth);
    }

    /**
     * Make circle collision
     *
     * @param position Collision Position
     * @param Radius   Circle Collision Radius
     */
    public UCollisionHandler(FVector2 position,
                             float Radius) {
        Position              = position;
        CircleCollisionRadius = Radius;
    }

    /**
     * @param NewPosition The New Position
     * @param NewWidth    The New Width
     * @param NewHeight   the New height
     *
     * @since 1.0
     * @deprecated Unused method on the current version
     */
    @Deprecated
    public void SetCollision(FVector2 NewPosition,
                             float NewWidth,
                             float NewHeight) {
        Position        = NewPosition;
        CollisionWidth  = NewWidth;
        CollisionHeight = NewHeight;

        CollisionSize = Math.max(NewWidth, NewHeight);
    }

    /**
     * check if 2 boxes collide
     *
     * @param Other the other box
     *
     * @return true is they're colliding by the rules of AABB
     *
     * @see UCollisionHandler
     */
    public boolean IsColliding(UCollisionHandler Other) {
        if (Other == null) return false;

        /*
         * This Collision center point
         */
        float SourceXCenter = ((getPosition().GetScreenPosition().X + CollisionXOffset) + (CollisionWidth / 2));
        float SourceYCenter = ((getPosition().GetScreenPosition().Y + CollisionYOffset) + (CollisionHeight / 2));

        /*
         * Other Collision center point
         */
        float TargetXCenter = ((Other.getPosition().GetScreenPosition().X + Other.CollisionXOffset) + (Other.getCollisionWidth() / 2));
        float TargetYCenter = ((Other.getPosition().GetScreenPosition().Y + Other.CollisionYOffset) + (Other.getCollisionHeight() / 2));

        return (Math.abs(SourceXCenter - TargetXCenter) < (CollisionWidth / 2) + (Other.CollisionWidth / 2) && Math.abs(SourceYCenter - TargetYCenter) < (CollisionHeight / 2) + (Other.CollisionHeight / 2));
    }

    public FVector2 getPosition() {
        return Position;
    }

    public void setPosition(FVector2 position) {
        Position = position;
    }

    public float getCollisionWidth() {
        return CollisionWidth;
    }

    public void setCollisionWidth(float collisionWidth) {
        CollisionWidth = collisionWidth;
    }

    public float getCollisionHeight() {
        return CollisionHeight;
    }

    public void setCollisionHeight(float collisionHeight) {
        CollisionHeight = collisionHeight;
    }

    /**
     * Checks if this collision BOX is about to collide with a blocking object
     * <p>
     * This method should be called before performing the movement
     *
     * @param DeltaXMovement the current owner X Delta Movement
     * @param DeltaYMovement the current owner Y Delta Movement
     *
     * @return true if the block of the position we're about to be in is a collision block
     */
    public boolean IsCollidingWithWorld(float DeltaXMovement,
                                        float DeltaYMovement) {

        //loop through each corner of this collision box
        for (int CollisionCorner = 0; CollisionCorner < 4; CollisionCorner++) {

            // here we're simply checking in which tile the object is about to be in
            // 64 is our default tile block
            int DefaultTileWidth  = 64;
            int DefaultTileHeight = 64;

            int CenterX = (int) (((Position.X + DeltaXMovement) + (CollisionCorner % 2) * CollisionWidth + CollisionXOffset) / (
                    (AGameInstance.GetWorld() instanceof ADungeonOrLevelInstance)
                    ? ((ADungeonOrLevelInstance) AGameInstance.GetWorld()).getGameTileWidthDisplay()
                    : DefaultTileWidth));
            int CenterY = (int) (((Position.Y + DeltaYMovement) + (CollisionCorner / 2) * CollisionHeight + CollisionYOffset) / (
                    (AGameInstance.GetWorld() instanceof ADungeonOrLevelInstance)
                    ? ((ADungeonOrLevelInstance) AGameInstance.GetWorld()).getGameTileHeightDisplay()
                    : DefaultTileHeight));

            //check if that tile is a collision tile
            if (!(UTileBlockingLayer.CollisionLayerOptimized == null)) {
                if (UTileBlockingLayer.CollisionLayerOptimized[CenterX + (CenterY * UTileBlockingLayer.Height)] != null) {
                    return UTileBlockingLayer.CollisionLayerOptimized[CenterX + (CenterY * UTileBlockingLayer.Height)].IsCollisionBlock(this);
                }
            }
        }
        return false;
    }

    /**
     * Checks is this collision's circle is colliding with another entity that has a rectangle
     *
     * @param Other the other collision
     *
     * @return true if the other's rectangle collision is colliding with this circle
     */
    public boolean IsCircleColliding(UCollisionHandler Other) {

        //based on the formula of  http://www.jeffreythompson.org/collision-detection/circle-rect.php

        float ClosestXPoint = Math.max(Other.getPosition().GetScreenPosition().X + Other.getCollisionXOffset(), Math.min(Position.GetScreenPosition().X + (CircleCollisionRadius / 2), Other.getPosition().GetScreenPosition().X + Other.getCollisionXOffset() + Other.getCollisionWidth()));

        float ClosestYPoint = Math.max(Other.getPosition().GetScreenPosition().Y + Other.getCollisionYOffset(), Math.min(Position.GetScreenPosition().Y + (CircleCollisionRadius / 2), Other.getPosition().GetScreenPosition().Y + Other.getCollisionYOffset() + Other.getCollisionHeight()));

        ClosestXPoint = Position.GetScreenPosition().X + (CircleCollisionRadius / 2) - ClosestXPoint;
        ClosestYPoint = Position.GetScreenPosition().Y + (CircleCollisionRadius / 2) - ClosestYPoint;

        return Math.sqrt(ClosestXPoint * ClosestXPoint + ClosestYPoint * ClosestYPoint) < CircleCollisionRadius / 2;
    }

    public float getCollisionXOffset() {
        return CollisionXOffset;
    }

    public void setCollisionXOffset(float collisionXOffset) {
        CollisionXOffset = collisionXOffset;
    }

    public float getCollisionYOffset() {
        return CollisionYOffset;
    }

    public void setCollisionYOffset(float collisionYOffset) {
        CollisionYOffset = collisionYOffset;
    }

    public float getCircleCollisionRadius() {
        return CircleCollisionRadius;
    }

    public void setCircleCollisionRadius(float circleCollisionRadius) {
        CircleCollisionRadius = circleCollisionRadius;
    }

    public float getCollisionSize() {
        return CollisionSize;
    }

    @Override
    public String toString() {
        return "UCollisionHandler{" + "Position=" + Position + ", CollisionXOffset=" + CollisionXOffset + ", CollisionYOffset=" + CollisionYOffset + ", CollisionWidth=" + CollisionWidth + ", CollisionHeight=" + CollisionHeight + ", CollisionSize=" + CollisionSize + ", CircleCollisionRadius=" + CircleCollisionRadius + '}';
    }
}
