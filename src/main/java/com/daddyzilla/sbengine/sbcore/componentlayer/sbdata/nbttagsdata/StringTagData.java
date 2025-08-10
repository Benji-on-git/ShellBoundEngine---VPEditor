package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata;

/**
 * Raw data-only NBT tag for a string value.
 */
public class StringTagData {
    private String name;
    private String value;

    public StringTagData() {
    }

    public StringTagData(String value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
