/**
 * ============================================================
 *  SBEngine – NamingUtils
 * ============================================================
 *  Layer: Helpers / CoreUtils
 *
 *  Purpose
 *  -------
 *  Provides safe name-cleaning helpers for layers, objects,
 *  and user-facing identifiers. Ensures null or blank names
 *  always fall back to a valid default.
 *
 *  Features
 *  --------
 *  • {@link #cleanName(String, String)}  
 *    - Trims leading/trailing whitespace.  
 *    - If {@code name} is {@code null} → returns {@code fallback}.  
 *    - If {@code name} is empty after trimming → returns {@code fallback}.  
 *    - Otherwise → returns the cleaned string.  
 *
 *  Usage
 *  -----
 *    String safe = NamingUtils.cleanName(userInput, "Untitled");
 *
 *  Rationale
 *  ---------
 *  Keeps layer, canvas, and project naming consistent and
 *  prevents null/empty values from leaking into the UI or
 *  serialization. Simple but widely used throughout SBCore.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.helpers.coreutils;

public final class NamingUtils {
    private NamingUtils(){}

    public static String cleanName(String name,String fallback){
        if (name==null) return fallback;
        String t=name.trim();
        return t.isEmpty()? fallback : t;
    }
}
