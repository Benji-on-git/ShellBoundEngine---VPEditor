/**
 * ===============================================================
 *  SBEngine - CompoundTagLogic
 * ===============================================================
 *  Layer: Component (Logic) — NBT
 *
 *  Purpose
 *  -------
 *  • Logic-layer wrapper around {@link com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.CompoundTagData}.
 *  • Implements {@link com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface}
 *    for NBT compliance and {@link com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver}
 *    for dynamic method invocation.
 *
 *  Responsibilities
 *  ---------------
 *  • Manage a named compound (map) of child NBT tags.
 *  • Provide standard operations:
 *      - {@link #get(String)}, {@link #put(String, NBTTagInterface)},
 *        {@link #containsKey(String)}, {@link #keySet()}, {@link #size()}.
 *  • Identify itself as {@link com.daddyzilla.sbengine.sbcore.services.sbtools.sbtype.TagType#COMPOUND}.
 *  • Bridge JSON ↔ NBT:
 *      - {@link #toJson()} → {@link com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData}
 *      - {@link #fromJson(SBJsonObjectData)} → CompoundTagLogic
 *  • Expose dynamic API surface via {@link #getAvailableMethods()} and {@link #invoke(String, Map)}.
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  CompoundTagData raw = new CompoundTagData();
 *  raw.setName("playerData");
 *  CompoundTagLogic compound = new CompoundTagLogic(raw);
 *
 *  // Put child tags
 *  compound.put("health", new ByteTagLogic(new ByteTagData((byte) 20)));
 *
 *  // Access child
 *  NBTTagInterface health = compound.get("health");
 *
 *  // Serialize to JSON
 *  SBJsonElementData json = compound.toJson();
 *
 *  // Round-trip
 *  CompoundTagLogic copy = CompoundTagLogic.fromJson((SBJsonObjectData) json);
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • Each child must implement {@code toJson()}, otherwise it is skipped during serialization.
 *  • Deserialization uses {@code NBTJsonConverter.fromJson(...)} to construct appropriate child tags.
 *  • {@code invoke("put", ...)} requires {@link NBTTagInterface} as the value or throws.
 *
 *  Part of
 *  -------
 *  • NBT tag logic family (compound, list, arrays, primitives).
 *  • Integrates with SBEngine caches and AccessManager.
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.nbttagslogic;

import java.util.Map;
import java.util.Set;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.CompoundTagData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbtype.TagType;

/**
 * Logic wrapper for CompoundTagData implementing NBTTag interface.
 */
public class CompoundTagLogic implements NBTTagInterface, SBMethodResolver {

    private final CompoundTagData data;

    public CompoundTagLogic(CompoundTagData data) {
        this.data = data;
    }

    @Override
    public byte getTypeId() {
        return TagType.COMPOUND.getId();
    }

    @Override
    public String getName() {
        return data.getName();
    }

    @Override
    public void setName(String name) {
        data.setName(name);
    }

    @SuppressWarnings("unchecked")
    public Map<String, NBTTagInterface> getValue() {
        return (Map<String, NBTTagInterface>) (Map<?, ?>) data.getValue();
    }

    public void put(String key, NBTTagInterface tag) {
        data.getValue().put(key, tag);
    }

    public NBTTagInterface get(String key) {
        Object val = data.getValue().get(key);
        return (val instanceof NBTTagInterface tag) ? tag : null;
    }

    public boolean containsKey(String key) {
        return data.getValue().containsKey(key);
    }

    public Set<String> keySet() {
        return data.getValue().keySet();
    }

    public int size() {
        return data.getValue().size();
    }

    // === JSON Serialization ===

    @Override
    public SBJsonElementData toJson() {
        SBJsonObjectData root = new SBJsonObjectData();
        root.getMembers().put("name", new SBJsonPrimitiveData(getName()));
        root.getMembers().put("type", new SBJsonPrimitiveData("compound"));

        SBJsonObjectData content = new SBJsonObjectData();
        for (Map.Entry<String, NBTTagInterface> entry : getValue().entrySet()) {
            if (entry.getValue() instanceof SBMethodResolver resolver &&
                hasToJson(resolver)) {
                content.getMembers().put(entry.getKey(), ((SBJsonObjectData) invokeToJson(resolver)));
            }
        }
        root.getMembers().put("value", content);
        return root;
    }

    private boolean hasToJson(SBMethodResolver resolver) {
        try {
            resolver.getClass().getMethod("toJson");
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    private Object invokeToJson(SBMethodResolver resolver) {
        try {
            return resolver.getClass().getMethod("toJson").invoke(resolver);
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke toJson on: " + resolver.getClass().getSimpleName(), e);
        }
    }

    // === JSON Deserialization ===

    public static CompoundTagLogic fromJson(SBJsonObjectData json) {
        SBJsonObjectLogic logic = new SBJsonObjectLogic(json);

        String name = logic.getAsStringOrDefault("name", "");
        SBJsonObjectLogic valueLogic = logic.getAsObject("value");

        CompoundTagData data = new CompoundTagData();
        data.setName(name);

        for (Map.Entry<String, SBJsonElementData> entry : valueLogic.getData().getMembers().entrySet()) {
            String key = entry.getKey();
            SBJsonElementData jsonElement = entry.getValue();

            NBTTagInterface tag = com.daddyzilla.sbengine.sbcore.services.sbtools.deserializers.nbt.NBTJsonConverter.fromJson(jsonElement);
            tag.setName(key);
            data.getValue().put(key, tag);
        }

        return new CompoundTagLogic(data);
    }

    // === SBMethodResolver Implementation ===

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of("getName", "setName", "get", "put", "containsKey", "size", "toJson");
    }

    @Override
    public Object invoke(String methodName, Map<String, Object> args) {
        return switch (methodName) {
            case "getName" -> getName();
            case "setName" -> {
                setName(String.valueOf(args.get("name")));
                yield null;
            }
            case "get" -> get(String.valueOf(args.get("key")));
            case "put" -> {
                Object key = args.get("key");
                Object value = args.get("value");
                if (value instanceof NBTTagInterface tag) {
                    put(String.valueOf(key), tag);
                } else {
                    throw new IllegalArgumentException("Value must be an NBTTag");
                }
                yield null;
            }
            case "containsKey" -> containsKey(String.valueOf(args.get("key")));
            case "size" -> size();
            case "toJson" -> toJson();
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
