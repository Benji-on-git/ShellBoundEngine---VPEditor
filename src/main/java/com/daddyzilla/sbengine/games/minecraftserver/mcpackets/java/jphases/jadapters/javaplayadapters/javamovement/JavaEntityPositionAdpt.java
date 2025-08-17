package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javamovement;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javamovementpackets.JavaEntityPositionPacket;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Adapter for clientbound EntityPosition packet (0x26).
 * Updates an entity's relative position.
 */
public class JavaEntityPositionAdpt extends JavaPacketAdapter<JavaEntityPositionPacket> {

    public JavaEntityPositionAdpt() {
        super(new JavaEntityPositionPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        JavaEntityPositionPacket packet = getCorePacket();
        packet.setEntityId(VarIntUtils.readVarInt(in));
        packet.setDeltaX(in.readShort());
        packet.setDeltaY(in.readShort());
        packet.setDeltaZ(in.readShort());
        packet.setOnGround(in.readBoolean());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        JavaEntityPositionPacket packet = getCorePacket();
        VarIntUtils.writeVarInt(out, packet.getEntityId());
        out.writeShort(packet.getDeltaX());
        out.writeShort(packet.getDeltaY());
        out.writeShort(packet.getDeltaZ());
        out.writeBoolean(packet.isOnGround());
    }
}