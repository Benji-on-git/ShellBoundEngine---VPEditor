/**
 * ===============================================================
 *  SBEngine - SBBooleanTypeData
 * ===============================================================
 *  Layer: Component (Data) — SBType
 *
 *  Purpose
 *  -------
 *  • Mutable data container representing a boolean value.
 *  • Encapsulates a simple {@code true} / {@code false} state.
 *  • Part of the SBType data family used for strongly typed values.
 *
 *  Responsibilities
 *  ----------------
 *  • Stores a single {@code boolean} primitive.
 *  • Provides getter and setter methods:
 *      - {@link #get()}   → returns current value
 *      - {@link #set(boolean)} → updates the stored value
 *  • Allows construction via:
 *      - Default constructor (defaults to {@code false})
 *      - Parameterized constructor for initialization
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  SBBooleanTypeData flag = new SBBooleanTypeData(true);
 *  boolean v = flag.get();  // true
 *  flag.set(false);         // now false
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • Unlike other SBTypeData classes, this class is mutable.
 *  • For immutability, remove {@link #set(boolean)} and enforce final.
 *  • Higher-level logic (e.g., JSON serialization, method resolution) belongs
 *    in {@code SBBooleanTypeLogic}.
 *
 *  Part of
 *  -------
 *  • SBType data family (e.g., SBBlockPosTypeData, SBAngleTypeData).
 *  • Used wherever boolean states must be preserved in SBEngine.
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

public class SBBooleanTypeData {
    public boolean value;

    public SBBooleanTypeData() {}

    public SBBooleanTypeData(boolean value) {
        this.value = value;
    }

    public boolean get() {
        return value;
    }

    public void set(boolean value) {
        this.value = value;
    }
}
