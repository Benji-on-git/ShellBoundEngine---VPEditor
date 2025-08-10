package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javamovement;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javamovementpackets.JavaEntityTeleportPacket;

/**
 * Adapter for Entity Teleport packet (ID 0x28).
 * Sent by the server to teleport an entity to a new absolute position.
 */
public class JavaEntityTeleportAdpt extends JavaPacketAdapter<JavaEntityTeleportPacket> {

    public JavaEntityTeleportAdpt() {
        super(new JavaEntityTeleportPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        JavaEntityTeleportPacket packet = getCorePacket();
        packet.setEntityId(in.readInt());
        packet.setX(in.readDouble());
        packet.setY(in.readDouble());
        packet.setZ(in.readDouble());
        packet.setYaw(in.readByte());
        packet.setPitch(in.readByte());
        packet.setOnGround(in.readBoolean());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        JavaEntityTeleportPacket packet = getCorePacket();
        out.writeInt(packet.getEntityId());
        out.writeDouble(packet.getX());
        out.writeDouble(packet.getY());
        out.writeDouble(packet.getZ());
        out.writeByte(packet.getYaw());
        out.writeByte(packet.getPitch());
        out.writeBoolean(packet.isOnGround());
    }
}
