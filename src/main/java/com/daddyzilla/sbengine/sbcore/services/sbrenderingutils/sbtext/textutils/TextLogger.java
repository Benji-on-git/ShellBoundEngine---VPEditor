/**
 * ============================================================
 *  SBEngine - TextLogger
 * ------------------------------------------------------------
 *  Stylized wrapper around java.util.logging.Logger.
 *
 *  Responsibilities:
 *   • Prefix log messages with plugin/module name
 *   • Strip SBColor tags (<...>) from console output
 *   • Resolve color macros to plain strings
 *   • Provide convenience levels: info, warn, error, debug
 *
 *  Scope:
 *   • Console / stdout logging only
 *   • Safe for use in core, modules, plugins
 *
 *  Notes:
 *   • Color tags are stripped since terminals
 *     usually do not support SBColor markup.
 * ============================================================
 */

package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textutils;

import java.util.logging.Level;
import java.util.logging.Logger;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textconvertors.ColorMacroResolver;

public final class TextLogger {

    private final Logger logger;
    private final String prefix;

    public TextLogger(String moduleName) {
        this.logger = Logger.getLogger(moduleName);
        this.prefix = "[" + moduleName + "] ";
    }

    public void info(String message) {
        log(Level.INFO, message);
    }

    public void warn(String message) {
        log(Level.WARNING, message);
    }

    public void error(String message) {
        log(Level.SEVERE, message);
    }

    public void debug(String message) {
        log(Level.FINE, message);
    }

    public void log(Level level, String message) {
        logger.log(level, prefix + stripTags(message));
    }

    /**
     * Removes SBColor tags and resolves macros to plain output.
     */
    private String stripTags(String input) {
        if (input == null) return "";
        String resolved = ColorMacroResolver.resolveMacros(input);
        return resolved.replaceAll("<[^>]+>", ""); // strip <...> tags
    }
}
