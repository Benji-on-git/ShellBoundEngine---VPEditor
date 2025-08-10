package com.daddyzilla.sbengine.sbcore.productionlayer.lists.listsdata;

import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbconfigdata.SBConfigData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbconfiglogic.SBConfigLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.universal.data.UniversalRegistryData;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class SBConfigListData extends UniversalRegistryData<SBConfigLogic> {

    private File baseFolder;

    // Store config name → SBConfigData (raw data)
    private final Map<String, SBConfigData> configMap = new HashMap<>();

    public SBConfigListData(File baseFolder) {
        this.baseFolder = baseFolder;
    }

    public File getBaseFolder() {
        return baseFolder;
    }

    public void setBaseFolder(File baseFolder) {
        this.baseFolder = baseFolder;
    }

    public Map<String, SBConfigData> getConfigMap() {
        return configMap;
    }
}
