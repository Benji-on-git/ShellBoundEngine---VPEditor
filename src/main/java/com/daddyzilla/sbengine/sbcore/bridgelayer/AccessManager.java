/**===============================================================
 * 
 *                   SBEngine - AccessManager
 * 
 * ----------------------------------------------------------------
 * Central, mutable runtime registry used by SBAccess.
 * Holds:
 *  - Dynamic method bus (use/call/invoke + aliases)
 *  - Typed facades
 *  - Domain:name services & factories
 *  - Engine factories, facades, caches (NBT/JSON/SBType/Config)
 *
 * Singleton lifecycle:
 *  - setInstance(new AccessManager()) OR init()
 *  - getInstance() throws if not initialized
 * 
 * ================================================================
 */
package com.daddyzilla.sbengine.sbcore.bridgelayer;

import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.facade.facademanager.NBTFacadeManager;
import com.daddyzilla.sbengine.sbcore.productionlayer.facade.facademanager.SBConfigManager;
import com.daddyzilla.sbengine.sbcore.productionlayer.facade.facademanager.SBJsonFacadeManager;
import com.daddyzilla.sbengine.sbcore.productionlayer.facade.facademanager.SBTypeFacadeManager;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.NBTCacheLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.SBConfigCacheLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.SBJsonCacheLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.SBTypeCacheLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryclass.NBTFactory;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryclass.SBJsonFactory;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryclass.SBTypeFactory;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.PersistentInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;
import com.daddyzilla.sbengine.sbcore.servicelayer.ServiceFactory;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public class AccessManager {

    // =====================================================================
    // Singleton
    // =====================================================================

    private static volatile AccessManager INSTANCE;

    public static synchronized void init() {
        if (INSTANCE == null) INSTANCE = new AccessManager();
    }

    public static void setInstance(AccessManager instance) {
        INSTANCE = instance;
    }

    public static AccessManager getInstance() {
        if (INSTANCE == null) throw new IllegalStateException("AccessManager not initialized");
        return INSTANCE;
    }

    // =====================================================================
    // Core registries
    // =====================================================================

    // dynamic bus: canonicalName -> impl
    private final Map<String, Function<Object[], Object>> bus = new ConcurrentHashMap<>();
    // alias -> canonicalName
    private final Map<String, String> aliases = new ConcurrentHashMap<>();

    // services: (domain:name) -> instance
    private final Map<String, Object> services = new ConcurrentHashMap<>();
    // factories: (domain:name) -> ServiceFactory<?>
    private final Map<String, ServiceFactory<?>> factories = new ConcurrentHashMap<>();

    // facades: interface/class -> impl
    private final Map<Class<?>, Object> facades = new ConcurrentHashMap<>();

    // central cache registry
    private final Map<String, PersistentInterface<?>> caches = new ConcurrentHashMap<>();

    // =====================================================================
    // Engine-specific fields (wired during bootstrap)
    // =====================================================================

    // Facade managers
    private NBTFacadeManager<NBTTagInterface> nbtFacadeManager;
    private SBJsonFacadeManager<SBJsonElementLogic> jsonFacadeManager;
    private SBTypeFacadeManager<SBTypeInterface<?>> sbTypeFacadeManager;
    private SBConfigManager configManager;

    // Factories
    private NBTFactory nbtFactory;
    private SBJsonFactory sbJsonFactory;
    private SBTypeFactory sbTypeFactory;

    // Caches
    private NBTCacheLogic nbtCache;
    private SBJsonCacheLogic jsonCache;
    private SBTypeCacheLogic typeCache;
    private SBConfigCacheLogic configCache;

    // =====================================================================
    // ctor
    // =====================================================================

    public AccessManager() {
        // empty; everything is registered during bootstrap
    }

    // =====================================================================
    // Engine bootstrap (ProductionRegistry -> this)
    // =====================================================================

    public static void initialize(com.daddyzilla.sbengine.sbcore.productionlayer.productionlayerregistry.ProductionRegistry reg) {
        if (reg == null) throw new IllegalArgumentException("ProductionRegistry must not be null");

        AccessManager am = getInstance();

        // Facade managers
        am.setNbtFacadeManager(reg.getNbtFacadeManager());
        am.setJsonManager(reg.getSbJsonFacadeManager());
        am.setSbTypeFacadeManager(reg.getSbTypeFacadeManager());
        am.setConfigManager(reg.getSbConfigManager());

        // Factories
        am.setNbtFactory(reg.getNbtFactory());
        am.setSbJsonFactory(reg.getSbJsonFactory());
        am.setSbTypeFactory(reg.getSbTypeFactory());

        // Caches
        am.setNbtCache(reg.getNbtCacheLogic());
        am.setJsonCache(reg.getSbJsonCacheLogic());
        am.setTypeCache(reg.getSbTypeCacheLogic());
        am.setConfigCache(reg.getSbConfigCacheLogic());

    }

    // =====================================================================
    // Dynamic bus
    // =====================================================================

    public void registerMethod(String canonicalName, Function<Object[], Object> impl) {
        requireNonBlank(canonicalName, "canonicalName");
        Objects.requireNonNull(impl, "impl");
        bus.put(canonicalName, impl);
    }

    public void alias(String alias, String canonicalName) {
        requireNonBlank(alias, "alias");
        requireNonBlank(canonicalName, "canonicalName");
        aliases.put(alias, canonicalName);
    }

    public Object use(String methodName, Object... args) {
        requireNonBlank(methodName, "methodName");
        String canonical = resolveAlias(methodName);
        Function<Object[], Object> fn = bus.get(canonical);
        if (fn == null) {
            throw new IllegalStateException("No dynamic-bus handler registered for: " + canonical);
        }
        return fn.apply(args == null ? new Object[0] : args);
    }

    /** Public so external callers (e.g., SBAccess) can normalize names. */
    public String resolveAlias(String name) {
        requireNonBlank(name, "name");
        String current = name;
        // Follow aliases up to a sane limit to avoid infinite loops.
        for (int i = 0; i < 8; i++) {
            String next = aliases.get(current);
            if (next == null) return current;
            current = next;
        }
        return current;
    }

    // =====================================================================
    // Services & Factories (domain:name)
    // =====================================================================

    public void registerService(String domain, String name, Object service) {
        services.put(key(domain, name), Objects.requireNonNull(service, "service"));
    }

    public Object getService(String domain, String name) {
        return services.get(key(domain, name));
    }

    @SuppressWarnings("unchecked")
    public <T> T getService(Class<T> type, String domain, String name) {
        Object s = getService(domain, name);
        return type != null && type.isInstance(s) ? (T) s : null;
    }

    public <T> void registerFactory(String domain, String name, ServiceFactory<T> factory) {
        factories.put(key(domain, name), Objects.requireNonNull(factory, "factory"));
    }

    public void unregisterFactory(String domain, String name) {
        factories.remove(key(domain, name));
    }

    public boolean hasFactory(String domain, String name) {
        return factories.containsKey(key(domain, name));
    }

    public Object create(String domain, String name, Object... args) {
        ServiceFactory<?> f = factories.get(key(domain, name));
        if (f == null) {
            throw new IllegalStateException("No factory for " + domain + ":" + name);
        }
        return f.create(args);
    }

    @SuppressWarnings("unchecked")
    public <T> T create(Class<T> type, String domain, String name, Object... args) {
        Object v = create(domain, name, args);
        return type != null && type.isInstance(v) ? (T) v : null;
    }

    private static String key(String domain, String name) {
        return (domain == null ? "" : domain) + ":" + (name == null ? "" : name);
    }

    // =====================================================================
    // Facades (typed singletons)
    // =====================================================================

    public <T> void registerFacade(Class<T> type, T impl) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(impl, "impl");
        facades.put(type, impl);
    }

    @SuppressWarnings("unchecked")
    public <T> T getFacade(Class<T> type) {
        Objects.requireNonNull(type, "type");
        Object v = facades.get(type);
        return type.isInstance(v) ? (T) v : null;
    }

    // =====================================================================
    // Central Cache Registry
    // =====================================================================

    public void registerCache(String name, PersistentInterface<?> cache) {
        requireNonBlank(name, "name");
        Objects.requireNonNull(cache, "cache");
        caches.put(name, cache);
    }

    public PersistentInterface<?> getCache(String name) {
        return caches.get(name);
    }

    public Set<String> getAllCacheNames() {
        return Collections.unmodifiableSet(caches.keySet());
    }

    public Collection<PersistentInterface<?>> getAllCaches() {
        return Collections.unmodifiableCollection(caches.values());
    }

    // =====================================================================
    // NBT / JSON / SBType / Config – Managers, Factories, Caches
    // =====================================================================

    // ---- Managers (facade managers) ----
    public NBTFacadeManager<NBTTagInterface> getNbtFacadeManager() { return nbtFacadeManager; }
    public void setNbtFacadeManager(NBTFacadeManager<NBTTagInterface> m) { this.nbtFacadeManager = m; }

    public SBJsonFacadeManager<SBJsonElementLogic> getJsonManager() { return jsonFacadeManager; }
    public void setJsonManager(SBJsonFacadeManager<SBJsonElementLogic> m) { this.jsonFacadeManager = m; }

    public SBTypeFacadeManager<SBTypeInterface<?>> getSbTypeFacadeManager() { return sbTypeFacadeManager; }
    public void setSbTypeFacadeManager(SBTypeFacadeManager<SBTypeInterface<?>> m) { this.sbTypeFacadeManager = m; }

    public SBConfigManager getConfigManager() { return configManager; }
    public void setConfigManager(SBConfigManager m) { this.configManager = m; }

    // ---- Factories ----
    public NBTFactory getNbtFactory() { return nbtFactory; }
    public void setNbtFactory(NBTFactory f) { this.nbtFactory = f; }

    public SBJsonFactory getSbJsonFactory() { return sbJsonFactory; }
    public void setSbJsonFactory(SBJsonFactory f) { this.sbJsonFactory = f; }

    public SBTypeFactory getSbTypeFactory() { return sbTypeFactory; }
    public void setSbTypeFactory(SBTypeFactory f) { this.sbTypeFactory = f; }

    // ---- Caches ----
    public NBTCacheLogic getNbtCache() { return nbtCache; }
    public void setNbtCache(NBTCacheLogic c) { this.nbtCache = c; }

    public SBJsonCacheLogic getJsonCache() { return jsonCache; }
    public void setJsonCache(SBJsonCacheLogic c) { this.jsonCache = c; }

    public SBTypeCacheLogic getTypeCache() { return typeCache; }
    public void setTypeCache(SBTypeCacheLogic c) { this.typeCache = c; }

    public SBConfigCacheLogic getConfigCache() { return configCache; }
    public void setConfigCache(SBConfigCacheLogic c) { this.configCache = c; }

    // ---- Create helpers (via FacadeManagers) ----
    public NBTTagInterface createNBTByName(String name, Object... args) {
        if (nbtFacadeManager == null) throw new IllegalStateException("NBT FacadeManager not configured");
        return nbtFacadeManager.createByName(name, args);
    }

    public NBTTagInterface createNBTById(byte id, Object... args) {
        if (nbtFacadeManager == null) throw new IllegalStateException("NBT FacadeManager not configured");
        return nbtFacadeManager.createById(id, args);
    }

    public SBJsonElementLogic createJsonByName(String name, Object... args) {
        if (jsonFacadeManager == null) throw new IllegalStateException("JSON FacadeManager not configured");
        return jsonFacadeManager.createByName(name, args);
    }

    public SBJsonElementLogic createJsonById(byte id, Object... args) {
        if (jsonFacadeManager == null) throw new IllegalStateException("JSON FacadeManager not configured");
        return jsonFacadeManager.createById(id, args);
    }

    public SBTypeFacadeManager<SBTypeInterface<?>> getTypeLogic() {
        // SBAccess.createSBTypeByName(...) calls getTypeLogic().createByName(...)
        return sbTypeFacadeManager;
    }

    // =====================================================================
    // Utils
    // =====================================================================

    private static void requireNonBlank(String s, String what) {
        if (s == null || s.isBlank()) {
            throw new IllegalArgumentException(what + " must not be blank");
        }
    }
}
