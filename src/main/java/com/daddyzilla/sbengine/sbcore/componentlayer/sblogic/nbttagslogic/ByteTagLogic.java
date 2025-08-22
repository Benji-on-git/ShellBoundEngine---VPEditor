/**
 * ===============================================================
 *  SBEngine - ByteTagLogic
 * ===============================================================
 *  Layer: Component (Logic) — NBT
 *
 *  Purpose
 *  -------
 *  • Logic-layer wrapper around {@link com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.ByteTagData}.
 *  • Implements {@link com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface}
 *    for NBT compliance and {@link com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver}
 *    for dynamic invocation.
 *
 *  Responsibilities
 *  ---------------
 *  • Manage a named single-byte value (get/set name and value).
 *  • Identify its NBT kind via {@link com.daddyzilla.sbengine.sbcore.services.sbtools.sbtype.TagType#BYTE}.
 *  • Provide JSON bridging:
 *      - {@link #toJson()} → {@link com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData}
 *      - {@link #fromJson(com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData)} → ByteTagLogic
 *  • Expose a dynamic API surface via {@link #getAvailableMethods()} and {@link #invoke(String, java.util.Map)}.
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  ByteTagData data = new ByteTagData((byte) 7);
 *  data.setName("health");
 *  ByteTagLogic tag = new ByteTagLogic(data);
 *
 *  byte v = tag.getValue();          // 7
 *  tag.setValue((byte) 10);          // mutate
 *
 *  // JSON round-trip
 *  SBJsonObjectData json = tag.toJson();
 *  ByteTagLogic copy = ByteTagLogic.fromJson(json);
 *
 *  // Dynamic invocation (via SBMethodResolver)
 *  Object result = tag.invoke("getValue", Map.of()); // returns Byte
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • JSON representation uses a simple object with fields: "type", "name", "value".
 *  • {@code invoke("setValue", ...)} accepts numeric inputs; non-numeric throws {@link IllegalArgumentException}.
 *  • This class is logic-only; raw storage lives in {@link ByteTagData}.
 *
 *  Part of
 *  -------
 *  • NBT tag logic family (byte, short, int, long, byte-array, etc.).
 *  • Works with SBEngine caches and AccessManager through the bridge layer.
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.nbttagslogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.ByteTagData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbtype.TagType;

import java.util.Map;
import java.util.Set;

/**
 * Logic wrapper for ByteTagData implementing NBTTag and SBMethodResolver.
 */
public class ByteTagLogic implements NBTTagInterface, SBMethodResolver {

    private final ByteTagData data;

    public ByteTagLogic(ByteTagData data) {
        this.data = data;
    }

    @Override
    public byte getTypeId() {
        return TagType.BYTE.getId();
    }

    @Override
    public String getName() {
        return data.getName();
    }

    @Override
    public void setName(String name) {
        data.setName(name);
    }

    public byte getValue() {
        return data.getValue();
    }

    public void setValue(byte value) {
        data.setValue(value);
    }

    public ByteTagData getRawData() {
        return data;
    }

    // === JSON Serialization ===

    public SBJsonObjectData toJson() {
        SBJsonObjectData obj = new SBJsonObjectData();
        obj.getMembers().put("type", new SBJsonPrimitiveData("byte"));
        obj.getMembers().put("name", new SBJsonPrimitiveData(getName()));
        obj.getMembers().put("value", new SBJsonPrimitiveData(Byte.toString(getValue())));
        return obj;
    }

    public static ByteTagLogic fromJson(SBJsonObjectData json) {
        String name = json.has("name") ? json.get("name").getAsString() : null;
        byte value = json.has("value") ? (byte) json.get("value").getAsInt() : 0;
        ByteTagData data = new ByteTagData(value);
        data.setName(name);
        return new ByteTagLogic(data);
    }

    // === SBMethodResolver ===

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of("getName", "setName", "getValue", "setValue");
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
                if (raw instanceof Number num) {
                    setValue(num.byteValue());
                } else {
                    throw new IllegalArgumentException("value must be a number for setValue");
                }
                yield null;
            }
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
