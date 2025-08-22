/**
 * ============================================================
 *  SBEngine – RendererInterface
 * ============================================================
 *  Layer: Frameworks / CoreInterfaces
 *
 *  Purpose
 *  -------
 *  Defines the minimal rendering contract for SBEngine’s core.
 *  Provides a backend-agnostic API for drawing images, shapes,
 *  and text into {@link SBRawImage} buffers without referencing
 *  UI or editor-specific classes.
 *
 *  What it defines
 *  ---------------
 *  • {@link #drawImage(SBRawImage, SBRawImage, int, int, int, int)}  
 *    Draws an image into a destination buffer at a given rectangle.
 *
 *  • {@link #fillRect(SBRawImage, int, int, int, int, int)}  
 *    Fills a rectangle region in the destination buffer with a solid color.  
 *    Color is provided as ARGB integer (0xAARRGGBB).
 *
 *  • {@link #drawText(SBRawImage, int, int, String, int, int)}  
 *    Renders text into the destination buffer at a given position.  
 *    Accepts ARGB color and a scale multiplier for pixel sizing.
 *
 *  Usage
 *  -----
 *  Implementations of this interface are registered in the engine
 *  (e.g. during bootstrap) and resolved by subsystems or scripts:
 *
 *    RendererInterface r = accessManager.resolve(RendererInterface.class);
 *    r.fillRect(backbuffer, 0, 0, 800, 600, 0xFF000000);
 *    r.drawText(backbuffer, 20, 40, "Hello", 0xFFFFFFFF, 2);
 *
 *  When to implement
 *  -----------------
 *  • Software or hardware backends (software rasterizer, GPU layer).  
 *  • Specialized rendering paths (thumbnail generator, headless tests).  
 *  • Editor/runtime modules needing custom draw pipelines.
 *
 *  Rationale
 *  ---------
 *  Establishes a stable, minimal rendering surface that the rest
 *  of SBEngine can rely on. Keeps all higher-level systems
 *  (layers, overlays, tools, facades) decoupled from backend
 *  details and external libraries.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.frameworks.coreinterfaces;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;

public interface RendererInterface {
    void drawImage(SBRawImage dst, SBRawImage img, int x, int y, int w, int h);
    void fillRect (SBRawImage dst, int x, int y, int w, int h, int argb);
    void drawText (SBRawImage dst, int x, int y, String text, int argb, int scale);
}
