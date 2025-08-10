package com.daddyzilla.sbengine.modules.viewport.vpcore;

public class VPConfig {
    private int width = 800;
    private int height = 600;
    private boolean headless = true;
    private boolean useSB2DCanvas = false;  // ✅ New flag

    public VPConfig() {}

    public VPConfig(int width, int height, boolean headless) {
        this.width = width;
        this.height = height;
        this.headless = headless;
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public boolean isHeadless() { return headless; }
    public boolean useSB2DCanvas() { return useSB2DCanvas; }  // ✅ Getter

    public void setWidth(int width) { this.width = width; }
    public void setHeight(int height) { this.height = height; }
    public void setHeadless(boolean headless) { this.headless = headless; }
    public void setUseSB2DCanvas(boolean useSB2DCanvas) { this.useSB2DCanvas = useSB2DCanvas; }  // ✅ Setter
}
