/**
 * ===============================================================
 *  SBEngine - SBByteTypeData
 * ===============================================================
 *  Layer: Component (Data) — SBType
 *
 *  Purpose
 *  -------
 *  • Pure data-only container for a single {@code byte} value.
 *  • Represents small integral values in the SBType family.
 *
 *  Responsibilities
 *  ----------------
 *  • Stores a primitive {@code byte}.
 *  • Provides constructors:
 *      - {@link #SBByteTypeData(byte)} → initialize with a value
 *      - {@link #SBByteTypeData()}    → default (zero-initialized)
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  SBByteTypeData b = new SBByteTypeData((byte) 42);
 *  System.out.println(b.value); // prints 42
 *
 *  // direct mutation
 *  b.value = (byte) 100;
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • This is a *data-only* container: no logic, no validation.
 *  • Higher-level behavior (serialization, caching, dynamic invocation)
 *    belongs in {@code SBByteTypeLogic}.
 *  • Since {@code value} is public, callers may modify it directly.
 *    For stricter encapsulation, consider private + getter/setter.
 *
 *  Part of
 *  -------
 *  • SBType data family (e.g., SBBooleanTypeData, SBByteArrayTypeData).
 *  • Used where raw byte values must be represented in SBEngine.
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

/**
 * Pure data-only container for a byte value.
 */
public class SBByteTypeData {
    public byte value;

    public SBByteTypeData(byte value) {
        this.value = value;
    }

    public SBByteTypeData() {
    }
}
