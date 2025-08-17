package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Core-only scene graph.
 * Holds heterogeneous "layers" and knows how to render them:
 *  - SBRenderLayer (marker/typed path)
 *  - Or any object with: boolean isVisible() / isEnabled()  (optional)
 *                        void renderRaw(SBGraphics2D[, <camera-like>])
 *                     OR void render   (SBGraphics2D[, <camera-like>])
 */
public class SBSceneGraph {

    private final List<Object> layers = new ArrayList<>();
    private SBCamera2D camera;

    public SBSceneGraph() { }

    public SBSceneGraph(SBCamera2D cam) { this.camera = cam; }

    public void setCamera(SBCamera2D cam) { this.camera = cam; }
    public SBCamera2D getCamera() { return camera; }

    // Preferred: strongly-typed layer
    public void addLayer(SBRenderLayer layer) {
        if (layer != null && !layers.contains(layer)) layers.add(layer);
    }

    // Duck-typed layer
    public void addLayer(Object layer) {
        if (layer != null && !layers.contains(layer)) layers.add(layer);
    }

    public void removeLayer(Object layer) { layers.remove(layer); }
    public void clear() { layers.clear(); }

    public List<Object> getAllLayers() { return Collections.unmodifiableList(layers); }

    public void setLayers(List<? extends Object> newLayers) {
        layers.clear();
        if (newLayers != null) layers.addAll(newLayers);
    }

    public void render(SBGraphics2D g) { render(g, camera); }

    public void render(SBGraphics2D g, SBCamera2D cam) {
        if (g == null) return;
        for (Object l : layers) {
            try {
                LayerOps ops = OPS_CACHE.computeIfAbsent(l.getClass(), SBSceneGraph::scanOps);
                if (ops == null) continue;

                boolean visible = true;
                if (ops.visibleMethod != null) {
                    Object r = ops.visibleMethod.invoke(l);
                    if (r instanceof Boolean b) visible = b;
                }

                if (!visible) continue;

                if (ops.renderArity == 1 && ops.renderMethod1 != null) {
                    ops.renderMethod1.invoke(l, g);
                } else if (ops.renderArity == 2 && ops.renderMethod2 != null) {
                    // pass the concrete camera instance (may be null)
                    ops.renderMethod2.invoke(l, g, cam);
                }
            } catch (Throwable ignored) {
                // Keep frame going even if a layer misbehaves.
            }
        }
    }

    // ===== Cached reflection =====

    private static final class LayerOps {
        Method visibleMethod;     // isVisible() or isEnabled(), may be null
        Method renderMethod1;     // render*/(SBGraphics2D)
        Method renderMethod2;     // render*/(SBGraphics2D, <camera-like>)
        int    renderArity = 0;   // 0=none, 1=SBGraphics2D, 2=SBGraphics2D+camera
    }

    private static final Map<Class<?>, LayerOps> OPS_CACHE = new ConcurrentHashMap<>();

    private static LayerOps scanOps(Class<?> cls) {
        LayerOps ops = new LayerOps();

        // visibility: prefer isVisible(), fallback isEnabled()
        try {
            Method m = cls.getMethod("isVisible");
            if (m.getReturnType() == boolean.class || m.getReturnType() == Boolean.class) {
                m.setAccessible(true);
                ops.visibleMethod = m;
            }
        } catch (NoSuchMethodException ignored) { }
        if (ops.visibleMethod == null) {
            try {
                Method m = cls.getMethod("isEnabled");
                if (m.getReturnType() == boolean.class || m.getReturnType() == Boolean.class) {
                    m.setAccessible(true);
                    ops.visibleMethod = m;
                }
            } catch (NoSuchMethodException ignored) { }
        }

        // render: prefer 2-arg renderRaw, then 2-arg render, then 1-arg versions
        Method best2 = findRender(cls, "renderRaw", 2);
        if (best2 == null) best2 = findRender(cls, "render", 2);
        if (best2 != null) {
            ops.renderMethod2 = best2;
            ops.renderArity   = 2;
            return ops;
        }

        Method best1 = findRender(cls, "renderRaw", 1);
        if (best1 == null) best1 = findRender(cls, "render", 1);
        if (best1 != null) {
            ops.renderMethod1 = best1;
            ops.renderArity   = 1;
        }

        return ops;
    }

    private static Method findRender(Class<?> cls, String name, int arity) {
        for (Method m : cls.getMethods()) {
            if (!m.getName().equals(name)) continue;
            Class<?>[] p = m.getParameterTypes();
            if (p.length != arity) continue;
            if (arity >= 1 && !SBGraphics2D.class.isAssignableFrom(p[0])) continue;
            // second param (if present) can be any camera-like type
            m.setAccessible(true);
            return m;
        }
        return null;
    }
}
