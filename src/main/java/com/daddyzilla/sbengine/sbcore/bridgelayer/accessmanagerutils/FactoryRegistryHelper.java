/**
 * FactoryRegistryHelper
 * ------------------------------------------------------------
 * ROLE:
 *   - Registry for named factories grouped by "domain".
 *   - A domain is a namespace (e.g., "nbt", "json", "types", "ui").
 *   - Each factory creates objects of a particular type, often with args.
 *
 * WHAT IT DOES:
 *   - Keeps a mapping: domain:String -> (name:String -> ServiceFactory<?>).
 *   - Lets you register/unregister factories.
 *   - Lets you create new objects via domain+name lookups.
 *
 * WHO USES IT:
 *   - AccessManager delegates to this helper for all factory operations.
 *   - Factories themselves live in your servicelayer (implement ServiceFactory).
 *   - Higher-level systems (like caches, plugins, adapters) request instances
 *     via AccessManager.create(domain, name, args).
 *
 * WHY IT EXISTS:
 *   - Centralizes factory registration/lookup so you don't scatter maps everywhere.
 *   - Allows multiple domains to co-exist without clashing names.
 *   - Makes runtime extensibility possible (plugins can drop in new factories).
 *
 * THREADING:
 *   - Uses ConcurrentHashMap, safe for multi-threaded registration + lookup.
 *
 * DESIGN NOTES:
 *   - Factories are created once and registered here; they are not auto-discovered.
 *   - You can replace an existing factory by re-registering it.
 *   - This helper doesnâ€™t cache instances â€” it delegates to the factory each call.
 *
 * EXAMPLE:
 *   // Define a factory for Foo:
 *   public class FooFactory implements ServiceFactory<Foo> {
 *       @Override public Foo create(Object... args) {
 *           return new Foo((String) args[0]);
 *       }
 *   }
 *
 *   // Register it:
 *   FactoryRegistryHelper factories = new FactoryRegistryHelper();
 *   factories.registerFactory("demo", "foo", new FooFactory());
 *
 *   // Create objects later:
 *   Foo f1 = factories.create(Foo.class, "demo", "foo", "bar");
 *   Foo f2 = (Foo) factories.create("demo", "foo", "baz");
 */
package com.daddyzilla.sbengine.sbcore.bridgelayer.accessmanagerutils;

import com.daddyzilla.sbengine.sbcore.servicelayer.ServiceFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class FactoryRegistryHelper {
    private final Map<String, Map<String, ServiceFactory<?>>> domains = new ConcurrentHashMap<>();

    /** Register a factory under domain + name. */
    public <T> void registerFactory(String domain, String name, ServiceFactory<T> factory) {
        java.util.Objects.requireNonNull(factory, "factory");
        domains.computeIfAbsent(domain, __unused -> new ConcurrentHashMap<>()).put(name, factory);
    }

    /** Remove a factory by domain + name. */
    public void unregisterFactory(String domain, String name) {
        var m = domains.get(domain);
        if (m != null) m.remove(name);
    }

    /** Check if a factory exists in the given domain. */
    public boolean hasFactory(String domain, String name) {
        var m = domains.get(domain);
        return m != null && m.containsKey(name);
    }

    /** Create an object by domain + name. */
    public Object create(String domain, String name, Object... args) {
        var m = domains.get(domain);
        if (m == null) throw new IllegalArgumentException("No factories for domain: " + domain);
        var f = m.get(name);
        if (f == null) throw new IllegalArgumentException("No factory named '" + name + "' in " + domain);
        return f.create(args);
    }

    /** Typed create, ensures the factory result matches expected type. */
    @SuppressWarnings("unchecked")
    public <T> T create(Class<T> type, String domain, String name, Object... args) {
        Object o = create(domain, name, args);
        if (!type.isInstance(o)) {
            throw new IllegalStateException("Factory " + domain + ":" + name +
                    " produced " + (o == null ? "null" : o.getClass().getName()) +
                    ", expected " + type.getName());
        }
        return (T) o;
    }
}

