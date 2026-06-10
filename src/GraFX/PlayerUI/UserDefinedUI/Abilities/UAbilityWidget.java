/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GraFX.PlayerUI.UserDefinedUI.Abilities;

import Core.URPGPanel;
import CoreSystems.AbilitySystem.Ability.Utils.IGameplayAbilityListener;
import CoreUtils.UDataContainer;
import GameBase.Core.IDynamic;
import GraFX.Animation.UAnimationSequence;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.image.BufferedImage;

/**
 * Widget to display abilities details
 */
public class UAbilityWidget extends JLabel implements IGameplayAbilityListener, IDynamic {
    private UAnimationSequence  animationSequence;
    private float               Cooldown;
    private int                 StartFrame  = 0;
    private boolean             IsPassive   = false;
    private UAbilityDescription comp;
    private float               Time;
    private float               MaxDuration = 0.5f;
    private boolean             NotEnoughResources;
    private Color               BadColor    = Color.red;

    public UAbilityWidget(String text,
                          Icon icon,
                          int horizontalAlignment) {
        super(text, icon, horizontalAlignment);
    }

    public UAbilityWidget(String text,
                          int horizontalAlignment) {
        super(text, horizontalAlignment);
    }

    public UAbilityWidget(String text) {
        super(text);
    }

    public UAbilityWidget(Icon image,
                          int horizontalAlignment) {
        super(image, horizontalAlignment);
    }

    public UAbilityWidget(Icon image) {
        super(image);
    }

    /**
     * Constructor
     *
     * @param animation          the animation sequence to play
     * @param FirstFrame         The frame to display at the start
     * @param AbilityDescription the ability description
     * @param AbilityName        the ability name
     *
     * @see UAnimationSequence
     */
    public UAbilityWidget(BufferedImage[] animation,
                          int FirstFrame,
                          String AbilityDescription,
                          String AbilityName) {
        animationSequence = new UAnimationSequence(animation);
        animationSequence.setCurrentAnimFrame(FirstFrame);
        StartFrame = FirstFrame;
        setFocusable(false);
        //        setBackground(new Color(24, 24, 61));
        setBorder(new LineBorder(new Color(0, 0, 0, 255), 2));
        setFont(UDataContainer.GameFont.deriveFont(17f));
        addMouseListener(new AbilityMouseListener());
        comp = new UAbilityDescription(AbilityDescription, AbilityName, animation);
        comp.setVisible(false);
        //            comp.setBackground(Color.black);
        URPGPanel.getGameUI().AddToViewport(comp);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        if (animationSequence != null) {
            Rectangle r = getVisibleRect();
            g.setColor(NotEnoughResources ? BadColor : IsPassive ? new Color(82, 85, 52) : new Color(52, 77, 85));
            g2d.fillRect(r.x, r.y, r.width, r.height);
            float opacity = Cooldown > 0 ? 0.5f : 1;
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));
            g2d.drawImage(animationSequence.getCurrentAnimationSequence(), r.x, r.y, (int) r.getWidth(), (int) r.getHeight(), null);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1));
            if (Cooldown > 0) {
                g2d.setColor(new Color(255, 170, 0));
                g2d.setFont(getFont());
                String TEXT = String.format("%.1fs", Cooldown);

                FontMetrics metrics = g.getFontMetrics(getFont());
                int         x       = r.x + (r.width - metrics.stringWidth(TEXT)) / 2;
                int         y       = r.y + ((r.height - metrics.getHeight()) / 2) + metrics.getAscent();
                g2d.drawString(TEXT, x, y);
            }
        }
    }

    @Override
    public void OnAbilityCooldownStarted(float Duration) {

        Cooldown = Duration;
        if (animationSequence != null) {
            animationSequence.setAnimDelay((int) ((Duration * 1000) / animationSequence.getMaxFrames()));
            animationSequence.setCurrentAnimFrame(StartFrame);
        }
    }

    @Override
    public void InsufficientResources() {
        NotEnoughResources = true;
    }

    public void SetDelay(int delay) {
        if (animationSequence != null) {
            animationSequence.setAnimDelay(delay);
            comp.getAnimationSequence().setAnimDelay(delay);
        }
    }

    public boolean isPassive() {
        return IsPassive;
    }

    public void setPassive(boolean passive) {
        IsPassive = passive;
        setEnabled(!passive);
        if (animationSequence != null) {
            animationSequence.setCurrentAnimFrame(StartFrame);
        }
    }

    @Override
    public void Tick(double DeltaTime) {
        if (NotEnoughResources) {
            Time += DeltaTime / UDataContainer.BILLION;
            if (Time > MaxDuration) {
                NotEnoughResources = false;
                Time               = 0;
            }
        }
        if (Cooldown > 0 || IsPassive && isEnabled()) if (animationSequence != null) {
            animationSequence.Tick(DeltaTime);
            if (!IsPassive) Cooldown -= (DeltaTime / UDataContainer.BILLION);
        }

        if (Cooldown < 0) {
            Cooldown = 0;
            if (animationSequence != null) animationSequence.setCurrentAnimFrame(StartFrame);
        }

        if (animationSequence != null && comp != null) {
            comp.setBounds((int) (getBounds().x - ((comp.getWidth() - getBounds().getWidth()) / 2)), getBounds().y - (comp.getTopPanel().getHeight() + comp.getAbilityDesc().getPreferredSize().height + 30), (int) (comp.getTopPanel().getWidth() * 1.2), comp.getTopPanel().getHeight() + comp.getAbilityDesc().getPreferredSize().height + 20);
        }
    }

    /**
     * internal Mouse Listener
     */
    private class AbilityMouseListener implements MouseListener {
        @Override
        public void mouseClicked(MouseEvent e) {

        }

        @Override
        public void mousePressed(MouseEvent e) {

        }

        @Override
        public void mouseReleased(MouseEvent e) {

        }

        @Override
        public void mouseEntered(MouseEvent e) {

            comp.setVisible(true);
        }

        @Override
        public void mouseExited(MouseEvent e) {

            comp.setVisible(false);
        }
    }
}
