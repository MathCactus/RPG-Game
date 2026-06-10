/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Core;

import CoreUtils.ULogger;
import org.apache.log4j.Level;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;

/**
 * Main
 */
public class RPGCore {
    private static URPGFrame URPGFrameViewPort;

    public RPGCore() {
        URPGFrameViewPort = new URPGFrame();
    }

    public static void main(String[] args) {
        if (!(new File(".").canWrite()))
            throw new RuntimeException("The game launch was unsuccessful due lack of permissions to write on the game directory");

        new RPGCore();
    }

    /**
     * Attempts to restart the application
     */
    public static void restartApplication() {
        final String javaBin = System.getProperty("java.home") + File.separator + "bin" + File.separator + "java";
        final File   currentJar;
        try {
            currentJar = new File(RPGCore.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (!currentJar.getName().endsWith(".jar")) {
                ULogger.getLogger(RPGCore.class, "html").log(Level.WARN, "This functionality only works when executing from a .jar file.");
                return;
            }
            final ArrayList<String> command = new ArrayList<>();
            command.add(javaBin);
            command.add("-jar");
            command.add(currentJar.getPath());

            final ProcessBuilder builder = new ProcessBuilder(command);
            builder.start();
            System.exit(0);
        } catch (URISyntaxException | IOException e) {
            e.printStackTrace();
        }
    }

    public static URPGFrame getURPGFrameViewPort() {
        return URPGFrameViewPort;
    }
}






