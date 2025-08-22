/**
 * ============================================================
 *  SBEngine - SBConfigSectionData
 * ------------------------------------------------------------
 *  Layer: Component (Data)
 *
 *  Purpose:
 *   • Represents a subsection of a configuration file.
 *   • Internally backed by an {@link SBJsonObjectData}.
 *   • Provides a clean data-only view of keys and values within
 *     a specific section of config.
 *
 *  Responsibilities:
 *   • Store a JSON object corresponding to the section’s contents.
 *   • Provide safe accessor methods to query keys, values, and child data.
 *   • Guarantee non-null section backing (auto-creates if null passed).
 *
 *  Key Characteristics:
 *   • Lightweight wrapper — avoids exposing raw JSON implementation details.
 *   • Data-only — no I/O, parsing, or persistence logic here.
 *   • Serves as the "unit of access" for logic classes working with
 *     configuration sections.
 *
 *  Typical Lifecycle:
 *   1. Created by logic layer (e.g., when splitting a config into sections).
 *   2. Stored in a parent {@link SBConfigData} or {@link SBConfigManagerData}.
 *   3. Queried via getters to retrieve values or iterate section keys.
 *
 *  Usage Example:
 *  <pre>{@code
 *  SBConfigSectionData section = new SBConfigSectionData(configJson.getAsObject("database"));
 *  if (section.containsKey("url")) {
 *      String url = section.get("url").asString();
 *  }
 *  }</pre>
 *
 *  Notes:
 *   • Keys are always case-sensitive.
 *   • Returned values are {@link SBJsonElementData}, which may represent
 *     primitives, arrays, or nested objects.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbconfigdata;

import java.util.Set;

import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonElementData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData;

/**
 * Data-only class representing a config section backed by an SBJsonObject.
 */
public class SBConfigSectionData {

    private final SBJsonObjectData section;

    public SBConfigSectionData(SBJsonObjectData section) {
        this.section = section != null ? section : new SBJsonObjectData();
    }

    public boolean containsKey(String key) {
        return section.has(key);
    }

    public SBJsonObjectData getSection() {
        return section;
    }

    public SBJsonObjectData getData() {
        return section;
    }

    public SBJsonElementData get(String key) {
        return section.get(key);
    }

    public boolean has(String key) {
        return section.has(key);
    }

    public Set<String> keySet() {
        return section.keySet();
    }
}
