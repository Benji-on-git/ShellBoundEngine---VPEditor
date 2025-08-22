/**
 * ============================================================
 *  SBEngine – TextKit
 * ============================================================
 *  Layer: Frameworks / CoreKits
 *
 *  Purpose
 *  -------
 *  Registers text rendering helpers onto the dynamic method bus
 *  managed by {@link com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager}.
 *  Provides canonical operations for drawing and measuring text,
 *  plus a set of friendly aliases for convenience in scripts
 *  and pipelines.
 *
 *  Canonical Methods
 *  -----------------
 *  • {@code text.draw(g, text, x, y, scale, argb)}  
 *    Draws a string at the given position with the specified
 *    pixel scale and ARGB color.
 *
 *  • {@code text.measure(text, scale)}  
 *    Returns the pixel width of the given string when rendered
 *    at the specified scale.
 *
 *  Aliases
 *  -------
 *  • {@code Text.draw}, {@code DrawText} → text.draw  
 *  • {@code Text.measure}, {@code MeasureText} → text.measure  
 *
 *  Usage
 *  -----
 *  Call once at bootstrap (after {@code AccessManager.initialize()}):
 *
 *    TextKit.install(accessManager);
 *
 *  Then invoke dynamically via bus:
 *
 *    accessManager.invoke("text.draw", g, "Hello", 20, 40, 2, 0xFFFFFFFF);
 *    int w = (int) accessManager.invoke("text.measure", "Hello", 2);
 *
 *  Rationale
 *  ---------
 *  Provides a consistent, minimal set of text operations without
 *  requiring direct imports of {@link TextRenderer}. This makes
 *  scripting and higher-level tools simpler, while preserving a
 *  stable API surface across editor and runtime modules.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.frameworks.corekits;

import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textrenderer.TextRenderer;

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
            TextRenderer.drawText(g, text, x, y, scale, argb);
            return null;
        });

        am.registerMethod("text.measure", args -> {
            if (args.length < 2)
                throw new IllegalArgumentException("text.measure(text, scale)");
            String text = String.valueOf(args[0]);
            int scale   = ((Number) args[1]).intValue();
            return TextRenderer.measure(text, scale);
        });

        // --- Aliases (friendly names) ---
        am.alias("Text.draw",     "text.draw");
        am.alias("DrawText",      "text.draw");
        am.alias("Text.measure",  "text.measure");
        am.alias("MeasureText",   "text.measure");
    }
}
