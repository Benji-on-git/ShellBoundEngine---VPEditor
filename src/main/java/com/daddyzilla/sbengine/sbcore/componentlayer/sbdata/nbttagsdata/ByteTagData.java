/**
 * ============================================================
 *  SBEngine – ByteTagData
 * ============================================================
 *  Layer: Component / SBData / NBT Tags
 *
 *  Purpose
 *  -------
 *  Raw data holder for NBT tags that store a single byte value.
 *  Represents the low-level storage structure only, with no
 *  parsing, serialization, or behavioral logic.
 *
 *  What it defines
 *  ---------------
 *  • {@code name}  – optional string identifier (may be null).
 *  • {@code value} – primitive byte payload.
 *
 *  Constructors
 *  ------------
 *  • {@link #ByteTagData()}  
 *    Creates an empty tag with no name and a default value (0).
 *
 *  • {@link #ByteTagData(byte)}  
 *    Creates a nameless tag holding the given byte.
 *
 *  Accessors
 *  ---------
 *  • {@link #getName()} / {@link #setName(String)}  
 *    Retrieve or update the tag name (null-safe not enforced).
 *
 *  • {@link #getValue()} / {@link #setValue(byte)}  
 *    Retrieve or update the raw byte payload.
 *
 *  When to use
 *  -----------
 *  Use this class only as the raw storage container in the
 *  sbdata layer. All behavior (serialization, JSON/NBT parsing,
 *  transformation, etc.) should live in the matching logic class
 *  (e.g. {@code ByteTagLogic}).
 *
 *  Rationale
 *  ---------
 *  Maintains a clean separation of data (sbdata) from logic
 *  (sblogic), simplifying persistence, inspection, and cache
 *  operations while avoiding coupling between storage and
 *  behavior.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata;

/**
 * Raw data-only NBT tag for a single byte value.
 */
public class ByteTagData {
    private String name;
    private byte value;

    public ByteTagData() {
    }

    public ByteTagData(byte value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public byte getValue() {
        return value;
    }

    public void setValue(byte value) {
        this.value = value;
    }
}
