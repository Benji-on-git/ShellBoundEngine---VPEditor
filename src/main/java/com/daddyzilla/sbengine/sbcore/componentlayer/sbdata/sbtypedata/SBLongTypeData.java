/**
 * ===============================================================
 *  SBEngine - SBLongTypeData
 * ===============================================================
 *  Layer: Component (Data) — SBType
 *
 *  Purpose
 *  -------
 *  • Pure data-only container for a {@code long} value.
 *  • Holds raw structured data without logic or behavior.
 *
 *  Responsibilities
 *  ----------------
 *  • Store a primitive long as state.
 *  • Provide both parameterized and no-arg constructors.
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  SBLongTypeData data = new SBLongTypeData(123L);
 *  long value = data.value;  // direct access to raw value
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • This is a data-only class: no getters, setters, or logic.
 *  • Logic (serialization, caching, dynamic methods) belongs in
 *    the corresponding logic-layer class (e.g. SBLongTypeLogic).
 * ===============================================================
 */

package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

/**
 * Pure data-only container for a long value.
 */
public class SBLongTypeData {
    public long value;

    public SBLongTypeData(long value) {
        this.value = value;
    }

    public SBLongTypeData() {
    }
}
