/**
 * ===============================================================
 *  SBEngine - SBAngleTypeData
 * ===============================================================
 *  Layer: Component (Data) — SBType
 *
 *  Purpose
 *  -------
 *  • Immutable data container representing an angle in 3D space.
 *  • Encapsulates yaw (horizontal rotation) and pitch (vertical rotation).
 *  • Forms part of the {@code SBType} data family, used for math/geometry types.
 *
 *  Responsibilities
 *  ----------------
 *  • Stores raw yaw and pitch values as {@code float}.
 *  • Provides simple accessors:
 *      - {@link #getYaw()}
 *      - {@link #getPitch()}
 *  • Read-only; no setters (immutability ensures thread-safety and reliability).
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  SBAngleTypeData angle = new SBAngleTypeData(90.0f, 45.0f);
 *  float yaw = angle.getYaw();     // 90.0f
 *  float pitch = angle.getPitch(); // 45.0f
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • Intended for orientation storage (e.g., entity facing, camera angles).
 *  • Logic operations (e.g., normalization, conversion to radians, quaternion
 *    math) are implemented in a corresponding Logic class
 *    (e.g., SBAngleTypeLogic).
 *  • This class should remain free of serialization or calculation logic.
 *
 *  Part of
 *  -------
 *  • SBType data family (e.g., SBVectorTypeData, SBBlockPosTypeData).
 *  • Used in math libraries, world coordinate systems, and game entity state.
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

public class SBAngleTypeData {
    private final float yaw;
    private final float pitch;

    public SBAngleTypeData(float yaw, float pitch) {
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public float getYaw() {
        return yaw;
    }

    public float getPitch() {
        return pitch;
    }
}
