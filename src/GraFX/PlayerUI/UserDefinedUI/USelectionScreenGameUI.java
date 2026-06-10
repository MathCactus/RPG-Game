/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GraFX.PlayerUI.UserDefinedUI;

import Core.URPGPanel;
import CoreUtils.FTriplet;
import CoreUtils.FTuple;
import CoreUtils.UDataContainer;
import GameBase.Core.GameModes.AGameInstance;
import GameBase.Core.GameModes.ASelectionScreen;
import GraFX.PlayerUI.GameUIClass;
import GraFX.PlayerUI.UserDefinedUI.SelectionScreen.USelectButton;
import GraFX.USpriteSheet;
import Heroes.Player.Classes.Assassin.AssassinClass.AssassinClass;
import Heroes.Player.Classes.Fighter.FighterClass.FighterClass;
import Heroes.Player.Classes.Tank.TankClass.TankClass;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * UI for Character selection world
 */
public class USelectionScreenGameUI extends GameUIClass {
    private final USelectButton tankClass;
    private final USelectButton assassinClass;
    private final USelectButton fighterClass;

    public USelectionScreenGameUI() {
        JLabel PlayerEvent = new JLabel("SELECT YOUR CLASS");
        PlayerEvent.setFocusable(false);
        PlayerEvent.setOpaque(true);
        PlayerEvent.setHorizontalAlignment(JLabel.CENTER);
        PlayerEvent.setVerticalAlignment(JLabel.CENTER);
        PlayerEvent.setBackground(new Color(0, 0, 0, 0));
        PlayerEvent.setForeground(new Color(255, 178, 22));

        PlayerEvent.setFont(UDataContainer.GameFont.deriveFont(30f));

        PlayerEvent.setBounds(0, (int) ((URPGPanel.HEIGHT * 0.1)), URPGPanel.WIDTH, PlayerEvent.getFont().getSize());

        USpriteSheet TankSheet = new USpriteSheet("/Sprite/character/PlayerSheet.png", 89, 76, false);
        tankClass = new USelectButton(TankSheet.GetSpriteSequence(16), new FTriplet<>(-120, -100, new FTuple<>(650, 650)));
        tankClass.setBounds(75, 175, 300, 500);
        tankClass.addActionListener(new ClassListener());

        USpriteSheet AssassinSheet = new USpriteSheet("/Sprite/character/PlayerSheetAssassin.png", 50, 37, false);
        assassinClass = new USelectButton(AssassinSheet.GetSpriteSequence(8), new FTriplet<>(-100, 0, new FTuple<>(500, 500)));
        assassinClass.setBounds((URPGPanel.WIDTH / 2) - (150), 175, 300, 500);
        assassinClass.addActionListener(new ClassListener());

        USpriteSheet FighterSheet = new USpriteSheet("/Sprite/character/fighterClass.png", 100, 55, false);
        fighterClass = new USelectButton(FighterSheet.GetSpriteSequence(20), new FTriplet<>(-75, 0, new FTuple<>(500, 500)));
        fighterClass.setBounds((URPGPanel.WIDTH) - 365, 175, 300, 500);
        fighterClass.addActionListener(new ClassListener());

        AddContainer(fighterClass);
        AddContainer(assassinClass);
        AddContainer(tankClass);
        AddContainer(PlayerEvent);
    }

    /**
     * Internal Action listener
     */
    private class ClassListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == tankClass) {
                ASelectionScreen menu = AGameInstance.GetWorld() instanceof ASelectionScreen
                                        ? ((ASelectionScreen) AGameInstance.GetWorld())
                                        : null;
                if (menu != null) {
                    menu.OnCharacterSelected(TankClass.class);
                }
            } else if (e.getSource() == assassinClass) {
                ASelectionScreen menu = AGameInstance.GetWorld() instanceof ASelectionScreen
                                        ? ((ASelectionScreen) AGameInstance.GetWorld())
                                        : null;
                if (menu != null) {
                    menu.OnCharacterSelected(AssassinClass.class);
                }
            } else if (e.getSource() == fighterClass) {
                ASelectionScreen menu = AGameInstance.GetWorld() instanceof ASelectionScreen
                                        ? ((ASelectionScreen) AGameInstance.GetWorld())
                                        : null;
                if (menu != null) {
                    menu.OnCharacterSelected(FighterClass.class);
                }
            }
        }
    }
}
