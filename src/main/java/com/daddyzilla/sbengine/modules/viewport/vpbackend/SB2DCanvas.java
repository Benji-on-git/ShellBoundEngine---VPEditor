package com.daddyzilla.sbengine.modules.viewport.vpbackend;

import com.daddyzilla.sbengine.modules.viewport.vpcamera.Camera;
import com.daddyzilla.sbengine.modules.viewport.vpcore.RenderPass;
import com.daddyzilla.sbengine.modules.viewport.vpcore.VPConfig;
import com.daddyzilla.sbengine.modules.viewport.vpcore.VPState;
import com.daddyzilla.sbengine.modules.viewport.vpcore.VPLayer;
import com.daddyzilla.sbengine.modules.viewport.vpcore.pipelinemanagers.CanvasRenderPipeline;
import com.daddyzilla.sbengine.modules.viewport.vpcore.pipelinemanagers.CanvasRenderSettings;
import com.daddyzilla.sbengine.modules.viewport.vpcore.pipelinemanagers.ViewportRedrawer;
import com.daddyzilla.sbengine.modules.viewport.vpcore.pipelinemanagers.ViewportRedrawer.FramePlan;
import com.daddyzilla.sbengine.modules.viewport.vprenderer.Renderable;
import com.daddyzilla.sbengine.modules.viewport.vprenderer.SceneGraph;
import com.daddyzilla.sbengine.modules.viewport.vptoolsystem.EditorToolManager;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

/**
 * SBEngine-native viewport orchestrator (AWT-free).
 * - Manages an SBRawImage framebuffer
 * - Drives CanvasRenderPipeline (AWT-free)
 * - Cooperates with ViewportRedrawer for dirty-rect updates
 *
 * NOTE: No Swing/JPanel/BufferedImage/Color anywhere.
 */
public class SB2DCanvas implements RenderPass {

    // Scaling modes (no AWT hints)
    public enum InterpolationMode {
        NEAREST, BILINEAR, BICUBIC, LANCZOS
    }

    private SceneGraph sceneGraph;
    private Camera camera;
    private EditorToolManager toolManager;

    private SBRawImage framebuffer;
    private boolean dirty = true;
    private Renderable[] overlays = new Renderable[0];

    // settings passed to the pipeline
    private InterpolationMode currentInterpolation = InterpolationMode.NEAREST;
    private boolean pixelSnapEnabled = true;
    private boolean halfPixelAlignment = false; // default OFF for crisp 1px grid/axes
    private int backgroundARGB = 0xFF3C3C3C; // default dark gray

    // pipeline + automatic redraw policy
    private final CanvasRenderPipeline pipeline = new CanvasRenderPipeline();
    private final ViewportRedrawer redrawer = new ViewportRedrawer();

    // Safety cap: prevents absurd allocations even before SBRawImage checks.
    private static final int MAX_DIM = 16384; // tune as needed

    public SB2DCanvas() { }

    // ---- Wiring ----
    public void setSceneGraph(SceneGraph graph) { this.sceneGraph = graph; }
    public void setCamera(Camera camera) { this.camera = camera; }
    public void setToolManager(EditorToolManager toolManager) { this.toolManager = toolManager; }

    // ---- Appearance / quality ----
    public void setInterpolationMode(InterpolationMode mode) {
        if (mode != null) { this.currentInterpolation = mode; markDirty(); }
    }
    public InterpolationMode getInterpolationMode() { return currentInterpolation; }

    public void setPixelSnappingEnabled(boolean enabled) { this.pixelSnapEnabled = enabled; markDirty(); }
    public boolean isPixelSnappingEnabled() { return pixelSnapEnabled; }

    public void setHalfPixelAlignment(boolean enabled) { this.halfPixelAlignment = enabled; markDirty(); }
    public boolean isHalfPixelAlignment() { return halfPixelAlignment; }

    public void setBackgroundARGB(int argb) { this.backgroundARGB = argb; markDirty(); }
    public int  getBackgroundARGB() { return backgroundARGB; }

    // ---- Dirty-rect API (automatic policy) ----
    /** Enable/disable dirty-rect optimization globally (full redraw when disabled). */
    public void setDirtyRectanglesEnabled(boolean enabled) {
        redrawer.setEnabled(enabled);
        markDirty(); // force a clean full frame after mode change
    }
    public boolean isDirtyRectanglesEnabled() { return redrawer.isEnabled(); }

    /** Mark a screen-space region as dirty (tools/layers call this). */
    public void markDirtyRegion(int x, int y, int w, int h) {
        redrawer.addDirtyRegion(x, y, w, h);
        dirty = true;
    }

    /** Force a full redraw next frame (quality toggles, resize, etc.). */
    public void markDirty(){
        redrawer.forceFullRedraw();
        this.dirty = true;
    }

    private CanvasRenderSettings makeSettings() {
        CanvasRenderSettings.InterpolationMode m = switch (currentInterpolation) {
            case NEAREST -> CanvasRenderSettings.InterpolationMode.NEAREST;
            case BILINEAR -> CanvasRenderSettings.InterpolationMode.BILINEAR;
            case BICUBIC -> CanvasRenderSettings.InterpolationMode.BICUBIC;
            case LANCZOS -> CanvasRenderSettings.InterpolationMode.LANCZOS;
        };
        // textAntialiasHint ignored in AWT-free mode (pass null)
        return new CanvasRenderSettings(
                m,
                null,
                pixelSnapEnabled,
                halfPixelAlignment
        );
    }

    public void renderNow() {
        if (sceneGraph == null || camera == null || framebuffer == null) return;

        // Decide full vs partial this frame
        FramePlan plan = redrawer.planFrame(camera);

        CanvasRenderPipeline.IntRect clip = (!plan.full)
                ? new CanvasRenderPipeline.IntRect(plan.clip.x, plan.clip.y, plan.clip.w, plan.clip.h)
                : null;

        // Background clear (redundant with pipeline's clear but harmless; keep to be explicit)
        SBGraphics2D g = framebuffer.createGraphics();
        if (clip == null) {
            g.setColor(backgroundARGB);
            g.fillRect(0, 0, framebuffer.getWidth(), framebuffer.getHeight());
        } else {
            g.setColor(backgroundARGB);
            g.fillRect(clip.x, clip.y, clip.w, clip.h);
        }

        pipeline.renderTo(
                framebuffer,
                camera,
                sceneGraph,
                overlays,
                toolManager,
                backgroundARGB,
                makeSettings(),
                clip
        );

        redrawer.frameRendered();
        dirty = false;
    }

    // ---- Renderer interface ----

    @Override
    public void render(VPState state, Renderable... overlays) {
        this.overlays = (overlays != null) ? overlays : new Renderable[0];
        if (isDirty()) {
            renderNow();
        }
    }

    @Override
    public void render(VPState state) {
        this.overlays = new Renderable[0];
        if (isDirty()) {
            renderNow();
        }
    }

    @Override
    public void init(VPConfig config) {
        resize(config.getWidth(), config.getHeight());
        this.halfPixelAlignment = false; // prevent 1px/2px wobble
        markDirty();
    }

    @Override
    public void shutdown() {
        framebuffer = null;
        sceneGraph = null;
        camera = null;
        toolManager = null;
        overlays = null;
    }

    // ---- Framebuffer mgmt ----
    public void resize(int w, int h) {
        // Clamp safely; avoid zero/negative and absurd sizes.
        int cw = clampDim(w);
        int ch = clampDim(h);

        // If minimized or invalid, drop framebuffer.
        if (cw <= 0 || ch <= 0) {
            framebuffer = null;
            return;
        }

        // No-op if unchanged
        if (framebuffer != null && framebuffer.getWidth() == cw && framebuffer.getHeight() == ch) {
            if (camera != null) camera.setViewportSize(cw, ch);
            return;
        }

        // Allocate (SBRawImage does its own overflow checks, too)
        framebuffer = new SBRawImage(cw, ch, backgroundARGB);
        markDirty();

        if (camera != null) camera.setViewportSize(cw, ch);
    }

    private int clampDim(int d) {
        if (d <= 0) return 0;                  // allows us to null framebuffer on minimize
        if (d > MAX_DIM) return MAX_DIM;       // safety cap
        return d;
    }

    /** Returns the current framebuffer (caller can display/save it). */
    public SBRawImage getFrame() { return framebuffer; }

    /** True if a new render is needed. */
    public boolean isDirty() { return dirty; }

    // ======== Thumbnails via SBGraphics2D (AWT-free) ========

    /**
     * Render a layer thumbnail using the engine-native pipeline into SBRawImage.
     */
    public SBRawImage renderLayerThumbnail(VPLayer layer, Camera cam, int thumbPx) {
        if (layer == null || cam == null || thumbPx <= 0) {
            throw new IllegalArgumentException("Invalid args for renderLayerThumbnail");
        }
        SBRawImage img = new SBRawImage(thumbPx, thumbPx, backgroundARGB);
        SBGraphics2D g = img.createGraphics();
        layer.renderRaw(g, cam); // layer default will fallback internally if still using AWT
        return img;
    }
}
