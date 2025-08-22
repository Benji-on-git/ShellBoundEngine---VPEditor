package com.daddyzilla.sbengine.sbcore.services.sbgpu.platform.windows;

import static com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBDrawAccess.*;

import com.daddyzilla.sbengine.sbcore.services.sbgpu.gpurenderers.SBGPUBackend;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.commands.ClearCommand;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.commands.DrawLineCommand;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.commands.FillRectCommand;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBDrawCommand;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBDrawList;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBPixelPresenter;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.systemcolor.ColorObject;

public final class SBGPUBackendWindows implements SBGPUBackend {

    private long hwnd;
    private int width, height;
    private int[] backbuffer;

    private SBPixelPresenter presenter;

    private static final ColorObject DEFAULT_DRAW_COLOR = ColorObject.rgb(255, 255, 255);

    public SBGPUBackendWindows() { }

    public SBGPUBackendWindows(long nativeWindowHandle) {
        this.hwnd = nativeWindowHandle;
    }

    public SBGPUBackendWindows(SBPixelPresenter presenter) {
        this.presenter = presenter;
    }

    public SBGPUBackendWindows(long nativeWindowHandle, SBPixelPresenter presenter) {
        this.hwnd = nativeWindowHandle;
        this.presenter = presenter;
    }

    public void setPresenter(SBPixelPresenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void initContext(long nativeWindowHandle, int initialWidth, int initialHeight) {
        this.hwnd = nativeWindowHandle;
        resize(Math.max(1, initialWidth), Math.max(1, initialHeight));
    }

    @Override
    public void resize(int newWidth, int newHeight) {
        if (newWidth <= 0 || newHeight <= 0) return;
        this.width = newWidth;
        this.height = newHeight;
        this.backbuffer = new int[width * height];
    }

    @Override
    public void submit(SBDrawList drawList) {
        if (backbuffer == null || backbuffer.length != width * height) {
            backbuffer = new int[width * height];
        }

        // Default clear if no explicit ClearCommand is issued (dark gray).
        clearBuffer(ColorObject.rgb(32, 32, 32).argb());

        for (SBDrawCommand base : drawList.commands()) {
            if (base instanceof ClearCommand c) {
                clearBuffer(c.color().argb());

            } else if (base instanceof FillRectCommand rc) {
                var r = rect(rc);
                int argb = r.colorOr(DEFAULT_DRAW_COLOR).argb();
                fillRectClipped((int) r.x(), (int) r.y(), (int) r.width(), (int) r.height(), argb);

            } else if (base instanceof DrawLineCommand lc) {
                var l = line(lc);
                int argb = l.colorOr(DEFAULT_DRAW_COLOR).argb();
                drawLineClipped((int) l.x0(), (int) l.y0(), (int) l.x1(), (int) l.y1(), argb);
            }
            // else if (base instanceof DrawImageCommand img) { /* TODO: blit */ }
            // else if (base instanceof SetStateCommand st)   { /* TODO: state */ }
        }
    }

    @Override
    public void present() {
        if (presenter != null && backbuffer != null) {
            // Zero-copy: wrap our existing backbuffer directly.
            presenter.present(SBRawImage.wrap(width, height, backbuffer));
        }
    }

    @Override
    public void dispose() {
        backbuffer = null;
    }

    // ---- Software raster helpers -------------------------------------------------

    private void clearBuffer(int argb) {
        final int n = width * height;
        for (int i = 0; i < n; i++) backbuffer[i] = argb;
    }

    private void putPixel(int x, int y, int argb) {
        if (x < 0 || y < 0 || x >= width || y >= height) return;
        backbuffer[y * width + x] = argb;
    }

    private void fillRectClipped(int x, int y, int w, int h, int argb) {
        if (w <= 0 || h <= 0) return;
        int x0 = Math.max(0, x);
        int y0 = Math.max(0, y);
        int x1 = Math.min(width, x + w);
        int y1 = Math.min(height, y + h);
        if (x0 >= x1 || y0 >= y1) return;

        int rowSpan = x1 - x0;
        int idx = y0 * width + x0;
        for (int yy = y0; yy < y1; yy++) {
            for (int xx = 0; xx < rowSpan; xx++) {
                backbuffer[idx + xx] = argb;
            }
            idx += width;
        }
    }

    private void drawLineClipped(int x0, int y0, int x1, int y1, int argb) {
        int dx = Math.abs(x1 - x0), sx = x0 < x1 ? 1 : -1;
        int dy = -Math.abs(y1 - y0), sy = y0 < y1 ? 1 : -1;
        int err = dx + dy;

        int cx = x0, cy = y0;
        for (;;) {
            putPixel(cx, cy, argb);
            if (cx == x1 && cy == y1) break;
            int e2 = 2 * err;
            if (e2 >= dy) { err += dy; cx += sx; }
            if (e2 <= dx) { err += dx; cy += sy; }
        }
    }

    // ---- Optional getters --------------------------------------------------------

    public long getNativeHandle() { return hwnd; }
    public int[] getBackbuffer()  { return backbuffer; }
    public int getWidth()         { return width; }
    public int getHeight()        { return height; }
}
