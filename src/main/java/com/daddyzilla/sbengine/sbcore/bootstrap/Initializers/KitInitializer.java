// File: src/main/java/com/daddyzilla/sbengine/sbcore/bootstrap/Initializers/KitInitializer.java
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
