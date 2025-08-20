package com.daddyzilla.sbengine.sbcore.productionlayer.facade.facadelogic;

import com.daddyzilla.sbengine.sbcore.componentlayer.universal.logic.UniversalRegistryLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.facade.facadedata.SBTypeFacadeData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;

/**
 * Logic class managing the SBType facade registry.
 */
public class SBTypeFacadeLogic extends UniversalRegistryLogic<SBTypeInterface<?>, SBTypeFacadeData> {

    public SBTypeFacadeLogic() {
        super(new SBTypeFacadeData());
        initialize();
    }

    private void initialize() {
        // Register built-in SBTypes here as needed
        // e.g. register("int", (byte)0x01, args -> new SBIntTypeLogic());
    }
}
