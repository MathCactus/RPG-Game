/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GraFX.PlayerUI.UserDefinedUI;

import Core.URPGPanel;
import CoreSystems.SaveSystem.UDataSaver;
import CoreSystems.SaveSystem.USaveSlot;
import CoreUtils.EGameState;
import CoreUtils.FTuple;
import CoreUtils.UDataContainer;
import CoreUtils.ULogger;
import GameBase.Core.GameModes.ADungeonSelection;
import GameBase.Core.GameModes.AGameInstance;
import GameBase.Core.GameModes.UDataRepository;
import GraFX.PlayerUI.GameUIClass;
import GraFX.PlayerUI.UserDefinedUI.Buttons.UModernButton;
import GraFX.PlayerUI.UserDefinedUI.DataContainer.UASCValueDisplay;
import GraFX.PlayerUI.UserDefinedUI.Events.UMajorEvent;
import GraFX.PlayerUI.UserDefinedUI.SelectionScreen.UDungeonButton;
import org.apache.log4j.Logger;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * UI for dungeon selector
 */
public class UDungeonSelectorUI extends GameUIClass {
    private static final Logger           log         = ULogger.getLogger(UDungeonSelectorUI.class, "html");
    private final        UMajorEvent      PlayerEvent = new UMajorEvent("Select Your Dungeon");
    /**
     * Dungeon button list
     */
    private              UDungeonButton[] Dungeons    = null;

    public UDungeonSelectorUI() {

        PlayerEvent.setFocusable(false);
        PlayerEvent.setOpaque(true);
        PlayerEvent.setBackground(new Color(0, 0, 0, 0));
        PlayerEvent.setForeground(new Color(255, 178, 22));

        PlayerEvent.setFont(UDataContainer.GameFont.deriveFont(24f));

        PlayerEvent.setBounds(0, (int) ((URPGPanel.HEIGHT * 0.1)), URPGPanel.WIDTH, PlayerEvent.getFont().getSize() * 2);
        PlayerEvent.setVisible(true);
        PlayerEvent.setAutoDestroy(false);
        AddContainer(PlayerEvent);

        BuildDungeonList(3, new EGameState[]{EGameState.Dungeon0, EGameState.Dungeon1, EGameState.BossArena});
        int spawn = (URPGPanel.WIDTH / (Dungeons.length + 1));
        for (int Dungeon = Dungeons.length - 1; Dungeon >= 0; Dungeon--) {
            Dungeons[Dungeon].setBounds((spawn + (spawn * Dungeon)) - (Dungeons[Dungeon].getWidth() / 2), (URPGPanel.HEIGHT / 2) - Dungeons[Dungeon].getHeight() / 2, Dungeons[Dungeon].getWidth(), Dungeons[Dungeon].getHeight());
            Dungeons[Dungeon].addActionListener(new DungeonActionListener());
            Dungeons[Dungeon].SetupColors(UDataRepository.getGameData().getPlayerASC(), Dungeons);
            AddContainer(Dungeons[Dungeon]);
        }

        UASCValueDisplay LevelDisplay = new UASCValueDisplay("Level : ");
        LevelDisplay.setTextColor(Color.white);
        LevelDisplay.setAttributeToCapture(UDataContainer.ATTRIBUTE_Level);
        LevelDisplay.setBounds(URPGPanel.WIDTH / 50, URPGPanel.HEIGHT / 60, 24 * LevelDisplay.getText().length(), 25);

        UASCValueDisplay GoldDisplay = new UASCValueDisplay("Gold : ");
        GoldDisplay.setTextColor(Color.white);
        GoldDisplay.setDefaultColor(new Color(255, 178, 22, 255));
        GoldDisplay.setAttributeToCapture(UDataContainer.ATTRIBUTE_Gold);
        GoldDisplay.setBounds(URPGPanel.WIDTH / 50, URPGPanel.HEIGHT / 60 + (5 + LevelDisplay.getHeight()), 24 * LevelDisplay.getText().length(), 25);

        LevelDisplay.setFont(UDataContainer.GameFont.deriveFont(24f));
        GoldDisplay.setFont(UDataContainer.GameFont.deriveFont(24f));

        AddContainer(new UModernButton() {
            {

                setText("SHOP");

                addActionListener(e -> {
                    ADungeonSelection CurrentWorld = AGameInstance.GetWorld() instanceof ADungeonSelection
                                                     ? ((ADungeonSelection) AGameInstance.GetWorld())
                                                     : null;
                    if (CurrentWorld != null) {
                        URPGPanel.getGameUI().removeAll();
                        CurrentWorld.OpenShop();
                    }
                });
                setBounds(URPGPanel.WIDTH - (int) (URPGPanel.WIDTH * 0.005f + getFontMetrics(getFont()).stringWidth(getText()) * 4), URPGPanel.HEIGHT - getFontMetrics(getFont()).getHeight() * 6, getFontMetrics(getFont()).stringWidth(getText()) * 4, getFontMetrics(getFont()).getHeight() * 2);
            }
        });
        AddContainer(new UModernButton() {
            {

                setText("View Inventory");

                addActionListener(e -> {
                    ADungeonSelection dungeonSelection = AGameInstance.GetWorld() instanceof ADungeonSelection
                                                         ? ((ADungeonSelection) AGameInstance.GetWorld())
                                                         : null;
                    if (dungeonSelection != null) {
                        dungeonSelection.getUI().HideUI();
                        dungeonSelection.OpenInventory();
                    }
                });
                setBounds((int) (URPGPanel.WIDTH * 0.005f), URPGPanel.HEIGHT - getFontMetrics(getFont()).getHeight() * 6, getFontMetrics(getFont()).stringWidth(getText()) * 2, getFontMetrics(getFont()).getHeight() * 2);
            }
        });

        AddContainer(GoldDisplay);
        AddContainer(LevelDisplay);
        //Background save
        new Thread(() -> UDataSaver.getDataSaver().QuickSave(Dungeons)).start();
    }

    /**
     * Build the dungeons
     *
     * @param max the max number of dungeons
     */
    private void BuildDungeonList(int max,
                                  EGameState[] DungeonsWorlds) {

        USaveSlot save = UDataSaver.getDataSaver().getSaveSlot();
        if (UDataSaver.getDataSaver().SaveExists() && save.getDungeonStates() != null) {
            log.trace("Recovering Dungeons Info");
            Dungeons = save.getDungeonStates();
            for (int DungeonIndex = Dungeons.length - 1; DungeonIndex >= 0; DungeonIndex--) {
                if (UDataRepository.getCurrentDungeonState() != null) {
                    if (UDataRepository.getCurrentDungeonState().FirstPair == (Dungeons[DungeonIndex].getDungeon())) {
                        if (!Dungeons[DungeonIndex].isDungeonCompleted()) {
                            Dungeons[DungeonIndex].setDungeonCompleted(UDataRepository.getCurrentDungeonState().SecondPair);
                        }
                    }
                }
            }
        } else {
            Dungeons = new UDungeonButton[max];

            for (int DungeonIndex = max - 1; DungeonIndex >= 0; DungeonIndex--) {
                UDungeonButton uDungeonButton = new UDungeonButton();
                uDungeonButton.setFocusable(false);
                Dungeons[DungeonIndex] = uDungeonButton;
                Dungeons[DungeonIndex].setFont(UDataContainer.GameFont);
                log.trace(String.format("Constructing Dungeon Button %s", Dungeons[DungeonIndex]));
                Dungeons[DungeonIndex].setText(String.format("Dungeon - %d", DungeonIndex + 1));
                if (DungeonIndex < DungeonsWorlds.length) Dungeons[DungeonIndex].setDungeon(DungeonsWorlds[DungeonIndex]);
                Dungeons[DungeonIndex].setMargin(new Insets(30, 0, 30, 0));
                Dungeons[DungeonIndex].setBounds(0, 0, Dungeons[DungeonIndex].getFontMetrics(Dungeons[DungeonIndex].getFont()).stringWidth(Dungeons[DungeonIndex].getText()) + 10, Dungeons[DungeonIndex].getFont().getSize());
                Dungeons[DungeonIndex].setSize((int) Dungeons[DungeonIndex].getBounds().getWidth(), (int) Dungeons[DungeonIndex].getBounds().getHeight() * 2);
                Dungeons[DungeonIndex].setDungeonIndex(DungeonIndex == 0 ? 0 : DungeonIndex == 1 ? 30 : 50);
                if (DungeonIndex % 2 == 0) Dungeons[DungeonIndex].setBossLevel(true);
            }
        }
    }

    /**
     * Internal Action listener
     */
    private class DungeonActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            UDungeonButton Dungeon = (UDungeonButton) e.getSource();
            if (Dungeon.Accept(Dungeons)) {
                if (Dungeon.getDungeon() != null) {
                    if (AGameInstance.GetWorld() instanceof ADungeonSelection) {
                        log.debug(String.format("Loading %s", Dungeon.getDungeon()));

                        UDataRepository.setCurrentDungeonState(new FTuple<>(Dungeon.getDungeon(), Dungeon.isDungeonCompleted()));
                        URPGPanel.getGameUI().removeAll();
                        ((ADungeonSelection) AGameInstance.GetWorld()).OnDungeonSelected(Dungeon.getDungeon());
                    } else {
                        log.fatal(String.format("The World %s is not a Dungeon Selection World", AGameInstance.GetWorld()));
                    }
                } else {
                    log.fatal("Failed to load Dungeon because it was never set");
                }
            } else {
                PlayerEvent.setEventText("You must complete all the dungeons before in order to access the boss dungeon");
                PlayerEvent.setVisible(true);
                log.debug("You must complete all the dungeons before in order to access the boss dungeon");
            }
        }
    }
}
