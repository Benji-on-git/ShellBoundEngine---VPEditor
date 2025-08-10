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
