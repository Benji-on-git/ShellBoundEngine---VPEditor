package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javakeepaliveadapters;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.keepalive.CommonClientKeepAlivePacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jnetwork.JavaClientConnection;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jnetwork.JavaNetworkManagerImpl;

/**
 * Java adapter for Keep Alive (Client → Server).
 */
public class JavaClientKeepAliveAdpt extends JavaPacketAdapter<CommonClientKeepAlivePacket> {

    public JavaClientKeepAliveAdpt() {
        super(new CommonClientKeepAlivePacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        core.setId(in.readLong());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeLong(core.getId());
    }

    @Override
    public void handle(UUID uuid) {
        JavaClientConnection connection = JavaNetworkManagerImpl.getInstance().getConnection(uuid);
        if (connection == null) {
            System.err.println("[JavaClientKeepAliveAdpt] No active connection found for UUID: " + uuid);
            return;
        }

        long receivedId = core.getId();
        long expectedId = connection.getLastKeepAliveId();

        if (receivedId == expectedId) {
            connection.setLastKeepAliveSentTime(System.currentTimeMillis());
            System.out.println("[JavaClientKeepAliveAdpt] Valid KeepAlive from " + uuid);
        } else {
            System.err.println("[JavaClientKeepAliveAdpt] Invalid KeepAlive ID from " + uuid +
                    ". Expected: " + expectedId + ", Got: " + receivedId);
        }
    }
}

