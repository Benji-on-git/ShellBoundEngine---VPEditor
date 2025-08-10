package com.daddyzilla.sbengine.sbcore.productionlayer.facade.facadedata;

import com.daddyzilla.sbengine.sbcore.componentlayer.universal.data.UniversalRegistryData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;

/**
 * Pure data holder for SBJson facade.
 * Holds mappings from name and id to factories.
 */
public class SBJsonFacadeData extends UniversalRegistryData<SBJsonElementLogic> {
    // Inherits:
    // - Map<String, Byte> nameToId
    // - Map<Byte, SBUniversalInterface<SBJsonElementLogic>> idToFactory
}
