package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata;

/**
 * Abstract base class for all JSON element types.
 * Provides type-safe accessors and identity checks.
 * No logic or serialization should exist here.
 */
public abstract class SBJsonElementData {

    public String getAsString() {
        throw unsupported("String");
    }

    public int getAsInt() {
        throw unsupported("int");
    }

    public long getAsLong() {
        throw unsupported("long");
    }

    public float getAsFloat() {
        throw unsupported("float");
    }

    public double getAsDouble() {
        throw unsupported("double");
    }

    public boolean getAsBoolean() {
        throw unsupported("boolean");
    }

    public boolean isPrimitive() {
        return false;
    }

    public boolean isObject() {
        return false;
    }

    public boolean isArray() {
        return false;
    }

    private UnsupportedOperationException unsupported(String targetType) {
        return new UnsupportedOperationException(
            getClass().getSimpleName() + " cannot be converted to " + targetType
        );
    }
}
