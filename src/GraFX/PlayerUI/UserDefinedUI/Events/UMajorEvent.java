/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GraFX.PlayerUI.UserDefinedUI.Events;

import Core.URPGPanel;
import CoreUtils.UDataContainer;
import CoreUtils.UMasterFunctionLibrary;
import GameBase.Core.IDynamic;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Point2D;

/**
 * Major Event Widget
 */
public class UMajorEvent extends JComponent implements IDynamic {
    private final Color[] DefaultColor     = new Color[]{new Color(0, 0, 0, 0),
                                                         new Color(255, 178, 22, 255),
                                                         new Color(0, 0, 0, 0)};
    protected     Color[] BaseColor        = new Color[]{DefaultColor[0], new Color(255, 178, 22, 0), DefaultColor[2]};
    protected     float[] Fractions        = {0.0f, 0.5f, 1.0f};
    private       String  EventText        = null;
    private       float   duration         = 5f;
    private       float   SpawnTime        = 1f;
    private       boolean AutoDestroy      = false;
    private       boolean StartUpAnimation = false;
    private       float   Time;

    public UMajorEvent(String eventText,
                       Color baseColor) {
        EventText       = eventText;
        BaseColor[1]    = baseColor;
        DefaultColor[1] = baseColor;
    }

    public UMajorEvent(String eventText) {
        EventText = eventText;
    }

    public String getEventText() {
        return EventText;
    }

    public void setEventText(String eventText) {
        EventText = eventText;
    }

    public float getDuration() {
        return duration;
    }

    public void setDuration(float duration) {
        this.duration = duration;
    }

    public boolean isAutoDestroy() {
        return AutoDestroy;
    }

    public void setAutoDestroy(boolean autoDestroy) {
        AutoDestroy = autoDestroy;
    }

    public float getSpawnTime() {
        return SpawnTime;
    }

    public void setSpawnTime(float spawnTime) {
        SpawnTime = spawnTime;
    }

    @Override
    public void Tick(double DeltaTime) {
        if (isVisible()) {
            Time += (float) DeltaTime / UDataContainer.BILLION;
            if (StartUpAnimation) {
                BaseColor        = new Color[]{new Color(0, 0, 0, 0),
                                               new Color(255, 178, 22, 0),
                                               new Color(0, 0, 0, 0)};
                StartUpAnimation = false;
            }
            if (Time < SpawnTime) {
                BaseColor[1] = new Color(UMasterFunctionLibrary.IClamp((int) (DefaultColor[1].getRed() + (30 * (((Math.sin(Math.PI * 2 * Time / 2)) * 2)))), 0, 255), UMasterFunctionLibrary.IClamp((int) (DefaultColor[1].getGreen() + (30 * (((Math.sin(Math.PI * 2 * Time / 2)) * 2)))), 0, 255), UMasterFunctionLibrary.IClamp((int) (DefaultColor[1].getBlue() + (30 * (((Math.sin(Math.PI * 2 * Time / 2)) * 2)))), 0, 255), UMasterFunctionLibrary.IClamp((int) (BaseColor[1].getAlpha() + (255 / SpawnTime) * ((float) DeltaTime / UDataContainer.BILLION)), 0, 255));
            }
            if (Time > 100000) {
                Time -= duration;
            }
            if (Time > duration && duration > 0) {
                BaseColor[1] = new Color(UMasterFunctionLibrary.IClamp((int) (DefaultColor[1].getRed() + (30 * (((Math.sin(Math.PI * 2 * Time / 2)) * 2)))), 0, 255), UMasterFunctionLibrary.IClamp((int) (DefaultColor[1].getGreen() + (30 * (((Math.sin(Math.PI * 2 * Time / 2)) * 2)))), 0, 255), UMasterFunctionLibrary.IClamp((int) (DefaultColor[1].getBlue() + (30 * (((Math.sin(Math.PI * 2 * Time / 2)) * 2)))), 0, 255), UMasterFunctionLibrary.IClamp((int) (BaseColor[1].getAlpha() - ((255 / SpawnTime) * ((float) DeltaTime / UDataContainer.BILLION))), 0, 255));

                if (BaseColor[1].getAlpha() == 0) {
                    if (AutoDestroy) {
                        if (URPGPanel.getGameUI() != null) {
                            URPGPanel.getGameUI().remove(this);
                        }
                    } else {
                        setVisible(false);
                        Time = 0;
                    }
                }
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d       = (Graphics2D) g;
        Rectangle  Rectangle = getVisibleRect();

        Point2D start = new Point2D.Float(Rectangle.x, Rectangle.y);
        Point2D end   = new Point2D.Float(Rectangle.width, Rectangle.height);

        Animate();

        LinearGradientPaint LinearPaint = new LinearGradientPaint(start, end, Fractions, BaseColor);

        g2d.setPaint(LinearPaint);
        g2d.fillRoundRect(Rectangle.x, Rectangle.y, Rectangle.width, Rectangle.height, 4, 4);

        if (EventText != null) {
            g2d.setColor(Color.white);
            g2d.setFont(getFont());

            FontMetrics metrics = g.getFontMetrics(getFont());
            int         x       = Rectangle.x + (Rectangle.width - metrics.stringWidth(EventText)) / 2;
            int         y       = Rectangle.y + ((Rectangle.height - metrics.getHeight()) / 2) + metrics.getAscent();
            g2d.drawString(EventText, x, y);
        }
    }

    private void Animate() {

        if (!(Time < SpawnTime) && !(Time > duration && duration > 0)) {
            for (int ColorIndex = 0; ColorIndex < BaseColor.length; ColorIndex++) {
                Color DefaultColor = this.DefaultColor[ColorIndex];
                BaseColor[ColorIndex] = new Color(UMasterFunctionLibrary.IClamp((int) (DefaultColor.getRed() + (15 * (((Math.sin(Math.PI * 2 * Time)) * 2)))), 0, 255), UMasterFunctionLibrary.IClamp((int) (DefaultColor.getGreen() + (15 * (((Math.sin(Math.PI * 2 * Time)) * 2)))), 0, 255), UMasterFunctionLibrary.IClamp((int) (DefaultColor.getBlue() + (15 * (((Math.sin(Math.PI * 2 * Time)) * 2)))), 0, 255), DefaultColor.getAlpha());
            }
        }
    }

    @Override
    public void setVisible(boolean aFlag) {
        super.setVisible(aFlag);
        Time             = 0;
        StartUpAnimation = aFlag;
    }
}
