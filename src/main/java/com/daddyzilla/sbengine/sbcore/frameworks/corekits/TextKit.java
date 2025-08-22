package com.daddyzilla.sbengine.sbcore.frameworks.corekits;

import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbtextrenderer.SBTextRenderer;

/**
 * Registers text helpers on the dynamic bus.
 * Canonicals: text.draw, text.measure
 * Aliases: Text.draw, Text.measure, DrawText, MeasureText
 */
public final class TextKit {
    private TextKit() {}

    public static void install(AccessManager am) {
        // --- Canonicals ---
        am.registerMethod("text.draw", args -> {
            if (args.length < 6)
                throw new IllegalArgumentException("text.draw(g, text, x, y, scale, argb)");
            SBGraphics2D g = (SBGraphics2D) args[0];
            String text    = String.valueOf(args[1]);
            int x          = ((Number) args[2]).intValue();
            int y          = ((Number) args[3]).intValue();
            int scale      = ((Number) args[4]).intValue();
            int argb       = ((Number) args[5]).intValue();
            SBTextRenderer.drawText(g, text, x, y, scale, argb);
            return null;
        });

        am.registerMethod("text.measure", args -> {
            if (args.length < 2)
                throw new IllegalArgumentException("text.measure(text, scale)");
            String text = String.valueOf(args[0]);
            int scale   = ((Number) args[1]).intValue();
            return SBTextRenderer.measure(text, scale);
        });

        // --- Aliases (friendly names) ---
        am.alias("Text.draw",     "text.draw");
        am.alias("DrawText",      "text.draw");
        am.alias("Text.measure",  "text.measure");
        am.alias("MeasureText",   "text.measure");
    }
}
