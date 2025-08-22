/**
 * ============================================================
 *  SBEngine – DoubleTagData
 * ============================================================
 *  Layer: Component / SBData / NBT Tags
 *
 *  Purpose
 *  -------
 *  Raw data holder for NBT tags that store a single double-precision
 *  floating-point value. Represents the low-level storage model only,
 *  without parsing, serialization, or behavioral logic.
 *
 *  What it defines
 *  ---------------
 *  • {@code name}  – optional string identifier (may be null).
 *  • {@code value} – primitive double payload.
 *
 *  Constructors
 *  ------------
 *  • {@link #DoubleTagData()}  
 *    Creates an empty tag with no name and a default value (0.0).
 *
 *  • {@link #DoubleTagData(double)}  
 *    Creates a nameless tag holding the given double.
 *
 *  Accessors
 *  ---------
 *  • {@link #getName()} / {@link #setName(String)}  
 *    Retrieve or update the tag name.
 *
 *  • {@link #getValue()} / {@link #setValue(double)}  
 *    Retrieve or update the raw double payload.
 *
 *  When to use
 *  -----------
 *  Use this class strictly as the raw storage container in the
 *  sbdata layer. All behavior (serialization, parsing, etc.)
 *  should live in the corresponding logic class
 *  (e.g. {@code DoubleTagLogic}).
 *
 *  Rationale
 *  ---------
 *  Maintains strict separation of raw NBT storage (sbdata)
 *  from operational logic (sblogic), simplifying persistence,
 *  inspection, and cross-format conversion.
 * ============================================================
 */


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
