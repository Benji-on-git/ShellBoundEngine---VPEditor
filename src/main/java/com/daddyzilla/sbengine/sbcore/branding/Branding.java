/**
 * ============================================================
 *  SBEngine – Branding
 * ============================================================
 *  Layer: Branding / Constants
 *
 *  Purpose
 *  -------
 *  Centralizes product identity, naming conventions, file
 *  extensions, and on-disk serialization headers for SBEngine
 *  and its modules. Ensures all modules, dialogs, and serializers
 *  present a consistent brand surface to end users.
 *
 *  What it defines
 *  ---------------
 *  • Product Names
 *      - {@code ENGINE_NAME}  → "ShellBound Engine"
 *      - {@code MODULE_NAME}  → "Evolve Lab" (viewport/editor module)
 *      - {@code POWERED_BY}   → "powered by ShellBound Engine"
 *      - {@code FULL_TITLE}   → "Evolve Lab — powered by ShellBound Engine"
 *
 *  • Project File Format
 *      - {@code PROJECT_EXT}      → ".sbc"
 *      - {@code PROJECT_NAME}     → "ShellBound Project"
 *      - {@code FILE_DIALOG_DESC} → ShellBound Project (*.sbc)
 *
 *  • On-disk Header
 *      - {@code MAGIC}           → {'S','B','C', 0x00}
 *      - {@code VERSION_MAJOR}   → 1
 *      - {@code VERSION_MINOR}   → 0
 *      Used as a magic + version preamble for serialized .sbc files.
 *
 *  Utility helpers
 *  ---------------
 *  • {@link #ensureProjectExtension(String)}  
 *    Ensures filenames end with the {@code .sbc} extension.
 *
 *  • {@link #hasProjectExtension(String)}  
 *    Quick boolean check for {@code .sbc} suffix.
 *
 *  When to use
 *  -----------
 *  Use this class wherever product names, titles, project
 *  extensions, or file headers are required. Keeps all branding
 *  strings consistent across UI, serialization, and module code.
 *
 *  Rationale
 *  ---------
 *  Provides a single authoritative source of truth for branding
 *  and file format identifiers. Prevents duplication and drift
 *  between modules, simplifies versioning, and makes it easier
 *  to evolve product identity in the future.
 * ============================================================
 */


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
