/**
 * ===============================================================
 *  SBEngine - LongTagLogic
 * ===============================================================
 *  Layer: Component (Logic) — NBT
 *
 *  Purpose
 *  -------
 *  • Logic-layer wrapper around {@link com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.LongTagData}.
 *  • Implements {@link com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface}
 *    for NBT compliance and {@link com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver}
 *    for dynamic method resolution.
 *
 *  Responsibilities
 *  ----------------
 *  • Encapsulates a single named {@code long} primitive tag.
 *  • Provides getters/setters for the raw value and metadata:
 *      - {@link #getValue()}
 *      - {@link #setValue(long)}
 *      - {@link #getName()}
 *      - {@link #setName(String)}
 *  • Converts to JSON for persistence:
 *      - {@link #toJson()} → serialize into object with "type", "name", "value".
 *  • Exposes reflective API surface for dynamic AccessManager or scripting:
 *      - {@link #getAvailableMethods()}
 *      - {@link #invoke(String, java.util.Map)}.
 *
 *  JSON Format
 *  -----------
 *  {
 *    "type": "long",
 *    "name": "<string>",
 *    "value": "<long>"
 *  }
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  LongTagData raw = new LongTagData("health", 42L);
 *  LongTagLogic tag = new LongTagLogic(raw);
 *
 *  long value = tag.getValue();   // 42
 *  SBJsonElementData json = tag.toJson();
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • {@code setValue()} enforces numeric input (either {@code long} or any {@link Number}).
 *  • This tag represents a primitive single value, not an array or compound.
 *  • Forms part of the NBT primitive family: Byte, Short, Int, Long, Float, Double, String.
 *
 *  Part of
 *  -------
 *  • NBT tag logic family (primitives, arrays, compound, list).
 *  • Used in serialization, dynamic adapters, and caching subsystems in SBEngine.
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.nbttagslogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.LongTagData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.*;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbtype.TagType;

import java.util.Map;
import java.util.Set;

/**
 * Logic wrapper for LongTagData implementing NBTTag and SBMethodResolver.
 */
public class LongTagLogic implements NBTTagInterface, SBMethodResolver {

    private final LongTagData data;

    public LongTagLogic(LongTagData data) {
        this.data = data;
    }

    @Override
    public byte getTypeId() {
        return TagType.LONG.getId();
    }

    @Override
    public String getName() {
        return data.getName();
    }

    @Override
    public void setName(String name) {
        data.setName(name);
    }

    public long getValue() {
        return data.getValue();
    }

    public void setValue(long value) {
        data.setValue(value);
    }

    public LongTagData getRawData() {
        return data;
    }

    // === JSON Serialization ===

    public SBJsonElementData toJson() {
        SBJsonObjectData json = new SBJsonObjectData();
        json.getMembers().put("type", new SBJsonPrimitiveData("long"));
        json.getMembers().put("name", new SBJsonPrimitiveData(getName()));
        json.getMembers().put("value", new SBJsonPrimitiveData(String.valueOf(getValue())));
        return json;
    }

    // === SBMethodResolver ===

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
                if (raw instanceof Number num) {
                    setValue(num.longValue());
                } else {
                    throw new IllegalArgumentException("value must be a number for setValue");
                }
                yield null;
            }
            case "toJson" -> toJson();
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
