package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javamovementpackets;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Represents the clientbound Entity Look packet (ID 0x27).
 * Updates an entity’s yaw and pitch without changing its position.
 */
public class JavaEntityLookPacket implements JavaPacket {

    private int entityId;
    private byte yaw;
    private byte pitch;
    private boolean onGround;

    public JavaEntityLookPacket() {
    }

    public JavaEntityLookPacket(int entityId, byte yaw, byte pitch, boolean onGround) {
        this.entityId = entityId;
        this.yaw = yaw;
        this.pitch = pitch;
        this.onGround = onGround;
    }

    public void read(DataInputStream in) throws IOException {
        this.entityId = VarIntUtils.readVarInt(in);
        this.yaw = in.readByte();
        this.pitch = in.readByte();
        this.onGround = in.readBoolean();
    }

    public void write(DataOutputStream out) throws IOException {
        VarIntUtils.writeVarInt(out, entityId);
        out.writeByte(yaw);
        out.writeByte(pitch);
        out.writeBoolean(onGround);
    }

    public int getEntityId() {
        return entityId;
    }

    public byte getYaw() {
        return yaw;
    }

    public byte getPitch() {
        return pitch;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public void setEntityId(int entityId) {
        this.entityId = entityId;
    }

    public void setYaw(byte yaw) {
        this.yaw = yaw;
    }

    public void setPitch(byte pitch) {
        this.pitch = pitch;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }
}
