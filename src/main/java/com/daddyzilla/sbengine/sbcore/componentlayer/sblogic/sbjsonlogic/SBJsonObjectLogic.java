/**
 * ===============================================================
 *  SBEngine - SBJsonObjectLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBJson
 *
 *  Purpose
 *  -------
 *  Logic wrapper for SBJsonObjectData providing JSON object 
 *  operations, type-safe retrieval, property building, and 
 *  serialization.
 *
 *  Responsibilities
 *  ----------------
 *  • Add/put properties with primitive or nested JSON values
 *  • Retrieve values with type safety and fallback defaults
 *  • Provide strict typed accessors (int, long, double, string)
 *  • Convert to list or iterate over entries
 *  • Escape keys and serialize to JSON string
 *  • Expose methods dynamically via SBMethodResolver
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.*;

import java.util.*;

/**
 * Logic wrapper for SBJsonObjectData providing JSON object operations and serialization.
 */
public class SBJsonObjectLogic extends SBJsonElementLogic
        implements SBMethodResolver, SBJsonSerializableLogic {

    private final SBJsonObjectData data;

    public SBJsonObjectLogic() {
        this.data = new SBJsonObjectData();
    }

    public SBJsonObjectLogic(SBJsonObjectData data) {
        this.data = data;
    }

    // === Logic-only put/add support ===

    public void add(String key, SBJsonElementLogic element) {
        data.add(key, element != null ? element.getData() : new SBJsonPrimitiveData("null"));
    }

    public void put(String key, SBJsonPrimitiveLogic primitive) {
        add(key, primitive);
    }

    public void put(String key, SBJsonElementLogic element) {
        add(key, element);
    }

    // === Type-safe retrieval logic ===

    public SBJsonElementLogic get(String key) {
        SBJsonElementData element = data.get(key);
        return element != null ? SBJsonElementLogic.wrap(element) : null;
    }

    public boolean has(String key) {
        return data.has(key);
    }

    public SBJsonPrimitiveLogic getAsPrimitive(String key) {
        SBJsonElementData element = data.get(key);
        if (element instanceof SBJsonPrimitiveData primitive) {
            return new SBJsonPrimitiveLogic(primitive);
        }
        throw new IllegalArgumentException("Value at key '" + key + "' is not a primitive.");
    }

    public SBJsonObjectLogic getAsObject(String key) {
        SBJsonElementData element = data.get(key);
        if (element instanceof SBJsonObjectData obj) {
            return new SBJsonObjectLogic(obj);
        }
        throw new IllegalArgumentException("Value at key '" + key + "' is not a JSON object.");
    }

    public SBJsonArrayLogic getAsArray(String key) {
        SBJsonElementData element = data.get(key);
        if (element instanceof SBJsonArrayData arr) {
            return new SBJsonArrayLogic(arr);
        }
        throw new IllegalArgumentException("Value at key '" + key + "' is not a JSON array.");
    }

    // === Default fallback getters ===

    public String getAsStringOrDefault(String key, String defaultVal) {
        SBJsonElementData elem = data.get(key);
        if (elem instanceof SBJsonPrimitiveData primitive) {
            return primitive.getAsString();
        }
        return defaultVal;
    }

    public int getAsIntOrDefault(String key, int defaultVal) {
        SBJsonElementData elem = data.get(key);
        if (elem instanceof SBJsonPrimitiveData primitive) {
            return primitive.getAsInt();
        }
        return defaultVal;
    }

    // === Strict typed accessors ===

    public long getAsLong(String key) {
        return getAsPrimitive(key).getAsLong();
    }

    public double getAsDouble(String key) {
        return getAsPrimitive(key).getAsDouble();
    }

    public String getAsString(String key) {
        return getAsPrimitive(key).getAsString();
    }

    public List<SBJsonElementData> getArray(String key) {
        SBJsonArrayLogic logic = getAsArray(key);
        return logic != null ? ((SBJsonArrayData) logic.getData()).getElements() : null;
    }

    // === Primitive value builders ===

    public void addProperty(String key, String value) {
        add(key, new SBJsonPrimitiveLogic(value));
    }

    public void addProperty(String key, Number value) {
        add(key, new SBJsonPrimitiveLogic(String.valueOf(value)));
    }

    public void addProperty(String key, Boolean value) {
        add(key, new SBJsonPrimitiveLogic(String.valueOf(value)));
    }

    public void addProperty(String key, Character value) {
        add(key, new SBJsonPrimitiveLogic(String.valueOf(value)));
    }

    // === Utility & conversion ===

    public Set<String> keySet() {
        return data.keySet();
    }

    public Set<Map.Entry<String, SBJsonElementData>> entrySet() {
        return data.entrySet();
    }

    public int size() {
        return data.size();
    }

    public List<Map.Entry<String, SBJsonElementLogic>> toList() {
        List<Map.Entry<String, SBJsonElementLogic>> result = new ArrayList<>();
        for (Map.Entry<String, SBJsonElementData> entry : data.entrySet()) {
            SBJsonElementLogic logic = SBJsonElementLogic.wrap(entry.getValue());
            result.add(Map.entry(entry.getKey(), logic));
        }
        return result;
    }

    @Override
    public String toJsonString() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        int index = 0;
        for (Map.Entry<String, SBJsonElementData> entry : data.entrySet()) {
            sb.append("\"").append(escape(entry.getKey())).append("\":");
            SBJsonElementLogic logic = SBJsonElementLogic.wrap(entry.getValue());
            if (logic instanceof SBJsonSerializableLogic serializable) {
                sb.append(serializable.toJsonString());
            } else {
                sb.append("null");
            }
            if (++index < data.size()) {
                sb.append(",");
            }
        }
        sb.append("}");
        return sb.toString();
    }

    private String escape(String input) {
        return input.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
    }

    @Override
    public SBJsonObjectData getData() {
        return data;
    }

    // === SBMethodResolver Implementation ===

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of(
                "get", "has", "size", "toString",
                "getAsString", "getAsInt", "getAsLong", "getAsDouble",
                "toList"
        );
    }

    @Override
    public Object invoke(String methodName, Map<String, Object> args) {
        return switch (methodName) {
            case "get" -> {
                Object key = args.get("key");
                yield (key instanceof String k) ? get(k) : null;
            }
            case "has" -> {
                Object key = args.get("key");
                yield (key instanceof String k) && has(k);
            }
            case "size" -> size();
            case "toString" -> toJsonString();
            case "getAsString" -> {
                Object key = args.get("key");
                yield (key instanceof String k) ? getAsString(k) : null;
            }
            case "getAsInt" -> {
                Object key = args.get("key");
                yield (key instanceof String k) ? getAsIntOrDefault(k, 0) : 0;
            }
            case "getAsLong" -> {
                Object key = args.get("key");
                yield (key instanceof String k) ? getAsLong(k) : 0L;
            }
            case "getAsDouble" -> {
                Object key = args.get("key");
                yield (key instanceof String k) ? getAsDouble(k) : 0.0;
            }
            case "toList" -> toList();
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
