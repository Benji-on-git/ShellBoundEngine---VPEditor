package com.daddyzilla.sbengine.sbcore.productionlayer.lists.listslogic;

import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbtypelogic.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.universal.logic.UniversalRegistryLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.lists.listsdata.SBTypeListData;

import java.util.logging.Logger;

public class SBTypeListLogic extends UniversalRegistryLogic<SBTypeInterface<?>, SBTypeListData> {

    private static final Logger logger = Logger.getLogger("SBTypeList");

    public SBTypeListLogic() {
        super(new SBTypeListData());
        registerDefaults();
    }

    private void registerDefaults() {
        register("varint",     (byte) 0x00, _ -> new SBVarIntTypeLogic());
        register("position",   (byte) 0x01, _ -> new SBPositionTypeLogic());
        register("angle",      (byte) 0x02, _ -> new SBAngleTypeLogic());
        register("block_pos",  (byte) 0x03, _ -> new SBBlockPosTypeLogic());
        register("boolean",    (byte) 0x04, _ -> new SBBooleanTypeLogic());
        register("byte",       (byte) 0x05, _ -> new SBByteTypeLogic());
        register("short",      (byte) 0x06, _ -> new SBShortTypeLogic());
        register("int",        (byte) 0x07, _ -> new SBIntTypeLogic());
        register("long",       (byte) 0x08, _ -> new SBLongTypeLogic());
        register("float",      (byte) 0x09, _ -> new SBFloatTypeLogic());
        register("double",     (byte) 0x0A, _ -> new SBDoubleTypeLogic());
        register("string",     (byte) 0x0B, _ -> new SBStringTypeLogic());
        register("byte_array", (byte) 0x0C, _ -> new SBByteArrayTypeLogic());
        register("int_array",  (byte) 0x0D, _ -> new SBIntArrayTypeLogic());
        register("long_array", (byte) 0x0E, _ -> new SBLongArrayTypeLogic());
        register("vector",     (byte) 0x0F, _ -> new SBVectorTypeLogic());
        register("uuid",       (byte) 0x10, _ -> new SBUUIDTypeLogic());
        register("cache",      (byte) 0x11, _ -> new SBCacheTypeLogic());

        logger.info("[SBTypeListLogic] Registered SBTypes: " + getAll().keySet());
    }
}
