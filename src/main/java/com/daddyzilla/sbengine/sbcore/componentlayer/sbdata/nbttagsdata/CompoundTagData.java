/**
 * ============================================================
 *  SBEngine – CompoundTagData
 * ============================================================
 *  Layer: Component / SBData / NBT Tags
 *
 *  Purpose
 *  -------
 *  Raw data holder for NBT compound tags. A compound tag is a
 *  collection of named sub-tags, functioning as a lightweight
 *  associative container. This class provides storage only,
 *  with no parsing, serialization, or behavioral logic.
 *
 *  What it defines
 *  ---------------
 *  • {@code name}  – optional identifier for the compound (may be null).
 *  • {@code value} – a {@link LinkedHashMap} of sub-tags keyed by name.
 *                    The values are stored as {@link Object} references
 *                    to preserve flexibility at the data layer.
 *
 *  Constructors
 *  ------------
 *  • {@link #CompoundTagData()}  
 *    Creates an empty compound with no name and an empty map.
 *
 *  Accessors
 *  ---------
 *  • {@link #getName()} / {@link #setName(String)}  
 *    Retrieve or update the tag name.
 *
 *  • {@link #getValue()}  
 *    Retrieve the live backing map of sub-tags. The map preserves
 *    insertion order via {@link LinkedHashMap}.
 *
 *  When to use
 *  -----------
 *  Use this class only as the raw storage container in the sbdata
 *  layer. All behavior (e.g. serialization, validation, iteration
 *  helpers) should be implemented in the corresponding logic class
 *  (e.g. {@code CompoundTagLogic}).
 *
 *  Rationale
 *  ---------
 *  Keeps raw NBT data decoupled from operational logic, allowing
 *  clean serialization, cache storage, and transformation without
 *  binding directly to higher-level APIs. Compound tags form the
 *  backbone of structured NBT data and thus require a minimal,
 *  predictable storage model.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Raw data-only NBT tag for compound tags containing named tags.
 */
public class CompoundTagData {
    private String name;
    private final Map<String, Object> value = new LinkedHashMap<>();

    public CompoundTagData() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Map<String, Object> getValue() {
        return value;
    }
}
