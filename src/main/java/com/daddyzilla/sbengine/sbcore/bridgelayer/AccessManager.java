/**
 * ============================================================
 * AccessManager
 * ============================================================
 * ROLE:
 *   - The *central access point* for SBEngine’s runtime objects.
 *   - Thin façade delegating to specialized helpers:
 *       • DynamicBusHelper      → dynamic methods & aliases
 *       • FacadeRegistryHelper  → façade managers
 *       • FactoryRegistryHelper → factories
 *       • ServiceRegistryHelper → services
 *       • CacheRegistryHelper   → caches
 *   - Also exposes typed bridges to production-layer registries (NBT, JSON, SBType, Config).
 *
 * WHAT IT DOES:
 *   - Centralizes all registration/lookup logic.
 *   - Resolves factories, caches, facades, services, and dynamic bus handlers.
 *   - Provides typed access for engine-level types (NBT, JSON, SBType, Config).
 *
 * WHY IT EXISTS:
 *   - Eliminates scattered singletons/maps.
 *   - Ensures all subsystems talk through one gateway.
 *   - Provides one consistent “engine bridge” to keep modules decoupled.
 *
 * USAGE EXAMPLE:
 *   // 1) Bootstrap
 *   ProductionRegistry reg = new ProductionRegistry();
 *   AccessManager.initialize(reg);
 *   AccessManager am = AccessManager.getInstance();
 *
 *   // 2) Register a service
 *   am.registerService("net", "http", new HttpService());
 *   HttpService http = am.getService(HttpService.class, "net", "http");
 *
 *   // 3) Register a factory
 *   am.registerFactory("items", "potion", Potion::new);
 *   Potion p = am.create(Potion.class, "items", "potion", "healing");
 *
 *   // 4) Register & use dynamic method
 *   am.registerMethod("math:add", args -> (int)args[0] + (int)args[1]);
 *   int sum = am.invokeAs(Integer.class, "math:add", 2, 3); // → 5
 *
 *   // 5) Work with engine caches
 *   am.registerCache("sprites", new SpriteCache());
 *   SpriteCache sc = (SpriteCache) am.getCache("sprites");
 *
 * THREADING:
 *   - Safe for concurrent read/write in helpers (ConcurrentHashMap).
 *   - Individual caches/factories must handle their own thread safety.
 *
 * SINGLETON LIFECYCLE:
 *   - Call initialize(registry) once at bootstrap.
 *   - Then call getInstance() from anywhere.
 */

package com.daddyzilla.sbengine.sbcore.bridgelayer;

import com.daddyzilla.sbengine.sbcore.productionlayer.productionlayerregistry.ProductionRegistry;
import com.daddyzilla.sbengine.sbcore.servicelayer.ServiceFactory;
import com.daddyzilla.sbengine.sbcore.bridgelayer.accessmanagerutils.CacheRegistryHelper;
import com.daddyzilla.sbengine.sbcore.bridgelayer.accessmanagerutils.DynamicBusHelper;
import com.daddyzilla.sbengine.sbcore.bridgelayer.accessmanagerutils.FacadeRegistryHelper;
import com.daddyzilla.sbengine.sbcore.bridgelayer.accessmanagerutils.FactoryRegistryHelper;
import com.daddyzilla.sbengine.sbcore.bridgelayer.accessmanagerutils.ServiceRegistryHelper;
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
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryclass.NBTFactory;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryclass.SBConfigFactory;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryclass.SBJsonFactory;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryclass.SBTypeFactory;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.PersistentInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.lists.listslogic.CacheListLogic;

import java.util.Collection;
import java.util.Set;
import java.util.function.Function;

public final class AccessManager {

    private static AccessManager INSTANCE;

    private final ProductionRegistry productionRegistry;

    // Production-layer logic
    private final NBTTagListLogic nbtLogic;
    private final SBTypeListLogic typeLogic;
    private final SBConfigManager configManager;

    // Delegated helpers
    private final DynamicBusHelper      bus       = new DynamicBusHelper();
    private final FacadeRegistryHelper  facades   = new FacadeRegistryHelper();
    private final FactoryRegistryHelper factories = new FactoryRegistryHelper();
    private final ServiceRegistryHelper services  = new ServiceRegistryHelper();
    private final CacheRegistryHelper   caches    = new CacheRegistryHelper();

    private AccessManager(ProductionRegistry productionRegistry) {
        this.productionRegistry = productionRegistry;
        this.nbtLogic = new NBTTagListLogic();
        this.typeLogic = new SBTypeListLogic();
        this.configManager = productionRegistry.getSbConfigManager();
    }

    // --- Singleton lifecycle ---
    public static void initialize(ProductionRegistry registry) {
        if (INSTANCE != null) throw new IllegalStateException("AccessManager already initialized");
        INSTANCE = new AccessManager(registry);
    }
    public static AccessManager getInstance() {
        if (INSTANCE == null) throw new IllegalStateException("AccessManager not initialized. Call initialize() first.");
        return INSTANCE;
    }

    // === Facades ===
    public <T> void registerFacade(Class<T> type, T impl) { facades.registerFacade(type, impl); }
    public <T> T getFacade(Class<T> type) { return facades.getFacade(type); }

    // === Dynamic bus (methods + aliases) ===
    public Object use(String name, Object... args) { return bus.invoke(name, args); } // legacy
    public Object invoke(String name, Object... args) { return bus.invoke(name, args); }
    @SuppressWarnings("unchecked")
    public <T> T invokeAs(Class<T> type, String name, Object... args) {
        Object r = bus.invoke(name, args);
        if (r == null) return null;
        if (!type.isInstance(r)) throw new IllegalStateException("Invoke '" + name + "' returned " +
                r.getClass().getName() + ", expected " + type.getName());
        return (T) r;
    }
    public Object tryInvoke(String name, Object... args) {
        try { return bus.invoke(name, args); } catch (Throwable ignored) { return null; }
    }
    public void registerMethod(String canonicalName, Function<Object[], Object> impl) { bus.registerMethod(canonicalName, impl); }
    public void alias(String alias, String canonicalName) { bus.alias(alias, canonicalName); }
    public boolean hasHandler(String name) { return bus.hasHandler(name); }
    public String resolveAlias(String name) { return bus.resolveAlias(name); }

    // === Factories ===
    public <T> void registerFactory(String domain, String name, ServiceFactory<T> factory) { factories.registerFactory(domain, name, factory); }
    public void unregisterFactory(String domain, String name) { factories.unregisterFactory(domain, name); }
    public boolean hasFactory(String domain, String name) { return factories.hasFactory(domain, name); }
    public Object create(String domain, String name, Object... args) { return factories.create(domain, name, args); }
    public <T> T create(Class<T> type, String domain, String name, Object... args) { return factories.create(type, domain, name, args); }

    // === Services ===
    public void registerService(String domain, String name, Object service) { services.registerService(domain, name, service); }
    public Object getService(String domain, String name) { return services.getService(domain, name); }
    public <T> T getService(Class<T> type, String domain, String name) { return services.getService(type, domain, name); }

    // === Caches ===
    public void registerCache(String name, PersistentInterface<?> cache) { caches.registerCache(name, cache); }
    public PersistentInterface<?> getCache(String name) { return caches.getCache(name); }
    public Set<String> getAllCacheNames() { return caches.getAllCacheNames(); }
    public Collection<PersistentInterface<?>> getAllCaches() { return caches.getAllCaches(); }
    public CacheListLogic getCacheListLogic() { return caches.getCacheListLogic(); }

    // === NBT Access ===
    public NBTTagInterface createNBTByName(String name, Object... args) { return productionRegistry.getNbtFacadeManager().createByName(name, args); }
    public NBTTagInterface createNBTById(byte id, Object... args) { return productionRegistry.getNbtFacadeManager().createById(id, args); }
    public NBTTagListLogic getNBTLogic() { return nbtLogic; }
    public NBTFacadeManager<NBTTagInterface> getNbtFacadeManager() { return productionRegistry.getNbtFacadeManager(); }
    public NBTCacheLogic getNbtCache() { return productionRegistry.getNbtCacheLogic(); }
    public NBTFactory getNbtFactory() { return productionRegistry.getNbtFactory(); }

    // === JSON Access ===
    public SBJsonElementLogic createJsonByName(String name, Object... args) { return productionRegistry.getSbJsonFacadeManager().createByName(name, args); }
    public SBJsonElementLogic createJsonById(byte id, Object... args) { return productionRegistry.getSbJsonFacadeManager().createById(id, args); }
    public SBJsonFacadeManager<SBJsonElementLogic> getJsonManager() { return productionRegistry.getSbJsonFacadeManager(); }
    public SBJsonCacheLogic getJsonCache() { return productionRegistry.getSbJsonCacheLogic(); }
    public SBJsonFactory getSbJsonFactory() { return productionRegistry.getSbJsonFactory(); }

    // === SBType Access ===
    public SBTypeInterface<?> getTypeByName(String name) { return getSbTypeFacadeManager().createByName(name); }
    public SBTypeListLogic getTypeLogic() { return typeLogic; }
    public SBTypeCacheLogic getTypeCache() { return productionRegistry.getSbTypeCacheLogic(); }
    public SBTypeFactory getSbTypeFactory() { return productionRegistry.getSbTypeFactory(); }
    public SBTypeFacadeManager<SBTypeInterface<?>> getSbTypeFacadeManager() { return productionRegistry.getSbTypeFacadeManager(); }

    // === Config Access ===
    public SBConfigManager getConfigManager() { return configManager; }
    public SBConfigCacheLogic getConfigCache() { return productionRegistry.getSbConfigCacheLogic(); }
    public SBConfigFactory getSbConfigFactory() { return productionRegistry.getSbConfigFactory(); }
}
