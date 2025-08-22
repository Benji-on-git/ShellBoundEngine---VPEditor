/**
 * ============================================================
 *  SBEngine - SBJsonObjectData
 * ------------------------------------------------------------
 *  Layer: Component (Data) — JSON Model
 *
 *  Purpose:
 *   • Represents a JSON object node in SBEngine's JSON tree.
 *   • Stores key-value pairs where keys are Strings and values
 *     are {@link SBJsonElementData} (primitives, arrays, objects).
 *
 *  Design:
 *   • Backed by a {@link LinkedHashMap} to preserve insertion order,
 *     which ensures predictable iteration (important for serialization).
 *   • Provides only raw data storage and simple accessors.
 *   • No parsing, validation, or serialization logic is here — that lives
 *     in the JSON logic layer.
 *
 *  Usage:
 *   • Used as the "object" node type in the JSON element hierarchy.
 *   • Prefer calling {@link #has(String)} before {@link #get(String)}
 *     to avoid null checks.
 *   • For bulk operations, use {@link #putAll(SBJsonObjectData)}.
 *
 *  Notes:
 *   • Thread-safety: not synchronized. Wrap externally if shared between threads.
 *   • Mutability: fully mutable; intended as a raw data container.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Data-only class representing a JSON object consisting of key-value pairs.
 */
public class SBJsonObjectData extends SBJsonElementData {

    private final Map<String, SBJsonElementData> members = new LinkedHashMap<>();

    @Override
    public boolean isObject() {
        return true;
    }

    // === Core access ===

    /** Adds or replaces a member by key. */
    public void add(String key, SBJsonElementData value) {
        members.put(key, value);
    }

    /** Alias for {@link #add(String, SBJsonElementData)}. */
    public void put(String key, SBJsonElementData value) {
        add(key, value);
    }

    /** @return the child element for the given key, or null if missing. */
    public SBJsonElementData get(String key) {
        return members.get(key);
    }

    /** @return true if a member with the given key exists. */
    public boolean has(String key) {
        return members.containsKey(key);
    }

    public boolean containsKey(String key) {
        return has(key);
    }

    /** @return number of members in this object. */
    public int size() {
        return members.size();
    }

    public boolean isEmpty() {
        return members.isEmpty();
    }

    /** Removes all members from this object. */
    public void clear() {
        members.clear();
    }

    /** Removes and returns the value associated with the given key. */
    public SBJsonElementData remove(String key) {
        return members.remove(key);
    }

    /** Merges another JSON object’s members into this one. */
    public void putAll(SBJsonObjectData other) {
        if (other != null) {
            members.putAll(other.members);
        }
    }

    // === Read access ===

    /** @return the set of keys in this object. */
    public Set<String> keySet() {
        return members.keySet();
    }

    /** @return the raw map entries (key/value pairs). */
    public Set<Map.Entry<String, SBJsonElementData>> entrySet() {
        return members.entrySet();
    }

    /** @return direct access to the underlying member map. */
    public Map<String, SBJsonElementData> getMembers() {
        return members;
    }
}
