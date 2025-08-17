package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.color;

public class SBColorWheelRenderer {

    /**
     * Generates an HSV-based circular color wheel image.
     *
     * @param diameter The width/height of the color wheel in pixels
     * @return A new SBRawImage representing the color wheel
     */
    public static SBColorRawImage generateColorWheel(int diameter) {
        SBColorRawImage image = new SBColorRawImage(diameter, diameter);

        int cx = diameter / 2;
        int cy = diameter / 2;
        int radius = diameter / 2;

        for (int y = 0; y < diameter; y++) {
            for (int x = 0; x < diameter; x++) {
                int dx = x - cx;
                int dy = y - cy;
                double distance = Math.sqrt(dx * dx + dy * dy);

                if (distance <= radius) {
                    double angle = Math.atan2(dy, dx); // radians
                    float hue = (float) Math.toDegrees(angle);
                    if (hue < 0) hue += 360f;

                    float saturation = (float) (distance / radius);
                    float value = 1.0f;

                    int rgb = hsvToRgb(hue, saturation, value);
                    image.setPixel(x, y, rgb);
                } else {
                    image.setPixel(x, y, 0x00000000); // transparent
                }
            }
        }

        return image;
    }

    /**
     * Converts HSV to packed ARGB format (alpha 255).
     */
    private static int hsvToRgb(float hue, float sat, float val) {
        int r, g, b;

        int i = (int) Math.floor(hue / 60f) % 6;
        float f = (hue / 60f) - i;
        float p = val * (1f - sat);
        float q = val * (1f - f * sat);
        float t = val * (1f - (1f - f) * sat);

        switch (i) {
            case 0 -> {
                r = Math.round(255 * val);
                g = Math.round(255 * t);
                b = Math.round(255 * p);
            }
            case 1 -> {
                r = Math.round(255 * q);
                g = Math.round(255 * val);
                b = Math.round(255 * p);
            }
            case 2 -> {
                r = Math.round(255 * p);
                g = Math.round(255 * val);
                b = Math.round(255 * t);
            }
            case 3 -> {
                r = Math.round(255 * p);
                g = Math.round(255 * q);
                b = Math.round(255 * val);
            }
            case 4 -> {
                r = Math.round(255 * t);
                g = Math.round(255 * p);
                b = Math.round(255 * val);
            }
            case 5 -> {
                r = Math.round(255 * val);
                g = Math.round(255 * p);
                b = Math.round(255 * q);
            }
            default -> {
                r = g = b = 0;
            }
        }

        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
}
