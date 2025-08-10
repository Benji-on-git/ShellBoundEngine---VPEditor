package com.daddyzilla.sbengine.sbcore.productionlayer.productionlayerregistry;

import com.daddyzilla.sbengine.sbcore.productionlayer.facade.facademanager.NBTFacadeManager;
import com.daddyzilla.sbengine.sbcore.productionlayer.facade.facademanager.SBConfigManager;
import com.daddyzilla.sbengine.sbcore.productionlayer.facade.facademanager.SBJsonFacadeManager;
import com.daddyzilla.sbengine.sbcore.productionlayer.facade.facademanager.SBTypeFacadeManager;

import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryclass.NBTFactory;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryclass.SBConfigFactory;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryclass.SBJsonFactory;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryclass.SBTypeFactory;

import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.NBTCacheLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.SBConfigCacheLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.SBJsonCacheLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.SBTypeCacheLogic;

import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryInterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryInterface.SBTypeInterface;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;

public class ProductionRegistry {

    // Facade managers
    private final NBTFacadeManager<NBTTagInterface> nbtFacadeManager;
    private final SBConfigManager sbConfigManager;
    private final SBJsonFacadeManager<SBJsonElementLogic> sbJsonFacadeManager;
    private final SBTypeFacadeManager<SBTypeInterface<?>> sbTypeFacadeManager;

    // Factories
    private final NBTFactory nbtFactory;
    private final SBConfigFactory sbConfigFactory;
    private final SBJsonFactory sbJsonFactory;
    private final SBTypeFactory sbTypeFactory;

    // Cache logic
    private final NBTCacheLogic nbtCacheLogic;
    private final SBConfigCacheLogic sbConfigCacheLogic;
    private final SBJsonCacheLogic sbJsonCacheLogic;
    private final SBTypeCacheLogic sbTypeCacheLogic;

    // Constructor to inject all dependencies
    public ProductionRegistry(
            NBTFacadeManager<NBTTagInterface> nbtFacadeManager,
            SBConfigManager sbConfigManager,
            SBJsonFacadeManager<SBJsonElementLogic> sbJsonFacadeManager,
            SBTypeFacadeManager<SBTypeInterface<?>> sbTypeFacadeManager,
            NBTFactory nbtFactory,
            SBConfigFactory sbConfigFactory,
            SBJsonFactory sbJsonFactory,
            SBTypeFactory sbTypeFactory,
            NBTCacheLogic nbtCacheLogic,
            SBConfigCacheLogic sbConfigCacheLogic,
            SBJsonCacheLogic sbJsonCacheLogic,
            SBTypeCacheLogic sbTypeCacheLogic
    ) {
        this.nbtFacadeManager = nbtFacadeManager;
        this.sbConfigManager = sbConfigManager;
        this.sbJsonFacadeManager = sbJsonFacadeManager;
        this.sbTypeFacadeManager = sbTypeFacadeManager;

        this.nbtFactory = nbtFactory;
        this.sbConfigFactory = sbConfigFactory;
        this.sbJsonFactory = sbJsonFactory;
        this.sbTypeFactory = sbTypeFactory;

        this.nbtCacheLogic = nbtCacheLogic;
        this.sbConfigCacheLogic = sbConfigCacheLogic;
        this.sbJsonCacheLogic = sbJsonCacheLogic;
        this.sbTypeCacheLogic = sbTypeCacheLogic;
    }

    // Facade managers getters
    public NBTFacadeManager<NBTTagInterface> getNbtFacadeManager() {
        return nbtFacadeManager;
    }

    public SBConfigManager getSbConfigManager() {
        return sbConfigManager;
    }

    public SBJsonFacadeManager<SBJsonElementLogic> getSbJsonFacadeManager() {
        return sbJsonFacadeManager;
    }

    public SBTypeFacadeManager<SBTypeInterface<?>> getSbTypeFacadeManager() {
        return sbTypeFacadeManager;
    }

    // Factories getters
    public NBTFactory getNbtFactory() {
        return nbtFactory;
    }

    public SBConfigFactory getSbConfigFactory() {
        return sbConfigFactory;
    }

    public SBJsonFactory getSbJsonFactory() {
        return sbJsonFactory;
    }

    public SBTypeFactory getSbTypeFactory() {
        return sbTypeFactory;
    }

    // Cache logic getters
    public NBTCacheLogic getNbtCacheLogic() {
        return nbtCacheLogic;
    }

    public SBConfigCacheLogic getSbConfigCacheLogic() {
        return sbConfigCacheLogic;
    }

    public SBJsonCacheLogic getSbJsonCacheLogic() {
        return sbJsonCacheLogic;
    }

    public SBTypeCacheLogic getSbTypeCacheLogic() {
        return sbTypeCacheLogic;
    }
}
