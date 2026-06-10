/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GraFX.PlayerUI.UserDefinedUI.EndScreen;

import CoreUtils.UDataContainer;
import GameBase.Core.GameModes.UDataRepository;
import GraFX.PlayerUI.GameUIClass;
import GraFX.USpriteSheet;
import Heroes.Player.Classes.Assassin.AssassinClass.AssassinClass;

import java.awt.*;

/**
 * UI to display in the game over world
 */
public class UGameOver extends GameUIClass {
    public UGameOver() {
        USpriteSheet PlayerSheet   = new USpriteSheet("/Sprite/character/PlayerSheet.png", 89, 76, false);
        int          sequenceIndex = 16;
        if (UDataRepository.getGameData().getHumanPlayerClass().equals(AssassinClass.class)) {
            PlayerSheet   = new USpriteSheet("/Sprite/character/PlayerSheetAssassin.png", 50, 37, false);
            sequenceIndex = 8;
        }
        UEndScreenWidget endScreen = new UEndScreenWidget(PlayerSheet.GetSpriteSequence(sequenceIndex));
        endScreen.getTextLabel().setFont(UDataContainer.GameFont.deriveFont(80f));
        endScreen.getDescription().setFont(UDataContainer.GameFont.deriveFont(30f));
        endScreen.getTextLabel().setForeground(new Color(255, 178, 22, 255));
        AddContainer(endScreen);
    }
}
