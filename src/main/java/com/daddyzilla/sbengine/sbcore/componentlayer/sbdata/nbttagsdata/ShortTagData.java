/**
 * ============================================================
 *  SBEngine – ShortTagData
 * ============================================================
 *  Layer: Component / SBData / NBT Tags
 *
 *  Purpose
 *  -------
 *  Raw data holder for NBT tags that store a single 16-bit
 *  short value. Provides the storage structure only, with no
 *  parsing, serialization, or behavioral logic.
 *
 *  What it defines
 *  ---------------
 *  • {@code name}  – optional string identifier (may be null).
 *  • {@code value} – primitive short payload.
 *
 *  Constructors
 *  ------------
 *  • {@link #ShortTagData()}  
 *    Creates an empty tag with no name and a default value (0).
 *
 *  • {@link #ShortTagData(short)}  
 *    Creates a nameless tag holding the given short value.
 *
 *  Accessors
 *  ---------
 *  • {@link #getName()} / {@link #setName(String)}  
 *    Retrieve or update the tag name.
 *
 *  • {@link #getValue()} / {@link #setValue(short)}  
 *    Retrieve or update the raw short payload.
 *
 *  When to use
 *  -----------
 *  Use this class strictly as the raw storage container in the
 *  sbdata layer. All operational behavior (serialization, JSON/NBT
 *  parsing, conversions, etc.) should be implemented in the
 *  corresponding logic class (e.g. {@code ShortTagLogic}).
 *
 *  Rationale
 *  ---------
 *  Maintains the separation of raw storage (sbdata) from logic
 *  (sblogic), simplifying persistence, inspection, and caching
 *  while avoiding coupling between storage and higher-level systems.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata;

/**
 * Raw data-only NBT tag for a single short value.
 */
public class ShortTagData {
    private String name;
    private short value;

    public ShortTagData() {
    }

    public ShortTagData(short value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public short getValue() {
        return value;
    }

    public void setValue(short value) {
        this.value = value;
    }
}
