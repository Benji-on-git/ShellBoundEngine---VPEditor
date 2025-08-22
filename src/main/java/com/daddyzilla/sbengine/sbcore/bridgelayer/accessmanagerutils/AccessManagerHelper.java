/**
 * AccessManagerUtils
 * ------------------------------------------------------------
 * ROLE:
 *   - Small convenience helpers for working with AccessManager's dynamic bus.
 *   - Keeps bootstrapping code (initializers/kits) concise and uniform.
 *
 * WHAT IT DOES:
 *   - Bulk register handlers (registerAll).
 *   - Bulk alias helpers that also add lowercase variants (aliasAll).
 *   - Safe aliasing with a minimal cycle guard (aliasSafe).
 *   - One-shot “register + alias pack” helper for common patterns.
 *
 * WHAT IT DOES NOT DO:
 *   - It does NOT store any state (that’s in AccessManager/DynamicBusHelper).
 *   - It does NOT wrap invoke/tryInvoke (call AccessManager directly).
 *
 * WHO USES IT:
 *   - Bootstrap initializers (RenderingInitializer, CameraShorthand, kits)
 *     when wiring up method handlers and their human-friendly aliases.
 *
 * EXAMPLES:
 *   // 1) Register many methods in one go:
 *   AccessManagerUtils.registerAll(am, Map.of(
 *       "math.add", args -> (int)args[0] + (int)args[1],
 *       "math.mul", args -> (int)args[0] * (int)args[1]
 *   ));
 *
 *   // 2) Alias variants to a canonical:
 *   AccessManagerUtils.aliasAll(am, "math.add", "add", "Add", "ADD");
 *   // This registers both the given alias and its lowercase version.
 *
 *   // 3) Register a handler and a pack of aliases in one call:
 *   AccessManagerUtils.registerWithAliases(am, "render.frame",
 *       a -> { /* draw return null; },
 *       "frame", "present", "draw"
 *   );
 */

 package com.daddyzilla.sbengine.sbcore.bridgelayer.accessmanagerutils;

import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;

import java.util.Locale;
import java.util.Map;
import java.util.function.Function;


public final class AccessManagerHelper {
    private AccessManagerHelper() {}

    /** Register a batch of handlers: name -> impl. */
    public static void registerAll(AccessManager am, Map<String, Function<Object[], Object>> handlers) {
        if (am == null || handlers == null) return;
        handlers.forEach(am::registerMethod);
    }

    /**
     * Add an alias for a canonical name, with a small cycle guard.
     * Also useful if you want a single place to enforce aliasing rules.
     */
    public static void aliasSafe(AccessManager am, String alias, String canonical) {
        if (am == null || alias == null || canonical == null) return;
        String resolved = am.resolveAlias(canonical);
        if (alias.equals(resolved)) {
            throw new IllegalArgumentException("Alias cycle detected: " + alias + " -> " + canonical);
        }
        am.alias(alias, canonical);
    }

    /**
     * Alias many names to a canonical; also registers lowercase variants.
     * E.g., aliasAll(am, "camera.setViewport", "CameraView", "cameraView", "view", "View");
     * Will add both "CameraView" and "cameraview" → "camera.setViewport".
     */
    public static void aliasAll(AccessManager am, String canonical, String... names) {
        if (am == null || canonical == null || names == null) return;
        for (String n : names) {
            if (n == null) continue;
            aliasSafe(am, n, canonical);
            String lower = n.toLowerCase(Locale.ROOT);
            if (!lower.equals(n)) aliasSafe(am, lower, canonical);
        }
    }

    /**
     * Convenience: register a handler and then alias a pack of names to it.
     * Useful in initializers to keep wiring terse and consistent.
     */
    public static void registerWithAliases(
            AccessManager am,
            String canonical,
            Function<Object[], Object> impl,
            String... aliases
    ) {
        if (am == null || canonical == null || impl == null) return;
        am.registerMethod(canonical, impl);
        aliasAll(am, canonical, aliases);
    }
}
