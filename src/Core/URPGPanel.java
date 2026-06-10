/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Core;

import CoreUtils.UDataContainer;
import CoreUtils.ULogger;
import GameBase.Core.GameModes.AGameManager;
import GameBase.Core.IDynamic;
import GraFX.PlayerUI.UserDefinedUI.SettingsMenu.USettingsWidget;
import InputHandler.InputKeyHandler;
import InputHandler.InputMouseHandler;
import org.apache.log4j.Logger;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * This component will serve as the master game instance
 * It will contain the base game loop and will control the game flow
 */
public final class URPGPanel extends JPanel implements Runnable {
    /**
     * Should play startup
     */
    public static final  boolean           PlayStartup         = false;
    /**
     * Tells if the program should ignore the frame rate and run as fast as it can
     */
    public static final  boolean           FreeSync            = false;
    /**
     * Tells if the game should run debug graphics and or logging
     */
    public static final  boolean           DEBUG               = false;
    /**
     * Debug CoreSystems.AbilitySystem
     */
    public static final  boolean           DEBUG_AbilitySystem = false;
    /**
     * How much Fps are we targeting
     */
    private static final double            TARGET_FPS          = 60;
    /**
     * Optimal game Tick Rate 1/TargetFPS
     */
    public static final  double            OPTIMAL_TICK_RATE   = UDataContainer.BILLION / TARGET_FPS;
    /**
     * Logger
     */
    private final static Logger            logger              = ULogger.getLogger(URPGPanel.class, "html");
    /**
     * Width of the game viewport
     */
    public static        int               WIDTH;
    /**
     * Height of the game viewport
     */
    public static        int               HEIGHT;
    /**
     * game UI instance
     */
    private static       URPGPanel         GameUI;
    /**
     * Drives The Main Loop
     */
    private static       boolean           IsGameRunning       = false;
    /**
     * Tells if the game is paused
     */
    private static       boolean           IsGamePaused;
    /**
     * Keep track of FPS
     */
    private static       int               CurrentFPS          = 0;
    /**
     * Message displayed on the bottom of the screen
     */
    private final        String            bottomText          = "By the @RPG Team. Motivated students at CY TECH Paris.";
    /**
     * The Core Game Thread
     */
    private              Thread            RPGThread           = null;
    /**
     * The Background Image
     */
    private              BufferedImage     GameViewport;
    /**
     * Graphics controller.
     * Used to draw stuff onto the screen and managing coordinates
     *
     * @see java.awt.Graphics2D
     */
    private              Graphics2D        GameViewportGraphics2D;
    /**
     * Mouse Handler
     */
    private              InputMouseHandler Mouse;
    /**
     * Key Handler
     */
    private              InputKeyHandler   Key;
    /**
     * Manages All Controllers
     */
    private              AGameManager      PCManager;
    /**
     * Frame rate counter
     */
    private              int               FrameCount;
    /**
     * Settings Widget
     */
    private              USettingsWidget   SettingsWidget;
    private              Component[]       CachedComps;

    /**
     * The base panel of our game
     *
     * @param width  panel width
     * @param height panel height
     */
    public URPGPanel(int width,
                     int height) {
        setPreferredSize(new Dimension(width, height));
        WIDTH  = width;
        HEIGHT = height;
        setLayout(null);
        setFocusable(true);
        requestFocus();
        GameUI = this;
    }

    public static URPGPanel getGameUI() {
        return GameUI;
    }

    public static boolean isIsGamePaused() {
        return IsGamePaused;
    }

    public static int getCurrentFPS() {
        return CurrentFPS;
    }

    private void RunPreSetUp() {
        IsGameRunning = true;
        //Allow Alpha
        GameViewport = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);

        //allow us to draw on top of the image
        GameViewportGraphics2D = (Graphics2D) GameViewport.getGraphics();
        GameViewportGraphics2D.setFont(UDataContainer.GameFont);

        Mouse     = new InputMouseHandler(this);
        Key       = new InputKeyHandler(this);
        PCManager = new AGameManager();

        //hide system mouse
        //        ImageIcon emptyIcon       = new ImageIcon(new byte[0]);
        //        Cursor    invisibleCursor = getToolkit().createCustomCursor(emptyIcon.getImage(), new Point(0, 0), "Invisible");
        //        this.setCursor(invisibleCursor);

        //        JLabel BottomText = new JLabel("") {
        //            {
        //                setFocusable(false);
        //                setFont(UDataContainer.GameFont);
        //                setForeground(new Color(255, 162, 0));
        //                setOpaque(false);
        //                setBounds(URPGPanel.WIDTH / 2 - (getFontMetrics(getFont()).stringWidth(getText()) / 2), URPGPanel.HEIGHT - getFontMetrics(getFont()).getHeight() * 2, URPGPanel.WIDTH, getFontMetrics(getFont()).getHeight() * 2);
        //            }
        //        };
        //        add(BottomText);

        System.gc();
    }

    /**
     * Main Thread job
     */
    @Override
    public void run() {
        RunPreSetUp();

        //Keep track of the last time we updated
        double LastTickTime     = System.nanoTime();
        double ScenePrepareTime = 0;
        double DrawSceneTime    = 0;
        double TickTime         = 0;

        //Keep track of frame counter
        //        int FrameCount = 0;
        //delta time
        double StartPoint  = LastTickTime;
        int    TickCounter = 0;

        while (IsGameRunning) {
            //
            //current time
            double CurrentNanoTime = System.nanoTime();

            //delta time between last loop
            double DeltaTime = (CurrentNanoTime - LastTickTime);

            LastTickTime = CurrentNanoTime;

            //World Tick
            InputListener(Mouse, Key);
            if (Key.getEscapeKey().isClicked()) {
                if (SettingsWidget == null) {
                    CachedComps = getComponents();
                    removeAll();
                    SettingsWidget = new USettingsWidget();

                    URPGPanel.getGameUI().add(SettingsWidget.getWidgetBounds());
                    SettingsWidget.getWidgetBounds().revalidate();
                    IsGamePaused = true;
                } else {
                    for (Component cachedComp : CachedComps) {
                        if (cachedComp != null) add(cachedComp);
                    }
                    URPGPanel.getGameUI().remove(SettingsWidget.getWidgetBounds());
                    SettingsWidget = null;
                    IsGamePaused   = false;
                }
            }

            //reset click variable so that we can check if a key has been clicked only instead of checking if its being held
            //This allows the events to trigger only once instead of being spammed
            Key.ResetClick();
            if (!IsGamePaused) {
                Tick(DeltaTime);
                //Tick all dynamic components
                TickDynamicComponents(DeltaTime);
                TickCounter++;
            } else {
                if (SettingsWidget != null) ((IDynamic) SettingsWidget).Tick(DeltaTime);
            }
            TickTime = System.nanoTime() - LastTickTime;


            /*
             * the reason why we changed to the repaint() method is because
             * we want to draw our game but make it so the UI elements, which can be swing elements,
             * stay up front and we don't have any kind of flickering
             */
            repaint();

            if (System.nanoTime() - StartPoint > UDataContainer.BILLION) {

                //Get how many Seconds have passed, Maybe it wasn't only 1second , maybe our machine is slow af
                int RealSeconds = (int) ((System.nanoTime() - StartPoint) / UDataContainer.BILLION);

                //one second has elapsed
                StartPoint += UDataContainer.BILLION * RealSeconds;

                if (DEBUG) logger.trace(String.format("%d Second(s) Passed -> Processed %d Ticks  |  Rendered %d frames \n\tTick Took: %fms\n", RealSeconds, TickCounter, FrameCount, (float) TickTime / UDataContainer.BILLION * 1000));

                CurrentFPS = FrameCount;

                TickCounter = 0;
                FrameCount  = 0;
            }

            if (!FreeSync) {
                /*
                 * Allow the thread to be on sync with the Target FPS
                 *
                 * if we're late we will completely ignore the sleep and try to catch up with the target frame rate
                 */
                while (System.nanoTime() - LastTickTime < OPTIMAL_TICK_RATE) {
                    try {
                        //Tell other Threads we are willing to yield the use of the CPU
                        Thread.yield();
                        //super duper small sleep
                        //we don't want to be late!
                        Thread.sleep(0);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    /**
     * Tick dynamic components
     *
     * @param DeltaTime delta time
     */
    private void TickDynamicComponents(double DeltaTime) {

        for (Component comp : getComponents()) {
            if (comp instanceof IDynamic) ((IDynamic) comp).Tick(DeltaTime);
            if (comp instanceof Container) TickDynamicSubcomponents((Container) comp, DeltaTime);
        }
    }

    /**
     * Tick dynamic components
     *
     * @param compo     the container to tick
     * @param DeltaTime delta time
     */
    private void TickDynamicSubcomponents(Container compo,
                                          double DeltaTime) {
        for (Component comp : compo.getComponents()) {
            if (comp instanceof IDynamic) ((IDynamic) comp).Tick(DeltaTime);
            if (comp instanceof Container) TickDynamicSubcomponents((Container) comp, DeltaTime);
        }
    }

    /**
     * Listen For Inputs
     */
    private void InputListener(InputMouseHandler mouse,
                               InputKeyHandler Key) {
        PCManager.Input(mouse, Key);
    }

    /**
     * Run necessary game calculations.
     * NOTE: this function number of calls may not correspond to game fps!
     *
     * @param DeltaTime The Time Elapsed Since Last Tick
     */
    private void Tick(double DeltaTime) {
        PCManager.Tick(DeltaTime);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        PrepareScene();
        DrawScene((Graphics2D) g);
        g.setFont(UDataContainer.ROBOTO_LIGHT.deriveFont(14f));
        g.drawString(bottomText, (WIDTH / 2) - (g.getFontMetrics().stringWidth(bottomText) / 2), HEIGHT - g.getFontMetrics().getHeight());
        FrameCount++;
    }

    /**
     * Prepares the Data For Drawing The Scene
     */
    private void PrepareScene() {
        if (GameViewportGraphics2D != null) {
            GameViewportGraphics2D.setColor(new Color(3, 46, 64));
            //fill the whole screen
            GameViewportGraphics2D.fillRect(0, 0, WIDTH, HEIGHT);
            if (PCManager != null) PCManager.PrepareSceneRender(GameViewportGraphics2D);
        }
    }

    /**
     * Handles The Scene Drawing
     */
    private void DrawScene(Graphics2D PanelGraphics) {
        //Get this panel's graphics
        PanelGraphics.drawImage(GameViewport, 0, 0, null);
        String FPS_Display = String.format("FPS :%d", CurrentFPS);
        PanelGraphics.setColor(new Color(255, 162, 0));
        PanelGraphics.drawString("Development Build", 0, HEIGHT * 0.95f);
        PanelGraphics.drawString(FPS_Display, 0, HEIGHT * 0.95f + (UDataContainer.GameFont.getSize() * 1.5f));

        //                PanelGraphics.dispose();
    }

    /**
     * From the documentation this method is called when this panel has been initialized onto the screen
     * so we're gonna make use of it to start the main thread, we could also use the constructor for this
     */
    @Override
    public void addNotify() {
        super.addNotify();

        if (RPGThread == null) {
            RPGThread = new Thread(this, "Main Game Thread");
            RPGThread.setPriority(Thread.MAX_PRIORITY);
            RPGThread.start();
        }
    }

    /**
     * Add component to the game window
     *
     * @param component the component to be added
     */
    public void AddToViewport(Container component) {
        add(component);
    }
}
