/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GameBase.Core.GameModes;

import Core.URPGPanel;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.EGameplayEffectOperationType;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.USetByCallerMagnitudeSpec;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.InventorySystem.Equipment.UArmorBuilder;
import CoreSystems.InventorySystem.Equipment.UEquipment;
import CoreSystems.SaveSystem.UDataSaver;
import CoreSystems.ShopSystem.Effects.GoldCost;
import CoreUtils.*;
import GraFX.PlayerUI.GameUIClass;
import GraFX.PlayerUI.UserDefinedUI.EndScreen.UEndGameUI;
import InputHandler.InputKeyHandler;
import InputHandler.InputMouseHandler;

import java.awt.*;
import java.util.Objects;

/**
 * End Screen display of dungeon completion
 */
public class AEndScreen extends AGameInstance {
    /**
     * The time that this display should ,remain active
     */
    private final int    DisplayTime = 120;
    /**
     * The current elapsed time
     */
    private       double Time;

    public AEndScreen(AGameManager mngr) {
        super(mngr);
        boolean lastSuccessGameState = UDataRepository.getGameData().isLastSuccessGameState();
        if (getUI() instanceof UEndGameUI) {
            if (lastSuccessGameState) {
                if (UDataRepository.getGameData().getPlayerInventory() != null) {
                    PrepareDoc();
                    int Gold = GenerateGold();
                    UDataRepository.getGameData().getPlayerASC().ApplyGameplayEffectToSelf(GoldCost.class, new USetByCallerMagnitudeSpec(new FTriplet<>(EGameplayEffectOperationType.ADD, new FGameplayTag(UDataContainer.ATTRIBUTE_Gold), (float) Gold)));
                    ((UEndGameUI) getUI()).getEndScreen().getDescription().setFont(UDataContainer.GameFont.deriveFont(18f));
                    ((UEndGameUI) getUI()).getEndScreen().getDescription().setText(String.format("--Click on the character to continue--\n\nProfit: $%d Gold\n\n%s", Gold, MakeRewardsClear()));
                } else ((UEndGameUI) getUI()).getEndScreen().getDescription().setText("An Error Occurred While Generating The Game Rewards");
            } else {
                if (UDataRepository.getGameData().getPlayerInventory() != null) {
                    PrepareDoc();
                    ((UEndGameUI) getUI()).getEndScreen().getTextLabel().setText("WASTED");
                    ((UEndGameUI) getUI()).getEndScreen().getTextLabel().setForeground(new Color(255, 0, 0));
                    ((UEndGameUI) getUI()).getEndScreen().getDescription().setFont(UDataContainer.GameFont.deriveFont(18f));
                    ((UEndGameUI) getUI()).getEndScreen().getDescription().setText(String.format("--Click on the character to continue--\n\nProfit: $-%d Gold\n\n", 0) + GetLostQuotes());
                }
            }
        }

        UDataRepository.getGameData().getPlayerASC().Finalize();
        UDataRepository.getGameData().getPlayerInventory().Finalize();
        UDataRepository.setCurrentDungeonState(new FTuple<>(UDataRepository.getCurrentDungeonState().FirstPair, lastSuccessGameState));
        UDataSaver.getDataSaver().QuickSave();
    }

    /**
     * set the default doc
     */
    private void PrepareDoc() {
        ((UEndGameUI) getUI()).getEndScreen().getDescription().setDocument(UMasterFunctionLibrary.MakeDefaultDocumentStyle(Color.white, new Color(39, 255, 0), new Color(255, 0, 0)));
    }

    /**
     * Calculate the gold obtained from completing the level
     *
     * @return the calculated gold
     */
    private int GenerateGold() {
        int BaseGold = 50;
        int Level    = (int) UDataRepository.getGameData().getPlayerASC().GetAttributeValue(UDataContainer.ATTRIBUTE_Level);

        return BaseGold + (((BaseGold) * Level / 100) + UMasterFunctionLibrary.RandInt(UMasterFunctionLibrary.RandInt(0, 10), UMasterFunctionLibrary.RandInt(10, 10 * Level)));
    }

    /**
     * Build the string for the display of the rewards that the player got
     *
     * @return the string to display of the rewards the player obtained upon completing the level
     */
    private String MakeRewardsClear() {
        Objects.requireNonNull(UDataRepository.getGameData().getPlayerASC());
        Objects.requireNonNull(UDataRepository.getGameData().getPlayerInventory());
        StringBuilder      out         = new StringBuilder("Rewards Obtained:\n\n");
        int                Level       = (int) UDataRepository.getGameData().getPlayerASC().GetAttributeValue(UDataContainer.ATTRIBUTE_Level);
        final UEquipment[] uEquipments = UArmorBuilder.Generate10RandomItems(Level);
        UDataRepository.getGameData().getPlayerInventory().AddAllEquipment(uEquipments);

        for (UEquipment uEquipment : uEquipments) {
            out.append(String.format("\tArtifact: %s\n\t\tRarity:  %s \n\t\tStats: \n\t\t     %s", uEquipment.EquipmentName(), uEquipment.getEquipmentQuality().getQualityName(), uEquipment.getStats(true, false, false, false).replace("\n", "\n\t\t     ")));
            out.append("\n\n");
        }

        return out.toString();
    }

    private String GetLostQuotes() {
        String[] quotes = {"You may want to fight weaker enemies.",
                           "Sometimes Patience is the key to victory.",
                           "Having good artifacts is one step further to victory.",
                           "Make sure to use your Hero's special abilities in your advantage!",
                           "-Death is temporary, Honor is eternal.\n\nKeep trying!",
                           "As the legendary night once said:\n\n\s-A great battle is a terrible thing,but in the midst of blood and carnage, there is sometimes also beauty, beauty that could break your heart."};
        return quotes[UMasterFunctionLibrary.RandInt(0, quotes.length)];
    }

    @Override
    protected Class<? extends GameUIClass> MakeUIClass() {
        return UEndGameUI.class;
    }

    @Override
    public void Tick(double DeltaTime) {
        Time += DeltaTime;

        if ((Time / UDataContainer.BILLION) > DisplayTime) {
            URPGPanel.getGameUI().removeAll();
            GManager.WorldTravel(EGameState.DungeonSelection, EGameState.EndGame);
        }
    }

    @Override
    public void Input(InputMouseHandler Mouse,
                      InputKeyHandler Key) {

        if (Mouse.getMouseButton() != -1) {
            URPGPanel.getGameUI().removeAll();
            GManager.WorldTravel(EGameState.DungeonSelection, EGameState.EndGame);
        }
    }

    @Override
    public void PrepareSceneRender(Graphics2D g) {

    }
}
