package com.daddyzilla.sbengine.sbcore.services.sbcolor.util;

import java.util.logging.Level;
import java.util.logging.Logger;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textconvertors.ColorMacroResolver;

/**
 * Stylized console logger for SBColor-based plugins.
 */
public class SBLogger {

    private final Logger logger;
    private final String prefix;

    public SBLogger(String pluginName) {
        this.logger = Logger.getLogger(pluginName);
        this.prefix = "[" + pluginName + "] ";
    }

    public void info(String message) {
        logger.log(Level.INFO, prefix + stripTags(message));
    }

    public void warn(String message) {
        logger.log(Level.WARNING, prefix + stripTags(message));
    }

    public void error(String message) {
        logger.log(Level.SEVERE, prefix + stripTags(message));
    }

    public void debug(String message) {
        logger.log(Level.FINE, prefix + stripTags(message));
    }

    public void log(Level level, String message) {
        logger.log(level, prefix + stripTags(message));
    }

    /**
     * Removes SBColor tags and resolves macros to plain output for console logging.
     */
    private String stripTags(String input) {
        if (input == null) return "";
        String resolved = ColorMacroResolver.resolveMacros(input);
        return resolved.replaceAll("<[^>]+>", ""); // Strip all <...> tags
    }
}
