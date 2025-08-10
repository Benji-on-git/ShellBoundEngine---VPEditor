package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.action;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Core packet representing an action on a block (e.g., start/stop digging).
 * 
 * actionId = type of action (e.g., start break = 0, cancel = 1, finish = 2, etc.)
 * face = side of the block (0 = down, 1 = up, 2 = north, 3 = south, 4 = west, 5 = east)
 * position = block coordinates
 */
public class PlayerActionOnBlockPacket implements JavaPacket {

    private int actionId;
    private int face;
    private int x;
    private int y;
    private int z;

    public PlayerActionOnBlockPacket() {}

    public PlayerActionOnBlockPacket(int actionId, int face, int x, int y, int z) {
        this.actionId = actionId;
        this.face = face;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public int getActionId() {
        return actionId;
    }

    public void setActionId(int actionId) {
        this.actionId = actionId;
    }

    public int getFace() {
        return face;
    }

    public void setFace(int face) {
        this.face = face;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getZ() {
        return z;
    }

    public void setZ(int z) {
        this.z = z;
    }
}
