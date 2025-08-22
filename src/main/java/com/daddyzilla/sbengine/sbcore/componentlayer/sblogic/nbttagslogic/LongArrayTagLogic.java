/**
 * ===============================================================
 *  SBEngine - LongArrayTagLogic
 * ===============================================================
 *  Layer: Component (Logic) — NBT
 *
 *  Purpose
 *  -------
 *  • Logic-layer wrapper around {@link com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.LongArrayTagData}.
 *  • Implements {@link com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface}
 *    for core NBT contract compliance and {@link com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver}
 *    for dynamic reflection-style access.
 *
 *  Responsibilities
 *  ---------------
 *  • Encapsulate a named array of {@code long} primitives.
 *  • Provide getters/setters for raw value array and tag metadata:
 *      - {@link #getValue()}
 *      - {@link #setValue(long[])}
 *      - {@link #getName()}
 *      - {@link #setName(String)}
 *  • Convert to and from JSON for persistence:
 *      - {@link #toJson()} → serialize into object with "type", "name", "value" (array of numbers).
 *      - {@link #fromJson(SBJsonObjectData)} → parse from JSON array of primitive elements.
 *  • Expose reflective API surface for dynamic use by AccessManager and scripting:
 *      - {@link #getAvailableMethods()}
 *      - {@link #invoke(String, java.util.Map)}.
 *
 *  JSON Format
 *  -----------
 *  {
 *    "type": "long_array",
 *    "name": "<string>",
 *    "value": [ "<long>", "<long>", ... ]
 *  }
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  long[] values = { 1L, 2L, 3L };
 *  LongArrayTagData raw = new LongArrayTagData("coords", values);
 *  LongArrayTagLogic tag = new LongArrayTagLogic(raw);
 *
 *  SBJsonElementData json = tag.toJson();
 *  LongArrayTagLogic restored = LongArrayTagLogic.fromJson((SBJsonObjectData) json);
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • {@code fromJson()} enforces all array elements to be {@link SBJsonPrimitiveData} convertible to {@code long}.
 *  • {@code invoke("setValue", ...)} accepts either {@code long[]} or {@code List<Number>}.
 *  • This tag is distinct from {@code ListTagLogic}: it stores *raw primitive longs*, not nested NBT tags.
 *
 *  Part of
 *  -------
 *  • NBT tag logic family (byte, short, int, long, float, double, arrays, compound, list).
 *  • Used by serialization pipelines, dynamic adapters, and caching subsystems in SBEngine.
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.nbttagslogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.LongArrayTagData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbtype.TagType;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Logic wrapper for LongArrayTagData implementing NBTTag and SBMethodResolver interface.
 */
public class LongArrayTagLogic implements NBTTagInterface, SBMethodResolver {

    private final LongArrayTagData data;

    public LongArrayTagLogic(LongArrayTagData data) {
        this.data = data;
    }

    @Override
    public byte getTypeId() {
        return TagType.LONG_ARRAY.getId();
    }

    @Override
    public String getName() {
        return data.getName();
    }

    @Override
    public void setName(String name) {
        data.setName(name);
    }

    public long[] getValue() {
        return data.getValue();
    }

    public void setValue(long[] value) {
        data.setValue(value);
    }

    public LongArrayTagData getRawData() {
        return data;
    }

    // === JSON Serialization ===

    public SBJsonElementData toJson() {
        SBJsonObjectData json = new SBJsonObjectData();
        json.getMembers().put("type", new SBJsonPrimitiveData("long_array"));
        json.getMembers().put("name", new SBJsonPrimitiveData(getName()));

        SBJsonArrayData array = new SBJsonArrayData();
        for (long val : getValue()) {
            array.getElements().add(new SBJsonPrimitiveData(String.valueOf(val)));
        }

        json.getMembers().put("value", array);
        return json;
    }

    // === JSON Deserialization ===

    public static LongArrayTagLogic fromJson(SBJsonObjectData json) {
        SBJsonObjectLogic logic = new SBJsonObjectLogic(json);

        String name = logic.getAsStringOrDefault("name", "");
        List<SBJsonElementData> elements = logic.getArray("value");

        long[] values = new long[elements.size()];
        for (int i = 0; i < elements.size(); i++) {
            SBJsonElementData e = elements.get(i);
            if (e instanceof SBJsonPrimitiveData primitive) {
                values[i] = primitive.getAsLong();
            } else {
                throw new IllegalArgumentException("Invalid element in long_array at index " + i + ": " + e);
            }
        }

        LongArrayTagData data = new LongArrayTagData();
        data.setName(name);
        data.setValue(values);

        return new LongArrayTagLogic(data);
    }

    // === SBMethodResolver Implementation ===

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of("getName", "setName", "getValue", "setValue", "toJson");
    }

    @Override
    public Object invoke(String methodName, Map<String, Object> args) {
        return switch (methodName) {
            case "getName" -> getName();
            case "setName" -> {
                setName(String.valueOf(args.get("name")));
                yield null;
            }
            case "getValue" -> getValue();
            case "setValue" -> {
                Object raw = args.get("value");
                if (raw instanceof long[] arr) {
                    setValue(arr);
                } else if (raw instanceof List<?> list) {
                    long[] converted = new long[list.size()];
                    for (int i = 0; i < list.size(); i++) {
                        converted[i] = ((Number) list.get(i)).longValue();
                    }
                    setValue(converted);
                } else {
                    throw new IllegalArgumentException("value must be long[] or List<Number>");
                }
                yield null;
            }
            case "toJson" -> toJson();
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
