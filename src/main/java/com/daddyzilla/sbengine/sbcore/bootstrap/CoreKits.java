package com.daddyzilla.sbengine.sbcore.bootstrap;

import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.bootstrap.kits.TextKit;
import com.daddyzilla.sbengine.sbcore.bootstrap.kits.Graphics2DKit;

/**
 * One-liner to install all core dynamic-bus kits (beyond RenderingInitializer).
 */
public final class CoreKits {
    private CoreKits() {}

    public static void installAll() {
        AccessManager am = AccessManager.getInstance();
        TextKit.install(am);
        Graphics2DKit.install(am);
        // add more kits here as you grow (InputKit, GeometryKit, etc.)
    }
}
