/**
 * ============================================================
 *  SBEngine – StatelessKit
 * ============================================================
 *  Layer: Frameworks / CoreKits
 *
 *  Purpose
 *  -------
 *  Bootstrap installer for the {@link StatelessFacade}. Registers
 *  {@link StatelessFacadeImpl} with the {@link AccessManager} so
 *  that world/screen math and zoom helpers are globally available
 *  through the engine’s dynamic access system.
 *
 *  What it does
 *  ------------
 *  • Registers:
 *      - {@code StatelessFacade.class} → {@code new StatelessFacadeImpl()}
 *
 *  • Provides a single static entrypoint:
 *      - {@link #install(AccessManager)} → installs the facade.
 *
 *  Usage
 *  -----
 *  Call once during bootstrap (after {@code AccessManager.initialize()}):
 *
 *    StatelessKit.install(accessManager);
 *
 *  Then resolve the facade anywhere:
 *
 *    StatelessFacade sf = accessManager.resolve(StatelessFacade.class);
 *    StatelessFacade.PointF pt = sf.worldToScreenF(wx, wy, cam, sw, sh);
 *
 *  Rationale
 *  ---------
 *  Keeps installation of the stateless math/projection facade
 *  isolated in a dedicated kit, consistent with other SBEngine
 *  kits (e.g. {@code Graphics2DKit}, {@code TextKit}). This ensures
 *  a uniform bootstrap process and makes dependency injection
 *  predictable and consistent across modules.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.frameworks.corekits;

import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.frameworks.coreinterfaces.StatelessFacade;

public final class StatelessKit {
    private StatelessKit() {}
    public static void install(AccessManager am) {
        am.registerFacade(StatelessFacade.class, new StatelessFacadeImpl());
    }
}
