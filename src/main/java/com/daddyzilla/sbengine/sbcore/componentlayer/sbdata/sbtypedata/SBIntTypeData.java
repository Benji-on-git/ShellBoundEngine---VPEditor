/**
 * ===============================================================
 *  SBEngine - SBIntTypeData
 * ===============================================================
 *  Layer: Component (Data) — SBType
 *
 *  Purpose
 *  -------
 *  • Pure data-only container for a single {@code int} value.
 *  • Holds structured data without logic, overrides, or behavior.
 *
 *  Responsibilities
 *  ----------------
 *  • Store a primitive integer as raw state.
 *  • Expose constructors for initialization:
 *      - Default constructor (value defaults to 0).
 *      - Parameterized constructor (wrap an existing {@code int}).
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  SBIntTypeData data = new SBIntTypeData(42);
 *  int v = data.value;  // direct access to raw value
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • Data-only: no getters/setters, logic is implemented in the
 *    corresponding logic-layer class (e.g. SBIntTypeLogic).
 *  • Designed for use in type caching, serialization, and dynamic
 *    method resolution within SBEngine.
 * ===============================================================
 */

package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

/**
 * Pure data container for a wrapped integer.
 * No logic, no overrides — just raw structured data.
 */
public class SBIntTypeData {
    public int value;

    public SBIntTypeData(int value) {
        this.value = value;
    }

    // Optional: you can also provide a no-arg constructor if needed for reflection
    public SBIntTypeData() {
    }
}
