/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GraFX.PlayerUI.UserDefinedUI;

import Core.URPGPanel;
import CoreUtils.FQuadruplet;
import CoreUtils.UDataContainer;
import GameBase.Core.GameModes.UDataRepository;
import GraFX.PlayerUI.GameUIClass;
import GraFX.PlayerUI.UserDefinedUI.Abilities.UAbilityWidget;
import GraFX.PlayerUI.UserDefinedUI.DataContainer.UASCValueDisplay;
import GraFX.USpriteSheet;
import Heroes.Player.Classes.Assassin.AssassinClass.AssassinClass;
import Heroes.Player.Classes.Fighter.FighterClass.FighterClass;
import Heroes.Player.Classes.Tank.TankClass.TankClass;

import javax.swing.*;
import java.awt.*;

/**
 * Default UI Class
 * <p>
 * This class only holds and manipulates components it does NOT display nor interact with the game UI
 */
public class UPlayerGameUIClass extends GameUIClass {
    /**
     * Text displayed on screen for events
     */
    private final JLabel           PlayerEvent = new JLabel(" ");
    /**
     * In Game Health Bar
     */
    private final UHealthBar       HealthBar   = new UHealthBar();
    /**
     * In Game Mana Bar
     */
    private final UManaBar         ManaBar     = new UManaBar();
    /**
     * Gold display
     */
    private final UASCValueDisplay goldDisplay;
    /**
     * Level display
     */
    private final UASCValueDisplay levelDisplay;
    /**
     * Basic attack cooldown listener display
     */
    private final UAbilityWidget   BasicAttack;
    /**
     * First Ability
     */
    private final UAbilityWidget   Primary;
    /**
     * Second ability
     */
    private final UAbilityWidget   Secondary;

    public UPlayerGameUIClass() {
        PlayerEvent.setFocusable(false);
        PlayerEvent.setOpaque(false);
        PlayerEvent.setHorizontalAlignment(JLabel.CENTER);
        PlayerEvent.setVerticalAlignment(JLabel.CENTER);
        //        PlayerEvent.setBackground(new Color(0, 0, 0, 0));
        PlayerEvent.setForeground(new Color(255, 178, 22));

        PlayerEvent.setFont(UDataContainer.GameFont.deriveFont(24f).deriveFont(Font.ITALIC));

        PlayerEvent.setBounds(0, (int) ((URPGPanel.HEIGHT * 0.1)), URPGPanel.WIDTH, (int) (PlayerEvent.getFont().getSize() * 1.5f));

        HealthBar.setForeground(Color.GREEN);
        HealthBar.setStringPainted(true);
        HealthBar.setFocusable(false);
        HealthBar.setBackground(new Color(0, 0, 0));
        HealthBar.setBorderPainted(false);
        HealthBar.setBounds(URPGPanel.WIDTH / 2 - 300 / 2, (int) (URPGPanel.HEIGHT * 0.90 - 20 / 2), 300, 20);

        ManaBar.setForeground(Color.GREEN);
        ManaBar.setStringPainted(true);
        ManaBar.setFocusable(false);
        ManaBar.setBackground(new Color(0, 0, 0));
        ManaBar.setBorderPainted(false);
        ManaBar.setBounds(HealthBar.getBounds().x, HealthBar.getBounds().y + 30, 300, 20);

        levelDisplay = new UASCValueDisplay("Level : ");
        levelDisplay.setTextColor(Color.white);
        levelDisplay.setAttributeToCapture(UDataContainer.ATTRIBUTE_Level);
        levelDisplay.setBounds(URPGPanel.WIDTH / 50, URPGPanel.HEIGHT / 60, 24 * levelDisplay.getText().length(), 25);

        goldDisplay = new UASCValueDisplay("Gold : ");
        goldDisplay.setTextColor(Color.white);
        goldDisplay.setDefaultColor(new Color(255, 178, 22, 255));
        goldDisplay.setAttributeToCapture(UDataContainer.ATTRIBUTE_Gold);
        goldDisplay.setBounds(URPGPanel.WIDTH / 50, URPGPanel.HEIGHT / 60 + (5 + levelDisplay.getHeight()), 24 * levelDisplay.getText().length(), 25);

        levelDisplay.setFont(UDataContainer.GameFont.deriveFont(24f));
        goldDisplay.setFont(UDataContainer.GameFont.deriveFont(24f));

        int length = (HealthBar.getBounds().x + HealthBar.getWidth()) - HealthBar.getBounds().x;
        int dist   = (length / 4);
        int spawn  = HealthBar.getBounds().x + dist;

        //(sprite sheet,first frame,ability description, ability name)
        FQuadruplet<USpriteSheet, Integer, String, String> AbilityDataBaseAttack = null;
        FQuadruplet<USpriteSheet, Integer, String, String> AbilityDataPrimary    = null;
        FQuadruplet<USpriteSheet, Integer, String, String> AbilityDataSecondary  = null;

        if (UDataRepository.getGameData().getHumanPlayerClass().equals(TankClass.class)) {
            AbilityDataBaseAttack = new FQuadruplet<>(new USpriteSheet("/Heroes/Tank/BaseAttackSprite.png", 84, 140, true), 39, "Perform a basic attack dealing AOE Physical Damage that has a small cooldown and has no cost. This ability may be cancelled by another ability.", "Song Of Our Swords (LMB)"

            );
            AbilityDataSecondary  = new FQuadruplet<>(new USpriteSheet("/Heroes/Tank/shield.png", 32, 31, true), 0, "When the Character is critically wounded (the health drops below 30%) gain a 20% armor increase while the player remains in that state. ", "Undying Will"

            );
            AbilityDataPrimary    = new FQuadruplet<>(new USpriteSheet("/Heroes/Tank/roll.png", 89, 75, true), 0, "Quickly perform a roll to the right or left. Helpfull to dodge incoming enemy attacks and/or projectiles. This ability will cancel the basic attack.", "Rolling guard (SHIFT)"

            );
        } else if (UDataRepository.getGameData().getHumanPlayerClass().equals(AssassinClass.class)) {
            AbilityDataBaseAttack = new FQuadruplet<>(new USpriteSheet("/Heroes/Assassin/BaseAttackSprite.png", 50, 37, true), 0, "Perform a basic attack dealing AOE Physical Damage that has a small cooldown and has no cost. This ability may be cancelled by another ability.", "Blood for blood (LMB)"

            );
            AbilityDataSecondary  = new FQuadruplet<>(new USpriteSheet("/Heroes/Assassin/abil1.png", 50, 37, true), 0, "The damage dealt every 3attacks is increased by 30%.", "Expert damage combo"

            );
            AbilityDataPrimary    = new FQuadruplet<>(new USpriteSheet("/Heroes/Assassin/potion.png", 423, 504, true), 0, "Grants life 1% steal upon damaging enemies.", "Expert Regen combo"

            );
        } else if (UDataRepository.getGameData().getHumanPlayerClass().equals(FighterClass.class)) {
            AbilityDataBaseAttack = new FQuadruplet<>(new USpriteSheet("/Heroes/Fighter/attack.png", 100, 55, true), 0, "Perform a basic attack dealing AOE Physical Damage that has a small cooldown and has no cost. This ability may be cancelled by another ability.", "Unknown mercy (LMB)"

            );
            AbilityDataSecondary  = new FQuadruplet<>(new USpriteSheet("/Heroes/Fighter/buff.png", 100, 55, true), 0, "On enemy hit increase damage dealt by 5% for 7s", "Expert damage combo"

            );
            AbilityDataPrimary    = new FQuadruplet<>(new USpriteSheet("/Heroes/Fighter/roll.png", 100, 55, true), 0, "Quickly perform a roll to the right or left. Helpfull to dodge incoming enemy attacks and/or projectiles. This ability will cancel the basic attack.", "Efficient rolling (SHIFT)"

            );
        } else {
            AbilityDataBaseAttack = new FQuadruplet<>(null, 0, "", "");
            AbilityDataPrimary    = new FQuadruplet<>(null, 0, "", "");
            AbilityDataSecondary  = new FQuadruplet<>(null, 0, "", "");
        }

        boolean IsAssassin = UDataRepository.getGameData().getHumanPlayerClass().equals(AssassinClass.class);
        boolean IsFighter  = UDataRepository.getGameData().getHumanPlayerClass().equals(FighterClass.class);
        BasicAttack = new UAbilityWidget(AbilityDataBaseAttack.FirstValue.GetSpriteSequence(0), AbilityDataBaseAttack.SecondValue, AbilityDataBaseAttack.ThirdValue, AbilityDataBaseAttack.FourthValue);
        BasicAttack.setBounds((spawn) - (25), HealthBar.getBounds().y - 60, 50, 50);
        Secondary = new UAbilityWidget(AbilityDataSecondary.FirstValue.GetSpriteSequence(0), AbilityDataSecondary.SecondValue, AbilityDataSecondary.ThirdValue, AbilityDataSecondary.FourthValue);
        Secondary.setBounds(spawn + (dist) - (25), HealthBar.getBounds().y - 60, 50, 50);
        Secondary.setPassive(true);
        Secondary.SetDelay(50);
        if (IsAssassin) {
            Secondary.SetDelay(100);
            Secondary.setEnabled(true);
        } else if (IsFighter) {
            Secondary.SetDelay(100);
            Secondary.setEnabled(true);
        }
        Primary = new UAbilityWidget(AbilityDataPrimary.FirstValue.GetSpriteSequence(0), AbilityDataPrimary.SecondValue, AbilityDataPrimary.ThirdValue, AbilityDataPrimary.FourthValue);
        Primary.setBounds(spawn + (dist * 2) - (25), HealthBar.getBounds().y - 60, 50, 50);
        if (IsAssassin) {
            Primary.setPassive(true);
            Primary.SetDelay(100);
            Primary.setEnabled(true);
        }
        AddContainer(Secondary);
        AddContainer(Primary);
        AddContainer(BasicAttack);

        AddContainer(goldDisplay);
        AddContainer(levelDisplay);

        AddContainer(PlayerEvent);
        AddContainer(HealthBar);
        AddContainer(ManaBar);
        /*
         * In game custom cursor
         */
        UCursor cursor = new UCursor(new USpriteSheet("/Cursor/Cursor.png", 32, 32, true));
        AddContainer(cursor);
    }

    public UAbilityWidget getSecondary() {
        return Secondary;
    }

    public UAbilityWidget getPrimary() {
        return Primary;
    }

    public UAbilityWidget getBasicAttack() {
        return BasicAttack;
    }

    public JLabel getPlayerEvent() {
        return PlayerEvent;
    }

    public JProgressBar getHealthBar() {
        return HealthBar;
    }

    public UManaBar getManaBar() {
        return ManaBar;
    }

    public UASCValueDisplay getGoldDisplay() {
        return goldDisplay;
    }

    public UASCValueDisplay getLevelDisplay() {
        return levelDisplay;
    }
}
