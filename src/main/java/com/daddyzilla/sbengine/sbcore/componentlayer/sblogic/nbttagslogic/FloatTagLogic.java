/**
 * ===============================================================
 *  SBEngine - FloatTagLogic
 * ===============================================================
 *  Layer: Component (Logic) — NBT
 *
 *  Purpose
 *  -------
 *  • Logic-layer wrapper around {@link com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.FloatTagData}.
 *  • Implements {@link com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface}
 *    for NBT compliance and {@link com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver}
 *    for dynamic invocation.
 *
 *  Responsibilities
 *  ---------------
 *  • Manage a named NBT float value:
 *      - {@link #getName()}, {@link #setName(String)}
 *      - {@link #getValue()}, {@link #setValue(float)}
 *  • Identify its kind via {@link com.daddyzilla.sbengine.sbcore.services.sbtools.sbtype.TagType#FLOAT}.
 *  • Bridge JSON ↔ NBT:
 *      - {@link #toJson()} → {@link com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonElementData}
 *        encoded as an object with fields: "type", "name", "value".
 *  • Expose methods for dynamic access via {@link #getAvailableMethods()} and {@link #invoke(String, java.util.Map)}.
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  FloatTagData raw = new FloatTagData(3.14f);
 *  raw.setName("speed");
 *  FloatTagLogic tag = new FloatTagLogic(raw);
 *
 *  float v = tag.getValue();      // 3.14
 *  tag.setValue(9.81f);           // mutate
 *
 *  SBJsonElementData json = tag.toJson(); // serialize
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • {@code toJson()} writes the numeric value as a string for consistency with other tags.
 *  • {@code invoke("setValue", ...)} accepts any {@link Number} and coerces to {@code float}.
 *  • Logic-only wrapper; raw storage and naming live in {@link com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.FloatTagData}.
 *
 *  Part of
 *  -------
 *  • NBT tag logic family (byte, short, int, long, float, double, arrays, compound, list).
 *  • Integrates with SBEngine caches and AccessManager via bridge utilities.
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.nbttagslogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.FloatTagData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.*;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbtype.TagType;

import java.util.Map;
import java.util.Set;

/**
 * Logic wrapper for FloatTagData implementing NBTTag and SBMethodResolver interface.
 */
public class FloatTagLogic implements NBTTagInterface, SBMethodResolver {

    private final FloatTagData data;

    public FloatTagLogic(FloatTagData data) {
        this.data = data;
    }

    @Override
    public byte getTypeId() {
        return TagType.FLOAT.getId();
    }

    @Override
    public String getName() {
        return data.getName();
    }

    @Override
    public void setName(String name) {
        data.setName(name);
    }

    public float getValue() {
        return data.getValue();
    }

    public void setValue(float value) {
        data.setValue(value);
    }

    public FloatTagData getRawData() {
        return data;
    }

    // === JSON Serialization ===

    public SBJsonElementData toJson() {
        SBJsonObjectData json = new SBJsonObjectData();
        json.getMembers().put("type", new SBJsonPrimitiveData("float"));
        json.getMembers().put("name", new SBJsonPrimitiveData(getName()));
        json.getMembers().put("value", new SBJsonPrimitiveData(String.valueOf(getValue())));
        return json;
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
                Object val = args.get("value");
                if (val instanceof Number num) {
                    setValue(num.floatValue());
                } else {
                    throw new IllegalArgumentException("Value must be a Number");
                }
                yield null;
            }
            case "toJson" -> toJson();
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
