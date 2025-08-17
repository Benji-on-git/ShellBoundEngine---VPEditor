package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.nbttagslogic;

import java.util.Map;
import java.util.Set;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.CompoundTagData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryInterface.NBTTagInterface;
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

            NBTTagInterface tag = com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.nbt.NBTJsonConverter.fromJson(jsonElement);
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
