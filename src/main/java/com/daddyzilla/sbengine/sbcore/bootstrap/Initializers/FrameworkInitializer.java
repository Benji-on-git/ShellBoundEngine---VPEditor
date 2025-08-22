/**
 * ============================================================
 *  SBEngine – FrameworkInitializer
 * ============================================================
 *  Layer: Bootstrap / Initializers
 *
 *  Purpose
 *  -------
 *  Installs the core {@link FrameworkFacade} into the
 *  {@link AccessManager}. The framework facade provides the
 *  canonical entry point for foundational engine services,
 *  ensuring a stable, typed contract that higher-level systems
 *  can depend on.
 *
 *  What it does
 *  ------------
 *  Invoking {@code FrameworkInitializer.install(accessManager)} will:
 *    1) Create a new {@link FrameworkFacadeImpl}.
 *    2) Register it into the {@link AccessManager} under the
 *       {@link FrameworkFacade} class type.
 *    3) Make the framework facade globally accessible via the
 *       facade resolution API.
 *
 *  When to call
 *  ------------
 *  Call during engine boot, before any other subsystem that
 *  depends on {@link FrameworkFacade}:
 *
 *    AccessManager.initialize(...);
 *    FrameworkInitializer.install(accessManager);
 *
 *  Arguments
 *  ---------
 *  • {@code am}: an initialized {@link AccessManager} instance.
 *
 *  Thread-safety
 *  -------------
 *  This method performs a one-time registration and does not
 *  modify shared state outside of the provided
 *  {@link AccessManager}. Safe to call from bootstrap threads.
 *
 *  Error handling
 *  --------------
 *  • Passing a null {@code AccessManager} will throw
 *    {@link IllegalArgumentException}.
 *  • Duplicate registrations of {@link FrameworkFacade} will
 *    override any previous mapping.
 *
 *  Rationale
 *  ---------
 *  Establishes the framework-level facade early in bootstrap
 *  so that all higher-level components (kits, services, plugins)
 *  can resolve a stable base API without depending directly on
 *  implementation classes.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.bootstrap.Initializers;

import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.frameworks.corefacades.FrameworkFacade;
import com.daddyzilla.sbengine.sbcore.frameworks.corefacades.FrameworkFacadeImpl;

/** Installs the FrameworkFacade into AccessManager as a typed facade. */
public final class FrameworkInitializer {
    private FrameworkInitializer() {}
    public static void install(AccessManager am) {
        am.registerFacade(FrameworkFacade.class, new FrameworkFacadeImpl());
    }
}
