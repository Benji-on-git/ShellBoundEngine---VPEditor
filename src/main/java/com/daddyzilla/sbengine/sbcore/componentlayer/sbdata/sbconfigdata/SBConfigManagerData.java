/**
 * ============================================================
 *  SBEngine - SBConfigManagerData
 * ------------------------------------------------------------
 *  Layer: Component (Data)
 *
 *  Purpose:
 *   • Acts as the root container for all loaded configuration data.
 *   • Maintains a base folder for config files and a registry map
 *     of {@link SBConfigData} instances by key.
 *
 *  Responsibilities:
 *   • Store the base folder on disk where configs are read/written.
 *   • Ensure the base folder exists on initialization (auto-create).
 *   • Provide a mutable {@link Map} linking config names to their
 *     associated {@link SBConfigData} objects.
 *
 *  Key Characteristics:
 *   • Data-only — no parsing, saving, or I/O logic.
 *   • Centralized "hub" for configuration storage.
 *   • Typically paired with {@code SBConfigManagerLogic} to perform
 *     higher-level operations (load, save, reload).
 *
 *  Typical Lifecycle:
 *   1. Created once at system or plugin startup with a chosen base folder.
 *   2. Logic layer populates {@link #configMap} with entries as configs
 *      are loaded or created.
 *   3. Acts as the canonical in-memory store for all configs while running.
 *
 *  Usage Example:
 *  <pre>{@code
 *  File configs = new File("configs/");
 *  SBConfigManagerData managerData = new SBConfigManagerData(configs);
 *  SBConfigManagerLogic managerLogic = new SBConfigManagerLogic(managerData);
 *
 *  // Later:
 *  SBConfigData playerConfig = managerLogic.load("players.json");
 *  managerData.getConfigMap().put("players", playerConfig);
 *  }</pre>
 *
 *  Notes:
 *   • {@link #configMap} keys are arbitrary (often filenames without extension).
 *   • Only guarantees data holding; actual serialization/deserialization
 *     is handled by the logic layer.
 * ============================================================
 */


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
