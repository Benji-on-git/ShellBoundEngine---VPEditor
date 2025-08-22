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
