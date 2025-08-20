package com.daddyzilla.sbengine.modules.viewport.vpcore;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.Renderable;

/**
 * Rendering back-end contract.
 * <ul>
 *   <li>{@code render(state)} – simplest, no overlays</li>
 *   <li>{@code render(state, overlays…)} – 0‒n overlay renderables</li>
 * </ul>
 */
public interface RenderPass {

    /** Initialise window / context / buffers. */
    void init(VPConfig config);

    /** Render a frame with optional overlay renderables (grid, axis, guides…). */
    void render(VPState state, Renderable... overlays);

    /** Convenience method when you have no overlays. */
    void render(VPState state);

    /** Free resources and shut down. */
    void shutdown();
}
