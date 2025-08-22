/**
 * ===============================================================
 *  SBEngine - ListTagLogic
 * ===============================================================
 *  Layer: Component (Logic) — NBT
 *
 *  Purpose
 *  -------
 *  • Logic-layer wrapper around {@link com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.ListTagData}.
 *  • Implements {@link com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface}
 *    for NBT contract compliance and {@link com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver}
 *    for dynamic reflection-style access.
 *
 *  Responsibilities
 *  ---------------
 *  • Manage an ordered list of child NBT tags with a uniform element type.
 *  • Provide element manipulation:
 *      - {@link #add(NBTTagInterface)}
 *      - {@link #get(int)}
 *      - {@link #size()}
 *      - {@link #getElements()}
 *  • Track element type (enforces uniform NBT type).
 *  • Bridge JSON ↔ NBT:
 *      - {@link #toJson()} → serialize list into JSON with "type", "name", "elementType", and "value" (array).
 *      - {@link #fromJson(SBJsonObjectData)} → reconstruct logic wrapper and nested tags using {@link NBTJsonConverter}.
 *  • Expose reflective API surface through {@link #getAvailableMethods()} and {@link #invoke(String, java.util.Map)}.
 *
 *  JSON Format
 *  -----------
 *  {
 *    "type": "list",
 *    "name": "<string>",
 *    "elementType": "<byte id>",
 *    "value": [ <element-json>, ... ]
 *  }
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  ListTagData raw = new ListTagData("Items", TagType.INT.getId());
 *  ListTagLogic list = new ListTagLogic(raw);
 *
 *  list.add(new IntTagLogic(new IntTagData("count", 64)));
 *
 *  int size = list.size();   // 1
 *  SBJsonElementData json = list.toJson();
 *
 *  ListTagLogic restored = ListTagLogic.fromJson((SBJsonObjectData) json);
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • The first added element sets the {@code elementType} if unset.
 *  • {@code fromJson()} uses {@link NBTJsonConverter} to reconstruct elements.
 *  • {@code invoke("add", ...)} requires "element" argument to be an {@link NBTTagInterface}.
 *
 *  Part of
 *  -------
 *  • NBT tag logic family (byte, short, int, long, float, double, arrays, compound, list).
 *  • Integrates with SBEngine caches and AccessManager via the bridge layer.
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.nbttagslogic;

import java.util.*;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.ListTagData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.services.sbtools.deserializers.nbt.NBTJsonConverter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbtype.TagType;

/**
 * Logic wrapper for ListTagData implementing NBTTag and SBMethodResolver interface.
 */
public class ListTagLogic implements NBTTagInterface, SBMethodResolver {

    private final ListTagData data;

    public ListTagLogic(ListTagData data) {
        this.data = data;
    }

    @Override
    public byte getTypeId() {
        return TagType.LIST.getId();
    }

    @Override
    public String getName() {
        return data.getName();
    }

    @Override
    public void setName(String name) {
        data.setName(name);
    }

    public List<NBTTagInterface> getElements() {
        List<NBTTagInterface> result = new ArrayList<>();
        for (Object obj : data.getElements()) {
            if (obj instanceof NBTTagInterface) {
                result.add((NBTTagInterface) obj);
            }
        }
        return result;
    }

    public void add(NBTTagInterface element) {
        data.getElements().add(element);
        if (data.getElementType() == TagType.END.getId()) {
            data.setElementType(element.getTypeId());
        }
    }

    public NBTTagInterface get(int index) {
        Object obj = data.getElements().get(index);
        if (obj instanceof NBTTagInterface) {
            return (NBTTagInterface) obj;
        }
        return null;
    }

    public int size() {
        return data.getElements().size();
    }

    public byte getElementType() {
        return data.getElementType();
    }

    public void setElementType(byte elementType) {
        data.setElementType(elementType);
    }

    public ListTagData getRawData() {
        return data;
    }

    // === JSON Serialization ===

    public SBJsonElementData toJson() {
        SBJsonObjectData json = new SBJsonObjectData();
        json.getMembers().put("type", new SBJsonPrimitiveData("list"));
        json.getMembers().put("name", new SBJsonPrimitiveData(getName()));
        json.getMembers().put("elementType", new SBJsonPrimitiveData(String.valueOf(getElementType())));

        SBJsonArrayData array = new SBJsonArrayData();
        for (NBTTagInterface tag : getElements()) {
            if (tag instanceof SBMethodResolver resolver) {
                Object elementJson = resolver.invoke("toJson", Map.of());
                if (elementJson instanceof SBJsonElementData jsonElement) {
                    array.getElements().add(jsonElement);
                }
            }
        }
        json.getMembers().put("value", array);
        return json;
    }

    public static ListTagLogic fromJson(SBJsonObjectData obj) {
        SBJsonObjectLogic logic = new SBJsonObjectLogic(obj);

        String name = logic.getAsStringOrDefault("name", "");
        byte elementType = Byte.parseByte(logic.getAsStringOrDefault("elementType", "0"));

        List<NBTTagInterface> parsedElements = new ArrayList<>();
        for (SBJsonElementData jsonElem : logic.getArray("value")) {
            parsedElements.add(NBTJsonConverter.fromJson(jsonElem));
        }

        List<Object> asObjectList = new ArrayList<>(parsedElements);

        ListTagData data = new ListTagData(name, elementType);
        data.getElements().addAll(asObjectList);
        return new ListTagLogic(data);
    }

    // === SBMethodResolver Implementation ===

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of("getName", "setName", "get", "add", "size", "getElementType", "setElementType", "toJson");
    }

    @Override
    public Object invoke(String methodName, Map<String, Object> args) {
        return switch (methodName) {
            case "getName" -> getName();
            case "setName" -> {
                setName(String.valueOf(args.get("name")));
                yield null;
            }
            case "get" -> {
                int index = (int) args.get("index");
                yield get(index);
            }
            case "add" -> {
                Object tag = args.get("element");
                if (tag instanceof NBTTagInterface nbt) {
                    add(nbt);
                    yield null;
                }
                throw new IllegalArgumentException("element must be of type NBTTag");
            }
            case "size" -> size();
            case "getElementType" -> getElementType();
            case "setElementType" -> {
                Object val = args.get("type");
                if (val instanceof Number num) {
                    setElementType(num.byteValue());
                    yield null;
                }
                throw new IllegalArgumentException("type must be a Number");
            }
            case "toJson" -> toJson();
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
