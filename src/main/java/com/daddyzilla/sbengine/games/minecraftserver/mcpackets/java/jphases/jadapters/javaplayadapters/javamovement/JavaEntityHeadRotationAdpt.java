package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javamovement;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javamovementpackets.JavaEntityHeadRotationPacket;

/**
 * Adapter for Entity Head Rotation packet (ID 0x29).
 * Sent by the server to rotate an entity's head.
 */
public class JavaEntityHeadRotationAdpt extends JavaPacketAdapter<JavaEntityHeadRotationPacket> {

    public JavaEntityHeadRotationAdpt() {
        super(new JavaEntityHeadRotationPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        core.setEntityId(in.readInt());
        core.setHeadYaw(in.readByte());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeInt(core.getEntityId());
        out.writeByte(core.getHeadYaw());
    }
}