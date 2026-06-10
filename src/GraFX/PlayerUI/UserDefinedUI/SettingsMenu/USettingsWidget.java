/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GraFX.PlayerUI.UserDefinedUI.SettingsMenu;

import Core.RPGCore;
import Core.URPGFrame;
import Core.URPGPanel;
import CoreSystems.SaveSystem.UDataSaver;
import CoreUtils.UDataContainer;
import CoreUtils.UMasterFunctionLibrary;
import GameBase.Core.IDynamic;
import GraFX.Animation.UAnimationSequence;
import GraFX.PlayerUI.UserDefinedUI.Buttons.UModernButton;
import GraFX.USpriteSheet;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;

/**
 * Widget that represents our Settings menu
 */
public class USettingsWidget implements IDynamic {
    /**
     * Animation to play
     */
    private final UAnimationSequence SwordAnimation     = new UAnimationSequence(new USpriteSheet("/Heroes/Tank/BaseAttackSprite.png", 84, 140, true).GetSpriteSequence(0));
    private final UAnimationSequence OpenChestAnimation = new UAnimationSequence(new USpriteSheet("/Heroes/Misc/OpenChest.png", 89, 76, true).GetSpriteSequence(0));
    private final USpriteSheet       uSpriteSheet       = new USpriteSheet("/Heroes/Misc/Chest.png", 36, 42, true);
    private final UAnimationSequence ChestAnimation     = new UAnimationSequence(uSpriteSheet.GetSpriteSequence(0));
    private final JPanel             WidgetBounds       = new JPanel() {
        //        private final UAnimationSequence AnonymousAnim = SwordAnimation;

        {
            setFocusable(false);
            setBounds(URPGPanel.getGameUI().getBounds());
            //            setBackground(new Color(3, 46, 64));
            setBackground(new Color(40, 40, 40));
            setBorder(new LineBorder(new Color(255, 162, 0), 2));
            setLayout(null);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            BufferedImage SwordFrame       = SwordAnimation.getCurrentAnimationSequence();
            Image         SwordFrameScaled = SwordFrame.getScaledInstance(SwordFrame.getWidth() * 5, SwordFrame.getHeight() * 5, BufferedImage.SCALE_SMOOTH);
            g.drawImage(SwordFrameScaled, 0, URPGPanel.HEIGHT - SwordFrameScaled.getHeight(null), SwordFrameScaled.getWidth(null), SwordFrameScaled.getHeight(null), null);
            BufferedImage ChestFrame       = ChestAnimation.getCurrentAnimationSequence();
            Image         ChestFrameScaled = ChestFrame.getScaledInstance(ChestFrame.getWidth() * 5, ChestFrame.getHeight() * 5, BufferedImage.SCALE_SMOOTH);
            g.drawImage(ChestFrameScaled, URPGPanel.WIDTH - ChestFrameScaled.getWidth(null), (int) (URPGPanel.HEIGHT - ChestFrameScaled.getHeight(null) * 1.1f), ChestFrameScaled.getWidth(null), ChestFrameScaled.getHeight(null), null);
            BufferedImage OpenChestFrame       = OpenChestAnimation.getCurrentAnimationSequence();
            Image         OpenChestFrameScaled = OpenChestFrame.getScaledInstance(OpenChestFrame.getWidth() * 5, OpenChestFrame.getHeight() * 5, BufferedImage.SCALE_SMOOTH);
            g.drawImage(OpenChestFrameScaled, (int) (URPGPanel.WIDTH - OpenChestFrameScaled.getWidth(null) * 0.8f), (int) (URPGPanel.HEIGHT - OpenChestFrameScaled.getHeight(null) * 0.9f), OpenChestFrameScaled.getWidth(null), OpenChestFrameScaled.getHeight(null), null);
        }
    };

    public USettingsWidget() {
        JLabel settings = new JLabel("SETTINGS") {
            {
                setFocusable(false);
                setFont(UDataContainer.GameFont.deriveFont(50f));
                setForeground(new Color(255, 162, 0));
                setOpaque(false);
                setBounds(URPGPanel.WIDTH / 2 - (getFontMetrics(getFont()).stringWidth(getText()) / 2), (int) (URPGPanel.HEIGHT * 0.05f), URPGPanel.WIDTH, getFontMetrics(getFont()).getHeight() * 2);
            }
        };
        WidgetBounds.add(settings);

        int YPosition = (int) (settings.getBounds().y + settings.getBounds().height * 1.2);
        int XPosition = URPGPanel.WIDTH / 2;

        WidgetBounds.add(new UModernButton("QUICK SAVE") {
            {
                setFocusable(false);
                int width  = getFontMetrics(getFont()).stringWidth("QUICK SAVE") * 2;
                int height = getFontMetrics(getFont()).getHeight() * 2;
                setBounds(XPosition - width / 2, (int) (YPosition * 1.5f), width, height);
                addActionListener(e -> UDataSaver.getDataSaver().QuickSave());
            }
        });

        WidgetBounds.add(new UModernButton("RESET GAME") {
            {
                setFocusable(false);
                int width  = getFontMetrics(getFont()).stringWidth("RESET GAME") * 2;
                int height = getFontMetrics(getFont()).getHeight() * 2;
                setBounds(XPosition - width / 2, (int) ((YPosition + (height)) * 1.5f), width, height);
                addActionListener(e -> {
                    JTextPane panel = new JTextPane() {
                        {

                            setLayout(new FlowLayout());
                            setFont(UDataContainer.GameFont);
                            String s = "Are you sure you want to reset the save game file?";
                            setText(String.format("%s\n%s\n\n%s", UMasterFunctionLibrary.CenterString("--WARNING--", s.length()), UMasterFunctionLibrary.CenterString("THIS ACTION CANNOT BE UNDONE!", s.length()), s));
                            setBackground(Color.black);
                            setForeground(new Color(255, 170, 0));
                        }
                    };
                    int choice = JOptionPane.showConfirmDialog(null, panel, "WARNING", JOptionPane.OK_CANCEL_OPTION);
                    if (choice == JOptionPane.OK_OPTION) {
                        UDataSaver.getDataSaver().ResetGameSave();
                        URPGFrame urpgFrameViewPort = RPGCore.getURPGFrameViewPort();
                        urpgFrameViewPort.dispatchEvent(new WindowEvent(urpgFrameViewPort, WindowEvent.WINDOW_CLOSING));
                    }
                });
            }
        });
        WidgetBounds.add(new UModernButton("RESTART") {
            {
                setFocusable(false);
                int width  = getFontMetrics(getFont()).stringWidth("RESTART") * 2;
                int height = getFontMetrics(getFont()).getHeight() * 2;
                setBounds(XPosition - width / 2, (int) ((YPosition + (height * 2)) * 1.5f), width, height);
                addActionListener(e -> RPGCore.restartApplication());
            }
        });
        WidgetBounds.add(new UModernButton("EXIT") {
            {
                setFocusable(false);
                int width  = getFontMetrics(getFont()).stringWidth("EXIT") * 4;
                int height = getFontMetrics(getFont()).getHeight() * 2;
                setBounds(XPosition - width / 2, (int) ((YPosition + (height * 3)) * 1.5f), width, height);
                addActionListener(e -> {
                    URPGFrame urpgFrameViewPort = RPGCore.getURPGFrameViewPort();
                    urpgFrameViewPort.dispatchEvent(new WindowEvent(urpgFrameViewPort, WindowEvent.WINDOW_CLOSING));
                });
            }
        });

        ChestAnimation.setCurrentAnimFrame(uSpriteSheet.GetSpriteSequence(0).length - 1);
    }

    public JPanel getWidgetBounds() {
        return WidgetBounds;
    }

    @Override
    public void Tick(double DeltaTime) {
        SwordAnimation.Tick(DeltaTime);
        ChestAnimation.Tick(DeltaTime);
        OpenChestAnimation.Tick(DeltaTime);
    }
}
