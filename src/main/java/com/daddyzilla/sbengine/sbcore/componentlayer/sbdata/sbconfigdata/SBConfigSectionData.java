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
