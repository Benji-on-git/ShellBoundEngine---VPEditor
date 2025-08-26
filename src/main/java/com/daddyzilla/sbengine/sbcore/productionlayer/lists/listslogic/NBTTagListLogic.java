package com.daddyzilla.sbengine.sbcore.productionlayer.lists.listslogic;

import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.nbttagslogic.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.universal.logic.UniversalRegistryLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.lists.listsdata.NBTTagListData;

public class NBTTagListLogic extends UniversalRegistryLogic<NBTTagInterface, NBTTagListData> {

    public NBTTagListLogic() {
        super(new NBTTagListData());
        init();
    }

    private void init() {
        register("end",        (byte) 0x00, __unused -> null);
        register("byte",       (byte) 0x01, args -> new ByteTagLogic(new ByteTagData((byte) args[0])));
        register("short",      (byte) 0x02, args -> new ShortTagLogic(new ShortTagData((short) args[0])));
        register("int",        (byte) 0x03, args -> new IntTagLogic(new IntTagData((int) args[0])));
        register("long",       (byte) 0x04, args -> new LongTagLogic(new LongTagData((long) args[0])));
        register("float",      (byte) 0x05, args -> new FloatTagLogic(new FloatTagData((float) args[0])));
        register("double",     (byte) 0x06, args -> new DoubleTagLogic(new DoubleTagData((double) args[0])));
        register("byte_array", (byte) 0x07, args -> new ByteArrayTagLogic(new ByteArrayTagData((byte[]) args[0])));
        register("string",     (byte) 0x08, args -> new StringTagLogic(new StringTagData((String) args[0])));
        register("list",       (byte) 0x09, args -> {
            byte elementType = (byte) args[0];
            ListTagData listData = new ListTagData();
            listData.setElementType(elementType);
            return new ListTagLogic(listData);
        });
        register("compound",   (byte) 0x0A, __unused -> new CompoundTagLogic(new CompoundTagData()));
        register("long_array", (byte) 0x0C, args -> new LongArrayTagLogic(new LongArrayTagData((long[]) args[0])));
    }
}

