package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata;

/**
 * Raw data-only NBT tag for a single byte value.
 */
public class ByteTagData {
    private String name;
    private byte value;

    public ByteTagData() {
    }

    public ByteTagData(byte value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public byte getValue() {
        return value;
    }

    public void setValue(byte value) {
        this.value = value;
    }
}
