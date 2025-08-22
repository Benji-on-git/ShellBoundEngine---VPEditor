/**
 * ===============================================================
 *  SBEngine - SBIntArrayTypeData
 * ===============================================================
 *  Layer: Component (Data) — SBType
 *
 *  Purpose
 *  -------
 *  • Pure data-only container for an {@code int[]} array.
 *  • Provides minimal state representation with no logic attached.
 *
 *  Responsibilities
 *  ----------------
 *  • Store an integer array as raw data.
 *  • Expose constructors for initialization:
 *      - Default constructor (value uninitialized, defaults to null).
 *      - Parameterized constructor (wrap an existing {@code int[]}).
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  SBIntArrayTypeData data = new SBIntArrayTypeData(new int[]{1, 2, 3});
 *  int[] arr = data.value;   // Direct access to stored array
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • Data-only: no getters/setters, logic lives in
 *    corresponding logic-layer class (e.g. SBIntArrayTypeLogic).
 *  • Designed for lightweight storage, caching, and serialization
 *    within SBEngine type system.
 * ===============================================================
 */

package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

/**
 * Pure data-only container for an int array.
 */
public class SBIntArrayTypeData {
    public int[] value;

    public SBIntArrayTypeData(int[] value) {
        this.value = value;
    }

    public SBIntArrayTypeData() {
    }
}
