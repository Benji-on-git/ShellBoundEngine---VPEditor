package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javamovement;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.movement.PlayerPositionPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

/**
 * Java adapter for player position (client → server).
 * Wraps PlayerPositionPacket for shared movement logic.
 */
public class JavaPlayerPositionAdpt extends JavaPacketAdapter<PlayerPositionPacket> {

    public JavaPlayerPositionAdpt() {
        super(new PlayerPositionPacket());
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
        System.out.printf("[JavaPlayerPositionAdpt] Received position from %s: (%.2f, %.2f, %.2f), onGround=%s%n",
                playerId, core.getX(), core.getY(), core.getZ(), core.isOnGround());
    }
}
