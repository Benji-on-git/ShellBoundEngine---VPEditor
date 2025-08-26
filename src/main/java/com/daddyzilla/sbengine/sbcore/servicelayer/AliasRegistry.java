package com.daddyzilla.sbengine.sbcore.servicelayer;

import com.daddyzilla.sbengine.sbcore.accesspoint.SBAccess;
import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;

/**
 * Central place to bind aliases so SBAccess.call()/use()/invoke() can reach
 * factories, services, helpers, or any registered method through one surface.
 */
public final class AliasRegistry {

    private AliasRegistry() {}

    private static AccessManager am() {
        return SBAccess.getAccessManager();
    }

    /** Alias a FACTORY as a callable method (and attach extra aliases). */
    public static void factory(String canonical, String domain, String name, String... also) {
        am().registerMethod(canonical, args -> SBAccess.create(domain, name, args));
        for (String a : also) am().alias(a, canonical);
    }

    /** Alias a SERVICE lookup as a callable method. Returns the service instance. */
    public static void service(String canonical, String domain, String name, String... also) {
        am().registerMethod(canonical, __unused -> SBAccess.getService(domain, name));
        for (String a : also) am().alias(a, canonical);
    }

    /** Alias a HELPER lookup (adapter) as a callable method. Returns the helper instance. */
    public static <T> void helper(String canonical, Class<T> type, String... also) {
        am().registerMethod(canonical, __unused -> SBAccess.as(type));
        for (String a : also) am().alias(a, canonical);
    }

    /** Alias an EXISTING registered method under more names. */
    public static void methodAliases(String canonicalExisting, String... also) {
        for (String a : also) am().alias(a, canonicalExisting);
    }
}

