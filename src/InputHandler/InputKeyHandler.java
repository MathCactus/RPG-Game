package InputHandler;

import Core.URPGPanel;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/**
 * Key handler
 */
public class InputKeyHandler implements KeyListener {
    private final key goUp               = new key();
    private final key goLeft             = new key();
    private final key goDown             = new key();
    private final key goRight            = new key();
    private final key abil1              = new key();
    private final key abil2              = new key();
    private final key abil3              = new key();
    private final key invent             = new key();
    private final key interact           = new key();
    private final key EscapeKey          = new key();
    private final key GodMode            = new key();
    private       int LastKeyCodePressed = -1;

    public InputKeyHandler(URPGPanel GameInstance) {
        GameInstance.addKeyListener(this);
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
        LastKeyCodePressed = e.getKeyCode();
        int key = LastKeyCodePressed;

        if (key == (KeyEvent.VK_Z)) { //go up
            goUp.setPressed(true);
            goUp.setKeyCode(KeyEvent.VK_Z);
        } else if (key == KeyEvent.VK_Q) { //go left
            goLeft.setPressed(true);
            goLeft.setKeyCode(KeyEvent.VK_Q);
        } else if (key == KeyEvent.VK_S) { //go down
            goDown.setPressed(true);
            goDown.setKeyCode(KeyEvent.VK_S);
        } else if (key == KeyEvent.VK_D) { //go right
            goRight.setPressed(true);
            goRight.setKeyCode(KeyEvent.VK_D);
        } else if (key == KeyEvent.VK_A) { // ability 1
            abil1.setPressed(true);
            abil1.setKeyCode(KeyEvent.VK_A);
        } else if (key == KeyEvent.VK_SHIFT) { // ability 2
            abil2.setPressed(true);
            abil2.setKeyCode(KeyEvent.VK_SHIFT);
        } else if (key == KeyEvent.VK_E) { // ability 3
            abil3.setPressed(true);
            abil3.setKeyCode(KeyEvent.VK_E);
        } else if (key == KeyEvent.VK_I) { //Inventory
            invent.setPressed(true);
            invent.setKeyCode(KeyEvent.VK_I);
        } else if (key == KeyEvent.VK_R) { //Interaction
            interact.setPressed(true);
            interact.setKeyCode(KeyEvent.VK_R);
        } else if (key == KeyEvent.VK_ESCAPE) {
            EscapeKey.setPressed(true);
            EscapeKey.setKeyCode(KeyEvent.VK_ESCAPE);
        } else if (key == KeyEvent.VK_O) {
            GodMode.setPressed(true);
            GodMode.setKeyCode(KeyEvent.VK_ESCAPE);
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == (KeyEvent.VK_Z)) { //go up
            goUp.setPressed(false);
        } else if (key == KeyEvent.VK_Q) { //go left
            goLeft.setPressed(false);
        } else if (key == KeyEvent.VK_S) { //go down
            goDown.setPressed(false);
        } else if (key == KeyEvent.VK_D) { //go right
            goRight.setPressed(false);
        } else if (key == KeyEvent.VK_A) { // ability 1
            abil1.setPressed(false);
        } else if (key == KeyEvent.VK_SHIFT) { // ability 2
            abil2.setPressed(false);
        } else if (key == KeyEvent.VK_E) { // ability 3
            abil3.setPressed(false);
        } else if (key == KeyEvent.VK_I) { //Inventory
            invent.setPressed(false);
        } else if (key == KeyEvent.VK_R) { //Interaction
            interact.setPressed(false);
        } else if (key == KeyEvent.VK_ESCAPE) {
            EscapeKey.setPressed(false);
        } else if (key == KeyEvent.VK_O) {
            GodMode.setPressed(false);
        }
    }

    public int getLastKeyCode() {
        return LastKeyCodePressed;
    }

    public InputHandler.InputKeyHandler.key getGoUp() {
        return goUp;
    }

    public InputHandler.InputKeyHandler.key getGoLeft() {
        return goLeft;
    }

    public InputHandler.InputKeyHandler.key getGoDown() {
        return goDown;
    }

    public InputHandler.InputKeyHandler.key getGoRight() {
        return goRight;
    }

    public InputHandler.InputKeyHandler.key getAbil1() {
        return abil1;
    }

    public InputHandler.InputKeyHandler.key getAbil2() {
        return abil2;
    }

    public InputHandler.InputKeyHandler.key getAbil3() {
        return abil3;
    }

    public InputHandler.InputKeyHandler.key getInvent() {
        return invent;
    }

    public InputHandler.InputKeyHandler.key getInteract() {
        return interact;
    }

    public key getGodMode() {
        return GodMode;
    }

    public key getEscapeKey() {
        return EscapeKey;
    }

    public int getLastKeyCodePressed() {
        return LastKeyCodePressed;
    }

    public void ResetClick() {
        goUp.setClicked(false);
        goLeft.setClicked(false);
        goDown.setClicked(false);
        goRight.setClicked(false);
        abil1.setClicked(false);
        abil2.setClicked(false);
        abil3.setClicked(false);
        invent.setClicked(false);
        interact.setClicked(false);
        EscapeKey.setClicked(false);
        GodMode.setClicked(false);
    }

    /**
     * Custom key class
     * <p>
     * Implements clicked event
     */
    public static class key {
        private boolean pressed     = false;
        private int     KeyCode     = -999;
        private boolean clicked     = false;
        private int     accumulator = 0;

        public key() {
        }

        public int getKeyCode() {
            return KeyCode;
        }

        public void setKeyCode(int keyCode) {
            KeyCode = keyCode;
        }

        public boolean isPressed() {
            return pressed;
        }

        private void setPressed(boolean pressed) {
            this.pressed = pressed;
            if (pressed) {
                if (clicked) clicked = false;
                else if (accumulator == 0) clicked = true;
                accumulator++;
                accumulator = (accumulator % 1000) + 1;
            } else {
                clicked     = false;
                accumulator = 0;
            }
            //            System.out.println(clicked);
        }

        public boolean isClicked() {
            return clicked;
        }

        public void setClicked(boolean clicked) {
            this.clicked = clicked;
        }
    }
}