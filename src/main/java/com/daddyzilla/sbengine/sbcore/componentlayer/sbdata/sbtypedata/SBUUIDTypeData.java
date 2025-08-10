package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

import java.util.UUID;

/**
 * Pure data-only container for a UUID.
 */
public class SBUUIDTypeData {
    public UUID value;

    public SBUUIDTypeData(UUID value) {
        this.value = value;
    }

    public SBUUIDTypeData() {
    }
}
