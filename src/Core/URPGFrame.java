/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Core;

import CoreSystems.SaveSystem.UDataSaver;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.io.IOException;
import java.util.Objects;

/**
 * The main game frame
 */
public class URPGFrame extends JFrame {
    /**
     * Constructor
     */
    public URPGFrame() {
        setTitle("Midnight Knights");

        try {
            setIconImage(ImageIO.read(Objects.requireNonNull(getClass().getClassLoader().getResource("rpg_icon.png"))));
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setContentPane(new URPGPanel(1400, 800));
        setVisible(true);
        pack();
        addWindowListener(new WindowListener() {
            @Override
            public void windowOpened(WindowEvent e) {

            }

            @Override
            public void windowClosing(WindowEvent e) {
                System.out.println("Saving game before quitting");
                UDataSaver.getDataSaver().FinalSave();
            }

            @Override
            public void windowClosed(WindowEvent e) {

            }

            @Override
            public void windowIconified(WindowEvent e) {

            }

            @Override
            public void windowDeiconified(WindowEvent e) {

            }

            @Override
            public void windowActivated(WindowEvent e) {

            }

            @Override
            public void windowDeactivated(WindowEvent e) {

            }
        });

        //center the window on the screen
        setLocationRelativeTo(null);
    }
}
