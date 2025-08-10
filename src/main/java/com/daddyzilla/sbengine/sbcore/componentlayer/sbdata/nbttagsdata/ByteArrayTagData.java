package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata;

/**
 * Raw data-only NBT tag for byte arrays.
 */
public class ByteArrayTagData {

    private String name;
    private byte[] value;

    public ByteArrayTagData() {
        this.name = "";
        this.value = new byte[0];
    }

    public ByteArrayTagData(byte[] value) {
        this.name = "";
        this.value = (value == null) ? new byte[0] : value;
    }

    public ByteArrayTagData(String name, byte[] value) {
        this.name = (name == null) ? "" : name;
        this.value = (value == null) ? new byte[0] : value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = (name == null) ? "" : name;
    }

    public byte[] getValue() {
        return value;
    }

    public void setValue(byte[] value) {
        this.value = (value == null) ? new byte[0] : value;
    }
}
