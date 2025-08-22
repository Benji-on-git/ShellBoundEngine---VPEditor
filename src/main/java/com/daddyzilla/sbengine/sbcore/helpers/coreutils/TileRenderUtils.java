package com.daddyzilla.sbengine.sbcore.helpers.coreutils;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayers.CoreTileLayer;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry.IntRect2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.util.Map;

public final class TileRenderUtils {
    private TileRenderUtils(){}

    public static void renderTileSnapshot(SBGraphics2D g, CoreCameraContract cam,
                                          Map<CoreTileLayer.TileCoord,String> snap,int tileSize){
        int screenW=(int)cam.getViewportWidth(), screenH=(int)cam.getViewportHeight();
        if (screenW<=0 || screenH<=0) return;
        float cx=cam.getX(), cy=cam.getY(), z=cam.getZoom(), eps=1e-4f;

        for (Map.Entry<CoreTileLayer.TileCoord,String> e: snap.entrySet()){
            var p=e.getKey(); String id=e.getValue();
            float x0=p.x*(float)tileSize, y0=p.y*(float)tileSize, x1=x0+tileSize, y1=y0+tileSize;
            int sx0=(int)Math.floor((x0-cx)*z+screenW*0.5f+eps),
                sy0=(int)Math.floor((y0-cy)*z+screenH*0.5f+eps),
                sx1=(int)Math.floor((x1-cx)*z+screenW*0.5f+eps),
                sy1=(int)Math.floor((y1-cy)*z+screenH*0.5f+eps);
            int w=sx1-sx0, h=sy1-sy0;
            if (w<=0 || h<=0) continue;
            if (sx1<=0 || sy1<=0 || sx0>=screenW || sy0>=screenH) continue;

            int color = "grass".equals(id) ? 0xFF50C878 : 0xFFD3D3D3;
            g.setColor(color).fillRect(sx0, sy0, w, h);
        }
    }

    public static IntRect2D computeTileLayerBounds(Map<CoreTileLayer.TileCoord,String> tiles,int tileSize){
        if (tiles.isEmpty()) return new IntRect2D(0,0,0,0);
        int minTX=Integer.MAX_VALUE, minTY=Integer.MAX_VALUE, maxTX=Integer.MIN_VALUE, maxTY=Integer.MIN_VALUE;
        for (CoreTileLayer.TileCoord p: tiles.keySet()){
            if (p.x<minTX) minTX=p.x; if (p.y<minTY) minTY=p.y;
            if (p.x>maxTX) maxTX=p.x; if (p.y>maxTY) maxTY=p.y;
        }
        int x=minTX*tileSize, y=minTY*tileSize,
            w=(maxTX-minTX+1)*tileSize, h=(maxTY-minTY+1)*tileSize;
        return new IntRect2D(x,y,w,h);
    }
}
