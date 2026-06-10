/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GraFX.PlayerUI.UserDefinedUI.Buttons;

import CoreUtils.UDataContainer;

import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;

/**
 * Custom game button with a gold and dark theme style
 */
public class UModernButton extends JButton {
    {

        setFont(UDataContainer.GameFont.deriveFont(14f));
        setUI(new BasicButtonUI() {
            @Override
            protected void paintButtonPressed(Graphics g,
                                              AbstractButton b) {
                if (b.isContentAreaFilled()) {
                    Dimension size = b.getSize();
                    g.setColor(new Color(50, 50, 50));
                    g.fillRect(0, 0, size.width, size.height);
                }
            }
        });
        int BorderThickness = 1;
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(255, 162, 0), BorderThickness), BorderFactory.createEmptyBorder(getBorder().getBorderInsets(this).top - BorderThickness, getBorder().getBorderInsets(this).left - BorderThickness, getBorder().getBorderInsets(this).bottom - BorderThickness, getBorder().getBorderInsets(this).right - BorderThickness)));
        setBackground(Color.black);
        setForeground(new Color(255, 162, 0));
    }

    public UModernButton() {
    }

    public UModernButton(Icon icon) {
        super(icon);
    }

    public UModernButton(String text) {
        super(text);
    }

    public UModernButton(Action a) {
        super(a);
    }

    public UModernButton(String text,
                         Icon icon) {
        super(text, icon);
    }
}
