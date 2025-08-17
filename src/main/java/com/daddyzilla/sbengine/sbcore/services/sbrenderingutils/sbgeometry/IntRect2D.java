package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry;

import java.io.Serializable;

/**
 * Immutable integer-based axis-aligned rectangle for 2D space.
 * AWT-free replacement for java.awt.Rectangle.
 */
public final class IntRect2D implements Serializable {

    public static final IntRect2D EMPTY = new IntRect2D(0, 0, 0, 0);

    public static IntRect2D empty() {
        return EMPTY;
    }

    public static IntRect2D of(int x, int y, int width, int height) {
        // Preserve normalization rules in constructor
        return new IntRect2D(x, y, width, height);
    }

    /** Build from inclusive min to exclusive max coordinates. */
    public static IntRect2D fromMinMax(int minX, int minY, int maxX, int maxY) {
        return new IntRect2D(minX, minY, maxX - minX, maxY - minY);
    }

    public final int x;
    public final int y;
    public final int width;
    public final int height;

    public IntRect2D(int x, int y, int width, int height) {
        if (width < 0) {
            x += width;
            width = -width;
        }
        if (height < 0) {
            y += height;
            height = -height;
        }
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /** @return rightmost X coordinate (exclusive) */
    public int getMaxX() {
        return x + width;
    }

    /** @return bottom Y coordinate (exclusive) */
    public int getMaxY() {
        return y + height;
    }

    /** @return true if this rectangle has zero or negative area */
    public boolean isEmpty() {
        return width <= 0 || height <= 0;
    }

    /** @return true if the given point is inside (inclusive of edges) */
    public boolean contains(int px, int py) {
        return px >= x && px < getMaxX() &&
               py >= y && py < getMaxY();
    }

    /** @return true if the other rectangle is fully inside this one */
    public boolean contains(IntRect2D other) {
        return other.x >= x &&
               other.getMaxX() <= getMaxX() &&
               other.y >= y &&
               other.getMaxY() <= getMaxY();
    }

    /** @return true if this rectangle intersects the other */
    public boolean intersects(IntRect2D other) {
        return other.getMaxX() > x &&
               other.x < getMaxX() &&
               other.getMaxY() > y &&
               other.y < getMaxY();
    }

    /** @return new rectangle representing the union of this and other */
    public IntRect2D union(IntRect2D other) {
        int nx = Math.min(this.x, other.x);
        int ny = Math.min(this.y, other.y);
        int nmaxX = Math.max(this.getMaxX(), other.getMaxX());
        int nmaxY = Math.max(this.getMaxY(), other.getMaxY());
        return new IntRect2D(nx, ny, nmaxX - nx, nmaxY - ny);
    }

    /** @return new rectangle representing the intersection of this and other, or empty if none */
    public IntRect2D intersection(IntRect2D other) {
        int nx = Math.max(this.x, other.x);
        int ny = Math.max(this.y, other.y);
        int nmaxX = Math.min(this.getMaxX(), other.getMaxX());
        int nmaxY = Math.min(this.getMaxY(), other.getMaxY());
        int nwidth = nmaxX - nx;
        int nheight = nmaxY - ny;
        if (nwidth <= 0 || nheight <= 0) {
            return EMPTY;
        }
        return new IntRect2D(nx, ny, nwidth, nheight);
    }

    @Override
    public String toString() {
        return "IntRect2D[x=" + x + ", y=" + y + ", w=" + width + ", h=" + height + "]";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof IntRect2D)) return false;
        IntRect2D r = (IntRect2D) o;
        return x == r.x && y == r.y && width == r.width && height == r.height;
    }

    @Override
    public int hashCode() {
        int result = Integer.hashCode(x);
        result = 31 * result + Integer.hashCode(y);
        result = 31 * result + Integer.hashCode(width);
        result = 31 * result + Integer.hashCode(height);
        return result;
    }
}
