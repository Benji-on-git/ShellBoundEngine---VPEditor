package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata;

/**
 * Raw data-only NBT tag for a double value.
 */
public class DoubleTagData {
    private String name;
    private double value;

    public DoubleTagData() {
    }

    public DoubleTagData(double value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }
}
