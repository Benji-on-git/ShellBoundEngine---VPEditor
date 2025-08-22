/**
 * ===============================================================
 *  SBEngine - DoubleTagLogic
 * ===============================================================
 *  Layer: Component (Logic) — NBT
 *
 *  Purpose
 *  -------
 *  • Logic-layer wrapper around {@link com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.DoubleTagData}.
 *  • Implements {@link com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface}
 *    for NBT compliance and {@link com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver}
 *    for dynamic method invocation.
 *
 *  Responsibilities
 *  ---------------
 *  • Manage a named NBT double value.
 *  • Provide standard operations:
 *      - {@link #getName()}, {@link #setName(String)}
 *      - {@link #getValue()}, {@link #setValue(double)}
 *  • Identify itself as {@link com.daddyzilla.sbengine.sbcore.services.sbtools.sbtype.TagType#DOUBLE}.
 *  • Bridge JSON ↔ NBT:
 *      - {@link #toJson()} → {@link com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData}.
 *  • Expose dynamic API surface via {@link #getAvailableMethods()} and {@link #invoke(String, Map)}.
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  DoubleTagData raw = new DoubleTagData(42.42);
 *  raw.setName("speed");
 *  DoubleTagLogic tag = new DoubleTagLogic(raw);
 *
 *  // Access value
 *  double v = tag.getValue();   // 42.42
 *
 *  // Change value
 *  tag.setValue(99.99);
 *
 *  // Serialize to JSON
 *  SBJsonElementData json = tag.toJson();
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • `toJson()` encodes value as a string for consistency with other numeric tags.
 *  • {@code invoke("setValue", ...)} accepts any {@link Number} and coerces to double.
 *  • This class is strictly logic-only; raw data is kept in {@link DoubleTagData}.
 *
 *  Part of
 *  -------
 *  • NBT tag logic family (byte, short, int, long, float, double, arrays, compound, list).
 *  • Integrates with SBEngine caches and AccessManager.
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.nbttagslogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.DoubleTagData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbtype.TagType;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonElementData;

import java.util.Map;
import java.util.Set;

/**
 * Logic wrapper for DoubleTagData implementing NBTTag interface.
 */
public class DoubleTagLogic implements NBTTagInterface, SBMethodResolver {

    private final DoubleTagData data;

    public DoubleTagLogic(DoubleTagData data) {
        this.data = data;
    }

    @Override
    public byte getTypeId() {
        return TagType.DOUBLE.getId();
    }

    @Override
    public String getName() {
        return data.getName();
    }

    @Override
    public void setName(String name) {
        data.setName(name);
    }

    public double getValue() {
        return data.getValue();
    }

    public void setValue(double value) {
        data.setValue(value);
    }

    public DoubleTagData getRawData() {
        return data;
    }

    // === JSON Serialization ===

    public SBJsonElementData toJson() {
        SBJsonObjectData json = new SBJsonObjectData();
        json.getMembers().put("type", new SBJsonPrimitiveData("double"));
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
                    setValue(num.doubleValue());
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
