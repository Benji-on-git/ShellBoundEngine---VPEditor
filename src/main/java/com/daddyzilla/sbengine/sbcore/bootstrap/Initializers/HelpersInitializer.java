/**
 * ============================================================
 *  SBEngine – HelpersInitializer
 * ============================================================
 *  Layer: Bootstrap / Initializers
 *
 *  Purpose
 *  -------
 *  Installs and wires the global {@link HelperRegistry} into the
 *  active {@link AccessManager}. The helper registry exposes a
 *  curated set of utility helpers that can be dynamically resolved
 *  by plugins, facades, and runtime scripts.
 *
 *  What it does
 *  ------------
 *  Invoking {@code HelpersInitializer.init()} will:
 *    1) Retrieve the singleton {@link AccessManager} via
 *       {@code AccessManager.getInstance()}.
 *    2) Pass it to {@link HelperRegistry#register(AccessManager)}
 *       for global helper registration.
 *    3) Mark initialization as complete so further calls are no-ops.
 *
 *  When to call
 *  ------------
 *  Call once during engine boot, **after**
 *  {@link AccessManager#initialize(...)} has completed:
 *
 *    AccessManager.initialize(...);
 *    HelpersInitializer.init();
 *
 *  Arguments
 *  ---------
 *  • None (uses {@code AccessManager.getInstance()} internally).
 *
 *  Thread-safety
 *  -------------
 *  Uses double-checked locking on the class object to guarantee
 *  one-time initialization across threads.
 *
 *  Error handling
 *  --------------
 *  • If {@code AccessManager.getInstance()} is null or uninitialized,
 *    a runtime error will occur inside {@link HelperRegistry}.
 *  • Additional calls after initialization are silently ignored.
 *
 *  Rationale
 *  ---------
 *  Provides a clean, bootstrap-safe hook to expose shared helpers
 *  globally, ensuring all higher-level systems can resolve them
 *  without manual registration in each module.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.bootstrap.Initializers;

import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.servicelayer.helpers.HelperRegistry;

public final class HelpersInitializer {
    private HelpersInitializer() {}
    private static volatile boolean INIT = false;

    public static void init() {
        if (INIT) return;
        synchronized (HelpersInitializer.class) {
            if (INIT) return;
            HelperRegistry.register(AccessManager.getInstance());
            INIT = true;
        }
    }
}
