/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GameBase.Core.GameModes;

import Core.URPGPanel;
import CoreSystems.InventorySystem.UInventory;
import CoreUtils.EGameState;
import CoreUtils.FVector2;
import CoreUtils.UDataContainer;
import CoreUtils.UMasterFunctionLibrary;
import GraFX.PlayerUI.GameUIClass;
import GraFX.PlayerUI.UserDefinedUI.UDungeonSelectorUI;
import InputHandler.InputKeyHandler;
import InputHandler.InputMouseHandler;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;

/**
 * The Dungeon Selector Level
 */
public class ADungeonSelection extends AGameInstance {
    /**
     * Reference to the player inventory
     */
    private final UInventory    playerInventory;
    /**
     * Position of the background
     */
    private final FVector2      bgPos   = new FVector2();
    /**
     * position of the foreground
     */
    private final FVector2      fgPos   = new FVector2();
    /**
     * list of vectors used for parallax effect
     */
    private final FVector2[]    vectors = new FVector2[]{bgPos, fgPos};
    /**
     * List of coefficients for parallax effect
     */
    private final double[]      factors = new double[]{-0.02f, 0.05f};
    /**
     * background
     */
    private       BufferedImage background;
    /**
     * Foreground
     */
    private       BufferedImage Foreground;
    private       Image         backgroundImage;
    private       Image         ForegroundImage;

    public ADungeonSelection(AGameManager mngr) {
        super(mngr);
        try {
            background = ImageIO.read(Objects.requireNonNull(getClass().getClassLoader().getResource("rpg_dungeonselectionbg.png")));
            Foreground = ImageIO.read(Objects.requireNonNull(getClass().getClassLoader().getResource("rpg_dungeonselection.png")));
            float factor = 1.1f;
            backgroundImage = background.getScaledInstance((int) (background.getWidth() * factor), (int) (background.getHeight() * factor), BufferedImage.SCALE_SMOOTH);
            ForegroundImage = Foreground.getScaledInstance((int) (Foreground.getWidth() * factor), (int) (Foreground.getHeight() * factor), BufferedImage.SCALE_SMOOTH);
        } catch (IOException e) {
            log.fatal("Failed to load Dungeon selector background");
        }

        playerInventory = UDataRepository.getGameData().getPlayerInventory();
        if (playerInventory != null) {
            playerInventory.setREAD_ONLY(true);
        }
    }

    @Override
    protected Class<? extends GameUIClass> MakeUIClass() {
        return UDungeonSelectorUI.class;
    }

    @Override
    public void Tick(double DeltaTime) {

        for (int Index = factors.length - 1; Index >= 0; Index--) {
            double   factor   = factors[Index];
            FVector2 vector2  = vectors[Index];
            int      width    = URPGPanel.WIDTH;
            int      height   = URPGPanel.HEIGHT;
            float    clampedX = UMasterFunctionLibrary.MapRangeClamped(InputMouseHandler.x, 0, width, width * -1f, width * 0.5f);
            float    clampedY = UMasterFunctionLibrary.MapRangeClamped(InputMouseHandler.y, 0, height, height * -1f, height * 0.5f);
            vector2.SetXPos((float) (factor * clampedX));
            vector2.SetYPos((float) (factor * clampedY));
        }
    }

    @Override
    public void Input(InputMouseHandler Mouse,
                      InputKeyHandler Key) {

    }

    @Override
    public void PrepareSceneRender(Graphics2D g) {
        if (background != null) g.drawImage(backgroundImage, (int) bgPos.X, (int) bgPos.Y, URPGPanel.WIDTH, URPGPanel.HEIGHT, null);
        if (Foreground != null) g.drawImage(ForegroundImage, (int) fgPos.X, (int) fgPos.Y, URPGPanel.WIDTH, URPGPanel.HEIGHT, null);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f));
        g.setFont(UDataContainer.GameFont);
        g.setColor(Color.black);
        int height = g.getFontMetrics().getHeight() * 4;
        g.fillRect(0, (URPGPanel.HEIGHT / 2) - (height / 2), URPGPanel.WIDTH, height);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1));
    }

    /**
     * Load the shop
     */
    public void OpenShop() {
        GManager.WorldTravel(EGameState.Shop, EGameState.DungeonSelection);
    }

    /**
     * Close the inventory
     */
    public void CloseInventory() {
        if (getUI() != null) {
            getUI().ShowUI();
        }
    }

    /**
     * Open the inventory in read only mode
     */
    public void OpenInventory() {
        if (playerInventory != null) {
            if (getUI() != null) {
                getUI().HideUI();
                JPanel comp = playerInventory.GetInventoryUI();
                URPGPanel.getGameUI().add(comp);
                comp.revalidate();

                getUI().revalidate();
            }
        }
    }

    /**
     * Load the selected dungeon
     *
     * @param DungeonToLoad the dungeon to load
     */
    public void OnDungeonSelected(EGameState DungeonToLoad) {
        GManager.WorldTravel(DungeonToLoad, EGameState.DungeonSelection);
    }
}
