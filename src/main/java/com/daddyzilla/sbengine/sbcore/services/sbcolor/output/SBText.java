package com.daddyzilla.sbengine.sbcore.services.sbcolor.output;

import java.util.ArrayList;
import java.util.List;

import com.daddyzilla.sbengine.sbcore.services.sbcolor.engine.SBComponent;
import com.daddyzilla.sbengine.sbcore.services.sbcolor.translate.SBMarkupTranslator;

/**
 * Entry point for creating and parsing SBComponents from markup strings.
 */
public class SBText {

    /**
     * Parses raw markup into a flat list of SBComponents.
     * Use this when you're building something like lore or text blocks.
     *
     * @param markup The input markup string (e.g. <gradient:RED.1:BLU.2>Hello</gradient>)
     * @return List of SBComponent segments
     */
    public static List<SBComponent> parse(String markup) {
        return SBMarkupTranslator.parse(markup);
    }

    /**
     * Parses multiple lines of markup and returns a list of lists of SBComponents.
     * Useful for multi-line titles, lores, or paginated displays.
     *
     * @param lines The list of markup strings
     * @return List of parsed SBComponent lines
     */
    public static List<List<SBComponent>> parseLines(List<String> lines) {
        List<List<SBComponent>> result = new ArrayList<>();
        for (String line : lines) {
            result.add(SBMarkupTranslator.parse(line));
        }
        return result;
    }

    /**
     * Convenience method for creating a single unstyled SBComponent.
     *
     * @param plainText The literal string content
     * @return A basic SBComponent
     */
    public static SBComponent plain(String plainText) {
        return new SBComponent(plainText);
    }

    /**
     * Convenience method for converting a list of components to a string (debug only).
     */
    public static String debugPrint(List<SBComponent> components) {
        StringBuilder sb = new StringBuilder();
        for (SBComponent comp : components) {
            sb.append(comp.getText());
        }
        return sb.toString();
    }
}
