package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javamovementpackets;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Represents the Entity Head Rotation packet (ID 0x29).
 * Updates the yaw of an entity's head without rotating the body.
 */
public class JavaEntityHeadRotationPacket implements JavaPacket {

    private int entityId;
    private byte headYaw;

    public JavaEntityHeadRotationPacket() {}

    public JavaEntityHeadRotationPacket(int entityId, byte headYaw) {
        this.entityId = entityId;
        this.headYaw = headYaw;
    }

    public int getEntityId() {
        return entityId;
    }

    public byte getHeadYaw() {
        return headYaw;
    }

    public void setEntityId(int entityId) {
        this.entityId = entityId;
    }

    public void setHeadYaw(byte headYaw) {
        this.headYaw = headYaw;
    }
}
