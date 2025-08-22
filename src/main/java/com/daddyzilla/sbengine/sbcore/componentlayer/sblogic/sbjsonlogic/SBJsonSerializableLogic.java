/**
 * ===============================================================
 *  SBEngine - SBJsonSerializableLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBJson
 *
 *  Purpose
 *  -------
 *  Marker/contract interface for logic classes that can serialize
 *  themselves into JSON format (structured or raw string).
 *
 *  Responsibilities
 *  ----------------
 *  • Define a standard contract for JSON serialization
 *  • Provide optional structured output via `toJson()`
 *  • Provide raw JSON string output via `toJsonString()`
 *  • Allow consistent serialization across all SBJson logic types
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic;


/**
 * Interface for logic classes that can serialize themselves to JSON.
 */
public interface SBJsonSerializableLogic {

    /**
     * Returns the JSON element representation (structured).
     * Override this in classes that support structured output.
     */
    default SBJsonElementLogic toJson() {
        throw new UnsupportedOperationException("toJson() not implemented");
    }

    /**
     * Returns a raw JSON string representation.
     */
    String toJsonString();
}
