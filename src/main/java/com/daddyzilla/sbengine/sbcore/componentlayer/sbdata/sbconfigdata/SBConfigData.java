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
