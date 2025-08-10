package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javastatusadapters;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.status.CommonStatusRequestPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

/**
 * Java adapter for Status Request packet (client → server).
 */
public class JavaStatusRequestAdpt extends JavaPacketAdapter<CommonStatusRequestPacket> {

    public JavaStatusRequestAdpt() {
        super(new CommonStatusRequestPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        // No payload to read
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        // No payload to write
    }

    @Override
    public void handle(UUID uuid) {
        System.out.println("[" + getClass().getSimpleName() + "] handle() not yet implemented for " + uuid);
    }
}
