/**
 * ============================================================
 *  SBEngine – LongArrayTagData
 * ============================================================
 *  Layer: Component / SBData / NBT Tags
 *
 *  Purpose
 *  -------
 *  Raw data holder for NBT tags that store arrays of 64-bit
 *  long values. Represents the storage structure only, with
 *  no parsing, serialization, or behavioral logic.
 *
 *  What it defines
 *  ---------------
 *  • {@code name}  – optional string identifier (may be null).
 *  • {@code value} – backing {@code long[]} payload (may be null).
 *
 *  Constructors
 *  ------------
 *  • {@link #LongArrayTagData()}  
 *    Creates an empty tag with no name and a null payload.
 *
 *  • {@link #LongArrayTagData(long[])}  
 *    Creates a nameless tag with the given array as its value.
 *
 *  Accessors
 *  ---------
 *  • {@link #getName()} / {@link #setName(String)}  
 *    Retrieve or update the tag name.
 *
 *  • {@link #getValue()} / {@link #setValue(long[])}  
 *    Retrieve or update the raw long array payload.
 *
 *  When to use
 *  -----------
 *  Use this class strictly as the raw storage container in the
 *  sbdata layer. All operational behavior (serialization, JSON/NBT
 *  parsing, deep copy, etc.) should live in the corresponding logic
 *  class (e.g. {@code LongArrayTagLogic}).
 *
 *  Rationale
 *  ---------
 *  Enforces separation between raw storage (sbdata) and logic
 *  (sblogic), simplifying persistence, inspection, and caching
 *  while keeping the data model lightweight and framework-agnostic.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata;

/**
 * Raw data-only NBT tag for an array of long values.
 */
public class LongArrayTagData {
    private String name;
    private long[] value;

    public LongArrayTagData() {
    }

    public LongArrayTagData(long[] value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long[] getValue() {
        return value;
    }

    public void setValue(long[] value) {
        this.value = value;
    }
}
