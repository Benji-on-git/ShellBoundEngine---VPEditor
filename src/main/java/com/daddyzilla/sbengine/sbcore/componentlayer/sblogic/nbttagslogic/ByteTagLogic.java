package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.nbttagslogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.ByteTagData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryInterface.NBTTagInterface;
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
