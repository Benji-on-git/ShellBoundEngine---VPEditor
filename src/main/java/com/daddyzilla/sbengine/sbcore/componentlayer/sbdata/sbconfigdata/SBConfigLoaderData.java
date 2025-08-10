package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbconfigdata;

import java.io.File;
import java.io.InputStream;

/**
 * Data-only class holding info for config loading (file, default stream).
 */
public class SBConfigLoaderData {
    private final File file;
    private final InputStream defaultStream;

    public SBConfigLoaderData(File file, InputStream defaultStream) {
        this.file = file;
        this.defaultStream = defaultStream;
    }

    public File getFile() {
        return file;
    }

    public InputStream getDefaultStream() {
        return defaultStream;
    }
}
