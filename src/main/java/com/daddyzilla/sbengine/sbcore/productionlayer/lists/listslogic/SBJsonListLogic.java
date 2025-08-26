package com.daddyzilla.sbengine.sbcore.productionlayer.lists.listslogic;

import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.universal.logic.UniversalRegistryLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.lists.listsdata.SBJsonListData;

public class SBJsonListLogic extends UniversalRegistryLogic<SBJsonElementLogic, SBJsonListData> {

    public SBJsonListLogic() {
        super(new SBJsonListData());
        init();
    }

    private void init() {
        register("null", (byte) 0x00, __unused -> new SBJsonPrimitiveLogic(new SBJsonPrimitiveData("null")));
        register("primitive", (byte) 0x01, args -> new SBJsonPrimitiveLogic(new SBJsonPrimitiveData(args[0].toString())));
        register("object", (byte) 0x02, __unused -> new SBJsonObjectLogic(new SBJsonObjectData()));
        register("array", (byte) 0x03, __unused -> new SBJsonArrayLogic(new SBJsonArrayData()));
    }
}

