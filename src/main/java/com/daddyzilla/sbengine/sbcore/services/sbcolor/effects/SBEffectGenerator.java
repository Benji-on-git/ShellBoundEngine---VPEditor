package com.daddyzilla.sbengine.sbcore.services.sbcolor.effects;

import java.util.ArrayList;
import java.util.List;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textstylers.TextElement;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textstylers.TextStyleFormatting;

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
    public static List<TextElement> generateBorder(String text, TextStyleFormatting mainStyle, String borderColor) {
        List<TextElement> result = new ArrayList<>();
        TextStyleFormatting borderStyle = mainStyle.copy()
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
            TextElement shadow = new TextElement(text, borderStyle.copy());
            shadow.getStyle().setOffsetX(offset[0]).setOffsetY(offset[1]);
            result.add(shadow);
        }

        // Main text on top
        result.add(new TextElement(text, mainStyle.copy()));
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
    public static List<TextElement> generateShadow(String text, TextStyleFormatting mainStyle, String shadowColor, int offsetX, int offsetY) {
        List<TextElement> result = new ArrayList<>();

        TextStyleFormatting shadowStyle = mainStyle.copy()
                .setColor(shadowColor)
                .setBold(false)
                .setObfuscated(false)
                .setOffsetX(offsetX)
                .setOffsetY(offsetY);

        result.add(new TextElement(text, shadowStyle));
        result.add(new TextElement(text, mainStyle.copy()));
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
    public static List<TextElement> generateGlow(String text, TextStyleFormatting mainStyle, String glowColor) {
        return generateBorder(text, mainStyle, glowColor);
    }
}
