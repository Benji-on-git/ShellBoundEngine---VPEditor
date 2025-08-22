/**
 * ===============================================================
 *  SBEngine - SBLongArrayTypeData
 * ===============================================================
 *  Layer: Component (Data) — SBType
 *
 *  Purpose
 *  -------
 *  • Pure data-only container for a {@code long[]} array.
 *  • Holds raw structured data without logic or behavior.
 *
 *  Responsibilities
 *  ----------------
 *  • Store a primitive long array as state.
 *  • Expose constructors for initialization:
 *      - Default constructor (null value).
 *      - Parameterized constructor (wrap an existing array).
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  SBLongArrayTypeData data = new SBLongArrayTypeData(new long[]{1L, 2L, 3L});
 *  long[] arr = data.value;  // direct access to raw value
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • Data-only: no getters/setters, logic is implemented in the
 *    corresponding logic-layer class (e.g. SBLongArrayTypeLogic).
 *  • Designed for use in type caching, serialization, and dynamic
 *    method resolution within SBEngine.
 * ===============================================================
 */

package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

/**
 * Pure data-only container for a long array.
 */
public class SBLongArray {
    public long[] value;

    public SBLongArray(long[] value) {
        this.value = value;
    }

    public SBLongArray() {
    }
}
