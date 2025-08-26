package com.daddyzilla.sbengine.sbcore.servicelayer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ServiceRegistry {
    private final Map<String, Map<String, ServiceFactory<?>>> factories = new ConcurrentHashMap<>();
    private final Map<String, Map<String, Object>>            services  = new ConcurrentHashMap<>();

    private static String key(String s) {
        if (s == null || s.isBlank()) throw new IllegalArgumentException("key must not be null/blank");
        return s.trim().toLowerCase();
    }
    private static <V> Map<String, V> bucket(Map<String, Map<String, V>> root, String domain) {
        return root.computeIfAbsent(key(domain), __unused -> new ConcurrentHashMap<>());
    }

    // --- Factories ---
    public <T> void registerFactory(String domain, String name, ServiceFactory<T> factory) {
        if (factory == null) throw new IllegalArgumentException("factory == null");
        bucket(factories, domain).put(key(name), factory);
    }
    public void unregisterFactory(String domain, String name) {
        bucket(factories, domain).remove(key(name));
    }
    public boolean hasFactory(String domain, String name) {
        return bucket(factories, domain).containsKey(key(name));
    }
    public Object create(String domain, String name, Object... args) {
        ServiceFactory<?> f = bucket(factories, domain).get(key(name));
        if (f == null) throw new IllegalArgumentException("No factory for " + domain + ":" + name);
        return f.create(args == null ? new Object[0] : args);
    }
    @SuppressWarnings("unchecked")
    public <T> T create(Class<T> type, String domain, String name, Object... args) {
        Object o = create(domain, name, args);
        if (o == null) return null;
        if (!type.isInstance(o)) {
            throw new ClassCastException("Factory " + domain + ":" + name +
                    " produced " + o.getClass().getName() + " not " + type.getName());
        }
        return (T) o;
    }

    // --- Services ---
    public void registerService(String domain, String name, Object service) {
        if (service == null) throw new IllegalArgumentException("service == null");
        bucket(services, domain).put(key(name), service);
    }
    public Object getService(String domain, String name) {
        return bucket(services, domain).get(key(name));
    }
    @SuppressWarnings("unchecked")
    public <T> T getService(Class<T> type, String domain, String name) {
        Object o = getService(domain, name);
        if (o == null) return null;
        if (!type.isInstance(o)) {
            throw new ClassCastException("Service " + domain + ":" + name +
                    " is " + o.getClass().getName() + " not " + type.getName());
        }
        return (T) o;
    }
}

