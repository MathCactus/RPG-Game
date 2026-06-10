/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Enemy.Boss;

import Core.URPGPanel;
import CoreUtils.FVector2;
import CoreUtils.UMasterFunctionLibrary;
import GameBase.Core.GameModes.ADungeonOrLevelInstance;
import GraFX.USpriteSheet;
import Heroes.Enemy.ANormalEnemy;
import Heroes.Enemy.Boss.BossGA.GA_BossAttack;
import Heroes.Global.Shared.Abilities.GA_HitReaction;
import PhysiX.EMovement;
import PhysiX.UCollisionHandler;

/**
 * The boss class
 * <p>
 * Holds and aggressive logic of mass projectile shooting and circular path
 */
public class ABoss extends ANormalEnemy {
    private final float  CenterX;
    private final float  CenterY;
    private final double orbitalPeriod = 2;
    private final double Radius        = 150;
    private       double angle;

    /**
     * Initialize the player
     *
     * @param Sheet       the player sprite sheet
     * @param SpawnOrigin where to spawn
     * @param ActorSize   the size of this actor
     * @param BossLevel   the boss level
     */
    public ABoss(USpriteSheet Sheet,
                 FVector2 SpawnOrigin,
                 int ActorSize,
                 float BossLevel) {
        super(Sheet, SpawnOrigin, ActorSize, BossLevel);
        CenterX = SpawnOrigin.X;
        CenterY = SpawnOrigin.Y;

        GetAbilitySystemComponent().GrantAbility(GA_BossAttack.class);
        GetAbilitySystemComponent().RemoveAbility(GA_HitReaction.class);
    }

    @Override
    protected void PreConstruct() {
        MoveRightAnimIndex = 0;
        MoveLeftAnimIndex  = MoveRightAnimIndex + 1;
        //        CurrentAnimationIndex = MoveLeftAnimIndex;
        IdleRight = 0;
    }

    //    @Override
    //    public void PrepareSceneRender(Graphics2D g) {
    //        //        if (ADungeonOrLevelInstance.getWorldCamera() == null) return;
    //
    //        Rectangle Rectangle = new Rectangle(
    //                (int) (getWorldPosition().GetScreenPosition().X + ((ActorSize / 2) - (70 / 2))),
    //                (int) (getWorldPosition().GetScreenPosition().Y - 20), 70, 10);
    //        Point2D start = new Point2D.Float(Rectangle.x, Rectangle.y);
    //        Point2D end   = new Point2D.Float(Rectangle.width, Rectangle.height);
    //
    //        double percentage = (double) GetAbilitySystemComponent().GetAttributeValue(
    //                UDataContainer.ATTRIBUTE_Health) / (double) GetAbilitySystemComponent().GetAttributeValue(
    //                UDataContainer.ATTRIBUTE_HealthMax);
    //
    //        LinearGradientPaint linearProgressBarGradient = new LinearGradientPaint(start, end, Fractions,
    //                                                                                percentage < 0.2f
    //                                                                                ? LowLifeColor
    //                                                                                : BaseColor);
    //
    //        g.setColor(Color.black);
    //        g.fillRect(Rectangle.x, Rectangle.y, Rectangle.width, Rectangle.height);
    //
    //        g.setPaint(linearProgressBarGradient);
    //        g.fillRoundRect(Rectangle.x, Rectangle.y, (int) (Rectangle.width * percentage), Rectangle.height, 4, 4);
    //
    //        //            System.out.println(ActorAnimationSequence.getCurrentAnimFrame());
    //        g.drawImage(ActorAnimationSequence.getCurrentAnimationSequence(), (int) WorldPosition.GetScreenPosition().X,
    //                    (int) WorldPosition.GetScreenPosition().Y, ActorSize, ActorSize, null);
    //    }

    @Override
    public void OnMovementChanged(EMovement OldMovement,
                                  EMovement NewMovement,
                                  EMovement AxisComponent) {

    }

    @Override
    public void Tick(Double DeltaTime,
                     UCollisionHandler PlayerCollision) {

        super.Tick(DeltaTime);
        angle += 2 * Math.PI / (URPGPanel.getCurrentFPS() * 2 * orbitalPeriod);

        getWorldPosition().X = (float) (CenterX + (Radius * Math.cos(angle)));
        double sin = Math.sin(angle);
        if (sin < 0) {
            getMovementComponent().setIsGoingLeft(false);
            getMovementComponent().setIsGoingRight(true);
        } else {
            getMovementComponent().setIsGoingLeft(true);
            getMovementComponent().setIsGoingRight(false);
        }
        getWorldPosition().Y = (float) (CenterY + (Radius * sin));
        GetAbilitySystemComponent().TryActivateAbilityByClass(GA_BossAttack.class);
    }

    @Override
    protected void OnDestroy() {
        super.OnDestroy();
        ADungeonOrLevelInstance aDungeonOrLevelInstance = UMasterFunctionLibrary.GetDungeonInstance();
        if (aDungeonOrLevelInstance != null) aDungeonOrLevelInstance.OnGameEnd(true);
    }
}
