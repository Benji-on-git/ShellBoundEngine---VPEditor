package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javakeepaliveadapters;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.keepalive.CommonServerKeepAlivePacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

public class JavaServerKeepAliveAdpt extends JavaPacketAdapter<CommonServerKeepAlivePacket> {

    // No-args constructor initializes empty core packet
    public JavaServerKeepAliveAdpt() {
        super(new CommonServerKeepAlivePacket());
    }

    // Constructor to accept an existing core packet instance
    public JavaServerKeepAliveAdpt(CommonServerKeepAlivePacket core) {
        super(core);
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        long id = in.readLong();
        core.setId(id);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeLong(core.getId());
    }

    @Override
    public void handle(UUID uuid) {
        System.out.println("[JavaServerKeepAliveAdpt] handle() not yet implemented for " + uuid);
        // Implement server logic here when keep-alive is received/sent
    }
}
