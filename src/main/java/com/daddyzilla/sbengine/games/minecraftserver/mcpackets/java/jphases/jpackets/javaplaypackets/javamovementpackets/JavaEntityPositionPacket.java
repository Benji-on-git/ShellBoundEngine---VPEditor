package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javamovementpackets;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Represents the clientbound Entity Position packet (ID 0x26).
 * Sent by server to update an entity's relative position.
 */
public class JavaEntityPositionPacket implements JavaPacket {

    private int entityId;
    private short deltaX;
    private short deltaY;
    private short deltaZ;
    private boolean onGround;

    public JavaEntityPositionPacket() {
    }

    public JavaEntityPositionPacket(int entityId, short deltaX, short deltaY, short deltaZ, boolean onGround) {
        this.entityId = entityId;
        this.deltaX = deltaX;
        this.deltaY = deltaY;
        this.deltaZ = deltaZ;
        this.onGround = onGround;
    }

    public void read(DataInputStream in) throws IOException {
        this.entityId = VarIntUtils.readVarInt(in);
        this.deltaX = in.readShort();
        this.deltaY = in.readShort();
        this.deltaZ = in.readShort();
        this.onGround = in.readBoolean();
    }

    public void write(DataOutputStream out) throws IOException {
        VarIntUtils.writeVarInt(out, entityId);
        out.writeShort(deltaX);
        out.writeShort(deltaY);
        out.writeShort(deltaZ);
        out.writeBoolean(onGround);
    }

    public int getEntityId() {
        return entityId;
    }

    public short getDeltaX() {
        return deltaX;
    }

    public short getDeltaY() {
        return deltaY;
    }

    public short getDeltaZ() {
        return deltaZ;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public void setEntityId(int entityId) {
        this.entityId = entityId;
    }

    public void setDeltaX(short deltaX) {
        this.deltaX = deltaX;
    }

    public void setDeltaY(short deltaY) {
        this.deltaY = deltaY;
    }

    public void setDeltaZ(short deltaZ) {
        this.deltaZ = deltaZ;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }
}
