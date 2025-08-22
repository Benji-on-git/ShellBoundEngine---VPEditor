/**
 * ===============================================================
 *  SBEngine - SBFloatTypeData
 * ===============================================================
 *  Layer: Component (Data) — SBType
 *
 *  Purpose
 *  -------
 *  • Pure data-only container for a {@code float} value.
 *  • Provides minimal state representation with no logic attached.
 *
 *  Responsibilities
 *  ----------------
 *  • Store a single primitive {@code float} value.
 *  • Expose basic constructors for initialization:
 *      - Default constructor (value uninitialized, default 0.0f).
 *      - Parameterized constructor (set explicit value).
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  SBFloatTypeData data = new SBFloatTypeData(1.5f);
 *  float val = data.value;   // Direct access to stored value
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • Data-only: no getters/setters, logic lives in
 *    corresponding logic-layer class (e.g. SBFloatTypeLogic).
 *  • Designed for lightweight storage and serialization within
 *    SBEngine type system.
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

/**
 * Pure data-only container for a float value.
 */
public class SBFloatTypeData {
    public float value;

    public SBFloatTypeData(float value) {
        this.value = value;
    }

    public SBFloatTypeData() {
    }
}
