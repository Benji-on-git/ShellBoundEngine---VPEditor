package com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryclass;

import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbconfiglogic.SBConfigLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachedata.SBConfigCacheData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.SBConfigCacheLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBCacheInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBUniversalInterface;

import java.io.File;
import java.util.Objects;

public class SBConfigFactory implements SBUniversalInterface<SBConfigLogic> {

    private final SBConfigCacheData data;
    private final SBConfigCacheLogic logic;

    public SBConfigFactory(File cacheFile) {
        this.data = new SBConfigCacheData();
        this.logic = new SBConfigCacheLogic(data, cacheFile);
    }

    @Override
    public SBConfigLogic create(Object... args) {
        if (args.length > 0 && args[0] instanceof File file) {
            String key = file.getAbsolutePath().toLowerCase();
            if (logic.contains(key)) {
                return Objects.requireNonNull(logic.get(key));
            }
            SBConfigLogic instance = new SBConfigLogic(file);
            logic.put(key, instance);
            return instance;
        }
        throw new IllegalArgumentException("SBConfigFactory requires a File argument to create SBConfigLogic");
    }

    public void clearCache() {
        logic.clear();
    }

    public SBCacheInterface<SBConfigLogic> getCacheLogic() {
        return logic;
    }

    public SBConfigCacheData getCacheData() {
        return data;
    }
}
