/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GraFX.PlayerUI.UserDefinedUI;

import CoreUtils.UDataContainer;
import GameBase.Core.IDynamic;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Point2D;

/**
 * Custom in game progress bar
 */
public abstract class UProgressBar extends JProgressBar implements IDynamic {
    /**
     * The base color RGB values
     */
    private final int[]   BaseColors                = new int[]{83, 141, 192};
    /**
     * The different gradiant points
     * <p>
     * Default -> 0% -> 50% -> 100% AKA 3 colors
     */
    protected     float[] Fractions                 = {0.0f, 0.5f, 1.0f};
    /**
     * Text to display along side the progress when the progress is critically low
     */
    protected     String  CriticallyLowQuantityText = "";
    /**
     * Text to display along side the progress when the progress is low
     */
    protected     String  LowQuantityText           = "";
    /**
     * Define the critical percentage
     */
    protected     double  CriticalLowPercentage     = 0.2;
    /**
     * Define the low percentage
     */
    protected     double  LowPercentage             = 0.3;
    /**
     * The time elapsed
     */
    protected     float   Time                      = 0;
    /**
     * colors for healthy  player
     */
    protected     Color[] BaseColor                 = new Color[]{new Color(0, BaseColors[0], 0),
                                                                  new Color(0, BaseColors[1], 0),
                                                                  new Color(0, BaseColors[2], 0)};
    /**
     * Colors for wounded player
     */
    protected     Color[] LowLifeColor              = new Color[]{new Color(BaseColors[0], 0, 0),
                                                                  new Color(BaseColors[1], 0, 0),
                                                                  new Color(BaseColors[2], 0, 0)};
    private       float   Regeneration              = 0f;
    /**
     * The color of the text displayed on the progress bar
     */
    private       Color   DefaultTextColor          = new Color(255, 169, 0);

    public UProgressBar() {
        OverrideProperties();
    }

    /**
     * Allow children to override properties here
     */
    protected abstract void OverrideProperties();

    public UProgressBar(int orient) {
        super(orient);
        OverrideProperties();
    }

    public UProgressBar(int min,
                        int max) {
        super(min, max);
        OverrideProperties();
    }

    public UProgressBar(int orient,
                        int min,
                        int max) {
        super(orient, min, max);
        OverrideProperties();
    }

    public UProgressBar(BoundedRangeModel newModel) {
        super(newModel);
        OverrideProperties();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d       = (Graphics2D) g;
        Rectangle  Rectangle = getVisibleRect();
        Point2D    start     = new Point2D.Float(Rectangle.x, Rectangle.y);
        Point2D    end       = new Point2D.Float(Rectangle.width, Rectangle.height);

        double percentage = (double) getValue() / (double) getMaximum();

        LinearGradientPaint linearProgressBarGradient = new LinearGradientPaint(start, end, Fractions, percentage < CriticalLowPercentage
                                                                                                       ? LowLifeColor
                                                                                                       : BaseColor);

        g2d.setColor(Color.black);
        g2d.fillRect(Rectangle.x, Rectangle.y, Rectangle.width, Rectangle.height);

        g2d.setPaint(linearProgressBarGradient);
        g2d.fillRoundRect(Rectangle.x, Rectangle.y, (int) (Rectangle.width * percentage), Rectangle.height, 4, 4);

        if (isStringPainted()) {
            setString(String.format("%d/%d      (+%.1f)", getValue(), getMaximum(), Regeneration));
            g2d.setColor(DefaultTextColor);
            g2d.setFont(getFont());
            String TEXT = (percentage < CriticalLowPercentage
                           ? CriticallyLowQuantityText + getString()
                           : percentage < LowPercentage ? LowQuantityText + getString() : getString());

            PerformAnimation(percentage);

            FontMetrics metrics = g.getFontMetrics(getFont());
            int         x       = Rectangle.x + (Rectangle.width - metrics.stringWidth(TEXT)) / 2;
            int         y       = Rectangle.y + ((Rectangle.height - metrics.getHeight()) / 2) + metrics.getAscent();
            g2d.drawString(TEXT, x, y);
        }
    }

    /**
     * Recalculate all the new colors to give a glowing effect
     * Can be overridden by children for custom animations
     *
     * @param percentage the bar percentage
     */
    protected void PerformAnimation(double percentage) {
        if (percentage < CriticalLowPercentage) {
            for (int ColorIndex = 0; ColorIndex < LowLifeColor.length; ColorIndex++) {
                LowLifeColor[ColorIndex] = new Color((int) (BaseColors[ColorIndex] + 20 * (((Math.sin(Math.PI * 2 * Time)) * 2))), 0, 0);
            }
        } else if (percentage < LowPercentage) {
            for (int ColorIndex = 0; ColorIndex < BaseColor.length; ColorIndex++) {
                BaseColor[ColorIndex] = new Color(0, (int) (BaseColors[ColorIndex] + 20 * (((Math.sin(Math.PI * 2 * Time / 3)) * 2))), 0);
            }
        } else {
            for (int ColorIndex = 0; ColorIndex < BaseColor.length; ColorIndex++) {
                BaseColor[ColorIndex] = new Color(0, (int) (BaseColors[ColorIndex] + 15 * (((Math.sin(Math.PI * 2 * Time / 5)) * 2))), 0);
            }
        }
    }

    public void setRegeneration(float regeneration) {
        Regeneration = regeneration;
    }

    public void setDefaultTextColor(Color defaultTextColor) {
        DefaultTextColor = defaultTextColor;
    }

    @Override
    public void Tick(double DeltaTime) {
        Time += (float) DeltaTime / UDataContainer.BILLION;
        if (Time > 100) {
            Time -= 100;
        }
    }
}
