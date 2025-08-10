package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata;

/**
 * Data-only class representing a JSON primitive stored as a string.
 */
public class SBJsonPrimitiveData extends SBJsonElementData {

    private String value;

    // === Primary String constructor ===
    public SBJsonPrimitiveData(String value) {
        this.value = sanitize(value);
    }

    // === Overloaded constructors for all primitive types ===

    public SBJsonPrimitiveData(Number number) {
        this.value = sanitize(number);
    }

    public SBJsonPrimitiveData(Boolean bool) {
        this.value = sanitize(bool);
    }

    public SBJsonPrimitiveData(Character c) {
        this.value = sanitize(c);
    }

    public SBJsonPrimitiveData(byte b) {
        this.value = String.valueOf(b);
    }

    public SBJsonPrimitiveData(int i) {
        this.value = String.valueOf(i);
    }

    public SBJsonPrimitiveData(long l) {
        this.value = String.valueOf(l);
    }

    public SBJsonPrimitiveData(float f) {
        this.value = String.valueOf(f);
    }

    public SBJsonPrimitiveData(double d) {
        this.value = String.valueOf(d);
    }

    public SBJsonPrimitiveData(boolean b) {
        this.value = String.valueOf(b);
    }

    public SBJsonPrimitiveData(char c) {
        this.value = String.valueOf(c);
    }

    // === Accessors ===

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = sanitize(value);
    }

    // === Internal null-safety helpers ===

    private String sanitize(Object obj) {
        return (obj == null) ? "null" : String.valueOf(obj);
    }
}
