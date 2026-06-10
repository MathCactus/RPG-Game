/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Player.Base;

import Core.URPGPanel;
import CoreSystems.AbilitySystem.BaseActor.AASBaseActor;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreSystems.InventorySystem.UInventory;
import CoreUtils.FVector2;
import CoreUtils.UDataContainer;
import CoreUtils.UMasterFunctionLibrary;
import GameBase.Core.GameModes.ADungeonOrLevelInstance;
import GameBase.Core.GameModes.AGameInstance;
import GameBase.Core.GameModes.BossArena;
import GameBase.Core.GameModes.UDataRepository;
import GameBase.Items.UItem;
import GraFX.Animation.IAnimationNotifyCallback;
import GraFX.PlayerUI.GameUIClass;
import GraFX.PlayerUI.UserDefinedUI.Events.UMajorEvent;
import GraFX.PlayerUI.UserDefinedUI.UHealthBar;
import GraFX.PlayerUI.UserDefinedUI.UPlayerGameUIClass;
import GraFX.USpriteSheet;
import Heroes.Global.Shared.Abilities.GA_HitReaction;
import InputHandler.InputKeyHandler;
import InputHandler.InputMouseHandler;
import PhysiX.UCollisionHandler;
import World.Tiles.Blocks.UExitBlock;
import World.Tiles.Blocks.UMapBlock;
import World.Tiles.Blocks.UYESBlock;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

/**
 * Abstract representation of physical human controlled player
 */
public class APlayerParentDummy extends AASBaseActor implements IAnimationNotifyCallback {
    /**
     * defines the bounds of a box that serves as interaction proximity sensor
     */
    private final UCollisionHandler InteractBox     = new UCollisionHandler(getWorldPosition(), getActorSize(), getActorSize());
    /**
     * defines the bounds of a box that serves as interaction proximity sensor
     */
    private final UCollisionHandler FOVBox          = new UCollisionHandler(getWorldPosition(), getActorSize() * 4, getActorSize() * 4) {
        {
            setCollisionXOffset(-getActorSize() * 1.5f);
            setCollisionYOffset(-getActorSize() * 1.5f);
        }
    };
    /**
     * The UI Reference, will throw NullPointerException if the UI has not been correctly initialized
     */
    private final GameUIClass       UIReference     = UMasterFunctionLibrary.GetDungeonInstance() == null
                                                      ? null
                                                      : UMasterFunctionLibrary.GetDungeonInstance().getUI();
    /**
     * Player inventory
     */
    private final UInventory        PlayerInventory = UDataRepository.getGameData().getPlayerInventory() == null
                                                      ? new UInventory()
                                                      : UDataRepository.getGameData().getPlayerInventory();

    public APlayerParentDummy(USpriteSheet Sheet,
                              FVector2 SpawnOrigin,
                              int ActorSize) {
        super(Sheet, SpawnOrigin, ActorSize);
        setASC(UDataRepository.getGameData().getPlayerASC());
        GetAbilitySystemComponent().GrantAbility(GA_HitReaction.class);
        PlayerInventory.setOwner(this);
    }

    @Override
    public void Tick(double DeltaTime) {

        ADungeonOrLevelInstance aDungeonOrLevelInstance = UMasterFunctionLibrary.GetDungeonInstance();
        if (aDungeonOrLevelInstance != null) aDungeonOrLevelInstance.ClearFog(FOVBox);
        ProcessMovement(DeltaTime);
        ActorAnimationSequence.Tick(DeltaTime);
        PerformAnimation();

        if (!getActorAnimationSequence().isPlayingMontage() || !getActorAnimationSequence().ShouldBlockMovement() || getMovementComponent().isInRootMotion()) {
            if (!ActorCollision.IsCollidingWithWorld(getDx(), 0)) {
                //Dungeon1.MapPosition.XPos+=dx ;
                WorldPosition.X += getDx();
            }
            if (!ActorCollision.IsCollidingWithWorld(0, getDy())) {
                //Dungeon1.MapPosition.YPos += dy ;
                WorldPosition.Y += getDy();
            }
        }

        try {
            if (aDungeonOrLevelInstance != null) {

                if (aDungeonOrLevelInstance.PerformTraceForItems(InteractBox).size() > 0) {

                    int size = ((ADungeonOrLevelInstance) AGameInstance.GetWorld()).PerformTraceForItems(InteractBox).size();
                    if (UIReference instanceof UPlayerGameUIClass) ((UPlayerGameUIClass) UIReference).getPlayerEvent().setText(String.format("Press R to collect %d Item%s", size,
                                                                                                                                             size > 1
                                                                                                                                             ? "s"
                                                                                                                                             : ""));
                } else {

                    if (UIReference instanceof UPlayerGameUIClass) ((UPlayerGameUIClass) UIReference).getPlayerEvent().setText(" ");
                }
                if (aDungeonOrLevelInstance.PerformTraceForObjects(InteractBox, UExitBlock.class).size() > 0) {
                    if (UIReference instanceof UPlayerGameUIClass) {
                        ((UPlayerGameUIClass) UIReference).getPlayerEvent().setText(String.format("%s\nPress R To Exit", ((UPlayerGameUIClass) UIReference).getPlayerEvent().getText()));
                    }
                }
                if (aDungeonOrLevelInstance.PerformTraceForObjects(InteractBox, UYESBlock.class).size() > 0) {
                    if (UIReference instanceof UPlayerGameUIClass) {
                        ((UPlayerGameUIClass) UIReference).getPlayerEvent().setText(String.format("%s\nPress R to interact with the curious being", ((UPlayerGameUIClass) UIReference).getPlayerEvent().getText()));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(69);
        }
    }

    @Override
    public void Input(InputMouseHandler Mouse,
                      InputKeyHandler Key) {
        super.Input(Mouse, Key);
        if (Key.getInteract().isClicked()) {
            for (UItem item : ((ADungeonOrLevelInstance) AGameInstance.GetWorld()).PerformTraceForItems(InteractBox)) {
                if (item != null) item.ConsumeItem(this);
            }
            if (UMasterFunctionLibrary.GetDungeonInstance() != null) {
                if (UMasterFunctionLibrary.GetDungeonInstance().PerformTraceForObjects(InteractBox, UExitBlock.class).size() > 0) {
                    UMasterFunctionLibrary.GetDungeonInstance().OnGameEnd(true);
                }
            }
            if (UMasterFunctionLibrary.GetDungeonInstance() != null) {
                ArrayList<UMapBlock> Beings = UMasterFunctionLibrary.GetDungeonInstance().PerformTraceForObjects(InteractBox, UYESBlock.class);
                if (Beings.size() > 0) {
                    Beings.forEach(B -> ((UYESBlock) B).Interact());
                }
            }
        }

        if (Key.getInvent().isClicked()) {
            if (!(AGameInstance.GetWorld() instanceof BossArena)) {
                JPanel comp = PlayerInventory.GetInventoryUI();

                final Component[] components = URPGPanel.getGameUI().getComponents();
                boolean           Exists     = false;
                for (int ComponentIndex = components.length - 1; ComponentIndex >= 0; ComponentIndex--) {
                    if (components[ComponentIndex] == comp) {
                        Exists = true;
                        break;
                    }
                }
                GameUIClass ui = AGameInstance.GetWorld().getUI();
                if (!Exists) {
                    if (ui != null) ui.HideUI();
                    URPGPanel.getGameUI().add(comp);
                    comp.revalidate();
                    //                comp.validate();
                    //                comp.repaint();
                } else {
                    if (ui != null) ui.ShowUI();
                    URPGPanel.getGameUI().remove(comp);
                    URPGPanel.getGameUI().invalidate();
                }
            } else {
                URPGPanel.getGameUI().add(new UMajorEvent("You cannot perform this action during a boss fight") {
                    {
                        setVisible(true);
                        setFont(UDataContainer.GameFont.deriveFont(18f));
                        setBounds(0, (int) (URPGPanel.HEIGHT * 0.1), URPGPanel.WIDTH, getFontMetrics(getFont()).getHeight() * 2);
                    }
                });
            }
        }
    }

    @Override
    public void PrepareSceneRender(Graphics2D g) {
        if (URPGPanel.DEBUG) {
            //debug player image
            g.setColor(new Color(0, 194, 255));
            g.drawRect((int) (WorldPosition.GetScreenPosition().X), (int) (WorldPosition.GetScreenPosition().Y), ActorSize, ActorSize);

            //debug player collision
            g.setColor(new Color(0, 255, 9));
            g.drawRect((int) (WorldPosition.GetScreenPosition().X + ActorCollision.getCollisionXOffset()), (int) (WorldPosition.GetScreenPosition().Y + ActorCollision.getCollisionYOffset()), (int) ActorCollision.getCollisionWidth(), (int) ActorCollision.getCollisionHeight());

            //debug player attack box
            g.setColor(new Color(255, 0, 0));
            UCollisionHandler HitCollision = FOVBox;
            g.drawRect((int) (HitCollision.getPosition().GetScreenPosition().X + HitCollision.getCollisionXOffset()), (int) (HitCollision.getPosition().GetScreenPosition().Y + HitCollision.getCollisionYOffset()), (int) HitCollision.getCollisionWidth(), (int) HitCollision.getCollisionHeight());

            //debug stats
            g.setColor(new Color(255, 0, 153));
            int x = 20;
            int y = 550;
            for (String line : DebugStats().split("\n")) {
                g.drawString(line, x, y += g.getFontMetrics().getHeight());
                //                g.drawString(DebugStats(), 20, 300);
            }
        }

        GetAbilitySystemComponent().AbilityGraphicsDebug(g);

        g.drawImage(ActorAnimationSequence.getCurrentAnimationSequence(), (int) WorldPosition.GetScreenPosition().X, (int) WorldPosition.GetScreenPosition().Y, ActorSize, ActorSize, null);
    }

    /**
     * Debug stats
     *
     * @return the debug stats as string
     */
    public final String DebugStats() {
        String Out = "Stats:\n";
        Out += String.format("\s\s%-12s->%.1f\n", UDataContainer.ATTRIBUTE_Health, GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_Health));
        Out += String.format("\s\s%-12s->%.1f\n", UDataContainer.ATTRIBUTE_HealthMax, GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_HealthMax));
        Out += String.format("\s\s%-12s->%.1f\n", UDataContainer.ATTRIBUTE_HealthRegen, GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_HealthRegen));
        Out += String.format("\s\s%-12s->%.1f\n", UDataContainer.ATTRIBUTE_Mana, GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_Mana));
        Out += String.format("\s\s%-12s->%.1f\n", UDataContainer.ATTRIBUTE_ManaMax, GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_ManaMax));
        Out += String.format("\s\s%-12s->%.1f\n", UDataContainer.ATTRIBUTE_ManaRegen, GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_ManaRegen));
        Out += String.format("\s\s%-12s->%.1f\n", UDataContainer.ATTRIBUTE_Armor, GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_Armor));
        Out += String.format("\s\s%-12s->%.1f\n", UDataContainer.ATTRIBUTE_Power, GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_Power));
        Out += String.format("\s\s%-12s->%.1f\n", UDataContainer.ATTRIBUTE_CriticalRating, GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_CriticalRating));
        Out += String.format("\s\s%-12s->%.1f\n", UDataContainer.ATTRIBUTE_CriticalDamage, GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_CriticalDamage));
        return Out;
    }

    /**
     * Process movement
     *
     * @param DeltaTime the time since last call
     */
    protected void ProcessMovement(double DeltaTime) {
        getMovementComponent().tick(DeltaTime);
    }

    /**
     * initialize inventory
     */
    public final void InitInventory() {
        getPlayerInventory().InitializeInventory();
        InventoryInitialized();
    }

    public UInventory getPlayerInventory() {
        return PlayerInventory;
    }

    /**
     * Tells that the inventory has been initialized
     */
    protected void InventoryInitialized() {

    }

    @Override
    protected void OnDestroy() {
        ADungeonOrLevelInstance aDungeonOrLevelInstance = UMasterFunctionLibrary.GetDungeonInstance();
        if (aDungeonOrLevelInstance != null) {
            aDungeonOrLevelInstance.OnGameEnd(false);
        }
    }

    @Override
    public void OnAttributeChanged(FScalableFloat NewAttribute,
                                   FScalableFloat OldAttribute) {
        log.debug(String.format("Attribute %s Changed: %f -> %f", NewAttribute, OldAttribute.getCurrentValue(), NewAttribute.getCurrentValue()));

        //health Related
        if (NewAttribute.getName().equals(UDataContainer.ATTRIBUTE_HealthMax)) {
            if (UIReference instanceof UPlayerGameUIClass) ((UPlayerGameUIClass) UIReference).getHealthBar().setMaximum((int) (NewAttribute.getCurrentValue()));
        }

        if (NewAttribute.getName().equals(UDataContainer.ATTRIBUTE_Health)) {
            if (NewAttribute.getCurrentValue() <= 0) {
                DestroyActor();
            } else if (UIReference instanceof UPlayerGameUIClass) ((UPlayerGameUIClass) UIReference).getHealthBar().setValue((int) (NewAttribute.getCurrentValue()));
        }

        if (NewAttribute.getName().equals(UDataContainer.ATTRIBUTE_HealthRegen)) {
            if (UIReference instanceof UPlayerGameUIClass) ((UHealthBar) ((UPlayerGameUIClass) UIReference).getHealthBar()).setRegeneration((NewAttribute.getCurrentValue()));
        }

        //mana Related
        if (NewAttribute.getName().equals(UDataContainer.ATTRIBUTE_ManaMax)) {
            if (UIReference instanceof UPlayerGameUIClass) ((UPlayerGameUIClass) UIReference).getManaBar().setMaximum((int) (NewAttribute.getCurrentValue()));
        }

        if (NewAttribute.getName().equals(UDataContainer.ATTRIBUTE_Mana)) {
            if (UIReference instanceof UPlayerGameUIClass) ((UPlayerGameUIClass) UIReference).getManaBar().setValue((int) (NewAttribute.getCurrentValue()));
        }

        if (NewAttribute.getName().equals(UDataContainer.ATTRIBUTE_ManaRegen)) {
            if (UIReference instanceof UPlayerGameUIClass) ((UPlayerGameUIClass) UIReference).getManaBar().setRegeneration((NewAttribute.getCurrentValue()));
        }
    }

    /**
     * Force UI Repaint
     */
    public void ForceUIRepaint() {
        if (UIReference instanceof UPlayerGameUIClass) {
            ((UPlayerGameUIClass) UIReference).getHealthBar().setMaximum((int) GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_HealthMax));
            ((UPlayerGameUIClass) UIReference).getHealthBar().setValue((int) (GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_Health)));
            ((UPlayerGameUIClass) UIReference).getManaBar().setMaximum((int) (GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_ManaMax)));
            ((UPlayerGameUIClass) UIReference).getManaBar().setValue((int) (GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_Mana)));
            ((UHealthBar) ((UPlayerGameUIClass) UIReference).getHealthBar()).setRegeneration(GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_HealthRegen));
            ((UPlayerGameUIClass) UIReference).getManaBar().setRegeneration(GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_ManaRegen));
        }
        UIReference.ForceUpdate();
    }

    public GameUIClass getUIReference() {
        return UIReference;
    }

    /**
     * Throw Callback to caller that a certain point of an animation Has Been Reached
     *
     * @param AnimationIndex the index of the animation that triggered the notify
     * @param NotifyName     the name of the notify
     */
    @Override
    public void OnAnimationNotify(int AnimationIndex,
                                  String NotifyName) {
        log.debug(String.format("Received notify [%s] at index (%d)", NotifyName, AnimationIndex));
    }
}
