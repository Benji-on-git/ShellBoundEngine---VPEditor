package com.daddyzilla.sbengine.sbcore.helpers.coreutils;

import com.daddyzilla.sbengine.sbcore.frameworks.corelayers.CoreTileLayer;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

public final class TileLayerUtils {
    private TileLayerUtils(){}

    @FunctionalInterface
    public interface TileVisitor { void accept(int tileX,int tileY,String tileId); }

    @SuppressWarnings({"unchecked","rawtypes"})
    public static Map<CoreTileLayer.TileCoord,String> getTileSnapshot(CoreTileLayer layer){
        if (layer==null) return java.util.Collections.emptyMap();
        try{
            Method m=layer.getClass().getMethod("getSnapshot");
            Object r=m.invoke(layer);
            if (r instanceof Map<?,?> map) return new HashMap<>((Map)map);
        }catch(Throwable ignore){}
        try{
            Method m=layer.getClass().getMethod("getAllTiles");
            Object r=m.invoke(layer);
            if (r instanceof Map<?,?> map) return new HashMap<>((Map)map);
        }catch(Throwable ignore){}
        return new HashMap<>();
    }

    public static boolean isTileLayerEmpty(CoreTileLayer l){ return getTileSnapshot(l).isEmpty(); }

    public static int getTileSize(CoreTileLayer l){
        if (l==null) return 0;
        try{
            Method m=l.getClass().getMethod("getTileSize");
            Object v=m.invoke(l);
            if (v instanceof Integer i) return i;
        }catch(Throwable ignore){}
        return 0;
    }

    @SuppressWarnings("rawtypes")
    public static void clearTileLayer(CoreTileLayer l){
        if (l==null) return;
        try{
            Method clear=l.getClass().getMethod("clear");
            clear.invoke(l); return;
        }catch(Throwable ignore){}
        Map snap=getTileSnapshot(l);
        if (snap.isEmpty()) return;
        try{
            Method rm=l.getClass().getMethod("removeTile", int.class,int.class);
            for (Object eObj: snap.entrySet()){
                Map.Entry<?,?> e=(Map.Entry<?,?>) eObj;
                Object k=e.getKey();
                if (k instanceof CoreTileLayer.TileCoord p){
                    rm.invoke(l, p.x, p.y);
                }
            }
        }catch(Throwable ignore){}
    }

    public static void forEachTile(CoreTileLayer l, TileVisitor v){
        if (l==null || v==null) return;
        Map<CoreTileLayer.TileCoord,String> snap=getTileSnapshot(l);
        for (Map.Entry<CoreTileLayer.TileCoord,String> e: snap.entrySet()){
            var p=e.getKey(); v.accept(p.x, p.y, e.getValue());
        }
    }
}
