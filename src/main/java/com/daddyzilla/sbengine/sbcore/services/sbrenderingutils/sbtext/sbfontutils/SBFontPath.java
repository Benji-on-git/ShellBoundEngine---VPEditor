package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbfontutils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/** Lightweight path in FONT UNITS. Scale by (pxSize / unitsPerEm()). */
public interface SBFontPath extends Iterable<SBFontPath.Cmd> {

    interface Cmd {
        enum Type { MOVE, LINE, QUAD, CUBIC, CLOSE }
        Type type();
    }

    final class MoveTo implements Cmd {
        public final float x, y;
        public MoveTo(float x, float y) { this.x = x; this.y = y; }
        @Override public Type type() { return Type.MOVE; }
    }

    final class LineTo implements Cmd {
        public final float x, y;
        public LineTo(float x, float y) { this.x = x; this.y = y; }
        @Override public Type type() { return Type.LINE; }
    }

    final class QuadTo implements Cmd {
        public final float cx, cy, x, y;
        public QuadTo(float cx, float cy, float x, float y) {
            this.cx = cx; this.cy = cy; this.x = x; this.y = y;
        }
        @Override public Type type() { return Type.QUAD; }
    }

    final class CubicTo implements Cmd {
        public final float c1x, c1y, c2x, c2y, x, y;
        public CubicTo(float c1x, float c1y, float c2x, float c2y, float x, float y) {
            this.c1x = c1x; this.c1y = c1y; this.c2x = c2x; this.c2y = c2y; this.x = x; this.y = y;
        }
        @Override public Type type() { return Type.CUBIC; }
    }

    final class Close implements Cmd {
        @Override public Type type() { return Type.CLOSE; }
    }

    /** Immutable list of commands. */
    List<Cmd> commands();

    @Override
    default Iterator<Cmd> iterator() { return commands().iterator(); }

    // ---- Convenience builder ----
    final class Builder {
        private final List<Cmd> cmds = new ArrayList<>();

        public Builder moveTo(float x, float y) { cmds.add(new MoveTo(x, y)); return this; }
        public Builder lineTo(float x, float y) { cmds.add(new LineTo(x, y)); return this; }
        public Builder quadTo(float cx, float cy, float x, float y) { cmds.add(new QuadTo(cx, cy, x, y)); return this; }
        public Builder cubicTo(float c1x, float c1y, float c2x, float c2y, float x, float y) {
            cmds.add(new CubicTo(c1x, c1y, c2x, c2y, x, y)); return this;
        }
        public Builder close() { cmds.add(new Close()); return this; }

        public SBFontPath build() {
            final List<Cmd> frozen = Collections.unmodifiableList(new ArrayList<>(cmds));
            return new SBFontPath() {
                @Override public List<Cmd> commands() { return frozen; }
            };
        }
    }

    static Builder builder() { return new Builder(); }
}
