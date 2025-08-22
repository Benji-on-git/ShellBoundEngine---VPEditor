/**
 * ===============================================================
 * ByteArrayTagLogic
 * ===============================================================
 *
 * Purpose:
 *   - Provides the logic-layer wrapper for {@link ByteArrayTagData}.
 *   - Implements NBT operations for the Byte Array tag type.
 *   - Bridges raw data with higher-level features like JSON serialization
 *     and dynamic method invocation.
 *
 * Responsibilities:
 *   - Stores and manipulates a byte[] value with an associated name.
 *   - Supports serialization to and from SBEngine’s custom JSON system.
 *   - Exposes methods dynamically via {@link SBMethodResolver}.
 *   - Identifies itself with the NBT type id {@link TagType#BYTE_ARRAY}.
 *
 * Usage:
 *   - Construct directly with a {@link ByteArrayTagData} or primitive values.
 *   - Call {@link #toJson()} / {@link #toJsonString()} to serialize.
 *   - Rebuild via {@link #fromJson(SBJsonObjectData)}.
 *   - Use {@link #invoke(String, Map)} for dynamic access through AccessManager.
 *
 * Typical Flow:
 *   1. Create: new ByteArrayTagLogic(new ByteArrayTagData("myBytes", data));
 *   2. Serialize: String json = logic.toJsonString();
 *   3. Deserialize: ByteArrayTagLogic logic = ByteArrayTagLogic.fromJson(jsonNode);
 *   4. Access: byte[] bytes = logic.getValue();
 *
 * Part of:
 *   - NBT tag logic system (com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.nbttagslogic).
 *   - Used by SBEngine’s caching, AccessManager, and dynamic adapters.
 *
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.nbttagslogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.ByteArrayTagData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.*;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbtype.TagType;

import java.util.*;

/**
 * Logic wrapper for {@link ByteArrayTagData} providing NBT operations,
 * JSON serialization/deserialization, and dynamic method resolution.
 */
public class ByteArrayTagLogic implements NBTTagInterface, SBMethodResolver, SBJsonSerializableLogic {

    private final ByteArrayTagData data;

    /**
     * Construct a new logic wrapper around the given data.
     * @param data backing byte array tag data
     */
    public ByteArrayTagLogic(ByteArrayTagData data) {
        this.data = data;
    }

    /**
     * @return the NBT type ID for this tag (byte array)
     */
    @Override
    public byte getTypeId() {
        return TagType.BYTE_ARRAY.getId();
    }

    /**
     * @return the name of this tag
     */
    @Override
    public String getName() {
        return data.getName();
    }

    /**
     * Set the name of this tag.
     * @param name new name
     */
    @Override
    public void setName(String name) {
        data.setName(name);
    }

    /**
     * @return the underlying byte[] value
     */
    public byte[] getValue() {
        return data.getValue();
    }

    /**
     * Replace the underlying byte[] value.
     * @param value new value
     */
    public void setValue(byte[] value) {
        data.setValue(value);
    }

    /**
     * @return the raw {@link ByteArrayTagData} backing this logic
     */
    public ByteArrayTagData getRawData() {
        return data;
    }

    // === JSON Serialization ===

    /**
     * Convert this tag to a JSON object representation.
     * @return JSON logic object with name, type, and value
     */
    @Override
    public SBJsonObjectLogic toJson() {
        SBJsonObjectLogic obj = new SBJsonObjectLogic();
        obj.put("name", new SBJsonPrimitiveLogic(getName()));
        obj.put("type", new SBJsonPrimitiveLogic(getTypeId()));

        SBJsonArrayLogic array = new SBJsonArrayLogic();
        for (byte b : getValue()) {
            array.add(new SBJsonPrimitiveLogic(b));
        }

        obj.put("value", array);
        return obj;
    }

    /**
     * @return compact JSON string form of this tag
     */
    @Override
    public String toJsonString() {
        return toJson().toJsonString();
    }

    /**
     * Rebuild a {@link ByteArrayTagLogic} from a JSON object node.
     * @param obj JSON object containing name and value fields
     * @return new logic instance
     */
    public static ByteArrayTagLogic fromJson(SBJsonObjectData obj) {
        SBJsonObjectLogic logic = new SBJsonObjectLogic(obj);

        String name = logic.getAsStringOrDefault("name", "");
        List<SBJsonElementData> elements = logic.getArray("value");

        byte[] array = new byte[elements.size()];
        for (int i = 0; i < elements.size(); i++) {
            SBJsonElementData elem = elements.get(i);
            if (elem instanceof SBJsonPrimitiveData primitive) {
                array[i] = (byte) primitive.getAsInt();
            } else {
                throw new IllegalArgumentException("Invalid element in byte array JSON at index " + i);
            }
        }

        return new ByteArrayTagLogic(new ByteArrayTagData(name, array));
    }

    // === SBMethodResolver Implementation ===

    /**
     * @return set of all method names exposed for dynamic invocation
     */
    @Override
    public Set<String> getAvailableMethods() {
        return Set.of("getName", "setName", "getValue", "setValue");
    }

    /**
     * Invoke a supported method dynamically.
     * @param methodName name of the method
     * @param args argument map keyed by parameter names
     * @return result of the call, or null for void methods
     */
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
                Object val = args.get("value");
                if (val instanceof byte[] byteArray) {
                    setValue(byteArray);
                } else if (val instanceof List<?> list) {
                    byte[] byteArray = new byte[list.size()];
                    for (int i = 0; i < list.size(); i++) {
                        byteArray[i] = ((Number) list.get(i)).byteValue();
                    }
                    setValue(byteArray);
                } else {
                    throw new IllegalArgumentException("Invalid value type for setValue: " + val);
                }
                yield null;
            }
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
