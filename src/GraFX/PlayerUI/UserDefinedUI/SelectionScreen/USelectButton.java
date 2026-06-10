/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GraFX.PlayerUI.UserDefinedUI.SelectionScreen;

import CoreUtils.FTriplet;
import CoreUtils.FTuple;
import GameBase.Core.IDynamic;
import GraFX.Animation.UAnimationSequence;
import GraFX.PlayerUI.UserDefinedUI.UButton;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.Serializable;

/**
 * Button used to display the available characters in the class selection screen
 */
public class USelectButton extends UButton implements IDynamic, Serializable {
    private transient BufferedImage                                        ButtonBackground = null;
    private transient UAnimationSequence                                   Animation        = null;
    /**
     * Offset and size data (xOffset,yOffset,Size)
     */
    private           FTriplet<Integer, Integer, FTuple<Integer, Integer>> Offset           = null;

    public USelectButton() {
    }

    public USelectButton(Icon icon) {
        super(icon);
    }

    public USelectButton(BufferedImage buttonBackground,
                         FTriplet<Integer, Integer, FTuple<Integer, Integer>> offset) {
        ButtonBackground = buttonBackground;
        Offset           = offset;
        setBackground(new Color(0, 0, 0, 0));
        setOpaque(false);
    }

    public USelectButton(BufferedImage[] sequence,
                         FTriplet<Integer, Integer, FTuple<Integer, Integer>> offset) {
        Animation = new UAnimationSequence(sequence);
        Offset    = offset;
        setBackground(new Color(0, 0, 0, 0));
        setOpaque(false);
    }

    public USelectButton(String text) {
        super(text);
    }

    public USelectButton(Action a) {
        super(a);
    }

    public USelectButton(String text,
                         Icon icon) {
        super(text, icon);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        if (ButtonBackground != null) {
            g2d.drawImage(ButtonBackground, getVisibleRect().x + Offset.FirstValue, getVisibleRect().y + Offset.SecondValue, Offset.ThirdValue.FirstPair, Offset.ThirdValue.SecondPair, null);
        } else if (Animation != null) {
            g2d.drawImage(Animation.getCurrentAnimationSequence(), getVisibleRect().x + Offset.FirstValue, getVisibleRect().y + Offset.SecondValue, Offset.ThirdValue.FirstPair, Offset.ThirdValue.SecondPair, null);
        } else {
            super.paintComponent(g);
        }
    }

    public BufferedImage getButtonBackground() {
        return ButtonBackground;
    }

    public void setButtonBackground(BufferedImage buttonBackground) {
        ButtonBackground = buttonBackground;
    }

    public UAnimationSequence getAnimation() {
        return Animation;
    }

    public void setAnimation(UAnimationSequence animation) {
        Animation = animation;
    }

    public FTriplet<Integer, Integer, FTuple<Integer, Integer>> getOffset() {
        return Offset;
    }

    @Override
    public void Tick(double DeltaTime) {
        if (Animation != null) {
            Animation.Tick(DeltaTime);
        }
    }
}
