package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javamovement;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javamovementpackets.JavaEntityLookPacket;

/**
 * Adapter for Entity Look packet (ID 0x27).
 * Sent by the server to update the entity's yaw/pitch without movement.
 */
public class JavaEntityLookAdpt extends JavaPacketAdapter<JavaEntityLookPacket> {

    public JavaEntityLookAdpt() {
        super(new JavaEntityLookPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        getCorePacket().read(in);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        getCorePacket().write(out);
    }

    @Override
    public void handle(UUID sessionId) {
        // Typically unused for clientbound packets
    }
}
