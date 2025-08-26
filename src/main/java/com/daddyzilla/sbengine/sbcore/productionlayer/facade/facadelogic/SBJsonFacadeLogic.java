package com.daddyzilla.sbengine.sbcore.productionlayer.facade.facadelogic;

import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.universal.logic.UniversalRegistryLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.facade.facadedata.SBJsonFacadeData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBUniversalInterface;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;

/**
 * Logic class that manages registration and creation of JSON element factories.
 */
public class SBJsonFacadeLogic {

    private final SBJsonFacadeData data;
    private final UniversalRegistryLogic<SBJsonElementLogic, SBJsonFacadeData> registryLogic;

    public SBJsonFacadeLogic() {
        this.data = new SBJsonFacadeData();
        this.registryLogic = new UniversalRegistryLogic<>(data);
        initialize();
    }

    private void initialize() {
        register("null", (byte) 0x00, __unused -> new SBJsonPrimitiveLogic(new SBJsonPrimitiveData("null")));
        register("primitive", (byte) 0x01, args -> new SBJsonPrimitiveLogic(new SBJsonPrimitiveData(args[0].toString())));
        register("object", (byte) 0x02, __unused -> new SBJsonObjectLogic(new SBJsonObjectData()));
        register("array", (byte) 0x03, __unused -> new SBJsonArrayLogic(new SBJsonArrayData()));
        // Add more JSON types as needed
    }

    public void register(String name, byte id, SBUniversalInterface<SBJsonElementLogic> factory) {
        registryLogic.register(name, id, factory);
    }

    public SBJsonElementLogic createByName(String name, Object... args) {
        return registryLogic.createByName(name, args);
    }

    public SBJsonElementLogic createById(byte id, Object... args) {
        return registryLogic.createById(id, args);
    }

    // Add any other methods or implement interfaces like SBMethodResolver as needed.
}

