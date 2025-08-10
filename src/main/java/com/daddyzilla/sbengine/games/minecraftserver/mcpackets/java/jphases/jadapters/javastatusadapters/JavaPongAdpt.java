package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javastatusadapters;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.status.CommonPongPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

/**
 * Java adapter for the Pong packet (Server → Client).
 * Protocol 765: Packet ID = 0x04
 */
public class JavaPongAdpt extends JavaPacketAdapter<CommonPongPacket> {

    public JavaPongAdpt() {
        super(new CommonPongPacket());
    }

    // Constructor that accepts an existing core packet instance
    public JavaPongAdpt(CommonPongPacket core) {
        super(core);
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        long id = in.readLong();
        core.setPingId(id);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeLong(core.getPingId());
    }

    @Override
    public void handle(UUID uuid) {
        System.out.println("[" + getClass().getSimpleName() + "] handle() not yet implemented for " + uuid);
    }
}
