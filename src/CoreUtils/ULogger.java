/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreUtils;

import org.apache.log4j.Logger;
import org.apache.log4j.PropertyConfigurator;

import java.io.Serializable;

/**
 * Core Logger
 */
public class ULogger implements Serializable {
    /**
     * Path
     */
    private static final String TEXT_LOG_CONFIG = "/Saved/logs/log4j-text.properties";
    /**
     * Path
     */
    private static final String HTML_LOG_CONFIG = "/Saved/logs/log4j-html.properties";

    /**
     * Make a logger
     *
     * @param logClass    logger class
     * @param logFileType log type
     *
     * @return the logger
     */
    public static Logger getLogger(Class<?> logClass,
                                   String logFileType) {
        if (logFileType.equals("text")) {
            PropertyConfigurator.configure(ULogger.class.getResource(TEXT_LOG_CONFIG));
        } else if (logFileType.equals("html")) {
            PropertyConfigurator.configure(ULogger.class.getResource(HTML_LOG_CONFIG));
        } else {
            throw new IllegalArgumentException("Unknown log file type !");
        }

        String className = logClass.getName();
        return Logger.getLogger(className);
    }
}
