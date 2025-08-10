package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata;

/**
 * Raw data-only NBT tag for an array of long values.
 */
public class LongArrayTagData {
    private String name;
    private long[] value;

    public LongArrayTagData() {
    }

    public LongArrayTagData(long[] value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long[] getValue() {
        return value;
    }

    public void setValue(long[] value) {
        this.value = value;
    }
}
