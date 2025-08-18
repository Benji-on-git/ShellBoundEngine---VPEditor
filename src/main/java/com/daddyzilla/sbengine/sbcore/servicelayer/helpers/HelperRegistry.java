package com.daddyzilla.sbengine.sbcore.servicelayer.helpers;

import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;

public final class HelperRegistry {
    private HelperRegistry() {}

    public static final String DOMAIN = "helpers";
    public static final String NAME   = "core";

    public static void register(AccessManager am) {
        am.registerService(DOMAIN, NAME, new CoreHelperImpl());
    }
}
