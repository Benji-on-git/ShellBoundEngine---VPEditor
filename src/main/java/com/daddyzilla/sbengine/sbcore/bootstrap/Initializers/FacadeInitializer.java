// bootstrap/Initializers/FacadeInitializer.java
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
