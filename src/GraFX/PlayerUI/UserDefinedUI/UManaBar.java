/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GraFX.PlayerUI.UserDefinedUI;

import CoreUtils.UMasterFunctionLibrary;

import javax.swing.*;
import java.awt.*;

/**
 * In Game Mana Bar
 */
public class UManaBar extends UProgressBar {
    protected Color[] DefaultBaseColor;
    protected Color[] DefaultLowManaColor;

    public UManaBar() {
        super();
    }

    public UManaBar(int orient) {
        super(orient);
    }

    public UManaBar(int min,
                    int max) {
        super(min, max);
    }

    public UManaBar(int orient,
                    int min,
                    int max) {
        super(orient, min, max);
    }

    public UManaBar(BoundedRangeModel newModel) {
        super(newModel);
    }

    @Override
    protected void OverrideProperties() {
        DefaultBaseColor    = new Color[]{new Color(0, 174, 255), new Color(180, 0, 230),};
        DefaultLowManaColor = new Color[]{new Color(0, 40, 255), new Color(104, 0, 253),};
        setDefaultTextColor(new Color(255, 255, 255));
        Fractions    = new float[]{0.0f, 1.0f};
        LowLifeColor = new Color[]{LowLifeColor[0], LowLifeColor[1]};
        BaseColor    = new Color[]{DefaultBaseColor[0], DefaultBaseColor[1]};
    }

    @Override
    protected void PerformAnimation(double percentage) {
        if (percentage < CriticalLowPercentage) {
            for (int ColorIndex = 0; ColorIndex < LowLifeColor.length; ColorIndex++) {
                Color DefaultColor = DefaultLowManaColor[ColorIndex];
                LowLifeColor[ColorIndex] = new Color(UMasterFunctionLibrary.IClamp((int) (DefaultColor.getRed() + (20 * (((Math.sin(Math.PI * 2 * Time)) * 2)))), 0, 255), UMasterFunctionLibrary.IClamp((int) (DefaultColor.getGreen() + (20 * (((Math.sin(Math.PI * 2 * Time)) * 2)))), 0, 255), UMasterFunctionLibrary.IClamp((int) (DefaultColor.getBlue() + (20 * (((Math.sin(Math.PI * 2 * Time)) * 2)))), 0, 255));
            }
        } else if (percentage < LowPercentage) {
            for (int ColorIndex = 0; ColorIndex < BaseColor.length; ColorIndex++) {
                Color DefaultColor = DefaultBaseColor[ColorIndex];
                BaseColor[ColorIndex] = new Color(UMasterFunctionLibrary.IClamp((int) (DefaultColor.getRed() + (20 * (((Math.sin(Math.PI * 2 * Time / 2)) * 2)))), 0, 255), UMasterFunctionLibrary.IClamp((int) (DefaultColor.getGreen() + (20 * (((Math.sin(Math.PI * 2 * Time / 2)) * 2)))), 0, 255), UMasterFunctionLibrary.IClamp((int) (DefaultColor.getBlue() + (20 * (((Math.sin(Math.PI * 2 * Time / 2)) * 2)))), 0, 255));
            }
        } else {
            for (int ColorIndex = 0; ColorIndex < BaseColor.length; ColorIndex++) {
                Color DefaultColor = DefaultBaseColor[ColorIndex];
                BaseColor[ColorIndex] = new Color(UMasterFunctionLibrary.IClamp((int) (DefaultColor.getRed() + (20 * (((Math.sin(Math.PI * 2 * Time / 5)) * 2)))), 0, 255), UMasterFunctionLibrary.IClamp((int) (DefaultColor.getGreen() + (20 * (((Math.sin(Math.PI * 2 * Time / 5)) * 2)))), 0, 255), UMasterFunctionLibrary.IClamp((int) (DefaultColor.getBlue() + (20 * (((Math.sin(Math.PI * 2 * Time / 5)) * 2)))), 0, 255));
            }
        }
    }
}
