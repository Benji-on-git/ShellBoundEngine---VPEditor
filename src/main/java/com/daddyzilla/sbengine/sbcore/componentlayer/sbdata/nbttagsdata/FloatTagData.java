/**
 * ============================================================
 *  SBEngine – FloatTagData
 * ============================================================
 *  Layer: Component / SBData / NBT Tags
 *
 *  Purpose
 *  -------
 *  Raw data holder for NBT tags that store a single
 *  32-bit floating-point value. Represents the low-level
 *  storage structure only, without serialization, parsing,
 *  or higher-level logic.
 *
 *  What it defines
 *  ---------------
 *  • {@code name}  – optional string identifier (may be null).
 *  • {@code value} – primitive float payload.
 *
 *  Constructors
 *  ------------
 *  • {@link #FloatTagData()}  
 *    Creates an empty tag with no name and a default value (0.0f).
 *
 *  • {@link #FloatTagData(float)}  
 *    Creates a nameless tag holding the given float value.
 *
 *  Accessors
 *  ---------
 *  • {@link #getName()} / {@link #setName(String)}  
 *    Retrieve or update the tag name.
 *
 *  • {@link #getValue()} / {@link #setValue(float)}  
 *    Retrieve or update the raw float payload.
 *
 *  When to use
 *  -----------
 *  Use this class strictly as the raw storage container in the
 *  sbdata layer. All operational behavior (serialization, JSON/NBT
 *  parsing, numeric conversions, etc.) should live in the matching
 *  logic class (e.g. {@code FloatTagLogic}).
 *
 *  Rationale
 *  ---------
 *  Enforces separation between raw storage (sbdata) and logic
 *  (sblogic), simplifying persistence, caching, and inspection
 *  while avoiding coupling to implementation details.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata;

/**
 * Raw data-only NBT tag for a float value.
 */
public class FloatTagData {
    private String name;
    private float value;

    public FloatTagData() {
    }

    public FloatTagData(float value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public float getValue() {
        return value;
    }

    public void setValue(float value) {
        this.value = value;
    }
}
