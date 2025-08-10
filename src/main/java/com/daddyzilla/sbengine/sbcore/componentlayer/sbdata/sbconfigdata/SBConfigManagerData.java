package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbconfigdata;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * Data-only class to hold base folder and config map.
 */
public class SBConfigManagerData {
    private final File baseFolder;
    private final Map<String, SBConfigData> configMap = new HashMap<>();

    public SBConfigManagerData(File baseFolder) {
        this.baseFolder = baseFolder;
        if (!baseFolder.exists()) {
            baseFolder.mkdirs();
        }
    }

    public File getBaseFolder() {
        return baseFolder;
    }

    public Map<String, SBConfigData> getConfigMap() {
        return configMap;
    }
}
