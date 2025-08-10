package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javamovement;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.movement.PlayerLookPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

/**
 * Java adapter for Player Look packet (Client → Server).
 * Handles yaw/pitch orientation update with onGround status.
 */
public class JavaPlayerLookAdpt extends JavaPacketAdapter<PlayerLookPacket> {

    public JavaPlayerLookAdpt() {
        super(new PlayerLookPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        core.setYaw(in.readFloat());
        core.setPitch(in.readFloat());
        core.setOnGround(in.readBoolean());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeFloat(core.getYaw());
        out.writeFloat(core.getPitch());
        out.writeBoolean(core.isOnGround());
    }

    @Override
    public void handle(UUID playerId) {
        System.out.printf("[JavaPlayerLookAdpt] %s looked yaw=%.2f pitch=%.2f (onGround=%s)%n",
                playerId, core.getYaw(), core.getPitch(), core.isOnGround());
    }
}
