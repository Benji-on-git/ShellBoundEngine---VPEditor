package com.daddyzilla.sbengine.sbcore.services.sbgpu.gpurenderers;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBDrawList;

public class SBSpriteBatcher {

    /**
     * Renders a draw list into a backbuffer in ARGB format.
     * This is a software fallback for GPU backends.
     */
    public void renderToBuffer(SBDrawList drawList, int[] backbuffer, int width, int height) {
        if (drawList == null || backbuffer == null) return;

        // Clear buffer to a dark gray
        int clearColor = 0xFF202020;
        for (int i = 0; i < backbuffer.length; i++) {
            backbuffer[i] = clearColor;
        }

        // Loop through all draw commands
        for (SBDrawList.DrawCommand cmd : drawList.getCommands()) {
            // Simple bounds check
            int startX = Math.max(0, cmd.x);
            int startY = Math.max(0, cmd.y);
            int endX = Math.min(width, cmd.x + cmd.width);
            int endY = Math.min(height, cmd.y + cmd.height);

            int color = cmd.color; // ARGB int
            for (int y = startY; y < endY; y++) {
                int rowIndex = y * width;
                for (int x = startX; x < endX; x++) {
                    backbuffer[rowIndex + x] = color;
                }
            }
        }
    }
}
