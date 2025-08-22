/**
 * ===============================================================
 *  SBEngine - SBConfigManagerLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBConfig
 *
 *  Purpose
 *  -------
 *  Manages multiple configuration files within a base folder. 
 *  Provides centralized access, load, save, and reload operations 
 *  for configs, while supporting both instance-based and static 
 *  singleton access.
 *
 *  Responsibilities
 *  ----------------
 *  • Load configs by name or custom filename
 *  • Expose root JSON logic (SBJsonObjectLogic) or raw config logic
 *  • Save or reload all managed configs
 *  • Provide static convenience accessors for typed values
 *  • Maintain a singleton instance for global access
 * ===============================================================
 */
package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbconfiglogic;

import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbconfigdata.SBConfigManagerData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;

import java.io.File;

/**
 * Logic class to manage multiple config files.
 */
public class SBConfigManagerLogic {

    private final SBConfigManagerData data;

    private static SBConfigManagerLogic instance;

    public SBConfigManagerLogic(SBConfigManagerData data) {
        this.data = data;
        instance = this;
    }

    public void loadConfig(String name) {
        File file = new File(data.getBaseFolder(), name + ".json");
        SBConfigLogic configFileLogic = new SBConfigLogic(file);
        data.getConfigMap().put(name.toLowerCase(), configFileLogic.getData());
    }

    public void loadConfig(String name, String customFilename) {
        File file = new File(data.getBaseFolder(), customFilename);
        SBConfigLogic configFileLogic = new SBConfigLogic(file);
        data.getConfigMap().put(name.toLowerCase(), configFileLogic.getData());
    }

    public SBJsonObjectLogic get(String name) {
        SBConfigLogic configFileLogic = getConfigLogic(name);
        return configFileLogic != null ? configFileLogic.getRootLogic() : new SBJsonObjectLogic(new SBJsonObjectData());
    }

    public SBConfigLogic getRaw(String name) {
        return getConfigLogic(name);
    }

    public void saveAll() {
        data.getConfigMap().values().forEach(configFileData -> {
            SBConfigLogic logic = new SBConfigLogic(configFileData);
            logic.save();
        });
    }

    public void reloadAll() {
        data.getConfigMap().values().forEach(configFileData -> {
            SBConfigLogic logic = new SBConfigLogic(configFileData);
            logic.load();
        });
    }

    private SBConfigLogic getConfigLogic(String name) {
        var configFileData = data.getConfigMap().get(name.toLowerCase());
        return configFileData == null ? null : new SBConfigLogic(configFileData);
    }

    // Static access to instance
    public static SBConfigManagerLogic getInstance() {
        return instance;
    }

    // Static convenience methods

    public static int getInt(String configName, String path, int defaultValue) {
        var manager = getInstance();
        if (manager == null) return defaultValue;
        SBConfigLogic root = manager.getRaw(configName);
        return root != null ? root.getInt(path, defaultValue) : defaultValue;
    }

    public static long getLong(String configName, String path, long defaultValue) {
        var manager = getInstance();
        if (manager == null) return defaultValue;
        SBConfigLogic root = manager.getRaw(configName);
        return root != null ? root.getLong(path, defaultValue) : defaultValue;
    }

    public static boolean getBoolean(String configName, String path, boolean defaultValue) {
        var manager = getInstance();
        if (manager == null) return defaultValue;
        SBConfigLogic root = manager.getRaw(configName);
        return root != null ? root.getBoolean(path, defaultValue) : defaultValue;
    }

    public static String getString(String configName, String path, String defaultValue) {
        var manager = getInstance();
        if (manager == null) return defaultValue;
        SBConfigLogic root = manager.getRaw(configName);
        return root != null ? root.getString(path, defaultValue) : defaultValue;
    }
}
