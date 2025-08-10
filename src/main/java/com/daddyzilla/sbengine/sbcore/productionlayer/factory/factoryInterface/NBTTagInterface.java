package com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryInterface;

import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonElementData;

public interface NBTTagInterface {
    byte getTypeId();

    String getName();
    void setName(String name);

    SBJsonElementData toJson();
}
