package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

public class SBBooleanTypeData {
    public boolean value;

    public SBBooleanTypeData() {}

    public SBBooleanTypeData(boolean value) {
        this.value = value;
    }

    public boolean get() {
        return value;
    }

    public void set(boolean value) {
        this.value = value;
    }
}
