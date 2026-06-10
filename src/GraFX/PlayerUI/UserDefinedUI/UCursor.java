/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GraFX.PlayerUI.UserDefinedUI;

import GameBase.Core.IDynamic;
import GraFX.Animation.UAnimationSequence;
import GraFX.USpriteSheet;
import InputHandler.InputMouseHandler;

import javax.swing.*;
import java.awt.*;

/**
 * Custom in game mouse cursor
 */
public class UCursor extends JComponent implements IDynamic {
    private final UAnimationSequence CursorAnimation = new UAnimationSequence();
    protected     USpriteSheet       CursorImage;

    public UCursor(USpriteSheet cursorImage,
                   Point cursorHotSpot) {
        OverrideProperties();
        CursorImage = cursorImage;
        PostConstruct();
    }

    protected void OverrideProperties() {
        setOpaque(false);
        //        setText(null);
        //        setBounds(32, 32, 0, 0);
    }

    protected void PostConstruct() {
        CursorAnimation.setAnimDelay(150);
        CursorAnimation.setMaxFrames(CursorImage.GetSpriteSequence(0).length);
        CursorAnimation.setAnimationSequence(CursorImage.GetSpriteSequence(0), 0);
        setPreferredSize(new Dimension(64, 64));
    }

    public UCursor(USpriteSheet cursorImage) {
        OverrideProperties();
        CursorImage = cursorImage;
        PostConstruct();
    }

    @Override
    public void Tick(double DeltaTime) {
        CursorAnimation.Tick(DeltaTime);
        setBounds(getWidth(), getHeight(), InputMouseHandler.x - 28, InputMouseHandler.y - 30);
    }

    public void setCursorHotSpot(Point cursorHotSpot) {
    }

    @Override
    public void paintComponent(Graphics g) {

        Graphics2D g2d = (Graphics2D) g;

        g2d.drawImage(CursorAnimation.getCurrentAnimationSequence(), 0, 0, 64, 64, null);
        //        Image         tmp  = CursorAnimation.getCurrentAnimationSequence().getScaledInstance(500, 500, Image.SCALE_SMOOTH);
        //        BufferedImage dimg = new BufferedImage(500, 500, BufferedImage.TYPE_INT_ARGB);
        //
        //        Graphics2D g2d = dimg.createGraphics();
        //        g2d.drawImage(tmp, 0, 0, null);
        //        g2d.scale(64,64);
        //        g2d.dispose();

        //        URPGPanel.getGameUI().setCursor((getToolkit().createCustomCursor(dimg, new Point(14,15), "Invisible")));
    }
}
