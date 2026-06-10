/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GraFX.PlayerUI.UserDefinedUI.SelectionScreen;

import CoreSystems.AbilitySystem.Component.UAbilitySystemComponent;
import CoreUtils.EGameState;
import CoreUtils.FTriplet;
import CoreUtils.FTuple;
import CoreUtils.UDataContainer;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Dungeon button
 * <p>
 * Displayed on the dungeon selection world and used to load dungeons
 */
public class UDungeonButton extends USelectButton {
    /**
     * Overlay color opacity
     */
    private final int        Opacity            = 100;
    /**
     * DungeonIndex
     */
    private       int        DungeonIndex       = 0;
    /**
     * Dungeon State
     */
    private       EGameState Dungeon            = null;
    /**
     * Tells if this dungeon is a boss level
     */
    private       boolean    IsBossLevel        = false;
    /**
     * Tells if this dungeon has already been completed at least once
     */
    private       boolean    IsDungeonCompleted = false;
    /**
     * Color strategy to tell if a dungeon is accessible or not
     */
    private       Color      DungeonColor       = new Color(255, 255, 255, Opacity);

    public UDungeonButton() {
    }

    public UDungeonButton(Icon icon) {
        super(icon);
    }

    public UDungeonButton(BufferedImage buttonBackground,
                          FTriplet<Integer, Integer, FTuple<Integer, Integer>> offset) {
        super(buttonBackground, offset);
    }

    public UDungeonButton(BufferedImage[] sequence,
                          FTriplet<Integer, Integer, FTuple<Integer, Integer>> offset) {
        super(sequence, offset);
    }

    public UDungeonButton(String text) {
        super(text);
    }

    public UDungeonButton(Action a) {
        super(a);
    }

    public UDungeonButton(String text,
                          Icon icon) {
        super(text, icon);
    }

    public int getDungeonIndex() {
        return DungeonIndex;
    }

    public void setDungeonIndex(int dungeonIndex) {
        DungeonIndex = dungeonIndex;
    }

    public boolean isBossLevel() {
        return IsBossLevel;
    }

    public void setBossLevel(boolean bossLevel) {
        IsBossLevel = bossLevel;
    }

    @Override
    public void setText(String arg0) {
        super.setText(arg0);
        FontMetrics metrics      = getFontMetrics(getFont());
        int         width        = metrics.stringWidth(getText());
        int         height       = metrics.getHeight();
        Dimension   newDimension = new Dimension(width + 40, height + 10);
        setPreferredSize(newDimension);
        setBounds(new Rectangle(getLocation(), getPreferredSize()));
    }

    public void SetupColors(UAbilitySystemComponent owner,
                            UDungeonButton[] previousDungeons) {
        if (IsDungeonCompleted) {
            DungeonColor = new Color(0, 255, 0, Opacity);
            return;
        }
        if (Accept(owner)) {
            if (!Accept(previousDungeons)) {
                DungeonColor = new Color(255, 0, 0, Opacity);
            } else {
                DungeonColor = new Color(255, 255, 255, Opacity);
            }
        } else {
            if (Accept(previousDungeons)) {
                DungeonColor = new Color(255, 162, 0, Opacity);
            } else {
                DungeonColor = new Color(255, 0, 0, Opacity);
            }
        }
    }

    /**
     * Tells if this Button can be Used
     *
     * @return true if this dungeon button is unlocked
     */
    public boolean Accept(UAbilitySystemComponent owner) {
        return owner != null && owner.GetAttributeValue(UDataContainer.ATTRIBUTE_Level) >= DungeonIndex;
    }

    /**
     * Tells if this Button can be Used
     *
     * @return true if this dungeon button is unlocked
     */
    public boolean Accept(UDungeonButton[] PreviousDungeons) {
        for (int CurrentDungeon = PreviousDungeons.length - 1; CurrentDungeon >= 0; CurrentDungeon--) {
            if (!PreviousDungeons[CurrentDungeon].IsDungeonCompleted && PreviousDungeons[CurrentDungeon].DungeonIndex < DungeonIndex && IsBossLevel)
                return false;
        }
        return true;
    }

    public EGameState getDungeon() {
        return Dungeon;
    }

    public void setDungeon(EGameState dungeon) {
        Dungeon = dungeon;
    }

    public boolean isDungeonCompleted() {
        return IsDungeonCompleted;
    }

    public void setDungeonCompleted(boolean dungeonCompleted) {
        IsDungeonCompleted = dungeonCompleted;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(DungeonColor);
        Rectangle r = getVisibleRect();
        g.fillRect(r.x, r.y, r.width, r.height);
    }
}
