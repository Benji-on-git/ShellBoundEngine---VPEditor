package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Data-only class representing a JSON object consisting of key-value pairs.
 */
public class SBJsonObjectData extends SBJsonElementData {

    private final Map<String, SBJsonElementData> members = new LinkedHashMap<>();

    // === Core access ===

    public void add(String key, SBJsonElementData value) {
        members.put(key, value);
    }

    public void put(String key, SBJsonElementData value) {
        add(key, value);
    }

    public SBJsonElementData get(String key) {
        return members.get(key);
    }

    public boolean has(String key) {
        return members.containsKey(key);
    }

    public boolean containsKey(String key) {
        return has(key);
    }

    public int size() {
        return members.size();
    }

    public boolean isEmpty() {
        return members.isEmpty();
    }

    public void clear() {
        members.clear();
    }

    public SBJsonElementData remove(String key) {
        return members.remove(key);
    }

    public void putAll(SBJsonObjectData other) {
        if (other != null) {
            members.putAll(other.members);
        }
    }

    // === Read access ===

    public Set<String> keySet() {
        return members.keySet();
    }

    public Set<Map.Entry<String, SBJsonElementData>> entrySet() {
        return members.entrySet();
    }

    public Map<String, SBJsonElementData> getMembers() {
        return members;
    }
}
