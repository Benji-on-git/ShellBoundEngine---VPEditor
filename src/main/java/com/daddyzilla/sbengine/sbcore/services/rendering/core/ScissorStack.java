package com.daddyzilla.sbengine.sbcore.services.rendering.core;

import java.util.ArrayDeque;

/**
 * Tiny helper that emits SET_SCISSOR / CLEAR_SCISSOR commands on push/pop.
 * - Intersects nested scissors
 * - Clamps to the current frame size
 */
public final class ScissorStack {
    private final DrawList dl;
    private final int frameW, frameH;
    private final ArrayDeque<int[]> stack = new ArrayDeque<>();

    public ScissorStack(DrawList dl, int frameWidth, int frameHeight) {
        if (dl == null) throw new IllegalArgumentException("drawlist == null");
        this.dl = dl;
        this.frameW = Math.max(1, frameWidth);
        this.frameH = Math.max(1, frameHeight);
    }

    /** Push a new scissor rect (intersected with the current top and clamped to frame). */
    public void push(int x, int y, int w, int h) {
        int[] r = new int[]{x, y, w, h};
        if (!stack.isEmpty()) r = intersect(stack.peekLast(), r);
        r = clampToFrame(r);
        stack.addLast(r);
        dl.add(DrawList.DrawCommand.setScissor(r[0], r[1], r[2], r[3]));
    }

    /** Pop; clears scissor when stack becomes empty, otherwise reapplies previous. */
    public void pop() {
        if (stack.isEmpty()) return;
        stack.removeLast();
        if (stack.isEmpty()) {
            dl.add(DrawList.DrawCommand.clearScissor());
        } else {
            int[] r = stack.peekLast();
            dl.add(DrawList.DrawCommand.setScissor(r[0], r[1], r[2], r[3]));
        }
    }

    private static int[] intersect(int[] a, int[] b) {
        int ax=a[0], ay=a[1], aw=a[2], ah=a[3];
        int bx=b[0], by=b[1], bw=b[2], bh=b[3];
        int x0 = Math.max(ax, bx);
        int y0 = Math.max(ay, by);
        int x1 = Math.min(ax + aw, bx + bw);
        int y1 = Math.min(ay + ah, by + bh);
        int w  = Math.max(0, x1 - x0);
        int h  = Math.max(0, y1 - y0);
        return new int[]{x0, y0, w, h};
    }

    private int[] clampToFrame(int[] r) {
        int x = Math.max(0, Math.min(r[0], frameW));
        int y = Math.max(0, Math.min(r[1], frameH));
        int x1 = Math.max(0, Math.min(x + Math.max(0, r[2]), frameW));
        int y1 = Math.max(0, Math.min(y + Math.max(0, r[3]), frameH));
        return new int[]{x, y, Math.max(0, x1 - x), Math.max(0, y1 - y)};
    }
}
