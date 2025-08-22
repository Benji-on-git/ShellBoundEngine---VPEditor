package com.daddyzilla.sbengine.sbcore.branding;

import java.util.Locale;

public final class Branding {
    private Branding() {}

    // ===== Product Names =====
    public static final String ENGINE_NAME = "ShellBound Engine";
    public static final String MODULE_NAME = "Evolve Lab";      // viewport/editor module
    public static final String POWERED_BY = "powered by " + ENGINE_NAME;
    public static final String FULL_TITLE = MODULE_NAME + " — " + POWERED_BY;

    // ===== Project File Format =====
    public static final String PROJECT_EXT = ".sbc";
    public static final String PROJECT_NAME = "ShellBound Project";
    public static final String FILE_DIALOG_DESC = PROJECT_NAME + " (" + "*" + PROJECT_EXT + ")";

    // ===== On-disk Header (for serializers) =====
    // Magic: 'S','B','C', 0x00  — then 2 bytes major, 2 bytes minor (little-endian or your choice)
    public static final byte[] MAGIC = new byte[]{ 'S','B','C', 0x00 };
    public static final int VERSION_MAJOR = 1;
    public static final int VERSION_MINOR = 0;

    // ===== Utility helpers =====
    /** Ensure filename ends with .sbc (case-insensitive). */
    public static String ensureProjectExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) return PROJECT_EXT;
        final String lower = fileName.toLowerCase(Locale.ROOT);
        return lower.endsWith(PROJECT_EXT) ? fileName : (fileName + PROJECT_EXT);
    }

    /** Quick check for .sbc */
    public static boolean hasProjectExtension(String fileName) {
        if (fileName == null) return false;
        return fileName.toLowerCase(Locale.ROOT).endsWith(PROJECT_EXT);
    }
}
