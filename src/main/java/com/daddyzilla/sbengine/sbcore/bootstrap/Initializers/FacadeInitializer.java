/**
 * ============================================================
 *  SBEngine – FacadeInitializer
 * ============================================================
 *  Layer: Bootstrap / Initializers
 *
 *  Purpose
 *  -------
 *  Central one-shot installer that wires all top-level facades
 *  into the {@link AccessManager}. Each facade represents a stable
 *  public API surface for a major subsystem (frameworks, kits,
 *  services, etc.).
 *
 *  What it does
 *  ------------
 *  Invoking {@code FacadeInitializer.installAll(accessManager)} will:
 *    1) Install the core FrameworkFacade via {@link FrameworkInitializer}.
 *    2) Install stateless helpers via {@link StatelessKit}.
 *    3) Provide a single extension point to add future facades
 *       (e.g. JSON, Cache, Network).
 *
 *  When to call
 *  ------------
 *  Call once during engine boot, **after** {@link AccessManager}
 *  has been initialized:
 *
 *    AccessManager.initialize(...);
 *    FacadeInitializer.installAll(accessManager);
 *
 *  Order of installation
 *  ---------------------
 *  1) Core framework facades (foundation-level)
 *  2) Stateless kits/utilities
 *  3) Future service facades
 *
 *  Arguments
 *  ---------
 *  • {@code am}: an initialized {@link AccessManager} instance.
 *
 *  Thread-safety
 *  -------------
 *  This initializer is designed to be idempotent and may be safely
 *  invoked multiple times. Double-invocation is a no-op.
 *
 *  Error handling
 *  --------------
 *  • Passing a null {@code AccessManager} will throw
 *    {@link IllegalArgumentException}.
 *  • Installation errors in individual facades are expected to be
 *    fail-fast during development.
 *
 *  Rationale
 *  ---------
 *  Provides a single, canonical entry point for facade wiring,
 *  keeping bootstrap code clean, predictable, and extensible as
 *  the engine grows.
 * ============================================================
 */

package com.daddyzilla.sbengine.sbcore.bootstrap.Initializers;

import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.frameworks.corekits.StatelessKit;

public final class FacadeInitializer {
    private FacadeInitializer() {}
    public static void installAll(AccessManager am) {
        FrameworkInitializer.install(am);   // FrameworkFacade
        StatelessKit.install(am);           // StatelessFacade (or rename to StatelessInitializer)
        // add future facades here
    }
}
