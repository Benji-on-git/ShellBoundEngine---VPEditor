/**
 * FacadeRegistryHelper
 * ------------------------------------------------------------
 * ROLE:
 *   - Central registry for typed "facades" (interfaces) that expose
 *     stable, strongly-typed entry points into core services.
 *
 * WHAT IT DOES:
 *   - Stores a mapping: Interface Class<?> -> implementation instance.
 *   - Enforces that the key is an INTERFACE and the instance implements it.
 *   - Provides fast, threadsafe lookup for consumers (e.g., SBAccess.as(...)).
 *
 * WHO USES IT:
 *   - Owned by AccessManager; public methods delegate here.
 *   - Bootstrap/initializers register facades during engine startup.
 *   - Callers retrieve them via:
 *       AccessManager.getFacade(MyFacade.class)
 *       SBAccess.as(MyFacade.class)
 *
 * WHY IT EXISTS:
 *   - Gives you a strongly-typed surface for common, high-value services
 *     (e.g., CoreHelper, Metrics, Telemetry, AssetLoader) so callers don't
 *     need to know any implementation details or string keys.
 *   - Keeps the dynamic-bus (string) layer separate from the typed façade layer.
 *
 * THREADING:
 *   - Backed by ConcurrentHashMap for safe concurrent register/lookup.
 *
 * DESIGN NOTES:
 *   - You can swap implementations by re-registering the interface key.
 *   - Intentionally minimal: only register + get; lifecycle is controlled by bootstrap.
 *
 * EXAMPLE:
 *   // Define an interface somewhere central:
 *   public interface MetricsFacade {
 *       void count(String name, long n);
 *   }
 *
 *   // In an initializer:
 *   FacadeRegistryHelper facades = new FacadeRegistryHelper();
 *   facades.registerFacade(MetricsFacade.class, new MetricsFacade() {
 *       public void count(String name, long n) { /* send to statsd *}
 * 
 *
 *   Later, in a caller:
 *   MetricsFacade m = facades.getFacade(MetricsFacade.class);
 *   m.count("frames.rendered", 1);
 */

 package com.daddyzilla.sbengine.sbcore.bridgelayer.accessmanagerutils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class FacadeRegistryHelper {
    private final Map<Class<?>, Object> facades = new ConcurrentHashMap<>();

    /** Register/replace a typed façade implementation. */
    public <T> void registerFacade(Class<T> type, T impl) {
        if (type == null || impl == null) throw new IllegalArgumentException("type/impl must not be null");
        if (!type.isInterface()) throw new IllegalArgumentException("Facade type must be an interface: " + type);
        if (!type.isInstance(impl)) throw new IllegalArgumentException("Impl does not implement " + type.getName());
        facades.put(type, impl);
    }

    /** Retrieve a typed façade (throws if not present). */
    @SuppressWarnings("unchecked")
    public <T> T getFacade(Class<T> type) {
        Object obj = facades.get(type);
        if (obj == null) throw new IllegalStateException("No facade registered for: " + type.getName());
        return (T) obj;
    }
}
