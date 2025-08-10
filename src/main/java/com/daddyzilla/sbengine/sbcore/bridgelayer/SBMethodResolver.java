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
