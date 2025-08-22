/**
 * DynamicBusHelper
 * ------------------------------------------------------------
 * ROLE:
 *   - Provides a lightweight dynamic "method bus" inside SBEngine.
 *   - Lets you register handlers under canonical string keys, define
 *     aliases for those handlers, and invoke them dynamically.
 *
 * WHAT IT DOES:
 *   - Maps String identifiers -> Function<Object[], Object>.
 *   - Resolves aliases (so "render.frame" and "rf" can point to the same handler).
 *   - Executes handlers with arbitrary argument lists at runtime.
 *   - Supports introspection (list handlers, aliases).
 *   - Supports safe unregistering of handlers/aliases.
 *
 * WHO USES IT:
 *   - Owned by AccessManager, which delegates all invoke/register/alias calls here.
 *   - Used by SBAccess (facade) indirectly, so tools/modules can simply call
 *     SBAccess.invoke("name", args...) without caring about wiring.
 *   - Populated by bootstrap/initializer classes (e.g., RenderingInitializer,
 *     RenderInterfaceKit, CameraShorthand, etc.) to expose engine operations
 *     as dynamic commands.
 *   - Consumed by editor modules, runtime systems, or plugins that want
 *     to execute those commands dynamically.
 *
 * WHY IT EXISTS:
 *   - Decouples string-driven dynamic invocation from engine internals.
 *   - Provides a flexible extension point for modules and plugins without
 *     compile-time dependencies.
 *   - Makes the dynamic API layer consistent (everything funnels through AccessManager).
 *
 * THREADING:
 *   - Backed by ConcurrentHashMap to allow safe concurrent registration/invocation.
 *   - Alias chains are resolved defensively to avoid infinite loops.
 *
 * DESIGN NOTES:
 *   - Aliases always resolve down to a canonical name.
 *   - Cycles are prevented with hop limits.
 *   - Supports diagnostics and debugging via snapshot methods.
 *
 * EXAMPLE:
 *   // In some Initializer:
 *   DynamicBusHelper bus = new DynamicBusHelper();
 *   bus.registerMethod("math.add", args -> (int)args[0] + (int)args[1]);
 *   bus.alias("add", "math.add");
 *
 *   // Later, in a caller:
 *   Object sum = bus.invoke("add", 2, 3); // returns 5
 *
 *   // Integration:
 *   AccessManager.invoke("add", 2, 3); // delegates to bus internally
 */

package com.daddyzilla.sbengine.sbcore.bridgelayer.accessmanagerutils;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.concurrent.ConcurrentHashMap;

public final class DynamicBusHelper {
    private final Map<String, Function<Object[], Object>> handlers = new ConcurrentHashMap<>();
    private final Map<String, String> aliases = new ConcurrentHashMap<>();

    /** Resolve alias -> handler and execute. */
    public Object invoke(String name, Object... args) {
        String key = resolveAlias(name);
        Function<Object[], Object> fn = handlers.get(key);
        if (fn == null) {
            throw new IllegalArgumentException("No handler for: " + name + " (resolved: " + key + ")");
        }
        return fn.apply(args);
    }

    /** Register a canonical handler. */
    public void registerMethod(String canonicalName, Function<Object[], Object> impl) {
        requireNonEmpty(canonicalName, "canonicalName");
        if (impl == null) throw new IllegalArgumentException("impl must not be null");
        handlers.put(canonicalName, impl);
        aliases.putIfAbsent(canonicalName, canonicalName);
    }

    /** Add an alias that resolves to a canonical name. */
    public void alias(String alias, String canonicalName) {
        requireNonEmpty(alias, "alias");
        requireNonEmpty(canonicalName, "canonicalName");
        // Basic cycle guard
        String resolved = resolveAlias(canonicalName);
        if (alias.equals(resolved)) {
            throw new IllegalArgumentException("Alias cycle detected: " + alias + " -> " + canonicalName);
        }
        aliases.put(alias, canonicalName);
    }

    /** Remove a canonical handler (and any aliases that pointed to it). */
    public void unregisterMethod(String canonicalName) {
        if (canonicalName == null) return;
        handlers.remove(canonicalName);
        aliases.entrySet().removeIf(e -> canonicalName.equals(e.getValue()));
    }

    /** Remove one alias only. */
    public void removeAlias(String alias) {
        if (alias != null) aliases.remove(alias);
    }

    /** True if a handler exists after alias resolution. */
    public boolean hasHandler(String name) {
        String key = resolveAlias(name);
        return handlers.containsKey(key);
    }

    /** Expose the resolved name (follows chains defensively). */
    public String resolveAlias(String name) {
        if (name == null) return null;
        String cur = name;
        for (int i = 0; i < 16; i++) {
            String next = aliases.get(cur);
            if (next == null) return cur;
            if (next.equals(cur)) return cur;
            cur = next;
        }
        return cur;
    }

    /** Optional: for diagnostics/tools */
    public Set<String> listCanonicalNames() { return handlers.keySet(); }
    /** Optional: for diagnostics/tools */
    public Map<String, String> snapshotAliases() { return Map.copyOf(aliases); }

    private static void requireNonEmpty(String s, String label) {
        if (s == null || s.isEmpty()) throw new IllegalArgumentException(label + " must not be null/empty");
    }
}
