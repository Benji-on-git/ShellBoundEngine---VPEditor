/**
 * ============================================================
 *  SBEngine – KitInitializer
 * ============================================================
 *  Layer: Bootstrap / Initializers
 *
 *  Purpose
 *  -------
 *  Aggregates and installs all core “kit” modules into the
 *  {@link AccessManager}. Kits expose dynamic-bus APIs for
 *  subsystems such as text, graphics, and UI, giving plugins
 *  and runtime scripts a stable entry point without binding
 *  directly to implementation classes.
 *
 *  What it does
 *  ------------
 *  Invoking {@code KitInitializer.installAll()} will:
 *    1) Retrieve the singleton {@link AccessManager} via
 *       {@code AccessManager.getInstance()}.
 *    2) Install the following core kits:
 *         • {@link TextKit}      – text rendering & management
 *         • {@link Graphics2DKit} – 2D drawing and rendering utilities
 *         • {@link UiKit}         – UI widget helpers (migrated from UiKitInitializer)
 *    3) Provide an extension point for registering future kits
 *       (e.g. InputKit, GeometryKit, AudioKit).
 *
 *  When to call
 *  ------------
 *  Call once during engine boot, **after**
 *  {@link AccessManager#initialize(...)} has completed:
 *
 *    AccessManager.initialize(...);
 *    KitInitializer.installAll();
 *
 *  Arguments
 *  ---------
 *  • None (the initializer fetches the global {@link AccessManager} instance).
 *
 *  Thread-safety
 *  -------------
 *  Relies on {@link AccessManager#getInstance()}, which must be
 *  initialized before invocation. Safe for single-threaded bootstrap
 *  contexts; idempotent if called multiple times.
 *
 *  Error handling
 *  --------------
 *  • If {@link AccessManager#getInstance()} is null/uninitialized,
 *    a runtime error will occur.
 *  • Kit-level registration errors will propagate from the
 *    respective {@code install(...)} methods.
 *
 *  Rationale
 *  ---------
 *  Provides a single, canonical entry point to wire all dynamic
 *  kits, keeping bootstrap code clean and extensible. Centralizing
 *  kit installation here avoids scattering install calls across
 *  different bootstrappers.
 * ============================================================
 */

package com.daddyzilla.sbengine.sbcore.bootstrap.Initializers;

import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.frameworks.corekits.Graphics2DKit;
import com.daddyzilla.sbengine.sbcore.frameworks.corekits.TextKit;
import com.daddyzilla.sbengine.sbcore.frameworks.corekits.UiKit; // <— added

/**
 * Aggregates all core dynamic-bus kits. Call once after AccessManager.initialize(...).
 */
public final class KitInitializer {
    private KitInitializer() {}

    public static void installAll() {
        AccessManager am = AccessManager.getInstance();

        // Core kits
        TextKit.install(am);
        Graphics2DKit.install(am);

        // UI kit (moved from UiKitInitializer)
        UiKit.install(am);

        // Add future kits here (InputKit, GeometryKit, etc.)
    }
}
