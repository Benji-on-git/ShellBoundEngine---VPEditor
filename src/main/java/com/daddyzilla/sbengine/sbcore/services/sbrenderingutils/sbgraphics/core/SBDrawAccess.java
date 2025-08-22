package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.commands.DrawLineCommand;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.commands.FillRectCommand;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.systemcolor.ColorObject;

/**
 * Zero-reflection accessors for draw commands.
 * Assumes canonical fields:
 *  - FillRectCommand: x, y, w, h, SBColor color
 *  - DrawLineCommand: x1, y1 (start), x2, y2 (end), thickness, SBColor color
 */
public final class SBDrawAccess {
    private SBDrawAccess() {}

    public static Rect rect(FillRectCommand c) { return new Rect(c); }
    public static Line line(DrawLineCommand c) { return new Line(c); }

    // ---------- Rect accessor ----------
    public static final class Rect {
        private final FillRectCommand c;
        private Rect(FillRectCommand c) { this.c = c; }

        public float x()      { return c.x; }
        public float y()      { return c.y; }
        public float width()  { return c.w; }
        public float height() { return c.h; }

        public ColorObject color() { return c.color; }
        public ColorObject colorOr(ColorObject fallback) { return c.color != null ? c.color : fallback; }
    }

    // ---------- Line accessor ----------
    public static final class Line {
        private final DrawLineCommand c;
        private Line(DrawLineCommand c) { this.c = c; }

        // API uses x0/y0 for start; command fields are x1/y1
        public float x0()        { return c.x1; }
        public float y0()        { return c.y1; }
        public float x1()        { return c.x2; }
        public float y1()        { return c.y2; }
        public float thickness() { return c.thickness; }

        public ColorObject color() { return c.color; }
        public ColorObject colorOr(ColorObject fallback) { return c.color != null ? c.color : fallback; }
    }
}
