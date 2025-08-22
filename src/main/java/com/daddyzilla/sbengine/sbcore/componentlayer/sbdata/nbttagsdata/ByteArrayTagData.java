/**
 * ============================================================
 *  SBEngine – ByteArrayTagData
 * ============================================================
 *  Layer: Component / SBData / NBT Tags
 *
 *  Purpose
 *  -------
 *  Immutable-style, raw data holder for NBT tags that store
 *  byte arrays. Represents the low-level data structure only,
 *  without logic, parsing, or serialization behavior.
 *
 *  What it defines
 *  ---------------
 *  • {@code name}  – optional string identifier (never null).
 *  • {@code value} – backing byte array (never null).
 *
 *  Constructors
 *  ------------
 *  • {@link #ByteArrayTagData()}  
 *    Creates an empty tag with name "" and an empty byte array.
 *
 *  • {@link #ByteArrayTagData(byte[])}  
 *    Creates a nameless tag with the given value (null → empty).
 *
 *  • {@link #ByteArrayTagData(String, byte[])}  
 *    Creates a named tag with the given name/value (null → defaults).
 *
 *  Null-safety
 *  -----------
 *  • {@code name} is normalized to "" if null.  
 *  • {@code value} is normalized to an empty array if null.
 *
 *  When to use
 *  -----------
 *  Use this class strictly as the raw storage container in the
 *  data layer. All behavior (serialization, parsing, etc.) should
 *  be implemented in the corresponding logic class
 *  (e.g. {@code ByteArrayTagLogic}).
 *
 *  Rationale
 *  ---------
 *  Separates pure data from operational logic, allowing SBEngine
 *  to keep a clean boundary between storage models (sbdata) and
 *  business logic (sblogic). Makes it easier to cache, serialize,
 *  and inspect NBT tags without coupling to behavior.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata;

/**
 * Raw data-only NBT tag for byte arrays.
 */
public class ByteArrayTagData {

    private String name;
    private byte[] value;

    public ByteArrayTagData() {
        this.name = "";
        this.value = new byte[0];
    }

    public ByteArrayTagData(byte[] value) {
        this.name = "";
        this.value = (value == null) ? new byte[0] : value;
    }

    public ByteArrayTagData(String name, byte[] value) {
        this.name = (name == null) ? "" : name;
        this.value = (value == null) ? new byte[0] : value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = (name == null) ? "" : name;
    }

    public byte[] getValue() {
        return value;
    }

    public void setValue(byte[] value) {
        this.value = (value == null) ? new byte[0] : value;
    }
}
