package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaplayer;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.player.SpawnPlayerPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

/**
 * Adapter for Spawn Player packet (server → client).
 */
public class JavaSpawnPlayerAdpt extends JavaPacketAdapter<SpawnPlayerPacket> {

    public JavaSpawnPlayerAdpt() {
        super(new SpawnPlayerPacket());
    }

    public JavaSpawnPlayerAdpt(int entityId, UUID playerId, double x, double y, double z, float yaw, float pitch) {
        super(new SpawnPlayerPacket(entityId, playerId, x, y, z, yaw, pitch));
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        // Server does not read this packet from client
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        writeVarInt(out, core.getEntityId());
        out.writeLong(core.getPlayerId().getMostSignificantBits());
        out.writeLong(core.getPlayerId().getLeastSignificantBits());
        out.writeDouble(core.getX());
        out.writeDouble(core.getY());
        out.writeDouble(core.getZ());
        out.writeByte((int)(core.getYaw() * 256 / 360));
        out.writeByte((int)(core.getPitch() * 256 / 360));

        // ✅ Write terminating metadata byte (empty metadata list)
        out.writeByte(0xFF);
    }

    private void writeVarInt(DataOutputStream out, int value) throws IOException {
        do {
            byte temp = (byte)(value & 0x7F);
            value >>>= 7;
            if (value != 0) temp |= 0x80;
            out.writeByte(temp);
        } while (value != 0);
    }

    @Override
    public void handle(UUID uuid) {
        System.out.println("[" + getClass().getSimpleName() + "] handle() not used client-side: " + uuid);
    }
}
