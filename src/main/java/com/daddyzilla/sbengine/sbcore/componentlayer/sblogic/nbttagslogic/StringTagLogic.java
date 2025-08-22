/**
 * ===============================================================
 *  SBEngine - StringTagLogic
 * ===============================================================
 *  Layer: Component (Logic) — NBT
 *
 *  Purpose
 *  -------
 *  • Logic-layer wrapper around {@link com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.StringTagData}.
 *  • Implements {@link com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface}
 *    for NBT compliance and {@link com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver}
 *    for dynamic method resolution.
 *
 *  Responsibilities
 *  ----------------
 *  • Encapsulates a single named {@code String} primitive tag.
 *  • Provides getters/setters for the raw value and metadata:
 *      - {@link #getValue()}
 *      - {@link #setValue(String)}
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
 *    "type": "string",
 *    "name": "<string>",
 *    "value": "<string>"
 *  }
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  StringTagData raw = new StringTagData("nickname", "Evolve");
 *  StringTagLogic tag = new StringTagLogic(raw);
 *
 *  String value = tag.getValue();   // "Evolve"
 *  SBJsonElementData json = tag.toJson();
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • {@code setValue()} enforces string-only input.
 *  • Unlike numeric tags, this stores arbitrary text (UTF-8 safe).
 *  • Forms part of the NBT primitive family: Byte, Short, Int, Long, Float,
 *    Double, String.
 *
 *  Part of
 *  -------
 *  • NBT tag logic family (primitives, arrays, compound, list).
 *  • Used in serialization, dynamic adapters, and caching subsystems in SBEngine.
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.nbttagslogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.StringTagData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.*;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbtype.TagType;

import java.util.Map;
import java.util.Set;

/**
 * Logic wrapper for StringTagData implementing NBTTag and SBMethodResolver.
 */
public class StringTagLogic implements NBTTagInterface, SBMethodResolver {

    private final StringTagData data;

    public StringTagLogic(StringTagData data) {
        this.data = data;
    }

    @Override
    public byte getTypeId() {
        return TagType.STRING.getId();
    }

    @Override
    public String getName() {
        return data.getName();
    }

    @Override
    public void setName(String name) {
        data.setName(name);
    }

    public String getValue() {
        return data.getValue();
    }

    public void setValue(String value) {
        data.setValue(value);
    }

    public StringTagData getRawData() {
        return data;
    }

    // === JSON Serialization ===

    public SBJsonElementData toJson() {
        SBJsonObjectData json = new SBJsonObjectData();
        json.getMembers().put("type", new SBJsonPrimitiveData("string"));
        json.getMembers().put("name", new SBJsonPrimitiveData(getName()));
        json.getMembers().put("value", new SBJsonPrimitiveData(getValue()));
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
                if (raw instanceof String str) {
                    setValue(str);
                } else {
                    throw new IllegalArgumentException("value must be a string for setValue");
                }
                yield null;
            }
            case "toJson" -> toJson();
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
