/**
 * ===============================================================
 *  SBEngine - SBUUIDTypeData
 * ===============================================================
 *  Layer: Component (Data) — SBType
 *
 *  Purpose
 *  -------
 *  • Pure data-only container for a UUID value.
 *
 *  Responsibilities
 *  ----------------
 *  • Store a raw {@link java.util.UUID}.
 *  • Provide simple constructors for serialization or logic use.
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  SBUUIDTypeData idData = new SBUUIDTypeData(UUID.randomUUID());
 *  UUID id = idData.value;
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • This is a raw data holder with no logic.
 *  • All behavior and interpretation of UUIDs
 *    should be handled in higher-level logic wrappers.
 * ===============================================================
 */

package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

import java.util.UUID;

/**
 * Pure data-only container for a UUID.
 */
public class SBUUIDTypeData {
    public UUID value;

    public SBUUIDTypeData(UUID value) {
        this.value = value;
    }

    public SBUUIDTypeData() {
    }
}
