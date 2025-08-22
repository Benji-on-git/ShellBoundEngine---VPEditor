package com.daddyzilla.sbengine.sbcore.frameworks.corekits;

import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.frameworks.coreinterfaces.StatelessFacade;

public final class StatelessKit {
    private StatelessKit() {}
    public static void install(AccessManager am) {
        am.registerFacade(StatelessFacade.class, new StatelessFacadeImpl());
    }
}
