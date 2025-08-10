package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javamovement;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.movement.SetPlayerPositionPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

/**
 * Java adapter for SetPlayerPositionPacket (server → client).
 */
public class JavaSetPlayerPositionAdpt extends JavaPacketAdapter<SetPlayerPositionPacket> {

    public JavaSetPlayerPositionAdpt() {
        super(new SetPlayerPositionPacket());
    }

    public JavaSetPlayerPositionAdpt(double x, double y, double z, boolean onGround) {
        super(new SetPlayerPositionPacket(x, y, z, onGround));
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        core.setX(in.readDouble());
        core.setY(in.readDouble());
        core.setZ(in.readDouble());
        core.setOnGround(in.readBoolean());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeDouble(core.getX());
        out.writeDouble(core.getY());
        out.writeDouble(core.getZ());
        out.writeBoolean(core.isOnGround());
    }

    @Override
    public void handle(UUID playerId) {
        System.out.printf("[JavaSetPlayerPositionAdpt] Sent position (%.3f, %.3f, %.3f) to player %s%n",
                core.getX(), core.getY(), core.getZ(), playerId);
    }
}
