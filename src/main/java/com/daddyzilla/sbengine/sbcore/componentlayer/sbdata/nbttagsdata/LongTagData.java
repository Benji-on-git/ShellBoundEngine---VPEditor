/**
 * ============================================================
 *  SBEngine – LongTagData
 * ============================================================
 *  Layer: Component / SBData / NBT Tags
 *
 *  Purpose
 *  -------
 *  Raw data holder for NBT tags that store a single 64-bit
 *  long value. Represents the low-level storage structure
 *  only, with no parsing, serialization, or behavioral logic.
 *
 *  What it defines
 *  ---------------
 *  • {@code name}  – optional string identifier (may be null).
 *  • {@code value} – primitive long payload.
 *
 *  Constructors
 *  ------------
 *  • {@link #LongTagData()}  
 *    Creates an empty tag with no name and a default value (0L).
 *
 *  • {@link #LongTagData(long)}  
 *    Creates a nameless tag holding the given long value.
 *
 *  Accessors
 *  ---------
 *  • {@link #getName()} / {@link #setName(String)}  
 *    Retrieve or update the tag name.
 *
 *  • {@link #getValue()} / {@link #setValue(long)}  
 *    Retrieve or update the raw long payload.
 *
 *  When to use
 *  -----------
 *  Use this class strictly as the raw storage container in the
 *  sbdata layer. All operational behavior (serialization, JSON/NBT
 *  parsing, type conversion, etc.) should be implemented in the
 *  corresponding logic class (e.g. {@code LongTagLogic}).
 *
 *  Rationale
 *  ---------
 *  Keeps the sbdata layer lightweight and focused on raw storage,
 *  while pushing all logic and behavior into the sblogic layer.
 *  This separation simplifies persistence, inspection, and caching
 *  while avoiding coupling to higher-level systems.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata;

/**
 * Raw data-only NBT tag for a single long value.
 */
public class LongTagData {
    private String name;
    private long value;

    public LongTagData() {
    }

    public LongTagData(long value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getValue() {
        return value;
    }

    public void setValue(long value) {
        this.value = value;
    }
}
