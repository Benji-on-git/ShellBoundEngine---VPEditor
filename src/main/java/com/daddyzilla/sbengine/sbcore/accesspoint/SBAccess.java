/**
 * SBAccess
 * ----------------------------------------------------------------
 * ROLE
 *   Central static facade for all SBCore subsystems.
 *   Plugins and external modules should only depend on this class
 *   for interacting with the engine.
 *
 * WHAT IT IS / IS NOT
 *   - ✅ A stateless static facade (single point of entry).
 *   - ✅ Delegates to AccessManager and its registries.
 *   - ✅ Provides convenience aliases for factories, services,
 *     facades, caches, and dynamic bus calls.
 *   - ❌ Not a container: it does not *store* implementations
 *     beyond temporary serializer references.
 *   - ❌ Not for direct subsystem logic—always delegates.
 *
 * KEY RESPONSIBILITIES
 *   - JSON serialization bridge (SBComponent → JSON).
 *   - Wrap AccessManager dynamic bus (`use`, `call`, `invoke`).
 *   - Provide factory/service registry aliases (`create`, `make`).
 *   - Expose typed facades (`as`, `helpers`, `util`).
 *   - Centralized access to NBT, JSON, SBType, Config, and caches.
 *   - Manage extension adapters (e.g., Camera2D, Surface).
 *
 * COLLABORATORS
 *   - AccessManager (bridge layer).
 *   - Factories: NBTFactory, SBJsonFactory, SBTypeFactory.
 *   - Facade managers: NBTFacadeManager, SBJsonFacadeManager, SBTypeFacadeManager.
 *   - Cache logic: NBTCacheLogic, SBJsonCacheLogic, SBTypeCacheLogic, SBConfigCacheLogic.
 *   - ServiceFactory for generic service registration.
 *
 * LIFECYCLE / INIT
 *   - Must be provided with an AccessManager via `setAccessManager(...)`
 *     or fallback to singleton `AccessManager.getInstance()`.
 *   - Optional: setJsonSerializer(...) before using serialization helpers.
 *   - After bootstrap initializers run, all factories/caches/facades
 *     become available through SBAccess.
 *
 * THREADING / PERFORMANCE
 *   - Stateless except for cached references (serializer, manager).
 *   - Thread-safe if AccessManager and factories are thread-safe.
 *
 * EXAMPLE
 *   {@code
 *   // Dynamic bus call
 *   SBAccess.use("entity.spawn", position, type);
 *
 *   // Typed facade
 *   RendererInterface renderer = SBAccess.as(RendererInterface.class);
 *
 *   // Factory creation
 *   NBTTagInterface tag = SBAccess.createNBTByName("Compound");
 *
 *   // Cache retrieval
 *   SBAccess.getNbtCache().clear();
 *
 *   // JSON convenience
 *   String json = SBAccess.toJsonString(myComponent);
 *   }
 */


package com.daddyzilla.sbengine.sbcore.accesspoint;

import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData;
import com.daddyzilla.sbengine.sbcore.productionlayer.facade.facademanager.*;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.*;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryclass.*;
import com.daddyzilla.sbengine.sbcore.servicelayer.ServiceFactory;
import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.services.sbcolor.engine.SBComponent;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.backend.SBCanvasSurface;

import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.PersistentInterface;

import java.util.Collection;
import java.util.Set;
import java.util.function.Function;

/**
 * Central facade access point for all SBCore subsystems.
 * Plugins and external modules should only import and use this class.
 *
 * Sections:
 *  - JSON serializers
 *  - AccessManager bridge
 *  - Dynamic bus (use/call/method/invoke/read/write)
 *  - Factory/service registry (make/create/build/job/factor + register/get)
 *  - Typed facades (as/helpers/helper/facade/of + registerFacade)
 *  - NBT/JSON/SBType/Config/Caches convenience
 *  - Extensions (Camera2D/Surface aliases & adapters)
 */
public final class SBAccess {

    private SBAccess() { }

    // =====================================================================
    // JSON Serialization (via AccessManager service registry)
    // =====================================================================

    public interface JsonSerializer {
        SBJsonObjectData serializeSBComponent(SBComponent component);
        String toJsonString(SBComponent component);
    }

    /** Register (or replace) the JSON serializer as an AccessManager service. */
    public static void setJsonSerializer(JsonSerializer serializer) {
        if (serializer == null) {
            throw new IllegalArgumentException("JsonSerializer must not be null");
        }
        getAccessManager().registerService("json", "serializer", serializer);
    }

    /** Fetch the JSON serializer from AccessManager's service registry. */
    public static JsonSerializer getJsonSerializer() {
        return getAccessManager().getService(JsonSerializer.class, "json", "serializer");
    }

    /** Convenience: SBComponent -> SBJsonObjectData using the registered serializer. */
    public static SBJsonObjectData serializeSBComponent(SBComponent component) {
        JsonSerializer ser = getJsonSerializer();
        return ser.serializeSBComponent(component);
    }

    /** Convenience: SBComponent -> JSON string using the registered serializer. */
    public static String toJsonString(SBComponent component) {
        JsonSerializer ser = getJsonSerializer();
        return ser.toJsonString(component);
    }

    // =====================================================================
    // AccessManager integration
    // =====================================================================

    private static AccessManager accessManager;

    public static void setAccessManager(AccessManager manager) {
        accessManager = manager;
    }

    public static AccessManager getAccessManager() {
        if (accessManager != null) return accessManager;
        try {
            return AccessManager.getInstance();
        } catch (IllegalStateException ignored) {
            throw new IllegalStateException("AccessManager not initialized");
        }
    }

    // =====================================================================
    // Dynamic bus (unified aliases)
    // =====================================================================

    /** Canonical dynamic-bus call. */
    public static Object use(String methodName, Object... args) {
        return getAccessManager().use(methodName, args);
    }

    /** Typed dynamic-bus call. */
    public static <T> T use(Class<T> returnType, String methodName, Object... args) {
        Object r = use(methodName, args);
        return returnType.isInstance(r) ? returnType.cast(r) : null;
    }

    // Synonyms (same semantics as use)
    public static Object call  (String methodName, Object... args) { return use(methodName, args); }
    public static Object method(String methodName, Object... args) { return use(methodName, args); }
    public static Object invoke(String methodName, Object... args) { return use(methodName, args); }
    public static Object read  (String methodName, Object... args) { return use(methodName, args); }
    public static Object write (String methodName, Object... args) { return use(methodName, args); }

    /** Register a canonical handler on the dynamic bus. */
    public static void registerMethod(String canonicalName, Function<Object[], Object> impl) {
        getAccessManager().registerMethod(canonicalName, impl);
    }

    /** Add an alias that resolves to a canonical name on the dynamic bus. */
    public static void alias(String alias, String canonicalName) {
        getAccessManager().alias(alias, canonicalName);
    }

    // =====================================================================
    // Generic FACTORY / SERVICE registry (unified aliases)
    // =====================================================================

    /** Untyped factory create. */
    public static Object create(String domain, String name, Object... args) {
        return getAccessManager().create(domain, name, args);
    }

    /** Typed factory create. */
    public static <T> T create(Class<T> type, String domain, String name, Object... args) {
        return getAccessManager().create(type, domain, name, args);
    }

    // Factory synonyms
    public static Object make  (String domain, String name, Object... args) { return create(domain, name, args); }
    public static Object build (String domain, String name, Object... args) { return create(domain, name, args); }
    public static Object job   (String domain, String name, Object... args) { return create(domain, name, args); }
    public static Object factor(String domain, String name, Object... args) { return create(domain, name, args); }

    public static <T> void registerFactory(String domain, String name, ServiceFactory<T> factory) {
        getAccessManager().registerFactory(domain, name, factory);
    }
    public static void unregisterFactory(String domain, String name) {
        getAccessManager().unregisterFactory(domain, name);
    }
    public static boolean hasFactory(String domain, String name) {
        return getAccessManager().hasFactory(domain, name);
    }

    // --- Services ---
    public static void registerService(String domain, String name, Object service) {
        getAccessManager().registerService(domain, name, service);
    }
    public static Object getService(String domain, String name) {
        return getAccessManager().getService(domain, name);
    }
    public static <T> T getService(Class<T> type, String domain, String name) {
        return getAccessManager().getService(type, domain, name);
    }

    // =====================================================================
    // === Typed facades (SBAccess.as(...) and synonyms) ====================
    // =====================================================================

    /** Get a typed facade previously registered in AccessManager. */
    public static <T> T as(Class<T> type) {
        return getAccessManager().getFacade(type);
    }

    /** Register/override a typed facade (usually done at bootstrap). */
    public static <T> void setFacade(Class<T> type, T impl) {
        getAccessManager().registerFacade(type, impl);
    }

    /** Synonym for as(...), if you like this style. */
    public static <T> T helpers(Class<T> type) { return as(type); }

    /** Default "core" helper (no-arg). Requires you to have registered this interface. */
    public static com.daddyzilla.sbengine.sbcore.servicelayer.helpers.CoreHelper helpers() {
        return as(com.daddyzilla.sbengine.sbcore.servicelayer.helpers.CoreHelper.class);
    }

    // You can keep your other no-arg synonyms mapping to the default CoreHelper:
    public static com.daddyzilla.sbengine.sbcore.servicelayer.helpers.CoreHelper util()  { return helpers(); }
    public static com.daddyzilla.sbengine.sbcore.servicelayer.helpers.CoreHelper helper(){ return helpers(); }
    public static com.daddyzilla.sbengine.sbcore.servicelayer.helpers.CoreHelper help()  { return helpers(); }
    public static com.daddyzilla.sbengine.sbcore.servicelayer.helpers.CoreHelper make()  { return helpers(); }
    public static com.daddyzilla.sbengine.sbcore.servicelayer.helpers.CoreHelper fix()   { return helpers(); }

    // =====================================================================
    // NBT / JSON / SBType / Config / Caches convenience
    // =====================================================================

    // NBT
    public static NBTFacadeManager<NBTTagInterface> getNbtFacadeManager() {
        return getAccessManager().getNbtFacadeManager();
    }
    public static NBTTagInterface createNBTByName(String name, Object... args) {
        return getAccessManager().createNBTByName(name, args);
    }
    public static NBTTagInterface createNBTById(byte id, Object... args) {
        return getAccessManager().createNBTById(id, args);
    }

    // JSON
    public static SBJsonFacadeManager<SBJsonElementLogic> getSbJsonFacadeManager() {
        return getAccessManager().getJsonManager();
    }
    public static SBJsonElementLogic createJsonByName(String name, Object... args) {
        return getAccessManager().createJsonByName(name, args);
    }
    public static SBJsonElementLogic createJsonById(byte id, Object... args) {
        return getAccessManager().createJsonById(id, args);
    }

    // SBType
    public static SBTypeFacadeManager<SBTypeInterface<?>> getSbTypeFacadeManager() {
        return getAccessManager().getSbTypeFacadeManager();
    }
    public static SBTypeInterface<?> createSBTypeByName(String name, Object... args) {
        return getAccessManager().getTypeLogic().createByName(name, args);
    }

    // Factories (convenience)
    public static NBTFactory getNbtFactory() { return getAccessManager().getNbtFactory(); }
    public static SBJsonFactory getSbJsonFactory() { return getAccessManager().getSbJsonFactory(); }
    public static SBTypeFactory getSbTypeFactory() { return getAccessManager().getSbTypeFactory(); }

    // Caches
    public static NBTCacheLogic getNbtCache()   { return getAccessManager().getNbtCache(); }
    public static SBJsonCacheLogic getJsonCache(){ return getAccessManager().getJsonCache(); }
    public static SBTypeCacheLogic getTypeCache(){ return getAccessManager().getTypeCache(); }
    public static SBConfigCacheLogic getConfigCache() { return getAccessManager().getConfigCache(); }

    // Config
    public static SBConfigManager getConfigManager() { return getAccessManager().getConfigManager(); }

    // Central Cache Registry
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

    // =====================================================================
    // Extensions: enums, aliases, and adapters available via SBAccess
    // =====================================================================

    /** Extension hub available via SBAccess only. */
    public static final class Ext {

        /** All supported extension kinds. */
        public enum Kind {
            CAMERA2D,
            SURFACE
        }

        /** Alias for the core camera contract. */
        public interface CoreCameraContract { }

        /** Alias for the core surface contract. */
        public interface Surface extends SBCanvasSurface { }

        /** Generic adapter: convert an arbitrary object into a requested extension type (or null). */
        @FunctionalInterface
        public interface Adapter<T> { T adapt(Object source); }

        private static final java.util.EnumMap<Kind, Adapter<?>> ADAPTERS =
                new java.util.EnumMap<>(Kind.class);

        public static <T> void register(Kind kind, Adapter<T> adapter) {
            if (kind == null || adapter == null) {
                throw new IllegalArgumentException("kind/adapter must not be null");
            }
            ADAPTERS.put(kind, adapter);
        }

        @SuppressWarnings("unchecked")
        public static <T> T adapt(Kind kind, Object source, T defaultValue) {
            if (source == null) return defaultValue;

            switch (kind) {
                case CAMERA2D -> {
                    if (source instanceof CoreCameraContract)
                        return (T) source;
                }
                case SURFACE -> {
                    if (source instanceof Surface) return (T) source;
                    if (source instanceof SBCanvasSurface)
                        return (T) source;
                }
            }

            Adapter<?> adapter = ADAPTERS.get(kind);
            if (adapter != null) {
                Object r = ((Adapter<Object>) adapter).adapt(source);
                if (r != null) return (T) r;
            }
            return defaultValue;
        }

        private Ext() { }
    }

    // Convenience aliases to avoid long names at call sites:
    public interface CoreCameraContract { }
    public interface SBSurface  extends Ext.Surface  { }
}