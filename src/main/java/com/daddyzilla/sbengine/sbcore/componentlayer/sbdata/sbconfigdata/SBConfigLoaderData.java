/**
 * ============================================================
 *  SBEngine - SBConfigLoaderData
 * ------------------------------------------------------------
 *  Layer: Component (Data)
 *
 *  Purpose:
 *   • Encapsulates the raw inputs required to load a configuration.
 *   • Provides both a {@link File} handle and an optional
 *     {@link InputStream} for default/fallback content.
 *
 *  Responsibilities:
 *   • Store a reference to the target config file on disk.
 *   • Optionally carry a bundled default stream (e.g., from resources)
 *     to initialize configs when the file is missing.
 *
 *  Key Characteristics:
 *   • Immutable (all fields are final, no setters).
 *   • Data-only — contains no logic for parsing or saving.
 *   • Consumed by {@code SBConfigLogic} and related loaders.
 *
 *  Typical Lifecycle:
 *   1. Created during initialization of a config request.
 *   2. Passed to logic classes that attempt to load from disk.
 *   3. If the file is absent, {@link #getDefaultStream()} may be used
 *      to populate default config contents.
 *
 *  Usage Example:
 *  <pre>{@code
 *  File file = new File("configs/myplugin.json");
 *  InputStream defaults = getClass().getResourceAsStream("/defaults.json");
 *  SBConfigLoaderData loaderData = new SBConfigLoaderData(file, defaults);
 *  SBConfigLogic logic = new SBConfigLogic(loaderData);
 *  }</pre>
 *
 *  Notes:
 *   • If {@link #defaultStream} is null, no fallback defaults exist.
 *   • Typically paired with SBConfigData for the actual parsed content.
 * ============================================================
 */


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
