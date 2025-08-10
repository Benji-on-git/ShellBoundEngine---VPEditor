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
