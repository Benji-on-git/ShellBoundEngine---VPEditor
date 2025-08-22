
/**
 * ===============================================================
 *  SBEngine - SBDoubleTypeData
 * ===============================================================
 *  Layer: Component (Data) — SBType
 *
 *  Purpose
 *  -------
 *  • Pure data-only container for a {@code double} value.
 *  • Provides minimal state representation with no logic attached.
 *
 *  Responsibilities
 *  ----------------
 *  • Store a single primitive {@code double} value.
 *  • Expose basic constructors for initialization:
 *      - Default constructor (value uninitialized, default 0.0d).
 *      - Parameterized constructor (set explicit value).
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  SBDoubleTypeData data = new SBDoubleTypeData(3.14159d);
 *  double val = data.value;   // Direct access to stored value
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • Data-only: no getters/setters, logic lives in
 *    corresponding logic-layer class (e.g. SBDoubleTypeLogic).
 *  • Designed for lightweight storage and serialization within
 *    SBEngine type system.
 * ===============================================================
 */

package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;


public class SBDoubleTypeData {
    public double value;

    public SBDoubleTypeData(double value) {
        this.value = value;
    }

    public SBDoubleTypeData() {
    }
}
