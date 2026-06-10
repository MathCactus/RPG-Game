/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GraFX.PlayerUI.UserDefinedUI;

import InputHandler.InputMouseHandler;

import javax.swing.*;
import java.awt.event.MouseEvent;

/**
 * Custom game button that allows to update custom cursor position
 */
public abstract class UButton extends JButton {
    public UButton() {
    }

    public UButton(Icon icon) {
        super(icon);
    }

    public UButton(String text) {
        super(text);
    }

    public UButton(Action a) {
        super(a);
    }

    public UButton(String text,
                   Icon icon) {
        super(text, icon);
    }

    @Override
    protected void processMouseMotionEvent(MouseEvent e) {
        super.processMouseMotionEvent(e);
        InputMouseHandler.x = getBounds().x + e.getX();
        InputMouseHandler.y = getBounds().y + e.getY();
    }
}
