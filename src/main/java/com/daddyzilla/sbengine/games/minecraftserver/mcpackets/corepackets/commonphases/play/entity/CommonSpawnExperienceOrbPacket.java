package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.entity;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

public class CommonSpawnExperienceOrbPacket implements JavaPacket {

    private int entityId;
    private double x;
    private double y;
    private double z;
    private int count;

    public CommonSpawnExperienceOrbPacket() {}

    public int getEntityId() {
        return entityId;
    }

    public void setEntityId(int entityId) {
        this.entityId = entityId;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getZ() {
        return z;
    }

    public void setZ(double z) {
        this.z = z;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }
}
