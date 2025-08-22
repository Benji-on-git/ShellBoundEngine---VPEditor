/**
 * ===============================================================
 *  SBEngine - SBStringTypeData
 * ===============================================================
 *  Layer: Component (Data) — SBType
 *
 *  Purpose
 *  -------
 *  • Pure data-only container for a string value.
 *
 *  Responsibilities
 *  ----------------
 *  • Store a raw String value.
 *  • Provide simple construction for serialization or logic use.
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  SBStringTypeData data = new SBStringTypeData("Hello SBEngine");
 *  String s = data.value;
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
 * Pure data-only container for a string value.
 */
public class SBStringTypeData {
    public String value;

    public SBStringTypeData(String value) {
        this.value = value;
    }

    public SBStringTypeData() {
    }
}
