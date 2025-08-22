package com.daddyzilla.sbengine.sbcore.services.sbcolor.colors;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import com.daddyzilla.sbengine.sbcore.services.sbcolor.engine.SBComponent;
import com.daddyzilla.sbengine.sbcore.services.sbcolor.engine.SBStyle;

/**
 * Generates gradient-based SBComponents from input text and color spans.
 */
public class SBGradientGenerator {

    /**
     * Applies a gradient across the given text using a list of color points.
     */
    public static List<SBComponent> applyGradient(String text, List<Color> colors) {
        List<SBComponent> result = new ArrayList<>();
        int length = text.length();
        int segments = colors.size() - 1;

        for (int i = 0; i < length; i++) {
            float progress = (float) i / Math.max(1, length - 1);
            float segment = progress * segments;
            int index = (int) segment;
            float localRatio = segment - index;

            Color start = colors.get(index);
            Color end = colors.get(Math.min(index + 1, colors.size() - 1));
            String hex = SBColorTranslator.interpolateHex(start, end, localRatio);

            SBStyle style = new SBStyle().color(hex);
            result.add(new SBComponent(String.valueOf(text.charAt(i)), style));
        }

        return result;
    }

    /**
     * Generates a gradient between two color keys using a base style.
     */
    public static List<SBComponent> generate(String text, String startKey, String endKey, SBStyle baseStyle) {
        Color start = SBColorTranslator.parseColor(startKey);
        Color end = SBColorTranslator.parseColor(endKey);

        List<SBComponent> result = new ArrayList<>();
        int length = text.length();

        for (int i = 0; i < length; i++) {
            float ratio = (float) i / Math.max(1, length - 1);
            String hex = SBColorTranslator.interpolateHex(start, end, ratio);
            SBStyle styled = baseStyle.copy().color(hex);
            result.add(new SBComponent(String.valueOf(text.charAt(i)), styled));
        }

        return result;
    }
}
