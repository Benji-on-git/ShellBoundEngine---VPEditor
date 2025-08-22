/**
 * ===============================================================
 *  SBEngine - SBBlockPosTypeData
 * ===============================================================
 *  Layer: Component (Data) — SBType
 *
 *  Purpose
 *  -------
 *  • Immutable data container representing a block position in 3D space.
 *  • Encapsulates integer-based coordinates: {@code x}, {@code y}, {@code z}.
 *  • Forms part of the {@code SBType} data family, used for math/geometry and
 *    world position storage.
 *
 *  Responsibilities
 *  ----------------
 *  • Stores raw integer coordinates.
 *  • Provides simple accessors:
 *      - {@link #getX()}
 *      - {@link #getY()}
 *      - {@link #getZ()}
 *  • Read-only; no setters (immutability ensures reliability and
 *    thread-safety).
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  SBBlockPosTypeData pos = new SBBlockPosTypeData(10, 64, -5);
 *  int x = pos.getX(); // 10
 *  int y = pos.getY(); // 64
 *  int z = pos.getZ(); // -5
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • Intended for grid/block coordinate systems in world logic.
 *  • Logic operations (offsetting, distance calculation, serialization) are
 *    implemented in a corresponding Logic class (e.g., SBBlockPosTypeLogic).
 *  • This class should remain free of serialization or calculation logic.
 *
 *  Part of
 *  -------
 *  • SBType data family (e.g., SBVectorTypeData, SBAngleTypeData).
 *  • Used in world management, chunk systems, and spatial math operations.
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

public class SBBlockPosTypeData {
    private final int x;
    private final int y;
    private final int z;

    public SBBlockPosTypeData(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getZ() {
        return z;
    }
}
