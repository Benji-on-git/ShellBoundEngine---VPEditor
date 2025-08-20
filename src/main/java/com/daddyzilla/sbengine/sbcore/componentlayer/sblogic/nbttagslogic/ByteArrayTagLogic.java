package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.nbttagslogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.ByteArrayTagData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.*;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbtype.TagType;

import java.util.*;

/**
 * Logic wrapper for ByteArrayTagData providing NBT operations.
 */
public class ByteArrayTagLogic implements NBTTagInterface, SBMethodResolver, SBJsonSerializableLogic {

    private final ByteArrayTagData data;

    public ByteArrayTagLogic(ByteArrayTagData data) {
        this.data = data;
    }

    @Override
    public byte getTypeId() {
        return TagType.BYTE_ARRAY.getId();
    }

    @Override
    public String getName() {
        return data.getName();
    }

    @Override
    public void setName(String name) {
        data.setName(name);
    }

    public byte[] getValue() {
        return data.getValue();
    }

    public void setValue(byte[] value) {
        data.setValue(value);
    }

    public ByteArrayTagData getRawData() {
        return data;
    }

    // === JSON Serialization ===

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

    @Override
    public String toJsonString() {
        return toJson().toJsonString();
    }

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
