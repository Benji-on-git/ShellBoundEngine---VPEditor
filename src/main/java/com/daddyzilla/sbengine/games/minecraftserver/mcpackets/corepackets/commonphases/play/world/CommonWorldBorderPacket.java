package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

public class CommonWorldBorderPacket implements JavaPacket {

    private int action; // The type of world border action (initialize, set size, set center, etc.)
    private double centerX;
    private double centerZ;
    private double oldSize;
    private double newSize;
    private long lerpTime; // time in milliseconds to interpolate between oldSize and newSize
    private int warningTime; // seconds until warning triggers
    private int warningBlocks; // blocks until warning triggers

    public CommonWorldBorderPacket() {}

    // Getters and setters

    public int getAction() {
        return action;
    }

    public void setAction(int action) {
        this.action = action;
    }

    public double getCenterX() {
        return centerX;
    }

    public void setCenterX(double centerX) {
        this.centerX = centerX;
    }

    public double getCenterZ() {
        return centerZ;
    }

    public void setCenterZ(double centerZ) {
        this.centerZ = centerZ;
    }

    public double getOldSize() {
        return oldSize;
    }

    public void setOldSize(double oldSize) {
        this.oldSize = oldSize;
    }

    public double getNewSize() {
        return newSize;
    }

    public void setNewSize(double newSize) {
        this.newSize = newSize;
    }

    public long getLerpTime() {
        return lerpTime;
    }

    public void setLerpTime(long lerpTime) {
        this.lerpTime = lerpTime;
    }

    public int getWarningTime() {
        return warningTime;
    }

    public void setWarningTime(int warningTime) {
        this.warningTime = warningTime;
    }

    public int getWarningBlocks() {
        return warningBlocks;
    }

    public void setWarningBlocks(int warningBlocks) {
        this.warningBlocks = warningBlocks;
    }
}
