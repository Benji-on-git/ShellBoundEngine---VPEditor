package com.daddyzilla.sbengine.sbcore.productionlayer.facade.facadedata;

import com.daddyzilla.sbengine.sbcore.componentlayer.universal.data.UniversalRegistryData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;

/**
 * Pure data holder for the NBT Facade.
 * Holds mappings from names/IDs to factories.
 */
public class NBTFacadeData extends UniversalRegistryData<NBTTagInterface> {
    // No additional fields or methods needed.
    // Inherits nameToId and idToFactory maps from UniversalRegistryData
}
