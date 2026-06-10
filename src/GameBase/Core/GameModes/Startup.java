/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GameBase.Core.GameModes;

import Core.URPGPanel;
import CoreUtils.EGameState;
import CoreUtils.UDataContainer;
import GraFX.Animation.UAnimationSequence;
import GraFX.PlayerUI.GameUIClass;
import InputHandler.InputKeyHandler;
import InputHandler.InputMouseHandler;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Represents a dungeon in our game
 */
public class Startup extends AGameInstance {
    /**
     * Startup animation sequence
     */
    private final UAnimationSequence StartupAnimation;
    private final String             StartupPath = "/Startup/";
    private       BufferedImage[]    Sequence    = null;
    private       double             MaxWaitTime = 10;

    public Startup(AGameManager Manager) {
        super(Manager);

        LoadSequence();
        if (Sequence == null) {
            StartupAnimation = null;
        } else {
            StartupAnimation = new UAnimationSequence(Sequence);
            StartupAnimation.setAnimDelay(30);
        }
    }

    private void LoadSequence() {

        URL        url  = getClass().getResource(StartupPath);
        Path       path = null;
        List<Path> filesFound;

        //Get the path to the resources folder
        //this works when resources are compressed inside the jar file
        try {
            if (url.toURI().getScheme().equals("jar")) {
                FileSystem fileSystem = FileSystems.newFileSystem(url.toURI(), Collections.emptyMap());
                path = fileSystem.getPath(StartupPath);
            } else {
                path = Paths.get(url.toURI());
            }
        } catch (URISyntaxException | IOException e) {
            e.printStackTrace();
        }
        //Get the resources
        try {
            //get a list of all the images for our startup animation
            filesFound = Files.walk(path).filter(s -> s.toString().endsWith(".png")).map(Path::getFileName).sorted().collect(Collectors.toList());

            Sequence = new BufferedImage[filesFound.size()];

            List<Thread> T = new ArrayList<>();

            //Spawn a new Thread for each image found for S P E E D @GOTTA_GO_FAST
            for (int ImageIndex = filesFound.size() - 1; ImageIndex >= 0; ImageIndex--) {
                BufferedImage[] finalSequence   = Sequence;
                int             finalImageIndex = ImageIndex;
                T.add(new Thread(new Runnable() {
                    @Override
                    public void run() {

                        InputStream image = getClass().getResourceAsStream(StartupPath + filesFound.get(finalImageIndex).getFileName());
                        try {
                            //we do not need to synchronise on the array as each Thread will be accessing a different memory location
                            finalSequence[finalImageIndex] = ImageIO.read(image);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                }));
            }

            for (Thread thread : T) {
                thread.start();
            }
            //Wait for all Threads to finish loading
            for (Thread thread : T) {
                thread.join();
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected Class<? extends GameUIClass> MakeUIClass() {
        return null;
    }

    @Override
    public void Tick(double DeltaTime) {
        MaxWaitTime -= DeltaTime / UDataContainer.BILLION;
        if (StartupAnimation != null) {
            StartupAnimation.Tick(DeltaTime);
            if (StartupAnimation.getCurrentAnimFrame() == 299 || MaxWaitTime <= 0) {
                GManager.LoadEnvironment();
                GManager.RemoveWorld(EGameState.STARTUP);
            }
        }
    }

    @Override
    public void Input(InputMouseHandler Mouse,
                      InputKeyHandler Key) {
    }

    @Override
    public void PrepareSceneRender(Graphics2D g) {
        if (StartupAnimation != null) g.drawImage(StartupAnimation.getCurrentAnimationSequence(), 0, 0, URPGPanel.WIDTH, URPGPanel.HEIGHT, null);
    }
}
