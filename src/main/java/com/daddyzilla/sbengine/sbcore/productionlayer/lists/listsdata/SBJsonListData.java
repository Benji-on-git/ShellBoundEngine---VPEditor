package com.daddyzilla.sbengine.sbcore.productionlayer.lists.listsdata;

import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.universal.data.UniversalRegistryData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBUniversalInterface;

import java.util.HashMap;
import java.util.Map;

public class SBJsonListData extends UniversalRegistryData<SBJsonElementLogic> {
    public final Map<String, Byte> nameToId = new HashMap<>();
    public final Map<Byte, SBUniversalInterface<SBJsonElementLogic>> idToFactory = new HashMap<>();
}