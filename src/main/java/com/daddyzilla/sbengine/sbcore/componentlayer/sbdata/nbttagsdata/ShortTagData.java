package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata;

/**
 * Raw data-only NBT tag for a single short value.
 */
public class ShortTagData {
    private String name;
    private short value;

    public ShortTagData() {
    }

    public ShortTagData(short value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public short getValue() {
        return value;
    }

    public void setValue(short value) {
        this.value = value;
    }
}
