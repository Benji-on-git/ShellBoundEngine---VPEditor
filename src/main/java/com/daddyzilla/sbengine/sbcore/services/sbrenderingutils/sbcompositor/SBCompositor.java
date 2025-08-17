package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor;

public class SBCompositor {

    /** Kept for compatibility; currently a no-op. */
    public SBCompositor installDefaultPasses() {
        return this;
    }

    /** Minimal render so CompositorRig.renderAndPresent(...) can call it. */
    public void render(SBCompositorContext ctx) {
        if (ctx == null) return;

        final int deviceW = Math.max(1, ctx.getLogicalWidth()  * ctx.getDeviceScaleX());
        final int deviceH = Math.max(1, ctx.getLogicalHeight() * ctx.getDeviceScaleY());

        ctx.getCanvas().resize(deviceW, deviceH);

        var g = ctx.getCanvas().createGraphics();
        g.setColor(ctx.getClearARGB());
        g.fillRect(0, 0, deviceW, deviceH);

        // later: iterate real passes here
    }
}
