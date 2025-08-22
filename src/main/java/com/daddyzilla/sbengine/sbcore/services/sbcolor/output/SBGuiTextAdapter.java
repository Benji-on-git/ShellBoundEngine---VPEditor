package com.daddyzilla.sbengine.sbcore.services.sbcolor.output;

import java.util.ArrayList;
import java.util.List;

import com.daddyzilla.sbengine.sbcore.services.sbcolor.engine.SBComponent;

/**
 * Converts SBComponents into GUI-safe string lines, stripping unsupported effects.
 */
public class SBGuiTextAdapter {

    /**
     * Converts a list of SBComponents into flat text for GUI usage.
     * This ignores hover/click/border/etc.
     *
     * @param components List of SBComponent
     * @return List of strings suitable for item lore or other GUI text
     */
    public static List<String> toGuiLines(List<SBComponent> components) {
        List<String> result = new ArrayList<>();
        if (components == null) return result;

        for (SBComponent component : components) {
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
    public static String flatten(SBComponent component) {
        StringBuilder sb = new StringBuilder();
        flattenInto(sb, component);
        return sb.toString();
    }

    private static void flattenInto(StringBuilder sb, SBComponent component) {
        if (component.getText() != null) {
            sb.append(component.getText());
        }

        if (component.getChildren() != null) {
            for (SBComponent child : component.getChildren()) {
                flattenInto(sb, child);
            }
        }
    }
}
