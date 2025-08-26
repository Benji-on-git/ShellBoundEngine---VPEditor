package com.daddyzilla.sbengine.sbcore.helpers.coreutils;

import com.daddyzilla.sbengine.sbcore.services.rendering.cpurendering.graphics2d.SBGraphics2D;

/**
 * Minimal helper used by SBGraphics2D during the GPU smoke test build.
 * Avoids pulling the full FrameworkUtils dependency graph.
 */
public final class FrameworkStub {
    private FrameworkStub() {}

    public static void fillRoundRect(SBGraphics2D g, int x, int y, int w, int h, int arcW, int arcH) {
        // simple fallback: just fill a normal rect
        g.fillRect(x, y, w, h);
    }

    public static void drawRoundRect(SBGraphics2D g, int x, int y, int w, int h, int arcW, int arcH) {
        // simple fallback: draw a normal rect outline
        g.drawRect(x, y, w, h);
    }

    public static void drawString(SBGraphics2D g, String text, int x, int y) {
        // no text renderer in the smoke build; safe no-op
    }
}
