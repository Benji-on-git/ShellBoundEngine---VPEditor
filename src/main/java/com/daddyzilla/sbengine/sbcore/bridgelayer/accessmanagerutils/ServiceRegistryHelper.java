/**
 * ServiceRegistryHelper
 * ------------------------------------------------------------
 * ROLE:
 *   - A lightweight runtime registry for global/shared services.
 *   - Services are long-lived objects (singletons, managers, facades).
 *   - Unlike factories (which create new instances), services are
 *     registered once and reused by multiple systems.
 *
 * WHAT IT DOES:
 *   - Keeps a mapping: domain:String -> (name:String -> service:Object).
 *   - Lets you register and retrieve services by domain and name.
 *   - Supports typed retrieval with runtime type checking.
 *
 * WHO USES IT:
 *   - AccessManager delegates to this for service management.
 *   - Systems that need shared singletons (e.g., rendering pipeline,
 *     asset managers, plugin managers, caches) are registered here.
 *
 * WHY IT EXISTS:
 *   - Centralizes service registration, preventing static globals.
 *   - Allows multiple independent domains of services without clashes.
 *   - Provides safe typed access to avoid casting everywhere.
 *
 * THREADING:
 *   - Uses ConcurrentHashMap, safe for multi-threaded registration + access.
 *
 * DESIGN NOTES:
 *   - Register services explicitly; nothing is auto-discovered.
 *   - Overwrites are allowed â€” last registration wins.
 *   - This does not enforce lifecycle (start/stop); caller manages that.
 *
 * EXAMPLE:
 *   // A simple service
 *   public final class LoggingService {
 *       public void log(String msg) { System.out.println(msg); }
 *   }
 *
 *   // Register it
 *   ServiceRegistryHelper services = new ServiceRegistryHelper();
 *   services.registerService("core", "logger", new LoggingService());
 *
 *   // Access it later
 *   LoggingService log = services.getService(LoggingService.class, "core", "logger");
 *   log.log("Hello from service registry!");
 */

 package com.daddyzilla.sbengine.sbcore.bridgelayer.accessmanagerutils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ServiceRegistryHelper {
    private final Map<String, Map<String, Object>> domains = new ConcurrentHashMap<>();

    /** Register a service under domain + name. */
    public void registerService(String domain, String name, Object service) {
        domains.computeIfAbsent(domain, __unused -> new ConcurrentHashMap<>())
               .put(name, java.util.Objects.requireNonNull(service));
    }

    /** Retrieve a service by domain + name. */
    public Object getService(String domain, String name) {
        var m = domains.get(domain);
        if (m == null) throw new IllegalArgumentException("No services for domain: " + domain);
        var s = m.get(name);
        if (s == null) throw new IllegalArgumentException("No service named '" + name + "' in " + domain);
        return s;
    }

    /** Typed retrieval with runtime type checking. */
    @SuppressWarnings("unchecked")
    public <T> T getService(Class<T> type, String domain, String name) {
        Object s = getService(domain, name);
        if (!type.isInstance(s)) {
            throw new IllegalStateException("Service " + domain + ":" + name +
                    " is " + (s == null ? "null" : s.getClass().getName()) +
                    ", expected " + type.getName());
        }
        return (T) s;
    }
}

