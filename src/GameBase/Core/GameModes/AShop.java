/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GameBase.Core.GameModes;

import Core.URPGPanel;
import CoreSystems.SaveSystem.UDataSaver;
import CoreSystems.ShopSystem.UShop;
import CoreUtils.EGameState;
import InputHandler.InputKeyHandler;
import InputHandler.InputMouseHandler;

import java.awt.*;

/**
 * The shop system
 * <p>
 * The shop system implements a refresh timer that does not depend in the player's active time. Even if the game is closed the time elapsed will be taken in consideration
 * The shop sells various items for the player to buy at will
 */
public class AShop extends AGameInstance {
    private UShop shop;

    public AShop(AGameManager mngr) {
        super(mngr);
        UDataRepository gameData = UDataRepository.getGameData();
        shop = gameData.getShop();
        if (shop == null) {
            shop = new UShop();
            gameData.setShop(shop);
        }
        shop.InitShop();
        URPGPanel.getGameUI().add(shop.getShopUI());
        shop.getShopUI().validate();
        shop.getShopUI().repaint();
    }

    /**
     * Travels back to the dungeon selection menu
     */
    public final void OnExit() {
        URPGPanel.getGameUI().removeAll();
        UDataSaver.getDataSaver().QuickSave();
        GManager.WorldTravel(EGameState.DungeonSelection, EGameState.Shop);
    }

    @Override
    public void Tick(double DeltaTime) {
        shop.Tick(DeltaTime);
    }

    @Override
    public void Input(InputMouseHandler Mouse,
                      InputKeyHandler Key) {

    }

    @Override
    public void PrepareSceneRender(Graphics2D g) {

    }
}
