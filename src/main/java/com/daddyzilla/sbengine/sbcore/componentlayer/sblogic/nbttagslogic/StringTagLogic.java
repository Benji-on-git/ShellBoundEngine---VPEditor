package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.nbttagslogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.StringTagData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.*;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryInterface.NBTTagInterface;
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
