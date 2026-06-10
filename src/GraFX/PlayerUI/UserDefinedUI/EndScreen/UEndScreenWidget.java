/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GraFX.PlayerUI.UserDefinedUI.EndScreen;

import Core.URPGPanel;
import GameBase.Core.IDynamic;
import GraFX.Animation.UAnimationSequence;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Widget to display the end game screen
 * <p>
 * contains various info such as the success state and the rewards obtained during the mission
 */
public class UEndScreenWidget extends JPanel implements IDynamic {
    protected final JLabel             PlayerClass = new JLabel();
    protected final JLabel             TextLabel   = new JLabel("Level Complete");
    private final   UAnimationSequence AnimationSequence;
    private final   JTextPane          Description = new JTextPane();
    private final   JScrollPane        ScrollPane;

    /**
     * Create the panel.
     */
    public UEndScreenWidget(BufferedImage[] sequence) {
        AnimationSequence = new UAnimationSequence(sequence);

        //        Description.setText("description\ndesc2\ndec3");
        Description.setEditable(false);
        Description.setFocusable(false);
        Description.setOpaque(false);
        Description.setForeground(Color.white);
        Description.setBackground(new Color(0, 0, 0, 0));

        ScrollPane = new JScrollPane(Description);
        ScrollPane.getViewport().setOpaque(false);
        ScrollPane.setOpaque(false);
        ScrollPane.setBorder(null);
        ScrollPane.setFocusable(false);

        setFocusable(false);
        setOpaque(false);
        setBackground(new Color(0, 0, 0, 0));

        setBounds(0, 0, URPGPanel.WIDTH, URPGPanel.HEIGHT);
        setLayout(new MigLayout("fill", String.format("[%.2f][%.2f]", URPGPanel.WIDTH * 0.3f, URPGPanel.WIDTH * 1f), String.format("[%d.00][%d.00]", URPGPanel.HEIGHT / 2, URPGPanel.HEIGHT)));

        add(PlayerClass, "cell 0 0 1 2,alignx center,aligny center");
        add(TextLabel, "cell 1 0,alignx center,aligny center");
        add(ScrollPane, "cell 1 1,grow");
    }

    public JLabel getPlayerClass() {
        return PlayerClass;
    }

    public JLabel getTextLabel() {
        return TextLabel;
    }

    public JTextPane getDescription() {
        return Description;
    }

    @Override
    public void Tick(double DeltaTime) {
        if (AnimationSequence != null) {
            BufferedImage currentAnimationSequence = AnimationSequence.getCurrentAnimationSequence();
            PlayerClass.setIcon(new ImageIcon(Resize(currentAnimationSequence, (int) (URPGPanel.WIDTH / 2.2f), (int) (URPGPanel.HEIGHT / 2.2f))));
            AnimationSequence.Tick(DeltaTime);
        }
    }

    public Image Resize(BufferedImage src,
                        int w,
                        int h) {
        int original_width  = src.getWidth();
        int original_height = src.getHeight();
        int new_width       = original_width;
        int new_height      = original_height;

        if (original_width != w) {
            new_width  = w;
            new_height = (new_width * original_height) / original_width;
        }

        if (new_height != h) {
            new_height = h;
            new_width  = (new_height * original_width) / original_height;
        }

        BufferedImage resizedImg = new BufferedImage(new_width, new_height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D    g2         = resizedImg.createGraphics();
        g2.drawImage(src, 0, 0, new_width, new_height, null);
        g2.dispose();
        return resizedImg;
    }
}
