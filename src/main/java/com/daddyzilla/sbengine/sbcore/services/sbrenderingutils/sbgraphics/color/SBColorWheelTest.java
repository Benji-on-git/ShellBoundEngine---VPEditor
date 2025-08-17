package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.color;

public class SBColorWheelTest {
    
public static void main(String[] args) {
        // Generate a color wheel image
        int diameter = 512;
        SBColorRawImage image = SBColorWheelRenderer.generateColorWheel(diameter);

        // Confirm some pixels
        System.out.println("Image size: " + image.getWidth() + " x " + image.getHeight());
        System.out.printf("Pixel at center: 0x%08X\n", image.getPixel(diameter / 2, diameter / 2));
        System.out.printf("Pixel at edge (top): 0x%08X\n", image.getPixel(diameter / 2, 0));

        // Optional: Dump entire pixel matrix, or export (future feature)
        // For now this just ensures image logic works.
    }
}