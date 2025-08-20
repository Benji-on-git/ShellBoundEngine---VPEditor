package com.daddyzilla.sbengine.sbcore.bridgelayer;

import com.daddyzilla.sbengine.sbcore.productionlayer.productionlayerregistry.ProductionRegistry;
import com.daddyzilla.sbengine.sbcore.servicelayer.ServiceFactory;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.SBTypeCacheLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.facade.facademanager.NBTFacadeManager;
import com.daddyzilla.sbengine.sbcore.productionlayer.facade.facademanager.SBJsonFacadeManager;
import com.daddyzilla.sbengine.sbcore.productionlayer.facade.facademanager.SBTypeFacadeManager;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.NBTCacheLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.SBConfigCacheLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.SBJsonCacheLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.lists.listslogic.NBTTagListLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.lists.listslogic.SBTypeListLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.facade.facademanager.SBConfigManager;
import com.daddyzilla.sbengine.sbcore.productionlayer.lists.listsdata.CacheListData;
import com.daddyzilla.sbengine.sbcore.productionlayer.lists.listslogic.CacheListLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryclass.NBTFactory;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryclass.SBConfigFactory;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryclass.SBJsonFactory;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryclass.SBTypeFactory;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.PersistentInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;

import java.util.Collection;
import java.util.Set;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public final class AccessManager {

    private static AccessManager INSTANCE;

    private final ProductionRegistry productionRegistry;

    private final NBTTagListLogic nbtLogic;
    private final SBTypeListLogic typeLogic;
    private final SBConfigManager configManager;
    private final CacheListLogic cacheListLogic;

    // === tiny dynamic method registry backing SBAccess.use(...) ===
    private final Map<String, Function<Object[], Object>> handlers = new HashMap<>();
    private final Map<String, String> aliases = new HashMap<>();

    // === Generic factory/service registries ===
    private final Map<String, Map<String, ServiceFactory<?>>> factoryDomains = new java.util.concurrent.ConcurrentHashMap<>();
    private final Map<String, Map<String, Object>> serviceDomains = new java.util.concurrent.ConcurrentHashMap<>();

    // === NEW: Typed façade registry (for SBAccess.as()/helpers(Class<T>) etc.) ===
    private final Map<Class<?>, Object> facades = new java.util.concurrent.ConcurrentHashMap<>();

    private AccessManager(ProductionRegistry productionRegistry) {
        this.productionRegistry = productionRegistry;

        this.nbtLogic = new NBTTagListLogic();
        this.typeLogic = new SBTypeListLogic();
        this.configManager = productionRegistry.getSbConfigManager();
        this.cacheListLogic = new CacheListLogic(new CacheListData());
    }

    public static void initialize(ProductionRegistry registry) {
        if (INSTANCE != null) {
            throw new IllegalStateException("AccessManager already initialized");
        }
        INSTANCE = new AccessManager(registry);
    }

    public static AccessManager getInstance() {
        if (INSTANCE == null) {
            throw new IllegalStateException("AccessManager not initialized. Call initialize() first.");
        }
        return INSTANCE;
    }

    // === NEW: façade registration/lookup ===
    public <T> void registerFacade(Class<T> type, T impl) {
        if (type == null || impl == null) throw new IllegalArgumentException("type/impl must not be null");
        if (!type.isInterface()) throw new IllegalArgumentException("Facade type must be an interface: " + type);
        if (!type.isInstance(impl)) throw new IllegalArgumentException("Impl does not implement " + type.getName());
        facades.put(type, impl);
    }

    @SuppressWarnings("unchecked")
    public <T> T getFacade(Class<T> type) {
        Object obj = facades.get(type);
        if (obj == null) throw new IllegalStateException("No facade registered for: " + type.getName());
        return (T) obj;
    }

    // === universal “use” entry point ===
    public Object use(String name, Object... args) {
        String key = aliases.getOrDefault(name, name);
        Function<Object[], Object> fn = handlers.get(key);
        if (fn == null) throw new IllegalArgumentException("No handler for: " + name + " (resolved: " + key + ")");
        return fn.apply(args);
    }

    /** Register a canonical handler: e.g., registerMethod("presentFrame", args -> { ...; return null; }) */
    public void registerMethod(String canonicalName, Function<Object[], Object> impl) {
        handlers.put(canonicalName, impl);
        aliases.putIfAbsent(canonicalName, canonicalName);
    }

    /** Add a friendly alias that resolves to a canonical name. */
    public void alias(String alias, String canonicalName) {
        aliases.put(alias, canonicalName);
    }

    // === NBT Access ===
    public NBTTagInterface createNBTByName(String name, Object... args) {
        return productionRegistry.getNbtFacadeManager().createByName(name, args);
    }

    public NBTTagInterface createNBTById(byte id, Object... args) {
        return productionRegistry.getNbtFacadeManager().createById(id, args);
    }

    public NBTTagListLogic getNBTLogic() {
        return nbtLogic;
    }

    public NBTFacadeManager<NBTTagInterface> getNbtFacadeManager() {
        return productionRegistry.getNbtFacadeManager();
    }

    public NBTCacheLogic getNbtCache() {
        return productionRegistry.getNbtCacheLogic();
    }

    public NBTFactory getNbtFactory() {
        return productionRegistry.getNbtFactory();
    }

    // === JSON Access ===
    public SBJsonElementLogic createJsonByName(String name, Object... args) {
        return productionRegistry.getSbJsonFacadeManager().createByName(name, args);
    }

    public SBJsonElementLogic createJsonById(byte id, Object... args) {
        return productionRegistry.getSbJsonFacadeManager().createById(id, args);
    }

    public SBJsonFacadeManager<SBJsonElementLogic> getJsonManager() {
        return productionRegistry.getSbJsonFacadeManager();
    }

    public SBJsonCacheLogic getJsonCache() {
        return productionRegistry.getSbJsonCacheLogic();
    }

    public SBJsonFactory getSbJsonFactory() {
        return productionRegistry.getSbJsonFactory();
    }

    // === SBType Access ===
    public SBTypeInterface<?> getTypeByName(String name) {
        return getSbTypeFacadeManager().createByName(name);
    }

    public SBTypeListLogic getTypeLogic() {
        return typeLogic;
    }

    public SBTypeCacheLogic getTypeCache() {
        return productionRegistry.getSbTypeCacheLogic();
    }

    public SBTypeFactory getSbTypeFactory() {
        return productionRegistry.getSbTypeFactory();
    }

    public SBTypeFacadeManager<SBTypeInterface<?>> getSbTypeFacadeManager() {
        return productionRegistry.getSbTypeFacadeManager();
    }

    // === Config Access ===
    public SBConfigManager getConfigManager() {
        return configManager;
    }

    public SBConfigCacheLogic getConfigCache() {
        return productionRegistry.getSbConfigCacheLogic();
    }

    public SBConfigFactory getSbConfigFactory() {
        return productionRegistry.getSbConfigFactory();
    }

    // === Central Cache Registry Access ===
    public void registerCache(String name, PersistentInterface<?> cache) {
        cacheListLogic.register(name, cache);
    }

    public PersistentInterface<?> getCache(String name) {
        return cacheListLogic.get(name);
    }

    public Set<String> getAllCacheNames() {
        return cacheListLogic.getAllNames();
    }

    public Collection<PersistentInterface<?>> getAllCaches() {
        return cacheListLogic.getAllCaches();
    }

    public CacheListLogic getCacheListLogic() {
        return cacheListLogic;
    }

    // === Generic factory registry ===
    public <T> void registerFactory(String domain, String name, ServiceFactory<T> factory) {
        java.util.Objects.requireNonNull(factory, "factory");
        factoryDomains.computeIfAbsent(domain, _ -> new java.util.concurrent.ConcurrentHashMap<>())
                      .put(name, factory);
    }

    public void unregisterFactory(String domain, String name) {
        var m = factoryDomains.get(domain); if (m != null) m.remove(name);
    }

    public boolean hasFactory(String domain, String name) {
        var m = factoryDomains.get(domain); return m != null && m.containsKey(name);
    }

    public Object create(String domain, String name, Object... args) {
        var m = factoryDomains.get(domain);
        if (m == null) throw new IllegalArgumentException("No factories for domain: " + domain);
        var f = m.get(name);
        if (f == null) throw new IllegalArgumentException("No factory named '" + name + "' in " + domain);
        return f.create(args);
    }

    @SuppressWarnings("unchecked")
    public <T> T create(Class<T> type, String domain, String name, Object... args) {
        Object o = create(domain, name, args);
        if (!type.isInstance(o)) throw new IllegalStateException("Factory " + domain + ":" + name +
            " produced " + (o == null ? "null" : o.getClass().getName()) + ", expected " + type.getName());
        return (T) o;
    }

    // === Generic service registry ===
    public void registerService(String domain, String name, Object service) {
        serviceDomains.computeIfAbsent(domain, _ -> new java.util.concurrent.ConcurrentHashMap<>())
                      .put(name, java.util.Objects.requireNonNull(service));
    }

    public Object getService(String domain, String name) {
        var m = serviceDomains.get(domain);
        if (m == null) throw new IllegalArgumentException("No services for domain: " + domain);
        var s = m.get(name);
        if (s == null) throw new IllegalArgumentException("No service named '" + name + "' in " + domain);
        return s;
    }

    @SuppressWarnings("unchecked")
    public <T> T getService(Class<T> type, String domain, String name) {
        Object s = getService(domain, name);
        if (!type.isInstance(s)) throw new IllegalStateException("Service " + domain + ":" + name +
            " is " + (s == null ? "null" : s.getClass().getName()) + ", expected " + type.getName());
        return (T) s;
    }
}
