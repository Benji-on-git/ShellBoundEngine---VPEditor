/**
 * ============================================================
 *  SBEngine – Graphics2DKit
 * ============================================================
 *  Layer: Frameworks / CoreKits
 *
 *  Purpose
 *  -------
 *  Registers a small, safe set of frequently used 2D graphics
 *  operations onto the dynamic method bus managed by
 *  {@link com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager}.
 *  Provides canonical method names plus simple aliases for
 *  convenience in scripts and pipelines.
 *
 *  Canonical Methods
 *  -----------------
 *  • {@code g2d.setColor(g, argb)} – set the current draw color.  
 *  • {@code g2d.fillRect(g, x, y, w, h)} – fill rectangle with color.  
 *  • {@code g2d.drawRect(g, x, y, w, h)} – outline rectangle with color.  
 *  • {@code g2d.drawLine(g, x1, y1, x2, y2)} – draw line segment.  
 *
 *  Aliases
 *  -------
 *  • {@code SetColor} → g2d.setColor  
 *  • {@code FillRect} → g2d.fillRect  
 *  • {@code DrawRect} → g2d.drawRect  
 *  • {@code DrawLine} → g2d.drawLine  
 *
 *  Usage
 *  -----
 *  Call once at bootstrap (after {@code AccessManager.initialize()}):
 *
 *    Graphics2DKit.install(accessManager);
 *
 *  Then invoke dynamically via bus:
 *
 *    accessManager.invoke("g2d.fillRect", g, 10, 10, 100, 50);
 *
 *  Rationale
 *  ---------
 *  Provides a minimal baseline of 2D drawing operations without
 *  requiring direct imports of {@link SBGraphics2D}. This makes
 *  scripting and higher-level pipelines simpler and keeps the API
 *  surface small, consistent, and safe.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.frameworks.corekits;

import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

/**
 * Registers a small set of safe, frequently used G2D ops.
 * Canonicals: g2d.setColor, g2d.fillRect, g2d.drawRect, g2d.drawLine
 * Aliases: SetColor, FillRect, DrawRect, DrawLine
 */
public final class Graphics2DKit {
    private Graphics2DKit() {}

    public static void install(AccessManager am) {
        am.registerMethod("g2d.setColor", args -> {
            if (args.length < 2) throw new IllegalArgumentException("g2d.setColor(g, argb)");
            SBGraphics2D g = (SBGraphics2D) args[0];
            int argb       = ((Number) args[1]).intValue();
            g.setColor(argb);
            return null;
        });

        am.registerMethod("g2d.fillRect", args -> {
            if (args.length < 5) throw new IllegalArgumentException("g2d.fillRect(g, x, y, w, h)");
            SBGraphics2D g = (SBGraphics2D) args[0];
            int x = ((Number) args[1]).intValue();
            int y = ((Number) args[2]).intValue();
            int w = ((Number) args[3]).intValue();
            int h = ((Number) args[4]).intValue();
            g.fillRect(x, y, w, h);
            return null;
        });

        am.registerMethod("g2d.drawRect", args -> {
            if (args.length < 5) throw new IllegalArgumentException("g2d.drawRect(g, x, y, w, h)");
            SBGraphics2D g = (SBGraphics2D) args[0];
            int x = ((Number) args[1]).intValue();
            int y = ((Number) args[2]).intValue();
            int w = ((Number) args[3]).intValue();
            int h = ((Number) args[4]).intValue();
            g.drawRect(x, y, w, h);
            return null;
        });

        am.registerMethod("g2d.drawLine", args -> {
            if (args.length < 5) throw new IllegalArgumentException("g2d.drawLine(g, x1, y1, x2, y2)");
            SBGraphics2D g = (SBGraphics2D) args[0];
            int x1 = ((Number) args[1]).intValue();
            int y1 = ((Number) args[2]).intValue();
            int x2 = ((Number) args[3]).intValue();
            int y2 = ((Number) args[4]).intValue();
            g.drawLine(x1, y1, x2, y2);
            return null;
        });

        // Aliases (one-word)
        am.alias("SetColor", "g2d.setColor");
        am.alias("FillRect", "g2d.fillRect");
        am.alias("DrawRect", "g2d.drawRect");
        am.alias("DrawLine", "g2d.drawLine");
    }
}
