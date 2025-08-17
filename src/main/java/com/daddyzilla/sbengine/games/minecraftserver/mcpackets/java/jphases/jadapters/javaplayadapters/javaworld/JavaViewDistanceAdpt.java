package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaworld;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javaworldpackets.JavaViewDistancePacket;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

public class JavaViewDistanceAdpt extends JavaPacketAdapter<JavaViewDistancePacket> {

    public JavaViewDistanceAdpt(int viewDistance) {
        super(new JavaViewDistancePacket(viewDistance));
    }

    @Override
    public void read(DataInputStream in) {
        // Not used (server → client only)
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        VarIntUtils.writeVarInt(out, core.getViewDistance());
    }

    @Override
    public void handle(UUID uuid) {
        System.out.println("[JavaViewDistanceAdpt] Sent view distance of " + core.getViewDistance() + " to " + uuid);
    }
}
