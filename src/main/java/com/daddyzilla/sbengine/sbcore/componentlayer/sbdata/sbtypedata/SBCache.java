package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryInterface.SBTypeInterface;

public class SBCache {

    // Maps type name (String) to SBTypeInterface instance
    public final Map<String, SBTypeInterface<?>> nameToType = new ConcurrentHashMap<>();

    // Maps Java Class<?> to SBTypeInterface instance
    public final Map<Class<?>, SBTypeInterface<?>> classToType = new ConcurrentHashMap<>();

    // Clear all cached mappings
    public void clear() {
        nameToType.clear();
        classToType.clear();
    }
}
