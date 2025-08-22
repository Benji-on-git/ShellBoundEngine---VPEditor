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
