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
