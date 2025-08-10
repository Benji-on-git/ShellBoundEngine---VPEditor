package com.daddyzilla.sbengine.sbcore.componentlayer.universal.data;

import java.util.HashMap;
import java.util.Map;

import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryInterface.SBUniversalInterface;

public class UniversalRegistryData<T> {
    public final Map<String, Byte> nameToId = new HashMap<>();
    public final Map<Byte, SBUniversalInterface<T>> idToFactory = new HashMap<>();
}
