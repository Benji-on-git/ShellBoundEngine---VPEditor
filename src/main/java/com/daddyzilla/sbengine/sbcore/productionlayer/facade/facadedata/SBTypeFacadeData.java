package com.daddyzilla.sbengine.sbcore.productionlayer.facade.facadedata;

import com.daddyzilla.sbengine.sbcore.componentlayer.universal.data.UniversalRegistryData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryInterface.SBTypeInterface;

/**
 * Data class holding SBType registry maps.
 */
public class SBTypeFacadeData extends UniversalRegistryData<SBTypeInterface<?>> {
    // No additional fields needed,
    // inherits:
    // Map<String, Byte> nameToId
    // Map<Byte, SBUniversalInterface<SBTypeInterface<?>>> idToFactory
}
