/**
 * ===============================================================
 *  SBEngine - SBVectorTypeData
 * ===============================================================
 *  Layer: Component (Data) — SBType
 *
 *  Purpose
 *  -------
 *  • Pure data-only container for a 3D vector (x, y, z).
 *
 *  Responsibilities
 *  ----------------
 *  • Hold immutable double-precision coordinates.
 *  • Provide getters for each component.
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  SBVectorTypeData vec = new SBVectorTypeData(1.0, 2.0, 3.0);
 *  double x = vec.getX();
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • Immutable: all fields are final and set via constructor.
 *  • Intended for mathematical operations in logic/util layers.
 * ===============================================================
 */

package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

public class SBVectorTypeData {
    private final double x;
    private final double y;
    private final double z;

    public SBVectorTypeData(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }
}
