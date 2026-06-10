/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GraFX.PlayerUI.UserDefinedUI;

import javax.swing.*;
import java.awt.*;

/**
 * In game Health bar
 */
public class UHealthBar extends UProgressBar {
    public UHealthBar() {
        super();
    }

    public UHealthBar(int orient) {
        super(orient);
    }

    public UHealthBar(int min,
                      int max) {
        super(min, max);
    }

    public UHealthBar(int orient,
                      int min,
                      int max) {
        super(orient, min, max);
    }

    public UHealthBar(BoundedRangeModel newModel) {
        super(newModel);
    }

    @Override
    protected void OverrideProperties() {
        CriticallyLowQuantityText = "CRITICALLY WOUNDED! - \t";
        LowQuantityText           = "LOW! - \t";
    }

    /**
     * Recalculate all the new colors to give a glowing effect
     * Can be overridden by children for custom animations
     *
     * @param percentage the bar percentage
     */
    @Override
    protected void PerformAnimation(double percentage) {
        if (percentage < CriticalLowPercentage) {
            for (int ColorIndex = 0; ColorIndex < LowLifeColor.length; ColorIndex++) {
                LowLifeColor[ColorIndex] = new Color((int) (100 + 20 * (((Math.sin(Math.PI * 2 * Time)) * 2))), 0, 0);
            }
        } else if (percentage < LowPercentage) {
            for (int ColorIndex = 0; ColorIndex < BaseColor.length; ColorIndex++) {
                BaseColor[ColorIndex] = new Color(0, (int) (100 + 20 * (((Math.sin(Math.PI * 2 * Time / 3)) * 2))), 0);
            }
        } else {
            for (int ColorIndex = 0; ColorIndex < BaseColor.length; ColorIndex++) {
                BaseColor[ColorIndex] = new Color(0, (int) (100 + 15 * (((Math.sin(Math.PI * 2 * Time / 5)) * 2))), 0);
            }
        }
    }
}
