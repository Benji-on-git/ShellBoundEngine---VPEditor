package com.daddyzilla.sbengine.sbcore.accesspoint;

import com.daddyzilla.sbengine.plugins.sbcolor.engine.SBComponent;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData;

public interface JsonSerializerInterface {
    SBJsonObjectData serializeSBComponent(SBComponent component);
    String toJsonString(SBComponent component);
}
