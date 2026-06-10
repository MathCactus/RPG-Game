/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GraFX.PlayerUI.UserDefinedUI.DataContainer;

import CoreUtils.UDataContainer;
import CoreUtils.UMasterFunctionLibrary;
import GameBase.Core.GameModes.UDataRepository;
import GameBase.Core.IDynamic;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Point2D;

/**
 * component used to display the player's level
 */
public class UASCValueDisplay extends JLabel implements IDynamic {
    private final Color[] DefaultColor       = new Color[]{new Color(0, 0, 0, 0),
                                                           new Color(0, 125, 125, 255),
                                                           new Color(0, 0, 0, 0)};
    protected     Color[] BaseColor          = new Color[]{DefaultColor[0],
                                                           new Color(255, 178, 22, 255),
                                                           DefaultColor[2]};
    protected     float[] Fractions          = {0.0f, 0.5f, 1.0f};
    private       int     Level              = 0;
    private       String  AttributeToCapture = null;
    private       Color   TextColor          = new Color(0, 0, 0);
    private       float   Time;

    public UASCValueDisplay(String text,
                            Icon icon,
                            int horizontalAlignment) {
        super(text, icon, horizontalAlignment);
    }

    public UASCValueDisplay(String text,
                            int horizontalAlignment) {
        super(text, horizontalAlignment);
    }

    public UASCValueDisplay(String text) {
        super(text);
    }

    public UASCValueDisplay(Icon image,
                            int horizontalAlignment) {
        super(image, horizontalAlignment);
    }

    public UASCValueDisplay(Icon image) {
        super(image);
    }

    public UASCValueDisplay() {
    }

    public String getAttributeToCapture() {
        return AttributeToCapture;
    }

    public void setAttributeToCapture(String attributeToCapture) {
        AttributeToCapture = attributeToCapture;
    }

    public Color getTextColor() {
        return TextColor;
    }

    public void setTextColor(Color textColor) {
        TextColor = textColor;
    }

    public void setDefaultColor(Color defaultColor) {
        BaseColor[1]    = defaultColor;
        DefaultColor[1] = defaultColor;
    }

    @Override
    public void Tick(double DeltaTime) {
        Time += (float) DeltaTime / UDataContainer.BILLION;
        Level = UDataRepository.getGameData() == null
                ? 0
                : (int) (UDataRepository.getGameData().getPlayerASC() == null
                         ? 0
                         : UDataRepository.getGameData().getPlayerASC().GetAttributeValue(AttributeToCapture));
    }

    @Override
    protected void paintComponent(Graphics g) {
        String     Text      = getText() + Level;
        Graphics2D g2d       = (Graphics2D) g;
        Rectangle  Rectangle = getVisibleRect();

        Point2D start = new Point2D.Float(Rectangle.x, Rectangle.y);
        Point2D end   = new Point2D.Float(Rectangle.width, Rectangle.height);

        LinearGradientPaint LinearPaint = new LinearGradientPaint(start, end, Fractions, BaseColor);

        g2d.setPaint(LinearPaint);
        g2d.fillRoundRect(Rectangle.x, Rectangle.y, Rectangle.width, Rectangle.height, 0, 0);

        Animate();

        g2d.setColor(Color.white);
        g2d.setFont(getFont());

        FontMetrics metrics = g.getFontMetrics(getFont());
        int         x       = Rectangle.x + (Rectangle.width - metrics.stringWidth(Text)) / 2;
        int         y       = Rectangle.y + ((Rectangle.height - metrics.getHeight()) / 2) + metrics.getAscent();
        g2d.drawString(Text, x, y);
    }

    private void Animate() {

        for (int ColorIndex = 0; ColorIndex < BaseColor.length; ColorIndex++) {
            Color DefaultColor = this.DefaultColor[ColorIndex];
            BaseColor[ColorIndex] = new Color(UMasterFunctionLibrary.IClamp((int) (DefaultColor.getRed() + (10 * (((Math.sin(Math.PI * 2 * Time)) * 2)))), 0, 255), UMasterFunctionLibrary.IClamp((int) (DefaultColor.getGreen() + (10 * (((Math.sin(Math.PI * 2 * Time)) * 2)))), 0, 255), UMasterFunctionLibrary.IClamp((int) (DefaultColor.getBlue() + (10 * (((Math.sin(Math.PI * 2 * Time)) * 2)))), 0, 255), DefaultColor.getAlpha());
        }
    }
}
