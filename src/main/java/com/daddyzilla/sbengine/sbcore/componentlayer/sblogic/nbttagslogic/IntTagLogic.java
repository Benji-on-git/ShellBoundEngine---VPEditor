/**
 * ===============================================================
 *  SBEngine - IntTagLogic
 * ===============================================================
 *  Layer: Component (Logic) — NBT
 *
 *  Purpose
 *  -------
 *  • Logic-layer wrapper around {@link com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.IntTagData}.
 *  • Implements {@link com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface}
 *    for NBT compliance and {@link com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver}
 *    for dynamic invocation.
 *
 *  Responsibilities
 *  ---------------
 *  • Manage a named NBT int value:
 *      - {@link #getName()}, {@link #setName(String)}
 *      - {@link #getValue()}, {@link #setValue(int)}
 *  • Identify its NBT kind via {@link com.daddyzilla.sbengine.sbcore.services.sbtools.sbtype.TagType#INT}.
 *  • Bridge JSON ↔ NBT:
 *      - {@link #toJson()} → {@link com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonElementData}
 *        as an object with fields: "type", "name", "value".
 *  • Expose dynamic API surface via {@link #getAvailableMethods()} and {@link #invoke(String, java.util.Map)}.
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  IntTagData raw = new IntTagData(128);
 *  raw.setName("score");
 *  IntTagLogic tag = new IntTagLogic(raw);
 *
 *  int v = tag.getValue();      // 128
 *  tag.setValue(256);           // mutate
 *
 *  SBJsonElementData json = tag.toJson(); // serialize
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • {@code toJson()} writes the numeric value as a string for consistency with other tags.
 *  • {@code invoke("setValue", ...)} accepts any {@link Number} and coerces to {@code int}.
 *  • Logic-only wrapper; storage and naming live in {@link com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.IntTagData}.
 *
 *  Part of
 *  -------
 *  • NBT tag logic family (byte, short, int, long, float, double, arrays, compound, list).
 *  • Integrates with SBEngine caches and AccessManager via the bridge layer.
 * ===============================================================
 */
package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.nbttagslogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.IntTagData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.*;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbtype.TagType;

import java.util.Map;
import java.util.Set;

/**
 * Logic wrapper for IntTagData implementing NBTTag and SBMethodResolver interface.
 */
public class IntTagLogic implements NBTTagInterface, SBMethodResolver {

    private final IntTagData data;

    public IntTagLogic(IntTagData data) {
        this.data = data;
    }

    @Override
    public byte getTypeId() {
        return TagType.INT.getId();
    }

    @Override
    public String getName() {
        return data.getName();
    }

    @Override
    public void setName(String name) {
        data.setName(name);
    }

    public int getValue() {
        return data.getValue();
    }

    public void setValue(int value) {
        data.setValue(value);
    }

    public IntTagData getRawData() {
        return data;
    }

    // === JSON Serialization ===

    public SBJsonElementData toJson() {
        SBJsonObjectData json = new SBJsonObjectData();
        json.getMembers().put("type", new SBJsonPrimitiveData("int"));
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
                    setValue(num.intValue());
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
