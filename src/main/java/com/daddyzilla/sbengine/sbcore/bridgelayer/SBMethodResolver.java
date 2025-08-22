/**
 * ============================================================
 *  SBEngine - SBMethodResolver
 * ------------------------------------------------------------
 *  Layer: Bridge (dynamic invocation contract)
 *
 *  Purpose:
 *   • Defines a universal contract for any SBEngine class
 *     that wishes to expose callable methods by string name.
 *   • Provides plugin-facing dynamic access to methods without
 *     requiring compile-time knowledge of types.
 *
 *  Responsibilities:
 *   • Enumerate supported methods via {@link #getAvailableMethods()}.
 *   • Dynamically execute a method by string key using {@link #invoke}.
 *   • Accept arguments as a {@code Map<String, Object>} to support
 *     flexible, named-parameter invocation.
 *
 *  Key Characteristics:
 *   • Lightweight, reflection-free alternative to Java reflection.
 *   • Designed for safe exposure of engine internals to plugins.
 *   • Integrates with SBEngine's access layer (e.g., caches, registries).
 *
 *  Typical Implementations:
 *   • {@link com.daddyzilla.sbengine.sbcore.componentlayer.componentcache.componentcachelogic.SBComponentCacheLogic}
 *     → exposes cache methods ("resolve", "clear", etc.)
 *   • Registry logic classes
 *     → expose dynamic creation and lookup operations.
 *   • Adapter or facade classes
 *     → surface plugin-safe APIs.
 *
 *  Usage Example (plugin-side):
 *  <pre>{@code
 *  SBMethodResolver resolver = AccessManager.getInstance()
 *       .getJsonCache(); // returns an SBComponentCacheLogic
 *
 *  // Discover methods dynamically
 *  Set<String> methods = resolver.getAvailableMethods();
 *
 *  // Invoke a method dynamically
 *  Object result = resolver.invoke("resolve", Map.of("key", "myObject"));
 *  }</pre>
 *
 *  Notes:
 *   • Method names are typically case-insensitive, but this depends
 *     on the implementation.
 *   • Unknown methods should throw an {@link UnsupportedOperationException}
 *     or {@link IllegalArgumentException}.
 *   • Arguments must be validated inside implementations.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.bridgelayer;

import java.util.Map;
import java.util.Set;

/**
 * Allows an object to expose callable methods by string key.
 * Enables dynamic method access and execution within SBEngine.
 */
public interface SBMethodResolver {

    /**
     * Lists all available method names this resolver supports.
     */
    Set<String> getAvailableMethods();

    /**
     * Resolves a method by name and executes it with the given arguments.
     *
     * @param methodName The name of the method to invoke
     * @param args A map of named arguments (can be empty)
     * @return The result of the method execution (or null if void)
     * @throws IllegalArgumentException if the method doesn't exist or fails
     */
    Object invoke(String methodName, Map<String, Object> args);
}
