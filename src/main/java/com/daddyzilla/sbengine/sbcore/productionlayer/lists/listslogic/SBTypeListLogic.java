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
        register("varint",     (byte) 0x00, __unused -> new SBVarIntTypeLogic());
        register("position",   (byte) 0x01, __unused -> new SBPositionTypeLogic());
        register("angle",      (byte) 0x02, __unused -> new SBAngleTypeLogic());
        register("block_pos",  (byte) 0x03, __unused -> new SBBlockPosTypeLogic());
        register("boolean",    (byte) 0x04, __unused -> new SBBooleanTypeLogic());
        register("byte",       (byte) 0x05, __unused -> new SBByteTypeLogic());
        register("short",      (byte) 0x06, __unused -> new SBShortTypeLogic());
        register("int",        (byte) 0x07, __unused -> new SBIntTypeLogic());
        register("long",       (byte) 0x08, __unused -> new SBLongTypeLogic());
        register("float",      (byte) 0x09, __unused -> new SBFloatTypeLogic());
        register("double",     (byte) 0x0A, __unused -> new SBDoubleTypeLogic());
        register("string",     (byte) 0x0B, __unused -> new SBStringTypeLogic());
        register("byte_array", (byte) 0x0C, __unused -> new SBByteArrayTypeLogic());
        register("int_array",  (byte) 0x0D, __unused -> new SBIntArrayTypeLogic());
        register("long_array", (byte) 0x0E, __unused -> new SBLongArrayTypeLogic());
        register("vector",     (byte) 0x0F, __unused -> new SBVectorTypeLogic());
        register("uuid",       (byte) 0x10, __unused -> new SBUUIDTypeLogic());
        register("cache",      (byte) 0x11, __unused -> new SBCacheTypeLogic());

        logger.info("[SBTypeListLogic] Registered SBTypes: " + getAll().keySet());
    }
}

