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
