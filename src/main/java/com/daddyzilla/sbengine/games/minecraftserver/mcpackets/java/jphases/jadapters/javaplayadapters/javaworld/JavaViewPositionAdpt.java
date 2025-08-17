package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaworld;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javaworldpackets.JavaViewPositionPacket;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

public class JavaViewPositionAdpt extends JavaPacketAdapter<JavaViewPositionPacket> {

    public JavaViewPositionAdpt() {
        super(new JavaViewPositionPacket());
    }

    public JavaViewPositionAdpt(int x, int z) {
        super(new JavaViewPositionPacket(x, z));
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        // Adapter handles writing logic, using core data only
        VarIntUtils.writeVarInt(out, core.getX());
        VarIntUtils.writeVarInt(out, core.getZ());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        // Adapter handles reading logic, populating core data only
        core.setX(VarIntUtils.readVarInt(in));
        core.setZ(VarIntUtils.readVarInt(in));
    }

    @Override
    public void handle(UUID uuid) {
        System.out.println("[JavaViewPositionAdpt] Sent view position (" + core.getX() + ", " + core.getZ() + ") to " + uuid);
    }
}
