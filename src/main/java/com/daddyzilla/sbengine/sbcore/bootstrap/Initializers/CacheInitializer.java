package com.daddyzilla.sbengine.sbcore.bootstrap.Initializers;

import com.daddyzilla.sbengine.sbcore.bridgelayer.BridgeCacheLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.componentcache.componentcachedata.SBComponentCacheData;
import com.daddyzilla.sbengine.sbcore.componentlayer.componentcache.componentcachelogic.SBComponentCacheLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbconfiglogic.SBConfigLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachedata.SBConfigCacheData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachedata.SBJsonCacheData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.SBConfigCacheLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.SBJsonCacheLogic;

import java.io.File;

public class CacheInitializer {

    public static void initializeCaches() {
        // Initialize SBConfig cache
        SBConfigCacheData configCacheData = new SBConfigCacheData();
        File configCacheFile = new File("data/sbconfig_cache.json");
        SBConfigCacheLogic configCacheLogic = new SBConfigCacheLogic(configCacheData, configCacheFile);

        SBComponentCacheData<SBConfigLogic> configComponentCacheData = new SBComponentCacheData<>(configCacheLogic);
        SBComponentCacheLogic<SBConfigLogic> configComponentCacheLogic = new SBComponentCacheLogic<>(configComponentCacheData);

        BridgeCacheLogic.register("sbconfig", configComponentCacheLogic);

        // Initialize SBJson cache
        SBJsonCacheData jsonCacheData = new SBJsonCacheData();
        File jsonCacheFile = new File("data/sbjson_cache.json");
        SBJsonCacheLogic jsonCacheLogic = new SBJsonCacheLogic(jsonCacheData, jsonCacheFile);

        SBComponentCacheData<SBJsonObjectLogic> jsonComponentCacheData = new SBComponentCacheData<>(jsonCacheLogic);
        SBComponentCacheLogic<SBJsonObjectLogic> jsonComponentCacheLogic = new SBComponentCacheLogic<>(jsonComponentCacheData);

        BridgeCacheLogic.register("sbjson", jsonComponentCacheLogic);

        // TODO: Initialize other caches similarly (NBTCache, SBTypeCache, etc.)
    }
}
