/**
 * ============================================================
 *  SBEngine – IntTagData
 * ============================================================
 *  Layer: Component / SBData / NBT Tags
 *
 *  Purpose
 *  -------
 *  Raw data holder for NBT tags that store a single
 *  32-bit integer value. Provides the low-level storage
 *  structure only, without serialization, parsing, or
 *  higher-level logic.
 *
 *  What it defines
 *  ---------------
 *  • {@code name}  – optional string identifier (may be null).
 *  • {@code value} – primitive int payload.
 *
 *  Constructors
 *  ------------
 *  • {@link #IntTagData()}  
 *    Creates an empty tag with no name and a default value (0).
 *
 *  • {@link #IntTagData(int)}  
 *    Creates a nameless tag holding the given int value.
 *
 *  Accessors
 *  ---------
 *  • {@link #getName()} / {@link #setName(String)}  
 *    Retrieve or update the tag name.
 *
 *  • {@link #getValue()} / {@link #setValue(int)}  
 *    Retrieve or update the raw int payload.
 *
 *  When to use
 *  -----------
 *  Use this class strictly as the raw storage container in the
 *  sbdata layer. All operational behavior (serialization, JSON/NBT
 *  parsing, conversions, etc.) should live in the corresponding
 *  logic class (e.g. {@code IntTagLogic}).
 *
 *  Rationale
 *  ---------
 *  Keeps raw storage (sbdata) separate from logic (sblogic),
 *  simplifying persistence, caching, and inspection while
 *  avoiding tight coupling to implementation details.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata;

/**
 * Raw data-only NBT tag for a single int value.
 */
public class IntTagData {
    private String name;
    private int value;

    public IntTagData() {
    }

    public IntTagData(int value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }
}
