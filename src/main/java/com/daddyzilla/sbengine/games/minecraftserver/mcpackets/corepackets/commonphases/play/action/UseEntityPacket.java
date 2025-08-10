package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.action;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Core data-only packet representing player use on an entity.
 * actionType can be interact, attack, interact at position, etc.
 */
public class UseEntityPacket implements JavaPacket {

    private int entityId;
    private int actionType;  // e.g., 0=interact,1=attack,2=interact_at
    private float targetX;
    private float targetY;
    private float targetZ;
    private boolean sneaking;

    public UseEntityPacket() {}

    public UseEntityPacket(int entityId, int actionType, float targetX, float targetY, float targetZ, boolean sneaking) {
        this.entityId = entityId;
        this.actionType = actionType;
        this.targetX = targetX;
        this.targetY = targetY;
        this.targetZ = targetZ;
        this.sneaking = sneaking;
    }

    public int getEntityId() {
        return entityId;
    }

    public void setEntityId(int entityId) {
        this.entityId = entityId;
    }

    public int getActionType() {
        return actionType;
    }

    public void setActionType(int actionType) {
        this.actionType = actionType;
    }

    public float getTargetX() {
        return targetX;
    }

    public void setTargetX(float targetX) {
        this.targetX = targetX;
    }

    public float getTargetY() {
        return targetY;
    }

    public void setTargetY(float targetY) {
        this.targetY = targetY;
    }

    public float getTargetZ() {
        return targetZ;
    }

    public void setTargetZ(float targetZ) {
        this.targetZ = targetZ;
    }

    public boolean isSneaking() {
        return sneaking;
    }

    public void setSneaking(boolean sneaking) {
        this.sneaking = sneaking;
    }
}
