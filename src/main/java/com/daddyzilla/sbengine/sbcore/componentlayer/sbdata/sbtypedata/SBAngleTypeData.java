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
