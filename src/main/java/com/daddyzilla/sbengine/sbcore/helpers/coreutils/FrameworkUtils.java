/**
 * ============================================================
 *  SBEngine – FrameworkUtils
 * ============================================================
 *  Layer: Helpers / CoreUtils
 *
 *  Purpose
 *  -------
 *  Centralized utility façade that aggregates all core helper
 *  functions into a single static class. Wraps world/screen math,
 *  camera utilities, color/alpha handling, tile operations, scene
 *  graph management, image helpers, and SBGraphics2D adapters.
 *  This class acts as the "Swiss Army knife" of SBCore, giving
 *  developers a unified entry point without importing dozens of
 *  individual helper classes.
 *
 *  What it provides
 *  ----------------
 *  • Simple point structs:
 *      - {@link PointI} (int x,y)
 *      - {@link PointF} (float x,y)
 *
 *  • World/Screen conversions:
 *      - worldToScreen / screenToWorld (int/float variants)
 *      - getScreenOffsetForWorldPoint
 *      - worldRectToScreenRect
 *
 *  • World-space helpers:
 *      - computeBoundsFromRenderables
 *      - computeFramingZoom
 *      - computeCenter
 *
 *  • Camera utilities:
 *      - clampZoom, safeZoom
 *      - setCenteredViewport
 *
 *  • Color/Alpha helpers:
 *      - clampOpacity, clamp8, hasAlpha
 *
 *  • Naming utilities:
 *      - cleanName (safe layer/object naming)
 *
 *  • Tile-layer helpers:
 *      - getTileSnapshot, isTileLayerEmpty, getTileSize
 *      - clearTileLayer, forEachTile
 *
 *  • Scene graph helpers:
 *      - cloneSceneGraph
 *      - getAllRenderables
 *      - setSceneGraphLayers
 *
 *  • Tile rendering:
 *      - renderTileSnapshot
 *      - computeTileLayerBounds
 *
 *  • Layer rendering/management:
 *      - renderLayer, renderLayerRaw
 *      - addLayer, removeLayer, setLayers
 *
 *  • Math & packing:
 *      - floorDiv
 *      - pack2i, unpackX, unpackY
 *
 *  • Image helpers:
 *      - scaleImageNN, applyOpacity, scaleAndApplyOpacityNN
 *      - copyImage, readARGB, writeARGB
 *
 *  • SBGraphics2D adapters:
 *      - drawImageAt, drawImageScaled
 *      - fillRoundRect, drawRoundRect
 *      - drawString
 *
 *  Usage
 *  -----
 *    // Instead of importing 5+ helpers, just use FrameworkUtils
 *    FrameworkUtils.clampZoom(cam, 0.1f, 10f);
 *    FrameworkUtils.renderTileSnapshot(g, cam, snapshot, tileSize);
 *    FrameworkUtils.scaleImageNN(img, 64, 64);
 *
 *  Rationale
 *  ---------
 *  Acts as a unified umbrella for all SBCore helper logic. While
 *  individual helpers remain available for modularity, this class
 *  reduces friction when building higher-level systems by keeping
 *  all common utilities in one place.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.helpers.coreutils;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayers.CoreTileLayer;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayerContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreRenderable2D;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreSceneGraph2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry.IntRect2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.util.List;
import java.util.Map;

public final class FrameworkUtils {

    private FrameworkUtils() {}

    /* ---------- simple point structs (unchanged) ---------- */
    public static final class PointI { public final int x, y; public PointI(int x,int y){this.x=x;this.y=y;} }
    public static final class PointF { public final float x,y; public PointF(float x,float y){this.x=x;this.y=y;} }

    /* ---------- World/Screen ---------- */
    public static PointI worldToScreen(float wx,float wy, CoreCameraContract cam,int sw,int sh){
        return WorldScreenUtils.worldToScreen(wx, wy, cam, sw, sh);
    }
    public static PointF screenToWorld(int sx,int sy, CoreCameraContract cam,int sw,int sh){
        return WorldScreenUtils.screenToWorld(sx, sy, cam, sw, sh);
    }
    public static PointF screenToWorld(CoreCameraContract cam,int sx,int sy){
        return WorldScreenUtils.screenToWorld(cam, sx, sy);
    }
    public static PointI getScreenOffsetForWorldPoint(CoreCameraContract cam,float dx,float dy){
        return WorldScreenUtils.getScreenOffsetForWorldPoint(cam, dx, dy);
    }
    public static IntRect2D worldRectToScreenRect(IntRect2D r, CoreCameraContract cam,int sw,int sh){
        return WorldScreenUtils.worldRectToScreenRect(r, cam, sw, sh);
    }
    public static PointF worldToScreenF(float wx,float wy, CoreCameraContract cam,int sw,int sh){
        return WorldScreenUtils.worldToScreenF(wx, wy, cam, sw, sh);
    }
    public static PointF worldToScreenF(float wx,float wy, CoreCameraContract cam){
        return WorldScreenUtils.worldToScreenF(wx, wy, cam);
    }

    /* ---------- World-space helpers ---------- */
    public static IntRect2D computeBoundsFromRenderables(List<CoreRenderable2D> rs){
        return WorldSpaceUtils.computeBoundsFromRenderables(rs);
    }
    public static float computeFramingZoom(int screenSize,float ww,float wh,float pad){
        return WorldSpaceUtils.computeFramingZoom(screenSize, ww, wh, pad);
    }
    public static float[] computeCenter(float l,float t,float w,float h){
        return WorldSpaceUtils.computeCenter(l, t, w, h);
    }

    /* ---------- Camera ---------- */
    public static void clampZoom(CoreCameraContract cam,float minZ,float maxZ){ CameraUtils.clampZoom(cam,minZ,maxZ); }
    public static float safeZoom(float z,float minZ,float maxZ){ return CameraUtils.safeZoom(z,minZ,maxZ); }
    public static void setCenteredViewport(CoreCameraContract cam,float cx,float cy,float z,float w,float h){
        CameraUtils.setCenteredViewport(cam,cx,cy,z,w,h);
    }

    /* ---------- Alpha/Color ---------- */
    public static float clampOpacity(float a){ return ColorAlphaUtils.clampOpacity(a); }
    public static int clamp8(int v){ return ColorAlphaUtils.clamp8(v); }
    public static boolean hasAlpha(int argb){ return ColorAlphaUtils.hasAlpha(argb); }

    /* ---------- Naming ---------- */
    public static String cleanName(String name,String fallback){ return NamingUtils.cleanName(name,fallback); }

    /* ---------- Tile-layer helpers ---------- */
    public static Map<CoreTileLayer.TileCoord,String> getTileSnapshot(CoreTileLayer l){ return TileLayerUtils.getTileSnapshot(l); }
    public static boolean isTileLayerEmpty(CoreTileLayer l){ return TileLayerUtils.isTileLayerEmpty(l); }
    public static int getTileSize(CoreTileLayer l){ return TileLayerUtils.getTileSize(l); }
    public static void clearTileLayer(CoreTileLayer l){ TileLayerUtils.clearTileLayer(l); }
    public static void forEachTile(CoreTileLayer l, TileLayerUtils.TileVisitor v){ TileLayerUtils.forEachTile(l,v); }

    /* ---------- Scene Graph ---------- */
    public static CoreSceneGraph2D cloneSceneGraph(CoreSceneGraph2D o){ return SceneGraphUtils.cloneSceneGraph(o); }
    public static List<CoreRenderable2D> getAllRenderables(CoreSceneGraph2D g){ return SceneGraphUtils.getAllRenderables(g); }
    public static void setSceneGraphLayers(CoreSceneGraph2D g,List<CoreLayerContract> nl){ SceneGraphUtils.setSceneGraphLayers(g,nl); }

    /* ---------- Tile rendering ---------- */
    public static void renderTileSnapshot(SBGraphics2D g, CoreCameraContract cam,
                                          Map<CoreTileLayer.TileCoord,String> snap,int tileSize){
        TileRenderUtils.renderTileSnapshot(g, cam, snap, tileSize);
    }
    public static IntRect2D computeTileLayerBounds(Map<CoreTileLayer.TileCoord,String> tiles,int tileSize){
        return TileRenderUtils.computeTileLayerBounds(tiles, tileSize);
    }

    /* ---------- Layer render ---------- */
    public static void renderLayer(CoreLayerContract l, SBGraphics2D g, CoreCameraContract cam){
        LayerRenderUtils.renderLayer(l,g,cam);
    }
    public static void renderLayerRaw(CoreLayerContract l, SBGraphics2D g, CoreCameraContract cam){
        LayerRenderUtils.renderLayerRaw(l,g,cam);
    }

    /* ---------- Layer mgmt shims ---------- */
    public static boolean addLayer(CoreRenderable2D c, CoreLayerContract l){ return LayerRenderUtils.addLayer(c,l); }
    public static boolean removeLayer(CoreRenderable2D c, CoreLayerContract l){ return LayerRenderUtils.removeLayer(c,l); }
    public static boolean setLayers(CoreRenderable2D c, List<CoreLayerContract> nl){ return LayerRenderUtils.setLayers(c,nl); }

    /* ---------- Math & packing ---------- */
    public static int floorDiv(int a,int b){ return MathPackUtils.floorDiv(a,b); }
    public static long pack2i(int x,int y){ return MathPackUtils.pack2i(x,y); }
    public static int unpackX(long k){ return MathPackUtils.unpackX(k); }
    public static int unpackY(long k){ return MathPackUtils.unpackY(k); }

    /* ---------- Image helpers ---------- */
    public static SBRawImage scaleImageNN(SBRawImage s,int nw,int nh){ return ImageUtils.scaleImageNN(s,nw,nh); }
    public static SBRawImage applyOpacity(SBRawImage s,float op){ return ImageUtils.applyOpacity(s,op); }
    public static SBRawImage scaleAndApplyOpacityNN(SBRawImage s,int nw,int nh,float op){ return ImageUtils.scaleAndApplyOpacityNN(s,nw,nh,op); }
    public static SBRawImage copyImage(SBRawImage s){ return ImageUtils.copyImage(s); }
    public static int readARGB(SBRawImage img,int x,int y){ return ImageUtils.readARGB(img,x,y); }
    public static void writeARGB(SBRawImage img,int x,int y,int argb){ ImageUtils.writeARGB(img,x,y,argb); }

    /* ---------- SBGraphics2D adapters ---------- */
    public static boolean drawImageAt(SBGraphics2D g,SBRawImage i,int x,int y){ return GraphicsAdapters.drawImageAt(g,i,x,y); }
    public static boolean drawImageScaled(SBGraphics2D g,SBRawImage i,int x,int y,int w,int h){ return GraphicsAdapters.drawImageScaled(g,i,x,y,w,h); }
    public static boolean fillRoundRect(SBGraphics2D g,int x,int y,int w,int h,int aw,int ah){ return GraphicsAdapters.fillRoundRect(g,x,y,w,h,aw,ah); }
    public static boolean drawRoundRect(SBGraphics2D g,int x,int y,int w,int h,int aw,int ah){ return GraphicsAdapters.drawRoundRect(g,x,y,w,h,aw,ah); }
    public static boolean drawString(SBGraphics2D g,String t,int x,int y){ return GraphicsAdapters.drawString(g,t,x,y); }
}

