package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaconfigurationadapters;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.configuration.ResetChatPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

/**
 * Sent to reset chat session state on the client (usually for signed messages).
 */
public class JavaResetChatAdpt extends JavaPacketAdapter<ResetChatPacket> {

    public JavaResetChatAdpt() {
        super(new ResetChatPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        core.setReset(in.readBoolean());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeBoolean(core.isReset());
    }

    @Override
    public void handle(UUID sessionId) {
        System.out.println("JavaResetChatAdpt executed for session: " + sessionId);
        // No client-side response needed for this config packet
    }
}
