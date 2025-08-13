package com.daddyzilla.sbengine.sbcore.accesspoint;

import com.daddyzilla.sbengine.plugins.sbcolor.engine.SBComponent;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData;
import com.daddyzilla.sbengine.sbcore.productionlayer.facade.facademanager.*;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryInterface.*;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.*;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryclass.*;
import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;

import java.util.Collection;
import java.util.Set;

/**
 * Central facade access point for all SBCore subsystems.
 * Plugins and external modules should only import and use this class.
 */
public final class SBAccess {

    private SBAccess() { }

    // === JSON Serialization ===

    public interface JsonSerializer {
        SBJsonObjectData serializeSBComponent(SBComponent component);
        String toJsonString(SBComponent component);
    }

    private static JsonSerializer jsonSerializer;

    public static void setJsonSerializer(JsonSerializer serializer) {
        jsonSerializer = serializer;
    }

    public static JsonSerializer getJsonSerializer() {
        if (jsonSerializer == null) {
            throw new IllegalStateException("JSON Serializer not initialized");
        }
        return jsonSerializer;
    }

    // === AccessManager integration ===

    private static AccessManager accessManager;

    public static void setAccessManager(AccessManager manager) {
        accessManager = manager;
    }

    public static AccessManager getAccessManager() {
        if (accessManager != null) return accessManager;
        // Fallback to the singleton if present
        try {
            return AccessManager.getInstance();
        } catch (IllegalStateException ignored) {
            throw new IllegalStateException("AccessManager not initialized");
        }
    }

    // === Universal dynamic method calls (your friendly entry point) ===

    /** Preferred: SBAccess.use("presentFrame", drawList); */
    public static Object use(String methodName, Object... args) {
        return getAccessManager().use(methodName, args);
    }

    /** Typed helper: SBAccess.use(Boolean.class, "isFeatureOn") */
    public static <T> T use(Class<T> returnType, String methodName, Object... args) {
        Object r = use(methodName, args);
        return returnType.isInstance(r) ? returnType.cast(r) : null;
    }

    // === NBT Facade Manager ===

    public static NBTFacadeManager<NBTTagInterface> getNbtFacadeManager() {
        return getAccessManager().getNbtFacadeManager();
    }

    public static NBTTagInterface createNBTByName(String name, Object... args) {
        return getAccessManager().createNBTByName(name, args);
    }

    public static NBTTagInterface createNBTById(byte id, Object... args) {
        return getAccessManager().createNBTById(id, args);
    }

    // === JSON Facade Manager ===

    public static SBJsonFacadeManager<SBJsonElementLogic> getSbJsonFacadeManager() {
        return getAccessManager().getJsonManager();
    }

    public static SBJsonElementLogic createJsonByName(String name, Object... args) {
        return getAccessManager().createJsonByName(name, args);
    }

    public static SBJsonElementLogic createJsonById(byte id, Object... args) {
        return getAccessManager().createJsonById(id, args);
    }

    // === SBType Facade Manager ===

    public static SBTypeFacadeManager<SBTypeInterface<?>> getSbTypeFacadeManager() {
        return getAccessManager().getSbTypeFacadeManager();
    }

    public static SBTypeInterface<?> createSBTypeByName(String name, Object... args) {
        return getAccessManager().getTypeLogic().createByName(name, args);
    }

    // === Factories ===

    public static NBTFactory getNbtFactory() {
        return getAccessManager().getNbtFactory();
    }

    public static SBJsonFactory getSbJsonFactory() {
        return getAccessManager().getSbJsonFactory();
    }

    public static SBTypeFactory getSbTypeFactory() {
        return getAccessManager().getSbTypeFactory();
    }

    // === Caches ===

    public static NBTCacheLogic getNbtCache() {
        return getAccessManager().getNbtCache();
    }

    public static SBJsonCacheLogic getJsonCache() {
        return getAccessManager().getJsonCache();
    }

    public static SBTypeCacheLogic getTypeCache() {
        return getAccessManager().getTypeCache();
    }

    public static SBConfigCacheLogic getConfigCache() {
        return getAccessManager().getConfigCache();
    }

    // === Config Manager ===

    public static SBConfigManager getConfigManager() {
        return getAccessManager().getConfigManager();
    }

    // === Cache Registry ===

    public static void registerCache(String name, PersistentInterface<?> cache) {
        getAccessManager().registerCache(name, cache);
    }

    public static PersistentInterface<?> getCache(String name) {
        return getAccessManager().getCache(name);
    }

    public static Set<String> getAllCacheNames() {
        return getAccessManager().getAllCacheNames();
    }

    public static Collection<PersistentInterface<?>> getAllCaches() {
        return getAccessManager().getAllCaches();
    }

    // === JSON serialization convenience ===

    public static SBJsonObjectData serializeSBComponent(SBComponent component) {
        return getJsonSerializer().serializeSBComponent(component);
    }

    public static String toJsonString(SBComponent component) {
        return getJsonSerializer().toJsonString(component);
    }
}
