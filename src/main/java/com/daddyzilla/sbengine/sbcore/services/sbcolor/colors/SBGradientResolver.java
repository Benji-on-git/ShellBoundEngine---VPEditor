package com.daddyzilla.sbengine.sbcore.services.sbcolor.colors;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.systemcolor.ColorObject;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textstylers.TextElement;

/* -------------------------------------------------------------
 * SBGradientResolver
 * -------------------------------------------------------------
 * Purpose:
 *   Parse <gradient:...> tags in text and expand them into a list
 *   of SBComponents with per-character colors sampled from a
 *   multi-stop gradient.
 *
 * Deps:
 *   - SBPaletteManager: resolve palette keys → hex
 *   - SBColorTranslator: hex/key → ColorObject (no AWT)
 *   - SBGradientGenerator: builds styled components per character
 *
 * Tag format:
 *   <gradient:KEY1:KEY2[:KEY3[:...]]>text</gradient>
 *   Each KEY can be a palette key or hex (#rgb/#rrggbb/#aarrggbb).
 *
 * Behavior:
 *   - Plain text outside tags is emitted as a single SBComponent.
 *   - If fewer than 2 valid colors are provided, content is emitted
 *     as plain text (no gradient).
 *   - Gradient is applied across characters (0..length-1).
 * ------------------------------------------------------------- */
public final class SBGradientResolver {

    private static final Pattern GRADIENT_PATTERN =
            Pattern.compile("<gradient:([\\w\\.\\s:#]+)>(.*?)</gradient>", Pattern.CASE_INSENSITIVE);

    private final SBPaletteManager paletteManager;

    public SBGradientResolver(SBPaletteManager paletteManager) {
        this.paletteManager = paletteManager;
    }

    /**
     * Parses and resolves all gradient tags in the input.
     * Returns a list of SBComponents; gradient sections are expanded
     * into per-character styled components.
     */
    public List<TextElement> resolve(String input) {
        List<TextElement> output = new ArrayList<>();
        if (input == null || input.isEmpty()) return output;

        Matcher matcher = GRADIENT_PATTERN.matcher(input);
        int lastEnd = 0;

        while (matcher.find()) {
            // Emit preceding plain text
            if (matcher.start() > lastEnd) {
                String plain = input.substring(lastEnd, matcher.start());
                if (!plain.isEmpty()) output.add(TextElement.text(plain));
            }

            String colorKeys = matcher.group(1).trim();
            String content   = matcher.group(2);

            // Collect gradient stops as ColorObject (palette keys or hex)
            List<ColorObject> stops = new ArrayList<>();
            for (String key : colorKeys.split(":")) {
                String k = key.trim();
                if (k.isEmpty()) continue;

                // First try palette; if null, treat the token itself as hex/key
                String hex = paletteManager.resolve(k);
                ColorObject c = (hex != null)
                        ? SBColorTranslator.parseHexToColor(hex)
                        : SBColorTranslator.parseColor(k);
                if (c != null) stops.add(c);
            }

            if (stops.size() < 2 || content == null || content.isEmpty()) {
                // Not enough stops or no content — emit plain
                output.add(TextElement.text(content != null ? content : ""));
            } else {
                // Expand gradient over the content characters
                output.addAll(SBGradientGenerator.applyGradient(content, stops));
            }

            lastEnd = matcher.end();
        }

        // Trailing plain text
        if (lastEnd < input.length()) {
            String tail = input.substring(lastEnd);
            if (!tail.isEmpty()) output.add(TextElement.text(tail));
        }

        return output;
    }
}
