/**
 * ===============================================================
 *  SBEngine - SBByteArrayTypeData
 * ===============================================================
 *  Layer: Component (Data) — SBType
 *
 *  Purpose
 *  -------
 *  • Pure data-only container for a {@code byte[]} array.
 *  • Represents binary or raw data within the SBType family.
 *
 *  Responsibilities
 *  ----------------
 *  • Stores an array of bytes without additional behavior.
 *  • Provides constructors:
 *      - {@link #SBByteArrayTypeData(byte[])} → initialize with existing array
 *      - {@link #SBByteArrayTypeData()}       → default, uninitialized
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  byte[] data = {1, 2, 3, 4};
 *  SBByteArrayTypeData bytes = new SBByteArrayTypeData(data);
 *
 *  // direct field access
 *  for (byte b : bytes.value) {
 *      System.out.println(b);
 *  }
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • This is a pure *data* class: no logic, no validation, no immutability.
 *  • Higher-level behavior (e.g., serialization, caching, method resolution)
 *    belongs in {@code SBByteArrayTypeLogic}.
 *  • Since {@code value} is public, callers may mutate the underlying array directly.
 *    For stricter encapsulation, make it private with getters/setters.
 *
 *  Part of
 *  -------
 *  • SBType data family (e.g., SBBooleanTypeData, SBAngleTypeData).
 *  • Used wherever raw binary payloads must be represented in SBEngine.
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

/**
 * Pure data-only container for a byte array.
 */
public class SBByteArrayTypeData {
    public byte[] value;

    public SBByteArrayTypeData(byte[] value) {
        this.value = value;
    }

    public SBByteArrayTypeData() {
    }
}
