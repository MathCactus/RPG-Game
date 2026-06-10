/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GameBase.Core.GameModes;

import Core.URPGPanel;
import CoreSystems.AbilitySystem.BaseActor.AASBaseActor;
import CoreSystems.AbilitySystem.Component.UAbilitySystemComponent;
import CoreSystems.InventorySystem.UInventory;
import CoreSystems.SaveSystem.UDataSaver;
import GraFX.PlayerUI.GameUIClass;
import GraFX.PlayerUI.UserDefinedUI.USelectionScreenGameUI;
import Heroes.Player.Base.Shared.Attributes.UPlayerSharedAttributes;
import InputHandler.InputKeyHandler;
import InputHandler.InputMouseHandler;

import java.awt.*;

/**
 * Selection screen world
 */
public class ASelectionScreen extends AGameInstance {
    public ASelectionScreen(AGameManager mngr) {
        super(mngr);
    }

    public void OnCharacterSelected(Class<? extends AASBaseActor> ChosenClass) {
        UDataRepository.getGameData().setHumanPlayerClass(ChosenClass);
        UAbilitySystemComponent playerASC = new UAbilitySystemComponent();
        playerASC.CreatedAttributeSet(UPlayerSharedAttributes.class);
        UDataRepository.getGameData().setPlayerASC(playerASC);
        UInventory playerInventory = new UInventory();
        UDataRepository.getGameData().setPlayerInventory(playerInventory);
        URPGPanel.getGameUI().removeAll();
        UDataSaver.getDataSaver().QuickSave();
        GManager.LoadEnvironment();
    }

    @Override
    protected Class<? extends GameUIClass> MakeUIClass() {
        return USelectionScreenGameUI.class;
    }

    @Override
    public void Tick(double DeltaTime) {

    }

    @Override
    public void Input(InputMouseHandler Mouse,
                      InputKeyHandler Key) {

    }

    @Override
    public void PrepareSceneRender(Graphics2D g) {

    }
}
