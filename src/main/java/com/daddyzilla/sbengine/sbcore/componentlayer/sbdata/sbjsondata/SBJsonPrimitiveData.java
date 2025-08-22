/**
 * ============================================================
 *  SBEngine - SBJsonPrimitiveData
 * ------------------------------------------------------------
 *  Layer: Component (Data) — JSON Model
 *
 *  Purpose:
 *   • Data-only holder for a JSON primitive value represented as
 *     a single canonical String (including numbers, booleans, "null").
 *
 *  Design:
 *   • Stores the primitive as String; no parsing or validation here.
 *   • Logic layer (e.g., SBJsonPrimitiveLogic) performs type checks
 *     and conversions (isNumber, getAsInt/Long/Double/Boolean, etc.).
 *
 *  Notes:
 *   • Null constructor input is stored as the literal "null".
 *   • Overrides {@link #isPrimitive()} to identify node kind.
 *   • {@link #getAsString()} returns the raw stored String.
 * ============================================================
 */

package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata;

public class SBJsonPrimitiveData extends SBJsonElementData {

    /** Canonical string form of the primitive (number/boolean/string/"null"). */
    private String value;

    // ---- Constructors ----

    public SBJsonPrimitiveData(String value) {
        this.value = (value == null) ? "null" : value;
    }

    public SBJsonPrimitiveData(int value)       { this(String.valueOf(value)); }
    public SBJsonPrimitiveData(long value)      { this(String.valueOf(value)); }
    public SBJsonPrimitiveData(double value)    { this(String.valueOf(value)); }
    public SBJsonPrimitiveData(boolean value)   { this(String.valueOf(value)); }
    public SBJsonPrimitiveData(byte value)      { this(String.valueOf(value)); }

    // ---- Accessors ----

    /** @return the raw canonical String value (may be "null"). */
    public String getValue() {
        return value;
    }

    /** Sets the raw canonical String value (null becomes "null"). */
    public void setValue(String value) {
        this.value = (value == null) ? "null" : value;
    }

    // ---- SBJsonElementData overrides ----

    @Override
    public boolean isPrimitive() {
        return true;
    }

    /** For primitives, the string form is the stored value. */
    @Override
    public String getAsString() {
        return getValue();
    }

    // Intentionally do NOT override numeric/boolean getters here.
    // Parsing and type checks are handled by SBJsonPrimitiveLogic,
    // which aligns with your existing design.
}
