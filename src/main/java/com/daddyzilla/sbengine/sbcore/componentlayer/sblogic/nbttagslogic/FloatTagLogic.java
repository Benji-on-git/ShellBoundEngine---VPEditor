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
