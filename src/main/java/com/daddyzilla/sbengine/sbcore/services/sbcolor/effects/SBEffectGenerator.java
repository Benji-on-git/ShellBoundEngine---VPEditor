package com.daddyzilla.sbengine.sbcore.services.sbcolor.effects;

import java.util.ArrayList;
import java.util.List;

import com.daddyzilla.sbengine.sbcore.services.sbcolor.engine.SBComponent;
import com.daddyzilla.sbengine.sbcore.services.sbcolor.engine.SBStyle;

/**
 * Applies visual effects like borders, shadows, and glows by duplicating components with offsets and colors.
 */
public class SBEffectGenerator {

    /**
     * Creates a border effect by surrounding the original text with darker offset versions.
     *
     * @param text The visible text
     * @param mainStyle The style of the main text
     * @param borderColor The hex color for the border (e.g. "#000000")
     * @return List of layered SBComponents with border effect
     */
    public static List<SBComponent> generateBorder(String text, SBStyle mainStyle, String borderColor) {
        List<SBComponent> result = new ArrayList<>();
        SBStyle borderStyle = mainStyle.copy()
                .setColor(borderColor)
                .setBold(false)
                .setObfuscated(false);

        // 8 surrounding positions
        int[][] offsets = {
                {-1, -1}, {0, -1}, {1, -1},
                {-1,  0},          {1,  0},
                {-1,  1}, {0,  1}, {1,  1}
        };

        for (int[] offset : offsets) {
            SBComponent shadow = new SBComponent(text, borderStyle.copy());
            shadow.getStyle().setOffsetX(offset[0]).setOffsetY(offset[1]);
            result.add(shadow);
        }

        // Main text on top
        result.add(new SBComponent(text, mainStyle.copy()));
        return result;
    }

    /**
     * Creates a drop shadow under the text.
     *
     * @param text The main text
     * @param mainStyle The main style
     * @param shadowColor The shadow color hex
     * @param offsetX X offset
     * @param offsetY Y offset
     * @return List of components with shadow + main
     */
    public static List<SBComponent> generateShadow(String text, SBStyle mainStyle, String shadowColor, int offsetX, int offsetY) {
        List<SBComponent> result = new ArrayList<>();

        SBStyle shadowStyle = mainStyle.copy()
                .setColor(shadowColor)
                .setBold(false)
                .setObfuscated(false)
                .setOffsetX(offsetX)
                .setOffsetY(offsetY);

        result.add(new SBComponent(text, shadowStyle));
        result.add(new SBComponent(text, mainStyle.copy()));
        return result;
    }

    /**
     * Creates a glowing outline using multiple soft-color offsets.
     *
     * @param text The visible text
     * @param mainStyle The center style
     * @param glowColor A lighter color for the glow
     * @return List of glowing SBComponents
     */
    public static List<SBComponent> generateGlow(String text, SBStyle mainStyle, String glowColor) {
        return generateBorder(text, mainStyle, glowColor);
    }
}
