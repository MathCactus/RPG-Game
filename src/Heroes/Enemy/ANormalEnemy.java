/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Enemy;

import Core.URPGPanel;
import CoreSystems.AbilitySystem.BaseActor.AASBaseActor;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.EGameplayEffectOperationType;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.USetByCallerMagnitudeSpec;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreUtils.FTriplet;
import CoreUtils.FVector2;
import CoreUtils.UDataContainer;
import GameBase.Core.GameModes.ADungeonOrLevelInstance;
import GraFX.Animation.IAnimationNotifyCallback;
import GraFX.USpriteSheet;
import Heroes.Global.Shared.Abilities.GA_HitReaction;
import Heroes.Player.Base.Shared.Attributes.UPlayerSharedAttributes;
import Heroes.Player.Base.Shared.Effects.GE_InitValues;
import Heroes.Player.Base.Shared.Effects.GE_SetLevel;
import Heroes.Player.Base.Shared.Effects.GE_SpawnEffect;
import Heroes.Player.Base.Shared.Effects.GE_XP_Gain;
import InputHandler.InputKeyHandler;
import InputHandler.InputMouseHandler;
import PhysiX.EMovement;
import PhysiX.UCollisionHandler;

import java.awt.*;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;

import static GameBase.Core.GameModes.ADungeonOrLevelInstance.GetPlayerCharacter;

/**
 * Normal enemy
 */
public class ANormalEnemy extends AASBaseActor implements IAnimationNotifyCallback {
    //    private final UEnemyHealthBar   HPBar                 = new UEnemyHealthBar();
    protected final int[]             BaseColors            = new int[]{83, 141, 192};
    protected final Color[]           DefaultBaseColor      = new Color[]{new Color(255, 119, 0),
                                                                          new Color(230, 73, 0)};
    protected final float[]           Fractions             = new float[]{0.0f, 1.0f};
    protected final Color[]           LowLifeColor          = new Color[]{new Color(BaseColors[0], 0, 0),
                                                                          new Color(BaseColors[1], 0, 0)};
    protected final Color[]           BaseColor             = new Color[]{DefaultBaseColor[0], DefaultBaseColor[1]};
    /**
     * Serves as sight for this unit
     */
    protected final UCollisionHandler SightSense;
    /**
     * more animation related
     */
    private final   int               TurnAnimationRTFIndex = 12;
    private final   int               TurnAnimationLTRIndex = TurnAnimationRTFIndex + 1;
    /**
     * Sight radius
     */
    protected       float             SightRadius;

    /**
     * Initialize the player
     *
     * @param Sheet       the player sprite sheet
     * @param SpawnOrigin where to spawn
     * @param ActorSize   the size of this actor
     * @param Level       the enemy level
     */
    public ANormalEnemy(USpriteSheet Sheet,
                        FVector2 SpawnOrigin,
                        int ActorSize,
                        float Level) {
        super(Sheet, SpawnOrigin, ActorSize);
        GetAbilitySystemComponent().CreatedAttributeSet(UPlayerSharedAttributes.class);
        GetAbilitySystemComponent().GrantAbility(GA_HitReaction.class);
        GetAbilitySystemComponent().ApplyGameplayEffectToSelf(GE_SetLevel.class, new USetByCallerMagnitudeSpec(new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_Level), Level)));
        //Initialize attributes for this class
        if (!GetAbilitySystemComponent().isDirty()) {
            //create an attribute set
            float MaxHealth = (200f + (120 * (GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_Level) / 2)));
            float Power     = (50f + (120 * (GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_Level) / 4)));
            float Armor     = (10 + (2 * (GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_Level) / 5)));
            GetAbilitySystemComponent().ApplyGameplayEffectToSelf(GE_InitValues.class,
                                                                  new USetByCallerMagnitudeSpec(new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_Health), 0f),
                                                                                                new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_HealthMax), MaxHealth),
                                                                                                new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_HealthRegen), 1f),
                                                                                                new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_Mana), 149f),
                                                                                                new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_ManaMax), 150f),
                                                                                                new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_ManaRegen), 1f),
                                                                                                new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_Power), Power),
                                                                                                new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_Armor), Armor),
                                                                                                new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_CriticalRating), 0.1f),
                                                                                                new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_CriticalDamage), 2f)));
        }
        GetAbilitySystemComponent().ApplyGameplayEffectToSelf(GE_SpawnEffect.class, new USetByCallerMagnitudeSpec(new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_Health), GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_HealthMax)), new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_Mana), GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_ManaMax))));

        ActorCollision.setCollisionWidth(ActorSize * 0.25f);
        ActorCollision.setCollisionHeight(ActorSize * 0.2f);
        ActorCollision.setCollisionXOffset(ActorSize * 0.35f);
        ActorCollision.setCollisionYOffset(ActorSize * 0.70f);

        SightSense = new UCollisionHandler(new FVector2(SpawnOrigin.X + ActorSize / 2 - SightRadius / 2, SpawnOrigin.Y + ActorSize / 2 - SightRadius / 2), SightRadius);
        SightSense.setCircleCollisionRadius(SightRadius);

        getMovementComponent().setSpeed(100f);

        getActorAnimationSequence().AddDynamicCaller(this);
        BufferedImage[] bufferedImages = getActorVisual().GetSpriteSequence(SpawnMontageIndex);
        getActorAnimationSequence().PlayAnimationMontage(bufferedImages, bufferedImages.length, 83, SpawnMontageIndex);
    }

    @Override
    protected void PreConstruct() {
        super.PreConstruct();
        HitFrontAnimIndex          = 2;
        HitRightAnimIndex          = 2;
        HitBackAnimIndex           = 2;
        HitLeftAnimIndex           = HitRightAnimIndex + 1;
        CurrentAnimationIndex      = 0;
        MoveRightAnimIndex         = 8;
        MoveLeftAnimIndex          = MoveRightAnimIndex + 1;
        MoveDownFaceRightAnimIndex = MoveRightAnimIndex;
        MoveUpFaceRightAnimIndex   = MoveRightAnimIndex;
        MoveDownFaceLeftAnimIndex  = MoveLeftAnimIndex;
        MoveUpFaceLeftAnimIndex    = MoveLeftAnimIndex;
        IdleRight                  = 4;
        IdleLeft                   = 5;
        SpawnMontageIndex          = 0;
        PlaySpawnMontage           = false;
        SightRadius                = 500f;

        getMovementComponent().setAI(true);
    }

    @Override
    public void Input(InputMouseHandler Mouse,
                      InputKeyHandler Key) {
        //ignore inputs
        getMovementComponent().input(Key);
    }

    @Override
    public void PrepareSceneRender(Graphics2D g) {
        if (ADungeonOrLevelInstance.getWorldCamera() == null) return;
        if (ADungeonOrLevelInstance.getWorldCamera().getCameraWorldViewport().IsColliding(getActorCollision())) {
            if (URPGPanel.DEBUG) {
                //debug Enemy image
                g.setColor(new Color(0, 194, 255));
                g.drawRect((int) (WorldPosition.GetScreenPosition().X), (int) (WorldPosition.GetScreenPosition().Y), ActorSize, ActorSize);

                //debug enemy collision
                g.setColor(new Color(255, 0, 0));
                g.drawRect((int) (WorldPosition.GetScreenPosition().X + getActorCollision().getCollisionXOffset()), (int) (WorldPosition.GetScreenPosition().Y + getActorCollision().getCollisionYOffset()), (int) getActorCollision().getCollisionWidth(), (int) getActorCollision().getCollisionHeight());

                //Debug enemy sight
                g.setColor(new Color(255, 231, 0));
                g.drawOval((int) (SightSense.getPosition().GetScreenPosition().X), (int) (SightSense.getPosition().GetScreenPosition().Y), (int) SightRadius, (int) SightRadius);
            }

            Rectangle Rectangle = new Rectangle((int) (getWorldPosition().GetScreenPosition().X + ((ActorSize / 2) - (70 / 2))), (int) (getWorldPosition().GetScreenPosition().Y - 20), 70, 10);
            Point2D   start     = new Point2D.Float(Rectangle.x, Rectangle.y);
            Point2D   end       = new Point2D.Float(Rectangle.width, Rectangle.height);

            double percentage = (double) GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_Health) / (double) GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_HealthMax);

            LinearGradientPaint linearProgressBarGradient = new LinearGradientPaint(start, end, Fractions, percentage < 0.2f
                                                                                                           ? LowLifeColor
                                                                                                           : BaseColor);

            String TEXT = String.format("LVL: %.0f", GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_Level));
            g.setColor(Color.black);
            g.fillRect(Rectangle.x, Rectangle.y, Rectangle.width, Rectangle.height);

            g.setFont(UDataContainer.GameFont);
            g.setPaint(linearProgressBarGradient);
            g.fillRoundRect(Rectangle.x, Rectangle.y, (int) (Rectangle.width * percentage), Rectangle.height, 4, 4);
            g.setColor(Color.white);
            FontMetrics metrics = g.getFontMetrics(UDataContainer.GameFont);
            int         x       = Rectangle.x + (Rectangle.width - metrics.stringWidth(TEXT)) / 2;
            int         y       = Rectangle.y + ((Rectangle.height - metrics.getHeight()) / 2) + metrics.getAscent();
            g.drawString(TEXT, x, y);

            //            System.out.println(ActorAnimationSequence.getCurrentAnimFrame());
            g.drawImage(ActorAnimationSequence.getCurrentAnimationSequence(), (int) WorldPosition.GetScreenPosition().X, (int) WorldPosition.GetScreenPosition().Y, ActorSize, ActorSize, null);
        }
    }

    @Override
    public void OnMovementChanged(EMovement OldMovement,
                                  EMovement NewMovement,
                                  EMovement AxisComponent) {
        log.trace(String.format("%-14s->%s\n", OldMovement, NewMovement));

        if (AxisComponent == EMovement.LEFT && getMovementComponent().isGoingRight()) {
            ActorAnimationSequence.PlayAnimationMontage(ActorVisual.GetSpriteSequence(TurnAnimationLTRIndex), ActorVisual.GetSpriteSequence(TurnAnimationLTRIndex).length, 65, TurnAnimationLTRIndex);
        }

        if (AxisComponent == EMovement.RIGHT && getMovementComponent().isGoingLeft()) {
            ActorAnimationSequence.PlayAnimationMontage(ActorVisual.GetSpriteSequence(TurnAnimationRTFIndex), ActorVisual.GetSpriteSequence(TurnAnimationRTFIndex).length, 65, TurnAnimationRTFIndex);
        }
    }

    /**
     * Called every frame
     *
     * @param DeltaTime       the time since last frame
     * @param PlayerCollision the Human controlled player
     */
    public void Tick(Double DeltaTime,
                     UCollisionHandler PlayerCollision) {

        if (ADungeonOrLevelInstance.getWorldCamera() != null) {
            super.Tick(DeltaTime);
            boolean bIsInViewport = ADungeonOrLevelInstance.getWorldCamera().getCameraWorldViewport().IsColliding(getActorCollision());
            //            ProcessUITick(bIsInViewport);
            if (bIsInViewport) {
                //perform animation

                getMovementComponent().setMovementBlocked(!SightSense.IsCircleColliding(PlayerCollision));
                ProcessMovement(DeltaTime, PlayerCollision);

                if (!getActorAnimationSequence().isPlayingMontage() || getMovementComponent().isInRootMotion() || !getActorAnimationSequence().ShouldBlockMovement()) {

                    if (!ActorCollision.IsCollidingWithWorld(getDx(), 0)) {
                        SightSense.getPosition().X += getDx();
                        WorldPosition.X += getDx();
                    }

                    if (!ActorCollision.IsCollidingWithWorld(0, getDy())) {
                        SightSense.getPosition().Y += getDy();
                        WorldPosition.Y += getDy();
                    }
                }
            }
        }
    }

    /**
     * Simple AI Movement logic this logic is temporary, it should be handled by the {@link PhysiX.UMovementComponent}
     *
     * @param DeltaTime       the time since last tick
     * @param PlayerCollision the player to track when in sight
     */
    protected void ProcessMovement(Double DeltaTime,
                                   UCollisionHandler PlayerCollision) {
        getMovementComponent().tick(DeltaTime, PlayerCollision, this, 0.4f);
    }

    //    /**
    //     * Process UI Elements
    //     */
    //    protected void ProcessUITick(boolean bIsInViewport) {
    //
    //        if (bIsInViewport) {
    //            ADungeonOrLevelInstance aDungeonOrLevelInstance = UMasterFunctionLibrary.GetDungeonInstance();
    //            if (aDungeonOrLevelInstance != null && !aDungeonOrLevelInstance.IsWithinFog(getActorCollision())) {
    //                if (!HPBar.isVisible()) {
    //                    HPBar.setVisible(true);
    //                }
    //            } else {
    //                if (HPBar.isVisible())
    //                    HPBar.setVisible(false);
    //            }
    //        } else {
    //            if (HPBar.isVisible())
    //                HPBar.setVisible(false);
    //        }
    //        if (HPBar.isVisible()) HPBar.setBounds((int) (getWorldPosition().GetScreenPosition().X + ((ActorSize / 2) - (70 / 2))), (int) (getWorldPosition().GetScreenPosition().Y - 20), 70, 10);
    //    }

    /**
     * Throw Callback to caller that a certain point of an animation Has Been Reached
     *
     * @param AnimationIndex the index where the notify is coming from
     * @param NotifyName     the notify name
     */
    @Override
    public void OnAnimationNotify(int AnimationIndex,
                                  String NotifyName) {
        log.debug(String.format("notify received %s -> at %d\n", NotifyName, AnimationIndex));
    }

    @Override
    public void OnAttributeChanged(FScalableFloat NewAttribute,
                                   FScalableFloat OldAttribute) {
        log.debug(String.format("Attribute %-12s Changed: %f -> %f", NewAttribute.getName(), OldAttribute.getCurrentValue(), NewAttribute.getCurrentValue()));

        //        //health Related
        //        if (NewAttribute.getName().equals(UDataContainer.ATTRIBUTE_HealthMax)) {
        //            HPBar.setMaximum((int) (NewAttribute.getCurrentValue()));
        //        }
        //        if (NewAttribute.getName().equals(UDataContainer.ATTRIBUTE_Health)) {
        //            HPBar.setValue((int) (NewAttribute.getCurrentValue()));
        //        }
        if (NewAttribute.getName().equals(UDataContainer.ATTRIBUTE_Health) && NewAttribute.getCurrentValue() <= 0) {
            //                    URPGPanel.getGameUI().remove(HPBar);
            if (GetPlayerCharacter() != null) {
                GetAbilitySystemComponent().ApplyGameplayEffectToTarget(GetPlayerCharacter(), null, GE_XP_Gain.class);
            }
            DestroyActor();
        }
    }
}
