/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GraFX.PlayerUI.UserDefinedUI.Abilities;

import CoreUtils.UDataContainer;
import GameBase.Core.IDynamic;
import GraFX.Animation.UAnimationSequence;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Ability description widget
 */
public class UAbilityDescription extends JPanel implements IDynamic {
    protected final JPanel             TopPanel           = new JPanel() {
        @Override
        protected void paintComponent(Graphics g) {

        }
    };
    protected final JLabel             AbilityNameAndIcon = new JLabel() {
        {
            setFont(UDataContainer.GameFont);
        }
    };
    protected final JTextPane          AbilityDesc        = new JTextPane();
    private final   UAnimationSequence animationSequence;

    /**
     * Constructor
     *
     * @param description       the ability description
     * @param abilityName       the ability name
     * @param animationSequence the ability animation sequence
     */
    public UAbilityDescription(String description,
                               String abilityName,
                               BufferedImage[] animationSequence) {
        this.animationSequence = new UAnimationSequence(animationSequence);
        AbilityNameAndIcon.setText(abilityName);
        AbilityNameAndIcon.setForeground(new Color(255, 170, 0));
        AbilityNameAndIcon.setBackground(new Color(0, 0, 0, 0));

        AbilityDesc.setText(description);
        AbilityDesc.setForeground(Color.white);
        AbilityDesc.setBackground(new Color(0, 0, 0, 0));
        //        AbilityDesc.setAutoscrolls(true);

        setLayout(new MigLayout("", "[505.00]", "[51.00][403.00]"));
        setBackground(new Color(3, 46, 64));
        add(TopPanel, "cell 0 0,alignx center,aligny center");

        TopPanel.add(AbilityNameAndIcon);
        TopPanel.setOpaque(false);
        //        TopPanel.setBackground(new Color(0,0,0,0));

        add(AbilityDesc, "cell 0 1");
    }

    public JLabel getAbilityNameAndIcon() {
        return AbilityNameAndIcon;
    }

    public JPanel getTopPanel() {
        return TopPanel;
    }

    public JTextPane getAbilityDesc() {
        return AbilityDesc;
    }

    @Override
    public void Tick(double DeltaTime) {
        if (animationSequence != null) {
            animationSequence.Tick(DeltaTime);
            BufferedImage currentAnimationSequence = animationSequence.getCurrentAnimationSequence();
            AbilityNameAndIcon.setIcon(new ImageIcon(Resize(currentAnimationSequence, 100, 100)));
        }
    }

    public Image Resize(BufferedImage src,
                        int w,
                        int h) {
        int original_width  = src.getWidth();
        int original_height = src.getHeight();
        int new_width       = original_width;
        int new_height      = original_height;

        if (original_width > w) {
            new_width  = w;
            new_height = (new_width * original_height) / original_width;
        }

        if (new_height > h) {
            new_height = h;
            new_width  = (new_height * original_width) / original_height;
        }

        BufferedImage resizedImg = new BufferedImage(new_width, new_height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D    g2         = resizedImg.createGraphics();
        g2.drawImage(src, 0, 0, new_width, new_height, null);
        g2.dispose();
        return resizedImg;
    }

    public UAnimationSequence getAnimationSequence() {
        return animationSequence;
    }
}
