package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textapi;

import java.util.ArrayList;
import java.util.List;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textconvertors.MarkupConvertor;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textstylers.TextElement;

/**
 * Entry point for creating and parsing SBComponents from markup strings.
 */
public class TextApi {

    /**
     * Parses raw markup into a flat list of SBComponents.
     * Use this when you're building something like lore or text blocks.
     *
     * @param markup The input markup string (e.g. <gradient:RED.1:BLU.2>Hello</gradient>)
     * @return List of SBComponent segments
     */
    public static List<TextElement> parse(String markup) {
        return MarkupConvertor.parse(markup);
    }

    /**
     * Parses multiple lines of markup and returns a list of lists of SBComponents.
     * Useful for multi-line titles, lores, or paginated displays.
     *
     * @param lines The list of markup strings
     * @return List of parsed SBComponent lines
     */
    public static List<List<TextElement>> parseLines(List<String> lines) {
        List<List<TextElement>> result = new ArrayList<>();
        for (String line : lines) {
            result.add(MarkupConvertor.parse(line));
        }
        return result;
    }

    /**
     * Convenience method for creating a single unstyled SBComponent.
     *
     * @param plainText The literal string content
     * @return A basic SBComponent
     */
    public static TextElement plain(String plainText) {
        return new TextElement(plainText);
    }

    /**
     * Convenience method for converting a list of components to a string (debug only).
     */
    public static String debugPrint(List<TextElement> components) {
        StringBuilder sb = new StringBuilder();
        for (TextElement comp : components) {
            sb.append(comp.getText());
        }
        return sb.toString();
    }
}
