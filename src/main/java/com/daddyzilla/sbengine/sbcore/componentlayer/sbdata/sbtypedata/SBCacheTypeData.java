// File: com.daddyzilla.sbengine.sbcore.sbtype.sbtypedata.SBCache.java
package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryInterface.SBTypeInterface;

public class SBCacheTypeData {

    public final Map<String, SBTypeInterface<?>> nameToType = new ConcurrentHashMap<>();
    public final Map<Class<?>, SBTypeInterface<?>> classToType = new ConcurrentHashMap<>();

    public void clear() {
        nameToType.clear();
        classToType.clear();
    }
}
