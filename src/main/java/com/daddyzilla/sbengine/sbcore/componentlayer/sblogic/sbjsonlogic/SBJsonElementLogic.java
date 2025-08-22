/**
 * ===============================================================
 *  SBEngine - SBJsonElementLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBJson
 *
 *  Purpose
 *  -------
 *  Abstract base logic wrapper for all JSON element types.
 *  Extends SBJsonElementData and provides type-checking,
 *  safe casting, and uniform access methods.
 *
 *  Responsibilities
 *  ----------------
 *  • Identify element type (primitive, object, or array)
 *  • Provide safe getters with fallback defaults
 *  • Wrap SBJsonElementData into the correct logic subclass
 *  • Define contract for accessing underlying data
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic;

import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.*;

/**
 * Logic wrapper for JSON elements implementing behaviors.
 */
public abstract class SBJsonElementLogic extends SBJsonElementData {

    public boolean isPrimitive() {
        return this instanceof SBJsonPrimitiveLogic;
    }

    public boolean isObject() {
        return this instanceof SBJsonObjectLogic;
    }

    public boolean isArray() {
        return this instanceof SBJsonArrayLogic;
    }

    public String getAsString() {
        throw new UnsupportedOperationException("Not a primitive");
    }

    public boolean getAsBoolean() {
        throw new UnsupportedOperationException("Not a primitive");
    }

    public int getAsInt() {
        throw new UnsupportedOperationException("Not a primitive");
    }

    public double getAsDouble() {
        throw new UnsupportedOperationException("Not a primitive");
    }

    public SBJsonObjectLogic getAsSBJsonObject() {
        return (this instanceof SBJsonObjectLogic obj) ? obj : null;
    }

    /**
     * Helper method to safely get string value or a default if not primitive.
     */
    public String getAsStringOrDefault(String defaultValue) {
        if (this instanceof SBJsonPrimitiveLogic prim) {
            try {
                return prim.getAsString();
            } catch (Exception e) {
                // fallback to default on any failure
                return defaultValue;
            }
        }
        return defaultValue;
    }

    public static SBJsonElementLogic wrap(SBJsonElementData data) {
        if (data == null) return null;

        if (data instanceof SBJsonPrimitiveData primitive) {
            return new SBJsonPrimitiveLogic(primitive);
        }
        if (data instanceof SBJsonObjectData obj) {
            return new SBJsonObjectLogic(obj);
        }
        if (data instanceof SBJsonArrayData array) {
            return new SBJsonArrayLogic(array);
        }
        throw new IllegalArgumentException("Unknown SBJsonElementData subtype: " + data.getClass());
    }

    public abstract SBJsonElementData getData();
}
