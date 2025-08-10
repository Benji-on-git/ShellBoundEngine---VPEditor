package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

/**
 * Pure data container for a wrapped integer.
 * No logic, no overrides — just raw structured data.
 */
public class SBIntTypeData {
    public int value;

    public SBIntTypeData(int value) {
        this.value = value;
    }

    // Optional: you can also provide a no-arg constructor if needed for reflection
    public SBIntTypeData() {
    }
}
