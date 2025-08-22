/**
 * ============================================================
 *  SBEngine – GraphicsAdapters
 * ============================================================
 *  Layer: Helpers / CoreUtils
 *
 *  Purpose
 *  -------
 *  Provides reflection-based adapters for common SBGraphics2D
 *  operations. Ensures compatibility across multiple backends
 *  or subclasses that may expose slightly different method names
 *  (e.g. `drawImage`, `blit`, `putImage`, `fillRoundedRect`).
 *
 *  What it provides
 *  ----------------
 *  • Image drawing:
 *      - {@link #drawImageAt(SBGraphics2D, SBRawImage, int, int)}  
 *        Draws an image at (x,y), trying several candidate method names.  
 *      - {@link #drawImageScaled(SBGraphics2D, SBRawImage, int, int, int, int)}  
 *        Draws an image scaled to a rectangle (x,y,w,h).
 *
 *  • Rounded rectangles:
 *      - {@link #fillRoundRect(SBGraphics2D, int, int, int, int, int, int)}  
 *        Fills a rounded rectangle, falling back to {@code fillRect}.  
 *      - {@link #drawRoundRect(SBGraphics2D, int, int, int, int, int, int)}  
 *        Draws a rounded rectangle, falling back to {@code drawRect}.
 *
 *  • Text rendering:
 *      - {@link #drawString(SBGraphics2D, String, int, int)}  
 *        Draws text at (x,y), trying alternate names like `drawText` or `text`.
 *
 *  Internals
 *  ---------
 *  • Uses {@link #tryCall(Class, Object, String, Class[], Object...)} to probe
 *    candidate method signatures reflectively.  
 *  • Returns {@code true} if a method was successfully invoked, {@code false}
 *    otherwise.  
 *  • Safe against missing methods; gracefully falls back to defaults.
 *
 *  Usage
 *  -----
 *    GraphicsAdapters.drawImageAt(g, sprite, 100, 200);
 *    GraphicsAdapters.fillRoundRect(g, 10, 10, 80, 40, 8, 8);
 *    GraphicsAdapters.drawString(g, "Hello", 50, 50);
 *
 *  Rationale
 *  ---------
 *  Abstracts away small inconsistencies across rendering backends
 *  or versions of {@link SBGraphics2D}. This makes higher-level
 *  code resilient to API drift and reduces duplication of
 *  compatibility logic throughout the engine.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.helpers.coreutils;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.lang.reflect.Method;

public final class GraphicsAdapters {
    private GraphicsAdapters(){}

    public static boolean drawImageAt(SBGraphics2D g,SBRawImage img,int x,int y){
        if (g==null || img==null) return false;
        Class<?> gc=g.getClass();
        if (tryCall(gc,g,"drawImage", new Class<?>[]{img.getClass(),int.class,int.class}, img,x,y)) return true;
        if (tryCall(gc,g,"drawImage", new Class<?>[]{SBRawImage.class,int.class,int.class}, img,x,y)) return true;
        if (tryCall(gc,g,"blit",      new Class<?>[]{img.getClass(),int.class,int.class}, img,x,y)) return true;
        if (tryCall(gc,g,"draw",      new Class<?>[]{img.getClass(),int.class,int.class}, img,x,y)) return true;
        if (tryCall(gc,g,"image",     new Class<?>[]{img.getClass(),int.class,int.class}, img,x,y)) return true;
        if (tryCall(gc,g,"putImage",  new Class<?>[]{img.getClass(),int.class,int.class}, img,x,y)) return true;
        return false;
    }

    public static boolean drawImageScaled(SBGraphics2D g,SBRawImage img,int x,int y,int w,int h){
        if (g==null || img==null) return false;
        Class<?> gc=g.getClass();
        if (tryCall(gc,g,"drawImage", new Class<?>[]{img.getClass(),int.class,int.class,int.class,int.class}, img,x,y,w,h)) return true;
        if (tryCall(gc,g,"drawImage", new Class<?>[]{SBRawImage.class,int.class,int.class,int.class,int.class}, img,x,y,w,h)) return true;
        if (tryCall(gc,g,"blit",      new Class<?>[]{img.getClass(),int.class,int.class,int.class,int.class}, img,x,y,w,h)) return true;
        if (tryCall(gc,g,"draw",      new Class<?>[]{img.getClass(),int.class,int.class,int.class,int.class}, img,x,y,w,h)) return true;
        if (tryCall(gc,g,"putImage",  new Class<?>[]{img.getClass(),int.class,int.class,int.class,int.class}, img,x,y,w,h)) return true;
        return false;
    }

    public static boolean fillRoundRect(SBGraphics2D g,int x,int y,int w,int h,int arcW,int arcH){
        if (g==null) return false;
        Class<?> gc=g.getClass();
        if (tryCall(gc,g,"fillRoundRect", new Class<?>[]{int.class,int.class,int.class,int.class,int.class,int.class}, x,y,w,h,arcW,arcH)) return true;
        if (tryCall(gc,g,"fillRoundedRect", new Class<?>[]{int.class,int.class,int.class,int.class,int.class,int.class}, x,y,w,h,arcW,arcH)) return true;
        if (tryCall(gc,g,"fillRRect", new Class<?>[]{int.class,int.class,int.class,int.class,int.class,int.class}, x,y,w,h,arcW,arcH)) return true;
        // fallback
        g.fillRect(x,y,w,h);
        return true;
    }

    public static boolean drawRoundRect(SBGraphics2D g,int x,int y,int w,int h,int arcW,int arcH){
        if (g==null) return false;
        Class<?> gc=g.getClass();
        if (tryCall(gc,g,"drawRoundRect", new Class<?>[]{int.class,int.class,int.class,int.class,int.class,int.class}, x,y,w,h,arcW,arcH)) return true;
        if (tryCall(gc,g,"drawRoundedRect", new Class<?>[]{int.class,int.class,int.class,int.class,int.class,int.class}, x,y,w,h,arcW,arcH)) return true;
        if (tryCall(gc,g,"drawRRect", new Class<?>[]{int.class,int.class,int.class,int.class,int.class,int.class}, x,y,w,h,arcW,arcH)) return true;
        // fallback
        g.drawRect(x,y,w,h);
        return true;
    }

    public static boolean drawString(SBGraphics2D g,String text,int x,int y){
        if (g==null || text==null) return false;
        Class<?> gc=g.getClass();
        if (tryCall(gc,g,"drawString", new Class<?>[]{String.class,int.class,int.class}, text,x,y)) return true;
        if (tryCall(gc,g,"drawText",   new Class<?>[]{String.class,int.class,int.class}, text,x,y)) return true;
        if (tryCall(gc,g,"text",       new Class<?>[]{String.class,int.class,int.class}, text,x,y)) return true;
        return false;
    }

    private static boolean tryCall(Class<?> cls,Object target,String name,Class<?>[] sig,Object...args){
        try{ Method m=cls.getMethod(name, sig); m.setAccessible(true); m.invoke(target,args); return true; }
        catch(Throwable ignore){ return false; }
    }
}
