/**
 * ============================================================
 *  SBEngine – SceneGraphUtils
 * ============================================================
 *  Layer: Helpers / CoreUtils
 *
 *  Purpose
 *  -------
 *  Provides utility functions for working with the core scene
 *  graph ({@link CoreSceneGraph2D}). Simplifies duplication,
 *  enumeration, and replacement of layers while keeping the API
 *  minimal and engine-facing.
 *
 *  Features
 *  --------
 *  • {@link #cloneSceneGraph(CoreSceneGraph2D)}  
 *    - Creates a deep copy of the scene graph.  
 *    - Iterates through layers and duplicates each via
 *      {@link CoreLayerContract#duplicate(String)}.  
 *    - Appends "_copy" to each layer’s name.  
 *
 *  • {@link #getAllRenderables(CoreSceneGraph2D)}  
 *    - Flattens the scene into a list of {@link CoreRenderable2D}
 *      by collecting all elements from all layers.  
 *
 *  • {@link #setSceneGraphLayers(CoreSceneGraph2D, List)}  
 *    - Clears all current layers and installs a new list.  
 *    - Ensures layers are added in order.  
 *
 *  Usage
 *  -----
 *    CoreSceneGraph2D cloned = SceneGraphUtils.cloneSceneGraph(scene);
 *    List<CoreRenderable2D> all = SceneGraphUtils.getAllRenderables(scene);
 *    SceneGraphUtils.setSceneGraphLayers(scene, newLayers);
 *
 *  Rationale
 *  ---------
 *  Centralizes common scene-graph manipulations so callers don’t
 *  need to reimplement duplication or flattening logic. Helps
 *  keep higher-level editor code clean and consistent.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.helpers.coreutils;

import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayerContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreRenderable2D;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreSceneGraph2D;

import java.util.ArrayList;
import java.util.List;

public final class SceneGraphUtils {
    private SceneGraphUtils(){}

    public static CoreSceneGraph2D cloneSceneGraph(CoreSceneGraph2D original){
        CoreSceneGraph2D copy=new CoreSceneGraph2D();
        for (CoreLayerContract layer: original.getLayers()){
            copy.addLayer(layer.duplicate(layer.getName()+"_copy"));
        }
        return copy;
    }

    public static List<CoreRenderable2D> getAllRenderables(CoreSceneGraph2D g){
        List<CoreRenderable2D> out=new ArrayList<>();
        for (CoreLayerContract l: g.getLayers()) out.addAll(l.getElements());
        return out;
    }

    public static void setSceneGraphLayers(CoreSceneGraph2D g, List<CoreLayerContract> nl){
        g.clearLayers();
        for (CoreLayerContract l: nl) g.addLayer(l);
    }
}
