package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javastatusadapters;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javastatuspackets.JavaStatusResponsePacket;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

public class JavaStatusResponseAdpt extends JavaPacketAdapter<JavaStatusResponsePacket> {

    public JavaStatusResponseAdpt() {
        super(new JavaStatusResponsePacket());
    }

    public JavaStatusResponseAdpt(String json) {
        super(new JavaStatusResponsePacket(json));
    }

    // Constructor to accept core packet instance directly
    public JavaStatusResponseAdpt(JavaStatusResponsePacket core) {
        super(core);
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        // Server to client only; no read required
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        String json = core.getJson();
        byte[] bytes = json.getBytes("UTF-8");
        VarIntUtils.writeVarInt(out, bytes.length);
        out.write(bytes);
    }

    @Override
    public void handle(UUID uuid) {
        System.out.println("[" + getClass().getSimpleName() + "] handle() not yet implemented for " + uuid);
    }
}
