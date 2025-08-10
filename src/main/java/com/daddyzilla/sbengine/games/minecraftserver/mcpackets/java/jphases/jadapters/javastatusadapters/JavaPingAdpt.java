package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javastatusadapters;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.status.CommonPingPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

public class JavaPingAdpt extends JavaPacketAdapter<CommonPingPacket> {

    public JavaPingAdpt() {
        super(new CommonPingPacket());
    }

    public JavaPingAdpt(long payload) {
        super(new CommonPingPacket(payload));
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        core.setPayload(in.readLong());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeLong(core.getPayload());
    }

    @Override
    public void handle(UUID uuid) {
        System.out.println("[" + getClass().getSimpleName() + "] handle() not yet implemented for " + uuid);
    }
}
