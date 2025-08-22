/**
 * ===============================================================
 *  SBEngine - SBShortTypeData
 * ===============================================================
 *  Layer: Component (Data) — SBType
 *
 *  Purpose
 *  -------
 *  • Pure data-only container for a short value.
 *
 *  Responsibilities
 *  ----------------
 *  • Store a primitive short.
 *  • Provide simple construction for serialization or logic use.
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  SBShortTypeData data = new SBShortTypeData((short) 5);
 *  short v = data.value;
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • This is a raw data holder with no logic.
 *  • All behavior is delegated to higher-level logic wrappers.
 * ===============================================================
 */

package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

/**
 * Pure data-only container for a short value.
 */
public class SBShortTypeData {
    public short value;

    public SBShortTypeData(short value) {
        this.value = value;
    }

    public SBShortTypeData() {
    }
}
