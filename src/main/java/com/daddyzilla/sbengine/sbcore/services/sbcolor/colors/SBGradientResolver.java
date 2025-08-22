package com.daddyzilla.sbengine.sbcore.services.sbcolor.colors;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.daddyzilla.sbengine.sbcore.services.sbcolor.engine.SBComponent;

/**
 * Parses gradient tags and generates a list of styled SBComponents with per-character gradient.
 * Example tag: <gradient:BLU.1:PR.3>Hello</gradient>
 */
public class SBGradientResolver {

    private static final Pattern GRADIENT_PATTERN =
            Pattern.compile("<gradient:([\\w\\.\\s:]+)>(.*?)</gradient>", Pattern.CASE_INSENSITIVE);

    private final SBPaletteManager paletteManager;

    public SBGradientResolver(SBPaletteManager paletteManager) {
        this.paletteManager = paletteManager;
    }

    /**
     * Parses and resolves all gradient tags in a message.
     * Returns a list of SBComponents (each character has its color).
     */
    public List<SBComponent> resolve(String input) {
        List<SBComponent> output = new ArrayList<>();

        Matcher matcher = GRADIENT_PATTERN.matcher(input);
        int lastEnd = 0;

        while (matcher.find()) {
            if (matcher.start() > lastEnd) {
                String plain = input.substring(lastEnd, matcher.start());
                output.add(SBComponent.text(plain));
            }

            String colorKeys = matcher.group(1).trim();
            String content = matcher.group(2);

            List<Color> colorList = new ArrayList<>();
            for (String key : colorKeys.split(":")) {
                String hex = paletteManager.resolve(key);
                if (hex != null) {
                    Color color = SBColorTranslator.parseHexToColor(hex);
                    if (color != null) colorList.add(color);
                }
            }

            if (colorList.size() < 2 || content.isEmpty()) {
                output.add(SBComponent.text(content));
            } else {
                output.addAll(SBGradientGenerator.applyGradient(content, colorList));
            }

            lastEnd = matcher.end();
        }

        if (lastEnd < input.length()) {
            output.add(SBComponent.text(input.substring(lastEnd)));
        }

        return output;
    }
}
