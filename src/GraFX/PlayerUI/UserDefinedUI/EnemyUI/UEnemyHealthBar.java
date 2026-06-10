/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GraFX.PlayerUI.UserDefinedUI.EnemyUI;

import GraFX.PlayerUI.UserDefinedUI.UManaBar;

import javax.swing.*;
import java.awt.*;

/**
 * Enemy Health bar widget
 *
 * @since 10.0
 * @deprecated Unoptimized way of displaying enemy HP abr
 */
public class UEnemyHealthBar extends UManaBar {
    public UEnemyHealthBar() {
    }

    public UEnemyHealthBar(int orient) {
        super(orient);
    }

    public UEnemyHealthBar(int min,
                           int max) {
        super(min, max);
    }

    public UEnemyHealthBar(int orient,
                           int min,
                           int max) {
        super(orient, min, max);
    }

    public UEnemyHealthBar(BoundedRangeModel newModel) {
        super(newModel);
    }

    @Override
    protected void OverrideProperties() {
        DefaultBaseColor    = new Color[]{new Color(255, 119, 0), new Color(230, 73, 0),};
        DefaultLowManaColor = new Color[]{new Color(255, 0, 0), new Color(61, 0, 0),};
        Fractions           = new float[]{0.0f, 1.0f};
        LowLifeColor        = new Color[]{LowLifeColor[0], LowLifeColor[1]};
        BaseColor           = new Color[]{DefaultBaseColor[0], DefaultBaseColor[1]};
    }

    //    @Override
    //    protected void paintComponent(Graphics g) {
    //        Graphics2D g2d       = (Graphics2D) g;
    //        Rectangle  Rectangle = getVisibleRect();
    //
    //        double percentage = (double) getValue() / (double) getMaximum();
    //
    //        g2d.fillRoundRect(Rectangle.x, Rectangle.y, (int) (Rectangle.width * percentage), Rectangle.height, 4, 4);
    //    }
}
