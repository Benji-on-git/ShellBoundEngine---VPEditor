/**
 * ===============================================================
 *  SBEngine - SBVarIntTypeData
 * ===============================================================
 *  Layer: Component (Data) — SBType
 *
 *  Purpose
 *  -------
 *  • Pure data-only container for a VarInt value (variable-length encoded int).
 *
 *  Responsibilities
 *  ----------------
 *  • Store an integer intended for VarInt serialization.
 *  • Provide constructors, getter, and setter for the raw value.
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  SBVarIntTypeData varInt = new SBVarIntTypeData(12345);
 *  int value = varInt.getValue();
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • This is strictly a data holder with no encoding/decoding logic.
 *  • Encoding/decoding of VarInt should be implemented in logic/util layers.
 * ===============================================================
 */

package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

public class SBVarIntTypeData {

    private int value;

    public SBVarIntTypeData() {
    }

    public SBVarIntTypeData(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }
}
