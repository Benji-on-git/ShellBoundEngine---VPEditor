/**
 * ============================================================
 *  SBEngine - SBConfigData
 * ------------------------------------------------------------
 *  Layer: Component (Data)
 *
 *  Purpose:
 *   • Represents the raw data backing a single SBConfig instance.
 *   • Stores both the source {@link File} and the parsed
 *     {@link SBJsonObjectData} tree for configuration content.
 *
 *  Responsibilities:
 *   • Hold the reference to the on-disk config file (may be null).
 *   • Contain the root JSON object that represents the config data.
 *   • Provide basic getters/setters for persistence and caching layers.
 *
 *  Key Characteristics:
 *   • Pure data holder — contains no business logic.
 *   • Designed to be wrapped by {@code SBConfigLogic} for operations.
 *   • Serializable/deserializable through JSON cache systems.
 *
 *  Typical Lifecycle:
 *   1. Constructed during cache load or factory creation.
 *   2. Populated with a {@link File} reference and root JSON data.
 *   3. Wrapped by SBConfigLogic for plugin-facing access and mutation.
 *   4. Optionally persisted back to disk via caching layer.
 *
 *  Usage Example:
 *  <pre>{@code
 *  File file = new File("configs/myplugin.json");
 *  SBConfigData data = new SBConfigData(file);
 *  data.setRootData(parsedJson);
 *  cache.store("myplugin", data);
 *  }</pre>
 *
 *  Notes:
 *   • A no-arg constructor is provided for cache loading/deserialization.
 *   • If {@link #file} is null, the config may be in-memory only.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbconfigdata;

import java.io.File;

import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData;

/**
 * Data class holding file reference and raw JSON object data.
 */
public class SBConfigData {

    private File file;
    private SBJsonObjectData rootData;

    // No-arg constructor for cache/loading purposes
    public SBConfigData() {
        this.file = null;
        this.rootData = new SBJsonObjectData();
    }

    public SBConfigData(File file) {
        this.file = file;
        this.rootData = new SBJsonObjectData();
    }

    public File getFile() {
        return file;
    }

    public void setFile(File file) {
        this.file = file;
    }

    public SBJsonObjectData getRootData() {
        return rootData;
    }

    public void setRootData(SBJsonObjectData rootData) {
        this.rootData = rootData;
    }
}
