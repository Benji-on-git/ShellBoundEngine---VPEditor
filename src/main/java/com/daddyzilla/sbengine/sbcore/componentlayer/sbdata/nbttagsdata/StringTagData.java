/**
 * ============================================================
 *  SBEngine – StringTagData
 * ============================================================
 *  Layer: Component / SBData / NBT Tags
 *
 *  Purpose
 *  -------
 *  Raw data holder for NBT tags that store a single string value.
 *  Provides the low-level storage model only, without parsing,
 *  serialization, or higher-level logic.
 *
 *  What it defines
 *  ---------------
 *  • {@code name}  – optional string identifier (may be null).
 *  • {@code value} – string payload (may be null).
 *
 *  Constructors
 *  ------------
 *  • {@link #StringTagData()}  
 *    Creates an empty tag with no name and a null payload.
 *
 *  • {@link #StringTagData(String)}  
 *    Creates a nameless tag holding the given string value.
 *
 *  Accessors
 *  ---------
 *  • {@link #getName()} / {@link #setName(String)}  
 *    Retrieve or update the tag name.
 *
 *  • {@link #getValue()} / {@link #setValue(String)}  
 *    Retrieve or update the string payload.
 *
 *  When to use
 *  -----------
 *  Use this class strictly as the raw storage container in the
 *  sbdata layer. All operational behavior (serialization, JSON/NBT
 *  parsing, transformations, etc.) should be implemented in the
 *  corresponding logic class (e.g. {@code StringTagLogic}).
 *
 *  Rationale
 *  ---------
 *  Preserves a clean separation between raw data (sbdata) and
 *  operational logic (sblogic), making persistence, caching, and
 *  inspection simpler while preventing coupling to implementation
 *  details.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata;

/**
 * Raw data-only NBT tag for a string value.
 */
public class StringTagData {
    private String name;
    private String value;

    public StringTagData() {
    }

    public StringTagData(String value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
