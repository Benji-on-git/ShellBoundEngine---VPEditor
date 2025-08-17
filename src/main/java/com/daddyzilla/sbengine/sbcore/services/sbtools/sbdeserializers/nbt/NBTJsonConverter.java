package com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.nbt;

import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.nbttagslogic.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.*;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryInterface.NBTTagInterface;

public class NBTJsonConverter {

    // JSON ➜ NBT
    public static NBTTagInterface fromJson(SBJsonElementData json) {
        if (!(json instanceof SBJsonObjectData objData)) {
            throw new IllegalArgumentException("Invalid JSON for NBTTag: not a JSON object");
        }

        SBJsonObjectLogic obj = new SBJsonObjectLogic(objData);
        String typeStr = obj.getAsString("type");
        if (typeStr == null) {
            throw new IllegalArgumentException("NBT JSON must include a 'type' field");
        }

        byte type = Byte.parseByte(typeStr);
        String name = obj.getAsStringOrDefault("name", "");
        SBJsonElementLogic val = obj.get("value");

        return switch (type) {
            case 1 -> { ByteTagData data = new ByteTagData((byte) val.getAsInt()); data.setName(name); yield new ByteTagLogic(data); }
            case 2 -> { ShortTagData data = new ShortTagData((short) val.getAsInt()); data.setName(name); yield new ShortTagLogic(data); }
            case 3 -> { IntTagData data = new IntTagData(val.getAsInt()); data.setName(name); yield new IntTagLogic(data); }
            case 4 -> { LongTagData data = new LongTagData(val.getAsLong()); data.setName(name); yield new LongTagLogic(data); }
            case 5 -> { FloatTagData data = new FloatTagData((float) val.getAsDouble()); data.setName(name); yield new FloatTagLogic(data); }
            case 6 -> { DoubleTagData data = new DoubleTagData(val.getAsDouble()); data.setName(name); yield new DoubleTagLogic(data); }
            case 7 -> { ByteArrayTagLogic tag = ByteArrayTagLogic.fromJson(obj.getData()); tag.setName(name); yield tag; }
            case 8 -> { StringTagData data = new StringTagData(val.getAsString()); data.setName(name); yield new StringTagLogic(data); }
            case 9 -> { ListTagLogic tag = ListTagLogic.fromJson(obj.getData()); tag.setName(name); yield tag; }
            case 10 -> { CompoundTagLogic tag = CompoundTagLogic.fromJson(obj.getData()); tag.setName(name); yield tag; }
            case 11 -> { LongArrayTagLogic tag = LongArrayTagLogic.fromJson(obj.getData()); tag.setName(name); yield tag; }
            default -> throw new IllegalArgumentException("Unknown NBT tag type: " + type);
        };
    }

    // NBT ➜ JSON
    public static SBJsonElementLogic toJson(NBTTagInterface tag) {
        if (!(tag instanceof SBJsonSerializableLogic serializable)) {
            throw new IllegalArgumentException("NBT tag is not serializable to JSON");
        }
        return serializable.toJson();
    }
}
