/**
 * TextStyleStripper
 * -------------------------------------------------------------
 * Utility for flattening styled TextElement trees into plain text.
 *
 * - Removes all style/formatting (bold, italic, color, hover, etc.)
 * - Preserves only the visible text content.
 * - Useful when rendering SBEngine text into GUI systems
 *   that do not support styles (menus, item lore, logs).
 *
 * Example:
 *   Input:  <gradient:RED:BLU>Hello</gradient>
 *   Output: "Hello"
 */


package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textstylers;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts SBComponents into GUI-safe string lines, stripping unsupported effects.
 */
public class TextStyleStripper {

    /**
     * Converts a list of SBComponents into flat text for GUI usage.
     * This ignores hover/click/border/etc.
     *
     * @param components List of SBComponent
     * @return List of strings suitable for item lore or other GUI text
     */
    public static List<String> toGuiLines(List<TextElement> components) {
        List<String> result = new ArrayList<>();
        if (components == null) return result;

        for (TextElement component : components) {
            result.add(flatten(component));
        }

        return result;
    }

    /**
     * Flattens an SBComponent and its children into a single string.
     * Only visible text is preserved.
     *
     * @param component SBComponent to flatten
     * @return Plain string
     */
    public static String flatten(TextElement component) {
        StringBuilder sb = new StringBuilder();
        flattenInto(sb, component);
        return sb.toString();
    }

    private static void flattenInto(StringBuilder sb, TextElement component) {
        if (component.getText() != null) {
            sb.append(component.getText());
        }

        if (component.getChildren() != null) {
            for (TextElement child : component.getChildren()) {
                flattenInto(sb, child);
            }
        }
    }
}
